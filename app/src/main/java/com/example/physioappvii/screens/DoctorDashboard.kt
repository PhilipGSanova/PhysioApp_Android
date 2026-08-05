package com.example.physioappvii.screens

import android.content.Context
import android.provider.Settings
import android.util.Log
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.physioappvii.AppRoutes
import com.example.physioappvii.network.ApiService
import com.example.physioappvii.utils.TokenManager
import kotlinx.coroutines.launch
import com.example.physioappvii.R
import com.example.physioappvii.models.ExerciseInfo
import com.example.physioappvii.models.allExercises
@Composable
fun DoctorRightSideDrawer(
    drawerState: DrawerState,
    drawerContent: @Composable () -> Unit,
    content: @Composable () -> Unit,
    drawerWidth: Dp = 280.dp
) {
    val coroutineScope = rememberCoroutineScope()

    val animatedOffset by animateFloatAsState(
        targetValue = if (drawerState.isClosed) drawerWidth.value else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow), label = "animatedOffset"
    )

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Main content
        Box(modifier = Modifier.fillMaxSize()) {
            content()
        }

        // Scrim
        if (drawerState.isOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable { coroutineScope.launch { drawerState.close() } }
            )
        }

        // Drawer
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

object Routes {
    fun exerciseDetails(exerciseCode: String) = "exercisedetails/$exerciseCode"
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun DoctorDashboard(
    apiService: ApiService,
    onLogout: () -> Unit,
    navController: NavController
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    var firstName by remember { mutableStateOf("") }
    var doctorId by remember { mutableStateOf<String?>(null) } // 1. ADD STATE FOR DOCTOR ID
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val leftDrawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val rightDrawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    LaunchedEffect(Unit) {
        scope.launch {
            val token = tokenManager.getToken()
            Log.d("TOKEN_CHECK", "Token retrieved: $token")
            if (token != null) {
                try {
                    val deviceId = getDeviceIdDoctor(context)
                    println("DEBUG: DeviceId being sent: $deviceId")
                    val response = apiService.getDoctorByDeviceId("Bearer $token", deviceId)
                    Log.d("API_CALL", "Response code: ${response.code()}")
                    if (response.isSuccessful) {
                        response.body()?.let { doctor ->
                            firstName = doctor.firstName
                            doctorId = doctor.doctorId // 2. SAVE DOCTOR ID
                            Log.d("DEBUG_NAME","DEBUG: Doctor object received ${doctor.firstName}")
                        } ?: run {
                            Log.e("DEBUG_RESPONSE BODY","DEBUG: Response body is null.")
                        }
                    } else {
                        Log.e("API_CALL", "Error: ${response.errorBody()?.string()}")
                        val errorBody = response.errorBody()?.string()
                        println("DEBUG: API error. Code: ${response.code()}, Message: $errorBody")

                        if (response.code() == 401) {
                            tokenManager.clearAuthData()
                            onLogout()
                        }
                    }
                } catch (e: Exception) {
                    println("DEBUG: Exception occured: ${e.message}")
                    e.printStackTrace()
                } finally {
                    isLoading = false
                }
            } else {
                isLoading = false
                onLogout()
            }
        }
    }

    // Use ModalNavigationDrawer for the left drawer
    ModalNavigationDrawer(
        drawerState = leftDrawerState,
        drawerContent = {
            DoctorLeftDrawerContent(
                onClose = { scope.launch { leftDrawerState.close() } },
                navController = navController
            )
        }
    ) {
        // Use the custom RightSideDrawer for the right drawer
        com.example.physioappvii.screens.DoctorRightSideDrawer(
            drawerState = rightDrawerState,
            drawerContent = {
                DoctorRightDrawerContent(
                    onClose = { scope.launch { rightDrawerState.close() } },
                    onLogout = onLogout,
                    navController = navController
                )
            },
            // The main content of the screen goes here
            content = {
                DoctorMainContent(
                    firstName = firstName,
                    doctorId = doctorId, // 3. PASS DOCTOR ID
                    isLoading = isLoading,
                    onLeftDrawerOpen = { scope.launch { leftDrawerState.open() } },
                    onRightDrawerOpen = { scope.launch { rightDrawerState.open() } },
                    navController = navController,
                    onLogout = onLogout
                )
            }
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun DoctorLeftDrawerContent(
    onClose: () -> Unit,
    navController: NavController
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
                        fontFamily = KulimPark,
                        fontWeight = FontWeight.Light,
                        color = Color.White
                    )
                )
            },
            selected = false,
            onClick = {
                onClose()
                navController.navigate("doctordashboard") {
                    popUpTo("doctordashboard") { inclusive = true }
                }
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
        Spacer(Modifier.height(8.dp))
        NavigationDrawerItem(
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_list_icon),
                    contentDescription = "List Icon",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            },
            label = {
                Text(
                    text = "Patient List",
                    style = TextStyle(
                        fontSize = 25.sp,
                        fontFamily = KulimPark,
                        fontWeight = FontWeight.Light,
                        color = Color.White
                    )
                )
            },
            selected = false,
            onClick = {
                onClose()
                navController.navigate(AppRoutes.PATIENT_LIST)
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
                        fontFamily = KulimPark,
                        fontWeight = FontWeight.Light,
                        color = Color.White
                    )
                )
            },
            selected = false,
            onClick = {
                onClose()
                // TODO: NAVIGATE TO FEEDBACK FORM SCREEN
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun DoctorRightDrawerContent(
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
                    contentDescription = "Profile Icon",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            },
            label = {
                Text(
                    text = "My Profile",
                    style = TextStyle(
                        fontSize = 25.sp,
                        fontFamily = KulimPark,
                        fontWeight = FontWeight.Light,
                        color = Color.White
                    )
                )
            },
            selected = false,
            onClick = {
                onClose()
                navController.navigate(AppRoutes.DOCTOR_PROFILE)
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
        Spacer(Modifier.height(8.dp))
        NavigationDrawerItem(
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_logout_icon),
                    contentDescription = "Logout Icon",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            },
            label = {
                Text(
                    text = "Logout",
                    style = TextStyle(
                        fontSize = 25.sp,
                        fontFamily = KulimPark,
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
fun DoctorMainContent(
    firstName: String,
    doctorId: String?, // 4. RECEIVE DOCTOR ID
    isLoading: Boolean,
    onLeftDrawerOpen: () -> Unit,
    onRightDrawerOpen: () -> Unit,
    onLogout: () -> Unit,
    navController: NavController
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = { /* Empty top bar */ },
            content = { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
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
                            text = if (isLoading) "Loading..." else "Welcome Back, Dr. $firstName!",
                            fontSize = 20.sp,
                            color = Color.Black,
                            fontFamily = KulimPark,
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

                    // --- NEW: Display Consultation ID ---
                    if (!isLoading) {
                        Column(modifier = Modifier.padding(bottom = 16.dp)) {
                            Text(
                                text = "My Consultation Id:",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.Gray
                            )
                            Text(
                                text = doctorId ?: "N/A", // Display the fetched ID
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF1A0F59)
                            )
                        }
                    }
                    // --- END NEW DISPLAY ---

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Available Exercises",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(bottom = 16.dp).semantics(mergeDescendants = true) { contentDescription = "dashboard_header" }
                        )

                        ExerciseListComponent(navController = navController)

                    }
                }
            }
        )
    }
}

@Composable
fun ExerciseListComponent(navController: NavController) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(allExercises) { exercise ->
            ExerciseCard(
                exercise = exercise,
                onClick = {
                    try {
                        Log.d("NAVIGATION", "Navigating to ${exercise.exerciseCode}")
                        navController.navigate(
                            Routes.exerciseDetails(exercise.exerciseCode)
                        )
                    } catch (e: Exception) {
                        Log.e("NAVIGATION", "Navigation failed", e)
                    }
                }
            )
        }
    }
}

@Composable
fun ExerciseCard(exercise: ExerciseInfo, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A0F59) // Deep Indigo Background
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = exercise.name,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "View Details",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}
fun getDeviceIdDoctor(context: Context): String {
    return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
}