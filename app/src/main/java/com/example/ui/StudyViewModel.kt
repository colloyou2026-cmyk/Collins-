package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.HistoryCatalog
import com.example.data.StudyRepository
import com.example.data.local.ChapterProgressEntity
import com.example.data.local.FlashcardMasteryEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.StudyNoteEntity
import com.example.model.FlashcardItem
import com.example.model.FormLevel
import com.example.model.HistoryChapter
import com.example.model.QuizQuestion
import com.example.model.TimelineEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActiveQuizSession(
    val title: String,
    val formLabel: String,
    val questions: List<QuizQuestion>,
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isAnswerSubmitted: Boolean = false,
    val correctCount: Int = 0,
    val isFinished: Boolean = false
)

data class ActiveFlashcardSession(
    val title: String,
    val cards: List<FlashcardItem>,
    val currentIndex: Int = 0,
    val isFlipped: Boolean = false,
    val isFinished: Boolean = false
)

data class StudyDashboardState(
    val selectedFormFilter: FormLevel? = null,
    val searchQuery: String = "",
    val chapters: List<HistoryChapter> = HistoryCatalog.allChapters,
    val progressByChapterId: Map<String, ChapterProgressEntity> = emptyMap(),
    val masteryByCardId: Map<String, FlashcardMasteryEntity> = emptyMap(),
    val quizAttempts: List<QuizAttemptEntity> = emptyList(),
    val studyNotes: List<StudyNoteEntity> = emptyList(),
    val timelineEvents: List<TimelineEvent> = HistoryCatalog.allTimelineEvents,
    val timelineFilter: FormLevel? = null
) {
    val totalChapters: Int get() = HistoryCatalog.allChapters.size
    val completedChaptersCount: Int
        get() = progressByChapterId.values.count { it.isCompleted }
    val masteredFlashcardsCount: Int
        get() = masteryByCardId.values.count { it.isMastered }
    val totalFlashcards: Int get() = HistoryCatalog.allFlashcards.size
    val bookmarkedChapters: List<HistoryChapter>
        get() = HistoryCatalog.allChapters.filter { progressByChapterId[it.id]?.isBookmarked == true }
    val recentlyReadChapter: HistoryChapter?
        get() {
            val latestId = progressByChapterId.values.maxByOrNull { it.lastReadAt }?.chapterId
            return latestId?.let { HistoryCatalog.getChapterById(it) }
        }
}

class StudyViewModel(private val repository: StudyRepository) : ViewModel() {

    private val _selectedFormFilter = MutableStateFlow<FormLevel?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _timelineFilter = MutableStateFlow<FormLevel?>(null)

    private val _activeQuiz = MutableStateFlow<ActiveQuizSession?>(null)
    val activeQuiz: StateFlow<ActiveQuizSession?> = _activeQuiz.asStateFlow()

    private val _activeFlashcards = MutableStateFlow<ActiveFlashcardSession?>(null)
    val activeFlashcards: StateFlow<ActiveFlashcardSession?> = _activeFlashcards.asStateFlow()

    val dashboardState: StateFlow<StudyDashboardState> = combine(
        _selectedFormFilter,
        _searchQuery,
        _timelineFilter,
        repository.chapterProgress,
        repository.flashcardMastery,
        repository.quizAttempts,
        repository.studyNotes
    ) { values ->
        val formFilter = values[0] as FormLevel?
        val query = values[1] as String
        val timelineForm = values[2] as FormLevel?
        @Suppress("UNCHECKED_CAST")
        val progressList = values[3] as List<ChapterProgressEntity>
        @Suppress("UNCHECKED_CAST")
        val masteryList = values[4] as List<FlashcardMasteryEntity>
        @Suppress("UNCHECKED_CAST")
        val attempts = values[5] as List<QuizAttemptEntity>
        @Suppress("UNCHECKED_CAST")
        val notes = values[6] as List<StudyNoteEntity>

        val normalizedQuery = query.trim().lowercase()
        val filteredChapters = HistoryCatalog.getChaptersByForm(formFilter).filter { chapter ->
            if (normalizedQuery.isEmpty()) true
            else {
                chapter.title.lowercase().contains(normalizedQuery) ||
                    chapter.overview.lowercase().contains(normalizedQuery) ||
                    chapter.eraLabel.lowercase().contains(normalizedQuery) ||
                    chapter.keyFigures.any { it.lowercase().contains(normalizedQuery) }
            }
        }

        val filteredTimeline = HistoryCatalog.allTimelineEvents.filter { event ->
            timelineForm == null || event.formLevel == timelineForm
        }

        StudyDashboardState(
            selectedFormFilter = formFilter,
            searchQuery = query,
            chapters = filteredChapters,
            progressByChapterId = progressList.associateBy { it.chapterId },
            masteryByCardId = masteryList.associateBy { it.cardId },
            quizAttempts = attempts,
            studyNotes = notes,
            timelineEvents = filteredTimeline,
            timelineFilter = timelineForm
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = StudyDashboardState()
    )

    fun setFormFilter(formLevel: FormLevel?) {
        _selectedFormFilter.value = formLevel
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setTimelineFilter(formLevel: FormLevel?) {
        _timelineFilter.value = formLevel
    }

    fun markChapterVisited(chapterId: String) {
        viewModelScope.launch {
            repository.markChapterVisited(chapterId)
        }
    }

    fun toggleChapterCompleted(chapterId: String) {
        viewModelScope.launch {
            repository.toggleChapterCompleted(chapterId)
        }
    }

    fun toggleChapterBookmark(chapterId: String) {
        viewModelScope.launch {
            repository.toggleChapterBookmark(chapterId)
        }
    }

    fun saveStudyNote(id: Long = 0L, chapter: HistoryChapter, title: String, content: String) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            repository.saveStudyNote(id = id, chapter = chapter, title = title, content = content)
        }
    }

