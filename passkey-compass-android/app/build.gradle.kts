import groovy.json.JsonOutput
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.artifacts.result.ResolvedArtifactResult
import org.gradle.maven.MavenModule
import org.gradle.maven.MavenPomArtifact
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.OutputDirectory
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.passkeycompass"
    compileSdk = 37
    val selectedTestBuild = providers.gradleProperty("compassTestBuildType").orElse("debug").get()
    require(selectedTestBuild in setOf("debug", "deviceVerification"))
    testBuildType = selectedTestBuild
    // Keep physical QA in its own package/UID rather than reusing an existing user vault.
    val debugSuffix = providers.gradleProperty("compassDebugSuffix").orElse(".debug").get()
    require(debugSuffix in setOf(".debug", ".preview", ".releaseqa")) {
        "compassDebugSuffix must be .debug, .preview or .releaseqa"
    }

    defaultConfig {
        applicationId = "com.passkeycompass"
        minSdk = 30
        targetSdk = 37
        versionCode = providers.gradleProperty("compassVersionCode").orNull?.toInt()?.also { require(it > 0) } ?: 4
        versionName = providers.gradleProperty("compassVersionName").orNull ?: "1.0.2"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Interactive credential cases run explicitly; default clipboard cases use real time.
        testInstrumentationRunnerArguments["notAnnotation"] = "com.passkeycompass.security.RequiresDisposableCredential"
        testInstrumentationRunnerArguments["timeout_msec"] = "420000"
        vectorDrawables { useSupportLibrary = true }
    }

    // Credentials stay outside the repository. An unsigned build remains useful for verification.
    val signingVariables = listOf("PC_RELEASE_STORE_FILE", "PC_RELEASE_STORE_PASSWORD", "PC_RELEASE_KEY_ALIAS", "PC_RELEASE_KEY_PASSWORD")
    val signingValues = signingVariables.associateWith { providers.environmentVariable(it).orNull }
    if (signingValues.values.any { it != null }) {
        require(signingValues.values.all { !it.isNullOrBlank() }) { "All four PC_RELEASE_* signing environment variables are required" }
        signingConfigs.create("publisherRelease") {
            storeFile = file(signingValues.getValue("PC_RELEASE_STORE_FILE")!!)
            require(storeFile!!.isFile) { "The configured release keystore file is unavailable" }
            storePassword = signingValues.getValue("PC_RELEASE_STORE_PASSWORD")
            keyAlias = signingValues.getValue("PC_RELEASE_KEY_ALIAS")
            keyPassword = signingValues.getValue("PC_RELEASE_KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.findByName("publisherRelease")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
        debug {
            applicationIdSuffix = debugSuffix
            versionNameSuffix = "-debug"
            manifestPlaceholders["compassTargetPackage"] = "com.passkeycompass$debugSuffix"
        }
        create("deviceVerification") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".verification"
            versionNameSuffix = "-verification"
            manifestPlaceholders["compassTargetPackage"] = "com.passkeycompass.verification"
            matchingFallbacks += "debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        compilerOptions {
            jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
        }
    }
    buildFeatures { compose = true; buildConfig = false }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

// Resolve production runtime metadata, excluding debug/test hosts and local project modules.
abstract class ReleaseInventoryTask : DefaultTask() {
    @get:OutputDirectory abstract val outputDirectory: DirectoryProperty
}

val inventoryOutput = layout.buildDirectory.dir("generated/release-notices")
val exportReleaseInventory = tasks.register<ReleaseInventoryTask>("exportReleaseInventory") {
    group = "verification"
    description = "Generate resolved runtime dependency/license inventory and bundled artifact notices"
    outputDirectory.set(inventoryOutput)
    // Changes in resolution must be visible even when source is unchanged.
    outputs.upToDateWhen { false }
    doLast {
        val configuration = configurations.getByName("releaseRuntimeClasspath")
        val components = configuration.incoming.resolutionResult.allComponents.mapNotNull { it.id as? ModuleComponentIdentifier }.sortedBy { it.displayName }
        val poms = dependencies.createArtifactResolutionQuery().forComponents(components)
            .withArtifacts(MavenModule::class.java, MavenPomArtifact::class.java).execute()
        val factory = DocumentBuilderFactory.newInstance().apply {
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
        }
        fun pomLicenses(file: File, source: String, depth: Int = 0): Pair<List<Map<String, String>>, String> {
            val root = factory.newDocumentBuilder().parse(file).documentElement
            val nodes = root.getElementsByTagName("license")
            val licenses = (0 until nodes.length).map { index ->
                val element = nodes.item(index) as org.w3c.dom.Element
                mapOf("name" to element.getElementsByTagName("name").item(0)?.textContent.orEmpty(), "url" to element.getElementsByTagName("url").item(0)?.textContent.orEmpty())
            }
            if (licenses.isNotEmpty() || depth >= 5) return licenses to source
            val parent = root.getElementsByTagName("parent").item(0) as? org.w3c.dom.Element ?: return licenses to source
            val coordinates = listOf("groupId", "artifactId", "version").map { parent.getElementsByTagName(it).item(0)?.textContent.orEmpty().trim() }
            if (coordinates.any { it.isEmpty() || '$' in it }) return licenses to source
            val result = dependencies.createArtifactResolutionQuery().forModule(coordinates[0], coordinates[1], coordinates[2])
                .withArtifacts(MavenModule::class.java, MavenPomArtifact::class.java).execute()
            val parentPom = result.resolvedComponents.flatMap { it.getArtifacts(MavenPomArtifact::class.java) }.filterIsInstance<ResolvedArtifactResult>().firstOrNull()
            return parentPom?.let { pomLicenses(it.file, coordinates.joinToString(":"), depth + 1) } ?: (licenses to source)
        }
        val licenseByComponent = poms.resolvedComponents.associate { component ->
            val artifact = component.getArtifacts(MavenPomArtifact::class.java).filterIsInstance<ResolvedArtifactResult>().firstOrNull()
            component.id.displayName to (artifact?.let { pomLicenses(it.file, component.id.displayName) } ?: (emptyList<Map<String, String>>() to component.id.displayName))
        }
        val output = inventoryOutput.get().asFile.apply { mkdirs() }
        val notices = StringBuilder("Passkey Compass — resolved production runtime dependencies\n\n")
        val rows = components.map { id ->
            val metadata = licenseByComponent[id.displayName]
            val licenses = metadata?.first.orEmpty()
            notices.append(id.displayName).append('\n')
            licenses.forEach { notices.append("  ").append(it["name"]).append(" — ").append(it["url"]).append('\n') }
            if (licenses.isEmpty()) notices.append("  License metadata not supplied in this POM; release review required.\n")
            mapOf("group" to id.group, "name" to id.module, "version" to id.version, "licenses" to licenses, "licenseMetadataSource" to metadata?.second)
        }
        val runtimeArtifacts = configuration.incoming.artifactView {
            componentFilter { it is ModuleComponentIdentifier }
        }.artifacts.artifacts
        val bundledTexts = linkedMapOf<String, MutableList<String>>()
        runtimeArtifacts.sortedBy { it.id.displayName }.forEach { artifact ->
            if (artifact.file.extension in setOf("jar", "aar")) ZipFile(artifact.file).use { archive ->
                archive.entries().asSequence().filter { !it.isDirectory && Regex("(?i)(.*/)?(license|notice|copying|al2|lgpl2)([._-].*)?").matches(it.name) && it.size in 0..262144 }.forEach { entry ->
                    val text = archive.getInputStream(entry).bufferedReader().use { it.readText() }
                    bundledTexts.getOrPut(text) { mutableListOf() }.add("${artifact.id.componentIdentifier.displayName} / ${entry.name}")
                }
            }
        }
        bundledTexts.forEach { (text, origins) -> notices.append("\n--- Shared license/notice text for ---\n").append(origins.joinToString("\n")).append("\n\n").append(text).append('\n') }
        output.resolve("runtime-dependencies.json").writeText(JsonOutput.prettyPrint(JsonOutput.toJson(mapOf("scope" to "releaseRuntimeClasspath", "components" to rows))))
        output.resolve("runtime-notices.txt").writeText(notices.toString())
        logger.lifecycle("Runtime inventory: ${rows.size} components; ${rows.count { (it["licenses"] as List<*>).isEmpty() }} require inherited/missing license metadata review")
    }
}
androidComponents.onVariants { variant ->
    variant.sources.assets?.addGeneratedSourceDirectory(exportReleaseInventory) { it.outputDirectory }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":data"))
    implementation(project(":domain"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.biometric)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    // No-restart instrumentation attaches after app coroutines initialize ServiceLoader.
    // Keep its test handler available from first launch, solely in the testOnly variant.
    add("deviceVerificationImplementation", libs.kotlinx.coroutines.test)

    testImplementation(kotlin("test"))
    testImplementation(kotlin("test-junit"))
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    // Compose's older transitive Espresso injector is incompatible with newer Android.
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.test.uiautomator)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
