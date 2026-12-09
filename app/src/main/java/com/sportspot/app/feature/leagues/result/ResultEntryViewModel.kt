package com.sportspot.app.feature.leagues.result

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.R
import com.sportspot.app.core.data.LeagueRepository
import com.sportspot.app.core.model.LeagueDetail
import com.sportspot.app.core.model.MatchDetail
import com.sportspot.app.core.model.MatchEventType
import com.sportspot.app.core.model.MatchStage
import com.sportspot.app.core.model.MatchStatus
import com.sportspot.app.core.model.Side
import com.sportspot.app.core.model.Sport
import com.sportspot.app.core.navigation.ResultEntryRoute
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.api.EventRequest
import com.sportspot.app.core.network.api.PlayerStatRequest
import com.sportspot.app.core.network.api.ResultRequest
import com.sportspot.app.core.network.api.ScorePair
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.feature.leagues.components.boxScoreKeys
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** A football event being edited. [side] is the team of the player (an own goal counts for the other side). */
data class EventDraft(
    val key: Long,
    val type: MatchEventType,
    val side: Side,
    val playerId: String? = null,
    val assistId: String? = null,
    val minute: String = "",
)

/** One period (basketball) or set (volleyball, tennis, padel) as typed. */
data class ScoreRow(val home: String = "", val away: String = "") {
    val homeValue: Int? get() = home.toIntOrNull()
    val awayValue: Int? get() = away.toIntOrNull()
    val complete: Boolean get() = homeValue != null && awayValue != null
}

data class ResultForm(
    val homeScore: Int = 0,
    val awayScore: Int = 0,
    val penaltiesHome: Int = 0,
    val penaltiesAway: Int = 0,
    val events: List<EventDraft> = emptyList(),
    val rows: List<ScoreRow> = emptyList(),
    /** playerId -> statistic -> typed value */
    val stats: Map<String, Map<String, String>> = emptyMap(),
)

/** The scoring rules the form needs, read from the league settings. */
data class ScoringRules(
    val regulationPeriods: Int = 4,
    val setsToWin: Int = 3,
    val maxSets: Int = 5,
    val superTiebreak: Boolean = false,
)

data class ResultEntryUiState(
    val match: MatchDetail? = null,
    val rules: ScoringRules = ScoringRules(),
    val form: ResultForm = ResultForm(),
    val loading: Boolean = true,
    val loadError: AppError? = null,
    val saving: Boolean = false,
    val eventSheet: EventDraft? = null,
    val message: UiText? = null,
) {
    val sport: Sport? get() = match?.sport
    val knockout: Boolean get() = match?.stage == MatchStage.KNOCKOUT
    val needsPenalties: Boolean get() = sport == Sport.FOOTBALL && knockout && form.homeScore == form.awayScore

    val rowTotals: Pair<Int, Int>
        get() = form.rows.fold(0 to 0) { acc, row -> (acc.first + (row.homeValue ?: 0)) to (acc.second + (row.awayValue ?: 0)) }

    /** Sets won by each side, counting only complete, decided rows. */
    val setsWon: Pair<Int, Int>
        get() = form.rows.filter { it.complete && it.homeValue != it.awayValue }
            .fold(0 to 0) { acc, row -> if (row.homeValue!! > row.awayValue!!) (acc.first + 1) to acc.second else acc.first to (acc.second + 1) }

    /** Basketball: another overtime is needed while the score is level after every period. */
    val canAddOvertime: Boolean
        get() = form.rows.size >= rules.regulationPeriods && form.rows.all { it.complete } && rowTotals.first == rowTotals.second

    val canAddSet: Boolean
        get() = form.rows.size < rules.maxSets && form.rows.all { it.complete } && maxOf(setsWon.first, setsWon.second) < rules.setsToWin
}

