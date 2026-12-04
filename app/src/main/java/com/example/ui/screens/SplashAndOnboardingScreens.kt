package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CurriculumData
import com.example.model.HistoriosCharacter
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.Tactile3DButton
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkMuted
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentSurface
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavyDark
import com.example.ui.theme.RoyalNavyMid
import com.example.ui.theme.TorchAmber
import com.example.ui.theme.TorchGold
import com.example.ui.theme.TorchGoldDeep
import com.example.ui.theme.TorchGoldLight
import kotlin.math.cos
import kotlin.math.sin

/**
 * Fast, modern, lag-free animated splash screen featuring the Historios 3M emblem,
 * rotating compass astrolabe rings, floating sparkles, and smooth progress bar.
 */
@Composable
fun HistoriosSplashScreen(
    onFinished: () -> Unit
) {
    val progress = remember { Animatable(0f) }
    val infinite = rememberInfiniteTransition(label = "splash_anim")

    val compassAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing)
        ),
        label = "compass_rotate"
    )

    val logoScale by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_pulse"
    )

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1450, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(RoyalNavyMid, RoyalNavy, RoyalNavyDark),
                    radius = 1200f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Rotating historical compass rose & golden sparkles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.42f
            val baseRadius = size.minDimension * 0.38f

            rotate(degrees = compassAngle, pivot = Offset(cx, cy)) {
                drawCircle(
                    color = TorchGold.copy(alpha = 0.14f),
                    radius = baseRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = TorchGoldLight.copy(alpha = 0.10f),
                    radius = baseRadius * 0.78f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5.dp.toPx())
                )
                for (i in 0 until 12) {
                    val rad = Math.toRadians(i * 30.0)
                    val inner = baseRadius * 0.74f
                    val outer = baseRadius * 1.06f
                    drawLine(
                        color = TorchGold.copy(alpha = if (i % 3 == 0) 0.35f else 0.15f),
                        start = Offset(cx + (cos(rad) * inner).toFloat(), cy + (sin(rad) * inner).toFloat()),
                        end = Offset(cx + (cos(rad) * outer).toFloat(), cy + (sin(rad) * outer).toFloat()),
                        strokeWidth = if (i % 3 == 0) 2.5.dp.toPx() else 1.dp.toPx()
                    )
                }
            }

            // Ambient golden dust particles
            for (i in 0 until 16) {
                val angle = Math.toRadians((i * 22.5) + compassAngle * 0.6)
                val dist = baseRadius * (0.65f + (i % 4) * 0.24f)
                val px = cx + (cos(angle) * dist).toFloat()
                val py = cy + (sin(angle) * dist).toFloat()
                drawCircle(
                    color = TorchGoldLight.copy(alpha = 0.25f + (i % 3) * 0.12f),
                    radius = (2.5f + (i % 3) * 1.5f).dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
        ) {
            // Official Historios 3M Emblem
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .scale(logoScale)
                    .clip(RoundedCornerShape(36.dp))
                    .border(3.dp, TorchGold, RoundedCornerShape(36.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.historios_logo),
                    contentDescription = stringResource(R.string.app_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "تاريخيوس — Historios 3M",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 28.sp),
                color = TorchGoldLight,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(34.dp))

            // Sleek animated golden progress bar
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(0.76f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, TorchGold.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.value.coerceIn(0.05f, 1f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(TorchAmber, TorchGold, TorchGoldLight)
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "جاري تجهيز الخرائط والكنوز... ${(progress.value * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = TorchGoldLight.copy(alpha = 0.85f)
                )
            }
        }
    }
}

/**
 * Quick entry onboarding screen: write name or tap a quick name chip, choose companion character
 * with voice preview, or skip immediately.
 */
@Composable
fun QuickEntryOnboardingScreen(
    onComplete: (name: String, character: HistoriosCharacter, playWelcome: Boolean) -> Unit,
    onPreviewCharacterVoice: (HistoriosCharacter) -> Unit
) {
    var studentName by remember { mutableStateOf("") }
    var selectedCharacter by remember { mutableStateOf(HistoriosCharacter.HISTORIOS) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(RoyalNavyDark, RoyalNavy, ParchmentBg, ParchmentBg)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with Skip button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.historios_logo),
                        contentDescription = stringResource(R.string.app_name),
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.5.dp, TorchGold, RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "تاريخيوس 3م",
                        style = MaterialTheme.typography.titleLarge,
                        color = TorchGoldLight
                    )
                }

                TextButton(
                    onClick = { onComplete("بطل التاريخ", selectedCharacter, true) },
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(
                        text = stringResource(R.string.skip_action),
                        style = MaterialTheme.typography.labelLarge,
                        color = TorchGoldLight
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Hero Welcome Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ParchmentSurface,
                shadowElevation = 8.dp,
                border = BorderStroke(1.5.dp, TorchGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "أهلاً بك في رحلة التاريخ التفاعلية!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = RoyalNavy,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "السنة الثالثة متوسط — الجيل الثاني • بطاقات، أصوات، خرائط وكنوز ذهبية",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = studentName,
                        onValueChange = { studentName = it },
                        label = { Text("اكتب اسمك هنا (أو اختر اسماً سريعاً)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalNavy,
                            unfocusedBorderColor = ParchmentBorder,
                            focusedContainerColor = ParchmentBg,
                            unfocusedContainerColor = ParchmentBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Arabic student name chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(CurriculumData.quickStudentNames) { quickName ->
                            val isChosen = studentName == quickName
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isChosen) RoyalNavy else ParchmentBg,
                                border = BorderStroke(1.dp, if (isChosen) TorchGold else ParchmentBorder),
                                modifier = Modifier.clickable { studentName = quickName }
                            ) {
                                Text(
                                    text = quickName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isChosen) TorchGoldLight else InkBrown,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Character selection section
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = TorchGoldDeep,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "اختر شخصيتك المفضلة (اضغط لتجربة الصوت):",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalNavy
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HistoriosCharacter.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { character ->
                            val isSelected = selectedCharacter == character
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) RoyalNavy else ParchmentSurface,
                                shadowElevation = if (isSelected) 6.dp else 2.dp,
                                border = BorderStroke(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) TorchGold else ParchmentBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        selectedCharacter = character
                                        onPreviewCharacterVoice(character)
                                    }
                                    .testTag("character_card_${character.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CharacterAvatar(
                                        character = character,
                                        size = 56.dp,
                                        isSpeaking = isSelected
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = character.arabicName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) TorchGoldLight else RoyalNavy
                                    )
                                    Text(
                                        text = character.roleTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) Color.White.copy(alpha = 0.85f) else character.accentColor
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = character.voiceDescription,
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = if (isSelected) Color.White.copy(alpha = 0.78f) else InkMuted,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(character.accentColor.copy(alpha = if (isSelected) 0.28f else 0.14f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = null,
                                            tint = if (isSelected) TorchGoldLight else character.accentColor,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "استمع",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) TorchGoldLight else InkBrown
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Tactile3DButton(
                text = stringResource(R.string.start_journey),
                onClick = {
                    val finalName = studentName.trim().ifEmpty { "بطل التاريخ" }
                    onComplete(finalName, selectedCharacter, true)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_start_button"),
                containerColor = TorchGold,
                shadowColor = TorchGoldDeep,
                contentColor = InkBrown,
                height = 54.dp
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
