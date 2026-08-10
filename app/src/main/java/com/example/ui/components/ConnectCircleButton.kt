package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ConnectionStatus
import com.example.ui.theme.ConnectedGradientEnd
import com.example.ui.theme.ConnectedGradientStart
import com.example.ui.theme.CyberBackground
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.DisconnectedGradientEnd
import com.example.ui.theme.DisconnectedGradientStart
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanGlow
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonEmeraldGlow
import com.example.ui.theme.NeonRed
import com.example.ui.theme.NeonWarning
import com.example.ui.theme.TextPrimary

@Composable
fun ConnectCircleButton(
    status: ConnectionStatus,
    activeProtocolName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Soft spring click animation
    val clickScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "clickScale"
    )

    // Infinite transition for soft breathing pulse & smooth rotation
    val infiniteTransition = rememberInfiniteTransition(label = "pulseTransition")

    // Soft breathing aura scale (1.0f -> 1.06f)
    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathingScale"
    )

    // Outer pulse aura expansion
    val pulseRadiusFactor by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseRadius"
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    // Continuous smooth rotation for gradient border
    val rotationDegrees by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    // Dynamic color transitions with smooth 600ms interpolations
    val mainColor by animateColorAsState(
        targetValue = when (status) {
            ConnectionStatus.DISCONNECTED -> NeonCyan
            ConnectionStatus.CHECKING_NETWORK -> NeonWarning
            ConnectionStatus.CONNECTING -> NeonWarning
            ConnectionStatus.CONNECTED -> NeonEmerald
            ConnectionStatus.RECONNECTING -> NeonWarning
            ConnectionStatus.DISCONNECTING -> NeonRed
            ConnectionStatus.ERROR -> NeonRed
        },
        animationSpec = tween(600),
        label = "mainColor"
    )

    val glowColor by animateColorAsState(
        targetValue = when (status) {
            ConnectionStatus.DISCONNECTED -> NeonCyanGlow
            ConnectionStatus.CHECKING_NETWORK -> Color(0x66FFAB00)
            ConnectionStatus.CONNECTING -> Color(0x66FFAB00)
            ConnectionStatus.CONNECTED -> NeonEmeraldGlow
            ConnectionStatus.RECONNECTING -> Color(0x66FFAB00)
            ConnectionStatus.DISCONNECTING -> Color(0x66FF1744)
            ConnectionStatus.ERROR -> Color(0x66FF1744)
        },
        animationSpec = tween(600),
        label = "glowColor"
    )

    val gradientBrush = remember(status) {
        when (status) {
            ConnectionStatus.CONNECTED -> Brush.sweepGradient(
                listOf(ConnectedGradientStart, ConnectedGradientEnd, NeonCyan, ConnectedGradientStart)
            )
            else -> Brush.sweepGradient(
                listOf(DisconnectedGradientStart, DisconnectedGradientEnd, NeonCyan, DisconnectedGradientStart)
            )
        }
    }

    val finalScale = clickScale * (if (status == ConnectionStatus.CONNECTED || status == ConnectionStatus.CONNECTING) breathingScale else 1.0f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(240.dp)
            .scale(finalScale)
            .testTag("connect_circle_button")
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // Glowing Canvas
        Canvas(modifier = Modifier.size(240.dp)) {
            val centerPt = center
            val baseRadius = size.minDimension / 2 - 16.dp.toPx()

            // 1. Soft Expanding Pulse Wave
            if (status == ConnectionStatus.CONNECTED || status == ConnectionStatus.CONNECTING ||
                status == ConnectionStatus.CHECKING_NETWORK || status == ConnectionStatus.RECONNECTING) {
                drawCircle(
                    color = glowColor.copy(alpha = pulseAlpha),
                    radius = baseRadius * pulseRadiusFactor,
                    center = centerPt
                )
            }

            // 2. Base Glow Layer
            drawCircle(
                color = glowColor.copy(alpha = 0.22f),
                radius = baseRadius + 14.dp.toPx(),
                center = centerPt
            )

            // 3. Rotating Gradient Ring
            rotate(rotationDegrees) {
                drawCircle(
                    brush = gradientBrush,
                    radius = baseRadius,
                    center = centerPt,
                    style = Stroke(
                        width = if (status == ConnectionStatus.CONNECTING || status == ConnectionStatus.RECONNECTING) 6.dp.toPx() else 4.dp.toPx()
                    )
                )
            }
        }

        // Inner Circle Content
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(180.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            CyberSurface.copy(alpha = 0.95f),
                            CyberBackground
                        )
                    )
                )
                .border(width = 2.dp, color = mainColor.copy(alpha = 0.6f), shape = CircleShape)
                .padding(16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = if (status == ConnectionStatus.CONNECTED) Icons.Default.Shield else Icons.Default.PowerSettingsNew,
                    contentDescription = "Power Action",
                    tint = mainColor,
                    modifier = Modifier.size(42.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                val mainText = when (status) {
                    ConnectionStatus.DISCONNECTED -> "Connect"
                    ConnectionStatus.CHECKING_NETWORK -> "Checking..."
                    ConnectionStatus.CONNECTING -> "Connecting..."
                    ConnectionStatus.CONNECTED -> "Disconnect"
                    ConnectionStatus.RECONNECTING -> "Reconnecting..."
                    ConnectionStatus.DISCONNECTING -> "Disconnecting..."
                    ConnectionStatus.ERROR -> "Retry"
                }

                Text(
                    text = mainText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    letterSpacing = 0.5.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                val subText = when (status) {
                    ConnectionStatus.DISCONNECTED -> "Tap to connect"
                    ConnectionStatus.CHECKING_NETWORK -> "Checking network"
                    ConnectionStatus.CONNECTING -> "Negotiating key..."
                    ConnectionStatus.CONNECTED -> "Protected ($activeProtocolName)"
                    ConnectionStatus.RECONNECTING -> "Retrying network..."
                    ConnectionStatus.DISCONNECTING -> "Closing tunnel"
                    ConnectionStatus.ERROR -> "Connection error"
                }

                Text(
                    text = subText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = mainColor
                )
            }
        }
    }
}

