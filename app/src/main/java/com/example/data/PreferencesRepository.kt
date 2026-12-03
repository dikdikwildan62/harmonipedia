package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "harmonipedia_prefs")

data class UserProgressPrefs(
    val bestQuizScore: Int = 0,
    val totalQuizAnswered: Int = 0,
    val totalQuizCorrect: Int = 0,
    val completedChapterIds: Set<String> = emptySet(),
    val darkModeOverride: Boolean? = null
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val BEST_QUIZ_SCORE = intPreferencesKey("best_quiz_score")
        val TOTAL_QUIZ_ANSWERED = intPreferencesKey("total_quiz_answered")
        val TOTAL_QUIZ_CORRECT = intPreferencesKey("total_quiz_correct")
        val COMPLETED_CHAPTERS = stringSetPreferencesKey("completed_chapters")
        val DARK_MODE_OVERRIDE = booleanPreferencesKey("dark_mode_override")
    }

    val userProgress: Flow<UserProgressPrefs> = context.dataStore.data.map { prefs ->
        UserProgressPrefs(
            bestQuizScore = prefs[Keys.BEST_QUIZ_SCORE] ?: 0,
            totalQuizAnswered = prefs[Keys.TOTAL_QUIZ_ANSWERED] ?: 0,
            totalQuizCorrect = prefs[Keys.TOTAL_QUIZ_CORRECT] ?: 0,
            completedChapterIds = prefs[Keys.COMPLETED_CHAPTERS] ?: emptySet(),
            darkModeOverride = prefs[Keys.DARK_MODE_OVERRIDE]
        )
    }

    suspend fun recordQuizResult(score: Int, answeredIncrement: Int, correctIncrement: Int) {
        context.dataStore.edit { prefs ->
            val currentBest = prefs[Keys.BEST_QUIZ_SCORE] ?: 0
            if (score > currentBest) {
                prefs[Keys.BEST_QUIZ_SCORE] = score
            }
            prefs[Keys.TOTAL_QUIZ_ANSWERED] = (prefs[Keys.TOTAL_QUIZ_ANSWERED] ?: 0) + answeredIncrement
            prefs[Keys.TOTAL_QUIZ_CORRECT] = (prefs[Keys.TOTAL_QUIZ_CORRECT] ?: 0) + correctIncrement
        }
    }

    suspend fun toggleChapterCompleted(chapterId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_CHAPTERS] ?: emptySet()
            prefs[Keys.COMPLETED_CHAPTERS] = if (chapterId in current) {
                current - chapterId
            } else {
                current + chapterId
            }
        }
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE_OVERRIDE] = isDark
        }
    }
}
