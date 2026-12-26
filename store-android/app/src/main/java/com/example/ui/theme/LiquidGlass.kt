package com.example.ui.theme

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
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
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.StudentTab
import kotlinx.coroutines.launch

/**
 * iOS 27 Liquid Glass Design System
 * Features:
 * - Ultra-responsive 120Hz liquid spring physics
 * - Chromatic iridescent specular highlights
 * - Liquid glass morphing footer dock with elastic squeeze & pop
 * - GPU-accelerated graphicsLayer transformations for zero-lag 60/120fps motion
 */
object IOS27LiquidTokens {
    // Original Tab Active Violet (#7C3AED) as requested by user
    val SelectedTabViolet = Color(0xFF7C3AED)

    // Liquid Gradient Accents
    val LiquidPrimary = Color(0xFF6366F1) // Electric Iris
    val LiquidViolet = Color(0xFF7C3AED)  // Brand Violet
    val LiquidMagenta = Color(0xFFD946EF) // Neon Magenta
    val LiquidRose = Color(0xFFF43F5E)    // Vivid Coral Rose
    val LiquidCyan = Color(0xFF06B6D4)    // Cosmic Cyan
    val LiquidGreen = Color(0xFF10B981)   // Emerald Glass
    val LiquidAmber = Color(0xFFF59E0B)   // Amber Glow

    // Liquid Gradients
    val LiquidPillGradient = Brush.horizontalGradient(
        listOf(
            Color(0xFF6366F1),
            Color(0xFF8B5CF6),
            Color(0xFFD946EF),
            Color(0xFFEC4899)
        )
    )

    val LiquidSpecularGlow = Brush.linearGradient(
        colors = listOf(
            Color(0x80FFFFFF),
            Color(0x30FFFFFF),
            Color(0x05FFFFFF),
            Color(0x40FFFFFF)
        ),
        start = Offset(0f, 0f),
        end = Offset(400f, 400f)
    )

    // Frosted Glass Borders (chromatic dispersion & crystal refraction edges)
    val GlassBorderDark = Brush.linearGradient(
        colors = listOf(
            Color(0xA5FFFFFF),
            Color(0x60818CF8),
            Color(0x4038BDF8),
            Color(0x55D946EF),
            Color(0x80FFFFFF)
        ),
        start = Offset(0f, 0f),
        end = Offset(300f, 300f)
    )

    val GlassBorderLight = Brush.linearGradient(
        colors = listOf(
            Color(0xD8FFFFFF),
            Color(0x65818CF8),
            Color(0x4506B6D4),
            Color(0xA5FFFFFF)
        ),
        start = Offset(0f, 0f),
        end = Offset(300f, 300f)
    )

    // Dock Translucent Frosted Glass Backgrounds - 40% transparent glassmorphism (60% opacity)
    val DockFrostDark = Color(0x99121528)   // 40% transparent smoky obsidian frosted glass
    val DockFrostLight = Color(0x99FFFFFF)  // 40% transparent crystal pearl frosted glass
}

/**
 * Modifier for iOS 27 Liquid Ambient Background.
 * Renders subtle floating ambient liquid orbs with zero recomposition overhead.
 */
fun Modifier.ios27LiquidBackground(isDark: Boolean): Modifier = this.drawBehind {
    val w = size.width
    val h = size.height

    if (isDark) {
        // Subtle ambient liquid glow orbs (deep obsidian canvas with glowing sapphire & violet aura)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x184F46E5), Color(0x00000000)),
                center = Offset(w * 0.85f, h * 0.15f),
                radius = w * 0.75f
            ),
            center = Offset(w * 0.85f, h * 0.15f),
            radius = w * 0.75f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x147C3AED), Color(0x00000000)),
                center = Offset(w * 0.15f, h * 0.65f),
                radius = w * 0.8f
            ),
            center = Offset(w * 0.15f, h * 0.65f),
            radius = w * 0.8f
        )
    } else {
        // Pure pearlescent glass canvas with faint cosmic rose & azure glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x0F6366F1), Color(0x00000000)),
                center = Offset(w * 0.85f, h * 0.12f),
                radius = w * 0.7f
            ),
            center = Offset(w * 0.85f, h * 0.12f),
            radius = w * 0.7f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x0DEC4899), Color(0x00000000)),
                center = Offset(w * 0.15f, h * 0.65f),
                radius = w * 0.75f
            ),
            center = Offset(w * 0.15f, h * 0.65f),
            radius = w * 0.75f
        )
    }
}

