package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SpeechUiState
import com.example.data.CurriculumData
import com.example.model.HistoriosCharacter
import com.example.model.StudentProgress
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkMuted
import com.example.ui.theme.OttomanCrimson
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentCard
import com.example.ui.theme.ParchmentSurface
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavyDark
import com.example.ui.theme.RoyalNavyMid
import com.example.ui.theme.SeaTurquoise
import com.example.ui.theme.StarGold
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.TorchAmber
import com.example.ui.theme.TorchGold
import com.example.ui.theme.TorchGoldDeep
import com.example.ui.theme.TorchGoldLight
import com.example.ui.theme.XpElectric
import com.example.viewmodel.RewardPopupData
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Tactile 3D extruded button with spring press depth for a premium gamified learning feel.
 */
@Composable
fun Tactile3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = TorchGold,
    shadowColor: Color = TorchGoldDeep,
    contentColor: Color = InkBrown,
    enabled: Boolean = true,
    height: Dp = 52.dp,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val depth = 5.dp
    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled) depth else 0.dp,
        animationSpec = spring(stiffness = 700f),
        label = "btn_3d_offset"
    )
    val effectiveContainer = if (enabled) containerColor else ParchmentBorder
    val effectiveShadow = if (enabled) shadowColor else InkMuted.copy(alpha = 0.4f)
    val effectiveContent = if (enabled) contentColor else InkMuted

    Box(
        modifier = modifier
            .height(height + depth)
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
    ) {
        // 3D Bottom extruded shadow lip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(16.dp))
                .background(effectiveShadow)
        )
        // Top tactile face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            effectiveContainer.copy(alpha = 0.96f),
                            effectiveContainer
                        )
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = effectiveContent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Custom stylized avatar medallion for each of the four Historios 3M characters.
 */
@Composable
fun CharacterAvatar(
    character: HistoriosCharacter,
    size: Dp = 48.dp,
    isSpeaking: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "avatar_pulse")
    val pulseScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (isSpeaking) 1.14f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSpeaking) 550 else 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "avatar_scale"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (isSpeaking) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = character.accentColor.copy(alpha = 0.32f),
                    radius = (this.size.minDimension / 2f) * pulseScale
                )
            }
        }

        if (character == HistoriosCharacter.HISTORIOS) {
            Image(
                painter = painterResource(id = R.drawable.historios_logo),
                contentDescription = character.arabicName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size - 4.dp)
                    .clip(CircleShape)
                    .border(2.dp, TorchGold, CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(size - 4.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(character.accentColor, character.secondaryColor)
                        )
                    )
                    .border(2.dp, TorchGoldLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                    val w = this.size.width
                    val h = this.size.height
                    when (character) {
                        HistoriosCharacter.JUGURTHA -> {
                            // Stylized ancient commander helmet & plume crest
                            val crest = Path().apply {
                                moveTo(w * 0.25f, h * 0.34f)
                                quadraticTo(w * 0.5f, h * 0.02f, w * 0.78f, h * 0.34f)
                                lineTo(w * 0.65f, h * 0.38f)
                                lineTo(w * 0.35f, h * 0.38f)
                                close()
                            }
                            drawPath(crest, TorchGold)
                            drawCircle(Color(0xFFFFE5C2), radius = w * 0.22f, center = Offset(w * 0.5f, h * 0.58f))
                            // Helmet brow & cheek guards
                            drawArc(
                                color = Color(0xFFD99B26),
                                startAngle = 195f,
                                sweepAngle = 150f,
                                useCenter = true,
                                topLeft = Offset(w * 0.22f, h * 0.28f),
                                size = Size(w * 0.56f, h * 0.44f)
                            )
                            // Noble beard silhouette
                            drawArc(
                                color = Color(0xFF2B1810),
                                startAngle = 15f,
                                sweepAngle = 150f,
                                useCenter = true,
                                topLeft = Offset(w * 0.29f, h * 0.54f),
                                size = Size(w * 0.42f, h * 0.32f)
                            )
                        }
                        HistoriosCharacter.SARA -> {
                            // Scholar compass star & golden scroll badge
                            val star = Path().apply {
                                moveTo(w * 0.5f, h * 0.08f)
                                lineTo(w * 0.60f, h * 0.40f)
                                lineTo(w * 0.92f, h * 0.50f)
                                lineTo(w * 0.60f, h * 0.60f)
                                lineTo(w * 0.50f, h * 0.92f)
                                lineTo(w * 0.40f, h * 0.60f)
                                lineTo(w * 0.08f, h * 0.50f)
                                lineTo(w * 0.40f, h * 0.40f)
                                close()
                            }
                            drawPath(star, TorchGoldLight)
                            drawCircle(Color.White, radius = w * 0.14f, center = Offset(w * 0.5f, h * 0.5f))
                        }
                        HistoriosCharacter.AMINE -> {
                            // Energetic golden lightning bolt emblem
                            val bolt = Path().apply {
                                moveTo(w * 0.58f, h * 0.10f)
                                lineTo(w * 0.26f, h * 0.54f)
                                lineTo(w * 0.49f, h * 0.54f)
                                lineTo(w * 0.40f, h * 0.90f)
                                lineTo(w * 0.76f, h * 0.44f)
                                lineTo(w * 0.52f, h * 0.44f)
                                close()
                            }
                            drawPath(bolt, TorchGoldLight)
                        }
                        HistoriosCharacter.HISTORIOS -> Unit
                    }
                }
            }
        }
    }
}

