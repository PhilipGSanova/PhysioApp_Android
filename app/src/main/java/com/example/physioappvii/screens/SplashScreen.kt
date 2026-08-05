package com.example.physioappvii.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.physioappvii.R

val Inter = FontFamily(Font(R.font.inter))
val Jaques_Francois = FontFamily(Font(R.font.jaques_francois))

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    onGetStarted: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.college_logo),
            contentDescription = "College Logo",
            modifier = Modifier.size(299.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Welcome!",
            fontSize = 40.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Physio App",
            fontSize = 30.sp,
            fontFamily = Jaques_Francois,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { onGetStarted() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A0F59)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .width(316.dp)
                .height(81.dp)
                .semantics(mergeDescendants = true) { contentDescription = "get_started_button" }
        ) {
            Text(
                text = "Get Started",
                color = Color.White,
                fontSize = 30.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.Bold
            )
        }
    }
}