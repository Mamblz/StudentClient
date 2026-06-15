package com.example.studentmobile.Presentation.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.studentmobile.Presentation.ViewModel.LessonStats
import com.example.studentmobile.Presentation.ViewModel.LessonWithProgress
import com.example.studentmobile.Presentation.ViewModel.LessonsViewModel
import com.example.studentmobile.Presentation.ViewModel.ModuleWithLessons
import com.example.studentmobile.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonsScreen(
    navController: NavController,
    viewModel: LessonsViewModel = viewModel()
) {
    val modules by viewModel.modules.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCourse by viewModel.selectedCourse.collectAsState()
    val courses by viewModel.courses.collectAsState()
    val stats by viewModel.stats.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadLessons()
    }

    val filteredModules = remember(modules, searchQuery, selectedCourse) {
        var filtered = modules
        if (selectedCourse != null) {
            filtered = filtered.filter { it.courseTitle == selectedCourse }
        }
        if (searchQuery.isNotBlank()) {
            filtered = filtered.filter { module ->
                module.module.title.contains(searchQuery, ignoreCase = true) ||
                        module.lessons.any { it.lesson.title.contains(searchQuery, ignoreCase = true) }
            }
        }
        filtered
    }

    Scaffold(
        containerColor = BackgroundColor,
        bottomBar = { ModernBottomNavigation(navController) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = "Обучение",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = TextDark
                    )
                )
            }

            item {
                LessonStatsRow(stats)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LessonSearchBar(
                        query = searchQuery,
                        onQueryChange = { viewModel.setSearchQuery(it) },
                        onClear = { viewModel.setSearchQuery("") }
                    )

                    if (courses.isNotEmpty()) {
                        CourseFilterRow(
                            courses = courses,
                            selectedCourse = selectedCourse,
                            onCourseClick = { courseTitle ->
                                viewModel.setSelectedCourse(
                                    if (courseTitle == selectedCourse) null else courseTitle
                                )
                            }
                        )
                    }
                }
            }

            if (isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(50.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = BrandIndigo, strokeWidth = 3.dp)
                    }
                }
            } else if (filteredModules.isEmpty()) {
                item { EmptyLessonsState(searchQuery = searchQuery) }
            } else {
                filteredModules.forEach { moduleWithLessons ->
                    item {
                        ModuleHeader(moduleWithLessons)
                    }
                    items(moduleWithLessons.lessons) { lessonWithProgress ->
                        LessonCard(
                            lessonWithProgress = lessonWithProgress,
                            onClick = {
                                navController.navigate("lesson_detail/${lessonWithProgress.lesson.id}")
                            }
                        )
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
fun LessonStatsRow(stats: LessonStats) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LessonStatItem("Всего", stats.totalLessons.toString(), BrandIndigo)
            LessonStatItem("Пройдено", stats.completedLessons.toString(), SuccessGreen)
            LessonStatItem("Прогресс", if (stats.totalLessons > 0) "${(stats.completedLessons * 100) / stats.totalLessons}%" else "0%", Color(0xFFF59E0B))
        }
    }
}

@Composable
fun LessonStatItem(label: String, value: String, accentColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
        Text(label, fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.size(4.dp).background(accentColor, CircleShape))
    }
}

@Composable
fun LessonSearchBar(query: String, onQueryChange: (String) -> Unit, onClear: () -> Unit) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(56.dp),
        placeholder = { Text("Найти урок...", color = TextSecondary) },
        leadingIcon = { Icon(Icons.Default.Search, null, tint = BrandIndigo) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) { Icon(Icons.Default.Close, null) }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = CardWhite,
            unfocusedContainerColor = CardWhite,
            disabledContainerColor = CardWhite,
            cursorColor = BrandIndigo,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@Composable
fun CourseFilterRow(courses: List<com.example.studentmobile.Data.Model.Course>, selectedCourse: String?, onCourseClick: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        courses.forEach { course ->
            val isSelected = selectedCourse == course.title
            FilterChip(
                selected = isSelected,
                onClick = { onCourseClick(course.title) },
                label = { Text(course.title) },
                shape = RoundedCornerShape(12.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BrandIndigo,
                    selectedLabelColor = Color.White,
                    containerColor = CardWhite,
                    labelColor = TextSecondary
                ),
                border = null
            )
        }
    }
}

@Composable
fun ModuleHeader(moduleWithLessons: ModuleWithLessons) {
    val progress = if (moduleWithLessons.lessons.isNotEmpty())
        moduleWithLessons.lessons.count { it.isCompleted }.toFloat() / moduleWithLessons.lessons.size
    else 0f

    Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = moduleWithLessons.module.title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextDark
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = BrandIndigo
            )
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
            color = BrandIndigo,
            trackColor = BrandIndigo.copy(alpha = 0.1f)
        )
    }
}

@Composable
fun LessonCard(lessonWithProgress: LessonWithProgress, onClick: () -> Unit) {
    val isCompleted = lessonWithProgress.isCompleted

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .clickable { onClick() },
        color = CardWhite,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        if (isCompleted) SuccessGreen.copy(alpha = 0.1f) else BackgroundColor,
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.Search, // Замените на Play/Book
                    contentDescription = null,
                    tint = if (isCompleted) SuccessGreen else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(16.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = lessonWithProgress.lesson.title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isCompleted) TextSecondary else TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when (lessonWithProgress.lesson.contentType) {
                        "video" -> "Видеоурок"
                        "code" -> "Практика"
                        else -> "Теория"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary.copy(alpha = 0.7f)
                )
            }

            Icon(
                Icons.Default.ArrowForward,
                null,
                tint = TextSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun EmptyLessonsState(searchQuery: String = "") {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.6f)
            .padding(40.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(100.dp),
                shape = CircleShape,
                color = BrandIndigo.copy(alpha = 0.05f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (searchQuery.isNotBlank()) "🔍" else "📚",
                        fontSize = 44.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (searchQuery.isNotBlank()) "Ничего не нашли" else "Список пуст",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = TextDark
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (searchQuery.isNotBlank())
                    "Попробуйте изменить запрос или проверить опечатки"
                else "Здесь появятся ваши уроки, как только курс станет доступен",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 20.sp
            )

            if (searchQuery.isNotBlank()) {
                Spacer(modifier = Modifier.height(24.dp))
                TextButton(
                    onClick = {},
                    colors = ButtonDefaults.textButtonColors(contentColor = BrandIndigo)
                ) {
                    Text("Сбросить фильтры", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}