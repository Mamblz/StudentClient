package com.example.studentmobile.Presentation.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.studentmobile.Data.Model.Course
import com.example.studentmobile.Data.SessionManager
import com.example.studentmobile.Presentation.ViewModel.DashboardStats
import com.example.studentmobile.Presentation.ViewModel.MainViewModel
import com.example.studentmobile.ui.theme.ModernBottomNavigation

val BrandIndigo = Color(0xFF6366F1)
val BackgroundColor = Color(0xFFF8FAFC)
val CardWhite = Color(0xFFFFFFFF)
val TextDark = Color(0xFF1E293B)
val TextSecondary = Color(0xFF64748B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController,
    mainViewModel: MainViewModel = viewModel()
) {
    val user = remember { SessionManager.getUser() }
    val courses by mainViewModel.courses.collectAsState()
    val isLoading by mainViewModel.isLoading.collectAsState()
    val stats by mainViewModel.stats.collectAsState()

    val nameParts = user?.fullName?.split(" ") ?: listOf("Студент")
    val firstName = if (nameParts.size > 1) nameParts[1] else nameParts[0]
    val avatarLetter = firstName.take(1).uppercase()

    LaunchedEffect(Unit) {
        mainViewModel.loadAllData()
    }

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Привет, $firstName!",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                            Text(
                                text = "Твой учебный профиль",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = BrandIndigo.copy(alpha = 0.12f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = avatarLetter,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BrandIndigo,
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundColor)
            )
        },
        bottomBar = { ModernBottomNavigation(navController) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                StatsDashboard(stats)
            }

            item {
                TrainingProgressCard(stats)
            }

            item {
                SectionHeader(
                    title = "Мои курсы",
                    actionText = "Все",
                    onAction = { navController.navigate("courses") }
                )
            }

            if (isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(50.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = BrandIndigo, strokeWidth = 3.dp)
                    }
                }
            } else if (courses.isEmpty()) {
                item { EmptyState() }
            } else {
                items(courses) { course ->
                    ModernCourseCard(course) {
                        navController.navigate("course_detail/${course.id}")
                    }
                }
            }
        }
    }
}

@Composable
fun StatsDashboard(stats: DashboardStats) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(28.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(vertical = 20.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally), // Сближение элементов
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatItem(label = "Курсы", value = stats.coursesCount.toString(), icon = Icons.Outlined.Menu, color = BrandIndigo)
            StatDivider()
            StatItem(label = "Задания", value = "${stats.completedAssignments}/${stats.assignmentsCount}", icon = Icons.Outlined.Done, color = Color(0xFF10B981))
            StatDivider()
            StatItem(label = "Уроки", value = "${stats.completedLessons}/${stats.totalLessons}", icon = Icons.Outlined.Place, color = Color(0xFFF59E0B))
        }
    }
}

@Composable
fun TrainingProgressCard(stats: DashboardStats) {
    val lessonPercent = if (stats.totalLessons > 0)
        (stats.completedLessons * 100) / stats.totalLessons
    else 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = TextDark)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Прогресс обучения",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Выполнено ${stats.completedLessons} из ${stats.totalLessons} уроков",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 13.sp
                    )
                }
                Text(
                    text = "$lessonPercent%",
                    color = BrandIndigo,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { lessonPercent / 100f },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = BrandIndigo,
                trackColor = Color.White.copy(alpha = 0.15f)
            )
        }
    }
}

@Composable
fun StatItem(label: String, value: String, icon: ImageVector, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
        Text(text = label, fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun StatDivider() {
    Box(modifier = Modifier.height(24.dp).width(1.dp).background(Color(0xFFF1F5F9)))
}

@Composable
fun SectionHeader(title: String, actionText: String, onAction: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
        TextButton(onClick = onAction) {
            Text(text = actionText, color = BrandIndigo, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ModernCourseCard(course: Course, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        color = CardWhite,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(BrandIndigo.copy(alpha = 0.08f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (course.id % 4) {
                        0 -> "📚"
                        1 -> "💻"
                        2 -> "🎯"
                        else -> "🚀"
                    },
                    fontSize = 22.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = course.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!course.description.isNullOrEmpty()) {
                    Text(
                        text = course.description,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                Icons.Default.ArrowForward,
                contentDescription = null,
                tint = Color(0xFFCBD5E1),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun EmptyState() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(60.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Outlined.Clear, contentDescription = null, modifier = Modifier.size(40.dp), tint = Color(0xFFCBD5E1))
        Spacer(modifier = Modifier.height(12.dp))
        Text("Пока курсов нет", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
    }
}
