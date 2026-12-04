package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AssessmentAndMediaData
import com.example.data.CurriculumData
import com.example.model.HistoriosCharacter
import com.example.model.QuizQuestion
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.Tactile3DButton
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkMuted
import com.example.ui.theme.OttomanCrimson
import com.example.ui.theme.OttomanCrimsonSoft
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentSurface
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavyDark
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SeaTurquoise
import com.example.ui.theme.TorchAmber
import com.example.ui.theme.TorchGold
import com.example.ui.theme.TorchGoldDeep
import com.example.ui.theme.TorchGoldLight
import kotlinx.coroutines.delay

private sealed interface QuizMode {
    data object Menu : QuizMode
    data class StandardQuiz(val title: String, val questions: List<QuizQuestion>) : QuizMode
    data class SpeedChallenge(val questions: List<QuizQuestion>) : QuizMode
}

@Composable
fun QuizChallengeScreen(
    bestSpeedScore: Int,
    onSpeak: (HistoriosCharacter, String) -> Unit,
    onPlayClick: () -> Unit,
    onPlayCorrect: () -> Unit,
    onPlayWrong: () -> Unit,
    onQuizCompleted: (xp: Int, gold: Int, stars: Int, speedScore: Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf<QuizMode>(QuizMode.Menu) }

    when (val current = mode) {
        QuizMode.Menu -> QuizMenuView(
            bestSpeedScore = bestSpeedScore,
            onStartLessonQuiz = { lessonId, title ->
                onPlayClick()
                val qs = if (lessonId == null) {
                    AssessmentAndMediaData.allQuizQuestions.shuffled().take(8)
                } else {
                    AssessmentAndMediaData.allQuizQuestions.filter { it.lessonId == lessonId }
                }
                mode = QuizMode.StandardQuiz(title, qs)
                onSpeak(HistoriosCharacter.AMINE, "هَيَّا بِنَا إِلَى $title! أَرِنِي مَهَارَتَكَ التَّارِيخِيَّةَ!")
            },
            onStartSpeedChallenge = {
                onPlayClick()
                val qs = AssessmentAndMediaData.allQuizQuestions.shuffled()
                mode = QuizMode.SpeedChallenge(qs)
                onSpeak(HistoriosCharacter.AMINE, "بَدَأَ تَحَدِّي التَّوَارِيخِ وَالمُصْطَلَحَاتِ السَّرِيعُ! لَدَيْكَ خَمْسٌ وَأَرْبَعُونَ ثَانِيَةً، انْطَلِقْ!")
            },
            onSpeakAmineIntro = {
                onSpeak(HistoriosCharacter.AMINE, HistoriosCharacter.AMINE.greetingLine)
            },
            modifier = modifier
        )

        is QuizMode.StandardQuiz -> {
            BackHandler {
                onPlayClick()
                mode = QuizMode.Menu
            }
            StandardQuizRunner(
                title = current.title,
                questions = current.questions,
                onSpeak = onSpeak,
                onPlayClick = onPlayClick,
                onPlayCorrect = onPlayCorrect,
                onPlayWrong = onPlayWrong,
                onFinish = { xp, gold, stars ->
                    onQuizCompleted(xp, gold, stars, null)
                },
                onExit = {
                    onPlayClick()
                    mode = QuizMode.Menu
                },
                modifier = modifier
            )
        }

        is QuizMode.SpeedChallenge -> {
            BackHandler {
                onPlayClick()
                mode = QuizMode.Menu
            }
            SpeedChallengeRunner(
                questions = current.questions,
                onPlayCorrect = onPlayCorrect,
                onPlayWrong = onPlayWrong,
                onFinish = { score ->
                    val xp = score * 18
                    val gold = score * 10
                    val stars = if (score >= 7) 3 else if (score >= 4) 2 else 1
                    onQuizCompleted(xp, gold, stars, score)
                },
                onExit = {
                    onPlayClick()
                    mode = QuizMode.Menu
                },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun QuizMenuView(
    bestSpeedScore: Int,
    onStartLessonQuiz: (lessonId: Int?, title: String) -> Unit,
    onStartSpeedChallenge: () -> Unit,
    onSpeakAmineIntro: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ParchmentBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Amine Coach Banner
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = RoyalNavy,
                border = BorderStroke(1.5.dp, EmeraldSuccess),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CharacterAvatar(character = HistoriosCharacter.AMINE, size = 56.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ساحة التحدي مع أمين ⚡",
                            style = MaterialTheme.typography.titleLarge,
                            color = TorchGoldLight
                        )
                        Text(
                            text = "اختبارات فورية حسب الدرس أو شامل + تحدي السرعة!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                    IconButton(
                        onClick = onSpeakAmineIntro,
                        modifier = Modifier.clip(CircleShape).background(EmeraldSuccess)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "صوت أمين", tint = Color.White)
                    }
                }
            }
        }

        // Timed Speed Challenge Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 6.dp,
                border = BorderStroke(2.dp, TorchGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(OttomanCrimson, Color(0xFF8C1F1D))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Timer, contentDescription = null, tint = TorchGoldLight, modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "تحدي التواريخ والمصطلحات السريع",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "45 ثانية فقط! أجب عن أكبر عدد من الأسئلة لتضاعف الدنانير الذهبية وتحصد شارة «برق التواريخ».",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = "🏆 رقمك القياسي الحالي: $bestSpeedScore إجابة صحيحة",
                                style = MaterialTheme.typography.labelMedium,
                                color = TorchGoldLight,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Tactile3DButton(
                            text = "انطلق في تحدي 45 ثانية ⚡",
                            onClick = onStartSpeedChallenge,
                            containerColor = TorchGold,
                            shadowColor = TorchGoldDeep,
                            contentColor = InkBrown,
                            height = 48.dp,
                            modifier = Modifier.fillMaxWidth().testTag("start_speed_challenge_button")
                        )
                    }
                }
            }
        }

        // Comprehensive Quiz Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ParchmentSurface,
                border = BorderStroke(1.5.dp, RoyalPurple),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(RoyalPurple),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = TorchGoldLight, modifier = Modifier.size(28.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "الاختبار الشامل (كل الدروس)",
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalNavy
                        )
                        Text(
                            text = "8 أسئلة متنوعة من جميع دروس الفصل",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                    Tactile3DButton(
                        text = "ابدأ",
                        onClick = { onStartLessonQuiz(null, "الاختبار الشامل") },
                        containerColor = RoyalPurple,
                        shadowColor = RoyalNavyDark,
                        contentColor = Color.White,
                        height = 42.dp,
                        modifier = Modifier.width(86.dp).testTag("start_comprehensive_quiz")
                    )
                }
            }
        }

        // Quizzes by Lesson
        item {
            Text(
                text = "اختبارات قصيرة حسب الدرس",
                style = MaterialTheme.typography.titleMedium,
                color = RoyalNavy,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        CurriculumData.lessons.forEach { lesson ->
            item(key = "quiz_lesson_${lesson.id}") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ParchmentSurface,
                    border = BorderStroke(1.dp, lesson.accentColor.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onStartLessonQuiz(lesson.id, "اختبار ${lesson.unitTag}") }
                        .testTag("start_lesson_quiz_${lesson.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(lesson.accentColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Quiz, contentDescription = null, tint = lesson.accentColor)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${lesson.unitTag}: ${lesson.shortTitle}",
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalNavy
                            )
                            Text(
                                text = "اختبار قصير مع التصحيح والشرح الفوري",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = lesson.accentColor
                        ) {
                            Text(
                                text = "اختبر",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(74.dp)) }
    }
}

@Composable
private fun StandardQuizRunner(
    title: String,
    questions: List<QuizQuestion>,
    onSpeak: (HistoriosCharacter, String) -> Unit,
    onPlayClick: () -> Unit,
    onPlayCorrect: () -> Unit,
    onPlayWrong: () -> Unit,
    onFinish: (xp: Int, gold: Int, stars: Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var index by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(index) { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ParchmentBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onExit) {
                Icon(Icons.Default.Close, contentDescription = "خروج", tint = RoyalNavy)
            }
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = RoyalNavy)
            Text(
                text = if (finished) "النتيجة" else "${index + 1} / ${questions.size}",
                style = MaterialTheme.typography.labelLarge,
                color = TorchGoldDeep
            )
        }

        if (finished) {
            val pct = if (questions.isNotEmpty()) (score * 100) / questions.size else 0
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ParchmentSurface,
                border = BorderStroke(2.dp, TorchGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = if (pct >= 75) "🏆" else "⭐", fontSize = 52.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "النتيجة: $score من ${questions.size} ($pct%)",
                        style = MaterialTheme.typography.headlineMedium,
                        color = RoyalNavy
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ربحت +${score * 20} ⚡ XP و +${score * 10} 🪙 دينار ذهبي!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = EmeraldDeep,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Tactile3DButton(
                        text = "العودة لقائمة الاختبارات",
                        onClick = onExit,
                        containerColor = RoyalNavy,
                        shadowColor = RoyalNavyDark,
                        contentColor = TorchGoldLight,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            val q = questions[index]
            LinearProgressIndicator(
                progress = { (index + 1f) / questions.size },
                color = TorchGold,
                trackColor = ParchmentBorder,
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp))
            )

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ParchmentSurface,
                border = BorderStroke(1.5.dp, ParchmentBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SeaTurquoise.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = q.quickCategory,
                                style = MaterialTheme.typography.labelSmall,
                                color = SeaTurquoise,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        IconButton(onClick = { onSpeak(HistoriosCharacter.AMINE, q.prompt) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "قراءة السؤال", tint = RoyalNavy)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = q.prompt, style = MaterialTheme.typography.titleLarge, color = RoyalNavy)
                    Spacer(modifier = Modifier.height(14.dp))

                    q.options.forEachIndexed { idx, opt ->
                        val answered = selectedOpt != null
                        val isRight = idx == q.correctIndex
                        val isChosen = idx == selectedOpt
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                !answered -> ParchmentBg
                                isRight -> EmeraldSoft
                                isChosen -> OttomanCrimsonSoft
                                else -> ParchmentBg.copy(alpha = 0.6f)
                            },
                            border = BorderStroke(
                                if (answered && (isRight || isChosen)) 2.dp else 1.dp,
                                when {
                                    !answered -> ParchmentBorder
                                    isRight -> EmeraldSuccess
                                    isChosen -> OttomanCrimson
                                    else -> ParchmentBorder
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable(enabled = !answered) {
                                    selectedOpt = idx
                                    if (isRight) {
                                        score++
                                        onPlayCorrect()
                                    } else {
                                        onPlayWrong()
                                    }
                                }
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyLarge,
                                color = InkBrown,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    if (selectedOpt != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "💡 ${q.explanation}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalNavy
                        )
                    }
                }
            }

            Tactile3DButton(
                text = if (index < questions.lastIndex) "السؤال التالي" else "إنهاء الاختبار",
                onClick = {
                    if (index < questions.lastIndex) {
                        onPlayClick()
                        index++
                    } else {
                        finished = true
                        val stars = if (score == questions.size) 3 else if (score >= questions.size / 2) 2 else 1
                        onFinish(score * 20, score * 10, stars)
                    }
                },
                enabled = selectedOpt != null,
                containerColor = EmeraldSuccess,
                shadowColor = EmeraldDeep,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(74.dp))
    }
}

