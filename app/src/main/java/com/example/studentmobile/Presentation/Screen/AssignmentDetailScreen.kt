package com.example.studentmobile.Presentation.Screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.studentmobile.Data.Model.Question
import com.example.studentmobile.Presentation.ViewModel.AssignmentDetailViewModel
import com.example.studentmobile.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentDetailScreen(
    navController: NavController,
    assignmentId: Int,
    viewModel: AssignmentDetailViewModel = viewModel()
) {
    val assignment by viewModel.assignment.collectAsState()
    val questions by viewModel.questions.collectAsState()
    val submission by viewModel.submission.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSending by viewModel.isSending.collectAsState()
    val sendSuccess by viewModel.sendSuccess.collectAsState()

    LaunchedEffect(assignmentId) {
        viewModel.loadAssignment(assignmentId)
    }

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        assignment?.title ?: "",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = TextDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundColor)
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BrandIndigo, strokeWidth = 3.dp)
            }
        } else if (assignment != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                HeaderSection(assignment!!.title, assignment!!.description, assignment!!.maxScore)

                if (submission != null) {
                    StatusBanner(submission!!.status, submission!!.score)
                }

                if (questions.isNotEmpty()) {
                    questions.forEachIndexed { index, question ->
                        QuestionCardModern(
                            index = index + 1,
                            question = question,
                            viewModel = viewModel,
                            enabled = submission?.status != "approved" && submission?.status != "submitted"
                        )
                    }
                }

                if (submission?.status != "approved" && submission?.status != "submitted") {
                    Button(
                        onClick = { viewModel.submitAnswer() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo),
                        enabled = !isSending
                    ) {
                        if (isSending) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Spacer(Modifier.width(10.dp))
                            Text("Сдать работу", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (sendSuccess) {
                    Surface(
                        color = SuccessGreen.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen)
                            Spacer(Modifier.width(12.dp))
                            Text("Работа успешно отправлена!", color = SuccessGreen, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun HeaderSection(title: String, description: String?, score: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = BrandIndigo.copy(alpha = 0.1f),
                shape = CircleShape
            ) {
                Text(
                    text = "Задание",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    color = BrandIndigo,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(title, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)

        if (!description.isNullOrEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(description, fontSize = 15.sp, color = TextSecondary, lineHeight = 22.sp)
        }
    }
}

@Composable
fun StatusBanner(status: String?, score: Int?) {
    val isDone = status == "approved"
    val color = if (isDone) SuccessGreen else WarningOrange

    Surface(
        color = color.copy(alpha = 0.08f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).background(color, CircleShape))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    if (isDone) "Задание проверено" else "На проверке",
                    fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color
                )
                if (score != null) {
                    Text("Ваш результат: $score баллов", fontSize = 12.sp, color = color.copy(alpha = 0.8f))
                }
            }
        }
    }
}

@Composable
fun QuestionCardModern(index: Int, question: Question, viewModel: AssignmentDetailViewModel, enabled: Boolean) {
    val singleChoiceAnswers by viewModel.singleChoiceAnswers.collectAsState()
    val multipleChoiceAnswers by viewModel.multipleChoiceAnswers.collectAsState()
    val openAnswers by viewModel.openAnswers.collectAsState()

    Surface(
        color = CardWhite,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Вопрос $index",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandIndigo
                )
                Spacer(Modifier.weight(1f))
                Text("${question.points} б.", fontSize = 12.sp, color = TextSecondary)
            }

            Spacer(Modifier.height(8.dp))
            Text(question.questionText ?: "", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(Modifier.height(16.dp))

            when (question.questionType) {
                "single" -> {
                    question.answerOptions?.forEach { option ->
                        val selected = singleChoiceAnswers[question.id] == option.id
                        OptionItem(option.optionText ?: "", selected, enabled) {
                            viewModel.setSingleChoiceAnswer(question.id, option.id)
                        }
                    }
                }
                "multiple" -> {
                    question.answerOptions?.forEach { option ->
                        val selected = option.id in (multipleChoiceAnswers[question.id] ?: emptySet())
                        OptionItem(option.optionText ?: "", selected, enabled) {
                            viewModel.toggleMultipleChoiceAnswer(question.id, option.id)
                        }
                    }
                }
                "open" -> {
                    OutlinedTextField(
                        value = openAnswers[question.id] ?: "",
                        onValueChange = { viewModel.setOpenAnswer(question.id, it) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Напишите ваш ответ здесь...", fontSize = 14.sp) },
                        enabled = enabled,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandIndigo,
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            unfocusedContainerColor = Color(0xFFF8FAFC)
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun OptionItem(text: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val bgColor by animateColorAsState(if (selected) BrandIndigo.copy(alpha = 0.1f) else Color(0xFFF8FAFC))
    val borderColor by animateColorAsState(if (selected) BrandIndigo else Color.Transparent)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled) { onClick() }
            .border(1.dp, borderColor, RoundedCornerShape(12.dp)),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .border(2.dp, if (selected) BrandIndigo else Color(0xFFCBD5E1), CircleShape)
                    .padding(4.dp)
            ) {
                if (selected) Box(Modifier.fillMaxSize().background(BrandIndigo, CircleShape))
            }
            Spacer(Modifier.width(12.dp))
            Text(text, fontSize = 14.sp, color = if (selected) TextDark else TextSecondary, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
        }
    }
}