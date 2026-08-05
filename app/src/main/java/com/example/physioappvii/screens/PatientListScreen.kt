package com.example.physioappvii.screens

import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.physioappvii.models.Exercise
import com.example.physioappvii.models.Patient
import com.example.physioappvii.models.UpdateAssessmentRequest
import com.example.physioappvii.models.toExercise
import com.example.physioappvii.network.ApiService
import com.example.physioappvii.utils.TokenManager
import kotlinx.coroutines.launch
import kotlin.collections.isNullOrEmpty

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientListScreen(navController: NavController, apiService: ApiService) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val scope = rememberCoroutineScope()
    var patients by remember { mutableStateOf<List<Patient>?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        error = null
        val token = tokenManager.getToken()
        if (token.isNullOrEmpty()) {
            error = "Authentication required."
            isLoading = false
            return@LaunchedEffect
        }
        scope.launch {
            try {
                val response = apiService.getAssignedPatients("Bearer $token")
                if (response.isSuccessful) {
                    patients = response.body()?.map { it.toPatient() }
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    error = "Failed to fetch patients: ${response.code()}"
                    Log.e("API_ERROR", "Patient list error: $errorBody")
                }
            } catch (e: Exception) {
                error = "Network Error: ${e.message}"
                Log.e("NETWORK_ERROR", "Patient list network exception: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Patients") },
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
                .fillMaxSize()
        ) {
            when {
                isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF1A0F59))
                }
                error != null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = error!!, color = Color.Red, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(24.dp))
                }
                patients.isNullOrEmpty() -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No patients assigned to you yet.", style = MaterialTheme.typography.titleMedium)
                }
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(patients!!) { patient ->
                        PatientCard(patient = patient) {
                            navController.navigate("patient_details/${patient.userId}")
                            Log.d("NAVIGATION", "Navigating to patient ID: ${patient.userId}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PatientCard(
    patient: Patient,
    onClick: () -> Unit
) {
    val sexSymbol = when (patient.sex.uppercase()) {
        "MALE" -> "♂"
        "FEMALE" -> "♀"
        else -> "?"
    }
    val sexColor = when (patient.sex.uppercase()) {
        "MALE" -> Color(0xFF2196F3)
        "FEMALE" -> Color(0xFFE91E63)
        else -> Color.Gray
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A0F59)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${patient.firstName} ${patient.lastName}",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Date of Birth",
                    color = Color.LightGray,
                    fontSize = 13.sp
                )
                Text(
                    text = patient.dob?.substringBefore("T") ?: "N/A" ,
                    color = Color.White,
                    fontSize = 17.sp
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = sexSymbol,
                    fontSize = 40.sp,
                    color = sexColor
                )
                Text(
                    text = patient.sex,
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }
    }
}
// =======================================================================
// PATIENT DETAILS SCREEN
// =======================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDetailsScreen(navController: NavController, apiService: ApiService, patientId: String?) {
    if (patientId == null) {
        Text("Error: Patient ID not provided.", color = Color.Red, modifier = Modifier.padding(16.dp))
        return
    }

    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val scope = rememberCoroutineScope()
    var patientDetails by remember { mutableStateOf<Patient?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(patientId) {
        isLoading = true
        error = null
        val token = tokenManager.getToken()
        if (token.isNullOrEmpty()) {
            error = "Authentication required."
            isLoading = false
            return@LaunchedEffect
        }

        scope.launch {
            try {
                val response = apiService.getPatientDetails(patientId, "Bearer $token")
                if (response.isSuccessful && response.body() != null) {
                    patientDetails = response.body()!!.toPatient()
                } else {
                    error = "Failed to load details: ${response.code()}"
                    Log.e("API_ERROR", "Patient details error: ${response.code()}")
                }
            } catch (e: Exception) {
                error = "Network Error: ${e.message}"
                Log.e("NETWORK_ERROR", "Patient details network exception: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(patientDetails?.let { "${it.firstName} ${it.lastName}" } ?: "Patient Details", modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "patient_details_header" }) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1A0F59),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when {
                isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF1A0F59))
                }
                error != null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = error!!, color = Color.Red, modifier = Modifier.padding(24.dp))
                }
                patientDetails == null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Patient not found.", style = MaterialTheme.typography.titleMedium)
                }
                else -> {
                    PatientDetailTabs(selectedTabIndex = selectedTabIndex) { selectedTabIndex = it }
                    Spacer(modifier = Modifier.height(8.dp))
                    when (selectedTabIndex) {
                        0 -> PatientInfoTab(patientDetails!!, apiService)
                        1 -> AssignedExercisesTab(patientDetails!!.userId ?: "", navController, apiService)
                        2 -> ProgressMonitoringTab(patientDetails!!.userId ?: "", navController, apiService)
                    }
                }
            }
        }
    }
}

