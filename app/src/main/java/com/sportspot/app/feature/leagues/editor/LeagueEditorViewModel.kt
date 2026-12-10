package com.sportspot.app.feature.leagues.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.R
import com.sportspot.app.core.data.LeagueRepository
import com.sportspot.app.core.data.OwnerRepository
import com.sportspot.app.core.model.CompanyDetail
import com.sportspot.app.core.model.LeagueDetail
import com.sportspot.app.core.model.LeagueFormat
import com.sportspot.app.core.model.Sport
import com.sportspot.app.core.navigation.LeagueEditorRoute
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.api.LeagueCreateRequest
import com.sportspot.app.core.network.api.LeagueUpdateRequest
import com.sportspot.app.core.network.getOrNull
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.ui.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

/** The app-wide team ceiling (the server enforces it too). */
const val MAX_TEAMS = 32
private const val DEFAULT_MAX_TEAMS = 8

data class LeagueForm(
    val name: String = "",
    val season: String = "",
    val description: String = "",
    val sport: Sport = Sport.FOOTBALL,
    val format: LeagueFormat = LeagueFormat.ROUND_ROBIN,
    val isPublic: Boolean = true,
    val companyId: String? = null,
    /** Whether the organizer caps the number of teams, and the cap. */
    val limitTeams: Boolean = false,
    val maxTeams: Int = DEFAULT_MAX_TEAMS,
    val settings: LeagueSettingsForm = LeagueSettingsForm(),
) {
    companion object {
        fun from(league: LeagueDetail) = LeagueForm(
            name = league.name,
            season = league.season.orEmpty(),
            description = league.description.orEmpty(),
            sport = league.sport,
            format = league.format,
            isPublic = league.isPublic,
            companyId = league.company?.id,
            limitTeams = league.maxTeams != null,
            maxTeams = league.maxTeams ?: maxOf(DEFAULT_MAX_TEAMS, league.teamCount),
            settings = LeagueSettingsForm.from(league),
        )
    }
}

data class LeagueEditorUiState(
    val leagueId: String? = null,
    val league: LeagueDetail? = null,
    val form: LeagueForm = LeagueForm(),
    /** Venues the user owns; a league can be hosted at one of them. */
    val venues: List<CompanyDetail> = emptyList(),
    val nameError: Int? = null,
    val loading: Boolean = false,
    val loadError: AppError? = null,
    val saving: Boolean = false,
    val message: UiText? = null,
) {
    val isNew: Boolean get() = leagueId == null

    /** The fixture format is fixed once a schedule exists (the server enforces the same). */
    /** The limit can't go below the teams already in the league. */
    val minTeams: Int get() = maxOf(2, league?.teamCount ?: 0)

    val formatLocked: Boolean get() = league?.hasSchedule == true

    /** How matches are scored is fixed once a result is in. Standings points can always change. */
    val scoringLocked: Boolean get() = league?.hasResults == true
}

@HiltViewModel
class LeagueEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: LeagueRepository,
    private val ownerRepository: OwnerRepository,
    private val session: SessionManager,
) : ViewModel() {

    private val leagueId = savedStateHandle.toRoute<LeagueEditorRoute>().leagueId
    private val _state = MutableStateFlow(LeagueEditorUiState(leagueId = leagueId, loading = leagueId != null))
    val state: StateFlow<LeagueEditorUiState> = _state.asStateFlow()

    private val _saved = Channel<String>(Channel.BUFFERED)

    /** Emits the league id after a successful save. */
    val saved = _saved.receiveAsFlow()

    init {
        if (leagueId != null) load()
        loadVenues()
    }

    fun load() {
        val id = leagueId ?: return
        _state.update { it.copy(loading = true, loadError = null) }
        viewModelScope.launch {
            when (val result = repository.league(id)) {
                is ApiResult.Success -> _state.update {
                    it.copy(loading = false, league = result.data, form = LeagueForm.from(result.data))
                }
                is ApiResult.Failure -> _state.update { it.copy(loading = false, loadError = result.error) }
            }
        }
    }

    private fun loadVenues() {
        if (session.currentUser?.isOwner != true) return
        viewModelScope.launch {
            val companies = ownerRepository.companies.value ?: ownerRepository.refreshCompanies().getOrNull()
            _state.update { s -> s.copy(venues = companies.orEmpty().filter { it.isActive || it.id == s.form.companyId }) }
        }
    }

    fun edit(block: (LeagueForm) -> LeagueForm) = _state.update { it.copy(form = block(it.form), nameError = null) }
    fun editSettings(block: (LeagueSettingsForm) -> LeagueSettingsForm) = edit { it.copy(settings = block(it.settings)) }
    fun messageShown() = _state.update { it.copy(message = null) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val form = s.form
        val name = form.name.trim()
        if (name.length < 2) {
            _state.update { it.copy(nameError = R.string.league_error_name) }
            return
        }
        val season = form.season.trim().ifEmpty { null }
        val description = form.description.trim().ifEmpty { null }
        val settings = form.settings.toJson(form.sport)
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            val result = if (leagueId == null) {
                repository.create(
                    LeagueCreateRequest(
                        name = name,
                        season = season,
                        description = description,
                        sport = form.sport,
                        format = form.format,
                        isPublic = form.isPublic,
                        companyId = form.companyId,
                        maxTeams = form.maxTeams.takeIf { form.limitTeams },
                        timezone = ZoneId.systemDefault().id,
                        settings = settings,
                    ),
                )
            } else {
                repository.update(
                    leagueId,
                    LeagueUpdateRequest(
                        name = name,
                        season = season,
                        description = description,
                        isPublic = form.isPublic,
                        companyId = form.companyId,
                        maxTeams = form.maxTeams.takeIf { form.limitTeams },
                        settings = settings,
                    ),
                )
            }
            when (result) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false, league = result.data) }
                    _saved.trySend(result.data.id)
                }
                is ApiResult.Failure -> _state.update { it.copy(saving = false, message = UiText.Error(result.error)) }
            }
        }
    }
}
