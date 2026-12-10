package com.sportspot.app.feature.leagues

import com.sportspot.app.core.model.LeagueMember
import com.sportspot.app.core.model.LeagueRole
import com.sportspot.app.feature.leagues.members.MemberOption
import com.sportspot.app.feature.leagues.members.canCancelInvite
import com.sportspot.app.feature.leagues.members.invitableRoles
import com.sportspot.app.feature.leagues.members.memberOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MemberOptionsTest {

    private fun person(id: String, role: LeagueRole) = LeagueMember(userId = id, name = id, role = role, joinedAt = "")

    @Test
    fun `main coordinators choose coordinators and take people out`() {
        assertEquals(
            listOf(MemberOption.MAKE_COORDINATOR, MemberOption.MAKE_MAIN, MemberOption.REMOVE),
            memberOptions(LeagueRole.MAIN, "me", person("a", LeagueRole.MEMBER), mainCount = 1),
        )
        assertEquals(
            listOf(MemberOption.MAKE_MAIN, MemberOption.REMOVE_COORDINATOR, MemberOption.REMOVE),
            memberOptions(LeagueRole.MAIN, "me", person("a", LeagueRole.COORDINATOR), mainCount = 1),
        )
    }

    @Test
    fun `nobody touches another main coordinator`() {
        assertTrue(memberOptions(LeagueRole.MAIN, "me", person("a", LeagueRole.MAIN), mainCount = 2).isEmpty())
        assertTrue(memberOptions(LeagueRole.COORDINATOR, "me", person("a", LeagueRole.MAIN), mainCount = 1).isEmpty())
    }

    @Test
    fun `coordinators take out members only`() {
        assertEquals(listOf(MemberOption.REMOVE), memberOptions(LeagueRole.COORDINATOR, "me", person("a", LeagueRole.MEMBER), 1))
        assertTrue(memberOptions(LeagueRole.COORDINATOR, "me", person("a", LeagueRole.COORDINATOR), 1).isEmpty())
    }

    @Test
    fun `stepping down`() {
        assertEquals(
            listOf(MemberOption.STEP_DOWN, MemberOption.LEAVE),
            memberOptions(LeagueRole.COORDINATOR, "me", person("me", LeagueRole.COORDINATOR), 1),
        )
        // The only main coordinator has to make someone else main first.
        assertTrue(memberOptions(LeagueRole.MAIN, "me", person("me", LeagueRole.MAIN), mainCount = 1).isEmpty())
        assertEquals(
            listOf(MemberOption.STEP_DOWN_TO_COORDINATOR, MemberOption.STEP_DOWN, MemberOption.LEAVE),
            memberOptions(LeagueRole.MAIN, "me", person("me", LeagueRole.MAIN), mainCount = 2),
        )
    }

    @Test
    fun `invitations follow the role`() {
        assertEquals(listOf(LeagueRole.MEMBER), invitableRoles(LeagueRole.COORDINATOR, isPublic = false))
        assertTrue(invitableRoles(LeagueRole.COORDINATOR, isPublic = true).isEmpty())
        assertEquals(listOf(LeagueRole.COORDINATOR, LeagueRole.MAIN), invitableRoles(LeagueRole.MAIN, isPublic = true))
        assertTrue(canCancelInvite(LeagueRole.COORDINATOR, LeagueRole.MEMBER))
        assertFalse(canCancelInvite(LeagueRole.COORDINATOR, LeagueRole.COORDINATOR))
        assertTrue(canCancelInvite(LeagueRole.MAIN, LeagueRole.MAIN))
    }
}
