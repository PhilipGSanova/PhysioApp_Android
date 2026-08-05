package com.example.physioappvii.screens

import android.util.Log
import android.widget.Toast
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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.physioappvii.models.DoctorAssessmentViewModel
import com.example.physioappvii.network.RetrofitInstance.apiService
import kotlinx.coroutines.launch
import com.example.physioappvii.R
import com.example.physioappvii.utils.TokenManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InitialDoctorAssessmentScreen1(
    modifier: Modifier = Modifier,
    doctorViewModel: DoctorAssessmentViewModel,
    onBack: () -> Unit,
    onSubmit: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val apiService = apiService
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    fun showToast(msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }
    LaunchedEffect(Unit) {
        Log.d("DEBUG_USERID", "Screen3 userId = ${doctorViewModel.userId}")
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
        },
        content = { innerPadding ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Please enter Your Details",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(32.dp))

                // First Name
                OutlinedTextField(
                    value = doctorViewModel.firstName,
                    onValueChange = { doctorViewModel.firstName = it },
                    placeholder = { Text("First Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Last Name
                OutlinedTextField(
                    value = doctorViewModel.lastName,
                    onValueChange = { doctorViewModel.lastName = it },
                    placeholder = { Text("Last Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(32.dp))

                // Mobile Number
                OutlinedTextField(
                    value = doctorViewModel.mobile,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 10) {
                            doctorViewModel.mobile = input
                        }
                    },
                    placeholder = { Text("Mobile Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(32.dp))

                // Sex selection
                Text(
                    "Sex",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Sex.entries.forEach { option ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            RadioButton(
                                selected = doctorViewModel.sex == option.name,
                                onClick = { doctorViewModel.sex = option.name }
                            )
                            Text(option.name)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Qualification
                OutlinedTextField(
                    value = doctorViewModel.qualification,
                    onValueChange = { doctorViewModel.qualification = it },
                    placeholder = { Text("Qualification") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(32.dp))

                // Specialization
                OutlinedTextField(
                    value = doctorViewModel.specialization,
                    onValueChange = { doctorViewModel.specialization = it },
                    placeholder = { Text("Specialization") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(32.dp))

                // Next Page Button
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                val token = tokenManager.getToken()
                                val userType = tokenManager.getUserType()

                                Log.d(
                                    "AUTH_DEBUG",
                                    "Token = $token"
                                )

                                Log.d(
                                    "AUTH_DEBUG",
                                    "User Type = $userType"
                                )

                                if (token.isNullOrEmpty() || userType != "doctor") {
                                    showToast("User not authenticated.")
                                    return@launch
                                }
                                val doctor = com.example.physioappvii.models.Doctor(
                                    userId = doctorViewModel.userId,
                                    firstName = doctorViewModel.firstName,
                                    lastName = doctorViewModel.lastName,
                                    mobile = doctorViewModel.mobile,
                                    sex = doctorViewModel.sex,
                                    qualification = doctorViewModel.qualification,
                                    specialization = doctorViewModel.specialization
                                )
                                val response = apiService.addDoctor(
                                    "Bearer $token",
                                    doctor
                                )
                                if (response.isSuccessful) {
                                    showToast("Doctor details saved successfully")
                                    onSubmit()
                                } else {
                                    showToast("Error: ${response.code()}")
                                }
                            } catch (e: Exception) {
                                showToast("Exception: ${e.message}")
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A0F59)),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = "Submit",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    )
}