package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AtlasAndReferenceData
import com.example.model.GlossaryCategory
import com.example.model.GlossaryEntry
import com.example.model.HistoriosCharacter
import com.example.model.MapExpansionNode
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.Tactile3DButton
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
import com.example.ui.theme.SeaTurquoise
import com.example.ui.theme.SeaTurquoiseSoft
import com.example.ui.theme.TorchGold
import com.example.ui.theme.TorchGoldDeep
import com.example.ui.theme.TorchGoldLight
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private enum class MapsSubTab(val label: String) {
    INTERACTIVE_MAP("خريطة التوسعات"),
    GLOSSARY("القاموس والتواريخ"),
    PAGE_READER("تصفح الصفحات")
}

private data class StudySheetPage(
    val pageNumber: Int,
    val title: String,
    val subtitle: String,
    val lines: List<String>,
    val speechText: String,
    val accent: Color
)

private val studyPages = listOf(
    StudySheetPage(
        pageNumber = 1,
        title = "بطاقة منهجية: قراءة الخريطة التاريخية",
        subtitle = "الدرس الأول — الوثائق التاريخية",
        lines = listOf(
            "1. العنوان: يحدّد موضوع الخريطة بدقة.",
            "2. الإطار الزماني والمكاني: متى وأين وقع الحدث التاريخي.",
            "3. المقياس: يوضّح نسبة تصغير المسافات على الخريطة.",
            "4. المفتاح: يشرح دلالات الرموز والألوان والأسهم.",
            "5. التفسير والتحليل: ربط الرموز بالأحداث واستخلاص الحقائق.",
            "6. الدور والأهمية: تحديد المواقع وتوضيح امتداد الدول وتوثيق التاريخ."
        ),
        speechText = "الصَّفْحَةُ الأُولَى: مَنْهَجِيَّةُ قِرَاءَةِ الخَرِيطَةِ التَّارِيخِيَّةِ. نَبْدَأُ بِالتَّقْدِيمِ: العُنْوَانُ وَالإِطَارُ الزَّمَانِيُّ وَالمَكَانِيُّ وَالمِقْيَاسُ وَالمِفْتَاحُ، ثُمَّ التَّفْسِيرُ وَالتَّحْلِيلُ وَأَخِيراً الأَهَمِّيَّةُ.",
        accent = SeaTurquoise
    ),
    StudySheetPage(
        pageNumber = 2,
        title = "مخطط هيكلة الدولة العثمانية",
        subtitle = "الدرس الثاني — النشأة والتطور",
        lines = listOf(
            "• الأصل: قبيلة قايي التركية من آسيا الوسطى ← الهجرة إلى الأناضول مع أرطغرل.",
            "• التأسيس: 1299م على يد عثمان بن أرطغرل.",
            "• الحكم: السلطان ← الصدر الأعظم (الوزير الأول) ← الديوان الهمايوني.",
            "• الإدارة: تقسيم الدولة إلى إيالات (ولايات) وسناجق (مقاطعات).",
            "• الجيش: فرقة الإنكشاريين + فرقة الصكبان + الجيش البحري (الأسطول).",
            "• الحضارة: بناء المساجد والمدارس وازدهار الخط والعلوم والتجارة."
        ),
        speechText = "الصَّفْحَةُ الثَّانِيَةُ: هَيْكَلَةُ الدَّوْلَةِ العُثْمَانِيَّةِ. تَأَسَّسَتْ سَنَةَ أَلْفٍ وَمِائَتَيْنِ وَتِسْعٍ وَتِسْعِينَ، وَيَحْكُمُهَا السُّلْطَانُ وَالصَّدْرُ الأَعْظَمُ، وَيَحْمِيهَا جَيْشُ الإِنْكِشَارِيَّةِ وَالصَّكْبَانِ وَالأُسْطُولُ البَحْرِيُّ.",
        accent = TorchGold
    ),
    StudySheetPage(
        pageNumber = 3,
        title = "أطلس الفتوحات والتواريخ المعلمية",
        subtitle = "الدرس الثالث — التوسعات في القارات الثلاث",
        lines = listOf(
            "• 1299م: تأسيس الإمارة العثمانية وتوحيد الأناضول.",
            "• 1389م: التوسع في البلقان واليونان جنوب شرق أوروبا.",
            "• 29 ماي 1453م: فتح القسطنطينية على يد محمد الفاتح وبداية العصور الحديثة.",
            "• 1516م: معركة مرج دابق وضم بلاد الشام (سليم الأول).",
            "• 1517م: معركة الريدانية وضم مصر والحجاز وإعلان الخلافة الإسلامية.",
            "• 1518م: انضمام الجزائر رسمياً للدولة العثمانية لصدّ التحرش الإسباني."
        ),
        speechText = "الصَّفْحَةُ الثَّالِثَةُ: التَّوَارِيخُ المَعْلَمِيَّةُ لِلْفُتُوحَاتِ. أَلْفٌ وَمِائَتَانِ وَتِسْعٌ وَتِسْعُونَ التَّأْسِيسُ، أَلْفٌ وَأَرْبَعِمِائَةٍ وَثَلَاثٌ وَخَمْسُونَ فَتْحُ القُسْطَنْطِينِيَّةِ، وَأَلْفٌ وَخَمْسِمِائَةٍ وَسَبْعَ عَشْرَةَ ضَمُّ مِصْرَ وَإِعْلَانُ الخِلَافَةِ.",
        accent = OttomanCrimson
    ),
    StudySheetPage(
        pageNumber = 4,
        title = "بطاقة مصطلحات الإدماج الجزئي",
        subtitle = "الدرس الرابع — العلاقات الخارجية",
        lines = listOf(
            "• معركة نافارين (1827م): تحطيم الأسطول العثماني والجزائري أمام أوروبا.",
            "• مؤتمر برلين (1878م): مؤتمر أوروبي لاقتسام ممتلكات الدولة العثمانية.",
            "• الإتاوات: رسوم وهدايا سنوية تدفعها الدول لحماية سفنها في المتوسط.",
            "• القرصنة: لصوصية بحرية استغلّتها أوروبا لتشويه الأسطول الجزائري.",
            "• التحرش الإسباني: حملات إسبانيا العسكرية على سواحل الجزائر مطلع ق 16م."
        ),
        speechText = "الصَّفْحَةُ الرَّابِعَةُ: مُصْطَلَحَاتُ الإِدْمَاجِ الجُزْئِيِّ. مَعْرَكَةُ نَافَارِينَ، مُؤْتَمَرُ بَرْلِينَ، الإِتَاوَاتُ، القَرْصَنَةُ، وَالتَّحَرُّشُ الإِسْبَانِيُّ.",
        accent = EmeraldSuccess
    )
)

