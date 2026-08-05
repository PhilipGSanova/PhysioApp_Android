package com.example.physioappvii.models

import android.util.Log


fun AssignedExerciseResponse.toExercise(): Exercise {

    Log.d("MAPPING", "Mapping exercise: $this")

    return Exercise(
        id = id,
        patientId = "",
        doctorId = "",
        hand = null,
        exerciseCode = exerciseCode,
        targetReps = targetReps,
        targetSets = targetSets,
        targetDurationSeconds = 0,
        targetHoldSeconds = 0,
        periodDays = periodDays,
        assignedDate = "",
        endDate = endDate,
        status = status,
        dailySets = dailySets,
        daysCompleted = daysCompleted,
        startDate = null
    )
}