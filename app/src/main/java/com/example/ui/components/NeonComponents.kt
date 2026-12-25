package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.theme.DeepVoid
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StarGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

/**
 * Full-screen deep obsidian background with subtle ambient purple & cyan radial neon lighting.
 */
@Composable
fun NeonArenaBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonPurple.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.08f),
                        radius = size.maxDimension * 0.65f,
                    ),
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonCyan.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.85f),
                        radius = size.maxDimension * 0.60f,
                    ),
                )
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            DeepVoid.copy(alpha = 0.55f),
                            ObsidianBlack.copy(alpha = 0.9f),
                        ),
                    ),
                )
            },
        content = content,
    )
}

/**
 * Premium gaming card with subtle animated neon sweep border light and 3D depth elevation.
 */
@Composable
fun NeonAnimatedCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderWidth: Dp = 1.6.dp,
    animateBorder: Boolean = true,
    accentStart: Color = NeonPurple,
    accentEnd: Color = NeonCyan,
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val phase by if (animateBorder) {
        val inf = rememberInfiniteTransition(label = "neon_border")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "sweep_angle",
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(35f) }
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = accentEnd.copy(alpha = 0.35f)),
            onClick = onClick,
        )
    } else {
        Modifier
    }

    val tagModifier = if (testTag != null) Modifier.testTag(testTag) else Modifier

    Box(
        modifier = modifier
            .then(tagModifier)
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = accentStart.copy(alpha = 0.45f),
                spotColor = accentEnd.copy(alpha = 0.35f),
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        ElevatedPlum.copy(alpha = 0.94f),
                        MidnightCard.copy(alpha = 0.97f),
                    ),
                ),
            )
            .drawBehind {
                val strokePx = borderWidth.toPx()
                val cr = cornerRadius.toPx()
                if (animateBorder) {
                    rotate(phase) {
                        drawRoundRect(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    accentStart,
                                    accentEnd,
                                    accentStart.copy(alpha = 0.25f),
                                    accentEnd.copy(alpha = 0.30f),
                                    accentStart,
                                ),
                            ),
                            cornerRadius = CornerRadius(cr, cr),
                            style = Stroke(width = strokePx * 1.6f),
                        )
                    }
                } else {
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(accentStart.copy(alpha = 0.7f), accentEnd.copy(alpha = 0.5f)),
                        ),
                        cornerRadius = CornerRadius(cr, cr),
                        style = Stroke(width = strokePx),
                    )
                }
            }
            .then(clickableModifier),
        content = content,
    )
}

/**
 * Glowing primary neon action button with animated border sheen and tactile ripple.
 */
@Composable
fun NeonGlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isSecondary: Boolean = false,
    enabled: Boolean = true,
    testTag: String? = null,
) {
    val shape = RoundedCornerShape(16.dp)
    val bgBrush = if (!isSecondary) {
        Brush.horizontalGradient(
            colors = if (enabled) {
                listOf(NeonPurple, NeonMagenta, NeonCyan.copy(alpha = 0.92f))
            } else {
                listOf(ElevatedPlum, MidnightCard)
            },
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(ElevatedPlum.copy(alpha = 0.92f), MidnightCard.copy(alpha = 0.95f)),
        )
    }
    val borderStroke = if (isSecondary) {
        BorderStroke(1.2.dp, Brush.horizontalGradient(listOf(NeonPurpleBright.copy(alpha = 0.7f), NeonCyan.copy(alpha = 0.7f))))
    } else {
        BorderStroke(1.dp, Color.White.copy(alpha = if (enabled) 0.28f else 0.1f))
    }

    val tagMod = if (testTag != null) Modifier.testTag(testTag) else Modifier

    Surface(
        modifier = modifier
            .then(tagMod)
            .heightIn(min = 52.dp)
            .shadow(
                elevation = if (enabled && !isSecondary) 14.dp else 4.dp,
                shape = shape,
                ambientColor = NeonPurple.copy(alpha = 0.55f),
                spotColor = NeonCyan.copy(alpha = 0.55f),
            ),
        shape = shape,
        color = Color.Transparent,
        border = borderStroke,
    ) {
        Box(
            modifier = Modifier
                .background(bgBrush)
                .clickable(
                    enabled = enabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                    onClick = onClick,
                )
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (enabled) TextPrimary else TextMuted,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = if (enabled) TextPrimary else TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun NeonTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MidnightCard.copy(alpha = 0.85f))
                    .border(1.dp, NeonPurple.copy(alpha = 0.4f), CircleShape)
                    .testTag("back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
        }
        Box(modifier = Modifier.weight(1f)) {
            androidx.compose.foundation.layout.Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeonCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun StarRow(
    stars: Int,
    maxStars: Int = 3,
    starSize: Dp = 18.dp,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 1..maxStars) {
            val filled = i <= stars
            Icon(
                imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = null,
                tint = if (filled) StarGold else TextMuted.copy(alpha = 0.5f),
                modifier = Modifier.size(starSize),
            )
        }
    }
}

/**
 * Loads bundled offline puzzle photos smoothly with Coil AsyncImage + LocalInspectionMode preview guard.
 */
@Composable
fun PuzzlePhotoImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}
