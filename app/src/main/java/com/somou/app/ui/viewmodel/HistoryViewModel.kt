package com.somou.app.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.somou.app.domain.model.CartGroup
import com.somou.app.domain.model.TripSummary
import com.somou.app.domain.repository.ShoppingRepository
import com.somou.app.domain.util.CartGrouper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class HistoryTripDetailState(
    val summary: TripSummary,
    val groups: List<CartGroup>
)

@Immutable
data class HistoryUiState(
    val trips: List<TripSummary> = emptyList(),
    val selectedTripDetail: HistoryTripDetailState? = null
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val shoppingRepository: ShoppingRepository
) : ViewModel() {

    private val selectedTripId = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val selectedTripItems = selectedTripId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else shoppingRepository.observeItemsForTrip(id)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val selectedTripPrefs = selectedTripId.flatMapLatest { id ->
        if (id == null) flowOf(emptyMap()) else shoppingRepository.observeGroupPreferencesForTrip(id)
    }

    val uiState: StateFlow<HistoryUiState> = combine(
        shoppingRepository.observeHistory(),
        selectedTripId,
        selectedTripItems,
        selectedTripPrefs
    ) { trips, selectedId, items, prefs ->
        val detail = if (selectedId != null) {
            val summary = trips.firstOrNull { it.id == selectedId }
            summary?.let {
                HistoryTripDetailState(
                    summary = it,
                    groups = CartGrouper.groupItems(items, prefs)
                )
            }
        } else {
            null
        }
        HistoryUiState(
            trips = trips,
            selectedTripDetail = detail
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HistoryUiState()
    )

    fun openTrip(tripId: Long) {
        selectedTripId.value = tripId
    }

    fun closeTripDetail() {
        selectedTripId.value = null
    }

    fun deleteTrip(tripId: Long) {
        if (selectedTripId.value == tripId) {
            selectedTripId.value = null
        }
        viewModelScope.launch {
            shoppingRepository.deleteTripFromHistory(tripId)
        }
    }
}
