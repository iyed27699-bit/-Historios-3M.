package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import com.example.model.HistoriosCharacter
import com.example.model.IntegrationSituation
import com.example.model.Lesson
import com.example.model.LessonCard
import com.example.model.LessonMindMap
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
import com.example.ui.theme.ParchmentCard
import com.example.ui.theme.ParchmentSurface
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavyDark
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleSoft
import com.example.ui.theme.TorchGold
import com.example.ui.theme.TorchGoldDeep
import com.example.ui.theme.TorchGoldLight

private enum class LessonStage(val label: String) {
    CARDS("الشرح المبسط"),
    MIND_MAP("الخريطة الذهنية"),
    INTEGRATION("الإدماج الكلي"),
    EXERCISES("تمارين فورية")
}

@Composable
fun LessonPlayerScreen(
    lesson: Lesson,
    speakingCharacter: HistoriosCharacter?,
    onSpeak: (HistoriosCharacter, String) -> Unit,
    onPlayClick: () -> Unit,
    onPlayCorrect: () -> Unit,
    onPlayWrong: () -> Unit,
    onLessonFinished: (xp: Int, gold: Int, stars: Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val availableStages = remember(lesson.id) {
        buildList {
            add(LessonStage.CARDS)
            add(LessonStage.MIND_MAP)
            if (lesson.integrationSituation != null) add(LessonStage.INTEGRATION)
            add(LessonStage.EXERCISES)
        }
    }

    var currentStage by remember(lesson.id) { mutableStateOf(LessonStage.CARDS) }
    var cardIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var exerciseIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var selectedOption by remember(lesson.id, exerciseIndex) { mutableStateOf<Int?>(null) }
    var correctCount by remember(lesson.id) { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentBg)
            .navigationBarsPadding()
    ) {
        // Lesson Top Header
        Surface(color = RoyalNavyDark, shadowElevation = 4.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(42.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("lesson_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "عودة للمسار", tint = TorchGoldLight)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lesson.unitTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = TorchGold
                        )
                        Text(
                            text = lesson.shortTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Stage Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableStages.forEach { stage ->
                        val active = stage == currentStage
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) TorchGold else Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    onPlayClick()
                                    currentStage = stage
                                }
                        ) {
                            Text(
                                text = stage.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) InkBrown else Color.White.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Main Stage Body
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (currentStage) {
                LessonStage.CARDS -> {
                    val card = lesson.cards[cardIndex]
                    LessonCardStage(
                        card = card,
                        cardIndex = cardIndex,
                        totalCards = lesson.cards.size,
                        isSpeaking = speakingCharacter == card.narrator,
                        onListen = { onSpeak(card.narrator, card.speechText) },
                        onPrev = {
                            if (cardIndex > 0) {
                                onPlayClick()
                                cardIndex--
                            }
                        },
                        onNext = {
                            onPlayClick()
                            if (cardIndex < lesson.cards.lastIndex) {
                                cardIndex++
                            } else {
                                currentStage = LessonStage.MIND_MAP
                            }
                        }
                    )
                }

                LessonStage.MIND_MAP -> {
                    LessonMindMapStage(
                        mindMap = lesson.mindMap,
                        narrator = lesson.primaryNarrator,
                        onListenSummary = {
                            val combined = lesson.mindMap.branches.joinToString("، ") {
                                "${it.title}: ${it.items.joinToString(" و ")}"
                            }
                            onSpeak(lesson.primaryNarrator, "${lesson.mindMap.centerTitle}. $combined")
                        },
                        onContinue = {
                            onPlayClick()
                            currentStage = if (lesson.integrationSituation != null) {
                                LessonStage.INTEGRATION
                            } else {
                                LessonStage.EXERCISES
                            }
                        }
                    )
                }

                LessonStage.INTEGRATION -> {
                    val situation = lesson.integrationSituation
                    if (situation != null) {
                        IntegrationSituationStage(
                            situation = situation,
                            onSpeak = { onSpeak(HistoriosCharacter.SARA, situation.speechText) },
                            onPlayCorrect = onPlayCorrect,
                            onPlayWrong = onPlayWrong,
                            onContinueToExercises = {
                                onPlayClick()
                                currentStage = LessonStage.EXERCISES
                            }
                        )
                    }
                }

                LessonStage.EXERCISES -> {
                    val question = lesson.exercises[exerciseIndex]
                    LessonExerciseStage(
                        question = question,
                        questionIndex = exerciseIndex,
                        totalQuestions = lesson.exercises.size,
                        selectedOption = selectedOption,
                        onSpeakQuestion = { onSpeak(HistoriosCharacter.AMINE, question.prompt) },
                        onSelectOption = { idx ->
                            if (selectedOption == null) {
                                selectedOption = idx
                                if (idx == question.correctIndex) {
                                    correctCount++
                                    onPlayCorrect()
                                } else {
                                    onPlayWrong()
                                }
                            }
                        },
                        onNext = {
                            if (exerciseIndex < lesson.exercises.lastIndex) {
                                onPlayClick()
                                exerciseIndex++
                            } else {
                                val stars = when {
                                    correctCount == lesson.exercises.size -> 3
                                    correctCount >= 2 -> 2
                                    else -> 1
                                }
                                onLessonFinished(lesson.xpReward, lesson.goldReward, stars)
                                onBack()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonCardStage(
    card: LessonCard,
    cardIndex: Int,
    totalCards: Int,
    isSpeaking: Boolean,
    onListen: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        AnimatedContent(targetState = card, label = "lesson_card_anim") { current ->
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ParchmentSurface,
                shadowElevation = 5.dp,
                border = BorderStroke(2.dp, current.accentColor.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Header row: Badge + Narrator audio chip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = current.accentColor.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = current.badgeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = current.accentColor,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        Text(
                            text = "بطاقة ${cardIndex + 1} من $totalCards",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Character narrator bar with Listen button
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = RoyalNavy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onListen)
                            .testTag("lesson_card_listen_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CharacterAvatar(
                                character = current.narrator,
                                size = 44.dp,
                                isSpeaking = isSpeaking
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${current.narrator.arabicName} — ${current.narrator.roleTitle}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TorchGoldLight
                                )
                                Text(
                                    text = "اضغط للاستماع للشرح بصوت واضح ومشكول",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = TorchGold,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "استمع",
                                        tint = InkBrown,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = current.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = RoyalNavy
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Bullet points
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        current.summaryPoints.forEachIndexed { idx, point ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ParchmentBg)
                                    .border(1.dp, ParchmentBorder, RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(current.accentColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = point,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = InkBrown,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    if (current.highlightFact != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = TorchGold.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, TorchGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = TorchGoldDeep,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = current.highlightFact,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkBrown
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Navigation buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (cardIndex > 0) {
                Tactile3DButton(
                    text = "السابق",
                    onClick = onPrev,
                    containerColor = ParchmentCard,
                    shadowColor = ParchmentBorder,
                    contentColor = InkBrown,
                    modifier = Modifier.weight(0.4f),
                    height = 50.dp
                )
            }
            Tactile3DButton(
                text = if (cardIndex < totalCards - 1) "البطاقة التالية" else "عرض الخريطة الذهنية",
                onClick = onNext,
                containerColor = RoyalNavy,
                shadowColor = RoyalNavyDark,
                contentColor = TorchGoldLight,
                modifier = Modifier.weight(0.6f).testTag("lesson_next_card_button"),
                height = 50.dp
            )
        }
    }
}

@Composable
private fun LessonMindMapStage(
    mindMap: LessonMindMap,
    narrator: HistoriosCharacter,
    onListenSummary: () -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Central Hub Node
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = RoyalNavy,
            shadowElevation = 6.dp,
            border = BorderStroke(2.5.dp, TorchGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.AccountTree,
                        contentDescription = null,
                        tint = TorchGold,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "الخريطة الذهنية للدرس",
                            style = MaterialTheme.typography.labelMedium,
                            color = TorchGoldLight
                        )
                        Text(
                            text = mindMap.centerTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                }
                IconButton(
                    onClick = onListenSummary,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(TorchGold)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "استمع للخريطة الذهنية", tint = InkBrown)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Colored Mind Map Branches Grid
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            mindMap.branches.forEach { branch ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ParchmentSurface,
                    shadowElevation = 3.dp,
                    border = BorderStroke(2.dp, branch.color),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(branch.color)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = branch.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = branch.color
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        branch.items.forEach { item ->
                            Text(
                                text = "• $item",
                                style = MaterialTheme.typography.bodyLarge,
                                color = InkBrown,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Tactile3DButton(
            text = "متابعة نحو التطبيق والتمارين",
            onClick = onContinue,
            containerColor = TorchGold,
            shadowColor = TorchGoldDeep,
            contentColor = InkBrown,
            modifier = Modifier.fillMaxWidth().testTag("mindmap_continue_button")
        )
    }
}

@Composable
private fun IntegrationSituationStage(
    situation: IntegrationSituation,
    onSpeak: () -> Unit,
    onPlayCorrect: () -> Unit,
    onPlayWrong: () -> Unit,
    onContinueToExercises: () -> Unit
) {
    var checkAnswer by remember { mutableStateOf<Int?>(null) }
    var showModelSolution by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = RoyalPurpleSoft,
            border = BorderStroke(1.5.dp, RoyalPurple),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = situation.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = RoyalPurple,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onSpeak,
                        modifier = Modifier.clip(CircleShape).background(RoyalPurple)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "استمع للوضعية", tint = Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "السياق:", style = MaterialTheme.typography.titleMedium, color = RoyalNavy)
                Text(text = situation.context, style = MaterialTheme.typography.bodyLarge, color = InkBrown)

                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "السندات:", style = MaterialTheme.typography.titleMedium, color = RoyalNavy)
                situation.supports.forEach { sup ->
                    Text(
                        text = "• $sup",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkBrown,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ParchmentSurface,
                    border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = situation.instruction,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = RoyalNavy,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Quick interactive methodology question
        val q = situation.interactiveChecks.first()
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ParchmentSurface,
            border = BorderStroke(1.dp, ParchmentBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(text = q.prompt, style = MaterialTheme.typography.titleMedium, color = RoyalNavy)
                Spacer(modifier = Modifier.height(8.dp))
                q.options.forEachIndexed { idx, opt ->
                    val chosen = checkAnswer == idx
                    val isRight = idx == q.correctIndex
                    val bg = when {
                        checkAnswer == null -> ParchmentBg
                        isRight -> EmeraldSoft
                        chosen -> OttomanCrimsonSoft
                        else -> ParchmentBg
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = bg,
                        border = BorderStroke(1.dp, if (checkAnswer != null && isRight) EmeraldSuccess else ParchmentBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable(enabled = checkAnswer == null) {
                                checkAnswer = idx
                                if (isRight) onPlayCorrect() else onPlayWrong()
                                showModelSolution = true
                            }
                    ) {
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkBrown,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Toggle / Show Full Solved Model Paragraph
        Tactile3DButton(
            text = if (showModelSolution) "إخفاء الحل النموذجي" else "اعرض الحل النموذجي الكامل للوضعية",
            onClick = { showModelSolution = !showModelSolution },
            containerColor = RoyalPurple,
            shadowColor = RoyalNavyDark,
            contentColor = Color.White,
            modifier = Modifier.fillMaxWidth()
        )

        if (showModelSolution) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ParchmentSurface,
                border = BorderStroke(2.dp, EmeraldSuccess),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "المقدمة:", style = MaterialTheme.typography.titleMedium, color = EmeraldDeep)
                    Text(text = situation.modelIntroduction, style = MaterialTheme.typography.bodyLarge, color = InkBrown)

                    Text(text = "العرض:", style = MaterialTheme.typography.titleMedium, color = RoyalNavy)
                    Text(text = situation.modelBody, style = MaterialTheme.typography.bodyLarge, color = InkBrown)

                    Text(text = "الخاتمة:", style = MaterialTheme.typography.titleMedium, color = TorchGoldDeep)
                    Text(text = situation.modelConclusion, style = MaterialTheme.typography.bodyLarge, color = InkBrown)
                }
            }
        }

        Tactile3DButton(
            text = "الانتقال إلى تمارين الدرس",
            onClick = onContinueToExercises,
            containerColor = EmeraldSuccess,
            shadowColor = EmeraldDeep,
            contentColor = Color.White,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun LessonExerciseStage(
    question: QuizQuestion,
    questionIndex: Int,
    totalQuestions: Int,
    selectedOption: Int?,
    onSpeakQuestion: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Amine host banner
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = RoyalNavy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CharacterAvatar(character = HistoriosCharacter.AMINE, size = 44.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "تمرين تفاعلي مع أمين (${questionIndex + 1} / $totalQuestions)",
                            style = MaterialTheme.typography.labelLarge,
                            color = TorchGoldLight
                        )
                        Text(
                            text = "اختر الإجابة الصحيحة لتربح الذهب والنجوم!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    IconButton(
                        onClick = onSpeakQuestion,
                        modifier = Modifier.clip(CircleShape).background(EmeraldSuccess)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "اقرأ السؤال", tint = Color.White)
                    }
                }
            }

            // Question Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ParchmentSurface,
                shadowElevation = 4.dp,
                border = BorderStroke(1.5.dp, ParchmentBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.titleLarge,
                        color = RoyalNavy
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    question.options.forEachIndexed { idx, optionText ->
                        val isAnswered = selectedOption != null
                        val isSelected = selectedOption == idx
                        val isCorrect = idx == question.correctIndex

                        val bg = when {
                            !isAnswered -> ParchmentBg
                            isCorrect -> EmeraldSoft
                            isSelected -> OttomanCrimsonSoft
                            else -> ParchmentBg.copy(alpha = 0.6f)
                        }
                        val border = when {
                            !isAnswered -> ParchmentBorder
                            isCorrect -> EmeraldSuccess
                            isSelected -> OttomanCrimson
                            else -> ParchmentBorder
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bg,
                            border = BorderStroke(if (isAnswered && (isCorrect || isSelected)) 2.dp else 1.dp, border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .clickable(enabled = !isAnswered) { onSelectOption(idx) }
                                .testTag("exercise_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(if (isAnswered && isCorrect) EmeraldSuccess else RoyalNavy),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = listOf("أ", "ب", "ج", "د").getOrElse(idx) { "${idx + 1}" },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = InkBrown,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Explanation feedback card
            if (selectedOption != null) {
                val correct = selectedOption == question.correctIndex
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (correct) EmeraldSoft else OttomanCrimsonSoft,
                    border = BorderStroke(1.5.dp, if (correct) EmeraldSuccess else OttomanCrimson),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (correct) "أحسنت! إجابة صحيحة 🎉" else "محاولة جيدة! إليك التوضيح:",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (correct) EmeraldDeep else OttomanCrimson
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = question.explanation,
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkBrown
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Tactile3DButton(
            text = if (questionIndex < totalQuestions - 1) "السؤال التالي" else "إكمال الدرس واستلام المكافأة 🏆",
            onClick = onNext,
            enabled = selectedOption != null,
            containerColor = EmeraldSuccess,
            shadowColor = EmeraldDeep,
            contentColor = Color.White,
            modifier = Modifier.fillMaxWidth().testTag("exercise_next_button")
        )
    }
}
