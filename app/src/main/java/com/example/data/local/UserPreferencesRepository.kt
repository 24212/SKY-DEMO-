package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CurrencyOption
import com.example.data.model.UserPreferences
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.smartSpendDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "smartspend_preferences"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val ACCOUNT_LABEL = stringPreferencesKey("account_label")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val HAS_SEEDED_SAMPLE = booleanPreferencesKey("has_seeded_sample_data")
    }

    val userPreferences: Flow<UserPreferences> = context.smartSpendDataStore.data.map { prefs ->
        UserPreferences(
            userName = prefs[Keys.USER_NAME] ?: "Aarav Sharma",
            userEmail = prefs[Keys.USER_EMAIL] ?: "aarav.sharma@smartspend.app",
            accountLabel = prefs[Keys.ACCOUNT_LABEL] ?: "Personal Wealth Workspace",
            currencyCode = prefs[Keys.CURRENCY_CODE] ?: CurrencyOption.INR.code,
            themeModeId = prefs[Keys.THEME_MODE] ?: AppThemeMode.DARK_NAVY.id,
            hasSeededSampleData = prefs[Keys.HAS_SEEDED_SAMPLE] ?: false
        )
    }

    suspend fun updateProfile(name: String, email: String, accountLabel: String) {
        context.smartSpendDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name.trim()
            prefs[Keys.USER_EMAIL] = email.trim()
            prefs[Keys.ACCOUNT_LABEL] = accountLabel.trim()
        }
    }

    suspend fun updateCurrency(currencyCode: String) {
        context.smartSpendDataStore.edit { prefs ->
            prefs[Keys.CURRENCY_CODE] = currencyCode
        }
    }

    suspend fun updateThemeMode(themeModeId: String) {
        context.smartSpendDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeModeId
        }
    }

    suspend fun markSampleDataSeeded(seeded: Boolean) {
        context.smartSpendDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEDED_SAMPLE] = seeded
        }
    }
}
