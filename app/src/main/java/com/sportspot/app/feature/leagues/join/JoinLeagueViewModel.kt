package com.sportspot.app.feature.leagues.join

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.core.data.LeagueRepository
import com.sportspot.app.core.model.JoinRequestPlayer
import com.sportspot.app.core.model.LeagueDetail
import com.sportspot.app.core.navigation.JoinLeagueRoute
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.api.JoinRequestCreate
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.feature.leagues.components.PhonePattern
import com.sportspot.app.feature.leagues.components.ShortNamePattern
import com.sportspot.app.feature.leagues.components.TeamPalette
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** A player typed into the request; [key] keeps rows stable while they are added and removed. */
data class PlayerDraft(val key: Int, val name: String = "", val number: String = "")

data class JoinForm(
    val teamName: String = "",
    val shortName: String = "",
    val color: String = TeamPalette.first(),
    val phone: String = "",
    val message: String = "",
    val players: List<PlayerDraft> = listOf(PlayerDraft(0)),
) {
    val teamNameError: Boolean get() = teamName.isBlank()
    val shortNameError: Boolean get() = shortName.isNotBlank() && !ShortNamePattern.matches(shortName.trim())
    val phoneError: Boolean get() = phone.isNotBlank() && !PhonePattern.matches(phone.trim())

    /** Shirt numbers that appear twice. */
    val duplicateNumbers: Set<String>
        get() = players.mapNotNull { it.number.trim().ifBlank { null } }.groupingBy { it }.eachCount().filterValues { it > 1 }.keys

    val isValid: Boolean get() = !teamNameError && !shortNameError && !phoneError && duplicateNumbers.isEmpty()

    fun toRequest() = JoinRequestCreate(
        teamName = teamName.trim(),
        shortName = shortName.trim().ifBlank { null },
        color = color,
        contactPhone = phone.trim().ifBlank { null },
        message = message.trim().ifBlank { null },
        players = players.filter { it.name.isNotBlank() }.map { JoinRequestPlayer(it.name.trim(), it.number.toIntOrNull()) },
    )
}

data class JoinLeagueUiState(
    val league: LeagueDetail? = null,
    val loading: Boolean = true,
    val loadError: AppError? = null,
    val form: JoinForm = JoinForm(),
    val showErrors: Boolean = false,
    val busy: Boolean = false,
    val message: UiText? = null,
)

@HiltViewModel
class JoinLeagueViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: LeagueRepository,
    session: SessionManager,
) : ViewModel() {

    private val leagueId = savedStateHandle.toRoute<JoinLeagueRoute>().leagueId
    private val _state = MutableStateFlow(
        // The person asking is usually the one to call: start with the phone on their account.
        JoinLeagueUiState(form = JoinForm(phone = session.currentUser?.phone.orEmpty())),
    )
    val state: StateFlow<JoinLeagueUiState> = _state.asStateFlow()

    private val _sent = Channel<Unit>(Channel.BUFFERED)
    val sent = _sent.receiveAsFlow()

    private var nextKey = 1

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(loading = true, loadError = null) }
        viewModelScope.launch {
            when (val result = repository.league(leagueId)) {
                is ApiResult.Success -> _state.update { it.copy(league = result.data, loading = false) }
                is ApiResult.Failure -> _state.update { it.copy(loading = false, loadError = result.error) }
            }
        }
    }

    fun edit(change: (JoinForm) -> JoinForm) = _state.update { it.copy(form = change(it.form)) }

    fun addPlayer() = edit { form ->
        if (form.players.size >= MAX_PLAYERS) form else form.copy(players = form.players + PlayerDraft(nextKey++))
    }

    fun updatePlayer(draft: PlayerDraft) = edit { form ->
        form.copy(players = form.players.map { if (it.key == draft.key) draft else it })
    }

    fun removePlayer(key: Int) = edit { form ->
        val left = form.players.filterNot { it.key == key }
        form.copy(players = left.ifEmpty { listOf(PlayerDraft(nextKey++)) })
    }

    fun messageShown() = _state.update { it.copy(message = null) }

    fun send() {
        val s = _state.value
        if (s.busy) return
        if (!s.form.isValid) {
            _state.update { it.copy(showErrors = true) }
            return
        }
        _state.update { it.copy(busy = true, showErrors = true) }
        viewModelScope.launch {
            when (val result = repository.requestToJoin(leagueId, s.form.toRequest())) {
                is ApiResult.Success -> _sent.trySend(Unit)
                is ApiResult.Failure -> _state.update { it.copy(busy = false, message = UiText.Error(result.error)) }
            }
        }
    }

    companion object {
        const val MAX_PLAYERS = 40
    }
}
