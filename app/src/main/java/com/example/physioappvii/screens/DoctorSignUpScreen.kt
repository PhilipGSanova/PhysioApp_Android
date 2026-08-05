package com.example.physioappvii.screens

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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.physioappvii.models.DoctorAssessmentViewModel
import com.example.physioappvii.network.ApiService
import kotlinx.coroutines.launch
import com.example.physioappvii.R
import com.example.physioappvii.getDeviceId
import com.example.physioappvii.utils.TokenManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorSignUpScreen(
    modifier: Modifier = Modifier,
    apiService: ApiService,
    navController: NavHostController,
    onBack: () -> Unit,
    onSignInClick: () -> Unit,
    doctorViewModel: DoctorAssessmentViewModel
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tokenManager = remember { TokenManager(context) }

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
                text = "Doctor Sign Up",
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
                    unfocusedTextColor = Color.Black,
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
                    unfocusedTextColor = Color.Black,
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
                    unfocusedTextColor = Color.Black,
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Sign up button
            Button(
                onClick = {
                    if (password != confirmPassword) {
                        showToast("Password do not match")
                        return@Button
                    }

                    isLoading = true
                    scope.launch {
                        try {
                            val checkResponse = apiService.checkEmail(email)

                            val emailExists = if (checkResponse.isSuccessful) {
                                checkResponse.body()?.exists ?: false
                            } else if (checkResponse.code() == 404) {
                                false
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

                            val deviceId = getDeviceId(context)

                            val registerResponse = apiService.registerUser(
                                mapOf(
                                    "email" to email,
                                    "password" to password,
                                    "userType" to "doctor",
                                    "deviceId" to deviceId
                                )
                            )

                            if (registerResponse.isSuccessful) {
                                val userId = registerResponse.body()?.userId
                                val body = registerResponse.body()
                                doctorViewModel.userId = userId ?: ""
                                showToast("Sign up successful")
                                isLoading = false

                                if (body != null) {
                                    tokenManager.saveAuthData(
                                        body.token,
                                        body.userType
                                    )
                                }

                                if (userId != null){
                                    doctorViewModel.userId = userId
                                    navController.navigate("initialdoctorassessmentscreen1") {
                                        popUpTo("doctorsignupscreen") { inclusive = true }
                                    }
                                }
                            } else {
                                val errorMsg = registerResponse.errorBody()?.string()
                                if (errorMsg?.contains("User already exists") == true) {
                                    showToast("Email already exist")
                                }
                                showToast("Registration failed: $errorMsg")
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
                    text = "Sign Up",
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
                    style = TextStyle(
                        textDecoration = TextDecoration.Underline
                    )
                )
            }
        }
    }
}