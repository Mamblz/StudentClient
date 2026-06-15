package com.example.studentmobile.Presentation.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentmobile.Data.API.RetrofitClient
import com.example.studentmobile.Data.Model.*
import com.example.studentmobile.Data.Repository.*
import com.example.studentmobile.Data.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DashboardStats(
    val coursesCount: Int = 0,
    val completedLessons: Int = 0,
    val totalLessons: Int = 0,
    val totalProgress: Int = 0,
    val assignmentsCount: Int = 0,
    val completedAssignments: Int = 0
)

class MainViewModel : ViewModel() {
    private val courseRepository = CourseRepository(RetrofitClient.instance)

    private val _courses = MutableStateFlow<List<Course>>(emptyList())
    val courses: StateFlow<List<Course>> = _courses.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _stats = MutableStateFlow(DashboardStats())
    val stats: StateFlow<DashboardStats> = _stats.asStateFlow()

    fun loadAllData() {
        viewModelScope.launch {
            _isLoading.value = true
            val user = SessionManager.getUser()
            val groupId = user?.groupId

            if (groupId == null || user == null) { _isLoading.value = false; return@launch }

            try {
                val courses = courseRepository.getStudentCoursesSync(groupId)
                _courses.value = courses

                val lessonProgress = try {
                    RetrofitClient.instance.getLessonProgressByStudent(user.id)
                } catch (e: Exception) { emptyList() }

                var totalLessons = 0
                var completedLessons = 0
                for (course in courses) {
                    try {
                        val modules = RetrofitClient.instance.getModulesByCourse(course.id)
                        val courseLessons = modules.flatMap { it.lessons }
                        totalLessons += courseLessons.size
                        val ids = courseLessons.map { it.id }.toSet()
                        completedLessons += lessonProgress.count { it.lessonId in ids && it.isCompleted }
                    } catch (e: Exception) { }
                }

                val allAssignments = courses.flatMap { it.assignments }

                var completedAssignments = 0
                try {
                    val submissions = RetrofitClient.instance.getSubmissionsByStudent(user.id)

                    Log.d("MainViewModel", "=== ОТЛАДКА SUBMISSIONS ===")
                    Log.d("MainViewModel", "Всего submissions: ${submissions.size}")
                    val submittedIds = submissions
                        .filter { it.status == "approved"}
                        .map { it.assignmentId }.toSet()
                    Log.d("MainViewModel", "Выполненные assignmentId: $submittedIds")

                    Log.d("MainViewModel", "Задания в курсах:")
                    allAssignments.forEach { assignment ->
                        Log.d("MainViewModel", "  ID=${assignment.id}, title='${assignment.title}', inSubmittedIds=${assignment.id in submittedIds}")
                    }

                    completedAssignments = allAssignments.count { it.id in submittedIds }
                    Log.d("MainViewModel", "Результат: $completedAssignments из ${allAssignments.size}")

                } catch (e: Exception) {
                    Log.w("MainViewModel", "Submissions: ${e.message}")
                }

                val totalProgress = if (totalLessons > 0) (completedLessons * 100) / totalLessons else 0

                _stats.value = DashboardStats(
                    coursesCount = courses.size,
                    completedLessons = completedLessons,
                    totalLessons = totalLessons,
                    totalProgress = totalProgress,
                    assignmentsCount = allAssignments.size,
                    completedAssignments = completedAssignments
                )

                Log.d("MainViewModel", "Результат: курсов=${courses.size}, заданий=${allAssignments.size}/$completedAssignments, уроков=$totalLessons/$completedLessons, прогресс=$totalProgress%")

            } catch (e: Exception) {
                Log.e("MainViewModel", "Ошибка: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refreshData() {
        loadAllData()
    }
}