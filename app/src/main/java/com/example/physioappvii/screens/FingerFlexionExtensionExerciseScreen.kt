package com.example.physioappvii.screens

import android.annotation.SuppressLint
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.physioappvii.helpers.HandLandMarkHelper
import com.example.physioappvii.models.UpdateProgressRequest
import com.example.physioappvii.network.ApiService
import com.example.physioappvii.utils.TokenManager
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mediapipe.formats.proto.LandmarkProto
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import kotlin.math.abs

// ------------------ Import necessary data classes and extensions ------------------
import com.example.physioappvii.models.toExercise
import com.example.physioapviip.ui.components.HandOverlay

// ------------------ Data Model (MODIFIED FOR TWO-STAGE REP) ------------------
enum class FlexionState { FLEXION_HOLD, EXTENSION_HOLD }

data class ExerciseProgressFlexion(
    var completedReps: Int = 0,
    var holdStart: Long? = null,
    var progress: Float = 0f,
    var currentHand: String = "left",
    var exerciseState: String = "ready", // ready, in_progress, completed, failed
    var statusMessage: String = "",
    var startTime: Long? = null,
    var totalTime: Int = 0,
    var requiredState: FlexionState = FlexionState.FLEXION_HOLD, // NEW: Tracks current hold requirement
    var handCompleted: MutableMap<String, Boolean> = mutableMapOf("left" to false, "right" to false)
)

// =============================================================
// FLEXION/EXTENSION TRACKING LOGIC
// =============================================================
fun isFistClosedFE(landmarks: List<LandmarkProto.NormalizedLandmark>): Boolean {
    if (landmarks.size < 21) return false

    val fingerTips = listOf(8, 12, 16, 20)
    val middleKnuckles = listOf(6, 10, 14, 18)

    var closedCount = 0
    val thresholdY = 0.04f

    // Check 1: Tips below knuckles (Flexion)
    for (i in fingerTips.indices) {
        val tipY = landmarks.getOrNull(fingerTips[i])?.y ?: continue
        val knuckleY = landmarks.getOrNull(middleKnuckles[i])?.y ?: continue
        if (tipY - knuckleY > thresholdY) {
            closedCount++
        }
    }

    // Check 2: Thumb tucked proximity
    val thumbTipX = landmarks.getOrNull(4)?.x ?: 0f
    val indexBaseX = landmarks.getOrNull(5)?.x ?: 0f
    val thumbTipY = landmarks.getOrNull(4)?.y ?: 0f
    val indexBaseY = landmarks.getOrNull(5)?.y ?: 0f
    val thumbProximity = abs(thumbTipX - indexBaseX) + abs(thumbTipY - indexBaseY)
    val thumbThreshold = 0.15f

    val thumbIsTucked = thumbProximity < thumbThreshold

    return closedCount >= 3 && thumbIsTucked
}

// In FingerFlexionExtensionExerciseScreen.kt

fun isPalmOpen(landmarks: List<LandmarkProto.NormalizedLandmark>): Boolean {
    if (landmarks.size < 21) return false

    val fingerTips = listOf(8, 12, 16, 20)
    val middleKnuckles = listOf(6, 10, 14, 18)
    val spreadThreshold = 0.07f
    val antiFlexionThresholdY = 0.025f // Must be flat or slightly extended

    var antiFlexionCount = 0

    // Check 1: ANTI-FLEXION (Tips are NOT curled significantly below knuckles)
    for (i in fingerTips.indices) {
        val tipY = landmarks.getOrNull(fingerTips[i])?.y ?: continue
        val knuckleY = landmarks.getOrNull(middleKnuckles[i])?.y ?: continue

        // If (tipY - knuckleY) is small (less than 0.025), the finger is flat/open.
        if (tipY - knuckleY < antiFlexionThresholdY) {
            antiFlexionCount++
        }
    }

    // Check 2: HORIZONTAL SPREAD
    var spreadCount = 0
    for (i in 0 until fingerTips.size - 1) {
        val x1 = landmarks.getOrNull(fingerTips[i])?.x ?: continue
        val x2 = landmarks.getOrNull(fingerTips[i + 1])?.x ?: continue
        if (abs(x2 - x1) > spreadThreshold) spreadCount++
    }

    // Check 3: Thumb is NOT tucked (Opposite of fist check)
    val thumbTipX = landmarks.getOrNull(4)?.x ?: 0f
    val indexBaseX = landmarks.getOrNull(5)?.x ?: 0f
    val thumbProximity = abs(thumbTipX - indexBaseX)
    val thumbTuckThreshold = 0.15f

    val thumbIsNotTucked = thumbProximity > 0.05f // Ensure thumb is somewhat away from the index base

    // Require majority of fingers flat AND at least two pairs spread
    return antiFlexionCount >= 3 && spreadCount >= 2 && thumbIsNotTucked
}


