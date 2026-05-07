package com.example.drugzaucenje.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.drugzaucenje.screens.MainScreen
import com.example.drugzaucenje.screens.SecondScreen
import com.example.drugzaucenje.screens.TasksScreen
import com.example.drugzaucenje.screens.LearningPlanScreen
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.drugzaucenje.data.DayRepository
import com.example.drugzaucenje.viewmodel.DayViewModel
import com.example.drugzaucenje.viewmodel.DayViewModelFactory
import com.example.drugzaucenje.screens.PomodoroScreen

@Composable
fun NavGraph(navController: NavHostController, innerPadding: PaddingValues,repository: DayRepository) {
    val viewModel: DayViewModel= viewModel(factory = DayViewModelFactory(repository))
    NavHost(
        navController = navController,
        startDestination = "main"
    ) {
        composable("learning_plan"){
            LearningPlanScreen(
                modifier=Modifier.padding(innerPadding),
                onNavigateBack = {navController.popBackStack()},
                viewModel=viewModel
            )
        }
        composable("main") {
            MainScreen(
                modifier = Modifier.padding(innerPadding),
                onNavigateToTasks = {navController.navigate("tasks")},
                onNavigateToLearning = {navController.navigate("learning_plan")},
                onNavigateToPomodoro = {navController.navigate("pomodoro")},
                viewModel = viewModel
            )
        }
        composable ("pomodoro"){
            PomodoroScreen(
                modifier=Modifier.padding(innerPadding),
                onNavigateBack = {navController.popBackStack()},
                viewModel=viewModel
            )
        }
        composable("tasks"){
            TasksScreen(
                modifier=Modifier.padding(innerPadding),
                onNavigateBack = {navController.popBackStack()},
                viewModel=viewModel
            )

        }
    }
}


