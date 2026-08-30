package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrandChatGPT
import com.example.ui.theme.BrandClaude
import com.example.ui.theme.BrandFacebook
import com.example.ui.theme.BrandGemini
import com.example.ui.theme.BrandInstagram
import com.example.ui.theme.BrandInstagramOrange
import com.example.ui.theme.BrandTikTok
import com.example.ui.theme.BrandTikTokRose
import com.example.ui.theme.BrandYouTube
import com.example.ui.theme.StudioIndigoPrimary

/**
 * Custom-drawn geometric vector emblem for Instagram, TikTok, YouTube, and Facebook.
 */
@Composable
fun PlatformEmblemIcon(
    platform: String,
    size: Dp = 38.dp,
    modifier: Modifier = Modifier
) {
    val normalized = platform.lowercase()
    val brush = when {
        normalized.contains("instagram") || normalized == "ig" -> Brush.linearGradient(
            colors = listOf(BrandInstagram, BrandInstagramOrange)
        )
        normalized.contains("tiktok") || normalized == "tt" -> Brush.linearGradient(
            colors = listOf( Color(0xFF111827), Color(0xFF1E293B))
        )
        normalized.contains("youtube") || normalized == "yt" -> Brush.linearGradient(
            colors = listOf(BrandYouTube, Color(0xFFB91C1C))
        )
        else -> Brush.linearGradient(
            colors = listOf(BrandFacebook, Color(0xFF1D4ED8))
        )
    }

    val borderColor = when {
        normalized.contains("instagram") || normalized == "ig" -> BrandInstagram.copy(alpha = 0.6f)
        normalized.contains("tiktok") || normalized == "tt" -> BrandTikTok.copy(alpha = 0.7f)
        normalized.contains("youtube") || normalized == "yt" -> BrandYouTube.copy(alpha = 0.6f)
        else -> BrandFacebook.copy(alpha = 0.6f)
    }

    Surface(
        shape = RoundedCornerShape(size * 0.3f),
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(brush)
    ) {
        Canvas(modifier = Modifier.padding(size * 0.22f)) {
            val w = this.size.width
            val h = this.size.height
            when {
                normalized.contains("instagram") || normalized == "ig" -> {
                    // Camera outline + lens circle + flash dot
                    drawRoundRect(
                        color = Color.White,
                        cornerRadius = CornerRadius(w * 0.28f, h * 0.28f),
                        style = Stroke(width = w * 0.11f)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.22f,
                        center = Offset(w * 0.5f, h * 0.5f),
                        style = Stroke(width = w * 0.11f)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.06f,
                        center = Offset(w * 0.76f, h * 0.24f)
                    )
                }
                normalized.contains("tiktok") || normalized == "tt" -> {
                    // Dual-tone cyber pulse note
                    val strokeW = w * 0.14f
                    drawArc(
                        color = BrandTikTokRose,
                        startAngle = 20f,
                        sweepAngle = 240f,
                        useCenter = false,
                        topLeft = Offset(w * 0.16f, h * 0.38f),
                        size = Size(w * 0.44f, h * 0.44f),
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    drawLine(
                        color = BrandTikTok,
                        start = Offset(w * 0.56f, h * 0.14f),
                        end = Offset(w * 0.56f, h * 0.65f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                    drawArc(
                        color = Color.White,
                        startAngle = 180f,
                        sweepAngle = 95f,
                        useCenter = false,
                        topLeft = Offset(w * 0.56f, h * 0.14f),
                        size = Size(w * 0.34f, h * 0.34f),
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
                normalized.contains("youtube") || normalized == "yt" -> {
                    // Crisp play triangle
                    val path = Path().apply {
                        moveTo(w * 0.32f, h * 0.22f)
                        lineTo(w * 0.78f, h * 0.5f)
                        lineTo(w * 0.32f, h * 0.78f)
                        close()
                    }
                    drawPath(path = path, color = Color.White)
                }
                else -> {
                    // Stylized 'f' crossbar
                    val strokeW = w * 0.15f
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.56f, h * 0.2f),
                        end = Offset(w * 0.56f, h * 0.86f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.32f, h * 0.5f),
                        end = Offset(w * 0.76f, h * 0.5f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.56f, h * 0.2f),
                        end = Offset(w * 0.75f, h * 0.2f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
fun AiAttributionPill(
    provider: String,
    email: String,
    modifier: Modifier = Modifier
) {
    val aiColor = when {
        provider.contains("Claude", ignoreCase = true) -> BrandClaude
        provider.contains("ChatGPT", ignoreCase = true) -> BrandChatGPT
        provider.contains("Gemini", ignoreCase = true) -> BrandGemini
        else -> StudioIndigoPrimary
    }

    val icon = when {
        provider.contains("Claude", ignoreCase = true) -> Icons.Default.Psychology
        provider.contains("Gemini", ignoreCase = true) -> Icons.Default.AutoAwesome
        provider.contains("ChatGPT", ignoreCase = true) -> Icons.Default.Bolt
        else -> Icons.Default.SmartToy
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = aiColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, aiColor.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "AI Provider",
                tint = aiColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = provider.ifBlank { "AI" },
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = aiColor
            )
            if (email.isNotBlank()) {
                Text(
                    text = " • $email",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
