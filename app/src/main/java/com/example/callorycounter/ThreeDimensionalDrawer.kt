package com.example.callorycounter

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun ThreeDimensionalDrawer(
    drawerContent: @Composable () -> Unit,
    mainContent: @Composable () -> Unit
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val density = LocalDensity.current.density
    val screenWidthPx = with(LocalDensity.current) { screenWidth.toPx() }
    val maxDrag = screenWidthPx * 0.8f

    val drawerState = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF004D40))
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            if (drawerState.value > 0.5f) {
                                drawerState.animateTo(1f, animationSpec = tween(300))
                            } else {
                                drawerState.animateTo(0f, animationSpec = tween(300))
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch { drawerState.animateTo(0f) }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            val newValue = (drawerState.value + (dragAmount / maxDrag)).coerceIn(0f, 1f)
                            drawerState.snapTo(newValue)
                        }
                    }
                )
            }
    ) {
        // Drawer Content Layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 100.dp)
                .graphicsLayer {
                    val rotationValue = (1f - drawerState.value) * 60f
                    rotationY = -rotationValue
                    transformOrigin = TransformOrigin(1f, 0.5f)
                    cameraDistance = 12f * density
                    translationX = -screenWidthPx + (drawerState.value * maxDrag)
                }
        ) {
            drawerContent()
        }

        // Main Screen Layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = drawerState.value * maxDrag
                    rotationY = drawerState.value * -45f
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    cameraDistance = 12f * density
                }
        ) {
            mainContent()
        }
    }
}