/**
 * Modifier for iOS 27 Liquid Glass Card Surface.
 */
fun Modifier.ios27LiquidCard(
    isDark: Boolean,
    shape: Shape = RoundedCornerShape(22.dp),
    borderWidth: Dp = 1.dp
): Modifier = this
    .clip(shape)
    .background(
        if (isDark) Color(0xB814162B) else Color(0xEEFFFFFF)
    )
    .border(
        BorderStroke(
            borderWidth,
            if (isDark) IOS27LiquidTokens.GlassBorderDark else IOS27LiquidTokens.GlassBorderLight
        ),
        shape
    )

/**
 * Data class representing a Tab in the iOS 27 Liquid Dock.
 */
data class IOS27DockTab(
    val tab: StudentTab,
    val title: String,
    val icon: ImageVector
)

/**
 * iOS 27 Liquid Glass Footer Option Navigation Dock.
 * - Floating rounded capsule island
 * - Frosted liquid glass backdrop with specular edge highlights & frosted depth
 * - Active pill in user's original #7C3AED violet color with white disc & violet icon
 * - Fluid morphing liquid pill with spring bounce & haptic feedback
 * - GPU-optimized graphics layers for seamless 120Hz lag-free animations
 */
@Composable
fun IOS27LiquidFooterDock(
    currentTab: StudentTab,
    onTabSelected: (StudentTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = AppColors.isDark

    val tabs = remember {
        listOf(
            IOS27DockTab(StudentTab.HOME, "Home", Icons.Default.Home),
            IOS27DockTab(StudentTab.COURSES, "Course", Icons.Default.PlayArrow),
            IOS27DockTab(StudentTab.APPS, "App", Icons.Default.GridView),
            IOS27DockTab(StudentTab.SOFTWARE, "Software", Icons.Default.Laptop),
            IOS27DockTab(StudentTab.PROFILE, "Me", Icons.Default.Person)
        )
    }


    // Outer container positioned safely above system navigation bar (snug bottom position, no excess offset)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 2.dp, start = 10.dp, end = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        // Smoothly animated adaptive dock colors (equally transparent in light & dark modes)
        val dockBgColor by animateColorAsState(
            targetValue = if (isDark) IOS27LiquidTokens.DockFrostDark else IOS27LiquidTokens.DockFrostLight,
            animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
            label = "dockBgColor"
        )
        val dockStrokeColor by animateColorAsState(
            targetValue = if (isDark) Color(0x55475569) else Color(0x22475569),
            animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
            label = "dockStrokeColor"
        )

        Surface(
            shape = CircleShape,
            color = dockBgColor,
            shadowElevation = 0.dp,
            border = BorderStroke(
                width = 1.dp,
                color = dockStrokeColor
            ),
            modifier = Modifier
                .wrapContentWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = 0.75f,
                        stiffness = 600f
                    )
                )
        ) {
            Box(
                modifier = Modifier.wrapContentWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Specular Sheen Layer
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(CircleShape)
                        .drawBehind {
                            val w = size.width
                            val h = size.height

                            // Subtle reflection sheen
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x18FFFFFF),
                                        Color(0x04FFFFFF),
                                        Color.Transparent
                                    ),
                                    startY = 0f,
                                    endY = h * 0.55f
                                )
                            )

                            if (isDark) {
                                drawLine(
                                    brush = Brush.horizontalGradient(
                                        listOf(
                                            Color(0x00FFFFFF),
                                            Color(0x40FFFFFF),
                                            Color(0xAAFFFFFF),
                                            Color(0x40FFFFFF),
                                            Color(0x00FFFFFF)
                                        )
                                    ),
                                    start = Offset(w * 0.15f, 1f),
                                    end = Offset(w * 0.85f, 1f),
                                    strokeWidth = 1f
                                )
                            }
                        }
                )

                Row(
                    modifier = Modifier
                        .wrapContentWidth()
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { dockTab ->
                        IOS27LiquidDockItem(
                            isSelected = currentTab == dockTab.tab,
                            title = dockTab.title,
                            icon = dockTab.icon,
                            isDark = isDark,
                            onClick = {
                                if (currentTab != dockTab.tab) {
                                    onTabSelected(dockTab.tab)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Individual iOS 27 Liquid Dock Item with fluid spring expansion,
 * liquid ripple droplet pop, micro-tilt wiggle, and haptic feedback.
 * Uses the user's original #7C3AED violet color on active state with white inner badge!
 */
@Composable
private fun IOS27LiquidDockItem(
    isSelected: Boolean,
    title: String,
    icon: ImageVector,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val bounceAnim = remember { Animatable(1f) }
    val iconScaleAnim = remember { Animatable(1f) }
    val iconRotateAnim = remember { Animatable(0f) }
    val liquidPulseAnim = remember { Animatable(0f) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    // Ultra-snappy press compression (fluid liquid jelly feel)
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "ios27PressScale"
    )

    val currentScale = bounceAnim.value * pressScale

    // Unselected icon tint: frosted slate / subtle luminous tint
    val unselectedIconColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    // Original selected pill color: #7C3AED
    val activePillColor = IOS27LiquidTokens.SelectedTabViolet

    Row(
        modifier = Modifier
            .graphicsLayer {
                scaleX = currentScale
                scaleY = currentScale
            }
            .clip(CircleShape)
            .background(
                if (isSelected) activePillColor else Color.Transparent
            )
            .border(
                width = if (isSelected) 0.8.dp else 0.dp,
                color = if (isSelected) Color(0x60FFFFFF) else Color.Transparent,
                shape = CircleShape
            )
            .drawBehind {
                if (isSelected) {
                    // Frosted specular sheen on upper pill half
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(
                                Color(0x38FFFFFF),
                                Color(0x08FFFFFF),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.65f
                        )
                    )
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    try {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    } catch (_: Exception) {}

                    coroutineScope.launch {
                        // 1. Snappy liquid bounce pop (~160ms fluid overshoot)
                        launch {
                            bounceAnim.animateTo(0.80f, tween(35, easing = FastOutLinearInEasing))
                            bounceAnim.animateTo(
                                1.0f,
                                spring(
                                    dampingRatio = 0.46f, // Liquid under-damped spring expansion
                                    stiffness = 850f
                                )
                            )
                        }
                        // 2. Punchy dynamic icon pop
                        launch {
                            iconScaleAnim.animateTo(0.70f, tween(30))
                            iconScaleAnim.animateTo(
                                1.0f,
                                spring(dampingRatio = 0.42f, stiffness = 950f)
                            )
                        }
                        // 3. Playful iOS liquid wiggle
                        launch {
                            iconRotateAnim.animateTo(if (isSelected) 7f else -7f, tween(35))
                            iconRotateAnim.animateTo(
                                0f,
                                spring(dampingRatio = 0.52f, stiffness = 800f)
                            )
                        }
                        // 4. Liquid droplet ripple burst
                        launch {
                            liquidPulseAnim.snapTo(0f)
                            liquidPulseAnim.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
                        }
                    }
                    onClick()
                }
            )
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.70f,
                    stiffness = 480f
                )
            )
            .padding(
                start = if (isSelected) 5.dp else 4.dp,
                end = if (isSelected) 12.dp else 4.dp,
                top = 4.dp,
                bottom = 4.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon Container: White circle when selected (exact to user's original design)
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(
                    if (isSelected) Color.White else Color.Transparent
                )
                .drawBehind {
                    // Liquid droplet ripple burst on tap
                    if (liquidPulseAnim.value > 0f && liquidPulseAnim.value < 1f) {
                        val progress = liquidPulseAnim.value
                        val radius = size.minDimension * 0.5f * (0.8f + 0.6f * progress)
                        val alpha = (1f - progress) * 0.45f
                        drawCircle(
                            color = (if (isSelected) Color(0xFF7C3AED) else Color.White).copy(alpha = alpha),
                            radius = radius
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                // Tint is #7C3AED when on white badge, else frosted slate
                tint = if (isSelected) Color(0xFF7C3AED) else unselectedIconColor,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        scaleX = iconScaleAnim.value
                        scaleY = iconScaleAnim.value
                        rotationZ = iconRotateAnim.value
                    }
            )
        }

        // Active Tab Title with Smooth Fluid Slide & Fade
        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn(animationSpec = tween(120)) + expandHorizontally(
                animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f)
            ),
            exit = fadeOut(animationSpec = tween(80)) + shrinkHorizontally(
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 600f)
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    letterSpacing = (-0.2).sp,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Modifier that applies the iOS 27 Liquid Glass Frost Effect to any card, pill, chip or clickable option
 * WITHOUT changing its original background or text color!
 * Adds:
 * - Upper frosted specular sheen reflection
 * - Fine specular glass border highlight
 */
fun Modifier.liquidGlassFrost(
    shape: Shape = RoundedCornerShape(50),
    borderWidth: Dp = 1.dp,
    borderColor: Color = Color(0x45FFFFFF),
    sheenAlpha: Float = 0.32f
): Modifier = this
    .border(width = borderWidth, color = borderColor, shape = shape)
    .drawBehind {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = sheenAlpha),
                    Color.White.copy(alpha = sheenAlpha * 0.2f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = size.height * 0.62f
            )
        )
    }

/**
 * Universal iOS 27 Liquid Glass Action Button.
 * Applies the frosted glass liquid look to all major interactive actions
 * (e.g. "Buy Now", "Start Now", "Download", "Install", etc.).
 * Includes:
 * - Frosted glass translucent sheen
 * - Specular iridescent top highlight
 * - Jelly spring touch press compression & elastic pop
 * - Haptic feedback tick
 * - Ambient colored frost aura
 */
@Composable
fun IOS27LiquidActionButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = Color(0xFF7C3AED),
    contentColor: Color = Color.White,
    shape: Shape = RoundedCornerShape(50),
    enabled: Boolean = true,
    height: Dp = 46.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
) {
    val coroutineScope = rememberCoroutineScope()
    val bounceAnim = remember { Animatable(1f) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "liquidBtnPress"
    )

    val currentScale = bounceAnim.value * pressScale

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = currentScale
                scaleY = currentScale
            }
            .clip(shape)
            .background(containerColor)
            .border(
                BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(
                            Color(0x80FFFFFF),
                            Color(0x30FFFFFF),
                            Color(0x75FFFFFF)
                        )
                    )
                ),
                shape
            )
            .drawBehind {
                // Frosted top specular sheen
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x40FFFFFF),
                            Color(0x10FFFFFF),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.65f
                    )
                )
            }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    try {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    } catch (_: Exception) {}

                    coroutineScope.launch {
                        bounceAnim.animateTo(0.88f, tween(30, easing = FastOutLinearInEasing))
                        bounceAnim.animateTo(
                            1.0f,
                            spring(
                                dampingRatio = 0.48f,
                                stiffness = 850f
                            )
                        )
                    }
                    onClick()
                }
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = contentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                letterSpacing = (-0.1).sp
            )
        }
    }
}
