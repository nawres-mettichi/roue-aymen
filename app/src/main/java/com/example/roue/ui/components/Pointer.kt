package com.example.roue.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * Composant du pointeur fixe (triangle) indiquant le secteur gagnant
 * Le pointeur est positionné en haut de la roue
 */
@Composable
fun Pointer(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(50.dp)) {
        val path = Path().apply {
            moveTo(size.width / 2f, 0f)
            lineTo(0f, size.height)
            lineTo(size.width, size.height)
            close()
        }
        // Remplir le triangle en rouge
        drawPath(path = path, color = Color(0xFFFF1744))
        // Dessiner le contour blanc
        drawPath(path = path, color = Color.White, style = Stroke(4f))
    }
}


