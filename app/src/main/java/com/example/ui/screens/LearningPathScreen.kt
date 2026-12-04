package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CurriculumData
import com.example.model.HistoriosCharacter
import com.example.model.Lesson
import com.example.model.StudentProgress
import com.example.model.TreasureChest
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.Tactile3DButton
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkMuted
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentCard
import com.example.ui.theme.ParchmentSurface
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavyDark
import com.example.ui.theme.RoyalNavyMid
import com.example.ui.theme.TorchAmber
import com.example.ui.theme.TorchGold
import com.example.ui.theme.TorchGoldDeep
import com.example.ui.theme.TorchGoldLight

@Composable
fun LearningPathScreen(
    progress: StudentProgress,
    speakingCharacter: HistoriosCharacter?,
    onOpenLesson: (Int) -> Unit,
    onOpenChest: (TreasureChest) -> Unit,
    onSpeakGreeting: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lessons = CurriculumData.lessons
    val chestsByLesson = CurriculumData.treasureChests.associateBy { it.unlockAfterLessonId }
    val completedCount = progress.completedLessonIds.size
    val totalLessons = lessons.size
    val progressRatio = if (totalLessons > 0) completedCount.toFloat() / totalLessons else 0f

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ParchmentBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Mascot Hero Banner with Historios greeting + Unit Progress
        item {
            MascotWelcomeCard(
                studentName = progress.studentName,
                completedCount = completedCount,
                totalLessons = totalLessons,
                progressRatio = progressRatio,
                isHistoriosSpeaking = speakingCharacter == HistoriosCharacter.HISTORIOS,
                onSpeakGreeting = onSpeakGreeting
            )
        }

        // Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "مسار التاريخ — السنة الثالثة متوسط",
                    style = MaterialTheme.typography.titleLarge,
                    color = RoyalNavy
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = TorchGold.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = "الجيل الثاني",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkBrown,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Winding Lesson Nodes + Treasure Chests
        lessons.forEachIndexed { index, lesson ->
            val isCompleted = progress.completedLessonIds.contains(lesson.id)
            val isCurrentRecommended = !isCompleted && (index == 0 || progress.completedLessonIds.contains(lessons[index - 1].id))

            item(key = "lesson_node_${lesson.id}") {
                LessonPathCard(
                    lesson = lesson,
                    isCompleted = isCompleted,
                    isHighlighted = isCurrentRecommended,
                    onClick = { onOpenLesson(lesson.id) }
                )
            }

            // Connector & Treasure Chest after each lesson
            val chest = chestsByLesson[lesson.id]
            if (chest != null) {
                item(key = "chest_node_${chest.id}") {
                    TreasureChestPathNode(
                        chest = chest,
                        isUnlocked = isCompleted,
                        isOpened = progress.openedChestIds.contains(chest.id),
                        alignEnd = index % 2 == 1,
                        onOpen = { onOpenChest(chest) }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(74.dp)) }
    }
}

@Composable
private fun MascotWelcomeCard(
    studentName: String,
    completedCount: Int,
    totalLessons: Int,
    progressRatio: Float,
    isHistoriosSpeaking: Boolean,
    onSpeakGreeting: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = RoyalNavy,
        shadowElevation = 6.dp,
        border = BorderStroke(1.5.dp, TorchGold.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(RoyalNavyDark, RoyalNavy, RoyalNavyMid)
                    )
                )
                .padding(16.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CharacterAvatar(
                        character = HistoriosCharacter.HISTORIOS,
                        size = 58.dp,
                        isSpeaking = isHistoriosSpeaking
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مرحباً يا $studentName! 👋",
                            style = MaterialTheme.typography.titleLarge,
                            color = TorchGoldLight
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "«هيا نكتشف أسرار التاريخ ونجمع الذهب والنجوم!»",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = TorchGold,
                        modifier = Modifier
                            .size(44.dp)
                            .clickable(onClick = onSpeakGreeting)
                            .testTag("mascot_greeting_audio")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "استمع لترحيب تاريخيوس",
                                tint = InkBrown,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Progress tracker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تقدّمك في المقطع الأول",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Text(
                        text = "$completedCount / $totalLessons دروس",
                        style = MaterialTheme.typography.labelMedium,
                        color = TorchGoldLight
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressRatio.coerceAtLeast(0.06f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.horizontalGradient(listOf(TorchAmber, TorchGold, TorchGoldLight))
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonPathCard(
    lesson: Lesson,
    isCompleted: Boolean,
    isHighlighted: Boolean,
    onClick: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "lesson_glow")
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (isHighlighted) 1.018f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lesson_card_scale"
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ParchmentSurface,
        shadowElevation = if (isHighlighted) 7.dp else 3.dp,
        border = BorderStroke(
            width = if (isHighlighted || isCompleted) 2.dp else 1.dp,
            color = when {
                isCompleted -> EmeraldSuccess
                isHighlighted -> TorchGold
                else -> ParchmentBorder
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .scale(pulse)
            .clickable(onClick = onClick)
            .testTag("lesson_card_${lesson.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Numbered medallion / Completed check
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(lesson.accentColor, lesson.accentColor.copy(alpha = 0.78f))
                            )
                        )
                        .border(2.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "درس مكتمل",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    } else {
                        Text(
                            text = "${lesson.id}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = lesson.accentColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = lesson.unitTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = lesson.accentColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (isCompleted) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = EmeraldSoft
                            ) {
                                Text(
                                    text = "مكتمل ✓",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldDeep,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = lesson.fullTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                        color = RoyalNavy
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = lesson.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Narrator + Rewards row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CharacterAvatar(character = lesson.primaryNarrator, size = 28.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "بصوت ${lesson.primaryNarrator.arabicName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "+${lesson.xpReward} ⚡",
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalNavy
                    )
                    Text(
                        text = "+${lesson.goldReward} 🪙",
                        style = MaterialTheme.typography.labelMedium,
                        color = TorchGoldDeep
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Tactile3DButton(
                text = if (isCompleted) "راجع الدرس والتمارين" else "ابدأ الدرس التفاعلي",
                onClick = onClick,
                containerColor = if (isCompleted) EmeraldSuccess else lesson.accentColor,
                shadowColor = if (isCompleted) EmeraldDeep else RoyalNavyDark,
                contentColor = Color.White,
                height = 46.dp,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("start_lesson_${lesson.id}")
            )
        }
    }
}

@Composable
private fun TreasureChestPathNode(
    chest: TreasureChest,
    isUnlocked: Boolean,
    isOpened: Boolean,
    alignEnd: Boolean,
    onOpen: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "chest_bounce")
    val bounceY by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (isUnlocked && !isOpened) -6f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "chest_y"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start
    ) {
        // Dotted golden path connector
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
        ) {
            val x = size.width * 0.5f
            drawLine(
                color = if (isUnlocked) TorchGold else ParchmentBorder,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 3.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = when {
                isOpened -> EmeraldSoft
                isUnlocked -> TorchGold.copy(alpha = 0.24f)
                else -> ParchmentCard.copy(alpha = 0.7f)
            },
            border = BorderStroke(
                width = if (isUnlocked && !isOpened) 2.dp else 1.dp,
                color = when {
                    isOpened -> EmeraldSuccess
                    isUnlocked -> TorchGold
                    else -> ParchmentBorder
                }
            ),
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .offset(y = bounceY.dp)
                .clickable(enabled = isUnlocked && !isOpened, onClick = onOpen)
                .testTag("treasure_chest_${chest.id}")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isOpened -> EmeraldSuccess
                                isUnlocked -> TorchGold
                                else -> ParchmentBorder
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            isOpened -> Icons.Default.CheckCircle
                            isUnlocked -> Icons.Default.Redeem
                            else -> Icons.Default.Lock
                        },
                        contentDescription = chest.title,
                        tint = if (isUnlocked && !isOpened) InkBrown else Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chest.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalNavy
                    )
                    Text(
                        text = when {
                            isOpened -> "تم فتح الصندوق وحصد ${chest.bonusGold} دينار 🪙"
                            isUnlocked -> "جاهز للفتح! اضغط لربح +${chest.bonusGold} 🪙 وشارة"
                            else -> "أتمّ الدرس السابق لفتح هذا الكنز (+${chest.bonusGold} 🪙)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isUnlocked && !isOpened) TorchGoldDeep else InkMuted,
                        fontWeight = if (isUnlocked && !isOpened) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