fun updateProgressFlexionExtension(
    fistClosed: Boolean,
    palmOpen: Boolean,
    state: ExerciseProgressFlexion,
    holdTime: Int
): ExerciseProgressFlexion {
    val now = System.currentTimeMillis()
    val newState = state.copy()

    val isCorrectState = when (state.requiredState) {
        FlexionState.FLEXION_HOLD -> fistClosed
        FlexionState.EXTENSION_HOLD -> palmOpen
    }

    val instruction = when (state.requiredState) {
        FlexionState.FLEXION_HOLD -> "Make a tight fist and hold (${holdTime}s)."
        FlexionState.EXTENSION_HOLD -> "Open your palm fully and hold (${holdTime}s)."
    }

    if (isCorrectState) {
        if (newState.holdStart == null) newState.holdStart = now
        newState.progress = (now - newState.holdStart!!) / 1000f

        if (newState.progress >= holdTime) {
            // Stage 1/2 complete
            newState.progress = 0f
            newState.holdStart = null

            newState.requiredState = when (state.requiredState) {
                // Flexion hold finished, next is Extension hold
                FlexionState.FLEXION_HOLD -> FlexionState.EXTENSION_HOLD

                // Extension hold finished, 1 Rep complete, next is Flexion hold
                FlexionState.EXTENSION_HOLD -> {
                    newState.completedReps++
                    FlexionState.FLEXION_HOLD
                }
            }
            newState.statusMessage = if (newState.requiredState == FlexionState.FLEXION_HOLD) {
                "✅ Rep ${newState.completedReps} complete! Get ready for the next fist."
            } else {
                "✅ Flexion complete! Now open your hand fully."
            }
        } else {
            newState.statusMessage = instruction.replaceFirst("and hold", "holding...")
        }
    } else {
        // Incorrect state detected (or transition needed)
        newState.holdStart = null
        newState.progress = 0f

        // Provide the current instruction
        newState.statusMessage = instruction
    }
    return newState
}

