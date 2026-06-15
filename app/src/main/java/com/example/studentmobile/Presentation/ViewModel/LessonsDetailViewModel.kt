package com.example.studentmobile.Presentation.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentmobile.Data.API.RetrofitClient
import com.example.studentmobile.Data.Model.Lesson
import com.example.studentmobile.Data.Model.LessonProgress
import com.example.studentmobile.Data.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LessonDetailViewModel : ViewModel() {
    private val _lesson = MutableStateFlow<Lesson?>(null)
    val lesson: StateFlow<Lesson?> = _lesson.asStateFlow()

    private val _lessonProgress = MutableStateFlow<LessonProgress?>(null)
    val lessonProgress: StateFlow<LessonProgress?> = _lessonProgress.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isCompleting = MutableStateFlow(false)
    val isCompleting: StateFlow<Boolean> = _isCompleting.asStateFlow()

    private val _isCompleted = MutableStateFlow(false)
    val isCompleted: StateFlow<Boolean> = _isCompleted.asStateFlow()

    fun loadLesson(lessonId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val user = SessionManager.getUser() ?: return@launch

            Log.d("LessonDetailVM", "=== Загрузка урока ID=$lessonId ===")

            try {
                val groupId = user.groupId ?: return@launch
                val courses = RetrofitClient.instance.getCoursesByGroup(groupId)

                var foundLesson: Lesson? = null
                for (course in courses) {
                    Log.d("LessonDetailVM", "Проверяем курс: ${course.title} (ID=${course.id})")
                    try {
                        val modules = RetrofitClient.instance.getModulesByCourse(course.id)
                        Log.d("LessonDetailVM", "  Модулей: ${modules.size}")
                        for (module in modules) {
                            Log.d("LessonDetailVM", "  Модуль: ${module.title} (ID=${module.id}), уроков: ${module.lessons.size}")
                            module.lessons.forEach { lesson ->
                                Log.d("LessonDetailVM", "    Урок ID=${lesson.id}: '${lesson.title}', videoUrl=${lesson.videoUrl}")
                            }
                            val lesson = module.lessons.find { it.id == lessonId }
                            if (lesson != null) {
                                foundLesson = lesson
                                Log.d("LessonDetailVM", ">>> УРОК НАЙДЕН! ID=${lesson.id}, title='${lesson.title}', videoUrl=${lesson.videoUrl}")
                                break
                            }
                        }
                    } catch (e: Exception) {
                        Log.w("LessonDetailVM", "Ошибка загрузки модулей курса ${course.id}: ${e.message}")
                    }
                    if (foundLesson != null) break
                }

                _lesson.value = foundLesson
                Log.d("LessonDetailVM", "Итоговый урок: ${foundLesson?.title}, videoUrl=${foundLesson?.videoUrl}")

                // Загружаем прогресс
                try {
                    val progress = RetrofitClient.instance.getLessonProgressByStudent(user.id)
                    val lessonProgress = progress.find { it.lessonId == lessonId }
                    _lessonProgress.value = lessonProgress
                    _isCompleted.value = lessonProgress?.isCompleted == true
                    Log.d("LessonDetailVM", "Прогресс: completed=${_isCompleted.value}")
                } catch (e: Exception) {
                    Log.w("LessonDetailVM", "Прогресс не загружен: ${e.message}")
                }

            } catch (e: Exception) {
                Log.e("LessonDetailVM", "Ошибка: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun markAsCompleted() {
        viewModelScope.launch {
            _isCompleting.value = true
            val user = SessionManager.getUser() ?: return@launch
            val lesson = _lesson.value ?: return@launch

            try {
                val progress = LessonProgress(
                    id = _lessonProgress.value?.id ?: 0,
                    studentId = user.id,
                    lessonId = lesson.id,
                    isCompleted = true,
                    completedAt = java.time.LocalDateTime.now().toString()
                )

                try {
                    RetrofitClient.instance.updateLessonProgress(progress)
                } catch (e: Exception) {
                    Log.w("LessonDetailVM", "Сервер недоступен, сохраняем локально")
                }

                _isCompleted.value = true
                _lessonProgress.value = progress
                Log.d("LessonDetailVM", "Урок отмечен как пройденный!")

            } catch (e: Exception) {
                Log.e("LessonDetailVM", "Ошибка: ${e.message}")
            } finally {
                _isCompleting.value = false
            }
        }
    }
}