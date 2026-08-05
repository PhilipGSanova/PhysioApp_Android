package com.example.physioappvii.models

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class DoctorAssessmentViewModel : ViewModel() {
    var userId by mutableStateOf("")
    var firstName by mutableStateOf("")
    var lastName by mutableStateOf("")
    var mobile by mutableStateOf("")
    var sex by mutableStateOf("")
    var qualification by mutableStateOf("")
    var specialization by mutableStateOf("")
}