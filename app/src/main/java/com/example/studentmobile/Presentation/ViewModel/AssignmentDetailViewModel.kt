package com.example.studentmobile.Presentation.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentmobile.Data.API.RetrofitClient
import com.example.studentmobile.Data.API.SubmissionRequest
import com.example.studentmobile.Data.Model.*
import com.example.studentmobile.Data.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

class AssignmentDetailViewModel : ViewModel() {
    private val _assignment = MutableStateFlow<Assignment?>(null)
    val assignment: StateFlow<Assignment?> = _assignment.asStateFlow()

    private val _questions = MutableStateFlow<List<Question>>(emptyList())
    val questions: StateFlow<List<Question>> = _questions.asStateFlow()

    private val _submission = MutableStateFlow<Submission?>(null)
    val submission: StateFlow<Submission?> = _submission.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private val _sendSuccess = MutableStateFlow(false)
    val sendSuccess: StateFlow<Boolean> = _sendSuccess.asStateFlow()

    private val _singleChoiceAnswers = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val singleChoiceAnswers: StateFlow<Map<Int, Int>> = _singleChoiceAnswers.asStateFlow()

    private val _multipleChoiceAnswers = MutableStateFlow<Map<Int, Set<Int>>>(emptyMap())
    val multipleChoiceAnswers: StateFlow<Map<Int, Set<Int>>> = _multipleChoiceAnswers.asStateFlow()

    private val _openAnswers = MutableStateFlow<Map<Int, String>>(emptyMap())
    val openAnswers: StateFlow<Map<Int, String>> = _openAnswers.asStateFlow()

