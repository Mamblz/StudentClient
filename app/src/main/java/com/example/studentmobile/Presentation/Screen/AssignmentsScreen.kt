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
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.ArrowForward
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
import com.example.studentmobile.Presentation.ViewModel.AssignmentStats
import com.example.studentmobile.Presentation.ViewModel.AssignmentWithStatus
import com.example.studentmobile.Presentation.ViewModel.AssignmentsViewModel
import com.example.studentmobile.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentsScreen(
    navController: NavController,
    viewModel: AssignmentsViewModel = viewModel()
) {
    val assignments by viewModel.assignments.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val stats by viewModel.stats.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadAssignments()
    }

    val filteredAssignments = remember(assignments, selectedFilter, searchQuery) {
        val filtered = when (selectedFilter) {
            "new" -> assignments.filter { it.status == "new" }
            "submitted" -> assignments.filter { it.status == "submitted" }
            "approved" -> assignments.filter { it.status == "approved" }
            else -> assignments
        }

        if (searchQuery.isBlank()) {
            filtered
        } else {
            filtered.filter {
                it.assignment.title.contains(searchQuery, ignoreCase = true) ||
                        it.courseTitle.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Учебный план",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = BackgroundColor
                )
            )
        },
        bottomBar = { ModernBottomNavigation(navController) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { StatsRow(stats) }

            item {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { viewModel.setSearchQuery(it) },
                    onClear = { viewModel.setSearchQuery("") }
                )
            }

            item {
                FilterRow(
                    selectedFilter = selectedFilter,
                    onFilterClick = { viewModel.setFilter(it) },
                    stats = stats
                )
            }

            if (isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(50.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = BrandIndigo, strokeWidth = 3.dp)
                    }
                }
            } else if (filteredAssignments.isEmpty()) {
                item { EmptyAssignmentsState(searchQuery = searchQuery) }
            } else {
                items(filteredAssignments) { item ->
                    AssignmentCard(
                        assignmentWithStatus = item,
                        onClick = {
                            navController.navigate("assignment_detail/${item.assignment.id}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun StatsRow(stats: AssignmentStats) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(CardWhite, RoundedCornerShape(24.dp))
            .padding(vertical = 20.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatItem(value = stats.total.toString(), label = "Всего")
        VerticalDivider(modifier = Modifier.height(30.dp), color = BackgroundColor, thickness = 1.dp)
        StatItem(value = stats.new.toString(), label = "Новых")
        VerticalDivider(modifier = Modifier.height(30.dp), color = BackgroundColor, thickness = 1.dp)
        StatItem(value = stats.submitted.toString(), label = "В работе")
        VerticalDivider(modifier = Modifier.height(30.dp), color = BackgroundColor, thickness = 1.dp)
        StatItem(value = stats.approved.toString(), label = "Готово")
    }
}

@Composable
fun StatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
        Text(label, fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun SearchBar(query: String, onQueryChange: (String) -> Unit, onClear: () -> Unit) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        placeholder = { Text("Поиск заданий...", color = TextSecondary, fontSize = 14.sp) },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                contentDescription = null,
                tint = BrandIndigo,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = CardWhite,
            unfocusedContainerColor = CardWhite,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@Composable
fun FilterRow(selectedFilter: String, onFilterClick: (String) -> Unit, stats: AssignmentStats) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChipItem("Все", stats.total, selectedFilter == "all") { onFilterClick("all") }
        FilterChipItem("Новые", stats.new, selectedFilter == "new") { onFilterClick("new") }
        FilterChipItem("На проверке", stats.submitted, selectedFilter == "submitted") { onFilterClick("submitted") }
        FilterChipItem("Проверено", stats.approved, selectedFilter == "approved") { onFilterClick("approved") }
    }
}

@Composable
fun FilterChipItem(label: String, count: Int, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) BrandIndigo else CardWhite,
        shadowElevation = if (selected) 4.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else TextDark
            )
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (selected) Color.White.copy(alpha = 0.2f) else BackgroundColor)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = count.toString(),
                    fontSize = 10.sp,
                    color = if (selected) Color.White else TextSecondary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AssignmentCard(assignmentWithStatus: AssignmentWithStatus, onClick: () -> Unit) {
    val status = assignmentWithStatus.status
    val accentColor = when (status) {
        "approved" -> SuccessGreen
        "submitted" -> WarningOrange
        "rejected" -> ErrorRed
        else -> BrandIndigo
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )

            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = assignmentWithStatus.courseTitle.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = assignmentWithStatus.assignment.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = BackgroundColor,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = if (assignmentWithStatus.assignment.type == "test") "ТЕСТ" else "ЗАДАНИЕ",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )
                        }

                        if (assignmentWithStatus.score != null && assignmentWithStatus.score != 0) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Результат: ${assignmentWithStatus.score}",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
                Icon(
                    Icons.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = BackgroundColor.copy(alpha = 0.8f),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyAssignmentsState(searchQuery: String = "") {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(80.dp).background(CardWhite, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = if (searchQuery.isNotBlank()) "🔎" else "🔋", fontSize = 32.sp)
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = if (searchQuery.isNotBlank()) "Ничего не найдено" else "Все задачи выполнены",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = TextDark
        )
        Text(
            text = if (searchQuery.isNotBlank()) "Попробуйте другой запрос" else "На сегодня заданий больше нет",
            color = TextSecondary,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}