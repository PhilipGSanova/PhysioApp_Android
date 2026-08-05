package com.example.physioappvii.models

import com.google.gson.annotations.SerializedName

data class ExerciseAssignmentRequest(
    @SerializedName("patientUserId") val patientUserId: String,
    @SerializedName("exerciseCode") val exerciseCode: String,
    @SerializedName("targetReps") val targetReps: Int,
    @SerializedName("targetSets") val targetSets: Int,
    @SerializedName("targetDurationSeconds") val targetDurationSeconds: Int,
    @SerializedName("targetHoldSeconds") val targetHoldSeconds: Int,
    @SerializedName("periodDays") val periodDays: Int,
    @SerializedName("hand") val hand: String // Must match backend field name
)

data class ExerciseAssignmentResponse(
    @SerializedName("msg") val msg: String,
    @SerializedName("exercise") val exercise: AssignedExerciseSummary
)

data class AssignedExerciseSummary(
    @SerializedName("id") val id: String,
    @SerializedName("exerciseCode") val exerciseCode: String,
    @SerializedName("targetReps") val targetReps: Int,
    @SerializedName("targetSets") val targetSets: Int,
    @SerializedName("targetDurationSeconds") val targetDurationSeconds: Int,
    @SerializedName("targetHoldSeconds") val targetHoldSeconds: Int,
    @SerializedName("periodDays") val periodDays: Int,
    @SerializedName("hand") val hand: String?,
    @SerializedName("endDate") val endDate: String
)