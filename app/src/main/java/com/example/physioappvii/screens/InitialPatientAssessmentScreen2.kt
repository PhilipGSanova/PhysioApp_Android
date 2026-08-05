package com.example.physioappvii.screens

import android.util.Log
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.physioappvii.models.PatientAssessmentViewModel
import com.example.physioappvii.R
import com.example.physioappvii.models.DateOfBirthField

enum class Sex { Male, Female, Other }
enum class DominantHand { Left, Right }

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun InitialPatientAssessmentScreen2(
    modifier: Modifier = Modifier,
    patientViewModel: PatientAssessmentViewModel,
    onBack: () -> Unit,
    onNextPage: () -> Unit
) {
    LaunchedEffect(Unit) {
        Log.d("DEBUG_USERID", "Screen2 userId = ${patientViewModel.userId}")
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
                text = "Initial Assessment Test",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(32.dp))

            // First Name
            OutlinedTextField(
                value = patientViewModel.firstName,
                onValueChange = { patientViewModel.firstName = it },
                placeholder = { Text("First Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Last Name
            OutlinedTextField(
                value = patientViewModel.lastName,
                onValueChange = { patientViewModel.lastName = it },
                placeholder = { Text("Last Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(32.dp))

            // Mobile Number
            OutlinedTextField(
                value = patientViewModel.mobile,
                onValueChange = { input ->
                    if (input.all { it.isDigit() } && input.length <= 10) {
                        patientViewModel.mobile = input
                    }
                },
                placeholder = { Text("Mobile Number") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(32.dp))

            // Date of Birth
            DateOfBirthField(
                dob = patientViewModel.dob,
                onDobChange = {
                    patientViewModel.dob = it
                }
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
                            selected = patientViewModel.sex == option.name,
                            onClick = { patientViewModel.sex = option.name }
                        )
                        Text(option.name)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dominant Hand selection
            Text(
                "Dominant Hand",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                DominantHand.entries.forEach { option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        RadioButton(
                            selected = patientViewModel.dominantHand == option.name,
                            onClick = { patientViewModel.dominantHand = option.name }
                        )
                        Text(option.name)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Next Page Button
            Button(
                onClick = onNextPage,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A0F59)),
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Next Page",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}