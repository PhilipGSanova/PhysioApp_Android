package com.example.physioappvii.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.physioappvii.models.allExercises

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ExerciseSelectionScreen(
    patientUserId: String, // This is already correctly defined
    navController: NavController
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = { /* ... */ },
            content = { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Available Exercises",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Pass the patientUserId down to the list component
                    ExerciseListComponentAssignment(
                        navController = navController,
                        patientUserId = patientUserId
                    )
                }
            }
        )
    }
}

@Composable
fun ExerciseListComponentAssignment(
    navController: NavController,
    patientUserId: String // Receive the patientUserId here
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(allExercises) { exercise ->
            ExerciseCard(
                exercise = exercise,
                onClick = {
                    // CORRECTED NAVIGATION CALL:
                    // Pass both the patient's ID and the exercise's unique code.
                    navController.navigate(
                        "prescription_form_screen/$patientUserId/${exercise.exerciseCode}"
                    )
                }
            )
        }
    }
}