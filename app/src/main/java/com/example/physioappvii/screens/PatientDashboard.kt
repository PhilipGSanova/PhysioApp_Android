package com.example.physioappvii.screens

import android.content.Context
import androidx.compose.foundation.lazy.items
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.physioappvii.AppRoutes
import com.example.physioappvii.R
import com.example.physioappvii.models.Exercise
import com.example.physioappvii.models.Patient
import com.example.physioappvii.models.UpdateDoctorRequest
import com.example.physioappvii.models.toExercise
import com.example.physioappvii.network.ApiService
import com.example.physioappvii.utils.TokenManager
import kotlinx.coroutines.launch

val KulimPark = FontFamily(Font(R.font.kulimpark_light, FontWeight.Normal))

@Composable
fun PatientRightSideDrawer(
    drawerState: DrawerState,
    drawerContent: @Composable () -> Unit,
    content: @Composable () -> Unit,
    drawerWidth: Dp = 280.dp
) {
    val coroutineScope = rememberCoroutineScope()
    val animatedOffset by animateFloatAsState(
        targetValue = if (drawerState.isClosed) drawerWidth.value else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "animatedOffset"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) { content() }

        if (drawerState.isOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable { coroutineScope.launch { drawerState.close() } }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(drawerWidth)
                .align(Alignment.CenterEnd)
                .offset(x = animatedOffset.dp)
        ) {
            drawerContent()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDashboard(
    apiService: ApiService,
    onLogout: () -> Unit,
    navController: NavController
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    var patientData by remember { mutableStateOf<Patient?>(null) }
    var firstName by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val leftDrawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val rightDrawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var assignedExercises by remember { mutableStateOf<List<Exercise>>(emptyList()) }

    fun showToast(msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
    }

    // Function to fetch exercises
    fun fetchAssignedExercises(token: String) {
        scope.launch {
            try {
                // Call API with Bearer token
                val exerciseResponse = apiService.getMyExercises("Bearer $token")
                Log.d("EXERCISE_API", "Code = ${exerciseResponse.code()}")
                if (exerciseResponse.isSuccessful) {
                    val exercisesResp = exerciseResponse.body() ?: emptyList()
                    Log.d("API_CALL", "Exercises fetched: ${exercisesResp.size} items")

                    // Map AssignedExerciseResponse to Exercise
                    assignedExercises = exercisesResp.map { it.toExercise() }

                } else {
                    Log.e("API_CALL", "Error fetching exercises: ${exerciseResponse.code()}")
                }
            } catch (e: Exception) {
                Log.e("API_CALL", "Exception during exercise fetch: ${e.message}", e)
            }
        }
    }

    // API Call to fetch patient data on launch
    LaunchedEffect(Unit) {
        scope.launch {
            val token = tokenManager.getToken()
            if (token != null) {
                try {
                    val deviceId = getDeviceIdPatient(context)
                    val response = apiService.getPatientByDeviceId("Bearer $token", deviceId)
                    if (response.isSuccessful) {
                        response.body()?.let { patient ->
                            Log.d("API_RESPONSE", "firstName = ${patient.firstName}")
                            Log.d("API_RESPONSE", patient.toString())
                            patientData = patient
                            firstName = patient.firstName
                            Log.d("API_CALL", "Patient data fetched. Starting exercise fetch.")

                            // Once patient is fetched, fetch their exercises
                            fetchAssignedExercises(token)
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e("API_CALL", "Error fetching patient: ${response.code()} - $errorBody")
                        if (response.code() == 401) {
                            tokenManager.clearAuthData()
                            onLogout()
                        }
                    }
                } catch (e: Exception) {
                    Log.e("API_CALL", "Exception: ${e.message}", e)
                    showToast("Network error while fetching data.")
                } finally {
                    isLoading = false
                }
            } else {
                isLoading = false
                onLogout()
            }
        }
    }

    // Join consultation group
    fun joinConsultationGroup(doctorId: String) {
        scope.launch {
            isLoading = true
            val token = tokenManager.getToken()
            val patientId = patientData?.userId
            try {
                if (patientId == null || token == null) {
                    showToast("Patient data or token missing.")
                    return@launch
                }
                val requestBody = UpdateDoctorRequest(doctorId)
                val response = apiService.updatePatientDoctorId("Bearer $token", patientId, requestBody)
                if (response.isSuccessful) {
                    patientData = patientData?.copy(doctorId = doctorId)
                    showToast("Joined consultation group successfully!")
                } else {
                    showToast("Failed to join consultation. Code ${response.code()}")
                }
            } catch (e: Exception) {
                showToast("Network error: ${e.message}")
                Log.d("JOIN_API", "Exception: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    val isDoctorIdEmpty = patientData?.doctorId.isNullOrEmpty()

    ModalNavigationDrawer(
        drawerState = leftDrawerState,
        drawerContent = {
            PatientLeftDrawerContent(
                onClose = { scope.launch { leftDrawerState.close() } },
                navController = navController,
                patientUserId = patientData?.userId
            )
        }
    ) {
        com.example.physioappvii.screens.PatientRightSideDrawer(
            drawerState = rightDrawerState,
            drawerContent = {
                PatientRightDrawerContent(
                    onClose = { scope.launch { rightDrawerState.close() } },
                    onLogout = onLogout,
                    navController = navController
                )
            },
            content = {
                PatientMainContent(
                    firstName = firstName,
                    isLoading = isLoading,
                    isDoctorIdEmpty = isDoctorIdEmpty,
                    onLeftDrawerOpen = { scope.launch { leftDrawerState.open() } },
                    onRightDrawerOpen = { scope.launch { rightDrawerState.open() } },
                    onLogout = onLogout,
                    onGroupJoin = ::joinConsultationGroup,
                    assignedExercises = assignedExercises, // Pass the corrected list
                    navController = navController
                )
            }
        )
    }
}

@Composable
fun PatientMainContent(
    firstName: String,
    isLoading: Boolean,
    isDoctorIdEmpty: Boolean,
    onLeftDrawerOpen: () -> Unit,
    onRightDrawerOpen: () -> Unit,
    onLogout: () -> Unit,
    onGroupJoin: (String) -> Unit,
    assignedExercises: List<Exercise>, // FIX: Updated to List<Exercise>
    navController: NavController
) {
    var showJoinDialog by remember { mutableStateOf(false) }
    Log.d("PatientMainContent", "firstName = $firstName")
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = { },
            content = { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clickable { onLeftDrawerOpen() }
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_menu),
                                contentDescription = "Menu",
                                tint = Color.Black,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Text(
                            text = when {
                                isLoading -> "Loading..."
                                else -> "Welcome Back, $firstName!"
                            },
                            fontSize = 20.sp,
                            color = Color.Black,
                            fontFamily = com.example.physioappvii.screens.KulimPark,
                            fontWeight = FontWeight.SemiBold
                        )

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clickable { onRightDrawerOpen() }
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_profile),
                                contentDescription = "Profile",
                                tint = Color.Black,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.padding(32.dp))
                    } else if (isDoctorIdEmpty) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "You haven’t joined your doctor’s consultation group yet.",
                                fontSize = 20.sp,
                                color = Color(0xFF1A0F59),
                                fontFamily = com.example.physioappvii.screens.KulimPark,
                                fontWeight = FontWeight.Normal,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 32.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1A0F59))
                                    .clickable { showJoinDialog = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_add_icon),
                                    contentDescription = "Join Consultation",
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Assigned Exercises",
                                style = MaterialTheme.typography.headlineMedium,
                                modifier = Modifier.padding(bottom = 16.dp).semantics(mergeDescendants = true) { contentDescription = "dashboard_header" }
                            )
                            if (assignedExercises.isEmpty()) {
                                Text(
                                    text = "No exercises assigned yet.",
                                    fontFamily = com.example.physioappvii.screens.KulimPark,
                                    fontSize = 18.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(16.dp)
                                )
                            } else {
                                AssignedExerciseComponent(assignedExercises, navController)
                            }
                        }
                    }
                }
            }
        )
    }

    if (showJoinDialog) {
        JoinConsultationDialog(
            onDismiss = { showJoinDialog = false },
            onGroupCodeEntered = { code ->
                onGroupJoin(code)
                showJoinDialog = false
            }
        )
    }
}

