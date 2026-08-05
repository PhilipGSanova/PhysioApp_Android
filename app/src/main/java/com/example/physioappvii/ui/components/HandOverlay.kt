package com.example.physioapviip.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.google.mediapipe.formats.proto.LandmarkProto

/**
 * Draws hand landmarks and their connections over the camera preview.
 * Compatible with MediaPipe HandLandmarker results.
 */
@Composable
fun HandOverlay(
    landmarksList: List<List<LandmarkProto.NormalizedLandmark>>,
    modifier: Modifier = Modifier,
    mirrorFrontCamera: Boolean = true
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent) // ✅ transparent overlay instead of green tint
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        // ✅ Loop through each detected hand
        landmarksList.forEach { hand ->
            if (hand.isEmpty()) return@forEach

            // ✅ Draw each landmark (green dots)
            hand.forEach { landmark ->
                val x = (if (mirrorFrontCamera) 1f - landmark.x else landmark.x) * canvasWidth
                val y = landmark.y * canvasHeight
                drawCircle(
                    color = Color.Green,
                    radius = 6f,
                    center = Offset(x, y)
                )
            }

            // ✅ Draw finger connections (cyan lines)
            val connections = listOf(
                listOf(0, 1, 2, 3, 4),
                listOf(0, 5, 6, 7, 8),
                listOf(0, 9, 10, 11, 12),
                listOf(0, 13, 14, 15, 16),
                listOf(0, 17, 18, 19, 20)
            )

            connections.forEach { chain ->
                for (i in 0 until chain.size - 1) {
                    val start = hand.getOrNull(chain[i])
                    val end = hand.getOrNull(chain[i + 1])
                    if (start == null || end == null) continue // ✅ safety check

                    val startX =
                        (if (mirrorFrontCamera) 1f - start.x else start.x) * canvasWidth
                    val startY = start.y * canvasHeight
                    val endX =
                        (if (mirrorFrontCamera) 1f - end.x else end.x) * canvasWidth
                    val endY = end.y * canvasHeight

                    drawLine(
                        color = Color.Cyan,
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = 3f
                    )
                }
            }
        }
    }
}
