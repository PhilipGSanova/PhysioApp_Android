package com.example.physioappvii.models

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue

class PatientAssessmentViewModel : ViewModel() {
    var userId by mutableStateOf("")
    var firstName by mutableStateOf("")
    var lastName by mutableStateOf("")
    var dob by mutableStateOf("")
    var mobile by mutableStateOf("")
    var sex by mutableStateOf("")
    var dominantHand by mutableStateOf("")
    var provisionalDiagnosis by mutableStateOf("")
    var gripStrength by mutableStateOf("")
    var pinchStrength by mutableStateOf("")
    var fuglMeyer by mutableStateOf("")
}