package com.hemal.dpdcelectricitybillmonitor.pdf

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize

/**
 * A composable that displays a bitmap image with pinch-to-zoom and pan functionality.
 *
 * @param bitmap The bitmap image to display
 * @param onClose Callback invoked when the user clicks outside the image or the close button
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZoomableImageView(bitmap: Bitmap?, onClose: () -> Unit) {
    // State for zoom and pan transformations
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    val imageSize = remember { mutableStateOf(Size.Zero) }
    val containerSize = remember { mutableStateOf(Size.Zero) }

    // Double-tap to zoom modifier
    val doubleTapModifier = Modifier.pointerInput(Unit) {
        detectTapGestures(
            onDoubleTap = { tapOffset ->
                if (scale > 1f) {
                    // Reset to normal
                    scale = 1f
                    offsetX = 0f
                    offsetY = 0f
                } else {
                    // Zoom to 2.5x centered on tap point
                    val newScale = 2.5f
                    scale = newScale

                    // Calculate offset to center on tap point
                    val containerWidth = containerSize.value.width
                    val containerHeight = containerSize.value.height

                    // Center the zoom on the tapped position
                    offsetX = (containerWidth / 2f - tapOffset.x) * (newScale - 1f)
                    offsetY = (containerHeight / 2f - tapOffset.y) * (newScale - 1f)
                }
            }
        )
    }

    // Gesture modifier for handling pinch-to-zoom and pan
    val gestureModifier = Modifier.pointerInput(Unit) {
        detectTransformGestures { _, pan, zoom, _ ->
            val newScale = (scale * zoom).coerceIn(1f, 5f)
            scale = newScale

            val scaledWidth = imageSize.value.width * newScale

            val containerWidth = containerSize.value.width
            val containerHeight = containerSize.value.height

            val newOffsetX = offsetX + pan.x * newScale
            val newOffsetY = offsetY + pan.y * newScale

            // Constrain image panning to screen edges
            val maxX = ((scaledWidth - containerWidth).coerceAtLeast(0f)) / 2f
            val maxY = containerHeight.coerceAtLeast(0f) / 2f

            offsetX = newOffsetX.coerceIn(-maxX, maxX)
            offsetY = newOffsetY.coerceIn(-maxY, maxY)
        }
    }

    // Handle back button press
    BackHandler(onBack = onClose)

    // Use Scaffold with TopAppBar
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                actions = {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .onGloballyPositioned { containerSize.value = it.size.toSize() }
        ) {
            bitmap?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offsetX,
                            translationY = offsetY
                        )
                        .onGloballyPositioned { imageSize.value = it.size.toSize() }
                        .then(doubleTapModifier)
                        .then(gestureModifier)
                )
            }
        }
    }
}
