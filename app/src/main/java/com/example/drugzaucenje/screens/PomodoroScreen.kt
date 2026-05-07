package com.example.drugzaucenje.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.drugzaucenje.data.DayEntity
import com.example.drugzaucenje.data.TaskEntity
import com.example.drugzaucenje.viewmodel.DayViewModel
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.*


@Composable
fun PomodoroScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit,
    viewModel: DayViewModel
) {
    val workDuration = 25 * 60 // 25 minuta
    val breakDuration = 5 * 60 // 5 minuta

    var isWorking by remember { mutableStateOf(true) }
    var timeLeft by remember { mutableStateOf(workDuration) }
    var isRunning by remember { mutableStateOf(false) }
    var totalFocusTimeToday by remember { mutableStateOf(0) } // u sekundama

    LaunchedEffect(isRunning, timeLeft) {
        if (isRunning && timeLeft > 0) {
            delay(1000)
            timeLeft--
        } else if (isRunning && timeLeft == 0) {
            if (isWorking) {
                totalFocusTimeToday += workDuration // dodaj 25min
            }
            isWorking = !isWorking
            timeLeft = if (isWorking) workDuration else breakDuration
        }
    }

    val minutes = timeLeft / 60
    val seconds = timeLeft % 60

    val totalMinutesToday = totalFocusTimeToday / 60

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = Color(0xFFFFF8DC))
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {

        Text(
            text = if (isWorking) "⏰ Fokus: Radi!" else "☕ Pauza",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = String.format("%02d:%02d", minutes, seconds),
            style = MaterialTheme.typography.displayLarge
        )

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = { isRunning = true }) {
                Text("Start")
            }
            Button(onClick = { isRunning = false }) {
                Text("Pauza")
            }
            Button(onClick = {
                isRunning = false
                isWorking = true
                timeLeft = workDuration
            }) {
                Text("Reset")
            }
        }

        Divider()

        Text(
            text = "📚 Ukupno učenja danas: $totalMinutesToday minuta",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(onClick = onNavigateBack) {
            Text("Nazad")
        }
    }
}
