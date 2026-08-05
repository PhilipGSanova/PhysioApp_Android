package com.example.physioappvii.screens

import android.content.Context
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import java.io.IOException
import com.example.physioappvii.R
import com.example.physioappvii.models.LoginRequest
import com.example.physioappvii.network.ApiService
import com.example.physioappvii.utils.TokenManager
import retrofit2.HttpException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignInScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    apiService: ApiService,
    onBack: () -> Unit,
    onSignUpClick: () -> Unit
) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    val tokenManager = remember { TokenManager(context) }

    // Check if already logged in (optional - might want to remove for security)
    LaunchedEffect(Unit) {
        if (tokenManager.isLoggedIn()) {
            val userType = tokenManager.getUserType()
            if (userType != null) {
                when (userType) {
                    "patient" -> navController.navigate("patientdashboard") {
                        popUpTo("signin") { inclusive = true }
                    }
                    "doctor" -> navController.navigate("doctordashboard") {
                        popUpTo("signin") { inclusive = true }
                    }
                    else -> {
                        //
                    }
                }
            }
        }
    }

    fun showToast(msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "Sign In", fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))

            // Email input
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                placeholder = { Text("Enter your email") },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                ),
                modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = "email_input" }
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Password input
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                placeholder = { Text("Enter your password") },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            painter = painterResource(
                                id = if (passwordVisible) R.drawable.ic_eye_open else R.drawable.ic_eye_close
                            ),
                            contentDescription = if (passwordVisible) "Hide password" else "Show password"
                        )
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                ),
                modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = "password_input" }
            )
            Spacer(modifier = Modifier.height(24.dp))

            if (errorMsg.isNotEmpty()) {
                Text(
                    text = errorMsg,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        showToast("Please fill in all fields")
                        return@Button
                    }

                    scope.launch {
                        isLoading = true
                        errorMsg = ""
                        try {

                            val deviceId = getDeviceId(context)
                            val response = apiService.login(
                                LoginRequest(
                                    email = email.trim(),
                                    password = password,
                                    deviceId = deviceId
                                )
                            )

                            if (response.isSuccessful) {
                                val body = response.body()
                                Log.d("LoginDebug", "Response Body: $body")
                                if (body != null && body.token.isNotBlank()) {

                                    val userType = body.userType
                                    if (userType != null) {
                                        tokenManager.saveAuthData(body.token, body.userType)

                                        // Navigate based on user type
                                        when (userType) {
                                            "patient" -> navController.navigate("patientdashboard") {
                                                popUpTo("signin") { inclusive = true }
                                            }
                                            "doctor" -> navController.navigate("doctordashboard") {
                                                popUpTo("signin") { inclusive = true }
                                            }
                                            else -> showToast("Unknown user type: $userType")
                                        }
                                    } else {
                                        showToast("User type not provided by the server")
                                    }

                                } else {
                                    showToast("Invalid response from server")
                                }
                            } else {
                                val errorBody = response.errorBody()?.string()
                                if (errorBody == "Invalid credentials") {
                                    showToast("User email or password is wrong")
                                }
                            }
                        } catch (e: IOException) {
                            showToast("Network error: Please check your internet connection")
                        } catch (e: HttpException) {
                            when (e.code()) {
                                401 -> showToast("Invalid email or password")
                                403 -> showToast("Access denied")
                                500 -> showToast("Server error, please try again later")
                                else -> showToast("Unexpected error: ${e.code()}")
                            }
                        } catch (e: Exception) {
                            showToast("An unexpected error occurred: ${e.message}")
                        } finally {
                            isLoading = false
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1A0F59),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .semantics(mergeDescendants = true) { contentDescription = "login_button" },
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(text = "Sign In", fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Sign up Text
            Row(
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text(text = "Don't have an account? ", color = Color.Black, fontSize = 16.sp)
                Text(
                    text = "Sign up",
                    color = Color(0xFFFF9800),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onSignUpClick() },
                    style = TextStyle(
                        textDecoration = TextDecoration.Underline
                    )
                )
            }
        }
    }
}

// Helper function to get device ID
private fun getDeviceId(context: Context): String {
    return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
}

// Helper function to parse error messages from response
// The return type is changed from String? to String
private fun parseErrorMessage(errorBody: String?): String {
    return errorBody?.takeIf { it.isNotBlank() }?.let {
        // Simple parsing - you might want to adjust based on your API response format
        if (it.contains("message", ignoreCase = true)) {
            try {
                // Assuming JSON format like {"message": "Error description"}
                it.substringAfter("\"message\":\"").substringBefore("\"")
            } catch (e: Exception) {
                it
            }
        } else {
            it
        }
    } ?: "An unknown error occurred" // Provide a default non-null value
}