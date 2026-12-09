package com.sportspot.app.core.data

import com.sportspot.app.core.model.LeagueDetail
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

    // ------------------------------------------------------------ reading

    suspend fun leagues(page: Int, sport: Sport?, query: String?, mine: Boolean): ApiResult<Page<LeagueSummary>> =
        apiCall { api.leagues(sport = sport?.apiValue, query = query?.trim()?.ifBlank { null }, mine = mine.takeIf { it }, page = page) }

    suspend fun venueLeagues(companyId: String): ApiResult<Page<LeagueSummary>> =
        apiCall { api.leagues(companyId = companyId, pageSize = 10) }

    suspend fun league(id: String): ApiResult<LeagueDetail> = apiCall { api.league(id) }
    suspend fun standings(id: String): ApiResult<Standings> = apiCall { api.standings(id) }
    suspend fun stats(id: String): ApiResult<LeagueStats> = apiCall { api.stats(id) }
    suspend fun matches(id: String): ApiResult<List<LeagueMatch>> = apiCall { api.matches(id) }
    suspend fun team(id: String): ApiResult<TeamDetail> = apiCall { api.team(id) }
    suspend fun match(id: String): ApiResult<MatchDetail> = apiCall { api.match(id) }

    suspend fun setLeagueFollowed(id: String, follow: Boolean): ApiResult<Unit> =
        apiCall { if (follow) api.followLeague(id) else api.unfollowLeague(id) }

    suspend fun setTeamFollowed(id: String, follow: Boolean): ApiResult<Unit> =
        apiCall { if (follow) api.followTeam(id) else api.unfollowTeam(id) }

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
}
