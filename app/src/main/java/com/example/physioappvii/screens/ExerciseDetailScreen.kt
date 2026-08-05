package com.example.physioappvii.screens

import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.example.physioappvii.models.allExercises

@Composable
fun VideoPlayer(videoResourceId: Int) {
    val context = LocalContext.current

    // Note: If you encounter issues with VideoView, upgrading to ExoPlayer is the modern recommendation.
    AndroidView(
        factory = {
            VideoView(context).apply {
                // Construct the URI for the video resource
                val uri = Uri.parse("android.resource://${context.packageName}/$videoResourceId")
                setVideoURI(uri)

                // Add standard media controls
                val mediaController = android.widget.MediaController(context)
                setMediaController(mediaController)
                mediaController.setAnchorView(this)

                // Set up listener to handle playback start and looping
                setOnPreparedListener { mp: MediaPlayer ->
                    mp.isLooping = true // Loop the video indefinitely
                    start()
                }
            }
        },
        // Ensures the view is correctly updated if the video resource changes
        update = { videoView ->
            val uri = Uri.parse("android.resource://${context.packageName}/$videoResourceId")
            if (videoView.tag != videoResourceId) {
                videoView.stopPlayback() // Stop old video
                videoView.setVideoURI(uri)
                videoView.tag = videoResourceId
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp) // Fixed height for video player
            .then(Modifier.padding(horizontal = 8.dp))
            .then(Modifier.fillMaxWidth())
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ExerciseDetailScreen(navController: NavController, exerciseCode: String) {
    val exercise = allExercises.find { it.exerciseCode == exerciseCode }

    if (exercise == null) {
        Scaffold(topBar = { TopAppBar(title = { Text("Error") }) }) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                Text("Exercise not found.")
            }
        }
        return
    }

    // Video starts playing by default
    var isVideoPlaying by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(exercise.name) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        // Use Column inside a vertical scroll
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()) // <-- Scrollable
        ) {
            // Video Player
            if (isVideoPlaying) {
                VideoPlayer(videoResourceId = exercise.videoResourceId)
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Video toggle button (optional)
            Button(
                onClick = { isVideoPlaying = !isVideoPlaying },
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(if (isVideoPlaying) "Hide Demonstration Video" else "Watch Demonstration Video")
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Description
            Text(
                text = "Description:",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 4.dp),
                color = Color(0xFF1A0F59)
            )

            Text(
                text = exercise.description,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Benefits
            Text(
                text = "Benefits",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 4.dp),
                color = Color(0xFF1A0F59)
            )

            Text(
                text = exercise.benefits ?: "No benefits provided.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }
    }
}