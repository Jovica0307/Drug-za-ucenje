package com.example.drugzaucenje.screens

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SecondScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit
) {
    Column(modifier = modifier.padding(10.dp)) {
        Text("Ovo je druga stranica")
        Button(onClick = onNavigateBack) {
            Text("Vrati se nazad")
        }
    }
}