@Composable
fun MapsAndGlossaryScreen(
    onSpeak: (HistoriosCharacter, String) -> Unit,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSubTab by remember { mutableStateOf(MapsSubTab.INTERACTIVE_MAP) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ParchmentBg)
    ) {
        // Sub-navigation Segmented Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(RoyalNavy)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MapsSubTab.entries.forEach { tab ->
                val selected = tab == activeSubTab
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) TorchGold else Color.White.copy(alpha = 0.12f),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            onPlayClick()
                            activeSubTab = tab
                        }
                        .testTag("maps_subtab_${tab.name.lowercase()}")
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

        when (activeSubTab) {
            MapsSubTab.INTERACTIVE_MAP -> InteractiveOttomanMapView(
                onSpeak = onSpeak,
                onPlayClick = onPlayClick
            )
            MapsSubTab.GLOSSARY -> GlossaryView(
                onSpeak = onSpeak,
                onPlayClick = onPlayClick
            )
            MapsSubTab.PAGE_READER -> ZoomablePageReaderView(
                onSpeak = onSpeak,
                onPlayClick = onPlayClick
            )
        }
    }
}

@Composable
private fun InteractiveOttomanMapView(
    onSpeak: (HistoriosCharacter, String) -> Unit,
    onPlayClick: () -> Unit
) {
    val nodes = AtlasAndReferenceData.mapNodes
    val arrows = AtlasAndReferenceData.mapArrows
    var selectedNode by remember { mutableStateOf(nodes.first { it.id == "constantinople" }) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var visiblePhaseStep by remember { mutableIntStateOf(6) }
    var isReplaying by remember { mutableStateOf(false) }

    val infinite = rememberInfiniteTransition(label = "map_anim")
    val arrowDashPhase by infinite.animateFloat(
        initialValue = 36f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "arrow_flow"
    )
    val pinPulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pin_pulse"
    )

    LaunchedEffect(isReplaying) {
        if (isReplaying) {
            for (step in 1..6) {
                visiblePhaseStep = step
                val arrow = arrows.firstOrNull { it.phaseOrder == step }
                if (arrow != null) {
                    nodes.firstOrNull { it.id == arrow.toId }?.let { selectedNode = it }
                }
                delay(1100)
            }
            isReplaying = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Title & Controls row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "خريطة توسعات الدولة العثمانية",
                    style = MaterialTheme.typography.titleLarge,
                    color = RoyalNavy
                )
                Text(
                    text = "اضغط على أي موقع للاستماع أو كبّر الخريطة بالأصابع",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = {
                        onPlayClick()
                        zoomScale = (zoomScale + 0.25f).coerceAtMost(2.5f)
                    },
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(RoyalNavy)
                ) {
                    Icon(Icons.Default.ZoomIn, contentDescription = "تكبير الخريطة", tint = TorchGoldLight, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = {
                        onPlayClick()
                        zoomScale = (zoomScale - 0.25f).coerceAtLeast(1f)
                        if (zoomScale <= 1f) panOffset = Offset.Zero
                    },
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(RoyalNavy)
                ) {
                    Icon(Icons.Default.ZoomOut, contentDescription = "تصغير الخريطة", tint = TorchGoldLight, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = {
                        onPlayClick()
                        zoomScale = 1f
                        panOffset = Offset.Zero
                    },
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(ParchmentCard)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "إعادة الضبط", tint = InkBrown, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Interactive Canvas Map Container
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF174568),
            shadowElevation = 6.dp,
            border = BorderStroke(2.5.dp, TorchGold),
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
                .clipToBounds()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val newScale = (zoomScale * zoom).coerceIn(1f, 2.5f)
                        zoomScale = newScale
                        if (newScale > 1f) {
                            val maxPan = 220f * (newScale - 1f)
                            panOffset = Offset(
                                x = (panOffset.x + pan.x).coerceIn(-maxPan, maxPan),
                                y = (panOffset.y + pan.y).coerceIn(-maxPan, maxPan)
                            )
                        } else {
                            panOffset = Offset.Zero
                        }
                    }
                }
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = zoomScale,
                        scaleY = zoomScale,
                        translationX = panOffset.x,
                        translationY = panOffset.y
                    )
            ) {
                val mapW = constraints.maxWidth.toFloat()
                val mapH = constraints.maxHeight.toFloat()

                // Stylized Historical Mediterranean & 3-Continent Parchment Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Sea gradient
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF1B557A), Color(0xFF123A58))
                        )
                    )

                    // Subtle coordinate grid lines
                    for (i in 1..5) {
                        val y = size.height * i / 6f
                        drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, y), Offset(size.width, y), 1f)
                    }
                    for (j in 1..6) {
                        val x = size.width * j / 7f
                        drawLine(Color.White.copy(alpha = 0.08f), Offset(x, 0f), Offset(x, size.height), 1f)
                    }

                    val landFill = Color(0xFFEBD7B0)
                    val landStroke = Color(0xFFB38F59)

                    // Europe & Balkans landmass (top-left to center)
                    val europePath = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(size.width * 0.64f, 0f)
                        lineTo(size.width * 0.56f, size.height * 0.34f)
                        lineTo(size.width * 0.44f, size.height * 0.36f)
                        lineTo(size.width * 0.34f, size.height * 0.25f)
                        lineTo(size.width * 0.16f, size.height * 0.33f)
                        lineTo(0f, size.height * 0.28f)
                        close()
                    }
                    drawPath(europePath, landFill)
                    drawPath(europePath, landStroke, style = Stroke(2.dp.toPx()))

                    // Anatolia, Levant & Arabian Peninsula (right side)
                    val asiaPath = Path().apply {
                        moveTo(size.width * 0.56f, size.height * 0.36f)
                        lineTo(size.width * 0.96f, size.height * 0.28f)
                        lineTo(size.width, size.height * 0.96f)
                        lineTo(size.width * 0.71f, size.height * 0.96f)
                        lineTo(size.width * 0.68f, size.height * 0.62f)
                        lineTo(size.width * 0.58f, size.height * 0.52f)
                        close()
                    }
                    drawPath(asiaPath, Color(0xFFF2E2C2))
                    drawPath(asiaPath, landStroke, style = Stroke(2.dp.toPx()))

                    // North Africa (Algiers to Egypt)
                    val africaPath = Path().apply {
                        moveTo(0f, size.height * 0.52f)
                        lineTo(size.width * 0.26f, size.height * 0.48f)
                        lineTo(size.width * 0.44f, size.height * 0.58f)
                        lineTo(size.width * 0.65f, size.height * 0.61f)
                        lineTo(size.width * 0.67f, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(africaPath, Color(0xFFE7CE9E))
                    drawPath(africaPath, landStroke, style = Stroke(2.dp.toPx()))

                    // Animated Expansion Arrows
                    val nodeMap = nodes.associateBy { it.id }
                    arrows.filter { it.phaseOrder <= visiblePhaseStep }.forEach { arrow ->
                        val from = nodeMap[arrow.fromId]
                        val to = nodeMap[arrow.toId]
                        if (from != null && to != null) {
                            val start = Offset(from.xFraction * size.width, from.yFraction * size.height)
                            val end = Offset(to.xFraction * size.width, to.yFraction * size.height)
                            val mid = Offset(
                                (start.x + end.x) / 2f,
                                ((start.y + end.y) / 2f) - 22f
                            )
                            val curve = Path().apply {
                                moveTo(start.x, start.y)
                                quadraticTo(mid.x, mid.y, end.x, end.y)
                            }
                            drawPath(
                                path = curve,
                                color = arrow.color,
                                style = Stroke(
                                    width = 3.2.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), arrowDashPhase)
                                )
                            )
                        }
                    }

                    // Mini compass rose bottom-left
                    val cCenter = Offset(size.width * 0.09f, size.height * 0.87f)
                    drawCircle(RoyalNavyDark.copy(alpha = 0.72f), 18.dp.toPx(), cCenter)
                    drawCircle(TorchGold, 18.dp.toPx(), cCenter, style = Stroke(1.5.dp.toPx()))
                    drawLine(TorchGoldLight, Offset(cCenter.x, cCenter.y - 12.dp.toPx()), Offset(cCenter.x, cCenter.y + 12.dp.toPx()), 2.dp.toPx())
                    drawLine(TorchGoldLight, Offset(cCenter.x - 12.dp.toPx(), cCenter.y), Offset(cCenter.x + 12.dp.toPx(), cCenter.y), 2.dp.toPx())
                }

                // Interactive Region Pins overlaid accurately
                nodes.forEach { node ->
                    val isSelected = selectedNode.id == node.id
                    val px = (node.xFraction * mapW).roundToInt()
                    val py = (node.yFraction * mapH).roundToInt()

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .offset { IntOffset(px - 44, py - 24) }
                            .clickable {
                                onPlayClick()
                                selectedNode = node
                            }
                            .testTag("map_pin_${node.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) (22.dp * pinPulse) else 18.dp)
                                .clip(CircleShape)
                                .background(node.color)
                                .border(2.dp, Color.White, CircleShape)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) RoyalNavyDark else RoyalNavyDark.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, if (isSelected) TorchGold else Color.White.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = node.yearLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = if (isSelected) TorchGoldLight else Color.White,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }

        // Animated step-by-step conquest replay button
        Tactile3DButton(
            text = if (isReplaying) "جاري عرض مراحل التوسع..." else "شاهد التوسعات العثمانية خطوة بخطوة",
            onClick = {
                onPlayClick()
                isReplaying = true
            },
            enabled = !isReplaying,
            containerColor = RoyalNavy,
            shadowColor = RoyalNavyDark,
            contentColor = TorchGoldLight,
            height = 44.dp,
            leadingIcon = {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = TorchGold, modifier = Modifier.size(20.dp))
            },
            modifier = Modifier.fillMaxWidth().testTag("replay_map_expansion")
        )

        // Quick region selector chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(nodes) { node ->
                val isSelected = selectedNode.id == node.id
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) node.color else ParchmentSurface,
                    border = BorderStroke(1.dp, if (isSelected) RoyalNavyDark else ParchmentBorder),
                    modifier = Modifier.clickable {
                        onPlayClick()
                        selectedNode = node
                    }
                ) {
                    Text(
                        text = "${node.name} (${node.yearLabel})",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) Color.White else InkBrown,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Selected Location Detail Card with Character Narration
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ParchmentSurface,
            shadowElevation = 4.dp,
            border = BorderStroke(2.dp, selectedNode.color),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        CharacterAvatar(character = selectedNode.narrator, size = 44.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = selectedNode.phaseTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = selectedNode.color
                            )
                            Text(
                                text = "${selectedNode.name} — ${selectedNode.yearLabel}",
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalNavy
                            )
                        }
                    }
                    IconButton(
                        onClick = { onSpeak(selectedNode.narrator, selectedNode.speechText) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(TorchGold)
                            .testTag("map_node_speak")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "استمع لشرح الموقع", tint = InkBrown)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = selectedNode.details,
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkBrown
                )
            }
        }
        Spacer(modifier = Modifier.height(70.dp))
    }
}

