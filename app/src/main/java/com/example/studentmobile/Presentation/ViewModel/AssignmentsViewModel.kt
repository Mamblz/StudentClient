package com.example.studentmobile.Presentation.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentmobile.Data.API.RetrofitClient
import com.example.studentmobile.Data.Model.Assignment
import com.example.studentmobile.Data.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AssignmentWithStatus(
    val assignment: Assignment,
    val courseTitle: String,
    val status: String = "new",
    val score: Int? = null,
    val submittedAt: String? = null
)

class AssignmentsViewModel : ViewModel() {
    private val _assignments = MutableStateFlow<List<AssignmentWithStatus>>(emptyList())
    val assignments: StateFlow<List<AssignmentWithStatus>> = _assignments.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedFilter = MutableStateFlow("all")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _stats = MutableStateFlow(AssignmentStats())
    val stats: StateFlow<AssignmentStats> = _stats.asStateFlow()

    fun loadAssignments() {
        viewModelScope.launch {
            _isLoading.value = true
            val user = SessionManager.getUser() ?: return@launch
            val groupId = user.groupId ?: return@launch

            try {
                val courses = RetrofitClient.instance.getCoursesByGroup(groupId)
                    .filter { it.isPublished }

                val submissions = try {
                    RetrofitClient.instance.getSubmissionsByStudent(user.id)
                } catch (e: Exception) { emptyList() }

                val submissionsMap = submissions.associateBy { it.assignmentId }

                val allAssignments = mutableListOf<AssignmentWithStatus>()
                for (course in courses) {
                    for (assignment in course.assignments) {
                        val submission = submissionsMap[assignment.id]
                        val status = when {
                            submission == null -> "new"
                            submission.status == "approved" -> "approved"
                            submission.status == "rejected" -> "rejected"
                            submission.submittedAt != null -> "submitted"
                            else -> "new"
                        }
                        allAssignments.add(
                            AssignmentWithStatus(
                                assignment = assignment,
                                courseTitle = course.title,
                                status = status,
                                score = submission?.score,
                                submittedAt = submission?.submittedAt
                            )
                        )
                    }
                }

                _assignments.value = allAssignments.sortedBy {
                    when (it.status) {
                        "new" -> 0
                        "submitted" -> 1
                        "approved" -> 2
                        "rejected" -> 3
                        else -> 4
                    }
                }

                updateStats(allAssignments)

            } catch (e: Exception) {
                Log.e("AssignmentsViewModel", "Ошибка: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun getFilteredAssignments(): List<AssignmentWithStatus> {
        val filtered = when (_selectedFilter.value) {
            "new" -> _assignments.value.filter { it.status == "new" }
            "submitted" -> _assignments.value.filter { it.status == "submitted" }
            "approved" -> _assignments.value.filter { it.status == "approved" }
            else -> _assignments.value
        }

        return if (_searchQuery.value.isBlank()) {
            filtered
        } else {
            filtered.filter {
                it.assignment.title.contains(_searchQuery.value, ignoreCase = true) ||
                        it.courseTitle.contains(_searchQuery.value, ignoreCase = true)
            }
        }
    }

    private fun updateStats(assignments: List<AssignmentWithStatus>) {
        _stats.value = AssignmentStats(
            total = assignments.size,
            new = assignments.count { it.status == "new" },
            submitted = assignments.count { it.status == "submitted" },
            approved = assignments.count { it.status == "approved" },
            averageScore = assignments
                .filter { it.score != null }
                .map { it.score!! }
                .average()
                .takeIf { !it.isNaN() } ?: 0.0
        )
    }

    fun refresh() {
        loadAssignments()
    }
}

data class AssignmentStats(
    val total: Int = 0,
    val new: Int = 0,
    val submitted: Int = 0,
    val approved: Int = 0,
    val averageScore: Double = 0.0
)