@Composable
private fun SpeedChallengeRunner(
    questions: List<QuizQuestion>,
    onPlayCorrect: () -> Unit,
    onPlayWrong: () -> Unit,
    onFinish: (score: Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var remainingSeconds by remember { mutableIntStateOf(45) }
    var qIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(finished) {
        if (!finished) {
            while (remainingSeconds > 0 && !finished) {
                delay(1000L)
                remainingSeconds--
            }
            if (!finished) {
                finished = true
                onFinish(score)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ParchmentBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Timer & Score HUD
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = RoyalNavyDark,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onExit) {
                    Icon(Icons.Default.Close, contentDescription = "إلغاء", tint = Color.White)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = null,
                        tint = if (remainingSeconds <= 10) OttomanCrimson else TorchGold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$remainingSeconds ثانية",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (remainingSeconds <= 10) OttomanCrimson else TorchGoldLight
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = EmeraldSuccess)
                    Text(
                        text = "$score نقطة",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }
        }

        if (finished) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ParchmentSurface,
                border = BorderStroke(2.dp, TorchGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "⚡🏆⚡", fontSize = 44.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "انتهى الوقت!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = RoyalNavy
                    )
                    Text(
                        text = "حققت $score إجابة صحيحة في 45 ثانية!",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldDeep
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "المكافأة: +${score * 18} ⚡ XP و +${score * 10} 🪙 دينار",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TorchGoldDeep
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Tactile3DButton(
                        text = "عودة لساحة التحدي",
                        onClick = onExit,
                        containerColor = TorchGold,
                        shadowColor = TorchGoldDeep,
                        contentColor = InkBrown,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            val q = questions[qIndex % questions.size]
            LinearProgressIndicator(
                progress = { remainingSeconds / 45f },
                color = if (remainingSeconds <= 10) OttomanCrimson else TorchAmber,
                trackColor = ParchmentBorder,
                modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(8.dp))
            )

            if (combo >= 2) {
                Text(
                    text = "🔥 سلسلة سريعة ×$combo! واصل!",
                    style = MaterialTheme.typography.labelLarge,
                    color = OttomanCrimson,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ParchmentSurface,
                border = BorderStroke(2.dp, TorchGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = q.prompt,
                        style = MaterialTheme.typography.titleLarge,
                        color = RoyalNavy
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    q.options.forEachIndexed { idx, opt ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ParchmentBg,
                            border = BorderStroke(1.dp, ParchmentBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    if (idx == q.correctIndex) {
                                        score++
                                        combo++
                                        onPlayCorrect()
                                    } else {
                                        combo = 0
                                        onPlayWrong()
                                    }
                                    qIndex++
                                }
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyLarge,
                                color = InkBrown,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(74.dp))
    }
}
