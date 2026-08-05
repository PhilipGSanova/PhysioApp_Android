package com.example.physioappvii.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.physioappvii.models.PatientAssessmentViewModel
import com.example.physioappvii.network.ApiService
import com.example.physioappvii.utils.TokenManager
import kotlinx.coroutines.launch
import com.example.physioappvii.R
import com.example.physioappvii.getDeviceId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientSignUpScreen(
    modifier: Modifier = Modifier,
    apiService: ApiService,
    navController: NavHostController,
    onBack: () -> Unit,
    onSignInClick: () -> Unit,
    patientViewModel: PatientAssessmentViewModel
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tokenManager = remember { TokenManager(context) }

    // Clear fields whenever the screen is opened
    LaunchedEffect(Unit) {
        email = ""
        password = ""
        confirmPassword = ""
        confirmPasswordVisible = false
        isLoading = false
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
            Text(
                text = "Patient Sign Up",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(32.dp))

            // Email input
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("Email") },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Password input
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Password") },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Confirm password input
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                placeholder = { Text("Confirm Password") },
                singleLine = true,
                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                        Icon(
                            painter = painterResource(
                                id = if (confirmPasswordVisible) R.drawable.ic_eye_open else R.drawable.ic_eye_close
                            ),
                            contentDescription = if (confirmPasswordVisible) "Hide password" else "Show password"
                        )
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Sign up button
            Button(
                onClick = {
                    if (password != confirmPassword) {
                        showToast("Passwords do not match")
                        return@Button
                    }

                    isLoading = true
                    scope.launch {
                        try {
                            val checkResponse = apiService.checkEmail(email)

                            val emailExists = if (checkResponse.isSuccessful) {
                                checkResponse.body()?.exists ?: false
                            } else if (checkResponse.code() == 404) {
                                false // DB empty
                            } else {
                                showToast("Error checking email: ${checkResponse.code()}")
                                isLoading = false
                                return@launch
                            }

                            if (emailExists) {
                                showToast("Email already exists")
                                isLoading = false
                                return@launch
                            }

                            // Register user
                            val deviceId = getDeviceId(context)
                            Log.d("DEBUG_DEVICE_ID", "Device ID Sent to Backend = $deviceId")

                            val registerResponse = apiService.registerUser(
                                mapOf(
                                    "email" to email,
                                    "password" to password,
                                    "userType" to "patient",
                                    "deviceId" to deviceId
                                )
                            )

                            if (registerResponse.isSuccessful) {
                                val registerBody = registerResponse.body()

                                // Check if the body and the token are valid before proceeding
                                if (registerBody != null && !registerBody.token.isNullOrBlank()) {
                                    val userId = registerBody.userId
                                    val userType = "patient" // As confirmed by the sign-up flow

                                    // This is the single, correct block to save data and navigate
                                    if (userId != null) {
                                        tokenManager.saveAuthData(registerBody.token, userType)
                                        patientViewModel.userId = userId

                                        Log.d("DEBUG_DEVICE_ID", "Device ID = ${getDeviceId(context)}")
                                        Log.d("DEBUG_USERID", "Signup returned userId = $userId")

                                        showToast("Sign up successful")

                                        navController.navigate("initialpatientassessmentscreen1") {
                                            popUpTo("patientsignupscreen") { inclusive = true }
                                        }
                                    } else {
                                        // Handle the case where the userId is unexpectedly null
                                        showToast("Registration failed: User ID not returned by the server")
                                        isLoading = false
                                    }
                                } else {
                                    // Handle cases where the body or token is missing
                                    showToast("Registration failed: Invalid response from server")
                                    isLoading = false
                                }
                            } else {
                                // This else block remains unchanged for handling non-successful HTTP responses
                                val errorMsg = registerResponse.errorBody()?.string()
                                if (errorMsg?.contains("User already exists") == true) {
                                    showToast("Email already exist")
                                } else {
                                    showToast("Registration failed: $errorMsg")
                                }
                                isLoading = false
                            }

                        } catch (e: Exception) {
                            e.printStackTrace()
                            showToast("Network error: ${e.message}")
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A0F59)),
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    if (isLoading) "Signing Up..." else "Sign Up",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sign in text
            Row {
                Text(text = "Already have an account? ", color = Color.Black, fontSize = 16.sp)
                Text(
                    text = "Sign in",
                    color = Color(0xFFFF9800),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onSignInClick() },
                    style = androidx.compose.ui.text.TextStyle(
                        textDecoration = TextDecoration.Underline
                    )
                )
            }
        }
    }
}