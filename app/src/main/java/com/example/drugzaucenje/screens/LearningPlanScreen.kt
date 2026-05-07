package com.example.drugzaucenje.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.drugzaucenje.data.TaskEntity
import com.example.drugzaucenje.viewmodel.DayViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningPlanScreen(
    modifier: Modifier = Modifier,
    viewModel: DayViewModel,
    onNavigateBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var allExamTasks by remember { mutableStateOf<List<TaskEntity>>(emptyList()) }
    val selectedExams = remember { mutableStateMapOf<Int, Boolean>() }

    var dailyPlanHours by remember { mutableStateOf<Int?>(null) }

    // UCITAVANJE I FILTIRRANJE SVIH ISPITA ZA NAREDNA TRI MJESECA
    LaunchedEffect(Unit) {
        val tasks = viewModel.getAllTasksForNext3Months()
        allExamTasks = tasks.filter {
            it.type.contains("ispit", ignoreCase = true) ||
                    it.type.contains("rok", ignoreCase = true)
        }
    }


    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = Color(0xFFFFF8DC))
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.Default.Close, contentDescription = "Nazad")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "📘 Plan za učenje",
                style = MaterialTheme.typography.titleLarge,
                color = Color.Black,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )

            // ➕ dodaj ovo da balansira IconButton
            Spacer(modifier = Modifier.width(48.dp))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Column {
            Text(
                "Izaberite ispite za planiranje:",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                "Prikazani su samo ispiti koji su u naredna 3 mjeseca.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (allExamTasks.isEmpty()) {
            Text("Nema ispita u naredna 3 mjeseca.")
        } else {
            allExamTasks.forEach { task ->
                val checked = selectedExams[task.id] ?: false
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${task.description} - ${task.dayDate}")
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { selectedExams[task.id] = it }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                coroutineScope.launch {
                    val today = LocalDate.now()
                    var totalHours = 0

                    selectedExams.forEach { (id, isSelected) ->
                        if (isSelected) {
                            val task = allExamTasks.find { it.id == id }
                            task?.let {
                                val examDate = LocalDate.parse(it.dayDate)
                                val daysUntilExam = ChronoUnit.DAYS.between(today, examDate)

                                val hours = when {
                                    daysUntilExam < 7 -> 3
                                    daysUntilExam in 7..14 -> 2
                                    else -> 1
                                }

                                totalHours += hours
                            }
                        }
                    }

                    dailyPlanHours = totalHours
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Generiši plan")
        }

        dailyPlanHours?.let {
            Text(
                text = "📚 Preporučeno učenje: $it sati dnevno",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
