package com.fitspace.ar.ui.ar

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

@Composable
fun TrackingGuidanceOverlay(
    tracking: TrackingStatus,
    modifier: Modifier = Modifier
) {
    val (icon, message, tint) = when (tracking) {
        is TrackingStatus.Initializing -> Triple(
            Icons.Default.HourglassEmpty,
            "Starting AR session…",
            MaterialTheme.colorScheme.onSurface
        )
        is TrackingStatus.SearchingForSurfaces -> Triple(
            Icons.Default.Search,
            "Move your phone slowly to scan floors and walls",
            MaterialTheme.colorScheme.primary
        )
        is TrackingStatus.Limited -> Triple(
            Icons.Default.Warning,
            guidanceMessageFor(tracking.issue),
            MaterialTheme.colorScheme.error
        )
        is TrackingStatus.Tracking -> Triple(
            Icons.Default.CheckCircle,
            "Tracking ${tracking.floorsFound} floor${if (tracking.floorsFound == 1) "" else "s"}" +
                    " & ${tracking.wallsFound} wall${if (tracking.wallsFound == 1) "" else "s"}",
            Color(0xFF2E7D32)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "guidance_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "guidance_alpha"
    )
    val iconAlpha = if (tracking is TrackingStatus.Tracking) 1f else pulseAlpha

    Surface(
        modifier = modifier.padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.graphicsLayer { alpha = iconAlpha }
            )
            Spacer(Modifier.width(8.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun guidanceMessageFor(issue: TrackingIssue): String = when (issue) {
    TrackingIssue.EXCESSIVE_MOTION -> "Move your phone more slowly"
    TrackingIssue.INSUFFICIENT_LIGHT -> "Need more light — try a brighter room"
    TrackingIssue.INSUFFICIENT_FEATURES -> "Point at a surface with more detail or texture"
    TrackingIssue.CAMERA_UNAVAILABLE -> "Camera is unavailable right now"
    TrackingIssue.BAD_STATE -> "Tracking lost — move your phone slowly to recover"
}