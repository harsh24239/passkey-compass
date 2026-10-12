package com.passkeycompass.domain.vault

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class VaultEntryDraftTest {
    @Test
    fun `valid draft trims labels but preserves password and notes`() {
        val result = VaultEntryValidator.validate(
            VaultEntryDraft(
                title = "  Example  ",
                username = "  person@example.com  ",
                password = " pass word ",
                notes = "  Keep spacing\n  " ,
            ),
        )

        val valid = assertIs<VaultEntryValidationResult.Valid>(result)
        assertEquals("Example", valid.draft.title)
        assertEquals("person@example.com", valid.draft.username)
        assertEquals(" pass word ", valid.draft.password)
        assertEquals("  Keep spacing\n  ", valid.draft.notes)
    }

    @Test
    fun `blank required fields are rejected without exposing values`() {
        val result = VaultEntryValidator.validate(
            VaultEntryDraft(title = " ", password = ""),
        )

        val invalid = assertIs<VaultEntryValidationResult.Invalid>(result)
        assertTrue(invalid.errors.any { it.field == VaultEntryField.TITLE && it.issue == VaultEntryValidationIssue.REQUIRED })
        assertTrue(invalid.errors.any { it.field == VaultEntryField.PASSWORD && it.issue == VaultEntryValidationIssue.REQUIRED })
        assertTrue(invalid.toString().contains("PASSWORD"))
        assertTrue(!invalid.toString().contains("secret"))
    }

    @Test
    fun `sensitive model diagnostics redact secrets`() {
        val draft = VaultEntryDraft(
            title = "Example",
            username = "person@example.com",
            password = "secret-password",
            notes = "private note",
        )
        val entry = VaultEntry(
            id = VaultEntryId("entry-1"),
            title = draft.title,
            username = draft.username,
            password = draft.password,
            notes = draft.notes,
            createdAtEpochMillis = 1,
            updatedAtEpochMillis = 1,
        )

        assertFalse(draft.toString().contains("secret-password"))
        assertFalse(draft.toString().contains("private note"))
        assertFalse(entry.toString().contains("secret-password"))
        assertFalse(entry.toString().contains("private note"))
    }

    @Test
    fun `labels reject control characters and oversized fields`() {
        val result = VaultEntryValidator.validate(
            VaultEntryDraft(
                title = "Example\nSite",
                username = "person@example.com",
                password = "secret\u0000",
                notes = "n".repeat(VaultEntryValidator.MAX_NOTES_LENGTH + 1),
            ),
        )

        val invalid = assertIs<VaultEntryValidationResult.Invalid>(result)
        assertTrue(invalid.errors.any { it.field == VaultEntryField.TITLE && it.issue == VaultEntryValidationIssue.INVALID_CONTROL_CHARACTER })
        assertTrue(invalid.errors.any { it.field == VaultEntryField.PASSWORD && it.issue == VaultEntryValidationIssue.INVALID_CONTROL_CHARACTER })
        assertTrue(invalid.errors.any { it.field == VaultEntryField.NOTES && it.issue == VaultEntryValidationIssue.TOO_LONG })
        assertTrue(!invalid.toString().contains("secret"))
    }
}
