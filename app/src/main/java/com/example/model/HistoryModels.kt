package com.example.model

enum class FormLevel(val label: String, val shortLabel: String) {
    FORM_THREE("Form Three", "Form 3"),
    FORM_FOUR("Form Four", "Form 4")
}

data class StudySection(
    val heading: String,
    val summary: String,
    val keyPoints: List<String>
)

data class HistoryChapter(
    val id: String,
    val number: Int,
    val formLevel: FormLevel,
    val title: String,
    val eraLabel: String,
    val overview: String,
    val readingMinutes: Int,
    val sections: List<StudySection>,
    val keyFigures: List<String>,
    val examTips: List<String>
)

data class FlashcardItem(
    val id: String,
    val chapterId: String,
    val formLevel: FormLevel,
    val front: String,
    val back: String,
    val hint: String
)

data class QuizQuestion(
    val id: String,
    val chapterId: String,
    val formLevel: FormLevel,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class TimelineEvent(
    val id: String,
    val year: String,
    val sortYear: Int,
    val title: String,
    val description: String,
    val formLevel: FormLevel,
    val chapterId: String
)