@HiltViewModel
class ResultEntryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: LeagueRepository,
) : ViewModel() {

    private val matchId = savedStateHandle.toRoute<ResultEntryRoute>().matchId
    private val _state = MutableStateFlow(ResultEntryUiState())
    val state: StateFlow<ResultEntryUiState> = _state.asStateFlow()

    private val _saved = Channel<Unit>(Channel.BUFFERED)
    val saved = _saved.receiveAsFlow()
    private var nextKey = 1L

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(loading = true, loadError = null) }
        viewModelScope.launch {
            when (val result = repository.match(matchId)) {
                is ApiResult.Success -> {
                    val match = result.data
                    val league = repository.league(match.leagueId)
                    val rules = (league as? ApiResult.Success)?.data?.let(::rulesOf) ?: ScoringRules()
                    _state.update {
                        it.copy(match = match, rules = rules, form = initialForm(match, rules), loading = false)
                    }
                }
                is ApiResult.Failure -> _state.update { it.copy(loading = false, loadError = result.error) }
            }
        }
    }

    private fun rulesOf(league: LeagueDetail): ScoringRules = when (league.sport) {
        Sport.BASKETBALL -> ScoringRules(regulationPeriods = league.setting("periods") ?: 4)
        Sport.VOLLEYBALL -> {
            val bestOf = league.setting("best_of") ?: 5
            ScoringRules(setsToWin = bestOf / 2 + 1, maxSets = bestOf)
        }
        Sport.TENNIS, Sport.PADEL -> {
            val toWin = league.setting("sets_to_win") ?: 2
            ScoringRules(setsToWin = toWin, maxSets = toWin * 2 - 1, superTiebreak = league.settingText("final_set") == "super_tiebreak")
        }
        Sport.FOOTBALL -> ScoringRules()
    }

    /** Empty form for a new result, or the saved result for editing. */
    private fun initialForm(match: MatchDetail, rules: ScoringRules): ResultForm {
        val played = match.status == MatchStatus.COMPLETED && match.match.score.walkover == null
        val score = match.match.score
        return when (match.sport) {
            Sport.FOOTBALL -> ResultForm(
                homeScore = if (played) match.homeScore ?: 0 else 0,
                awayScore = if (played) match.awayScore ?: 0 else 0,
                penaltiesHome = score.penalties?.first ?: 0,
                penaltiesAway = score.penalties?.second ?: 0,
                events = if (played) {
                    match.events.map { e ->
                        EventDraft(
                            key = nextKey++,
                            type = e.type,
                            side = if (e.teamId == match.homeTeam?.id) Side.HOME else Side.AWAY,
                            playerId = e.playerId,
                            assistId = e.assistPlayerId,
                            minute = e.minute?.toString().orEmpty(),
                        )
                    }
                } else {
                    emptyList()
                },
            )
            Sport.BASKETBALL -> ResultForm(
                rows = if (played && score.periods.isNotEmpty()) {
                    score.periods.map { ScoreRow(it.first.toString(), it.second.toString()) }
                } else {
                    List(rules.regulationPeriods) { ScoreRow() }
                },
                stats = if (played) statsOf(match) else emptyMap(),
            )
            Sport.VOLLEYBALL, Sport.TENNIS, Sport.PADEL -> ResultForm(
                rows = if (played && score.sets.isNotEmpty()) {
                    score.sets.map { ScoreRow(it.first.toString(), it.second.toString()) }
                } else {
                    List(rules.setsToWin) { ScoreRow() }
                },
                stats = if (played) statsOf(match) else emptyMap(),
            )
        }
    }

    private fun statsOf(match: MatchDetail): Map<String, Map<String, String>> =
        match.playerStats.associate { line -> line.playerId to line.stats.mapValues { it.value.toString() } }

    // ------------------------------------------------------------ editing

    private fun edit(block: (ResultForm) -> ResultForm) = _state.update { it.copy(form = block(it.form)) }

    fun setScore(side: Side, value: Int) = edit {
        val v = value.coerceIn(0, 99)
        if (side == Side.HOME) it.copy(homeScore = v) else it.copy(awayScore = v)
    }

    fun setPenalties(side: Side, value: Int) = edit {
        val v = value.coerceIn(0, 50)
        if (side == Side.HOME) it.copy(penaltiesHome = v) else it.copy(penaltiesAway = v)
    }

    fun setRow(index: Int, side: Side, text: String) = edit { form ->
        val clean = text.filter(Char::isDigit).take(3)
        form.copy(rows = form.rows.mapIndexed { i, row -> if (i != index) row else if (side == Side.HOME) row.copy(home = clean) else row.copy(away = clean) })
    }

    fun addRow() = edit { it.copy(rows = it.rows + ScoreRow()) }

    fun removeLastRow() = edit { form ->
        val minimum = if (_state.value.sport == Sport.BASKETBALL) _state.value.rules.regulationPeriods else 1
        if (form.rows.size > minimum) form.copy(rows = form.rows.dropLast(1)) else form
    }

    fun setStat(playerId: String, key: String, text: String) = edit { form ->
        val clean = text.filter(Char::isDigit).take(3)
        val line = form.stats[playerId].orEmpty() + (key to clean)
        form.copy(stats = form.stats + (playerId to line))
    }

    fun newEvent(type: MatchEventType, side: Side) = _state.update { it.copy(eventSheet = EventDraft(key = 0, type = type, side = side)) }
    fun editEvent(event: EventDraft) = _state.update { it.copy(eventSheet = event) }
    fun closeEventSheet() = _state.update { it.copy(eventSheet = null) }

    fun saveEvent(event: EventDraft) = _state.update { s ->
        val events = if (event.key == 0L) {
            s.form.events + event.copy(key = nextKey++)
        } else {
            s.form.events.map { if (it.key == event.key) event else it }
        }.sortedBy { it.minute.toIntOrNull() ?: Int.MAX_VALUE }
        // Goals typed as events raise the score when it is lower, so both always agree.
        val (homeGoals, awayGoals) = goalsBySide(events)
        s.copy(
            eventSheet = null,
            form = s.form.copy(
                events = events,
                homeScore = maxOf(s.form.homeScore, homeGoals),
                awayScore = maxOf(s.form.awayScore, awayGoals),
            ),
        )
    }

    fun deleteEvent(event: EventDraft) = edit { it.copy(events = it.events.filterNot { e -> e.key == event.key }) }

    fun messageShown() = _state.update { it.copy(message = null) }

    // ------------------------------------------------------------ saving

    fun save() {
        val s = _state.value
        val match = s.match ?: return
        if (s.saving) return
        val request = buildRequest(s, match) ?: return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            when (val result = repository.submitResult(match.leagueId, match.id, request)) {
                is ApiResult.Success -> _saved.trySend(Unit)
                is ApiResult.Failure -> _state.update { it.copy(saving = false, message = UiText.Error(result.error)) }
            }
        }
    }

    private fun buildRequest(s: ResultEntryUiState, match: MatchDetail): ResultRequest? {
        val form = s.form
        val homeId = match.homeTeam?.id ?: return null
        val awayId = match.awayTeam?.id ?: return null
        return when (match.sport) {
            Sport.FOOTBALL -> {
                val (homeGoals, awayGoals) = goalsBySide(form.events)
                if (homeGoals > form.homeScore || awayGoals > form.awayScore) {
                    return fail(R.string.result_error_goals)
                }
                if (s.needsPenalties && form.penaltiesHome == form.penaltiesAway) return fail(R.string.result_error_penalties)
                ResultRequest(
                    homeScore = form.homeScore,
                    awayScore = form.awayScore,
                    penalties = if (s.needsPenalties) ScorePair(form.penaltiesHome, form.penaltiesAway) else null,
                    events = form.events.map { e ->
                        EventRequest(
                            type = e.type,
                            teamId = if (e.side == Side.HOME) homeId else awayId,
                            playerId = e.playerId,
                            assistPlayerId = e.assistId.takeIf { e.type == MatchEventType.GOAL },
                            minute = e.minute.toIntOrNull()?.coerceIn(0, 150),
                        )
                    },
                )
            }
            else -> {
                val rows = form.rows.filter { it.home.isNotEmpty() || it.away.isNotEmpty() }
                if (rows.isEmpty() || rows.any { !it.complete }) return fail(R.string.result_error_incomplete)
                val pairs = rows.map { ScorePair(it.homeValue!!, it.awayValue!!) }
                val keys = boxScoreKeys(match.sport)
                val stats = form.stats.mapNotNull { (playerId, values) ->
                    val numbers = values.filterKeys { it in keys }.mapValues { it.value.toIntOrNull() ?: 0 }.filterValues { it > 0 }
                    if (numbers.isEmpty()) null else PlayerStatRequest(playerId, numbers)
                }
                if (match.sport == Sport.BASKETBALL) {
                    ResultRequest(periods = pairs, playerStats = stats)
                } else {
                    ResultRequest(sets = pairs, playerStats = stats)
                }
            }
        }
    }

    private fun fail(message: Int): ResultRequest? {
        _state.update { it.copy(message = UiText.Res(message)) }
        return null
    }

    private fun goalsBySide(events: List<EventDraft>): Pair<Int, Int> {
        var home = 0
        var away = 0
        events.forEach { e ->
            val forSide = when (e.type) {
                MatchEventType.GOAL, MatchEventType.PENALTY_GOAL -> e.side
                MatchEventType.OWN_GOAL -> if (e.side == Side.HOME) Side.AWAY else Side.HOME
                else -> null
            }
            when (forSide) {
                Side.HOME -> home++
                Side.AWAY -> away++
                null -> Unit
            }
        }
        return home to away
    }
}
