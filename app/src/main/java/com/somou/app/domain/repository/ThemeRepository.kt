package com.somou.app.domain.repository

import com.somou.app.domain.model.SomouPaletteId
import com.somou.app.domain.model.ThemeAppearance
import com.somou.app.domain.model.ThemePreference
import kotlinx.coroutines.flow.Flow

interface ThemeRepository {
    val themePreference: Flow<ThemePreference>

    suspend fun setAppearance(appearance: ThemeAppearance)
    suspend fun setPalette(paletteId: SomouPaletteId?)
    suspend fun setHapticsEnabled(enabled: Boolean)
}
