package com.sportspot.app.feature.leagues

import com.sportspot.app.core.model.formatInviteCode
import com.sportspot.app.feature.leagues.join.JoinForm
import com.sportspot.app.feature.leagues.join.PlayerDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JoinFormTest {

    @Test
    fun `a team name is all a request needs`() {
        assertFalse(JoinForm().isValid)
        assertTrue(JoinForm(teamName = "Night Owls").isValid)
    }

    @Test
    fun `two players can't wear the same number`() {
        val form = JoinForm(
            teamName = "Owls",
            players = listOf(PlayerDraft(0, "Nikos", "9"), PlayerDraft(1, "Maria", "9"), PlayerDraft(2, "Kostas", "")),
        )
        assertEquals(setOf("9"), form.duplicateNumbers)
        assertFalse(form.isValid)
    }

    @Test
    fun `empty player rows are left out and the rest trimmed`() {
        val request = JoinForm(
            teamName = "  Owls ",
            phone = " ",
            players = listOf(PlayerDraft(0, " Nikos ", "9"), PlayerDraft(1, "", "4")),
        ).toRequest()
        assertEquals("Owls", request.teamName)
        assertEquals(null, request.contactPhone)
        assertEquals(1, request.players.size)
        assertEquals("Nikos", request.players[0].name)
        assertEquals(9, request.players[0].number)
    }

    @Test
    fun `invite codes show as two groups of four`() {
        assertEquals("ABCD-2345", formatInviteCode("ABCD2345"))
        assertEquals("ABC", formatInviteCode("ABC"))
    }
}