@Composable
private fun GlossaryView(
    onSpeak: (HistoriosCharacter, String) -> Unit,
    onPlayClick: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(GlossaryCategory.ALL) }

    val filtered = remember(query, selectedCategory) {
        AtlasAndReferenceData.glossaryEntries.filter { entry ->
            val catMatch = selectedCategory == GlossaryCategory.ALL || entry.category == selectedCategory
            val qMatch = query.isBlank() ||
                entry.term.contains(query, ignoreCase = true) ||
                entry.definition.contains(query, ignoreCase = true)
            catMatch && qMatch
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث عن مصطلح، شخصية، أو تاريخ (مثلاً: نافارين، البلقان...)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = RoyalNavy) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalNavy,
                    unfocusedBorderColor = ParchmentBorder,
                    focusedContainerColor = ParchmentSurface,
                    unfocusedContainerColor = ParchmentSurface
                ),
                modifier = Modifier.fillMaxWidth().testTag("glossary_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GlossaryCategory.entries) { cat ->
                    val active = cat == selectedCategory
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

        items(filtered, key = { it.id }) { entry ->
            GlossaryItemCard(
                entry = entry,
                onListen = { onSpeak(HistoriosCharacter.SARA, entry.speechText) }
            )
        }

        item { Spacer(modifier = Modifier.height(74.dp)) }
    }
}

