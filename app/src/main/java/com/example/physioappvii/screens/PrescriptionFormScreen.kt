package com.example.physioappvii.screens

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.physioappvii.MainViewModel
import com.example.physioappvii.models.ExerciseAssignmentRequest
import com.example.physioappvii.models.allExercises
import com.example.physioappvii.utils.TokenManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrescriptionFormScreen(
    navController: NavController,
    patientUserId: String,
    exerciseCode: String,
    viewModel: MainViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val exerciseInfo = allExercises.find { it.exerciseCode == exerciseCode }
    val exerciseName = exerciseInfo?.name ?: "Unknown Exercise"

    // Input state with safe defaults
    var targetReps by remember { mutableStateOf("10") }
    var targetSets by remember { mutableStateOf("3") }
    var periodDays by remember { mutableStateOf("30") }
    var targetDurationSeconds by remember { mutableStateOf("60") } // min 60
    var targetHoldSeconds by remember { mutableStateOf("2") } // min 2
    var hands by remember { mutableStateOf("right") } // default to "right"
    var handsExpanded by remember { mutableStateOf(false) }
    val handOptions = listOf("right", "left", "both")

    // UI state
    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Prescribe $exerciseName") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Assigning exercise to patient ID: $patientUserId",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Numeric input fields
            AssignmentTextField(
                label = "Target Repetitions (Reps)",
                value = targetReps,
                onValueChange = { targetReps = it.filter { c -> c.isDigit() }.ifEmpty { "1" } },
                keyboardType = KeyboardType.Number
            )
            AssignmentTextField(
                label = "Target Sets (Sets)",
                value = targetSets,
                onValueChange = { targetSets = it.filter { c -> c.isDigit() }.ifEmpty { "1" } },
                keyboardType = KeyboardType.Number
            )
            AssignmentTextField(
                label = "Total Set Duration (Seconds)",
                value = targetDurationSeconds,
                onValueChange = { targetDurationSeconds = it.filter { c -> c.isDigit() }.ifEmpty { "60" } },
                keyboardType = KeyboardType.Number
            )
            AssignmentTextField(
                label = "Hold Duration (Seconds)",
                value = targetHoldSeconds,
                onValueChange = { targetHoldSeconds = it.filter { c -> c.isDigit() }.ifEmpty { "2" } },
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Hands dropdown
            ExposedDropdownMenuBox(
                expanded = handsExpanded,
                onExpandedChange = { handsExpanded = !handsExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                TextField(
                    value = hands,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Hands") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = handsExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = handsExpanded,
                    onDismissRequest = { handsExpanded = false }
                ) {
                    handOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                hands = option
                                handsExpanded = false
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                        )
                    }
                }
            }

            AssignmentTextField(
                label = "Assignment Period (Days)",
                value = periodDays,
                onValueChange = { periodDays = it.filter { c -> c.isDigit() }.ifEmpty { "1" } },
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Status message
            message?.let {
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isError) MaterialTheme.colorScheme.errorContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    Text(
                        text = it,
                        color = if (isError) MaterialTheme.colorScheme.onErrorContainer
                        else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Assign button
            Button(
                onClick = {
                    val reps = targetReps.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    val sets = targetSets.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    val days = periodDays.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    val duration = targetDurationSeconds.toIntOrNull()?.coerceAtLeast(60) ?: 60
                    val holdDuration = targetHoldSeconds.toIntOrNull()?.coerceAtLeast(2) ?: 2
                    val handsValue = when (hands.lowercase()) {
                        "Left", "Right", "Both" -> hands.lowercase()
                        else -> "Right"
                    }

                    val request = ExerciseAssignmentRequest(
                        patientUserId = patientUserId,
                        exerciseCode = exerciseCode,
                        targetReps = reps,
                        targetSets = sets,
                        targetDurationSeconds = duration,
                        targetHoldSeconds = holdDuration,
                        periodDays = days,
                        hand = handsValue
                    )

                    Log.d("ASSIGN_REQUEST", request.toString())

                    scope.launch {
                        isLoading = true
                        message = null
                        isError = false

                        val token = tokenManager.getToken()
                        if (token.isNullOrEmpty()) {
                            isError = true
                            message = "Authentication error: Token not found. Please log in again."
                            isLoading = false
                            return@launch
                        }

                        try {
                            val response = viewModel.apiService.assignExercise(request, "Bearer $token")
                            if (response.isSuccessful) {
                                val assignedExercise = response.body()?.exercise
                                message = "Successfully assigned: $exerciseName until ${assignedExercise?.endDate?.substring(0, 10) ?: "unknown date"}"
                                navController.popBackStack()
                                navController.popBackStack()
                            } else {
                                isError = true
                                val errorBody = response.errorBody()?.string()
                                message = "Assignment failed: ${response.code()}. Check console for details."
                                Log.e("ASSIGN_ERROR", "Error ${response.code()}: $errorBody")
                            }
                        } catch (e: Exception) {
                            isError = true
                            message = "Network error: ${e.message}"
                            Log.e("ASSIGN_NETWORK", "Network error: ${e.message}")
                        } finally {
                            isLoading = false
                        }
                    }

                },
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(60.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Assign Exercise", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

@Composable
fun AssignmentTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
    )
}