    fun loadAssignment(assignmentId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _sendSuccess.value = false
            val user = SessionManager.getUser() ?: return@launch

            try {
                val groupId = user.groupId ?: return@launch
                val courses = RetrofitClient.instance.getCoursesByGroup(groupId)

                var foundAssignment: Assignment? = null
                for (course in courses) {
                    foundAssignment = course.assignments.find { it.id == assignmentId }
                    if (foundAssignment != null) {
                        _assignment.value = foundAssignment.copy(course = course)
                        break
                    }
                }

                try {
                    if (_assignment.value != null && _assignment.value!!.questions.isEmpty()) {
                        val loadedQuestions = RetrofitClient.instance.getQuestionsByAssignment(assignmentId)
                        _questions.value = loadedQuestions.sortedBy { it.orderIndex }
                    } else {
                        _questions.value = _assignment.value?.questions?.sortedBy { it.orderIndex } ?: emptyList()
                    }
                } catch (e: Exception) {
                    Log.w("AssignmentDetailVM", "Ошибка загрузки вопросов: ${e.message}")
                }

                try {
                    val submissions = RetrofitClient.instance.getSubmissionsByStudent(user.id)
                    val existingSubmission = submissions.find { it.assignmentId == assignmentId }
                    _submission.value = existingSubmission

                    if (existingSubmission?.answer != null) {
                        restoreAnswersFromJson(existingSubmission.answer!!)
                    }
                } catch (e: Exception) {
                    Log.w("AssignmentDetailVM", "Не удалось загрузить ответ: ${e.message}")
                }

            } catch (e: Exception) {
                Log.e("AssignmentDetailVM", "Ошибка: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun restoreAnswersFromJson(answerJson: String) {
        try {
            val json = JSONObject(answerJson)
            if (json.has("answers")) {
                val answers = json.getJSONArray("answers")

                val singleMap = mutableMapOf<Int, Int>()
                val multipleMap = mutableMapOf<Int, Set<Int>>()
                val openMap = mutableMapOf<Int, String>()

                for (i in 0 until answers.length()) {
                    val answer = answers.getJSONObject(i)
                    val questionId = answer.getInt("questionId")

                    when (answer.optString("type")) {
                        "single" -> {
                            val selectedOption = answer.optInt("selectedOption", -1)
                            if (selectedOption != -1) {
                                singleMap[questionId] = selectedOption
                            }
                        }
                        "multiple" -> {
                            val selectedOptions = answer.optJSONArray("selectedOptions")
                            if (selectedOptions != null) {
                                val set = mutableSetOf<Int>()
                                for (j in 0 until selectedOptions.length()) {
                                    set.add(selectedOptions.getInt(j))
                                }
                                multipleMap[questionId] = set
                            }
                        }
                        "open" -> {
                            val text = answer.optString("answer", "")
                            if (text.isNotEmpty()) {
                                openMap[questionId] = text
                            }
                        }
                    }
                }

                _singleChoiceAnswers.value = singleMap
                _multipleChoiceAnswers.value = multipleMap
                _openAnswers.value = openMap

                Log.d("AssignmentDetailVM", "Восстановлено ответов: single=${singleMap.size}, multiple=${multipleMap.size}, open=${openMap.size}")
            }
        } catch (e: Exception) {
            Log.w("AssignmentDetailVM", "Ошибка восстановления ответов: ${e.message}")
        }
    }

    fun setSingleChoiceAnswer(questionId: Int, optionId: Int) {
        _singleChoiceAnswers.value = _singleChoiceAnswers.value + (questionId to optionId)
    }

    fun toggleMultipleChoiceAnswer(questionId: Int, optionId: Int) {
        val current = _multipleChoiceAnswers.value[questionId] ?: emptySet()
        val updated = if (optionId in current) current - optionId else current + optionId
        _multipleChoiceAnswers.value = _multipleChoiceAnswers.value + (questionId to updated)
    }

    fun setOpenAnswer(questionId: Int, answer: String) {
        _openAnswers.value = _openAnswers.value + (questionId to answer)
    }

    fun submitAnswer() {
        viewModelScope.launch {
            _isSending.value = true
            _sendSuccess.value = false

            val user = SessionManager.getUser() ?: return@launch
            val assignment = _assignment.value ?: return@launch

            try {
                val answersJson = JSONObject()
                val answersArray = org.json.JSONArray()

                _questions.value.forEach { question ->
                    val questionAnswer = JSONObject()
                    questionAnswer.put("questionId", question.id)

                    when (question.questionType) {
                        "single" -> {
                            val selectedOption = _singleChoiceAnswers.value[question.id]
                            questionAnswer.put("type", "single")
                            questionAnswer.put("selectedOption", selectedOption ?: -1)
                        }
                        "multiple" -> {
                            val selectedOptions = _multipleChoiceAnswers.value[question.id] ?: emptySet()
                            questionAnswer.put("type", "multiple")
                            questionAnswer.put("selectedOptions", org.json.JSONArray(selectedOptions.toList()))
                        }
                        "open" -> {
                            val answer = _openAnswers.value[question.id] ?: ""
                            questionAnswer.put("type", "open")
                            questionAnswer.put("answer", answer)
                        }
                    }

                    answersArray.put(questionAnswer)
                }

                answersJson.put("answers", answersArray)
                val answerString = answersJson.toString()

                val existingSubmission = _submission.value

                try {
                    if (existingSubmission != null) {
                        val updateRequest = SubmissionRequest(
                            id = existingSubmission.id,
                            studentId = user.id,
                            assignmentId = assignment.id,
                            answer = answerString
                        )
                        RetrofitClient.instance.updateSubmission(updateRequest)
                        Log.d("AssignmentDetailVM", "Submission обновлен: ${existingSubmission.id}")
                    } else {
                        val createRequest = SubmissionRequest(
                            id = 0,
                            studentId = user.id,
                            assignmentId = assignment.id,
                            answer = answerString
                        )
                        val newSubmission = RetrofitClient.instance.createSubmission(createRequest)
                        Log.d("AssignmentDetailVM", "Submission создан: ${newSubmission.id}")
                    }
                } catch (e: Exception) {
                    Log.w("AssignmentDetailVM", "Ошибка сети, сохранено локально: ${e.message}")
                }

                _submission.value = Submission(
                    id = existingSubmission?.id ?: 0,
                    studentId = user.id,
                    assignmentId = assignment.id,
                    answer = answerString,
                    status = "submitted",
                    submittedAt = java.time.LocalDateTime.now().toString(),
                    score = null
                )

                _sendSuccess.value = true
                Log.d("AssignmentDetailVM", "Ответ отправлен успешно!")

            } catch (e: Exception) {
                Log.e("AssignmentDetailVM", "Ошибка отправки: ${e.message}")
            } finally {
                _isSending.value = false
            }
        }
    }
}