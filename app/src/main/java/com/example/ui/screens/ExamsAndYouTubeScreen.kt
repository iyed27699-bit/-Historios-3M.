package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AssessmentAndMediaData
import com.example.model.ExamPaper
import com.example.model.HistoriosCharacter
import com.example.model.YouTubeCategory
import com.example.model.YouTubeResource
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
import com.example.ui.theme.TorchGold
import com.example.ui.theme.TorchGoldDeep
import com.example.ui.theme.TorchGoldLight

private enum class ExamsSubTab(val label: String) {
    EXAMS("فروض واختبارات /20"),
    YOUTUBE("راجع دروسك على يوتيوب")
}

@Composable
fun ExamsAndYouTubeScreen(
    bestExamScores: Map<String, Int>,
    onSpeak: (HistoriosCharacter, String) -> Unit,
    onPlayClick: () -> Unit,
    onExamGraded: (examId: String, scoreOutOf20: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(ExamsSubTab.EXAMS) }
    var activeExam by remember { mutableStateOf<ExamPaper?>(null) }

    val openedExam = activeExam
    if (openedExam != null) {
        BackHandler {
            onPlayClick()
            activeExam = null
        }
        ExamPaperRunner(
            exam = openedExam,
            onSpeak = onSpeak,
            onPlayClick = onPlayClick,
            onGraded = { score -> onExamGraded(openedExam.id, score) },
            onBack = {
                onPlayClick()
                activeExam = null
            },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ParchmentBg)
    ) {
        // Sub-tab Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(RoyalNavy)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ExamsSubTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) TorchGold else Color.White.copy(alpha = 0.12f),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            onPlayClick()
                            activeTab = tab
                        }
                        .testTag("exams_subtab_${tab.name.lowercase()}")
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) InkBrown else Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                    )
                }
            }
        }

        when (activeTab) {
            ExamsSubTab.EXAMS -> ExamListView(
                bestExamScores = bestExamScores,
                onOpenExam = { exam ->
                    onPlayClick()
                    activeExam = exam
                }
            )
            ExamsSubTab.YOUTUBE -> YouTubeRevisionView(
                onPlayClick = onPlayClick
            )
        }
    }
}

@Composable
private fun ExamListView(
    bestExamScores: Map<String, Int>,
    onOpenExam: (ExamPaper) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RoyalNavy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "نماذج فروض واختبارات من 20",
                        style = MaterialTheme.typography.titleLarge,
                        color = TorchGoldLight
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "أجب عن جميع الوضعيات واحصل على نقطتك من 20 مع التصحيح النموذجي الفوري!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }

        items(AssessmentAndMediaData.examPapers, key = { it.id }) { exam ->
            val best = bestExamScores[exam.id]
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ParchmentSurface,
                shadowElevation = 4.dp,
                border = BorderStroke(2.dp, exam.accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenExam(exam) }
                    .testTag("exam_card_${exam.id}")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(exam.accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Assignment, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = exam.accentColor.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = exam.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = exam.accentColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                if (best != null) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = EmeraldSoft
                                    ) {
                                        Text(
                                            text = "أفضل نقطة: $best / 20",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldDeep,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = exam.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalNavy
                            )
                            Text(
                                text = exam.durationLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Tactile3DButton(
                        text = if (best != null) "أعد الفرض لتحسين علامتك" else "ابدأ الفرض المصحّح (/20)",
                        onClick = { onOpenExam(exam) },
                        containerColor = exam.accentColor,
                        shadowColor = RoyalNavyDark,
                        contentColor = Color.White,
                        height = 46.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(74.dp)) }
    }
}

@Composable
private fun ExamPaperRunner(
    exam: ExamPaper,
    onSpeak: (HistoriosCharacter, String) -> Unit,
    onPlayClick: () -> Unit,
    onGraded: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedAnswers = remember(exam.id) { mutableStateMapOf<String, Int>() }
    var submitted by remember(exam.id) { mutableStateOf(false) }

    val totalScore = remember(submitted, selectedAnswers.size) {
        exam.questions.sumOf { q ->
            if (selectedAnswers[q.id] == q.correctIndex) q.points else 0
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
        // Exam Header
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = RoyalNavyDark,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.Close, contentDescription = "عودة للفروض", tint = TorchGoldLight)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = exam.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(text = exam.durationLabel, style = MaterialTheme.typography.bodySmall, color = TorchGoldLight)
                }
            }
        }

        // Result Banner after Grading
        if (submitted) {
            val gradeLabel = when {
                totalScore >= 18 -> "ممتاز جداً! بطل التاريخ 🏆"
                totalScore >= 15 -> "جيد جداً! أداء رائع 🌟"
                totalScore >= 10 -> "جيد — راجع التصحيح النموذجي بالأسفل 👍"
                else -> "تحتاج لمراجعة الدروس ثم إعادة المحاولة 💪"
            }
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (totalScore >= 12) EmeraldSoft else OttomanCrimsonSoft,
                border = BorderStroke(2.dp, if (totalScore >= 12) EmeraldSuccess else OttomanCrimson),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$totalScore / 20",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp),
                        color = if (totalScore >= 12) EmeraldDeep else OttomanCrimson
                    )
                    Text(
                        text = gradeLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkBrown,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "التصحيح النموذجي يظهر أسفل كل سؤال مع حل الوضعية الإدماجية.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Exam Questions
        exam.questions.forEach { q ->
            val chosen = selectedAnswers[q.id]
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ParchmentSurface,
                border = BorderStroke(1.dp, ParchmentBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = q.partTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = exam.accentColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = q.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalNavy
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    q.options.forEachIndexed { idx, opt ->
                        val isChosen = chosen == idx
                        val isCorrect = idx == q.correctIndex
                        val bg = when {
                            !submitted && isChosen -> TorchGold.copy(alpha = 0.25f)
                            !submitted -> ParchmentBg
                            isCorrect -> EmeraldSoft
                            isChosen -> OttomanCrimsonSoft
                            else -> ParchmentBg.copy(alpha = 0.6f)
                        }
                        val borderColor = when {
                            !submitted && isChosen -> TorchGoldDeep
                            !submitted -> ParchmentBorder
                            isCorrect -> EmeraldSuccess
                            isChosen -> OttomanCrimson
                            else -> ParchmentBorder
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = BorderStroke(if (isChosen || (submitted && isCorrect)) 2.dp else 1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable(enabled = !submitted) {
                                    onPlayClick()
                                    selectedAnswers[q.id] = idx
                                }
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkBrown,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (submitted) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldSoft.copy(alpha = 0.7f)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "التصحيح النموذجي: ${q.modelCorrection}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldDeep
                                )
                            }
                        }
                    }
                }
            }
        }

        // Integration Review Card
        if (submitted) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ParchmentSurface,
                border = BorderStroke(2.dp, TorchGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "نموذج الإجابة التحريرية",
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalNavy
                        )
                        IconButton(
                            onClick = { onSpeak(HistoriosCharacter.SARA, exam.integrationModelAnswer) },
                            modifier = Modifier.clip(CircleShape).background(TorchGold)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "استمع للحل", tint = InkBrown)
                        }
                    }
                    Text(text = exam.integrationPrompt, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = exam.integrationModelAnswer, style = MaterialTheme.typography.bodyLarge, color = InkBrown)
                }
            }
        }

        // Submit or Back button
        if (!submitted) {
            val allAnswered = selectedAnswers.size == exam.questions.size
            Tactile3DButton(
                text = if (allAnswered) "تصحيح الفرض وإظهار النقطة /20" else "أجب عن جميع الأسئلة (${selectedAnswers.size}/${exam.questions.size})",
                onClick = {
                    submitted = true
                    val score = exam.questions.sumOf { q ->
                        if (selectedAnswers[q.id] == q.correctIndex) q.points else 0
                    }
                    onGraded(score)
                },
                enabled = allAnswered,
                containerColor = EmeraldSuccess,
                shadowColor = EmeraldDeep,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth().testTag("submit_exam_button")
            )
        } else {
            Tactile3DButton(
                text = "العودة لقائمة الفروض",
                onClick = onBack,
                containerColor = RoyalNavy,
                shadowColor = RoyalNavyDark,
                contentColor = TorchGoldLight,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(74.dp))
    }
}

