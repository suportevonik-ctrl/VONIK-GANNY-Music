package com.example.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

// Glassmorphic Card Container with customizable neon colors
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderWidth: Dp = 1.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0x22FFFFFF),
                        Color(0x0AFFFFFF)
                    )
                )
            )
            .background(GlassySurface)
            .drawBehind {
                // Subtle top light glow to simulate gloss
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x1AFFFFFF),
                            Color.Transparent
                        )
                    )
                )
            }
    ) {
        Column(
            modifier = Modifier
                .border(
                    width = borderWidth,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x33FFFFFF),
                            Color(0x05FFFFFF)
                        )
                    ),
                    shape = RoundedCornerShape(cornerRadius)
                )
                .padding(16.dp)
        ) {
            content()
        }
    }
}

// Premium GlowButton utilizing animated scale compression on press and subtle radial shadow glow
@Composable
fun GlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    glowColor: Color = PureWhite,
    isEnabled: Boolean = true,
    testTag: String = "glow_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium),
        label = "ButtonScale"
    )

    val shadowRadius by animateDpAsState(
        targetValue = if (isPressed) 6.dp else 12.dp,
        label = "GlowShadow"
    )

    Surface(
        modifier = modifier
            .testTag(testTag)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = DeepMatteBlack),
                enabled = isEnabled,
                onClick = onClick
            )
            .drawBehind {
                if (isEnabled) {
                    drawIntoCanvas { canvas ->
                        val paint = android.graphics.Paint().apply {
                            color = glowColor.copy(alpha = 0.25f).toArgb()
                            setShadowLayer(shadowRadius.toPx(), 0f, 0f, glowColor.copy(alpha = 0.25f).toArgb())
                        }
                        canvas.nativeCanvas.drawRoundRect(
                            0f, 0f, size.width, size.height,
                            28.dp.toPx(), 28.dp.toPx(),
                            paint
                        )
                    }
                }
            },
        shape = RoundedCornerShape(28.dp),
        color = if (isEnabled) PureWhite else CardBackground,
        contentColor = if (isEnabled) DeepMatteBlack else MutedText,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            )
        }
    }
}

// Glowing input fields with white borders on focused state
@Composable
fun GlowingTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: @Composable (() -> Unit)? = null,
    isPasswordField: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    testTag: String = ""
) {
    var isFocused by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    val animatedBorderColor by animateColorAsState(
        targetValue = if (isFocused) GlowNeonLime else Color(0x33FFFFFF),
        animationSpec = tween(300),
        label = "BorderColor"
    )

    val animatedGlowAlpha by animateFloatAsState(
        targetValue = if (isFocused) 0.15f else 0.0f,
        animationSpec = tween(300),
        label = "GlowAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .graphicsLayer {
                // Subtle scale focus animation
            }
            .drawBehind {
                if (animatedGlowAlpha > 0f) {
                    drawIntoCanvas { canvas ->
                        val paint = android.graphics.Paint().apply {
                            color = GlowNeonLime.copy(alpha = animatedGlowAlpha).toArgb()
                            setShadowLayer(8.dp.toPx(), 0f, 0f, GlowNeonLime.toArgb())
                        }
                        canvas.nativeCanvas.drawRoundRect(
                            0f, 0f, size.width, size.height,
                            16.dp.toPx(), 16.dp.toPx(),
                            paint
                        )
                    }
                }
            }
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused },
            placeholder = {
                Text(
                    text = placeholder,
                    color = MutedText,
                    fontSize = 15.sp
                )
            },
            leadingIcon = leadingIcon,
            trailingIcon = if (isPasswordField) {
                {
                    val desc = if (passwordVisible) "Ocultar senha" else "Mostrar senha"
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Default.Visibility
                            } else {
                                Icons.Default.VisibilityOff
                            },
                            contentDescription = desc,
                            tint = MutedText
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPasswordField && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = keyboardOptions,
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = FrostWhite,
                unfocusedTextColor = FrostWhite,
                focusedContainerColor = Color(0xFF161616),
                unfocusedContainerColor = Color(0xFF101010),
                focusedBorderColor = animatedBorderColor,
                unfocusedBorderColor = Color(0x22FFFFFF),
                cursorColor = PureWhite
            )
        )
    }
}


// Sound equalizer visualizer bar animations
@Composable
fun MusicVisualizer(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 12,
    barColor: Color = GlowNeonLime
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "Visualizer")
        
        for (i in 0 until barCount) {
            val duration = remember { (400..1000).random() }
            val delayValue = remember { (0..300).random() }
            
            val animatedHeightFraction by if (isPlaying) {
                infiniteTransition.animateFloat(
                    initialValue = 0.15f,
                    targetValue = 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = duration, delayMillis = delayValue, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "BarHeight_$i"
                )
            } else {
                remember { mutableStateOf(0.15f) }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(fraction = animatedHeightFraction)
                    .background(barColor, shape = RoundedCornerShape(2.dp))
            )
        }
    }
}