/**
 * Slim, animated top HUD displaying student name, streak, XP, gold dinars, stars, unlimited energy, sound toggle & profile.
 */
@Composable
fun CompactTopHud(
    progress: StudentProgress,
    onToggleMute: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Surface(
        color = RoyalNavyDark,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Profile & Student Name pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(RoyalNavyMid)
                        .border(1.dp, TorchGold.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                        .clickable(onClick = onOpenProfile)
                        .padding(start = 4.dp, end = 10.dp, top = 3.dp, bottom = 3.dp)
                        .testTag("profile_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CharacterAvatar(
                        character = progress.selectedCharacter,
                        size = 30.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = progress.studentName,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Audio mute toggle + Profile icon
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier
                            .size(40.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_sound_button")
                    ) {
                        Icon(
                            imageVector = if (progress.isSoundMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(R.string.toggle_sound),
                            tint = if (progress.isSoundMuted) OttomanCrimson else TorchGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier
                            .size(40.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("open_profile_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = stringResource(R.string.open_profile),
                            tint = TorchGoldLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            // Compact gamified stats strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudStatPill(emoji = "🔥", value = "${progress.streakDays}", tint = StreakFlame)
                HudStatPill(emoji = "⚡", value = "${progress.xp}", tint = XpElectric)
                HudStatPill(emoji = "🪙", value = "${progress.goldDinars}", tint = TorchGold)
                HudStatPill(emoji = "⭐", value = "${progress.stars}", tint = StarGold)
                HudStatPill(emoji = "∞", value = "طاقة", tint = EmeraldSuccess)
            }
        }
    }
}

@Composable
private fun HudStatPill(emoji: String, value: String, tint: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(RoyalNavy.copy(alpha = 0.92f))
            .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = emoji, fontSize = 12.sp)
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = Color.White,
            maxLines = 1
        )
    }
}

/**
 * Floating live voice banner when any character is narrating.
 */
@Composable
fun VoiceSpeakingBanner(
    speechState: SpeechUiState,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = speechState.isSpeaking && speechState.speakingCharacter != null,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier
    ) {
        val character = speechState.speakingCharacter ?: HistoriosCharacter.HISTORIOS
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = RoyalNavyDark,
            shadowElevation = 8.dp,
            border = BorderStroke(1.5.dp, character.accentColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CharacterAvatar(
                    character = character,
                    size = 38.dp,
                    isSpeaking = true
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = character.accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${character.arabicName} يتحدث...",
                            style = MaterialTheme.typography.labelMedium,
                            color = character.accentColor
                        )
                    }
                    Text(
                        text = speechState.previewText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onStop,
                    modifier = Modifier
                        .size(40.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("stop_tts_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = stringResource(R.string.stop_listening),
                        tint = TorchGoldLight
                    )
                }
            }
        }
    }
}

private data class ConfettiParticle(
    val xStart: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val color: Color,
    val spinSpeed: Float,
    val initialAngle: Float
)

/**
 * Full-screen golden confetti celebration burst rendered smoothly on Compose Canvas.
 */
