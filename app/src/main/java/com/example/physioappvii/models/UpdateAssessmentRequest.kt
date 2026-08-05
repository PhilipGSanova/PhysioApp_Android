package com.example.physioappvii.models

data class UpdateAssessmentRequest(
    val provisionalDiagnosis: String,
    val gripStrength: String,
    val pinchStrength: String,
    val fuglMeyer: String
)