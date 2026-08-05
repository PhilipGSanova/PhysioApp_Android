package com.example.physioappvii.models

import com.example.physioappvii.R

data class ExerciseInfo(
    val name: String,
    val description: String,
    val benefits: String,
    val videoResourceId: Int,
    val exerciseCode: String
)

val allExercises = listOf(
    ExerciseInfo(
        name = "Wrist Flexion",
        description = "Sit comfortably in a chair with your affected arm supported. Rest your forearm on a table or your lap, palm facing upwards. Keep your wrist and fingers relaxed. Slowly bend your wrist forward (flex your wrist) by bringing the palm closer to the inner side of your forearm. Move as far as comfortable without pain or strain. Slowly return your wrist to a neutral position (straight).",
        benefits = "Improves wrist mobility, Prevents stiffness and contractures, Stimulates muscle activation, supports functional recovery, enhances circulation",
        videoResourceId = R.raw.vido,
        exerciseCode = "WRIST_FLEXION"
    ),
    ExerciseInfo(
        name = "Wrist Extension",
        description = "Sit comfortably with your affected arm supported. Rest your forearm on a table or your lap, with your palm facing downwards or neutral (thumb pointing upward). Keep your wrist and fingers relaxed. Slowly lift your hand upward by bending your wrist backward (extend your wrist). Move as far as comfortable without pain or strain. Slowly return your wrist to a neutral position (straight).",
        benefits = "Improves wrist mobility, Prevents stiffness and contractures, Stimulates muscle activation, supports functional recovery, enhances circulation",
        videoResourceId = R.raw.vido,
        exerciseCode = "WRIST_EXTENSION"
    ),
    ExerciseInfo(
        name = "Thumb Opposition",
        description = "Sit comfortably with your affected hand resting on a table or your lap. Keep your palm facing upwards or neutral, fingers relaxed and slightly apart. Slowly move your thumb across the palm to touch the tip of each finger, starting with the index finger. Then, slowly return your thumb to the starting position. Repeat this movement sequentially with the middle finger, ring finger, and little finger. After touching all fingers, rest briefly and repeat the entire sequence smoothly.",
        benefits = "Improves thumb mobility and coordination, strengthens the muscles needed for thumb opposition, essential for gripping and manipulating objects, Enhances fine motor skills and hand dexterity, Prevents thumb stiffness and contractures, Supports functional tasks such as writing, buttoning, and holding utensils",
        videoResourceId = R.raw.thumb_opposition,
        exerciseCode = "THUMB_OPPOSITION"
    ),
    ExerciseInfo(
        name = "Finger Flexion and Extension",
        description = "Sit comfortably with your affected hand supported on a table or your lap. Keep your palm facing upwards or neutral, fingers relaxed and extended (straight). Slowly bend all your fingers inward, curling them gently toward your palm (finger flexion). Then, slowly straighten your fingers back out, extending them fully away from your palm (finger extension).",
        benefits = "Improves finger joint mobility and flexibility, Prevents stiffness and contractures in the fingers, Activates and strengthens finger muscles",
        videoResourceId = R.raw.finger_flexion_extension,
        exerciseCode = "FINGER_FLEXION_AND_EXTENSION"
    ),
    ExerciseInfo(
        name = "Finger Spread",
        description = "Sit comfortably with your affected hand resting on a table or your lap. Keep your palm facing down or neutral with fingers naturally close together and relaxed. Slowly spread your fingers apart as far as comfortably possible, moving them away from each other. Then, slowly bring your fingers back together, returning them to a relaxed, natural position.",
        benefits = "Improves finger abduction and adduction(side-to-side movement), Enhances coordination and dexterity, Prevents finger stiffness and contractures, Stimulates intrinsic hand muscles supporting fine motor skills. Promotes better hand function for daily tasks like typing, playing instruments or buttoning clothes",
        videoResourceId = R.raw.finger_spread,
        exerciseCode = "FINGER_SPREAD"
    ),
    ExerciseInfo(
        name = "Fist Clench",
        description = """
            Slowly make a tight fist, wrapping your fingers fully around your thumb.
            Hold the contraction, then release and relax.
        """.trimIndent(),
        benefits = "",
        videoResourceId = R.raw.fist_clench,
        exerciseCode = "CLOSED_FIST"
    )
)
