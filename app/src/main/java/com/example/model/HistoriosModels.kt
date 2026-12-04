package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.OttomanCrimson
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SeaTurquoise
import com.example.ui.theme.TorchGold

enum class MainTab(val title: String) {
    PATH("المسار"),
    MAPS_GLOSSARY("الخرائط"),
    SUMMARIES("الملخصات"),
    QUIZ("اختبر نفسك"),
    EXAMS_YOUTUBE("الفروض")
}

enum class HistoriosCharacter(
    val arabicName: String,
    val roleTitle: String,
    val voiceDescription: String,
    val greetingLine: String,
    val accentColor: Color,
    val secondaryColor: Color
) {
    HISTORIOS(
        arabicName = "تاريخيوس",
        roleTitle = "التميمة الرئيسية",
        voiceDescription = "صوت مرح وحيوي للترحيب والتحفيز",
        greetingLine = "مَرْحَباً بِكَ فِي تَارِيخْيُوس! هَيَّا نَكْتَشِفْ أَسْرَارَ التَّارِيخِ وَنَجْمَعِ الذَّهَبَ وَالنُّجُومَ!",
        accentColor = TorchGold,
        secondaryColor = RoyalNavy
    ),
    JUGURTHA(
        arabicName = "يوغرطة",
        roleTitle = "القائد التاريخي",
        voiceDescription = "نبرة عميقة وقورة لشرح الفتوحات والدولة العثمانية",
        greetingLine = "أَهْلاً بِكَ يَا بَطَلَ التَّارِيخِ! أَنَا يُوغَرْطَةُ، سَأُرَافِقُكَ فِي رِحْلَةِ الفُتُوحَاتِ وَالدَّوْلَةِ العُثْمَانِيَّةِ.",
        accentColor = OttomanCrimson,
        secondaryColor = Color(0xFF4A1817)
    ),
    SARA(
        arabicName = "سارة",
        roleTitle = "باحثة الخرائط والوثائق",
        voiceDescription = "صوت دافئ وواضح للمصطلحات والخرائط والوثائق",
        greetingLine = "مَرْحَباً صَدِيقِي! أَنَا سَارَةُ، سَنَقْرَأُ مَعاً الخَرَائِطَ التَّارِيخِيَّةَ وَنَفْهَمُ كُلَّ المُصْطَلَحَاتِ بِبَسَاطَةٍ.",
        accentColor = SeaTurquoise,
        secondaryColor = Color(0xFF0A4D59)
    ),
    AMINE(
        arabicName = "أمين",
        roleTitle = "مدرّب التحديات والتمارين",
        voiceDescription = "صوت شاب سريع وحماسي للتمارين والتحديات",
        greetingLine = "هَيَّا بِنَا يَا بَطَل! أَنَا أَمِينُ، جَاهِزٌ لِلتَّحَدِّي السَّرِيعِ وَحَصْدِ أَعْلَى النِّقَاطِ؟",
        accentColor = EmeraldSuccess,
        secondaryColor = Color(0xFF0D5938)
    )
}

data class LessonCard(
    val id: String,
    val badgeLabel: String,
    val title: String,
    val summaryPoints: List<String>,
    val speechText: String,
    val narrator: HistoriosCharacter,
    val accentColor: Color,
    val highlightFact: String? = null
)

data class MindMapBranch(
    val title: String,
    val items: List<String>,
    val color: Color
)

data class LessonMindMap(
    val centerTitle: String,
    val branches: List<MindMapBranch>
)

data class QuizQuestion(
    val id: String,
    val lessonId: Int,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val quickCategory: String = "معارف"
)

data class IntegrationSituation(
    val title: String,
    val context: String,
    val supports: List<String>,
    val instruction: String,
    val interactiveChecks: List<QuizQuestion>,
    val modelIntroduction: String,
    val modelBody: String,
    val modelConclusion: String,
    val speechText: String
)

data class Lesson(
    val id: Int,
    val shortTitle: String,
    val fullTitle: String,
    val unitTag: String,
    val subtitle: String,
    val primaryNarrator: HistoriosCharacter,
    val accentColor: Color,
    val xpReward: Int,
    val goldReward: Int,
    val cards: List<LessonCard>,
    val mindMap: LessonMindMap,
    val exercises: List<QuizQuestion>,
    val integrationSituation: IntegrationSituation? = null
)

data class TreasureChest(
    val id: String,
    val title: String,
    val unlockAfterLessonId: Int,
    val bonusGold: Int,
    val bonusXp: Int,
    val badgeId: String
)

data class HistoricalBadge(
    val id: String,
    val title: String,
    val description: String,
    val color: Color,
    val symbolText: String
)

enum class GlossaryCategory(val label: String) {
    ALL("الكل"),
    TERM("المصطلحات"),
    PERSON("الشخصيات"),
    DATE("التواريخ")
}

data class GlossaryEntry(
    val id: String,
    val term: String,
    val category: GlossaryCategory,
    val lessonId: Int,
    val shortTag: String,
    val definition: String,
    val speechText: String
)

data class MapExpansionNode(
    val id: String,
    val name: String,
    val yearLabel: String,
    val phaseTitle: String,
    val xFraction: Float, // 0f..1f on map canvas
    val yFraction: Float, // 0f..1f on map canvas
    val color: Color,
    val details: String,
    val speechText: String,
    val narrator: HistoriosCharacter
)

data class MapExpansionArrow(
    val fromId: String,
    val toId: String,
    val phaseOrder: Int,
    val color: Color
)

data class TimelineEvent(
    val year: String,
    val title: String,
    val detail: String,
    val color: Color
)

data class ComparisonRow(
    val criterion: String,
    val leftValue: String,
    val rightValue: String
)

data class ComparisonTableData(
    val id: String,
    val title: String,
    val leftHeader: String,
    val rightHeader: String,
    val leftColor: Color,
    val rightColor: Color,
    val rows: List<ComparisonRow>,
    val speechSummary: String
)

data class LessonSummaryBlock(
    val lessonId: Int,
    val title: String,
    val color: Color,
    val keyPoints: List<String>,
    val speechText: String
)

data class ExamQuestionItem(
    val id: String,
    val partTitle: String,
    val points: Int,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val modelCorrection: String
)

data class ExamPaper(
    val id: String,
    val title: String,
    val badge: String,
    val durationLabel: String,
    val accentColor: Color,
    val questions: List<ExamQuestionItem>, // Total = 20 points
    val integrationPrompt: String,
    val integrationModelAnswer: String
)

enum class YouTubeCategory(val label: String) {
    LESSONS("شرح الدروس"),
    TESTS("مراجعة الفروض"),
    EXAMS("تحضير الاختبارات")
}

data class YouTubeResource(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: YouTubeCategory,
    val durationHint: String,
    val searchQuery: String,
    val accentColor: Color = RoyalPurple
)

data class StudentProgress(
    val studentName: String = "بطل التاريخ",
    val selectedCharacter: HistoriosCharacter = HistoriosCharacter.HISTORIOS,
    val onboardingCompleted: Boolean = false,
    val streakDays: Int = 1,
    val xp: Int = 0,
    val goldDinars: Int = 50,
    val stars: Int = 0,
    val isSoundMuted: Boolean = false,
    val completedLessonIds: Set<Int> = emptySet(),
    val openedChestIds: Set<String> = emptySet(),
    val unlockedBadgeIds: Set<String> = emptySet(),
    val bestExamScores: Map<String, Int> = emptyMap(),
    val bestSpeedChallengeScore: Int = 0
)
