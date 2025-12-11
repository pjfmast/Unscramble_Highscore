// todo - can be removed when Kotlin 2.3 is released
@file:OptIn(ExperimentalTime::class)

package avd.fsa.unscramblehighscore.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.time.Instant
// todo - can be removed when Kotlin 2.3 is released
import kotlin.time.ExperimentalTime


// Create a DataStore instance using the preferencesDataStore delegate, with the Context as
// receiver.
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "unscramble_datastore"
)

data class HighScoreData(
    val highscorePoints: Int = 0,
    val highscoreDateTime: Instant = Clock.System.now()
)

class HighScoreDataStore(private val dataStore: DataStore<Preferences>) {
    private val HIGH_SCORE_VALUE = intPreferencesKey("saved_high_score_value")
    private val HIGH_SCORE_DATETIME = stringPreferencesKey("saved_high_score_datetime")

    val readFromDataStore: Flow<HighScoreData> = dataStore.data
        .catch {
            if (it is IOException) {
                it.printStackTrace()
                emit(emptyPreferences())
            } else {
                throw it
            }
        }
        .map { preferences ->
            val highscorePoints = preferences[HIGH_SCORE_VALUE] ?: 0
            val highscoreDateTimeString = preferences[HIGH_SCORE_DATETIME]
            val highscoreDateTime = if (highscoreDateTimeString != null) {
                Instant.parse(highscoreDateTimeString)
            } else {
                Clock.System.now()
            }
            HighScoreData(
                // On the first run of the app, we will return a high_score value of 0 by default
                highscorePoints,
                highscoreDateTime
            )
        }

    suspend fun saveToDataStore(newHighScore: Int) {
        dataStore.edit { preferences ->
            preferences[HIGH_SCORE_DATETIME] = Clock.System.now().toString()
            preferences[HIGH_SCORE_VALUE] = newHighScore
        }
    }

    suspend fun clearDataStore() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }

}