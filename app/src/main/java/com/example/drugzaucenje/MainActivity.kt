package com.example.drugzaucenje

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import com.example.drugzaucenje.navigation.NavGraph
import com.example.drugzaucenje.ui.theme.DrugZaUcenjeTheme
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.drugzaucenje.data.AppDatabase
import com.example.drugzaucenje.data.DayRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        val db=Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "drug-za-ucenje-db"
        ).fallbackToDestructiveMigration().build();

        val repo = DayRepository(db.dayDao(),db.taskDao())

        val isDataInitialized = mutableStateOf(false)

        lifecycleScope.launch {
            repo.insertInitialDaysIfEmpty()
            repo.insertInitialTasksIfEmpty()
            isDataInitialized.value = true
        }



        setContent {

            DrugZaUcenjeTheme {
                if(isDataInitialized.value) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize()
                    ) { innerPadding ->

                        val navController = rememberNavController();

                        NavGraph(
                            navController = navController,
                            innerPadding = innerPadding,
                            repository = repo
                        )

                    }
                }

            }
        }
    }
}