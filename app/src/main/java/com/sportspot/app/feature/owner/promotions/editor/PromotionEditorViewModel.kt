package com.sportspot.app.feature.owner.promotions.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.R
import com.sportspot.app.core.data.OwnerRepository
import com.sportspot.app.core.data.PromotionRepository
import com.sportspot.app.core.model.DiscountType
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.PromotionKind
import com.sportspot.app.core.navigation.PromotionEditorRoute
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.ui.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class PromotionEditorUiState(
    val isNew: Boolean,
    val draft: PromotionDraft,
    val today: LocalDate,
    val currency: String = "EUR",
    val fields: List<FieldInfo> = emptyList(),
    /** People already used it: the code (and the kind) can't change any more. */
    val used: Boolean = false,
    val errors: Map<String, Int> = emptyMap(),
    val loading: Boolean = false,
    val loadError: AppError? = null,
    val saving: Boolean = false,
    val message: UiText? = null,
)

@HiltViewModel
class PromotionEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val owner: OwnerRepository,
    private val promotions: PromotionRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<PromotionEditorRoute>()
    private val company = owner.companies.value?.firstOrNull { it.id == route.companyId }
    private val today = company?.timezone?.let { runCatching { LocalDate.now(ZoneId.of(it)) }.getOrNull() } ?: LocalDate.now()

    private val _state = MutableStateFlow(
        PromotionEditorUiState(
            isNew = route.promotionId == null,
            draft = PromotionDraft(startsOn = today),
            today = today,
            currency = company?.currency ?: "EUR",
            fields = company?.fields.orEmpty().filter { it.isActive },
            loading = route.promotionId != null,
        ),
    )
    val state: StateFlow<PromotionEditorUiState> = _state.asStateFlow()

    private val _saved = Channel<String>(Channel.BUFFERED)
    /** The saved promotion's id. */
    val saved = _saved.receiveAsFlow()

    init {
        load()
    }

    fun load() {
        val id = route.promotionId ?: return
        _state.update { it.copy(loading = true, loadError = null) }
        viewModelScope.launch {
            when (val result = promotions.get(id)) {
                is ApiResult.Success -> _state.update {
                    val p = result.data.promotion
                    it.copy(loading = false, draft = PromotionDraft.from(p), used = p.uses > 0 || result.data.bookings > 0)
                }
                is ApiResult.Failure -> _state.update { it.copy(loading = false, loadError = result.error) }
            }
        }
    }

    fun edit(block: (PromotionDraft) -> PromotionDraft) = _state.update { it.copy(draft = block(it.draft), errors = emptyMap()) }

    fun selectKind(kind: PromotionKind) = edit { d ->
        // Start a new code with a random one: easy to share, hard to guess. The owner can type their own.
        d.copy(kind = kind, code = if (kind == PromotionKind.CODE && d.code.isBlank()) PromotionDraft.generateCode() else d.code)
    }

    fun selectDiscountType(type: DiscountType) = edit { it.copy(discountType = type, value = "") }

    fun generateCode() = edit { it.copy(code = PromotionDraft.generateCode()) }

    fun toggleField(id: String) = edit { d -> d.copy(fieldIds = if (id in d.fieldIds) d.fieldIds - id else d.fieldIds + id) }

    fun allFields() = edit { it.copy(fieldIds = emptySet()) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val errors = s.draft.validate(s.today)
        if (errors.isNotEmpty()) {
            _state.update { it.copy(errors = errors) }
            return
        }
        val body = s.draft.toRequest()
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            val result = route.promotionId?.let { promotions.update(it, body) } ?: promotions.create(route.companyId, body)
            when (result) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false) }
                    _saved.trySend(result.data.id)
                }
                is ApiResult.Failure -> _state.update {
                    val error = result.error
                    // A taken code belongs next to the code box, not in a snackbar.
                    if (error is AppError.Api && error.code == "code_taken") {
                        it.copy(saving = false, errors = mapOf(PromotionDraft.CODE to R.string.error_code_taken))
                    } else {
                        it.copy(saving = false, message = UiText.Error(error))
                    }
                }
            }
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }
}
