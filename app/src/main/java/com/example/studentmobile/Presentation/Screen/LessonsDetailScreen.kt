package com.example.studentmobile.Presentation.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.studentmobile.Presentation.ViewModel.LessonDetailViewModel
import com.example.studentmobile.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    navController: NavController,
    lessonId: Int,
    viewModel: LessonDetailViewModel = viewModel()
) {
    val lesson by viewModel.lesson.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isCompleting by viewModel.isCompleting.collectAsState()
    val isCompleted by viewModel.isCompleted.collectAsState()

    LaunchedEffect(lessonId) {
        viewModel.loadLesson(lessonId)
    }

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Урок",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = TextDark
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = null, tint = TextDark)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BackgroundColor)
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BrandIndigo, strokeWidth = 3.dp)
            }
        } else if (lesson != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(Modifier.height(12.dp))

                    Surface(
                        color = when (lesson!!.contentType) {
                            "video" -> ErrorRed.copy(alpha = 0.1f)
                            "code" -> BrandIndigo.copy(alpha = 0.1f)
                            else -> SuccessGreen.copy(alpha = 0.1f)
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = when (lesson!!.contentType) {
                                "video" -> "ВИДЕОУРОК"
                                "code" -> "ПРАКТИКА"
                                else -> "ТЕОРИЯ"
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            ),
                            color = when (lesson!!.contentType) {
                                "video" -> ErrorRed
                                "code" -> BrandIndigo
                                else -> SuccessGreen
                            }
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = lesson!!.title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 34.sp
                        ),
                        color = TextDark
                    )

                    if (isCompleted) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Выполнено", color = SuccessGreen, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    if (!lesson!!.videoUrl.isNullOrBlank()) {
                        VideoPlayer(videoUrl = lesson!!.videoUrl!!)
                        Spacer(Modifier.height(24.dp))
                    }

                    if (!lesson!!.content.isNullOrBlank()) {
                        Text("Материал", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextDark)
                        Spacer(Modifier.height(12.dp))

                        if (lesson!!.contentType == "code") {
                            CodeBlock(lesson!!.content!!)
                        } else {
                            Text(
                                text = lesson!!.content!!,
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp),
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(120.dp))
                }

                if (!isCompleted) {
                    CompletionButton(
                        isCompleting = isCompleting,
                        onClick = { viewModel.markAsCompleted() },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}

@Composable
fun VideoPlayer(videoUrl: String) {
    val context = LocalContext.current
    val videoId = remember(videoUrl) { extractVideoId(videoUrl) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF1E293B)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = {
                        openYouTube(context, videoId)
                    },
                    modifier = Modifier
                        .size(72.dp)
                        .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(100))
                        .padding(4.dp)
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(Color.White, RoundedCornerShape(100)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color(0xFF1E293B),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "Смотреть видеоурок",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium
                )
                TextButton(onClick = { openYouTube(context, videoId) }) {
                    Text("Открыть в приложении", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                }
            }
        }
    }
}

fun openYouTube(context: android.content.Context, videoId: String) {
    try {
        val intent = android.content.Intent(
            android.content.Intent.ACTION_VIEW,
            android.net.Uri.parse("vnd.youtube://$videoId")
        )
        context.startActivity(intent)
    } catch (e: Exception) {
        val intent = android.content.Intent(
            android.content.Intent.ACTION_VIEW,
            android.net.Uri.parse("https://www.youtube.com/watch?v=$videoId")
        )
        context.startActivity(intent)
    }
}

fun extractVideoId(url: String): String {
    return when {
        url.contains("youtube.com/watch") -> url.substringAfter("v=").substringBefore("&").split("?").first()
        url.contains("youtu.be/") -> url.substringAfter("youtu.be/").substringBefore("?").substringBefore("&").trim()
        url.contains("youtube.com/embed/") -> url.substringAfter("youtube.com/embed/").substringBefore("?").trim()
        else -> url
    }
}

@Composable
fun CompletionButton(isCompleting: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Box(
            Modifier
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(Color.Transparent, BackgroundColor.copy(alpha = 0.9f), BackgroundColor)
                    )
                )
                .padding(24.dp)
        ) {
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                enabled = !isCompleting
            ) {
                if (isCompleting) {
                    CircularProgressIndicator(Modifier.size(24.dp), Color.White, 2.dp)
                } else {
                    Text("Завершить урок", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun CodeBlock(code: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0F172A)
    ) {
        Text(
            text = code,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                color = Color(0xFF38BDF8)
            )
        )
    }
}