// =======================================================================
// PATIENT DETAIL TABS
// =======================================================================
@Composable
fun PatientDetailTabs(selectedTabIndex: Int, onTabSelected: (Int) -> Unit) {
    val tabs = listOf("Details", "Exercises", "Progress")
    val icons = listOf(Icons.Default.Person, Icons.Default.Edit, Icons.Default.List)

    TabRow(
        selectedTabIndex = selectedTabIndex,
        containerColor = Color.White,
        contentColor = Color(0xFF1A0F59)
    ) {
        tabs.forEachIndexed { index, title ->
            Tab(
                selected = selectedTabIndex == index,
                onClick = { onTabSelected(index) },
                text = { Text(title, style = MaterialTheme.typography.labelLarge) },
                icon = { Icon(icons[index], contentDescription = title) },
                selectedContentColor = Color(0xFF1A0F59),
                unselectedContentColor = Color.Gray
            )
        }
    }
}

// =======================================================================
// PATIENT INFO TAB
// =======================================================================
@Composable
fun PatientInfoTab(patient: Patient, apiService: ApiService) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tokenManager = remember { TokenManager(context) }

    // State for editable fields
    var diagnosis by remember { mutableStateOf(patient.provisionalDiagnosis ?: "") }
    var gripStrength by remember { mutableStateOf(patient.gripStrength ?: "") }
    var pinchStrength by remember { mutableStateOf(patient.pinchStrength ?: "") }
    var fuglMeyer by remember { mutableStateOf(patient.fuglMeyer ?: "") }
    var isSaving by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 80.dp), // Extra bottom padding for FAB
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("Patient Profile", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF1A0F59))
            }

            // READ-ONLY FIELDS
            item { ReadOnlyItem("ID", patient.userId ?: "N/A") }
            item { ReadOnlyItem("Date of Birth", patient.dob) }
            item { ReadOnlyItem("Sex", patient.sex ?: "N/A") }
            item { ReadOnlyItem("Mobile", patient.mobile) }
            item { ReadOnlyItem("Dominant Hand", patient.dominantHand ?: "N/A")}

            item {
                Text("Initial Assessment", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF1A0F59), modifier = Modifier.padding(top = 16.dp))
            }

            // EDITABLE FIELDS
            item { EditableAssessmentItem("Diagnosis", diagnosis) { diagnosis = it } }
            item { EditableAssessmentItem("Grip Strength", gripStrength) { gripStrength = it } }
            item { EditableAssessmentItem("Pinch Strength", pinchStrength) { pinchStrength = it } }
            item { EditableAssessmentItem("Fugl-Meyer Score", fuglMeyer) { fuglMeyer = it } }
        }

        // SAVE BUTTON (Floating Action Button)
        FloatingActionButton(
            onClick = {
                scope.launch {
                    isSaving = true
                    val token = tokenManager.getToken()
                    try {
                        val response = apiService.updatePatientAssessment(
                            patient.userId!!,
                            "Bearer $token",
                            UpdateAssessmentRequest(
                                diagnosis,
                                gripStrength,
                                pinchStrength,
                                fuglMeyer
                            )
                        )
                        if (response.isSuccessful) {
                            android.widget.Toast.makeText(context, "All Changes Saved!", android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            android.widget.Toast.makeText(context, "Error: ${response.code()}", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(context, "Network Error", android.widget.Toast.LENGTH_SHORT).show()
                    } finally {
                        isSaving = false
                    }
                }
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = Color(0xFF1A0F59),
            contentColor = Color.White
        ) {
            if (isSaving) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Icon(Icons.Default.Edit, contentDescription = "Save Changes")
            }
        }
    }
}

@Composable
fun ReadOnlyItem(label: String, value: String?) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = Color.Gray)
        if (value != null) {
            Text(text = value, style = MaterialTheme.typography.bodyLarge, color = Color.Black)
        }
        Divider(modifier = Modifier.padding(top = 8.dp), color = Color.LightGray.copy(alpha = 0.5f))
    }
}

@Composable
fun EditableAssessmentItem(label: String, value: String, onValueChange: (String) -> Unit) {
    var isEditing by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = Color.Gray)

            // Edit Toggle Icon
            IconButton(onClick = { isEditing = !isEditing }, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit $label",
                    tint = if (isEditing) Color(0xFFE76F51) else Color(0xFF1A0F59),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (isEditing) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                shape = RoundedCornerShape(8.dp),
                textStyle = MaterialTheme.typography.bodyLarge,
                singleLine = true
            )
        } else {
            Text(
                text = value.ifEmpty { "Not set" },
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = if (value.isEmpty()) Color.LightGray else Color.Black,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
        Divider(modifier = Modifier.padding(top = 8.dp), color = Color.LightGray.copy(alpha = 0.5f))
    }
}

