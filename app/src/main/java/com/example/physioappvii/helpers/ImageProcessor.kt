package com.example.physioappvii.helpers

import android.graphics.*
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.framework.image.MediaImageBuilder
import java.io.ByteArrayOutputStream

/**
 * Converts CameraX ImageProxy frames into MediaPipe's MPImage format,
 * correctly handling rotation and color conversion.
 */
@OptIn(ExperimentalGetImage::class)
object ImageProcessor {

    fun createFromImageProxy(imageProxy: ImageProxy): MPImage {
        val rotationDegrees = imageProxy.imageInfo.rotationDegrees

        // ✅ Preferred path: try MediaImageBuilder
        imageProxy.image?.let { mediaImage ->
            try {
                // Some MediaPipe versions don't require rotation here
                return MediaImageBuilder(mediaImage).build()
            } catch (e: Exception) {
                // Fallback to bitmap conversion
            }
        }

        // ✅ Fallback: convert YUV_420_888 to ARGB Bitmap and rotate manually
        val bitmap = imageProxyToBitmap(imageProxy)
        val rotatedBitmap = if (rotationDegrees != 0) {
            val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } else bitmap

        return BitmapImageBuilder(rotatedBitmap).build()
    }

    // ---------------------- PRIVATE HELPERS ----------------------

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

        val yuvImage = YuvImage(
            nv21,
            ImageFormat.NV21,
            imageProxy.width,
            imageProxy.height,
            null
        )

        val out = ByteArrayOutputStream()
        yuvImage.compressToJpeg(Rect(0, 0, imageProxy.width, imageProxy.height), 100, out)
        val jpegBytes = out.toByteArray()
        return BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size)
    }
}
