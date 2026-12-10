package com.sportspot.app.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** What someone is in a league. Main coordinators own it; coordinators run it; members take part. */
@Serializable
enum class LeagueRole {
    @SerialName("main") MAIN,
    @SerialName("coordinator") COORDINATOR,
    @SerialName("member") MEMBER,
    ;

    /** Coordinators of either kind run results, fixtures, teams and members. */
    val runsLeague: Boolean get() = this != MEMBER
}

@Serializable
enum class JoinClosedReason {
    /** The fixtures are drawn: the team list is fixed. */
    @SerialName("schedule") SCHEDULE,

    /** Every place is taken. */
    @SerialName("full") FULL,
}

@Serializable
enum class JoinRequestStatus {
    @SerialName("pending") PENDING,
    @SerialName("approved") APPROVED,
    @SerialName("declined") DECLINED,
}

@Serializable
data class JoinRequestBrief(
    val id: String,
    val status: JoinRequestStatus,
    val teamName: String,
    val declineReason: String? = null,
    val createdAt: String,
)

@Serializable
data class JoinRequestPlayer(val name: String, val number: Int? = null, val position: String? = null)

/** A team asking to enter a public league, as the organizer sees it. */
@Serializable
data class JoinRequest(
    val id: String,
    val status: JoinRequestStatus,
    val teamName: String,
    val declineReason: String? = null,
    val createdAt: String,
    val applicantName: String,
    val shortName: String? = null,
    val color: String? = null,
    val contactPhone: String? = null,
    val message: String? = null,
    val players: List<JoinRequestPlayer> = emptyList(),
)

@Serializable
data class LeagueMember(
    val userId: String,
    val name: String,
    val role: LeagueRole = LeagueRole.MEMBER,
    /** Teams this member manages in the league. */
    val teams: List<String> = emptyList(),
    val joinedAt: String,
)

@Serializable
data class SentInvite(
    val id: String,
    /** Someone new. Null when the invitation is for someone already in the league, shown by [name]. */
    val email: String? = null,
    val userId: String? = null,
    val name: String? = null,
    val role: LeagueRole = LeagueRole.MEMBER,
    val createdAt: String,
) {
    val who: String get() = name ?: email.orEmpty()
}

@Serializable
data class LeagueMembers(
    val myRole: LeagueRole = LeagueRole.COORDINATOR,
    val members: List<LeagueMember> = emptyList(),
    val invites: List<SentInvite> = emptyList(),
    val inviteCode: String? = null,
)

@Serializable
data class InviteCode(val inviteCode: String? = null)

/** An invitation as the invited person sees it, before they can open the league. */
@Serializable
data class LeagueInvitation(
    val id: String,
    val leagueId: String,
    val leagueName: String,
    val season: String? = null,
    val sport: Sport,
    val organizerName: String,
    val teamCount: Int = 0,
    /** What accepting makes them. */
    val role: LeagueRole = LeagueRole.MEMBER,
    val createdAt: String,
)

/** What an invite code opens, before joining. */
@Serializable
data class LeaguePreview(
    val leagueId: String,
    val leagueName: String,
    val season: String? = null,
    val sport: Sport,
    val organizerName: String,
    val teamCount: Int = 0,
    val alreadyMember: Boolean = false,
)

/** A league whose only main coordinator wants to delete their account: it needs another main coordinator first. */
@Serializable
data class LeagueToHandOver(@SerialName("league_id") val leagueId: String, val name: String)

/** Invite codes are 8 letters shown as two groups of four, easy to read out and type. */
fun formatInviteCode(code: String): String = if (code.length == 8) "${code.take(4)}-${code.drop(4)}" else code
