package com.example.physioappvii.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import com.example.physioappvii.models.PatientAssessmentViewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout

@Composable
fun InitialPatientAssessmentScreen1(
    patientViewModel: PatientAssessmentViewModel,
    modifier: Modifier = Modifier,
    onProceed: () -> Unit
) {

    //Optional - DEBUG ONLY
    LaunchedEffect(Unit) {
        Log.d("DEBUG_USERID", "Screen2 userId = ${patientViewModel.userId}")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome",
            fontSize = 45.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Are you ready to take your Initial Patient Assessment Test?",
            color = Color.Black,
            fontSize = 30.sp,
            modifier = Modifier.width(285.dp)
        )
        Spacer(modifier = Modifier.height(50.dp))
        // Proceed Button
        Button(
            onClick = onProceed, // use callback
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A0F59)),
            shape = RoundedCornerShape(50.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                text = "Proceed",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}