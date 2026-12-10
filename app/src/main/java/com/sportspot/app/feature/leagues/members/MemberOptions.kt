package com.sportspot.app.feature.leagues.members

import com.sportspot.app.core.model.LeagueMember
import com.sportspot.app.core.model.LeagueRole

/** What can be done to one person on the members screen. The server checks every one of these again. */
enum class MemberOption {
    /** Invite a member to become a coordinator (main coordinators only). */
    MAKE_COORDINATOR,

    /** Invite a member or coordinator to become a main coordinator (main coordinators only). */
    MAKE_MAIN,

    /** Take a coordinator's role away; they stay in the league (main coordinators only). */
    REMOVE_COORDINATOR,

    /** Take someone out of the league. */
    REMOVE,

    /** A main coordinator stays on as a regular coordinator. */
    STEP_DOWN_TO_COORDINATOR,

    /** A coordinator of either kind stays on as a member. */
    STEP_DOWN,

    LEAVE,
}

/**
 * The options [me] (with [myRole]) has for [member]:
 * - main coordinators make others coordinators or main coordinators, and take out coordinators and members;
 * - regular coordinators take out members only;
 * - nobody touches a main coordinator but themselves;
 * - the only main coordinator can't step down or leave until someone else is main too.
 */
fun memberOptions(myRole: LeagueRole, myId: String?, member: LeagueMember, mainCount: Int): List<MemberOption> {
    if (member.userId == myId) {
        if (myRole == LeagueRole.MAIN && mainCount <= 1) return emptyList()
        return buildList {
            if (myRole == LeagueRole.MAIN) add(MemberOption.STEP_DOWN_TO_COORDINATOR)
            if (myRole.runsLeague) add(MemberOption.STEP_DOWN)
            add(MemberOption.LEAVE)
        }
    }
    return when (member.role) {
        LeagueRole.MAIN -> emptyList()
        LeagueRole.COORDINATOR -> if (myRole == LeagueRole.MAIN) {
            listOf(MemberOption.MAKE_MAIN, MemberOption.REMOVE_COORDINATOR, MemberOption.REMOVE)
        } else {
            emptyList()
        }
        LeagueRole.MEMBER -> when (myRole) {
            LeagueRole.MAIN -> listOf(MemberOption.MAKE_COORDINATOR, MemberOption.MAKE_MAIN, MemberOption.REMOVE)
            LeagueRole.COORDINATOR -> listOf(MemberOption.REMOVE)
            LeagueRole.MEMBER -> emptyList()
        }
    }
}

/** Invitations for a bigger role can only be taken back by a main coordinator. */
fun canCancelInvite(myRole: LeagueRole, inviteRole: LeagueRole): Boolean =
    inviteRole == LeagueRole.MEMBER || myRole == LeagueRole.MAIN

/**
 * The roles [myRole] can invite someone new to: members only in private leagues (public ones are open
 * to all), coordinators and main coordinators only by a main coordinator.
 */
fun invitableRoles(myRole: LeagueRole, isPublic: Boolean): List<LeagueRole> = buildList {
    if (!isPublic) add(LeagueRole.MEMBER)
    if (myRole == LeagueRole.MAIN) {
        add(LeagueRole.COORDINATOR)
        add(LeagueRole.MAIN)
    }
}
