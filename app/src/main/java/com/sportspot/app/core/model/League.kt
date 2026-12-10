package com.sportspot.app.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

@Serializable
enum class LeagueFormat {
    @SerialName("round_robin") ROUND_ROBIN,
    @SerialName("knockout") KNOCKOUT,
    @SerialName("groups_knockout") GROUPS_KNOCKOUT,
    @SerialName("custom") CUSTOM,
}

@Serializable
enum class LeagueStatus {
    @SerialName("draft") DRAFT,
    @SerialName("active") ACTIVE,
    @SerialName("finished") FINISHED,
}

@Serializable
enum class MatchStage {
    @SerialName("league") LEAGUE,
    @SerialName("group") GROUP,
    @SerialName("knockout") KNOCKOUT,
}

@Serializable
enum class MatchStatus {
    @SerialName("scheduled") SCHEDULED,
    @SerialName("completed") COMPLETED,
    @SerialName("postponed") POSTPONED,
    @SerialName("cancelled") CANCELLED,
}

@Serializable
enum class MatchEventType {
    @SerialName("goal") GOAL,
    @SerialName("penalty_goal") PENALTY_GOAL,
    @SerialName("own_goal") OWN_GOAL,
    @SerialName("yellow_card") YELLOW_CARD,
    @SerialName("red_card") RED_CARD,
}

@Serializable
enum class Side {
    @SerialName("home") HOME,
    @SerialName("away") AWAY,
}

@Serializable
data class LeagueVenue(val id: String, val name: String, val city: String)

@Serializable
data class LeagueSummary(
    val id: String,
    val name: String,
    val season: String? = null,
    val sport: Sport,
    val format: LeagueFormat,
    val status: LeagueStatus,
    val isPublic: Boolean,
    val isOrganizer: Boolean,
    val isMember: Boolean = false,
    val myRole: LeagueRole? = null,
    val teamCount: Int,
    /** The organizer's own team limit; null when only the app-wide limit applies. */
    val maxTeams: Int? = null,
    val company: LeagueVenue? = null,
    val createdAt: String,
)

@Serializable
data class LeagueTeam(
    val id: String,
    val name: String,
    val shortName: String? = null,
    val color: String? = null,
    val seed: Int = 0,
    val groupLabel: String? = null,
    val captainName: String? = null,
    val contactPhone: String? = null,
    val playerCount: Int = 0,
    /** The signed-in person brought this team in with a join request and keeps its players. */
    val managedByMe: Boolean = false,
    val hasManager: Boolean = false,
) {
    val brief: TeamBrief get() = TeamBrief(id, name, shortName, color)
}

@Serializable
data class LeagueDetail(
    val id: String,
    val name: String,
    val season: String? = null,
    val sport: Sport,
    val format: LeagueFormat,
    val status: LeagueStatus,
    val isPublic: Boolean,
    val isOrganizer: Boolean,
    val isMember: Boolean = false,
    val myRole: LeagueRole? = null,
    val teamCount: Int,
    val maxTeams: Int? = null,
    val company: LeagueVenue? = null,
    val createdAt: String,
    val description: String? = null,
    val timezone: String,
    val organizerName: String,
    val settings: JsonObject = JsonObject(emptyMap()),
    val teams: List<LeagueTeam> = emptyList(),
    val hasSchedule: Boolean,
    val hasResults: Boolean,
    val matchCount: Int,
    val completedCount: Int,
    val canStartKnockout: Boolean,
    val knockoutStarted: Boolean,
    val isFollowing: Boolean = false,
    /** Public leagues only: a link that opens the league in the app (or Google Play). */
    val shareUrl: String? = null,
    /** Public leagues: the organizer lets teams ask to join. */
    val acceptsRequests: Boolean = false,
    /** Why no team can come in right now, even if requests are on. */
    val joinClosed: JoinClosedReason? = null,
    val canRequest: Boolean = false,
    val myRequest: JoinRequestBrief? = null,
    // Coordinators only.
    val pendingRequests: Int = 0,
    val memberCount: Int = 0,
    val inviteCode: String? = null,
) {
    val myTeam: LeagueTeam? get() = teams.firstOrNull { it.managedByMe }

    /** Only main coordinators edit or delete the league and manage coordinators. */
    val isMainCoordinator: Boolean get() = myRole == LeagueRole.MAIN

    fun setting(key: String): Int? = settings[key]?.jsonPrimitive?.intOrNull
    fun settingText(key: String): String? = settings[key]?.jsonPrimitive?.content

    /** Teams are fixed once fixtures exist, except in custom leagues where matches are added by hand. */
    val teamsLocked: Boolean get() = hasSchedule && format != LeagueFormat.CUSTOM
}