    fun deleteStudyNote(id: Long) {
        viewModelScope.launch {
            repository.deleteStudyNote(id)
        }
    }

    fun deleteQuizAttempt(id: Long) {
        viewModelScope.launch {
            repository.deleteQuizAttempt(id)
        }
    }

    fun startQuiz(formLevel: FormLevel? = null, chapterId: String? = null) {
        val questions = when {
            chapterId != null -> HistoryCatalog.getQuizzesForChapter(chapterId)
            formLevel != null -> HistoryCatalog.getQuizzesByForm(formLevel).shuffled()
            else -> HistoryCatalog.allQuizzes.shuffled().take(10)
        }
        if (questions.isEmpty()) return

        val chapter = chapterId?.let { HistoryCatalog.getChapterById(it) }
        val title = when {
            chapter != null -> "Quiz: ${chapter.title}"
            formLevel == FormLevel.FORM_THREE -> "Form 3 Practice Exam"
            formLevel == FormLevel.FORM_FOUR -> "Form 4 Practice Exam"
            else -> "Combined Form 3 & 4 Exam"
        }
        val formLabel = chapter?.formLevel?.shortLabel ?: formLevel?.shortLabel ?: "Form 3 & 4"

        _activeQuiz.value = ActiveQuizSession(
            title = title,
            formLabel = formLabel,
            questions = questions
        )
    }

    fun selectQuizOption(index: Int) {
        _activeQuiz.update { session ->
            if (session == null || session.isAnswerSubmitted) session
            else session.copy(selectedOptionIndex = index)
        }
    }

    fun submitQuizAnswer() {
        _activeQuiz.update { session ->
            val current = session ?: return@update null
            val selected = current.selectedOptionIndex ?: return@update current
            if (current.isAnswerSubmitted) return@update current
            val question = current.questions[current.currentIndex]
            val isCorrect = selected == question.correctIndex
            current.copy(
                isAnswerSubmitted = true,
                correctCount = if (isCorrect) current.correctCount + 1 else current.correctCount
            )
        }
    }

    fun nextQuizQuestion() {
        val current = _activeQuiz.value ?: return
        if (current.currentIndex + 1 >= current.questions.size) {
            _activeQuiz.value = current.copy(isFinished = true)
            viewModelScope.launch {
                repository.saveQuizAttempt(
                    title = current.title,
                    formLabel = current.formLabel,
                    score = current.correctCount,
                    totalQuestions = current.questions.size
                )
            }
        } else {
            _activeQuiz.value = current.copy(
                currentIndex = current.currentIndex + 1,
                selectedOptionIndex = null,
                isAnswerSubmitted = false
            )
        }
    }

    fun closeQuiz() {
        _activeQuiz.value = null
    }

    fun startFlashcards(formLevel: FormLevel? = null, chapterId: String? = null) {
        val cards = when {
            chapterId != null -> HistoryCatalog.getFlashcardsForChapter(chapterId)
            formLevel != null -> HistoryCatalog.getFlashcardsByForm(formLevel)
            else -> HistoryCatalog.allFlashcards
        }
        if (cards.isEmpty()) return

        val chapter = chapterId?.let { HistoryCatalog.getChapterById(it) }
        val title = when {
            chapter != null -> "${chapter.formLevel.shortLabel}: ${chapter.title}"
            formLevel == FormLevel.FORM_THREE -> "Form 3 Flashcards"
            formLevel == FormLevel.FORM_FOUR -> "Form 4 Flashcards"
            else -> "All Form 3 & 4 Flashcards"
        }

        _activeFlashcards.value = ActiveFlashcardSession(
            title = title,
            cards = cards
        )
    }

    fun flipFlashcard() {
        _activeFlashcards.update { session ->
            session?.copy(isFlipped = !session.isFlipped)
        }
    }

    fun rateFlashcard(mastered: Boolean) {
        val current = _activeFlashcards.value ?: return
        val card = current.cards[current.currentIndex]
        viewModelScope.launch {
            repository.recordFlashcardReview(card.id, card.chapterId, mastered)
        }
        if (current.currentIndex + 1 >= current.cards.size) {
            _activeFlashcards.value = current.copy(isFinished = true, isFlipped = false)
        } else {
            _activeFlashcards.value = current.copy(
                currentIndex = current.currentIndex + 1,
                isFlipped = false
            )
        }
    }

    fun closeFlashcards() {
        _activeFlashcards.value = null
    }

    companion object {
        fun factory(repository: StudyRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return StudyViewModel(repository) as T
                }
            }
    }
}
