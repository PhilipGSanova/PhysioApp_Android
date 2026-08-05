package com.example.physioappvii.models

import com.google.gson.annotations.SerializedName

data class Exercise(
    // Keep ID non-nullable in the domain model, but ensure mapping handles null gracefully
    val id: String,
    val patientId: String,
    val doctorId: String,
    val hand: String?,
    val exerciseCode: String,
    val targetReps: Int,
    val targetSets: Int,
    val targetDurationSeconds: Int? = 0,
    val targetHoldSeconds: Int,
    val periodDays: Int,
    val assignedDate: String? = "",
    val endDate: String? = "",
    val status: String? = "Unknown",
    val dailySets: Int,
    val daysCompleted: Int,
    val startDate: String?
)

data class UpdateProgressRequest(
    val dailySets: Int,
    val daysCompleted: Int
)

data class ExerciseResponse(
    // FIX HERE: Make ID nullable in the DTO to match the incoming JSON structure
    @SerializedName("_id") val id: String?,
    val patientId: String,
    val doctorId: String,
    val exerciseCode: String,
    @SerializedName("hand") val hand: String?,
    val targetReps: Int,
    val targetSets: Int,
    val targetDurationSeconds: Int,
    val targetHoldSeconds: Int,
    val periodDays: Int,
    val dailySets: Int,
    val daysCompleted: Int,
    val startDate: String?,
    val endDate: String?,
    val status: String
)

fun ExerciseResponse.toExercise(): Exercise {
    return Exercise(
        // FIX HERE: Handle the nullable ID from the DTO. Use a safe fallback or throw a specific error.
        id = this.id ?: throw IllegalStateException("Exercise ID is required but was null in API response."),
        patientId = this.patientId,
        doctorId = this.doctorId,
        exerciseCode = this.exerciseCode,
        hand = this.hand ?: "unknown",
        targetReps = this.targetReps,
        targetSets = this.targetSets,
        targetDurationSeconds = this.targetDurationSeconds,
        targetHoldSeconds = this.targetHoldSeconds,
        periodDays = this.periodDays,
        dailySets = this.dailySets,
        daysCompleted = this.daysCompleted,
        startDate = this.startDate,
        endDate = this.endDate,
        status = this.status
    )
}