// -----------------------------------------------------------------------------
// Assigned Exercises List
// -----------------------------------------------------------------------------
@Composable
fun AssignedExerciseComponent(exercises: List<Exercise>, navController: NavController) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(exercises) { exercise ->
            AssignedExerciseCard(
                exercise = exercise,
                onClick = {
                    navController.navigate(
                        "${
                            AppRoutes.ASSIGNEDEXERCISE_DETAILS.replace(
                                "{assignmentId}",
                                exercise.id
                            ).replace("{exerciseCode}", exercise.exerciseCode)
                        }"
                    )
                }
            )
        }
    }
}

@Composable
fun AssignedExerciseCard(exercise: Exercise, onClick: () -> Unit) { // FIX: Updated to use Exercise
    // Helper to format the exercise code (e.g., WRIST_FLEX_EXT -> Wrist Flex Ext)
    val exerciseName = exercise.exerciseCode.replace("_", " ")
        .lowercase()
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A0F59))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = exerciseName,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Prescription details
            val durationText = if (exercise.targetDurationSeconds != null && exercise.targetDurationSeconds > 0) {
                ", Duration: ${exercise.targetDurationSeconds}s"
            } else {
                ""
            }
            Text(
                text = "Target: ${exercise.targetReps} Reps x ${exercise.targetSets} Sets$durationText",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )

            // Status and End Date
            Text(
                text = "Status: ${exercise.status} | Ends: ${exercise.endDate?.substringBefore("T") ?: "N/A"}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun PatientLeftDrawerContent(
    onClose: () -> Unit,
    navController: NavController,
    patientUserId: String?
) {
    val leftDrawerShape = RoundedCornerShape(
        topEnd = 16.dp,
        bottomEnd = 16.dp
    )
    ModalDrawerSheet (
        drawerContainerColor = Color(0xFF1A0F59),
        modifier = Modifier.width(280.dp),
        drawerShape = leftDrawerShape
    ) {
        Spacer(Modifier.height(16.dp))
        NavigationDrawerItem(
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_home_icon),
                    contentDescription = "Home Icon",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            },
            label = {
                Text(
                    text = "Home",
                    style = TextStyle(
                        fontSize = 25.sp,
                        fontFamily = com.example.physioappvii.screens.KulimPark,
                        fontWeight = FontWeight.Light,
                        color = Color.White
                    )
                )
            },
            selected = false,
            onClick = {
                onClose()
                navController.navigate("patientdashboard") {
                    popUpTo("doctordashboard") { inclusive = true }
                }
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
        Spacer(Modifier.height(8.dp))
        val context = LocalContext.current
        NavigationDrawerItem(
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_progress_icon),
                    contentDescription = "Progress Icon",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            },
            label = {
                Text(
                    text = "My Progress",
                    style = TextStyle(
                        fontSize = 25.sp,
                        fontFamily = com.example.physioappvii.screens.KulimPark,
                        fontWeight = FontWeight.Light,
                        color = Color.White
                    )
                )
            },
            selected = false,
            onClick = {
                onClose()
                navController.navigate("patientprogress")
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
        Spacer(Modifier.height(8.dp))
        NavigationDrawerItem(
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_feedback_icon),
                    contentDescription = "Feedback Icon",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            },
            label = {
                Text(
                    text = "Feedback Form",
                    style = TextStyle(
                        fontSize = 25.sp,
                        fontFamily = com.example.physioappvii.screens.KulimPark,
                        fontWeight = FontWeight.Light,
                        color = Color.White
                    )
                )
            },
            selected = false,
            onClick = {
                onClose()

            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun PatientRightDrawerContent(
    onClose: () -> Unit,
    onLogout: () -> Unit,
    navController: NavController
) {
    val rightDrawerShape = RoundedCornerShape(
        topStart = 16.dp,
        bottomStart = 16.dp
    )
    ModalDrawerSheet(
        drawerContainerColor = Color(0xFF1A0F59),
        modifier = Modifier.width(280.dp),
        drawerShape = rightDrawerShape
    ) {
        Spacer(Modifier.height(16.dp))
        NavigationDrawerItem(
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_profile),
                    contentDescription = "My Profile",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            },
            label = {
                Text(
                    text = "My Profile",
                    style = TextStyle(
                        fontSize = 25.sp,
                        fontFamily = com.example.physioappvii.screens.KulimPark,
                        fontWeight = FontWeight.Light,
                        color = Color.White
                    )
                )
            },
            selected = false,
            onClick = onClose,
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
        Spacer(Modifier.height(16.dp))
        NavigationDrawerItem(
            icon  = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_doctor_icon),
                    contentDescription = "Doctor",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            },
            label = {
                Text(
                    text = "My Doctor",
                    style = TextStyle(
                        fontSize = 25.sp,
                        fontFamily = com.example.physioappvii.screens.KulimPark,
                        fontWeight = FontWeight.Light,
                        color = Color.White
                    )
                )
            },
            selected = false,
            onClick = {
                onClose()
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
        Spacer(Modifier.height(8.dp))
        NavigationDrawerItem(
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_logout_icon),
                    contentDescription = "Logout",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            },
            label = {
                Text(
                    text = "Logout",
                    style = TextStyle(
                        fontSize = 25.sp,
                        fontFamily = com.example.physioappvii.screens.KulimPark,
                        fontWeight = FontWeight.Light,
                        color = Color.White
                    )
                )
            },
            selected = false,
            onClick = {
                onClose()
                onLogout()
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
    }
}

@Composable
fun JoinConsultationDialog(
    onDismiss: () -> Unit,
    onGroupCodeEntered: (String) -> Unit
) {
    var groupCode by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Join Consultation", fontFamily = com.example.physioappvii.screens.KulimPark, fontWeight = FontWeight.SemiBold)
        },
        text = {
            Column {
                Text(
                    "Please enter the Group Code provided by your Doctor.",
                    fontFamily = com.example.physioappvii.screens.KulimPark,
                    fontWeight = FontWeight.Light
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = groupCode,
                    onValueChange = { groupCode = it },
                    label = { Text("Group Code", fontFamily = com.example.physioappvii.screens.KulimPark) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onGroupCodeEntered(groupCode) },
                enabled = groupCode.length == 7
            ) {
                Text("Join")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancel") }
        },
        shape = RoundedCornerShape(12.dp)
    )
}

// -----------------------------------------------------------------------------
// Utility
// -----------------------------------------------------------------------------
fun getDeviceIdPatient(context: Context): String {
    return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
}