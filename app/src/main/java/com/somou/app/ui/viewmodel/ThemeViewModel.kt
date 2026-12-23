package com.somou.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.somou.app.domain.model.SomouPaletteId
import com.somou.app.domain.model.ThemeAppearance
import com.somou.app.domain.model.ThemePreference
import com.somou.app.domain.repository.ThemeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val themeRepository: ThemeRepository
) : ViewModel() {

    val themePreference: StateFlow<ThemePreference> = themeRepository.themePreference
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ThemePreference()
        )

    fun setAppearance(appearance: ThemeAppearance) {
        viewModelScope.launch {
            themeRepository.setAppearance(appearance)
        }
    }

    fun toggleLightDark(currentlyDark: Boolean) {
        val next = if (currentlyDark) ThemeAppearance.LIGHT else ThemeAppearance.DARK
        setAppearance(next)
    }

    fun setPalette(paletteId: SomouPaletteId) {
        viewModelScope.launch {
            themeRepository.setPalette(paletteId)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            themeRepository.setHapticsEnabled(enabled)
        }
    }
}
