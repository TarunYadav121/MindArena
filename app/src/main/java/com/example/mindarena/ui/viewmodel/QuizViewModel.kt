package com.example.mindarena.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindarena.data.model.Question
import com.example.mindarena.data.model.resolveQuizIcon
import com.example.mindarena.data.repository.QuizRepository
import com.example.mindarena.ui.components.DifficultyLevel
import com.example.mindarena.ui.components.FilterState
import com.example.mindarena.ui.explore.QuizItemData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface QuizListUiState {
    data object Loading : QuizListUiState
    data class Success(val quizzes: List<QuizItemData>) : QuizListUiState
    data class Error(val message: String) : QuizListUiState
}

class QuizViewModel(
    private val repository: QuizRepository = QuizRepository.getInstance()
) : ViewModel() {

    val allQuizzes: StateFlow<List<QuizItemData>> = repository.quizzesFlow

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedSubject = MutableStateFlow<String?>(null)
    val selectedSubject: StateFlow<String?> = _selectedSubject.asStateFlow()

    private val _selectedTab = MutableStateFlow("All")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    private val _isPublishing = MutableStateFlow(false)
    val isPublishing: StateFlow<Boolean> = _isPublishing.asStateFlow()

    // Reactive filtered quizzes stream
    val filteredQuizzes: StateFlow<List<QuizItemData>> = combine(
        allQuizzes,
        _searchQuery,
        _selectedSubject,
        _selectedTab,
        _filterState
    ) { quizzes, query, subject, tab, filter ->
        var list = quizzes.filter { quiz ->
            val matchesSearch = query.isBlank() ||
                quiz.title.contains(query, ignoreCase = true) ||
                quiz.subject.contains(query, ignoreCase = true) ||
                (quiz.roomCode != null && quiz.roomCode.contains(query.trim(), ignoreCase = true))

            val matchesSubject = subject == null || quiz.subject.equals(subject, ignoreCase = true)

            val matchesTab = when (tab) {
                "Popular" -> quiz.isPopular
                "New" -> quiz.isNew
                else -> true
            }

            val matchesDifficulty = when (filter.difficulty) {
                "Easy" -> quiz.difficulty == DifficultyLevel.EASY
                "Medium" -> quiz.difficulty == DifficultyLevel.MEDIUM
                "Hard" -> quiz.difficulty == DifficultyLevel.HARD
                else -> true
            }

            val matchesType = when (filter.questionType) {
                "MCQ" -> quiz.questionType == "MCQ"
                "Written" -> quiz.questionType == "Written"
                else -> true
            }

            val matchesDuration = when (filter.duration) {
                "< 5 min" -> quiz.durationMinutes < 5
                "5-10 min" -> quiz.durationMinutes in 5..10
                "> 10 min" -> quiz.durationMinutes > 10
                else -> true
            }

            matchesSearch && matchesSubject && matchesTab && matchesDifficulty && matchesType && matchesDuration
        }

        // Apply Sorting
        list = when (filter.sortBy) {
            "Newest" -> list.sortedByDescending { it.isNew }
            "Shortest" -> list.sortedBy { it.durationMinutes }
            "Difficulty" -> list.sortedBy { it.difficulty.ordinal }
            else -> list
        }

        list
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = repository.quizzesFlow.value
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onSubjectSelect(subject: String?) {
        _selectedSubject.value = if (_selectedSubject.value == subject) null else subject
    }

    fun onTabSelect(tab: String) {
        _selectedTab.value = tab
    }

    fun onFilterUpdate(filter: FilterState) {
        _filterState.value = filter
    }

    fun resetFilters() {
        _searchQuery.value = ""
        _selectedSubject.value = null
        _selectedTab.value = "All"
        _filterState.value = FilterState()
    }

    fun publishChallenge(
        title: String,
        subject: String,
        difficulty: DifficultyLevel,
        durationMinutes: Int,
        questions: List<Question>,
        authorName: String = "You",
        authorId: String? = null,
        onSuccess: (QuizItemData) -> Unit
    ) {
        viewModelScope.launch {
            _isPublishing.value = true
            val quizId = UUID.randomUUID().toString().take(8)
            val roomCode = "SPEED-" + (100..999).random()
            val iconKey = when (subject.lowercase()) {
                "science" -> "science"
                "technology" -> "code"
                "mathematics" -> "calculate"
                "general knowledge" -> "language"
                else -> "globe"
            }

            val newQuiz = QuizItemData(
                id = quizId,
                title = title.ifBlank { "Untitled Challenge" },
                subject = subject,
                difficulty = difficulty,
                questionCount = questions.size,
                durationMinutes = durationMinutes,
                icon = resolveQuizIcon(iconKey, subject),
                author = authorName,
                authorId = authorId,
                questionType = "MCQ",
                isPopular = false,
                isNew = true,
                isLive = true,
                roomCode = roomCode,
                questions = questions,
                iconKey = iconKey
            )

            repository.publishQuiz(newQuiz)
            _isPublishing.value = false
            onSuccess(newQuiz)
        }
    }

    fun updateQuiz(
        quiz: QuizItemData,
        onSuccess: (QuizItemData) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.updateQuiz(quiz)
            onSuccess(quiz)
        }
    }
}
