package com.example.studentmobile.Presentation.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentmobile.Data.API.RetrofitClient
import com.example.studentmobile.Data.Model.*
import com.example.studentmobile.Data.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LessonWithProgress(
    val lesson: Lesson,
    val moduleTitle: String,
    val courseTitle: String,
    val isCompleted: Boolean = false,
    val completedAt: String? = null
)

data class ModuleWithLessons(
    val module: Module,
    val courseTitle: String,
    val lessons: List<LessonWithProgress>
)

class LessonsViewModel : ViewModel() {
    private val _modules = MutableStateFlow<List<ModuleWithLessons>>(emptyList())
    val modules: StateFlow<List<ModuleWithLessons>> = _modules.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCourse = MutableStateFlow<String?>(null)
    val selectedCourse: StateFlow<String?> = _selectedCourse.asStateFlow()

    private val _courses = MutableStateFlow<List<Course>>(emptyList())
    val courses: StateFlow<List<Course>> = _courses.asStateFlow()

    private val _stats = MutableStateFlow(LessonStats())
    val stats: StateFlow<LessonStats> = _stats.asStateFlow()

    fun loadLessons() {
        viewModelScope.launch {
            _isLoading.value = true
            val user = SessionManager.getUser() ?: return@launch
            val groupId = user.groupId ?: return@launch

            try {
                val courses = RetrofitClient.instance.getCoursesByGroup(groupId)
                    .filter { it.isPublished }
                _courses.value = courses

                val lessonProgress = try {
                    RetrofitClient.instance.getLessonProgressByStudent(user.id)
                } catch (e: Exception) { emptyList() }

                val progressMap = lessonProgress.associateBy { it.lessonId }

                val allModules = mutableListOf<ModuleWithLessons>()

                for (course in courses) {
                    try {
                        val modules = RetrofitClient.instance.getModulesByCourse(course.id)
                        for (module in modules) {
                            val lessonsWithProgress = module.lessons.map { lesson ->
                                val progress = progressMap[lesson.id]
                                LessonWithProgress(
                                    lesson = lesson,
                                    moduleTitle = module.title,
                                    courseTitle = course.title,
                                    isCompleted = progress?.isCompleted == true,
                                    completedAt = progress?.completedAt
                                )
                            }
                            if (lessonsWithProgress.isNotEmpty()) {
                                allModules.add(
                                    ModuleWithLessons(
                                        module = module,
                                        courseTitle = course.title,
                                        lessons = lessonsWithProgress
                                    )
                                )
                            }
                        }
                    } catch (e: Exception) {
                        Log.w("LessonsViewModel", "Нет модулей для курса '${course.title}'")
                    }
                }

                _modules.value = allModules

                val totalLessons = allModules.sumOf { it.lessons.size }
                val completedLessons = allModules.sumOf { it.lessons.count { l -> l.isCompleted } }
                _stats.value = LessonStats(
                    totalLessons = totalLessons,
                    completedLessons = completedLessons,
                    totalModules = allModules.size
                )

            } catch (e: Exception) {
                Log.e("LessonsViewModel", "Ошибка: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCourse(courseTitle: String?) {
        _selectedCourse.value = courseTitle
    }

    fun getFilteredModules(): List<ModuleWithLessons> {
        var filtered = _modules.value

        if (_selectedCourse.value != null) {
            filtered = filtered.filter { it.courseTitle == _selectedCourse.value }
        }

        if (_searchQuery.value.isNotBlank()) {
            filtered = filtered.filter { module ->
                module.module.title.contains(_searchQuery.value, ignoreCase = true) ||
                        module.lessons.any { it.lesson.title.contains(_searchQuery.value, ignoreCase = true) }
            }
        }

        return filtered
    }

    fun refresh() {
        loadLessons()
    }
}

data class LessonStats(
    val totalLessons: Int = 0,
    val completedLessons: Int = 0,
    val totalModules: Int = 0
)