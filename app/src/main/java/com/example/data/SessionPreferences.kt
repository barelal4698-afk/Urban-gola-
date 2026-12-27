package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.urbanGolaPrefs by preferencesDataStore(name = "urban_gola_session")

data class SessionState(
    val customerMobile: String? = null,
    val adminMobile: String? = null,
    val darkTheme: Boolean = false,
)

class SessionPreferences(private val context: Context) {
    private val keyCustomerMobile = stringPreferencesKey("customer_mobile")
    private val keyAdminMobile = stringPreferencesKey("admin_mobile")
    private val keyDarkTheme = booleanPreferencesKey("dark_theme")

    val sessionFlow: Flow<SessionState> = context.urbanGolaPrefs.data.map { prefs ->
        SessionState(
            customerMobile = prefs[keyCustomerMobile],
            adminMobile = prefs[keyAdminMobile],
            darkTheme = prefs[keyDarkTheme] ?: false,
        )
    }

    suspend fun setCustomerMobile(mobile: String?) {
        context.urbanGolaPrefs.edit { prefs ->
            if (mobile.isNullOrBlank()) prefs.remove(keyCustomerMobile)
            else prefs[keyCustomerMobile] = mobile
        }
    }

    suspend fun setAdminMobile(mobile: String?) {
        context.urbanGolaPrefs.edit { prefs ->
            if (mobile.isNullOrBlank()) prefs.remove(keyAdminMobile)
            else prefs[keyAdminMobile] = mobile
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.urbanGolaPrefs.edit { prefs ->
            prefs[keyDarkTheme] = enabled
        }
    }
}