@Composable
private fun GlossaryItemCard(
    entry: GlossaryEntry,
    onListen: () -> Unit
) {
    val badgeColor = when (entry.category) {
        GlossaryCategory.TERM -> SeaTurquoise
        GlossaryCategory.PERSON -> OttomanCrimson
        GlossaryCategory.DATE -> TorchGoldDeep
        GlossaryCategory.ALL -> RoyalNavy
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ParchmentSurface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, ParchmentBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = badgeColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = entry.shortTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = entry.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = entry.term,
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalNavy
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = entry.definition,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkBrown
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            IconButton(
                onClick = onListen,
                modifier = Modifier
                    .size(44.dp)
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(SeaTurquoiseSoft)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "نطق ${entry.term}",
                    tint = SeaTurquoise
                )
            }
        }
    }
}

@Composable
private fun ZoomablePageReaderView(
    onSpeak: (HistoriosCharacter, String) -> Unit,
    onPlayClick: () -> Unit
) {
    var currentPageIdx by remember { mutableIntStateOf(0) }
    var textScale by remember { mutableFloatStateOf(1f) }
    val page = studyPages[currentPageIdx]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Zoom & Narration Controls Bar
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = RoyalNavy,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = TorchGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "صفحة ${page.pageNumber} / ${studyPages.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            onPlayClick()
                            textScale = (textScale + 0.12f).coerceAtMost(1.45f)
                        },
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Icon(Icons.Default.ZoomIn, contentDescription = "تكبير الخط", tint = TorchGoldLight, modifier = Modifier.size(20.dp))
                    }
                    IconButton(
                        onClick = {
                            onPlayClick()
                            textScale = (textScale - 0.12f).coerceAtLeast(0.85f)
                        },
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Icon(Icons.Default.ZoomOut, contentDescription = "تصغير الخط", tint = TorchGoldLight, modifier = Modifier.size(20.dp))
                    }
                    IconButton(
                        onClick = { onSpeak(HistoriosCharacter.SARA, page.speechText) },
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(TorchGold)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "قراءة الصفحة بصوت سارة", tint = InkBrown, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Parchment Study Page
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ParchmentSurface,
            shadowElevation = 5.dp,
            border = BorderStroke(2.dp, page.accent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = page.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = page.accent
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = page.title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = (20f * textScale).sp,
                        lineHeight = (28f * textScale).sp
                    ),
                    color = RoyalNavy
                )
                Spacer(modifier = Modifier.height(14.dp))
                page.lines.forEach { line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = (16f * textScale).sp,
                            lineHeight = (25f * textScale).sp
                        ),
                        color = InkBrown,
                        modifier = Modifier.padding(vertical = 5.dp)
                    )
                }
            }
        }

        // Page Turn Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Tactile3DButton(
                text = "الصفحة السابقة",
                onClick = {
                    if (currentPageIdx > 0) {
                        onPlayClick()
                        currentPageIdx--
                    }
                },
                enabled = currentPageIdx > 0,
                containerColor = ParchmentCard,
                shadowColor = ParchmentBorder,
                contentColor = InkBrown,
                modifier = Modifier.weight(1f),
                height = 46.dp
            )
            Tactile3DButton(
                text = "الصفحة التالية",
                onClick = {
                    if (currentPageIdx < studyPages.lastIndex) {
                        onPlayClick()
                        currentPageIdx++
                    }
                },
                enabled = currentPageIdx < studyPages.lastIndex,
                containerColor = RoyalNavy,
                shadowColor = RoyalNavyDark,
                contentColor = TorchGoldLight,
                modifier = Modifier.weight(1f),
                height = 46.dp
            )
        }
        Spacer(modifier = Modifier.height(74.dp))
    }
}
