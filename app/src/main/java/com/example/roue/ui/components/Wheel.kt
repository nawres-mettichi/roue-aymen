package com.example.roue.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import com.example.roue.model.Gift
import kotlin.math.cos
import kotlin.math.sin
import java.lang.Math.toRadians

@Composable
fun Wheel(
    gifts: List<Gift>,
    rotation: Float,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val anglePerSlice = 360f / gifts.size

    val colors = listOf(
        Color.White,
        Color(0xFFFFE0B2),
        Color.White,
        Color(0xFFFFE0B2),
        Color.White
    )

    Canvas(
        modifier = modifier
            .fillMaxSize(0.95f)
            .aspectRatio(1f)
    ) {
        val canvasSize = size.minDimension
        val radius = canvasSize / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        rotate(degrees = rotation, pivot = center) {
            gifts.forEachIndexed { index, gift ->
                val startAngle = index * anglePerSlice

                // Secteur
                drawArc(
                    color = colors[index % colors.size],
                    startAngle = startAngle - 90f,
                    sweepAngle = anglePerSlice,
                    useCenter = true,
                    size = this.size
                )

                // Séparateur
                val sepRad = toRadians((startAngle - 90).toDouble())
                drawLine(
                    color = Color(0xFFFF9800),
                    start = center,
                    end = Offset(
                        center.x + radius * cos(sepRad).toFloat(),
                        center.y + radius * sin(sepRad).toFloat()
                    ),
                    strokeWidth = 6f
                )

                val midAngle = startAngle + anglePerSlice / 2f - 90f
                val midRad = toRadians(midAngle.toDouble())

                // === IMAGE : taille moyenne parfaite et bien centrée ===
                val imageDistance = radius * 0.60f   // Légèrement plus près du centre pour équilibre
                val imageX = center.x + imageDistance * cos(midRad).toFloat()
                val imageY = center.y + imageDistance * sin(midRad).toFloat()

                val imageSize = canvasSize * 0.19f   // ← Taille idéale : belle, visible, équilibrée

                try {
                    val bitmap = BitmapFactory.decodeResource(context.resources, gift.imageResId)
                    val scaledBitmap = Bitmap.createScaledBitmap(
                        bitmap,
                        imageSize.toInt(),
                        imageSize.toInt(),
                        true
                    )

                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.apply {
                            save()
                            translate(imageX, imageY)
                            rotate(midAngle + 90f)
                            translate(-imageSize / 2f, -imageSize / 2f)
                            drawBitmap(scaledBitmap, 0f, 0f, null)
                            restore()
                        }
                    }
                } catch (e: Exception) { }

                // === TEXTE : bien placé près du bord, lisible ===
                val textDistance = radius * 0.80f
                val textX = center.x + textDistance * cos(midRad).toFloat()
                val textY = center.y + textDistance * sin(midRad).toFloat()

                drawIntoCanvas { canvas ->
                    val paint = Paint().apply {
                        color = android.graphics.Color.BLACK
                        textSize = canvasSize * 0.055f   // Légèrement réduit pour plus d'élégance
                        textAlign = Paint.Align.CENTER
                        isAntiAlias = true
                        isFakeBoldText = true
                        setShadowLayer(4f, 0f, 0f, android.graphics.Color.WHITE)
                    }
                    canvas.nativeCanvas.apply {
                        save()
                        translate(textX, textY)
                        rotate(midAngle + 90f)
                        drawText(gift.name.uppercase(), 0f, 0f, paint)
                        restore()
                    }
                }
            }
        }

        // Cercle central
        val centerRadius = canvasSize * 0.08f
        drawCircle(color = Color(0xFFFF9800), radius = centerRadius, center = center)
        drawCircle(color = Color.White, radius = centerRadius * 0.8f, center = center)
    }
}
