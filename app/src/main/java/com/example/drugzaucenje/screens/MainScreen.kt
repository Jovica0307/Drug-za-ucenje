package com.example.drugzaucenje.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import com.example.drugzaucenje.data.DayRepository
import com.example.drugzaucenje.data.TaskEntity
import com.example.drugzaucenje.graph.TaskCountPerDay
import com.example.drugzaucenje.viewmodel.DayViewModel
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.getValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    onNavigateToTasks: () -> Unit,
    onNavigateToLearning: () -> Unit,
    onNavigateToPomodoro: () ->Unit,
    viewModel: DayViewModel
) {
    val upcomingTasks = remember { mutableStateOf<List<TaskEntity>>(emptyList()) }

    val taskCounts = remember {mutableStateOf<List<TaskCountPerDay>>(emptyList())}



    LaunchedEffect(Unit) {
        viewModel.loadUpcomingTasks {
            upcomingTasks.value = it
        }
        viewModel.loadTaskCountPerDay{
            taskCounts.value=it
        }

    }
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = Color(0xFFFFF8DC))
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "📘 Drug za učenje",
            style = MaterialTheme.typography.titleLarge ,
                    modifier = Modifier.fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally)
        )
        // 🔼 Dugmad na vrhu
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = onNavigateToTasks) {
                Text("Kalendar")
            }
            Button(onClick = onNavigateToLearning){
                Text("Plan učenja")
            }
            Button(onClick= onNavigateToPomodoro){
                Text("Pomodoro")
            }

        }

        if (taskCounts.value.isNotEmpty()) {
            Text("Grafikon zadataka po danima", style = MaterialTheme.typography.titleMedium)
            TaskBarChart(data = taskCounts.value)
        }



        Text(
            text = "Podsjetnici za narednih 7 dana",
            style = MaterialTheme.typography.titleLarge
        )

        if (upcomingTasks.value.isEmpty()) {
            Text(
                text = "Nema zakazanih obaveza.",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {

            ///PODSJEDTNIK ZA ZADATKE/////


            upcomingTasks.value.forEach { task ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "📅 ${task.dayDate} | ⏰ ${task.timeStart} - ${task.timeEnd}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tip: ${task.type}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "Opis: ${task.description}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }

}
@Composable
fun TaskBarChart(data: List<TaskCountPerDay>) {
    val maxCount = (data.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {

        data.forEach { item ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height((item.count * 100 / maxCount).dp)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.date.substring(5), // prikazuje "07-24" umjesto cele godine
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}


