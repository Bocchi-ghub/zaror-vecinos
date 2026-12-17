package com.example.zarorvecinos.ui.theme.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Etiqueta pequeña con forma de píldora, para estados y tipos. */
@Composable
internal fun Insignia(
    texto: String,
    colorContenedor: Color,
    colorContenido: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = colorContenedor,
        shape = RoundedCornerShape(percent = 50),
        modifier = modifier
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            color = colorContenido,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
