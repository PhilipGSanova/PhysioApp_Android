package com.example.physioappvii.screens

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.physioappvii.models.allExercises

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AssignedExerciseDetailScreen(navController: NavController, exerciseCode: String, assignmentId: String) {
    val exercise = allExercises.find { it.exerciseCode == exerciseCode }
    Log.d("AssignedExerciseDetail", "assignmentId received: $assignmentId")
    if (exercise == null) {
        Scaffold(topBar = { TopAppBar(title = { Text("Error") }) }) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                Text("Exercise not found.")
            }
        }
        return
    }

    // Video starts playing by default
    var isVideoPlaying by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(exercise.name) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        // Use Column inside a vertical scroll
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()) // <-- Scrollable
        ) {
            // Video Player
            if (isVideoPlaying) {
                VideoPlayer(videoResourceId = exercise.videoResourceId)
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Video toggle button (optional)
            Button(
                onClick = { isVideoPlaying = !isVideoPlaying },
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(if (isVideoPlaying) "Hide Demonstration Video" else "Watch Demonstration Video")
            }
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    if (exercise.exerciseCode == "FINGER_SPREAD") {
                        // Navigate to FingerSpreadExerciseScreen
                        // Pass assignmentId (or exercise._id if available)
                        Log.d("AssignedExerciseDetail", "Navigating to finger_spread_exercise/$assignmentId")
                        navController.navigate("finger_spread_exercise/$assignmentId")
                    } else if (exercise.exerciseCode == "CLOSED_FIST") {
                        navController.navigate("closed_fist_exercise/$assignmentId")
                    } else if (exercise.exerciseCode == "FINGER_FLEXION_AND_EXTENSION") {
                        navController.navigate("finger_flexion_extension_exercise/$assignmentId")
                    } else {
                        // Optionally, handle other exercise types later
                        // Example: navController.navigate("other_exercise/${exercise._id}")
                    }
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red, // Sets the background color to red
                    contentColor = Color.White    // Ensures the text (Begin Exercise) is visible (white)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Begin Exercise")
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Description
            Text(
                text = "Description:",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 4.dp),
                color = Color(0xFF1A0F59)
            )

            Text(
                text = exercise.description,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Benefits
            Text(
                text = "Benefits",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 4.dp),
                color = Color(0xFF1A0F59)
            )

            Text(
                text = exercise.benefits ?: "No benefits provided.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 24.dp)
            )

        }
    }
}