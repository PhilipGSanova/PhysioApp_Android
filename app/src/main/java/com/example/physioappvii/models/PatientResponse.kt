package com.example.physioappvii.models

data class PatientResponse(
    val userId: String,
    val firstName: String,
    val lastName: String,
    val dob: String,
    val mobile: String,
    val sex: String,
    val doctorId: String,
    val gripStrength: String,
    val dominantHand: String,
    val pinchStrength: String,
    val provisionalDiagnosis: String,
    val fuglMeyer: String
) {
    fun toPatient(): Patient {
        return Patient(
            userId = this.userId,
            doctorId = this.doctorId,
            firstName = this.firstName,
            lastName = this.lastName,
            dob = this.dob,
            sex = this.sex,
            mobile = this.mobile,
            dominantHand = this.dominantHand,
            gripStrength = this.gripStrength,
            pinchStrength = this.pinchStrength,
            provisionalDiagnosis = this.provisionalDiagnosis,
            fuglMeyer = this.fuglMeyer
        )
    }
}