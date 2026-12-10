package com.sportspot.app.core.data

import com.sportspot.app.core.model.InviteCode
import com.sportspot.app.core.model.JoinRequest
import com.sportspot.app.core.model.JoinRequestBrief
import com.sportspot.app.core.model.LeagueDetail
import com.sportspot.app.core.model.LeagueInvitation
import com.sportspot.app.core.model.LeagueMembers
import com.sportspot.app.core.model.LeagueRole
import com.sportspot.app.core.model.LeaguePreview
import com.sportspot.app.core.model.SentInvite
import com.sportspot.app.core.model.LeagueMatch
import com.sportspot.app.core.model.LeaguePlayer
import com.sportspot.app.core.model.LeagueStats
import com.sportspot.app.core.model.LeagueSummary
import com.sportspot.app.core.model.LeagueTeam
import com.sportspot.app.core.model.MatchDetail
import com.sportspot.app.core.model.Page
import com.sportspot.app.core.model.Side
import com.sportspot.app.core.model.Sport
import com.sportspot.app.core.model.Standings
import com.sportspot.app.core.model.TeamDetail
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.apiCall
import com.sportspot.app.core.network.api.CodeRequest
import com.sportspot.app.core.network.api.DeclineRequest
import com.sportspot.app.core.network.api.InviteRequest
import com.sportspot.app.core.network.api.RoleChangeRequest
import com.sportspot.app.core.network.api.JoinRequestCreate
import com.sportspot.app.core.network.api.JoinSettingsRequest
import com.sportspot.app.core.network.api.LeagueApi
import com.sportspot.app.core.network.api.LeagueCreateRequest
import com.sportspot.app.core.network.api.LeagueUpdateRequest
import com.sportspot.app.core.network.api.MatchCreateRequest
import com.sportspot.app.core.network.api.MatchUpdateRequest
import com.sportspot.app.core.network.api.PlayerRequest
import com.sportspot.app.core.network.api.ResultRequest
import com.sportspot.app.core.network.api.ScheduleRequest
import com.sportspot.app.core.network.api.TeamRequest
import com.sportspot.app.core.network.api.WalkoverRequest
import com.sportspot.app.core.network.onSuccess
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LeagueRepository @Inject constructor(private val api: LeagueApi) {

    private val _changes = MutableSharedFlow<String>(extraBufferCapacity = 16)

    /** Id of a league whose data changed (teams, fixtures, results…) so every open screen of it refreshes. */
    val changes: SharedFlow<String> = _changes.asSharedFlow()

    private fun <T> ApiResult<T>.notify(leagueId: String): ApiResult<T> = onSuccess { _changes.tryEmit(leagueId) }

    private val _followChanges = MutableSharedFlow<Unit>(extraBufferCapacity = 4)

    /** Emits after the person follows or unfollows a league or team, so the Following list refreshes. */
    val followChanges: SharedFlow<Unit> = _followChanges.asSharedFlow()

    // ------------------------------------------------------------ reading

    suspend fun leagues(
        page: Int,
        sport: Sport?,
        query: String?,
        mine: Boolean = false,
        following: Boolean = false,
    ): ApiResult<Page<LeagueSummary>> = apiCall {
        api.leagues(
            sport = sport?.apiValue,
            query = query?.trim()?.ifBlank { null },
            mine = mine.takeIf { it },
            following = following.takeIf { it },
            page = page,
        )
    }

    suspend fun venueLeagues(companyId: String): ApiResult<Page<LeagueSummary>> =
        apiCall { api.leagues(companyId = companyId, pageSize = 10) }

    suspend fun league(id: String): ApiResult<LeagueDetail> = apiCall { api.league(id) }
    suspend fun standings(id: String): ApiResult<Standings> = apiCall { api.standings(id) }
    suspend fun stats(id: String): ApiResult<LeagueStats> = apiCall { api.stats(id) }
    suspend fun matches(id: String): ApiResult<List<LeagueMatch>> = apiCall { api.matches(id) }
    suspend fun team(id: String): ApiResult<TeamDetail> = apiCall { api.team(id) }
    suspend fun match(id: String): ApiResult<MatchDetail> = apiCall { api.match(id) }

    suspend fun setLeagueFollowed(id: String, follow: Boolean): ApiResult<Unit> =
        apiCall { if (follow) api.followLeague(id) else api.unfollowLeague(id) }.onSuccess { _followChanges.tryEmit(Unit) }

    suspend fun setTeamFollowed(id: String, follow: Boolean): ApiResult<Unit> =
        apiCall { if (follow) api.followTeam(id) else api.unfollowTeam(id) }.onSuccess { _followChanges.tryEmit(Unit) }

    // ------------------------------------------------------------ organizing

    suspend fun create(request: LeagueCreateRequest): ApiResult<LeagueDetail> =
        apiCall { api.create(request) }.onSuccess { _changes.tryEmit(it.id) }

    suspend fun update(id: String, request: LeagueUpdateRequest): ApiResult<LeagueDetail> =
        apiCall { api.update(id, request) }.notify(id)

    suspend fun delete(id: String): ApiResult<Unit> = apiCall { api.delete(id) }.notify(id)

    suspend fun generateSchedule(id: String, request: ScheduleRequest): ApiResult<List<LeagueMatch>> =
        apiCall { api.generateSchedule(id, request) }.notify(id)

    suspend fun startKnockout(id: String, request: ScheduleRequest): ApiResult<List<LeagueMatch>> =
        apiCall { api.startKnockout(id, request) }.notify(id)

    suspend fun createMatch(leagueId: String, request: MatchCreateRequest): ApiResult<LeagueMatch> =
        apiCall { api.createMatch(leagueId, request) }.notify(leagueId)

    suspend fun addTeam(leagueId: String, request: TeamRequest): ApiResult<LeagueTeam> =
        apiCall { api.addTeam(leagueId, request) }.notify(leagueId)

    suspend fun updateTeam(leagueId: String, teamId: String, request: TeamRequest): ApiResult<LeagueTeam> =
        apiCall { api.updateTeam(teamId, request) }.notify(leagueId)

    suspend fun deleteTeam(leagueId: String, teamId: String): ApiResult<Unit> =
        apiCall { api.deleteTeam(teamId) }.notify(leagueId)

    suspend fun addPlayer(leagueId: String, teamId: String, request: PlayerRequest): ApiResult<LeaguePlayer> =
        apiCall { api.addPlayer(teamId, request) }.notify(leagueId)

    suspend fun updatePlayer(leagueId: String, playerId: String, request: PlayerRequest): ApiResult<LeaguePlayer> =
        apiCall { api.updatePlayer(playerId, request) }.notify(leagueId)

    suspend fun deletePlayer(leagueId: String, playerId: String): ApiResult<Unit> =
        apiCall { api.deletePlayer(playerId) }.notify(leagueId)

    suspend fun updateMatch(leagueId: String, matchId: String, request: MatchUpdateRequest): ApiResult<LeagueMatch> =
        apiCall { api.updateMatch(matchId, request) }.notify(leagueId)

    suspend fun deleteMatch(leagueId: String, matchId: String): ApiResult<Unit> =
        apiCall { api.deleteMatch(matchId) }.notify(leagueId)

    suspend fun submitResult(leagueId: String, matchId: String, request: ResultRequest): ApiResult<LeagueMatch> =
        apiCall { api.submitResult(matchId, request) }.notify(leagueId)

    suspend fun walkover(leagueId: String, matchId: String, winner: Side): ApiResult<LeagueMatch> =
        apiCall { api.walkover(matchId, WalkoverRequest(winner)) }.notify(leagueId)

    suspend fun clearResult(leagueId: String, matchId: String): ApiResult<LeagueMatch> =
        apiCall { api.clearResult(matchId) }.notify(leagueId)

    // ------------------------------------------------------------ joining: requests (public leagues)

    suspend fun setAcceptsRequests(leagueId: String, accepts: Boolean): ApiResult<LeagueDetail> =
        apiCall { api.setAcceptsRequests(leagueId, JoinSettingsRequest(accepts)) }.notify(leagueId)

    suspend fun requestToJoin(leagueId: String, request: JoinRequestCreate): ApiResult<JoinRequestBrief> =
        apiCall { api.requestToJoin(leagueId, request) }.notify(leagueId)

    suspend fun withdrawRequest(leagueId: String, requestId: String): ApiResult<Unit> =
        apiCall { api.withdrawRequest(requestId) }.notify(leagueId)

    suspend fun joinRequests(leagueId: String): ApiResult<List<JoinRequest>> = apiCall { api.joinRequests(leagueId) }

    suspend fun approveRequest(leagueId: String, requestId: String): ApiResult<JoinRequestBrief> =
        apiCall { api.approveRequest(requestId) }.notify(leagueId)

    suspend fun declineRequest(leagueId: String, requestId: String, reason: String?): ApiResult<JoinRequestBrief> =
        apiCall { api.declineRequest(requestId, DeclineRequest(reason?.trim()?.ifBlank { null })) }.notify(leagueId)

    // ------------------------------------------------------------ joining: members (private leagues)

    suspend fun members(leagueId: String): ApiResult<LeagueMembers> = apiCall { api.members(leagueId) }

    suspend fun invite(leagueId: String, email: String, role: LeagueRole = LeagueRole.MEMBER): ApiResult<SentInvite> =
        apiCall { api.invite(leagueId, InviteRequest(email = email.trim(), role = role)) }.notify(leagueId)

    /** Asks someone already in the league to take a bigger role; it applies once they accept. */
    suspend fun offerRole(leagueId: String, userId: String, role: LeagueRole): ApiResult<SentInvite> =
        apiCall { api.invite(leagueId, InviteRequest(userId = userId, role = role)) }.notify(leagueId)

    /** Lowers a role: stepping down, or a main coordinator taking a coordinator's role away. */
    suspend fun changeRole(leagueId: String, userId: String, role: LeagueRole): ApiResult<Unit> =
        apiCall { api.changeRole(leagueId, userId, RoleChangeRequest(role)) }.notify(leagueId)

    suspend fun cancelInvite(leagueId: String, inviteId: String): ApiResult<Unit> =
        apiCall { api.cancelInvite(inviteId) }.notify(leagueId)

    suspend fun removeMember(leagueId: String, userId: String): ApiResult<Unit> =
        apiCall { api.removeMember(leagueId, userId) }.notify(leagueId)

    suspend fun leave(leagueId: String): ApiResult<Unit> = apiCall { api.leave(leagueId) }.notify(leagueId)

    suspend fun resetInviteCode(leagueId: String): ApiResult<InviteCode> =
        apiCall { api.resetInviteCode(leagueId) }.notify(leagueId)

    suspend fun disableInviteCode(leagueId: String): ApiResult<InviteCode> =
        apiCall { api.disableInviteCode(leagueId) }.notify(leagueId)

    suspend fun myInvitations(): ApiResult<List<LeagueInvitation>> = apiCall { api.myInvitations() }

    suspend fun acceptInvitation(inviteId: String): ApiResult<LeagueDetail> =
        apiCall { api.acceptInvitation(inviteId) }.onSuccess { _changes.tryEmit(it.id) }

    suspend fun declineInvitation(leagueId: String, inviteId: String): ApiResult<Unit> =
        apiCall { api.declineInvitation(inviteId) }.notify(leagueId)

    suspend fun previewCode(code: String): ApiResult<LeaguePreview> = apiCall { api.previewCode(CodeRequest(code.trim())) }

    suspend fun joinByCode(code: String): ApiResult<LeagueDetail> =
        apiCall { api.joinByCode(CodeRequest(code.trim())) }.onSuccess { _changes.tryEmit(it.id) }
}
