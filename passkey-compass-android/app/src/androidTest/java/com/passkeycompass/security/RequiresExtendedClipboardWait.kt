package com.passkeycompass.security

/** Real-time checks: select with -e annotation and allow timeout_msec=420000. */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class RequiresExtendedClipboardWait
