package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.HistoriosCharacter
import com.example.model.StudentProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

private val Context.historiosDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "historios_3m_progress"
)

class ProgressRepository(private val context: Context) {

    private object Keys {
        val STUDENT_NAME = stringPreferencesKey("student_name")
        val CHARACTER = stringPreferencesKey("selected_character")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_VISIT_DAY = longPreferencesKey("last_visit_day")
        val XP = intPreferencesKey("xp")
        val GOLD_DINARS = intPreferencesKey("gold_dinars")
        val STARS = intPreferencesKey("stars")
        val IS_MUTED = booleanPreferencesKey("is_sound_muted")
        val COMPLETED_LESSONS = stringSetPreferencesKey("completed_lessons")
        val OPENED_CHESTS = stringSetPreferencesKey("opened_chests")
        val UNLOCKED_BADGES = stringSetPreferencesKey("unlocked_badges")
        val EXAM_SCORES = stringSetPreferencesKey("exam_scores_pairs")
        val BEST_SPEED_SCORE = intPreferencesKey("best_speed_score")
    }

    val progressFlow: Flow<StudentProgress> = context.historiosDataStore.data.map { prefs ->
        val characterName = prefs[Keys.CHARACTER] ?: HistoriosCharacter.HISTORIOS.name
        val character = HistoriosCharacter.entries.firstOrNull { it.name == characterName }
            ?: HistoriosCharacter.HISTORIOS

        val completedLessons = (prefs[Keys.COMPLETED_LESSONS] ?: emptySet())
            .mapNotNull { it.toIntOrNull() }
            .toSet()

        val examScores = (prefs[Keys.EXAM_SCORES] ?: emptySet())
            .mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) {
                    val score = parts[1].toIntOrNull()
                    if (score != null) parts[0] to score else null
                } else null
            }
            .toMap()

        StudentProgress(
            studentName = prefs[Keys.STUDENT_NAME]?.takeIf { it.isNotBlank() } ?: "بطل التاريخ",
            selectedCharacter = character,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            streakDays = (prefs[Keys.STREAK_DAYS] ?: 1).coerceAtLeast(1),
            xp = prefs[Keys.XP] ?: 0,
            goldDinars = prefs[Keys.GOLD_DINARS] ?: 50,
            stars = prefs[Keys.STARS] ?: 0,
            isSoundMuted = prefs[Keys.IS_MUTED] ?: false,
            completedLessonIds = completedLessons,
            openedChestIds = prefs[Keys.OPENED_CHESTS] ?: emptySet(),
            unlockedBadgeIds = prefs[Keys.UNLOCKED_BADGES] ?: emptySet(),
            bestExamScores = examScores,
            bestSpeedChallengeScore = prefs[Keys.BEST_SPEED_SCORE] ?: 0
        )
    }

    suspend fun saveProfile(name: String, character: HistoriosCharacter, markOnboardingDone: Boolean = true) {
        val today = currentEpochDay()
        context.historiosDataStore.edit { prefs ->
            prefs[Keys.STUDENT_NAME] = name.trim().ifEmpty { "بطل التاريخ" }
            prefs[Keys.CHARACTER] = character.name
            if (markOnboardingDone) {
                prefs[Keys.ONBOARDING_DONE] = true
            }
            updateStreakLocked(prefs, today)
        }
    }

    suspend fun touchDailyVisit() {
        val today = currentEpochDay()
        context.historiosDataStore.edit { prefs ->
            updateStreakLocked(prefs, today)
        }
    }

    suspend fun toggleSoundMuted(): Boolean {
        var newMuted = false
        context.historiosDataStore.edit { prefs ->
            newMuted = !(prefs[Keys.IS_MUTED] ?: false)
            prefs[Keys.IS_MUTED] = newMuted
        }
        return newMuted
    }

    suspend fun completeLesson(lessonId: Int, xpGain: Int, goldGain: Int, starsEarned: Int) {
        context.historiosDataStore.edit { prefs ->
            val currentCompleted = prefs[Keys.COMPLETED_LESSONS] ?: emptySet()
            val alreadyDone = currentCompleted.contains(lessonId.toString())
            prefs[Keys.COMPLETED_LESSONS] = currentCompleted + lessonId.toString()

            val effectiveXp = if (alreadyDone) xpGain / 2 else xpGain
            val effectiveGold = if (alreadyDone) goldGain / 2 else goldGain

            prefs[Keys.XP] = (prefs[Keys.XP] ?: 0) + effectiveXp
            prefs[Keys.GOLD_DINARS] = (prefs[Keys.GOLD_DINARS] ?: 50) + effectiveGold
            prefs[Keys.STARS] = (prefs[Keys.STARS] ?: 0) + starsEarned

            val badges = (prefs[Keys.UNLOCKED_BADGES] ?: emptySet()).toMutableSet()
            if (lessonId == 1) badges.add("badge_cartographer")
            if (lessonId == 2) badges.add("badge_founder")
            if (lessonId == 3) badges.add("badge_conqueror")
            if (lessonId == 4) badges.add("badge_diplomat")
            if ((currentCompleted + lessonId.toString()).size >= 4) {
                badges.add("badge_historian_master")
            }
            prefs[Keys.UNLOCKED_BADGES] = badges
        }
    }

    suspend fun openTreasureChest(chestId: String, bonusGold: Int, bonusXp: Int, badgeId: String): Boolean {
        var newlyOpened = false
        context.historiosDataStore.edit { prefs ->
            val opened = prefs[Keys.OPENED_CHESTS] ?: emptySet()
            if (!opened.contains(chestId)) {
                newlyOpened = true
                prefs[Keys.OPENED_CHESTS] = opened + chestId
                prefs[Keys.GOLD_DINARS] = (prefs[Keys.GOLD_DINARS] ?: 50) + bonusGold
                prefs[Keys.XP] = (prefs[Keys.XP] ?: 0) + bonusXp
                prefs[Keys.STARS] = (prefs[Keys.STARS] ?: 0) + 2
                prefs[Keys.UNLOCKED_BADGES] = (prefs[Keys.UNLOCKED_BADGES] ?: emptySet()) + badgeId
            }
        }
        return newlyOpened
    }

    suspend fun recordQuizReward(xpGain: Int, goldGain: Int, starsGain: Int, speedScore: Int? = null) {
        context.historiosDataStore.edit { prefs ->
            prefs[Keys.XP] = (prefs[Keys.XP] ?: 0) + xpGain
            prefs[Keys.GOLD_DINARS] = (prefs[Keys.GOLD_DINARS] ?: 50) + goldGain
            prefs[Keys.STARS] = (prefs[Keys.STARS] ?: 0) + starsGain
            if (speedScore != null) {
                val prev = prefs[Keys.BEST_SPEED_SCORE] ?: 0
                if (speedScore > prev) {
                    prefs[Keys.BEST_SPEED_SCORE] = speedScore
                }
                if (speedScore >= 6) {
                    prefs[Keys.UNLOCKED_BADGES] = (prefs[Keys.UNLOCKED_BADGES] ?: emptySet()) + "badge_speed_genius"
                }
            }
        }
    }

    suspend fun recordExamScore(examId: String, scoreOutOf20: Int) {
        context.historiosDataStore.edit { prefs ->
            val existingMap = (prefs[Keys.EXAM_SCORES] ?: emptySet())
                .mapNotNull { entry ->
                    val p = entry.split(":")
                    if (p.size == 2) p[1].toIntOrNull()?.let { p[0] to it } else null
                }
                .toMap()
                .toMutableMap()

            val prevBest = existingMap[examId] ?: 0
            if (scoreOutOf20 > prevBest) {
                existingMap[examId] = scoreOutOf20
            }
            prefs[Keys.EXAM_SCORES] = existingMap.entries.map { "${it.key}:${it.value}" }.toSet()
            prefs[Keys.XP] = (prefs[Keys.XP] ?: 0) + (scoreOutOf20 * 5)
            prefs[Keys.GOLD_DINARS] = (prefs[Keys.GOLD_DINARS] ?: 50) + (scoreOutOf20 * 3)
            prefs[Keys.STARS] = (prefs[Keys.STARS] ?: 0) + if (scoreOutOf20 >= 16) 3 else if (scoreOutOf20 >= 12) 2 else 1
            if (scoreOutOf20 >= 16) {
                prefs[Keys.UNLOCKED_BADGES] = (prefs[Keys.UNLOCKED_BADGES] ?: emptySet()) + "badge_exam_star"
            }
        }
    }

    private fun updateStreakLocked(prefs: androidx.datastore.preferences.core.MutablePreferences, today: Long) {
        val lastDay = prefs[Keys.LAST_VISIT_DAY] ?: 0L
        val currentStreak = prefs[Keys.STREAK_DAYS] ?: 1
        when {
            lastDay == 0L -> {
                prefs[Keys.STREAK_DAYS] = 1
                prefs[Keys.LAST_VISIT_DAY] = today
            }
            today == lastDay -> Unit
            today == lastDay + 1L -> {
                prefs[Keys.STREAK_DAYS] = currentStreak + 1
                prefs[Keys.LAST_VISIT_DAY] = today
            }
            else -> {
                prefs[Keys.STREAK_DAYS] = 1
                prefs[Keys.LAST_VISIT_DAY] = today
            }
        }
    }

    private fun currentEpochDay(): Long =
        TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
}
