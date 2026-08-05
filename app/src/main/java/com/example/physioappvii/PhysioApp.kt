package com.example.physioappvii

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.physioappvii.network.RetrofitInstance.apiService
import com.example.physioappvii.screens.*
import com.example.physioappvii.utils.TokenManager
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.physioappvii.models.PatientAssessmentViewModel
import com.example.physioappvii.models.DoctorAssessmentViewModel
import okhttp3.internal.http2.Settings

object AppRoutes {
    const val DOCTOR_PROFILE = "doctorprofile"
    const val PATIENT_LIST = "patientlist"
    const val ASSIGNEDEXERCISE_DETAILS = "assignedexercisedetails/{assignmentId}/{exerciseCode}"
}
@Composable
fun PhysioApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val tokenManager = remember {
        TokenManager(context)
    }
    val token = remember {
        tokenManager.getToken()
    }
    val userType = remember {
        tokenManager.getUserType()
    }

    val startDestination = remember(token, userType) {
        if (!token.isNullOrEmpty() && !userType.isNullOrEmpty()) {
            when (userType) {
                "patient" -> "patientdashboard"
                "doctor" -> "doctordashboard"
                else -> "splash"
            }
        } else {
            "splash"
        }
    }

    val patientViewModel: PatientAssessmentViewModel = viewModel()
    val doctorViewModel: DoctorAssessmentViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        // Splash Screen
        composable("splash") {
            SplashScreen(
                onGetStarted = {
                    navController.navigate("signin")
                }
            )
        }

        // Sign in Screen
        composable("signin") {
            SignInScreen(
                navController = navController,
                apiService = apiService,
                onBack = {
                    navController.popBackStack()
                },
                onSignUpClick = {
                    navController.navigate("signupas")
                }
            )
        }

        // Sign up as Screen
        composable("signupas") {
            SignUpAsScreen(
                onDoctorClick = { navController.navigate("doctorsignupscreen") },
                onPatientClick = { navController.navigate("patientsignupscreen") },
                onBack = { navController.popBackStack() },
                onSignInClick = { navController.navigate("signin") }
            )
        }

        // Patient Sign Up Screen
        composable("patientsignupscreen") {
            PatientSignUpScreen(
                navController = navController,
                apiService = apiService,
                onBack  = { navController.navigate("signin") },
                onSignInClick = { navController.navigate("signin") },
                patientViewModel = patientViewModel
            )
        }

        // Doctor Sign Up Screen
        composable("doctorsignupscreen") {
            DoctorSignUpScreen(
                apiService = apiService,
                navController = navController,
                onBack = { navController.popBackStack() },
                onSignInClick = { navController.navigate("signin") },
                doctorViewModel = doctorViewModel
            )
        }

        // InitialPatientAssessmentScreen1
        composable("initialpatientassessmentscreen1") {
            InitialPatientAssessmentScreen1(
                patientViewModel = patientViewModel,
                onProceed = { navController.navigate("initialpatientassessmentscreen2") }
            )
        }

        // InitialPatientAssessmentScreen2
        composable("initialpatientassessmentscreen2") {
            InitialPatientAssessmentScreen2(
                patientViewModel = patientViewModel,
                onNextPage = { navController.navigate("initialpatientassessmentscreen3") },
                onBack = { navController.popBackStack() }
            )
        }

        // InitialPatientAssessmentScreen3
        composable("initialpatientassessmentscreen3") {
            InitialPatientAssessmentScreen3(
                patientViewModel = patientViewModel,
                onSubmit = {
                    navController.navigate("signin") {
                        popUpTo("patientsignupscreen") { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // InitialDoctorAssessmentScreen1
        composable("initialdoctorassessmentscreen1") {
            InitialDoctorAssessmentScreen1(
                doctorViewModel = doctorViewModel,
                onSubmit = {
                    navController.navigate("signin") {
                        popUpTo("doctorsignupscreen") { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable("patientdashboard") {
            PatientDashboard(
                apiService = apiService,
                navController = navController,
                onLogout = {
                    tokenManager.clearAuthData()
                    navController.navigate("splash") {
                        popUpTo("patientdashboard") { inclusive = true }
                    }
                }
            )
        }

        composable("doctordashboard") {
            DoctorDashboard(
                apiService = apiService,
                navController = navController,
                onLogout = {
                    tokenManager.clearAuthData()
                    navController.navigate("splash") {
                        popUpTo("doctordashboard") { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "exercisedetails/{exerciseCode}",
            arguments = listOf(navArgument("exerciseCode") { type = NavType.StringType })
        ) { backStackEntry ->
            val exerciseCode = backStackEntry.arguments?.getString("exerciseCode") ?: ""
            val patientUserId = backStackEntry.arguments?.getString("patientUserId") ?: ""
            ExerciseDetailScreen(navController = navController, exerciseCode = exerciseCode)
        }

        composable("patientlist") {
            PatientListScreen(
                navController = navController,
                apiService = apiService
            )
        }

        composable(
            route = "patient_details/{patientId}",
            arguments = listOf(navArgument("patientId") { type = NavType.StringType })
        ) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getString("patientId")
            PatientDetailsScreen(
                navController = navController,
                apiService = apiService,
                patientId = patientId // Pass the extracted ID to the screen
            )
        }

        composable(
            // Define the route with a placeholder for the patientId argument
            route = "exercise_selection_screen/{patientId}",
            arguments = listOf(navArgument("patientId") { type = NavType.StringType })
        ) { backStackEntry ->
            // Retrieve the patientId from the back stack
            val patientId = backStackEntry.arguments?.getString("patientId") ?: ""

            // Call your screen, passing the patientId to it
            ExerciseSelectionScreen(
                navController = navController,
                patientUserId = patientId
            )
        }

        composable(
            // Define a route that accepts both patientId and exerciseCode as arguments
            route = "prescription_form_screen/{patientId}/{exerciseCode}",
            arguments = listOf(
                navArgument("patientId") { type = NavType.StringType },
                navArgument("exerciseCode") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            // Retrieve both arguments from the backStackEntry
            val patientId = backStackEntry.arguments?.getString("patientId") ?: ""
            val exerciseCode = backStackEntry.arguments?.getString("exerciseCode") ?: ""

            // Pass the retrieved arguments to your screen
            PrescriptionFormScreen(
                navController = navController,
                patientUserId = patientId,
                exerciseCode = exerciseCode
            )
        }

        composable(
            route = AppRoutes.ASSIGNEDEXERCISE_DETAILS,
            arguments = listOf(
                navArgument("assignmentId") { type = NavType.StringType },
                navArgument("exerciseCode") { type = NavType.StringType },
            )
        ) { backStackEntry ->
            val exerciseCode = backStackEntry.arguments?.getString("exerciseCode") ?: ""
            val assignmentId = backStackEntry.arguments?.getString("assignmentId") ?: ""
            AssignedExerciseDetailScreen(navController = navController, exerciseCode = exerciseCode, assignmentId = assignmentId)
        }

        composable("closed_fist_exercise/{assignmentId}") { backStackEntry ->
            val assignmentId = backStackEntry.arguments?.getString("assignmentId") ?: ""
            ClosedFistExerciseScreen(
                assignmentId = assignmentId,
                apiService = apiService,
                onExerciseComplete = {
                    // Use navController to pop back to the previous screen
                    navController.popBackStack()
                }
            )
        }

        composable("finger_flexion_extension_exercise/{assignmentId}") { backStackEntry ->
            val assignmentId = backStackEntry.arguments?.getString("assignmentId") ?: ""
            FingerFlexionExtensionExerciseScreen(
                assignmentId = assignmentId,
                apiService = apiService,
                onExerciseComplete = {
                    // Use navController to pop back to the previous screen
                    navController.popBackStack()
                }
            )
        }

        composable("finger_spread_exercise/{assignmentId}") { backStackEntry ->
            val assignmentId = backStackEntry.arguments?.getString("assignmentId") ?: ""
            FingerSpreadExerciseScreen(
                assignmentId = assignmentId,
                apiService = apiService,
                onExerciseComplete = {
                    // Use navController to pop back to the previous screen
                    navController.popBackStack()
                }
            )
        }


    }
}

fun getDeviceId(context: Context): String {
    return android.provider.Settings.Secure.getString(context.contentResolver, android.provider.Settings.Secure.ANDROID_ID)
}