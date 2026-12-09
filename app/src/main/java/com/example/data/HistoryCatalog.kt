package com.example.data

import com.example.model.FlashcardItem
import com.example.model.FormLevel
import com.example.model.HistoryChapter
import com.example.model.QuizQuestion
import com.example.model.TimelineEvent

object HistoryCatalog {

    val allChapters: List<HistoryChapter> =
        FormThreeCurriculum.chapters + FormFourCurriculum.chapters

    val allFlashcards: List<FlashcardItem> =
        FormThreeCurriculum.flashcards + FormFourCurriculum.flashcards

    val allQuizzes: List<QuizQuestion> =
        FormThreeCurriculum.quizzes + FormFourCurriculum.quizzes

    val allTimelineEvents: List<TimelineEvent> =
        (FormThreeCurriculum.timelineEvents + FormFourCurriculum.timelineEvents)
            .sortedBy { it.sortYear }

    fun getChapterById(chapterId: String): HistoryChapter? =
        allChapters.find { it.id == chapterId }

    fun getChaptersByForm(formLevel: FormLevel?): List<HistoryChapter> =
        if (formLevel == null) allChapters else allChapters.filter { it.formLevel == formLevel }

    fun getFlashcardsForChapter(chapterId: String): List<FlashcardItem> =
        allFlashcards.filter { it.chapterId == chapterId }

    fun getFlashcardsByForm(formLevel: FormLevel?): List<FlashcardItem> =
        if (formLevel == null) allFlashcards else allFlashcards.filter { it.formLevel == formLevel }

    fun getQuizzesForChapter(chapterId: String): List<QuizQuestion> =
        allQuizzes.filter { it.chapterId == chapterId }

    fun getQuizzesByForm(formLevel: FormLevel?): List<QuizQuestion> =
        if (formLevel == null) allQuizzes else allQuizzes.filter { it.formLevel == formLevel }
}
