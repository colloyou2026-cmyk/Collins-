package com.example

import com.example.data.HistoryCatalog
import com.example.data.StudyRepository
import com.example.data.local.ChapterProgressEntity
import com.example.data.local.FlashcardMasteryEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.StudyDao
import com.example.data.local.StudyNoteEntity
import com.example.model.FormLevel
import com.example.ui.StudyViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeStudyDao : StudyDao {
    private val progress = MutableStateFlow<List<ChapterProgressEntity>>(emptyList())
    private val mastery = MutableStateFlow<List<FlashcardMasteryEntity>>(emptyList())
    private val attempts = MutableStateFlow<List<QuizAttemptEntity>>(emptyList())
    private val notes = MutableStateFlow<List<StudyNoteEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAllChapterProgress(): Flow<List<ChapterProgressEntity>> = progress
    override suspend fun getChapterProgress(chapterId: String): ChapterProgressEntity? =
        progress.value.find { it.chapterId == chapterId }

    override suspend fun upsertChapterProgress(progress: ChapterProgressEntity) {
        val current = this.progress.value.filterNot { it.chapterId == progress.chapterId }
        this.progress.value = current + progress
    }

    override fun observeAllFlashcardMastery(): Flow<List<FlashcardMasteryEntity>> = mastery
    override suspend fun getFlashcardMastery(cardId: String): FlashcardMasteryEntity? =
        mastery.value.find { it.cardId == cardId }

    override suspend fun upsertFlashcardMastery(mastery: FlashcardMasteryEntity) {
        val current = this.mastery.value.filterNot { it.cardId == mastery.cardId }
        this.mastery.value = current + mastery
    }

    override fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>> = attempts
    override suspend fun insertQuizAttempt(attempt: QuizAttemptEntity) {
        val withId = if (attempt.id == 0L) attempt.copy(id = nextId++) else attempt
        attempts.value = listOf(withId) + attempts.value
    }

    override suspend fun deleteQuizAttempt(id: Long) {
        attempts.value = attempts.value.filterNot { it.id == id }
    }

    override fun observeStudyNotes(): Flow<List<StudyNoteEntity>> = notes
    override suspend fun upsertStudyNote(note: StudyNoteEntity) {
        val withId = if (note.id == 0L) note.copy(id = nextId++) else note
        val current = notes.value.filterNot { it.id == withId.id }
        notes.value = listOf(withId) + current
    }

    override suspend fun deleteStudyNote(id: Long) {
        notes.value = notes.value.filterNot { it.id == id }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleUnitTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `curriculum covers both Form 3 and Form 4 with valid quiz indices`() {
        val formThree = HistoryCatalog.getChaptersByForm(FormLevel.FORM_THREE)
        val formFour = HistoryCatalog.getChaptersByForm(FormLevel.FORM_FOUR)
        assertEquals(8, formThree.size)
        assertEquals(8, formFour.size)

        HistoryCatalog.allQuizzes.forEach { q ->
            assertTrue("Question ${q.id} must have 4 options", q.options.size == 4)
            assertTrue("Question ${q.id} correctIndex out of bounds", q.correctIndex in q.options.indices)
            assertNotNull("Question ${q.id} chapter must exist", HistoryCatalog.getChapterById(q.chapterId))
        }

        val sortedYears = HistoryCatalog.allTimelineEvents.map { it.sortYear }
        assertEquals(sortedYears.sorted(), sortedYears)
    }

    @Test
    fun `viewModel quiz and notes lifecycle persists via repository`() = runTest {
        val dao = FakeStudyDao()
        val repository = StudyRepository(dao)
        val viewModel = StudyViewModel(repository)

        val chapter = HistoryCatalog.allChapters.first()
        viewModel.toggleChapterCompleted(chapter.id)
        viewModel.saveStudyNote(chapter = chapter, title = "Scramble Motives", content = "Economic, Strategic, Political")
        advanceUntilIdle()

        assertTrue(repository.chapterProgress.first().first().isCompleted)
        assertEquals(1, repository.studyNotes.first().size)

        viewModel.startQuiz(chapterId = chapter.id)
        val session = viewModel.activeQuiz.value
        assertNotNull(session)
        val total = session!!.questions.size
        repeat(total) {
            val current = viewModel.activeQuiz.value!!
            val q = current.questions[current.currentIndex]
            viewModel.selectQuizOption(q.correctIndex)
            viewModel.submitQuizAnswer()
            viewModel.nextQuizQuestion()
        }
        advanceUntilIdle()

        assertTrue(viewModel.activeQuiz.value?.isFinished == true)
        assertEquals(total, viewModel.activeQuiz.value?.correctCount)
        assertEquals(1, repository.quizAttempts.first().size)
    }
}
