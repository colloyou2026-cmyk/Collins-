package com.example.data

import com.example.data.local.ChapterProgressEntity
import com.example.data.local.FlashcardMasteryEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.StudyDao
import com.example.data.local.StudyNoteEntity
import com.example.model.FormLevel
import com.example.model.HistoryChapter
import kotlinx.coroutines.flow.Flow

class StudyRepository(private val studyDao: StudyDao) {

    val chapterProgress: Flow<List<ChapterProgressEntity>> = studyDao.observeAllChapterProgress()
    val flashcardMastery: Flow<List<FlashcardMasteryEntity>> = studyDao.observeAllFlashcardMastery()
    val quizAttempts: Flow<List<QuizAttemptEntity>> = studyDao.observeQuizAttempts()
    val studyNotes: Flow<List<StudyNoteEntity>> = studyDao.observeStudyNotes()

    suspend fun toggleChapterCompleted(chapterId: String) {
        val current = studyDao.getChapterProgress(chapterId)
        val updated = if (current == null) {
            ChapterProgressEntity(
                chapterId = chapterId,
                isCompleted = true,
                isBookmarked = false,
                lastReadAt = System.currentTimeMillis()
            )
        } else {
            current.copy(
                isCompleted = !current.isCompleted,
                lastReadAt = System.currentTimeMillis()
            )
        }
        studyDao.upsertChapterProgress(updated)
    }

    suspend fun toggleChapterBookmark(chapterId: String) {
        val current = studyDao.getChapterProgress(chapterId)
        val updated = if (current == null) {
            ChapterProgressEntity(
                chapterId = chapterId,
                isCompleted = false,
                isBookmarked = true,
                lastReadAt = System.currentTimeMillis()
            )
        } else {
            current.copy(
                isBookmarked = !current.isBookmarked,
                lastReadAt = System.currentTimeMillis()
            )
        }
        studyDao.upsertChapterProgress(updated)
    }

    suspend fun markChapterVisited(chapterId: String) {
        val current = studyDao.getChapterProgress(chapterId)
        val updated = (current ?: ChapterProgressEntity(chapterId = chapterId)).copy(
            lastReadAt = System.currentTimeMillis()
        )
        studyDao.upsertChapterProgress(updated)
    }

    suspend fun recordFlashcardReview(cardId: String, chapterId: String, mastered: Boolean) {
        val current = studyDao.getFlashcardMastery(cardId)
        val updated = FlashcardMasteryEntity(
            cardId = cardId,
            chapterId = chapterId,
            isMastered = mastered,
            reviewCount = (current?.reviewCount ?: 0) + 1,
            lastReviewedAt = System.currentTimeMillis()
        )
        studyDao.upsertFlashcardMastery(updated)
    }

    suspend fun saveQuizAttempt(
        title: String,
        formLabel: String,
        score: Int,
        totalQuestions: Int
    ) {
        studyDao.insertQuizAttempt(
            QuizAttemptEntity(
                title = title,
                formLabel = formLabel,
                score = score,
                totalQuestions = totalQuestions
            )
        )
    }

    suspend fun deleteQuizAttempt(id: Long) {
        studyDao.deleteQuizAttempt(id)
    }

    suspend fun saveStudyNote(
        id: Long = 0L,
        chapter: HistoryChapter,
        title: String,
        content: String
    ) {
        studyDao.upsertStudyNote(
            StudyNoteEntity(
                id = id,
                chapterId = chapter.id,
                chapterTitle = chapter.title,
                formLabel = chapter.formLevel.shortLabel,
                title = title.trim(),
                content = content.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteStudyNote(id: Long) {
        studyDao.deleteStudyNote(id)
    }

    fun getAllChapters(): List<HistoryChapter> = HistoryCatalog.allChapters

    fun getChaptersByForm(formLevel: FormLevel?): List<HistoryChapter> =
        HistoryCatalog.getChaptersByForm(formLevel)
}
