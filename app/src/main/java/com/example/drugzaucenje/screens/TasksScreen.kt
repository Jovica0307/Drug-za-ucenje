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
import androidx.compose.material.icons.filled.Close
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
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.*
import androidx.compose.material.icons.outlined.ArrowBack




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit,
    viewModel: DayViewModel
) {
    val allDays by viewModel.allDays.collectAsState()

    var currentMonth by remember { mutableStateOf(10) }
    var currentYear by remember { mutableStateOf(2025) }
    var selectedDay by remember { mutableStateOf<DayEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    val daysInMonth = allDays.filter {
        val date = LocalDate.parse(it.date)
        date.monthValue == currentMonth && date.year == currentYear
    }.sortedBy { it.date }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(color = Color(0xFFFFF8DC))
            .padding(16.dp)
    ) {
        item {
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
                    text = "📅 Kalendar sa obavezama",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.Black,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )

                // ➕ dodaj ovo da balansira IconButton
                Spacer(modifier = Modifier.width(48.dp))
            }

        }
        item {
            
            //////////////////////////////////////////////////////////
            ///DODAVANJE DUGMATI ZA LISTANJE I PRIKAZ IMENA MJESECA///
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = {
                    val prev = LocalDate.of(currentYear, currentMonth, 1).minusMonths(1)
                    val startLimit = LocalDate.of(2025, 10, 1)
                    if (!prev.isBefore(startLimit)) {
                        currentMonth = prev.monthValue
                        currentYear = prev.year
                    }
                }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Prethodni mjesec")
                }

                val monthName = Month.values()[currentMonth - 1]
                    .getDisplayName(TextStyle.FULL, Locale.getDefault())
                Text(
                    text = "$monthName $currentYear",
                    style = MaterialTheme.typography.headlineMedium
                )

                IconButton(onClick = {
                    val next = LocalDate.of(currentYear, currentMonth, 1).plusMonths(1)
                    val endLimit = LocalDate.of(2026, 9, 30)
                    if (!next.isAfter(endLimit)) {
                        currentMonth = next.monthValue
                        currentYear = next.year
                    }
                }) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "Sljedeći mjesec")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        ///////////////////////////
        /////PRIKAZ KALENDARA//////
        //////////////////////////
        item {
            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
            ){
                item(span = { GridItemSpan(7) }) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        val weekDays = listOf("P", "U", "S", "Č", "P", "S", "N")
                        for (dayName in weekDays) {
                            Text(
                                text = dayName,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                item(span = { GridItemSpan(7) }) {
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (daysInMonth.isNotEmpty()) {
                    val firstDate = LocalDate.parse(daysInMonth[0].date)
                    val dayOfWeekIndex = when (firstDate.dayOfWeek.value) {
                        7 -> 0
                        else -> firstDate.dayOfWeek.value
                    }
                    items(dayOfWeekIndex) {
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .fillMaxWidth()
                                .height(40.dp)
                        ) {}
                    }
                }

                items(daysInMonth) { day ->
                    Card(
                        modifier = Modifier
                            .padding(4.dp)
                            .fillMaxWidth()
                            .clickable {
                                selectedDay = day
                                viewModel.selectDay(day.date)
                            },
                        elevation = CardDefaults.cardElevation(4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (day.isCompleted) Color(0xFFBBDEFB)
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(8.dp)
                                .fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = LocalDate.parse(day.date).dayOfMonth.toString())
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
        
        /////////////////////////////////
        ///PRIKAZ OBAVEZA ZA JEDAN DAN///
        /////////////////////////////////

        item {
            selectedDay?.let { day ->
                Text(
                    text = "Odabrani dan: ${day.date}",
                    style = MaterialTheme.typography.titleMedium
                )

                Button(onClick = {
                    showDialog = true
                }) {
                    Text("Dodaj obavezu")
                }

                //PRIKAZ OBAVEZA ZA JEDAN DAN//
                ///////////////////////////////

                val tasksForDay by viewModel.tasksForSelectedDay.collectAsState()

                if (tasksForDay.isNotEmpty()) {
                    Text("Obaveze za ovaj dan:")
                    tasksForDay.forEach { task ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Tip: ${task.type}")
                                    Text("Opis: ${task.description}")
                                    Text("Vrijeme: ${task.timeStart} - ${task.timeEnd}")
                                }
                                IconButton(onClick = {
                                    viewModel.deleteTask(task)
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Obriši obavezu"
                                    )
                                }
                            }
                        }
                    }

                } else {
                    Text("Nema obaveza za ovaj dan.")
                }

                var taskText by remember { mutableStateOf("") }
                var type by remember { mutableStateOf("") }
                var timeStart by remember { mutableStateOf("") }
                var timeEnd by remember { mutableStateOf("") }

                //INSERTOVANJE OBAVEZE//
                ////////////////////////


                if (showDialog) {
                    TaskInputDialog(
                        selectedDate = day.date,
                        onDismiss = { showDialog = false },
                        onConfirm = { task ->
                            viewModel.insertTask(task)
                        }
                    )
                }
            }
        }
    }
}
/////FUNKCIJA ZA DIJALOG////
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskInputDialog(
    onDismiss: () -> Unit,
    onConfirm: (TaskEntity) -> Unit,
    selectedDate: String
) {
    var taskText by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var timeStart by remember { mutableStateOf("") }
    var timeEnd by remember { mutableStateOf("") }
    var showError by remember {mutableStateOf(false)}

    val options = listOf("Ispit", "Predavanje", "Projekat")
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { onDismiss() },
        confirmButton = {
            TextButton(onClick = {
                val isTimeValid = timeStart.matches(Regex("""\d{2}:\d{2}""")) &&
                        timeEnd.matches(Regex("""\d{2}:\d{2}"""))

                val isFormValid = taskText.isNotBlank() && type.isNotBlank() &&
                        timeStart.isNotBlank() && timeEnd.isNotBlank() &&
                        isTimeValid

                if (isFormValid) {
                    val task = TaskEntity(
                        dayDate = selectedDate,
                        type = type,
                        description = taskText,
                        timeStart = timeStart,
                        timeEnd = timeEnd
                    )
                    onConfirm(task)
                    onDismiss()
                } else {
                    showError=true
                }
            }) {
                Text("Dodaj")
            }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) {
                Text("Otkaži")
            }
        },
        title = { Text("Dodaj obavezu") },
        text = {
            Column {
                OutlinedTextField(
                    value = taskText,
                    onValueChange = { taskText = it },
                    label = { Text("Unesi obavezu") }
                )
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = type,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tip") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        options.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = { Text(selectionOption) },
                                onClick = {
                                    type = selectionOption
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = timeStart,
                    onValueChange = { timeStart = it },
                    label = { Text("Početak (HH:mm)") }
                )
                OutlinedTextField(
                    value = timeEnd,
                    onValueChange = { timeEnd = it },
                    label = { Text("Kraj (HH:mm)") }
                )
                if (showError) {
                    Text(
                        text = "Molimo popuni sve podatke ispravno!",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    )
}



