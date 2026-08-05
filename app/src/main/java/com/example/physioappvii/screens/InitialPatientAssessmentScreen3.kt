package com.example.physioappvii.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.example.physioappvii.models.PatientAssessmentViewModel
import com.example.physioappvii.network.RetrofitInstance.apiService
import com.example.physioappvii.utils.TokenManager
import kotlinx.coroutines.launch
import com.example.physioappvii.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InitialPatientAssessmentScreen3(
    modifier: Modifier = Modifier,
    patientViewModel: PatientAssessmentViewModel,
    onSubmit: () -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val apiService = apiService
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    fun showToast(msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }
    LaunchedEffect(Unit) {
        Log.d("DEBUG_USERID", "Screen3 userId = ${patientViewModel.userId}")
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
                    text = "Initial Assessment Test",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(32.dp))

                // Provisional Diagnosis
                OutlinedTextField(
                    value = patientViewModel.provisionalDiagnosis,
                    onValueChange = { patientViewModel.provisionalDiagnosis = it },
                    placeholder = { Text("Provisional Diagnosis") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Grip Strength
                OutlinedTextField(
                    value = patientViewModel.gripStrength,
                    onValueChange = { patientViewModel.gripStrength = it },
                    placeholder = { Text("Grip Strength") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Pinch Strength
                OutlinedTextField(
                    value = patientViewModel.pinchStrength,
                    onValueChange = { patientViewModel.pinchStrength = it },
                    placeholder = { Text("Pinch Strength") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Fugl-Meyer Assessment
                OutlinedTextField(
                    value = patientViewModel.fuglMeyer,
                    onValueChange = { patientViewModel.fuglMeyer = it },
                    placeholder = { Text("Fugl-Meyer Assessment") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Submit Button
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                val token = tokenManager.getToken()
                                val userType = tokenManager.getUserType()

                                if (token.isNullOrEmpty() || userType != "patient") {
                                    showToast("User not authenticated.")
                                    return@launch
                                }
                                Log.d("DEBUG_USERID", "Submitting patient with userId = ${patientViewModel.userId}")
                                val patient = com.example.physioappvii.models.Patient(
                                    userId = patientViewModel.userId,
                                    doctorId = "",
                                    firstName = patientViewModel.firstName,
                                    lastName = patientViewModel.lastName,
                                    dob = patientViewModel.dob,
                                    mobile = patientViewModel.mobile,
                                    sex = patientViewModel.sex,
                                    dominantHand = patientViewModel.dominantHand,
                                    provisionalDiagnosis = patientViewModel.provisionalDiagnosis,
                                    gripStrength = patientViewModel.gripStrength,
                                    pinchStrength = patientViewModel.pinchStrength,
                                    fuglMeyer = patientViewModel.fuglMeyer
                                )
                                Log.d("DEBUG_USERID", "userId = ${patientViewModel.userId}")
                                val response = apiService.addPatient("Bearer $token", patient)
                                if (response.isSuccessful) {
                                    showToast("Patient details saved successfully")
                                    onSubmit()
                                } else {
                                    val errorBody = response.errorBody()?.string()
                                    Log.e("ADD_PATIENT_ERROR", "Code: ${response.code()}, Body: $errorBody")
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
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    )
}