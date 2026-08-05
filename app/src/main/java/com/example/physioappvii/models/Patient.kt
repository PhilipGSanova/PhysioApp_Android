package com.example.physioappvii.models

data class Patient(
    val userId: String,
    val doctorId: String?,
    val firstName: String,
    val lastName: String,
    val dob: String?,
    val mobile: String,
    val sex: String,
    val dominantHand: String,
    val provisionalDiagnosis: String,
    val gripStrength: String,
    val pinchStrength: String,
    val fuglMeyer: String
)