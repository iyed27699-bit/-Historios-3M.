package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CurriculumData
import com.example.model.HistoriosCharacter
import com.example.model.MainTab
import com.example.ui.components.CompactTopHud
import com.example.ui.components.GoldenConfettiOverlay
import com.example.ui.components.ProfileAndBadgesSheet
import com.example.ui.components.RewardCelebrationDialog
import com.example.ui.components.VoiceSpeakingBanner
import com.example.ui.screens.ExamsAndYouTubeScreen
import com.example.ui.screens.HistoriosSplashScreen
import com.example.ui.screens.LearningPathScreen
import com.example.ui.screens.LessonPlayerScreen
import com.example.ui.screens.MapsAndGlossaryScreen
import com.example.ui.screens.QuickEntryOnboardingScreen
import com.example.ui.screens.QuizChallengeScreen
import com.example.ui.screens.SummariesScreen
import com.example.ui.theme.HistoriosTheme
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavyDark
import com.example.ui.theme.TorchGold
import com.example.ui.theme.TorchGoldLight
import com.example.viewmodel.HistoriosViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(RoyalNavyDark.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(RoyalNavyDark.toArgb())
        )
        setContent {
            HistoriosTheme {
                HistoriosAppRoot()
            }
        }
    }
}

@Composable
fun HistoriosAppRoot(
    viewModel: HistoriosViewModel = viewModel()
) {
    val isSplashDone by viewModel.isSplashDone.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val speechState by viewModel.speechState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeLessonId by viewModel.activeLessonId.collectAsStateWithLifecycle()
    val showProfileSheet by viewModel.showProfileSheet.collectAsStateWithLifecycle()
    val confettiBurstId by viewModel.confettiBurstId.collectAsStateWithLifecycle()
    val rewardPopup by viewModel.rewardPopup.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            !isSplashDone -> {
                HistoriosSplashScreen(onFinished = { viewModel.finishSplash() })
            }

            !progress.onboardingCompleted -> {
                QuickEntryOnboardingScreen(
                    onComplete = { name, character, playWelcome ->
                        viewModel.completeOnboarding(name, character, playWelcome)
                    },
                    onPreviewCharacterVoice = { character ->
                        viewModel.sfx.playClick()
                        viewModel.speak(character, character.greetingLine)
                    }
                )
            }

            activeLessonId != null -> {
                val lesson = CurriculumData.lessons.firstOrNull { it.id == activeLessonId }
                if (lesson != null) {
                    LessonPlayerScreen(
                        lesson = lesson,
                        speakingCharacter = speechState.speakingCharacter,
                        onSpeak = { character, text -> viewModel.speak(character, text) },
                        onPlayClick = { viewModel.sfx.playClick() },
                        onPlayCorrect = { viewModel.sfx.playCorrect() },
                        onPlayWrong = { viewModel.sfx.playWrong() },
                        onLessonFinished = { xp, gold, stars ->
                            viewModel.onLessonCompleted(lesson.id, lesson.fullTitle, xp, gold, stars)
                        },
                        onBack = { viewModel.closeLesson() }
                    )
                } else {
                    viewModel.closeLesson()
                }
            }

            else -> {
                Scaffold(
                    containerColor = ParchmentBg,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        CompactTopHud(
                            progress = progress,
                            onToggleMute = { viewModel.toggleMute() },
                            onOpenProfile = { viewModel.setProfileSheetVisible(true) }
                        )
                    },
                    bottomBar = {
                        HistoriosBottomBar(
                            selectedTab = selectedTab,
                            onSelectTab = { viewModel.selectTab(it) }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Crossfade(targetState = selectedTab, label = "main_tab_crossfade") { tab ->
                            when (tab) {
                                MainTab.PATH -> LearningPathScreen(
                                    progress = progress,
                                    speakingCharacter = speechState.speakingCharacter,
                                    onOpenLesson = { viewModel.openLesson(it) },
                                    onOpenChest = { viewModel.onOpenChest(it) },
                                    onSpeakGreeting = {
                                        viewModel.speak(
                                            HistoriosCharacter.HISTORIOS,
                                            HistoriosCharacter.HISTORIOS.greetingLine
                                        )
                                    }
                                )

                                MainTab.MAPS_GLOSSARY -> MapsAndGlossaryScreen(
                                    onSpeak = { character, text -> viewModel.speak(character, text) },
                                    onPlayClick = { viewModel.sfx.playClick() }
                                )

                                MainTab.SUMMARIES -> SummariesScreen(
                                    onSpeak = { character, text -> viewModel.speak(character, text) },
                                    onPlayClick = { viewModel.sfx.playClick() }
                                )

                                MainTab.QUIZ -> QuizChallengeScreen(
                                    bestSpeedScore = progress.bestSpeedChallengeScore,
                                    onSpeak = { character, text -> viewModel.speak(character, text) },
                                    onPlayClick = { viewModel.sfx.playClick() },
                                    onPlayCorrect = { viewModel.sfx.playCorrect() },
                                    onPlayWrong = { viewModel.sfx.playWrong() },
                                    onQuizCompleted = { xp, gold, stars, speedScore ->
                                        viewModel.onQuizFinished(xp, gold, stars, speedScore)
                                    }
                                )

                                MainTab.EXAMS_YOUTUBE -> ExamsAndYouTubeScreen(
                                    bestExamScores = progress.bestExamScores,
                                    onSpeak = { character, text -> viewModel.speak(character, text) },
                                    onPlayClick = { viewModel.sfx.playClick() },
                                    onExamGraded = { examId, score ->
                                        viewModel.onExamFinished(examId, score)
                                    }
                                )
                            }
                        }

                        // Floating live character voice bar above bottom navigation
                        VoiceSpeakingBanner(
                            speechState = speechState,
                            onStop = { viewModel.stopSpeaking() },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }

        // Global Voice Banner during lesson player or onboarding
        if (activeLessonId != null || (!progress.onboardingCompleted && isSplashDone)) {
            VoiceSpeakingBanner(
                speechState = speechState,
                onStop = { viewModel.stopSpeaking() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            )
        }

        // Global Golden Confetti celebration overlay
        GoldenConfettiOverlay(burstId = confettiBurstId)

        // Reward Celebration Dialog
        val popup = rewardPopup
        if (popup != null) {
            RewardCelebrationDialog(
                data = popup,
                onDismiss = { viewModel.dismissRewardPopup() }
            )
        }

        // Student Profile & Badges Modal Sheet
        if (showProfileSheet) {
            ProfileAndBadgesSheet(
                progress = progress,
                onDismiss = { viewModel.setProfileSheetVisible(false) },
                onSaveProfile = { name, character ->
                    viewModel.updateProfile(name, character)
                },
                onPreviewVoice = { character ->
                    viewModel.sfx.playClick()
                    viewModel.speak(character, character.greetingLine)
                }
            )
        }
    }
}

@Composable
private fun HistoriosBottomBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = RoyalNavyDark,
        contentColor = TorchGoldLight,
        windowInsets = WindowInsets.navigationBars,
        tonalElevation = 8.dp
    ) {
        MainTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val icon = when (tab) {
                MainTab.PATH -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
                MainTab.MAPS_GLOSSARY -> if (selected) Icons.Filled.Public else Icons.Outlined.Public
                MainTab.SUMMARIES -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
                MainTab.QUIZ -> if (selected) Icons.Filled.Quiz else Icons.Outlined.Quiz
                MainTab.EXAMS_YOUTUBE -> if (selected) Icons.Filled.Assignment else Icons.Outlined.Assignment
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.title,
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = tab.title,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = RoyalNavyDark,
                    selectedTextColor = TorchGoldLight,
                    indicatorColor = TorchGold,
                    unselectedIconColor = Color.White.copy(alpha = 0.72f),
                    unselectedTextColor = Color.White.copy(alpha = 0.72f)
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
            )
        }
    }
}
