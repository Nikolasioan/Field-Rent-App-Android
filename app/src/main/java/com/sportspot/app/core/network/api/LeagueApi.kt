package com.sportspot.app.core.network.api

import com.sportspot.app.core.model.InviteCode
import com.sportspot.app.core.model.JoinRequest
import com.sportspot.app.core.model.JoinRequestBrief
import com.sportspot.app.core.model.JoinRequestPlayer
import com.sportspot.app.core.model.LeagueDetail
import com.sportspot.app.core.model.LeagueInvitation
import com.sportspot.app.core.model.LeagueMembers
import com.sportspot.app.core.model.LeagueRole
import com.sportspot.app.core.model.LeaguePreview
import com.sportspot.app.core.model.SentInvite
import com.sportspot.app.core.model.LeagueFormat
import com.sportspot.app.core.model.LeagueMatch
import com.sportspot.app.core.model.LeaguePlayer
import com.sportspot.app.core.model.LeagueStats
import com.sportspot.app.core.model.LeagueSummary
import com.sportspot.app.core.model.LeagueTeam
import com.sportspot.app.core.model.MatchDetail
import com.sportspot.app.core.model.MatchEventType
import com.sportspot.app.core.model.MatchStatus
import com.sportspot.app.core.model.Page
import com.sportspot.app.core.model.Side
import com.sportspot.app.core.model.Sport
import com.sportspot.app.core.model.Standings
import com.sportspot.app.core.model.TeamDetail
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface LeagueApi {
    @GET("leagues")
    suspend fun leagues(
        @Query("sport") sport: String? = null,
        @Query("q") query: String? = null,
        @Query("mine") mine: Boolean? = null,
        @Query("following") following: Boolean? = null,
        @Query("company_id") companyId: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
    ): Page<LeagueSummary>

    @POST("leagues")
    suspend fun create(@Body body: LeagueCreateRequest): LeagueDetail

    @GET("leagues/{id}")
    suspend fun league(@Path("id") id: String): LeagueDetail

    @PATCH("leagues/{id}")
    suspend fun update(@Path("id") id: String, @Body body: LeagueUpdateRequest): LeagueDetail

    @DELETE("leagues/{id}")
    suspend fun delete(@Path("id") id: String)

    @GET("leagues/{id}/standings")
    suspend fun standings(@Path("id") id: String): Standings

    @GET("leagues/{id}/stats")
    suspend fun stats(@Path("id") id: String): LeagueStats

    @GET("leagues/{id}/matches")
    suspend fun matches(@Path("id") id: String, @Query("team_id") teamId: String? = null): List<LeagueMatch>

    @POST("leagues/{id}/matches")
    suspend fun createMatch(@Path("id") id: String, @Body body: MatchCreateRequest): LeagueMatch

    @POST("leagues/{id}/schedule")
    suspend fun generateSchedule(@Path("id") id: String, @Body body: ScheduleRequest): List<LeagueMatch>

    @POST("leagues/{id}/knockout")
    suspend fun startKnockout(@Path("id") id: String, @Body body: ScheduleRequest): List<LeagueMatch>

    @POST("leagues/{id}/teams")
    suspend fun addTeam(@Path("id") leagueId: String, @Body body: TeamRequest): LeagueTeam

    @PUT("leagues/{id}/follow")
    suspend fun followLeague(@Path("id") id: String)

    @DELETE("leagues/{id}/follow")
    suspend fun unfollowLeague(@Path("id") id: String)

    @PUT("league-teams/{id}/follow")
    suspend fun followTeam(@Path("id") id: String)

    @DELETE("league-teams/{id}/follow")
    suspend fun unfollowTeam(@Path("id") id: String)

    @GET("league-teams/{id}")
    suspend fun team(@Path("id") id: String): TeamDetail

    @PATCH("league-teams/{id}")
    suspend fun updateTeam(@Path("id") id: String, @Body body: TeamRequest): LeagueTeam

    @DELETE("league-teams/{id}")
    suspend fun deleteTeam(@Path("id") id: String)

    @POST("league-teams/{id}/players")
    suspend fun addPlayer(@Path("id") teamId: String, @Body body: PlayerRequest): LeaguePlayer

    @PATCH("league-players/{id}")
    suspend fun updatePlayer(@Path("id") id: String, @Body body: PlayerRequest): LeaguePlayer

    @DELETE("league-players/{id}")
    suspend fun deletePlayer(@Path("id") id: String)

    @GET("league-matches/{id}")
    suspend fun match(@Path("id") id: String): MatchDetail

    @PATCH("league-matches/{id}")
    suspend fun updateMatch(@Path("id") id: String, @Body body: MatchUpdateRequest): LeagueMatch

    @DELETE("league-matches/{id}")
    suspend fun deleteMatch(@Path("id") id: String)

    @PUT("league-matches/{id}/result")
    suspend fun submitResult(@Path("id") id: String, @Body body: ResultRequest): LeagueMatch

    @POST("league-matches/{id}/walkover")
    suspend fun walkover(@Path("id") id: String, @Body body: WalkoverRequest): LeagueMatch

    @DELETE("league-matches/{id}/result")
    suspend fun clearResult(@Path("id") id: String): LeagueMatch

    // ------------------------------------------------------------ joining

    @PATCH("leagues/{id}")
    suspend fun setAcceptsRequests(@Path("id") id: String, @Body body: JoinSettingsRequest): LeagueDetail

    @POST("leagues/{id}/join-requests")
    suspend fun requestToJoin(@Path("id") id: String, @Body body: JoinRequestCreate): JoinRequestBrief

    @GET("leagues/{id}/join-requests")
    suspend fun joinRequests(@Path("id") id: String, @Query("status") status: String = "pending"): List<JoinRequest>

    @POST("league-join-requests/{id}/approve")
    suspend fun approveRequest(@Path("id") id: String): JoinRequestBrief

    @POST("league-join-requests/{id}/decline")
    suspend fun declineRequest(@Path("id") id: String, @Body body: DeclineRequest): JoinRequestBrief

    @DELETE("league-join-requests/{id}")
    suspend fun withdrawRequest(@Path("id") id: String)

    @GET("leagues/{id}/members")
    suspend fun members(@Path("id") id: String): LeagueMembers

    @POST("leagues/{id}/invites")
    suspend fun invite(@Path("id") id: String, @Body body: InviteRequest): SentInvite

    @DELETE("league-invites/{id}")
    suspend fun cancelInvite(@Path("id") id: String)

    @PATCH("leagues/{id}/members/{userId}")
    suspend fun changeRole(@Path("id") id: String, @Path("userId") userId: String, @Body body: RoleChangeRequest)

    @DELETE("leagues/{id}/members/{userId}")
    suspend fun removeMember(@Path("id") id: String, @Path("userId") userId: String)

    @DELETE("leagues/{id}/membership")
    suspend fun leave(@Path("id") id: String)

    @POST("leagues/{id}/invite-code")
    suspend fun resetInviteCode(@Path("id") id: String): InviteCode

    @DELETE("leagues/{id}/invite-code")
    suspend fun disableInviteCode(@Path("id") id: String): InviteCode

    @GET("league-invites")
    suspend fun myInvitations(): List<LeagueInvitation>

    @POST("league-invites/{id}/accept")
    suspend fun acceptInvitation(@Path("id") id: String): LeagueDetail

    @POST("league-invites/{id}/decline")
    suspend fun declineInvitation(@Path("id") id: String)

    @POST("league-invites/code/preview")
    suspend fun previewCode(@Body body: CodeRequest): LeaguePreview

    @POST("league-invites/code/join")
    suspend fun joinByCode(@Body body: CodeRequest): LeagueDetail
}