@Composable
private fun YouTubeRevisionView(
    onPlayClick: () -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<YouTubeCategory?>(null) }

    val resources = remember(selectedCategory) {
        if (selectedCategory == null) {
            AssessmentAndMediaData.youtubeResources
        } else {
            AssessmentAndMediaData.youtubeResources.filter { it.category == selectedCategory }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = OttomanCrimson,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircleFilled,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "راجع دروسك على يوتيوب 📺",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "شروحات ومراجعات مقسّمة حسب الدروس، الفروض، والاختبارات للسنة 3 متوسط",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    val active = selectedCategory == null
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) RoyalNavy else ParchmentSurface,
                        border = BorderStroke(1.dp, if (active) TorchGold else ParchmentBorder),
                        modifier = Modifier.clickable {
                            onPlayClick()
                            selectedCategory = null
                        }
                    ) {
                        Text(
                            text = "الكل",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) TorchGoldLight else InkBrown,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
                items(YouTubeCategory.entries) { cat ->
                    val active = selectedCategory == cat
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) RoyalNavy else ParchmentSurface,
                        border = BorderStroke(1.dp, if (active) TorchGold else ParchmentBorder),
                        modifier = Modifier.clickable {
                            onPlayClick()
                            selectedCategory = cat
                        }
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) TorchGoldLight else InkBrown,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        items(resources, key = { it.id }) { item ->
            YouTubeCardItem(
                resource = item,
                onOpen = {
                    onPlayClick()
                    val encoded = Uri.encode(item.searchQuery)
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://www.youtube.com/results?search_query=$encoded")
                    )
                    try {
                        context.startActivity(intent)
                    } catch (_: Throwable) {
                    }
                }
            )
        }

        item { Spacer(modifier = Modifier.height(74.dp)) }
    }
}

@Composable
private fun YouTubeCardItem(
    resource: YouTubeResource,
    onOpen: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ParchmentSurface,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, ParchmentBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("youtube_card_${resource.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(OttomanCrimson),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircleFilled,
                    contentDescription = "فتح على يوتيوب",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = resource.accentColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = resource.category.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = resource.accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = resource.durationHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = resource.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalNavy
                )
                Text(
                    text = resource.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "مشاهدة على يوتيوب",
                tint = OttomanCrimson,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