// =======================================================================
// ASSIGNED EXERCISES TAB
// =======================================================================
@Composable
fun AssignedExercisesTab(patientUserId: String, navController: NavController, apiService: ApiService) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val scope = rememberCoroutineScope()
    var exercises by remember { mutableStateOf<List<Exercise>?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(patientUserId) {
        isLoading = true
        error = null
        val token = tokenManager.getToken()
        if (token.isNullOrEmpty()) {
            error = "Authentication required."
            isLoading = false
            return@LaunchedEffect
        }
        scope.launch {
            try {
                val response = apiService.getAssignedExercises(patientUserId, "Bearer $token")
                val responsebody = response.body()
                Log.d("Responsebody","$responsebody")
                if (response.isSuccessful && response.body() != null) {
                    exercises = response.body()!!.map { (it).toExercise() }
                } else {
                    error = "Failed to load exercises: ${response.code()}"
                    Log.e("API_ERROR", "Exercise list error: ${response.code()}, $patientUserId")
                }
            } catch (e: Exception) {
                error = "Network Error: ${e.message}"
                Log.e("NETWORK_ERROR", "Exercise list network exception: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Active Assignments", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF1A0F59), modifier = Modifier.padding(bottom = 8.dp))
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Color(0xFF1A0F59)) }
                error != null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(text = error!!, color = Color.Red) }
                exercises.isNullOrEmpty() -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No exercises currently assigned.", style = MaterialTheme.typography.titleMedium) }
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(exercises!!) { exercise ->
                        ExerciseCard(exercise = exercise) {
                            Log.d("EXERCISE", "Clicked on exercise: ${exercise.exerciseCode}")
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { navController.navigate("exercise_selection_screen/$patientUserId") },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A0F59))
        ) {
            Text("Assign New Exercise", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun ExerciseCard(exercise: Exercise, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(exercise.exerciseCode.replace("_", " "), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0077B6))
            Spacer(modifier = Modifier.height(4.dp))
            Text("${exercise.targetSets} Sets of ${exercise.targetReps} Reps", style = MaterialTheme.typography.bodyMedium, color = Color.Black)
            Spacer(modifier = Modifier.height(2.dp))
            Text("Status: ${exercise.status} | Duration: ${exercise.periodDays} days", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
        }
    }
}

// =======================================================================
// PROGRESS MONITORING TAB
// =======================================================================
@Composable
fun ProgressMonitoringTab(
    patientUserId: String,
    navController: NavController,
    apiService: ApiService
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val scope = rememberCoroutineScope()
    var exercises by remember { mutableStateOf<List<Exercise>?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(patientUserId) {
        isLoading = true
        error = null
        val token = tokenManager.getToken()
        if (token.isNullOrEmpty()) {
            error = "Authentication required."
            isLoading = false
            return@LaunchedEffect
        }
        scope.launch {
            try {
                val response = apiService.getAssignedExercises(patientUserId, "Bearer $token")
                if (response.isSuccessful && response.body() != null) {
                    exercises = response.body()!!.map { it.toExercise() }
                } else {
                    error = "Failed to load progress data: ${response.code()}"
                    Log.e("API_ERROR", "Progress list error: ${response.code()}, $patientUserId")
                }
            } catch (e: Exception) {
                error = "Network Error: ${e.message}"
                Log.e("NETWORK_ERROR", "Progress list network exception: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Exercise Progress",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = Color(0xFF1A0F59),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF1A0F59))
                }
                error != null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = error!!, color = Color.Red)
                }
                exercises.isNullOrEmpty() -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No active exercises to track.", style = MaterialTheme.typography.titleMedium)
                }
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(exercises!!) { exercise ->
                        ExerciseCircularProgressCard(exercise)
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseCircularProgressCard(exercise: Exercise) {
    Log.d("PERIODSSSSS","${exercise.daysCompleted}")
    val progressFraction = if (exercise.periodDays > 0)
        exercise.daysCompleted.toFloat() / exercise.periodDays
    else 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular Progress
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(80.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color.LightGray.copy(alpha = 0.3f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8f)
                    )
                    drawArc(
                        color = Color(0xFF1A0F59),
                        startAngle = -90f,
                        sweepAngle = 360 * progressFraction,
                        useCenter = false,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 8f,
                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                    )
                }
                Text(
                    text = "${(progressFraction * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Exercise Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.exerciseCode.replace("_", " "),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF0077B6)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${exercise.daysCompleted} / ${exercise.periodDays} days completed",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Text(
                    text = "Status: ${exercise.status}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }
    }
}