// ------------------ Main Screen ------------------
@OptIn(ExperimentalPermissionsApi::class)
@SuppressLint("UnsafeOptInUsageError")
@Composable
fun FingerFlexionExtensionExerciseScreen( // <-- NEW SCREEN NAME
    assignmentId: String,
    apiService: ApiService,
    onExerciseComplete: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)
    val tokenManager = remember { TokenManager(context) }
    val coroutineScope = rememberCoroutineScope()
    val backgroundExecutor = remember { Executors.newSingleThreadExecutor() }

    // --- Exercise Parameters ---
    var targetReps by remember { mutableStateOf(0) }
    var holdTime by remember { mutableStateOf(0) } // This is the hold time for ONE stage (e.g., 2s for fist)
    var durationTime by remember { mutableStateOf(0) }
    var handLabel by remember { mutableStateOf("left") }

    // --- DB Update Fields ---
    var targetSets by remember { mutableStateOf(1) }
    var currentDailySets by remember { mutableStateOf(0) }
    var currentDaysCompleted by remember { mutableStateOf(0) }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var updateAttempted by remember { mutableStateOf(false) }

    var progressState by remember {
        mutableStateOf(
            ExerciseProgressFlexion( // <-- Use new progress model
                currentHand = "left",
                statusMessage = "Preparing...",
                exerciseState = "ready"
            )
        )
    }

    var detectedHands by remember { mutableStateOf<List<List<LandmarkProto.NormalizedLandmark>>>(emptyList()) }

    // 🔹 Fetch exercise data & Initialize State
    LaunchedEffect(assignmentId) {
        coroutineScope.launch {
            try {
                isLoading = true
                val token = tokenManager.getToken()

                if (token.isNullOrEmpty()) {
                    errorMessage = "Authentication token missing."
                    return@launch
                }

                val response = apiService.getExerciseById(
                    id = assignmentId,
                    token = "Bearer $token"
                )

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        val details = body.toExercise()

                        targetReps = details.targetReps
                        holdTime = details.targetHoldSeconds // Hold time for each stage
                        durationTime = details.targetDurationSeconds ?: 0

                        targetSets = details.targetSets
                        currentDailySets = details.dailySets
                        currentDaysCompleted = details.daysCompleted

                        handLabel = when {
                            details.hand?.contains("both", ignoreCase = true) == true -> "both"
                            details.hand?.contains("left", ignoreCase = true) == true -> "left"
                            details.hand?.contains("right", ignoreCase = true) == true -> "right"
                            else -> "left"
                        }

                        val initialHand: String
                        val initialHandCompletedMap = mutableMapOf("left" to false, "right" to false)

                        if (handLabel == "both") {
                            initialHand = "left"
                        } else {
                            initialHand = handLabel
                            if (handLabel == "left") {
                                initialHandCompletedMap["right"] = true
                            } else {
                                initialHandCompletedMap["left"] = true
                            }
                        }

                        progressState = progressState.copy(
                            currentHand = initialHand,
                            statusMessage = "Start with ${initialHand.uppercase()} hand",
                            handCompleted = initialHandCompletedMap
                        )
                    } else {
                        errorMessage = "Failed to fetch exercise: Empty response body."
                    }
                } else {
                    errorMessage = "Failed to fetch exercise (${response.code()})"
                }
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Error fetching exercise"
            } finally {
                isLoading = false
            }
        }
    }

    // 🔹 Database Update Logic & Navigation
    LaunchedEffect(progressState.exerciseState) {
        if (progressState.exerciseState == "completed" || progressState.exerciseState == "failed") {

            if (progressState.exerciseState == "completed" && !updateAttempted) {
                updateAttempted = true

                var newDailySets = currentDailySets
                var newDaysCompleted = currentDaysCompleted

                // 1. Calculate the new progress based on current state variables
                val nextSetCount = currentDailySets + 1

                if (nextSetCount <= targetSets) {
                    newDailySets = nextSetCount
                }

                if (nextSetCount == targetSets) {
                    newDaysCompleted += 1
                }

                if (newDailySets != currentDailySets || newDaysCompleted != currentDaysCompleted) {
                    coroutineScope.launch {
                        try {
                            val token = tokenManager.getToken()

                            if (token.isNullOrEmpty()) return@launch

                            val updateData = UpdateProgressRequest(
                                dailySets = newDailySets,
                                daysCompleted = newDaysCompleted
                            )

                            val response = apiService.updateExerciseProgress(
                                id = assignmentId,
                                token = "Bearer $token",
                                data = updateData
                            )

                            if (response.isSuccessful) {
                                currentDailySets = newDailySets
                                currentDaysCompleted = newDaysCompleted
                            }
                        } catch (e: Exception) {
                            Log.e("DB Update", "⚠️ Error updating progress: $e")
                        }
                    }
                }
            }

            // 3. Navigate away on completion or failure
            onExerciseComplete()
        }
    }
    // 🔹 Timer coroutine to keep totalTime updating every second
    LaunchedEffect(progressState.exerciseState, progressState.startTime) {
        if (progressState.exerciseState == "in_progress" && progressState.startTime != null) {
            while (progressState.exerciseState == "in_progress") {
                val elapsed = ((System.currentTimeMillis() - progressState.startTime!!) / 1000).toInt()
                progressState = progressState.copy(totalTime = elapsed)

                // ⏱️ Auto-fail if exceeds duration
                if (elapsed >= durationTime) {
                    progressState = progressState.copy(
                        exerciseState = "failed",
                        statusMessage = "⏱ Time over for ${progressState.currentHand.uppercase()} hand"
                    )
                    break
                }

                kotlinx.coroutines.delay(1000L)
            }
        }
    }


    // 🔹 Permission Handling
    if (!cameraPermissionState.status.isGranted) {
        LaunchedEffect(Unit) { cameraPermissionState.launchPermissionRequest() }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Camera permission required to continue")
        }
        return
    }

    // 🔹 Initialize HandLandmarker
    val handLandmarkerHelper = remember(isLoading) {
        if (isLoading) null else {
            val baseOptions = BaseOptions.builder()
                .setModelAssetPath("hand_landmarker.task")
                .setDelegate(Delegate.CPU)
                .build()

            val options = HandLandmarker.HandLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                .setRunningMode(RunningMode.LIVE_STREAM)
                .setNumHands(2)
                .setResultListener { result: HandLandmarkerResult, _ ->

                    val allHandsLandmarks = result.landmarks()?.map { hand ->
                        hand.map { lm ->
                            LandmarkProto.NormalizedLandmark.newBuilder()
                                .setX(lm.x()).setY(lm.y()).setZ(lm.z()).build()
                        }
                    } ?: emptyList()

                    if (progressState.exerciseState != "completed" && progressState.exerciseState != "failed") {
                        val currentHandState = progressState.copy()
                        val now = System.currentTimeMillis()

                        if (currentHandState.exerciseState == "in_progress") {
                            if (currentHandState.startTime != null) {
                                val elapsed = ((now - currentHandState.startTime!!) / 1000).toInt()

                                // === Time-Out Handling for Both/Single Hand ===
                                if (elapsed >= durationTime) {
                                    if (handLabel == "both" && currentHandState.currentHand.equals("left", ignoreCase = true)) {
                                        progressState = currentHandState.copy(
                                            currentHand = "right",
                                            completedReps = 0,
                                            progress = 0f,
                                            holdStart = null,
                                            startTime = null,
                                            totalTime = 0,
                                            handCompleted = currentHandState.handCompleted.toMutableMap().apply { this["left"] = true }.toMutableMap(),
                                            statusMessage = "⏱ Left hand timed out (${currentHandState.completedReps}/$targetReps reps). Switch to RIGHT hand and press START.",
                                            exerciseState = "ready"
                                        )
                                    } else {
                                        progressState = currentHandState.copy(
                                            exerciseState = "failed",
                                            statusMessage = "⏱ Time over for ${currentHandState.currentHand.uppercase()} hand",
                                            totalTime = elapsed
                                        )
                                    }
                                    return@setResultListener
                                }
                                // === END Time-Out Handling ===
                            }

                            val handToUse = currentHandState.currentHand
                            val handIndex = result.handednesses()?.indexOfFirst { handednessList ->
                                handednessList.firstOrNull()?.displayName()?.lowercase()?.contains(handToUse) == true
                            }

                            val handLandmarks = if (handIndex != null && handIndex != -1 && allHandsLandmarks.size > handIndex) {
                                allHandsLandmarks[handIndex]
                            } else {
                                null
                            }

                            if (handLandmarks != null) {
                                // --- TRACKING ---
                                val fistClosed = isFistClosedFE(handLandmarks)
                                val palmOpen = isPalmOpen(handLandmarks) // NEW: Track open palm

                                var updatedState = currentHandState

                                // --- Update progress based on the two required states ---
                                updatedState = updateProgressFlexionExtension(fistClosed, palmOpen, currentHandState, holdTime)

                                if (updatedState.completedReps >= targetReps) {
                                    updatedState.handCompleted[handToUse] = true

                                    when {
                                        // Case 1: Both-hand exercise, left hand done -> switch to right
                                        handLabel == "both" && handToUse == "left" -> {
                                            updatedState = updatedState.copy(
                                                currentHand = "right",
                                                completedReps = 0,
                                                progress = 0f,
                                                holdStart = null,
                                                startTime = null,
                                                totalTime = 0,
                                                requiredState = FlexionState.FLEXION_HOLD, // Reset stage for new hand
                                                statusMessage = "✅ Left hand done! Switch to RIGHT hand and press START." ,
                                                exerciseState = "ready"
                                            )
                                        }

                                        // Case 2: Both-hand exercise, both hands done -> mark complete
                                        handLabel == "both" &&
                                                updatedState.handCompleted["left"] == true &&
                                                updatedState.handCompleted["right"] == true -> {
                                            updatedState = updatedState.copy(
                                                exerciseState = "completed",
                                                statusMessage = "🎉 Both hands completed successfully!",
                                            )
                                        }

                                        // Case 3: Single-hand exercise (left or right)
                                        handLabel != "both" -> {
                                            updatedState = updatedState.copy(
                                                exerciseState = "completed",
                                                statusMessage = "✅ ${handToUse.uppercase()} hand completed!",
                                            )
                                        }
                                    }
                                }
                                progressState = updatedState

                            } else {
                                progressState = currentHandState.copy(
                                    statusMessage = "⚠️ Show ${handToUse.uppercase()} hand clearly!",
                                    holdStart = null,
                                    progress = 0f
                                )
                            }
                        } else if (currentHandState.exerciseState == "ready") {
                            val handToUse = currentHandState.currentHand
                            val handedness = result.handednesses()?.firstOrNull()?.firstOrNull()?.displayName()?.lowercase() ?: "unknown"
                            val isCorrectHandVisible = handedness.contains(handToUse)

                            if (isCorrectHandVisible) {
                                progressState = currentHandState.copy(
                                    statusMessage = "Press START to begin ${handToUse.uppercase()} hand exercise."
                                )
                            } else {
                                progressState = currentHandState.copy(
                                    statusMessage = "Show the ${handToUse.uppercase()} hand to start."
                                )
                            }
                        }
                    }

                    detectedHands = allHandsLandmarks
                }
                .setErrorListener { e ->
                    Log.e("FingerSpreadExercise", e.message ?: "Unknown error")
                    errorMessage = e.message ?: "Tracking Error"
                }
                .build()

            val handLandmarker = HandLandmarker.createFromOptions(context, options)
            HandLandMarkHelper(handLandmarker, RunningMode.LIVE_STREAM)
        }
    }

    DisposableEffect(Unit) {
        onDispose { backgroundExecutor.shutdown() }
    }

    // ------------------ UI (Unchanged) ------------------
    Box(modifier = Modifier.fillMaxSize()) {

        // Camera Preview
        if (handLandmarkerHelper != null) {
            AndroidView(factory = { viewContext ->
                val previewView = PreviewView(viewContext).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
                cameraProviderFuture.addListener({
                    try {
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = androidx.camera.core.Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }

                        val analyzer = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                        analyzer.setAnalyzer(backgroundExecutor) { imageProxy: ImageProxy ->
                            try {
                                handLandmarkerHelper.processImageProxy(imageProxy)
                            } catch (e: Exception) {
                                Log.e("Analyzer", "Error processing image", e)
                            } finally {
                                imageProxy.close()
                            }
                        }

                        val cameraSelector = CameraSelector.Builder()
                            .requireLensFacing(CameraSelector.LENS_FACING_FRONT)
                            .build()

                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner, cameraSelector, preview, analyzer
                        )
                    } catch (exc: Exception) {
                        Log.e("CameraBind", "Camera binding failed", exc)
                    }
                }, ContextCompat.getMainExecutor(viewContext))
                previewView
            }, modifier = Modifier.fillMaxSize())
        }

        // Landmark Overlay
        val fadeAlpha by animateFloatAsState(targetValue = if (detectedHands.isNotEmpty()) 1f else 0f, label = "fadeAnimation")
        if (fadeAlpha > 0f) {
            HandOverlay(
                landmarksList = detectedHands,
                modifier = Modifier.fillMaxSize(),
                mirrorFrontCamera = true
            )
        }

        // Info Panel
        if (isLoading) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = Color.White) }
        } else if (errorMessage != null) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Error: $errorMessage", color = Color.Red) }
        } else {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .padding(16.dp)
                    .align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(32.dp))
                Text(
                    text = "Hand: ${progressState.currentHand.uppercase()}",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Sets Done: $currentDailySets / $targetSets (Days: $currentDaysCompleted)",
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Time Left: ${durationTime - progressState.totalTime}s / ${durationTime}s",
                    color = Color.Red,
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Reps: ${progressState.completedReps}/$targetReps",
                    color = if (progressState.completedReps >= targetReps) Color.Green else Color.Cyan
                )
                LinearProgressIndicator(
                    progress = (progressState.progress / holdTime).coerceIn(0f, 1f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .padding(top = 6.dp),
                    color = Color.Yellow
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(progressState.statusMessage, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))

                val buttonEnabled = progressState.exerciseState == "ready"
                Button(
                    onClick = {
                        if (progressState.exerciseState == "ready") {
                            progressState = progressState.copy(
                                exerciseState = "in_progress",
                                startTime = System.currentTimeMillis(),
                                statusMessage = "🟢 Started ${progressState.currentHand.uppercase()} hand"
                            )
                        }
                    },
                    enabled = buttonEnabled,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (buttonEnabled) Color.Green else Color.Gray,
                        disabledContainerColor = Color.Gray.copy(alpha = 0.5f)
                    )
                ) {
                    Text(
                        when (progressState.exerciseState) {
                            "ready" -> "Start Exercise"
                            "in_progress" -> "In Progress..."
                            "completed" -> "Finished"
                            "failed" -> "Time Over"
                            else -> "Start"
                        }
                    )
                }
            }
        }
    }
}