@Serializable
data class TeamBrief(
    val id: String,
    val name: String,
    val shortName: String? = null,
    val color: String? = null,
)

@Serializable
data class LeaguePlayer(
    val id: String,
    val name: String,
    val number: Int? = null,
    val position: String? = null,
    val suspendedMatches: Int = 0,
    val yellowCards: Int = 0,
    val redCards: Int = 0,
    val stats: Map<String, Int> = emptyMap(),
    val appearances: Int = 0,
)

@Serializable
data class TeamDetail(
    val id: String,
    val name: String,
    val shortName: String? = null,
    val color: String? = null,
    val seed: Int = 0,
    val groupLabel: String? = null,
    val captainName: String? = null,
    val contactPhone: String? = null,
    val playerCount: Int = 0,
    val leagueId: String,
    val leagueName: String,
    val sport: Sport,
    val timezone: String = "Europe/Athens",
    val isOrganizer: Boolean,
    /** The organizer, or the member who manages this team. */
    val canEditPlayers: Boolean = false,
    val players: List<LeaguePlayer> = emptyList(),
    val form: List<String> = emptyList(),
    val matches: List<LeagueMatch> = emptyList(),
    val isFollowing: Boolean = false,
) {
    val brief: TeamBrief get() = TeamBrief(id, name, shortName, color)
}

@Serializable
data class LeagueMatch(
    val id: String,
    val leagueId: String,
    val stage: MatchStage,
    val round: Int,
    val groupLabel: String? = null,
    val bracketIndex: Int? = null,
    val nextMatchId: String? = null,
    val homeTeam: TeamBrief? = null,
    val awayTeam: TeamBrief? = null,
    val scheduledAt: String? = null,
    val fieldId: String? = null,
    val fieldName: String? = null,
    val location: String? = null,
    val status: MatchStatus = MatchStatus.SCHEDULED,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val winnerTeamId: String? = null,
    val detail: JsonObject = JsonObject(emptyMap()),
) {
    val isPlayed: Boolean get() = status == MatchStatus.COMPLETED && homeScore != null && awayScore != null
    val score: MatchScore get() = MatchScore.from(detail)
}

/** Sport detail of a result: set or period scores, shoot-out and walkover. */
data class MatchScore(
    val sets: List<Pair<Int, Int>> = emptyList(),
    val periods: List<Pair<Int, Int>> = emptyList(),
    val penalties: Pair<Int, Int>? = null,
    val walkover: Side? = null,
    val superTiebreak: Boolean = false,
    /** Basketball: quarters (4) or halves (2); later periods are overtimes. */
    val regulationPeriods: Int = 4,
) {
    companion object {
        private fun pairs(value: kotlinx.serialization.json.JsonElement?): List<Pair<Int, Int>> =
            (value as? JsonArray).orEmpty().mapNotNull { item ->
                val pair = item as? JsonArray ?: return@mapNotNull null
                val home = pair.getOrNull(0)?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
                val away = pair.getOrNull(1)?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
                home to away
            }

        fun from(detail: JsonObject): MatchScore {
            val pens = detail["penalties"] as? JsonObject
            return MatchScore(
                sets = pairs(detail["sets"]),
                periods = pairs(detail["periods"]),
                penalties = pens?.let {
                    val h = it["home"]?.jsonPrimitive?.intOrNull
                    val a = it["away"]?.jsonPrimitive?.intOrNull
                    if (h != null && a != null) h to a else null
                },
                walkover = when (detail["walkover"]?.jsonPrimitive?.content) {
                    "home" -> Side.HOME
                    "away" -> Side.AWAY
                    else -> null
                },
                superTiebreak = detail["super_tiebreak"]?.jsonPrimitive?.content == "true",
                regulationPeriods = detail["regulation_periods"]?.jsonPrimitive?.intOrNull ?: 4,
            )
        }
    }
}

