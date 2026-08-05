package com.example.physioappvii.models

import com.google.gson.annotations.SerializedName

data class AssignedExerciseResponse(
    @SerializedName("_id")
    val id: String,
    val exerciseCode: String,
    val targetReps: Int,
    val targetSets: Int,
    val endDate: String?,
    val periodDays: Int,
    val status: String,
    val dailySets: Int,
    val daysCompleted: Int
)