@Serializable
data class JoinSettingsRequest(val acceptsRequests: Boolean)

@Serializable
data class JoinRequestCreate(
    val teamName: String,
    val shortName: String?,
    val color: String?,
    val contactPhone: String?,
    val message: String?,
    val players: List<JoinRequestPlayer>,
)

@Serializable
data class DeclineRequest(val reason: String?)

@Serializable
data class InviteRequest(
    /** Someone new, by email... */
    val email: String? = null,
    /** ...or someone already in the league, by id (to make them a coordinator). */
    val userId: String? = null,
    val role: LeagueRole = LeagueRole.MEMBER,
)

/** Lowering a role: stepping down, or a main coordinator taking a coordinator's role away. */
@Serializable
data class RoleChangeRequest(val role: LeagueRole)

@Serializable
data class LeagueCreateRequest(
    val name: String,
    val season: String?,
    val description: String?,
    val sport: Sport,
    val format: LeagueFormat,
    val isPublic: Boolean,
    val companyId: String?,
    val maxTeams: Int?,
    val timezone: String,
    val settings: JsonObject,
)

@Serializable
data class LeagueUpdateRequest(
    val name: String,
    val season: String?,
    val description: String?,
    val isPublic: Boolean,
    val companyId: String?,
    /** Null removes the organizer's limit. */
    val maxTeams: Int?,
    val settings: JsonObject,
)

@Serializable
data class ScheduleRequest(
    val startDate: String?,
    val daysBetweenRounds: Int,
    val kickoffTime: String?,
    val shuffle: Boolean,
)

@Serializable
data class TeamRequest(
    val name: String,
    val shortName: String?,
    val color: String?,
    val captainName: String?,
    val contactPhone: String?,
)

@Serializable
data class PlayerRequest(val name: String, val number: Int?, val position: String?)

@Serializable
data class MatchCreateRequest(
    val homeTeamId: String,
    val awayTeamId: String,
    val round: Int,
    val knockout: Boolean,
    val scheduledAt: String?,
    val fieldId: String?,
    val location: String?,
)

@Serializable
data class MatchUpdateRequest(
    val scheduledAt: String?,
    val fieldId: String?,
    val location: String?,
    val status: MatchStatus?,
)

@Serializable
data class ScorePair(val home: Int, val away: Int)

@Serializable
data class EventRequest(
    val type: MatchEventType,
    val teamId: String,
    val playerId: String?,
    val assistPlayerId: String?,
    val minute: Int?,
)

@Serializable
data class PlayerStatRequest(val playerId: String, val stats: Map<String, Int>)

@Serializable
data class ResultRequest(
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val periods: List<ScorePair>? = null,
    val sets: List<ScorePair>? = null,
    val penalties: ScorePair? = null,
    val events: List<EventRequest> = emptyList(),
    val playerStats: List<PlayerStatRequest> = emptyList(),
)

@Serializable
data class WalkoverRequest(val winner: Side)
