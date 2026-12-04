package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.CharacterVoiceManager
import com.example.audio.SoundEffectsManager
import com.example.audio.SpeechUiState
import com.example.data.ProgressRepository
import com.example.model.HistoriosCharacter
import com.example.model.MainTab
import com.example.model.StudentProgress
import com.example.model.TreasureChest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RewardPopupData(
    val title: String,
    val subtitle: String,
    val goldEarned: Int,
    val xpEarned: Int,
    val badgeTitle: String? = null
)

class HistoriosViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProgressRepository(application.applicationContext)
    val sfx = SoundEffectsManager()
    val voiceManager = CharacterVoiceManager(application.applicationContext)

    val progress: StateFlow<StudentProgress> = repository.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = StudentProgress()
    )

    val speechState: StateFlow<SpeechUiState> = voiceManager.speechState

    private val _isSplashDone = MutableStateFlow(false)
    val isSplashDone: StateFlow<Boolean> = _isSplashDone.asStateFlow()

    private val _selectedTab = MutableStateFlow(MainTab.PATH)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _activeLessonId = MutableStateFlow<Int?>(null)
    val activeLessonId: StateFlow<Int?> = _activeLessonId.asStateFlow()

    private val _showProfileSheet = MutableStateFlow(false)
    val showProfileSheet: StateFlow<Boolean> = _showProfileSheet.asStateFlow()

    private val _confettiBurstId = MutableStateFlow(0)
    val confettiBurstId: StateFlow<Int> = _confettiBurstId.asStateFlow()

    private val _rewardPopup = MutableStateFlow<RewardPopupData?>(null)
    val rewardPopup: StateFlow<RewardPopupData?> = _rewardPopup.asStateFlow()

    init {
        viewModelScope.launch {
            repository.touchDailyVisit()
        }
        viewModelScope.launch {
            progress.collect { state ->
                sfx.isMuted = state.isSoundMuted
                voiceManager.isMuted = state.isSoundMuted
            }
        }
    }

    fun finishSplash() {
        _isSplashDone.value = true
    }

    fun completeOnboarding(name: String, character: HistoriosCharacter, playWelcome: Boolean = true) {
        sfx.playClick()
        viewModelScope.launch {
            repository.saveProfile(name, character, markOnboardingDone = true)
            if (playWelcome) {
                voiceManager.speak(
                    HistoriosCharacter.HISTORIOS,
                    HistoriosCharacter.HISTORIOS.greetingLine
                )
            }
        }
    }

    fun updateProfile(name: String, character: HistoriosCharacter) {
        sfx.playClick()
        viewModelScope.launch {
            repository.saveProfile(name, character, markOnboardingDone = true)
        }
    }

    fun selectTab(tab: MainTab) {
        if (_selectedTab.value != tab) {
            sfx.playClick()
            voiceManager.stop()
            _selectedTab.value = tab
            _activeLessonId.value = null
        }
    }

    fun openLesson(lessonId: Int) {
        sfx.playClick()
        voiceManager.stop()
        _activeLessonId.value = lessonId
    }

    fun closeLesson() {
        sfx.playClick()
        voiceManager.stop()
        _activeLessonId.value = null
    }

    fun setProfileSheetVisible(visible: Boolean) {
        sfx.playClick()
        _showProfileSheet.value = visible
    }

    fun toggleMute() {
        viewModelScope.launch {
            val muted = repository.toggleSoundMuted()
            sfx.isMuted = muted
            voiceManager.isMuted = muted
            if (!muted) {
                sfx.playClick()
            }
        }
    }

    fun speak(character: HistoriosCharacter, text: String) {
        voiceManager.speak(character, text)
    }

    fun stopSpeaking() {
        voiceManager.stop()
    }

    fun triggerConfetti() {
        _confettiBurstId.value = _confettiBurstId.value + 1
    }

    fun dismissRewardPopup() {
        sfx.playClick()
        _rewardPopup.value = null
    }

    fun onLessonCompleted(lessonId: Int, lessonTitle: String, xpGain: Int, goldGain: Int, starsEarned: Int) {
        sfx.playCelebration()
        triggerConfetti()
        viewModelScope.launch {
            repository.completeLesson(lessonId, xpGain, goldGain, starsEarned)
            _rewardPopup.value = RewardPopupData(
                title = "أحسنت! أتممت الدرس بنجاح 🎉",
                subtitle = lessonTitle,
                goldEarned = goldGain,
                xpEarned = xpGain,
                badgeTitle = when (lessonId) {
                    1 -> "شارة مستكشف الخرائط"
                    2 -> "شارة باني الدولة"
                    3 -> "شارة فاتح القسطنطينية"
                    4 -> "شارة دبلوماسي التاريخ"
                    else -> null
                }
            )
        }
    }

    fun onOpenChest(chest: TreasureChest) {
        viewModelScope.launch {
            val opened = repository.openTreasureChest(
                chestId = chest.id,
                bonusGold = chest.bonusGold,
                bonusXp = chest.bonusXp,
                badgeId = chest.badgeId
            )
            if (opened) {
                sfx.playCoinJingle()
                triggerConfetti()
                _rewardPopup.value = RewardPopupData(
                    title = "فُتح ${chest.title}!",
                    subtitle = "مكافأة إضافية رائعة على تقدّمك في المسار!",
                    goldEarned = chest.bonusGold,
                    xpEarned = chest.bonusXp,
                    badgeTitle = "شارة تاريخية جديدة 🏅"
                )
                voiceManager.speak(
                    HistoriosCharacter.HISTORIOS,
                    "مُبَارَكٌ! لَقَدْ فَتَحْتَ ${chest.title} وَرَبِحْتَ ${chest.bonusGold} دِينَاراً ذَهَبِيّاً!"
                )
            }
        }
    }

    fun onQuizFinished(xpGain: Int, goldGain: Int, starsGain: Int, speedScore: Int? = null) {
        if (starsGain >= 2) {
            sfx.playCelebration()
            triggerConfetti()
        } else {
            sfx.playCorrect()
        }
        viewModelScope.launch {
            repository.recordQuizReward(xpGain, goldGain, starsGain, speedScore)
        }
    }

    fun onExamFinished(examId: String, scoreOutOf20: Int) {
        if (scoreOutOf20 >= 14) {
            sfx.playCelebration()
            triggerConfetti()
        } else {
            sfx.playCoinJingle()
        }
        viewModelScope.launch {
            repository.recordExamScore(examId, scoreOutOf20)
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.release()
    }
}
