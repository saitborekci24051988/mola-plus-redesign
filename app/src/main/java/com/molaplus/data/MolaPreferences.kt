package com.molaplus.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.molaplus.ui.settings.SteeringKeyAction
import com.molaplus.ui.theme.MolaPalette
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.molaDataStore by preferencesDataStore(name = "mola_plus_prefs")

data class MolaUserPrefs(
    val accentColorArgb: Int = MolaPalette.DefaultCopper.primary.toArgb(),
    val useMiles: Boolean = false,
    val drivingAlertsEnabled: Boolean = true,
    val steeringKeyAction: SteeringKeyAction = SteeringKeyAction.NEXT,
    val lastRadioStation: String = "Son dinlenen radyo hazır"
) {
    val accentColor: Color get() = Color(accentColorArgb)
}

class MolaPreferencesRepository(private val context: Context) {

    private object Keys {
        val ACCENT_COLOR = intPreferencesKey("accent_color_argb")
        val USE_MILES = booleanPreferencesKey("use_miles")
        val DRIVING_ALERTS = booleanPreferencesKey("driving_alerts_enabled")
        val STEERING_ACTION = stringPreferencesKey("steering_key_action")
        val LAST_RADIO = stringPreferencesKey("last_radio_station")
    }

    val prefsFlow: Flow<MolaUserPrefs> = context.molaDataStore.data.map { prefs ->
        val actionName = prefs[Keys.STEERING_ACTION] ?: SteeringKeyAction.NEXT.name
        val parsedAction = SteeringKeyAction.entries.firstOrNull { it.name == actionName }
            ?: SteeringKeyAction.NEXT

        MolaUserPrefs(
            accentColorArgb = prefs[Keys.ACCENT_COLOR] ?: MolaPalette.DefaultCopper.primary.toArgb(),
            useMiles = prefs[Keys.USE_MILES] ?: false,
            drivingAlertsEnabled = prefs[Keys.DRIVING_ALERTS] ?: true,
            steeringKeyAction = parsedAction,
            lastRadioStation = prefs[Keys.LAST_RADIO] ?: "Son dinlenen radyo hazır"
        )
    }

    suspend fun setAccentColor(color: Color) {
        context.molaDataStore.edit { it[Keys.ACCENT_COLOR] = color.toArgb() }
    }

    suspend fun setUseMiles(useMiles: Boolean) {
        context.molaDataStore.edit { it[Keys.USE_MILES] = useMiles }
    }

    suspend fun setDrivingAlerts(enabled: Boolean) {
        context.molaDataStore.edit { it[Keys.DRIVING_ALERTS] = enabled }
    }

    suspend fun setSteeringKeyAction(action: SteeringKeyAction) {
        context.molaDataStore.edit { it[Keys.STEERING_ACTION] = action.name }
    }

    suspend fun setLastRadioStation(name: String) {
        context.molaDataStore.edit { it[Keys.LAST_RADIO] = name }
    }
}
