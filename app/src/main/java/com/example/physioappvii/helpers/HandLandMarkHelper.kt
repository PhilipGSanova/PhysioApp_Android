package com.example.physioappvii.helpers

import android.graphics.*
import android.os.SystemClock
import android.util.Log
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult
import java.io.ByteArrayOutputStream

class HandLandMarkHelper(
    private val handLandmarker: HandLandmarker?,
    private val runningMode: RunningMode,
    private val listener: HandLandmarkListener? = null
) {

    companion object {
        private const val TAG = "HandLandmarkHelper"
    }

    interface HandLandmarkListener {
        fun onResults(result: HandLandmarkerResult)
        fun onError(error: String)
    }

    /**
     * Processes a CameraX frame safely and sends it to the MediaPipe Landmarker.
     */
    fun processImageProxy(imageProxy: ImageProxy) {
        val landmarker = handLandmarker ?: run {
            imageProxy.close()
            return
        }

        val timestampMs = SystemClock.uptimeMillis()

        try {
            // ✅ Convert ImageProxy (YUV) → Bitmap (RGBA_8888)
            val bitmap = imageProxyToBitmap(imageProxy)

            // ✅ Convert Bitmap → MPImage
            val mpImage: MPImage = BitmapImageBuilder(bitmap).build()

            when (runningMode) {
                RunningMode.IMAGE -> {
                    val result = landmarker.detect(mpImage)
                    listener?.onResults(result)
                }

                RunningMode.VIDEO -> {
                    val result = landmarker.detectForVideo(mpImage, timestampMs)
                    listener?.onResults(result)
                }

                RunningMode.LIVE_STREAM -> {
                    Log.d(TAG, "🧩 detectAsync() called at $timestampMs")
                    landmarker.detectAsync(mpImage, timestampMs)
                    // async results are delivered via the setResultListener in initialization
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error processing frame: ${e.message}", e)
            listener?.onError("Frame processing failed: ${e.message}")
        } finally {
            imageProxy.close()
        }
    }

    /**
     * Converts YUV_420_888 → correctly rotated RGBA_8888 Bitmap
     */
    private fun imageProxyToBitmap(imageProxy: ImageProxy): Bitmap {
        val yBuffer = imageProxy.planes[0].buffer
        val uBuffer = imageProxy.planes[1].buffer
        val vBuffer = imageProxy.planes[2].buffer

        val ySize = yBuffer.remaining()
        val uSize = uBuffer.remaining()
        val vSize = vBuffer.remaining()

        val nv21 = ByteArray(ySize + uSize + vSize)
        yBuffer.get(nv21, 0, ySize)
        vBuffer.get(nv21, ySize, vSize)
        uBuffer.get(nv21, ySize + vSize, uSize)

        val yuvImage = YuvImage(nv21, ImageFormat.NV21, imageProxy.width, imageProxy.height, null)

        val out = ByteArrayOutputStream()
        yuvImage.compressToJpeg(Rect(0, 0, imageProxy.width, imageProxy.height), 100, out)
        val jpegBytes = out.toByteArray()
        val bitmap = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size)

        // ✅ Rotate based on camera orientation
        val matrix = Matrix()
        matrix.postRotate(imageProxy.imageInfo.rotationDegrees.toFloat())
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