@Serializable
data class MatchEvent(
    val id: String,
    val type: MatchEventType,
    val teamId: String,
    val playerId: String? = null,
    val playerName: String? = null,
    val assistPlayerId: String? = null,
    val assistPlayerName: String? = null,
    val minute: Int? = null,
)

@Serializable
data class PlayerStatLine(
    val playerId: String,
    val playerName: String,
    val number: Int? = null,
    val teamId: String,
    val stats: Map<String, Int> = emptyMap(),
)

@Serializable
data class LineupPlayer(
    val id: String,
    val name: String,
    val number: Int? = null,
    val position: String? = null,
    val suspended: Boolean = false,
)

@Serializable
data class MatchDetail(
    val id: String,
    val leagueId: String,
    val stage: MatchStage,
    val round: Int,
    val groupLabel: String? = null,
    val bracketIndex: Int? = null,
    val nextMatchId: String? = null,
    val homeTeam: TeamBrief? = null,
    val awayTeam: TeamBrief? = null,
    val scheduledAt: String? = null,
    val fieldId: String? = null,
    val fieldName: String? = null,
    val location: String? = null,
    val status: MatchStatus = MatchStatus.SCHEDULED,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val winnerTeamId: String? = null,
    val detail: JsonObject = JsonObject(emptyMap()),
    val leagueName: String,
    val sport: Sport,
    val timezone: String = "Europe/Athens",
    val isOrganizer: Boolean,
    val events: List<MatchEvent> = emptyList(),
    val playerStats: List<PlayerStatLine> = emptyList(),
    val homePlayers: List<LineupPlayer> = emptyList(),
    val awayPlayers: List<LineupPlayer> = emptyList(),
    val canEditResult: Boolean = false,
) {
    val match: LeagueMatch
        get() = LeagueMatch(
            id, leagueId, stage, round, groupLabel, bracketIndex, nextMatchId, homeTeam, awayTeam, scheduledAt,
            fieldId, fieldName, location, status, homeScore, awayScore, winnerTeamId, detail,
        )
}

@Serializable
data class StandingRow(
    val position: Int,
    val team: TeamBrief,
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val scored: Int,
    val conceded: Int,
    val diff: Int,
    val points: Int,
    val setsWon: Int? = null,
    val setsLost: Int? = null,
    val gamesWon: Int? = null,
    val gamesLost: Int? = null,
    val ralliesWon: Int? = null,
    val ralliesLost: Int? = null,
    val form: List<String> = emptyList(),
    val qualifies: Boolean = false,
)

@Serializable
data class StandingGroup(val label: String? = null, val rows: List<StandingRow> = emptyList())

@Serializable
data class Standings(val sport: Sport, val groups: List<StandingGroup> = emptyList())

@Serializable
data class LeaderEntry(
    val playerId: String,
    val playerName: String,
    val team: TeamBrief,
    val value: Int,
    val games: Int,
    val perGame: Double? = null,
)

@Serializable
data class LeaderCategory(val key: String, val entries: List<LeaderEntry> = emptyList())

@Serializable
data class Suspension(val playerId: String, val playerName: String, val team: TeamBrief, val matches: Int)

@Serializable
data class LeagueStats(
    val sport: Sport,
    val categories: List<LeaderCategory> = emptyList(),
    val matchesPlayed: Int = 0,
    val totalScored: Int = 0,
    val averagePerMatch: Double = 0.0,
    val suspended: List<Suspension> = emptyList(),
)
