package com.example.zarorvecinos.ui.theme.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Animación de entrada (fundido + leve desplazamiento hacia arriba) al compositionarse.
 * Solo afecta el renderizado: no cambia la disposición ni la lógica de la pantalla.
 */
@Composable
fun Modifier.entradaAnimada(delayMillis: Int = 0, desplazamiento: Dp = 20.dp): Modifier {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val densidad = LocalDensity.current
    val inicioY = with(densidad) { desplazamiento.toPx() }
    val alfa by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 350, delayMillis = delayMillis),
        label = "alfa-entrada"
    )
    val y by animateFloatAsState(
        targetValue = if (visible) 0f else inicioY,
        animationSpec = tween(durationMillis = 350, delayMillis = delayMillis),
        label = "desplazamiento-entrada"
    )
    return this.graphicsLayer {
        alpha = alfa
        translationY = y
    }
}
