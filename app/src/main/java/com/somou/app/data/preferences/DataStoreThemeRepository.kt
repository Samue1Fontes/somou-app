package com.somou.app.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.somou.app.domain.model.SomouPaletteId
import com.somou.app.domain.model.ThemeAppearance
import com.somou.app.domain.model.ThemePreference
import com.somou.app.domain.repository.ThemeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreThemeRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : ThemeRepository {

    private object Keys {
        val APPEARANCE = stringPreferencesKey("theme_appearance")
        val PALETTE = stringPreferencesKey("theme_palette")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
    }

    override val themePreference: Flow<ThemePreference> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs ->
            val appearance = prefs[Keys.APPEARANCE]
                ?.let { raw -> ThemeAppearance.entries.firstOrNull { it.name == raw } }
                ?: ThemeAppearance.SYSTEM
            val palette = SomouPaletteId.fromStorageName(prefs[Keys.PALETTE])
            val haptics = prefs[Keys.HAPTICS] ?: true
            ThemePreference(
                appearance = appearance,
                selectedPalette = palette,
                hapticsEnabled = haptics
            )
        }

    override suspend fun setAppearance(appearance: ThemeAppearance) {
        dataStore.edit { prefs ->
            prefs[Keys.APPEARANCE] = appearance.name
        }
    }

    override suspend fun setPalette(paletteId: SomouPaletteId?) {
        dataStore.edit { prefs ->
            if (paletteId == null) {
                prefs.remove(Keys.PALETTE)
            } else {
                prefs[Keys.PALETTE] = paletteId.name
            }
        }
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.HAPTICS] = enabled
        }
    }
}