@Composable
fun GoldenConfettiOverlay(
    burstId: Int,
    modifier: Modifier = Modifier
) {
    if (burstId <= 0) return

    val progress = remember(burstId) { Animatable(0f) }
    val particles = remember(burstId) {
        val rnd = Random(burstId * 997)
        val palette = listOf(TorchGold, TorchGoldLight, TorchAmber, EmeraldSuccess, OttomanCrimson, SeaTurquoise, Color.White)
        List(70) {
            ConfettiParticle(
                xStart = rnd.nextFloat(),
                vx = (rnd.nextFloat() - 0.5f) * 0.45f,
                vy = 0.55f + rnd.nextFloat() * 0.85f,
                size = 8f + rnd.nextFloat() * 12f,
                color = palette[rnd.nextInt(palette.size)],
                spinSpeed = (rnd.nextFloat() - 0.5f) * 720f,
                initialAngle = rnd.nextFloat() * 360f
            )
        }
    }

    LaunchedEffect(burstId) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2200, easing = LinearEasing)
        )
    }

    if (progress.value < 1f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val t = progress.value
            val alpha = if (t > 0.75f) ((1f - t) / 0.25f).coerceIn(0f, 1f) else 1f
            particles.forEach { p ->
                val px = (p.xStart + p.vx * t) * size.width
                val py = (-0.08f + p.vy * t + 0.35f * t * t) * size.height
                val angle = p.initialAngle + p.spinSpeed * t
                rotate(degrees = angle, pivot = Offset(px, py)) {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(px - p.size / 2f, py - p.size / 4f),
                        size = Size(p.size, p.size * 0.55f)
                    )
                }
            }
        }
    }
}

/**
 * Reward celebration dialog displayed after lesson completion or opening a treasure chest.
 */
@Composable
fun RewardCelebrationDialog(
    data: RewardPopupData,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ParchmentSurface,
        shape = RoundedCornerShape(26.dp),
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "🏆", fontSize = 44.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = data.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = RoyalNavy,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = data.subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = TorchGold.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, TorchGold)
                    ) {
                        Text(
                            text = "+${data.goldEarned} 🪙 دينار",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkBrown,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = XpElectric.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, XpElectric)
                    ) {
                        Text(
                            text = "+${data.xpEarned} ⚡ XP",
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalNavy,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                if (data.badgeTitle != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldSuccess.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, EmeraldSuccess)
                    ) {
                        Text(
                            text = "🎖️ ${data.badgeTitle}",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldDeep,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Tactile3DButton(
                text = "رائع! متابعة",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().testTag("dismiss_reward_dialog"),
                containerColor = EmeraldSuccess,
                shadowColor = EmeraldDeep,
                contentColor = Color.White,
                height = 46.dp
            )
        }
    )
}

/**
 * Student Profile & Historical Badges modal bottom sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileAndBadgesSheet(
    progress: StudentProgress,
    onDismiss: () -> Unit,
    onSaveProfile: (String, HistoriosCharacter) -> Unit,
    onPreviewVoice: (HistoriosCharacter) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var nameInput by remember(progress.studentName) { mutableStateOf(progress.studentName) }
    var chosenCharacter by remember(progress.selectedCharacter) { mutableStateOf(progress.selectedCharacter) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ParchmentBg,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الملف الشخصي والشارات التاريخية",
                    style = MaterialTheme.typography.titleLarge,
                    color = RoyalNavy
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = InkMuted)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("اسم التلميذ") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalNavy,
                    unfocusedBorderColor = ParchmentBorder,
                    focusedContainerColor = ParchmentSurface,
                    unfocusedContainerColor = ParchmentSurface
                ),
                modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "اختر شخصيتك المرافقة (اضغط للاستماع لنبرتها):",
                style = MaterialTheme.typography.titleMedium,
                color = RoyalNavy
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(HistoriosCharacter.entries) { character ->
                    val selected = chosenCharacter == character
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) RoyalNavy else ParchmentSurface,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) TorchGold else ParchmentBorder
                        ),
                        modifier = Modifier
                            .width(126.dp)
                            .clickable {
                                chosenCharacter = character
                                onPreviewVoice(character)
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CharacterAvatar(character = character, size = 48.dp, isSpeaking = selected)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = character.arabicName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) TorchGoldLight else InkBrown
                            )
                            Text(
                                text = character.roleTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selected) Color.White.copy(alpha = 0.8f) else InkMuted,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Tactile3DButton(
                text = "حفظ التعديلات",
                onClick = {
                    onSaveProfile(nameInput, chosenCharacter)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().testTag("save_profile_button"),
                containerColor = TorchGold,
                shadowColor = TorchGoldDeep,
                contentColor = InkBrown,
                height = 48.dp
            )

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "الشارات التاريخية (${progress.unlockedBadgeIds.size} / ${CurriculumData.badges.size})",
                style = MaterialTheme.typography.titleMedium,
                color = RoyalNavy
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CurriculumData.badges.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { badge ->
                            val unlocked = progress.unlockedBadgeIds.contains(badge.id)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (unlocked) ParchmentSurface else ParchmentCard.copy(alpha = 0.55f),
                                border = BorderStroke(
                                    1.dp,
                                    if (unlocked) badge.color else ParchmentBorder
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (unlocked) badge.symbolText else "🔒",
                                        fontSize = 24.sp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = badge.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (unlocked) InkBrown else InkMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = badge.description,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                            color = InkMuted,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
