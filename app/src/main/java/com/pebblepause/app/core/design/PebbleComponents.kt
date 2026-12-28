package com.pebblepause.app.core.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Scalable vector logo representing three balanced pebbles and a warm spark.
 */
@Composable
fun PebblePauseLogo(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Bottom pebble (Sky Blue)
        drawRoundRect(
            color = SkyBlue,
            topLeft = Offset(w * 0.14f, h * 0.62f),
            size = Size(w * 0.72f, h * 0.28f),
            cornerRadius = CornerRadius(h * 0.14f, h * 0.14f)
        )
        // Middle pebble (Mint Green)
        drawRoundRect(
            color = MintGreen,
            topLeft = Offset(w * 0.22f, h * 0.37f),
            size = Size(w * 0.56f, h * 0.24f),
            cornerRadius = CornerRadius(h * 0.12f, h * 0.12f)
        )
        // Top pebble (Sunshine Yellow)
        drawRoundRect(
            color = SunshineYellow,
            topLeft = Offset(w * 0.31f, h * 0.14f),
            size = Size(w * 0.38f, h * 0.21f),
            cornerRadius = CornerRadius(h * 0.11f, h * 0.11f)
        )
        // Coral spark
        drawCircle(
            color = CoralAccent,
            radius = w * 0.065f,
            center = Offset(w * 0.79f, h * 0.22f)
        )
    }
}

/**
 * Friendly mascot badge for empty states, onboarding, and encouraging messages.
 */
@Composable
fun PebbleMascotBanner(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    accentColor: Color = SunshineContainer
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(accentColor.copy(alpha = 0.55f), MaterialTheme.colorScheme.surface)
                    )
                )
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PebblePauseLogo(size = 52.dp)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Tablet-first rounded card with sensible spacing and elevation.
 */
@Composable
fun PebbleCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            content = content
        )
    }
}

/**
 * Constrains content width on ultra-wide / 2944px tablet screens so lists and cards
 * never stretch awkwardly edge-to-edge.
 */
@Composable
fun TabletMaxWidthContainer(
    modifier: Modifier = Modifier,
    maxWidth: Dp = 1120.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(modifier = Modifier.widthIn(max = maxWidth).fillMaxWidth()) {
            content()
        }
    }
}
