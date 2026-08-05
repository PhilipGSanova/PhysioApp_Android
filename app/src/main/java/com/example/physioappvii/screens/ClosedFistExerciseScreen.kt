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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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

// ------------------ Data Model (Unchanged) ------------------
data class ExerciseProgressClosedFist(
    var completedReps: Int = 0,
    var holdStart: Long? = null,
    var progress: Float = 0f,
    var currentHand: String = "left",
    var exerciseState: String = "ready", // ready, in_progress, completed, failed
    var statusMessage: String = "",
    var startTime: Long? = null,
    var totalTime: Int = 0,
    var handCompleted: MutableMap<String, Boolean> = mutableMapOf("left" to false, "right" to false)
)

// =============================================================
// CLOSED FIST TRACKING LOGIC (Replaces fingersSpread)
// =============================================================
fun isFistClosed(landmarks: List<LandmarkProto.NormalizedLandmark>): Boolean {
    if (landmarks.size < 21) return false

    val fingerTips = listOf(8, 12, 16, 20) // Index, Middle, Ring, Pinky tips
    val middleKnuckles = listOf(6, 10, 14, 18) // Knuckles above the palm

    var closedCount = 0
    val thresholdY = 0.04f // Tips must be significantly below the knuckles (higher Y value)

    // Check 1: If the tips are curled down below the knuckles
    for (i in fingerTips.indices) {
        val tipY = landmarks.getOrNull(fingerTips[i])?.y ?: continue
        val knuckleY = landmarks.getOrNull(middleKnuckles[i])?.y ?: continue

        if (tipY - knuckleY > thresholdY) {
            closedCount++
        }
    }

    // Check 2: Thumb tucked proximity (Tip 4 near Index Knuckle 5)
    val thumbTipX = landmarks.getOrNull(4)?.x ?: 0f
    val indexBaseX = landmarks.getOrNull(5)?.x ?: 0f
    val thumbTipY = landmarks.getOrNull(4)?.y ?: 0f
    val indexBaseY = landmarks.getOrNull(5)?.y ?: 0f

    val thumbProximity = abs(thumbTipX - indexBaseX) + abs(thumbTipY - indexBaseY)
    val thumbThreshold = 0.15f

    val thumbIsTucked = thumbProximity < thumbThreshold

    // Require at least 3 fingers curled AND the thumb tucked
    return closedCount >= 3 && thumbIsTucked
}

fun updateExerciseProgressClosedFist(
    fistClosed: Boolean, // <-- Parameter renamed to reflect Closed Fist
    state: ExerciseProgressClosedFist,
    holdTime: Int
): ExerciseProgressClosedFist {
    val now = System.currentTimeMillis()
    val newState = state.copy()

    if (newState.startTime != null) {
        newState.totalTime = ((now - newState.startTime!!) / 1000).toInt()
    }

    // Logic: Hold starts when fistClosed is true
    if (fistClosed) {
        if (newState.holdStart == null) newState.holdStart = now
        newState.progress = (now - newState.holdStart!!) / 1000f

        if (newState.progress >= holdTime) {
            newState.completedReps++
            newState.progress = 0f
            newState.holdStart = null
            newState.statusMessage = "✅ Rep ${newState.completedReps} complete! Open your hand." // New instruction
        } else {
            newState.statusMessage = "Holding closed fist... ${"%.1f".format(newState.progress)}s"
        }
    } else {
        // Fist is open (relaxation phase)
        newState.holdStart = null
        newState.progress = 0f
        newState.statusMessage = "Make a tight fist and hold!" // New instruction
    }
    return newState
}

// ------------------ Main Screen ------------------
@OptIn(ExperimentalPermissionsApi::class)
@SuppressLint("UnsafeOptInUsageError")
@Composable
fun ClosedFistExerciseScreen( // <-- FUNCTION RENAMED
    assignmentId: String,
    apiService: ApiService,
    onExerciseComplete: () -> Unit // Callback to navigate back (e.g., popBackStack)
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
    var holdTime by remember { mutableStateOf(0) }
    var durationTime by remember { mutableStateOf(0) }
    var handLabel by remember { mutableStateOf("left") }

    // --- DB Update Fields (State variables for synchronization) ---
    var targetSets by remember { mutableStateOf(1) }
    var currentDailySets by remember { mutableStateOf(0) }
    var currentDaysCompleted by remember { mutableStateOf(0) }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var updateAttempted by remember { mutableStateOf(false) } // Prevents redundant DB calls

    var progressState by remember {
        mutableStateOf(
            ExerciseProgressClosedFist(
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
                Log.d("BearerToken", "Token: $token")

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
                        holdTime = details.targetHoldSeconds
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
                Log.e("API_FETCH_ERROR", "Error fetching exercise", e)
            } finally {
                isLoading = false
            }
        }
    }

    // 🔹 Database Update Logic & Navigation
    LaunchedEffect(progressState.exerciseState) {
        // Only trigger on completion states and if the update hasn't been sent yet
        if (progressState.exerciseState == "completed" || progressState.exerciseState == "failed") {

            // --- Logic for SUCCESSFUL COMPLETION ONLY ---
            if (progressState.exerciseState == "completed" && !updateAttempted) {
                updateAttempted = true // Lock the update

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

                // --- Log before update attempt ---
                Log.d("UpdateAttempt",
                    "Calculated Update: Sets $currentDailySets->$newDailySets, Days $currentDaysCompleted->$newDaysCompleted")

                // 2. Execute API call if progress was actually made
                if (newDailySets != currentDailySets || newDaysCompleted != currentDaysCompleted) {
                    coroutineScope.launch {
                        try {
                            val token = tokenManager.getToken()
                            Log.d("BearerTokenUpdate","$token")
                            if (token.isNullOrEmpty()) {
                                Log.e("DB Update", "Token missing for update.")
                                return@launch
                            }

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
                                Log.d("DB Update", "✅ Progress updated successfully.")
                                // === SYNCHRONIZE LOCAL STATE AFTER SUCCESSFUL API WRITE ===
                                currentDailySets = newDailySets
                                currentDaysCompleted = newDaysCompleted
                                // ==========================================================
                            } else {
                                Log.e("DB Update", "❌ Failed: ${response.code()}. Error body: ${response.errorBody()?.string()}")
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

    // 🔹 Permission Handling (Unchanged)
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
                                        // Time ran out for LEFT hand, switch to RIGHT hand.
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
                                        // Single hand or final hand timed out -> FAIL
                                        progressState = currentHandState.copy(
                                            exerciseState = "failed",
                                            statusMessage = "⏱ Time over for ${currentHandState.currentHand.uppercase()} hand",
                                            totalTime = elapsed // Final time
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
                                // --- USE THE CLOSED FIST TRACKING FUNCTION ---
                                val fistClosed = isFistClosed(handLandmarks)

                                var updatedState = currentHandState

                                // --- Update progress based on closed fist detection ---
                                updatedState = updateExerciseProgressClosedFist(fistClosed, currentHandState, holdTime)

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
            }, modifier = Modifier.fillMaxSize().semantics { contentDescription = "camera_preview" })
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
                    modifier = Modifier.semantics { contentDescription = "exercise_start_button" },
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