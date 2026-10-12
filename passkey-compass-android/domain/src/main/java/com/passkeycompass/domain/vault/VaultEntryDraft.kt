package com.passkeycompass.domain.vault

/**
 * Sensitive user input for add/edit. It is deliberately separate from the
 * persisted model so that validation cannot accidentally create stored data.
 */
data class VaultEntryDraft(
    val title: String,
    val username: String = "",
    val password: String,
    val notes: String = "",
) {
    override fun toString(): String =
        "VaultEntryDraft(title=<redacted>, username=<redacted>, password=<redacted>, notes=<redacted>)"
}

enum class VaultEntryField {
    TITLE,
    USERNAME,
    PASSWORD,
    NOTES,
}

enum class VaultEntryValidationIssue {
    REQUIRED,
    TOO_LONG,
    INVALID_CONTROL_CHARACTER,
}

data class VaultEntryFieldError(
    val field: VaultEntryField,
    val issue: VaultEntryValidationIssue,
)

sealed interface VaultEntryValidationResult {
    data class Valid(val draft: VaultEntryDraft) : VaultEntryValidationResult
    data class Invalid(val errors: List<VaultEntryFieldError>) : VaultEntryValidationResult
}

/**
 * Bounded validation before a draft reaches the encrypted data layer.
 *
 * Passwords are not trimmed or normalized. Leading/trailing spaces and Unicode
 * may be intentional account credentials. Titles and usernames are trimmed for
 * presentation/search consistency; notes retain line breaks and spacing.
 */
object VaultEntryValidator {
    const val MAX_TITLE_LENGTH = 200
    const val MAX_USERNAME_LENGTH = 320
    const val MAX_PASSWORD_LENGTH = 4096
    const val MAX_NOTES_LENGTH = 16_384

    fun validate(input: VaultEntryDraft): VaultEntryValidationResult {
        val draft = input.copy(title = input.title.trim(), username = input.username.trim())
        val errors = buildList {
            if (draft.title.isEmpty()) add(error(VaultEntryField.TITLE, VaultEntryValidationIssue.REQUIRED))
            if (draft.password.isEmpty()) add(error(VaultEntryField.PASSWORD, VaultEntryValidationIssue.REQUIRED))
            checkLength(draft.title, MAX_TITLE_LENGTH, VaultEntryField.TITLE, this)
            checkLength(draft.username, MAX_USERNAME_LENGTH, VaultEntryField.USERNAME, this)
            checkLength(draft.password, MAX_PASSWORD_LENGTH, VaultEntryField.PASSWORD, this)
            checkLength(draft.notes, MAX_NOTES_LENGTH, VaultEntryField.NOTES, this)

            if (draft.title.any(::isSingleLineControl)) add(error(VaultEntryField.TITLE, VaultEntryValidationIssue.INVALID_CONTROL_CHARACTER))
            if (draft.username.any(::isSingleLineControl)) add(error(VaultEntryField.USERNAME, VaultEntryValidationIssue.INVALID_CONTROL_CHARACTER))
            if (draft.password.any { it == '\u0000' }) add(error(VaultEntryField.PASSWORD, VaultEntryValidationIssue.INVALID_CONTROL_CHARACTER))
            if (draft.notes.any { it == '\u0000' }) add(error(VaultEntryField.NOTES, VaultEntryValidationIssue.INVALID_CONTROL_CHARACTER))
        }
        return if (errors.isEmpty()) VaultEntryValidationResult.Valid(draft)
        else VaultEntryValidationResult.Invalid(errors)
    }

    private fun checkLength(
        value: String,
        maximum: Int,
        field: VaultEntryField,
        errors: MutableList<VaultEntryFieldError>,
    ) {
        if (value.length > maximum) errors += error(field, VaultEntryValidationIssue.TOO_LONG)
    }

    private fun isSingleLineControl(character: Char): Boolean =
        character.code < 0x20 || character.code == 0x7f

    private fun error(field: VaultEntryField, issue: VaultEntryValidationIssue) =
        VaultEntryFieldError(field, issue)
}
