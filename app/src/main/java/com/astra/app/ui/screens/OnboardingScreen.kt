package com.astra.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.app.ui.components.AstraBrandLockup
import com.astra.app.ui.components.AstraLogoMark
import com.astra.app.ui.components.AstraWordmark
import com.astra.app.ui.theme.tabular
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private val OnboardingBg = Color(0xFF0A0A0B)
private val OnboardingCard = Color(0xFF141416)
private val OnboardingBorder = Color(0xFF232327)
private val OnboardingPrimaryText = Color(0xFFF5F5F7)
private val OnboardingSecondaryText = Color(0xFF8E8E98)
private val OnboardingElectricBlue = Color(0xFF3E8EF7)
private val OnboardingIceBlue = Color(0xFF7AC9FF)
private val OnboardingGold = Color(0xFFF59E0B)
private val OnboardingEmerald = Color(0xFF22C55E)

private val CritSpringFloat = spring<Float>(dampingRatio = 0.85f, stiffness = 320f)
private val CritSpringDp = spring<androidx.compose.ui.unit.Dp>(dampingRatio = 0.85f, stiffness = 320f)

private data class OnboardingSlideCopy(
    val title: String,
    val subtitle: String
)

private val slideCopies = listOf(
    OnboardingSlideCopy(
        title = "Precision fitness,\ndesigned for clarity.",
        subtitle = "Workouts, nutrition, sleep, and daily execution unified in one fast obsidian space."
    ),
    OnboardingSlideCopy(
        title = "Every calorie and\nmacro, effortlessly clear.",
        subtitle = "Instant barcode scanning, whole-food catalog, and adaptive targets that move with you."
    ),
    OnboardingSlideCopy(
        title = "Lift with intent.\nBreak your records.",
        subtitle = "Real-time set progression, automatic PR detection, and isolated session history."
    ),
    OnboardingSlideCopy(
        title = "Weekly trends that\nguide your recovery.",
        subtitle = "Track training volume, sleep consistency, and daily readiness at a glance."
    ),
    OnboardingSlideCopy(
        title = "Your training,\nsynced everywhere",
        subtitle = "Sign in with Google to bind your isolated cloud vault and back up workout photos."
    )
)

@Composable
fun OnboardingScreen(
    initialPage: Int = 0,
    isSigningIn: Boolean = false,
    authError: String? = null,
    onContinueWithGoogle: () -> Unit,
    onContinueAsGuest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pageCount = 5
    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, pageCount - 1),
        pageCount = { pageCount }
    )
    val scope = rememberCoroutineScope()

    LaunchedEffect(initialPage) {
        val target = initialPage.coerceIn(0, pageCount - 1)
        if (pagerState.currentPage != target && target == pageCount - 1) {
            pagerState.scrollToPage(target)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(OnboardingBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Subtle atmospheric top radial glow on Slide 1 and Slide 5
        val glowAlpha by animateFloatAsState(
            targetValue = when (pagerState.currentPage) {
                0, 4 -> 0.24f
                else -> 0.12f
            },
            animationSpec = CritSpringFloat,
            label = "onboardingTopGlow"
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        OnboardingElectricBlue.copy(alpha = glowAlpha),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.16f),
                    radius = size.width * 0.78f
                ),
                radius = size.width * 0.78f,
                center = Offset(size.width * 0.5f, size.height * 0.16f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            // Top bar: minimal ASTRA mark left, Skip > right on Slides 1–4
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AstraBrandLockup(
                    markSize = 20.dp,
                    wordmarkWidth = 74.dp,
                    spacing = 8.dp,
                    tint = Color.White
                )
                if (pagerState.currentPage < pageCount - 1) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(enabled = !isSigningIn) {
                                scope.launch {
                                    pagerState.animateScrollToPage(
                                        page = pageCount - 1,
                                        animationSpec = CritSpringFloat
                                    )
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Skip",
                            color = OnboardingSecondaryText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Skip onboarding",
                            tint = OnboardingSecondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Visual showcase pager
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = !isSigningIn,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
                val isFocused = pagerState.currentPage == page

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = -pageOffset * 36.dp.toPx()
                            alpha = 1f - absOffset * 0.45f
                            val scale = 1f - absOffset * 0.05f
                            scaleX = scale
                            scaleY = scale
                        },
                    contentAlignment = Alignment.Center
                ) {
                    when (page) {
                        0 -> SlideBrandReveal(isFocused = isFocused)
                        1 -> SlideNutritionMacros(isFocused = isFocused)
                        2 -> SlideWorkoutProgression(isFocused = isFocused)
                        3 -> SlideWeeklyTrends(isFocused = isFocused)
                        4 -> SlideAuthShowcase(isFocused = isFocused)
                    }
                }
            }

            // Bottom-left editorial copy + page indicator + white pill CTA
            val copy = slideCopies[pagerState.currentPage]
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = copy.title,
                        color = OnboardingPrimaryText,
                        fontSize = 28.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = copy.subtitle,
                        color = OnboardingSecondaryText,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                }

                // Horizontal pill page indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pageCount) { index ->
                        val active = index == pagerState.currentPage
                        val pillWidth by animateDpAsState(
                            targetValue = if (active) 24.dp else 7.dp,
                            animationSpec = CritSpringDp,
                            label = "pagePill_$index"
                        )
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(pillWidth)
                                .clip(CircleShape)
                                .background(if (active) OnboardingPrimaryText else Color(0xFF2C2C32))
                        )
                    }
                }

                if (pagerState.currentPage < pageCount - 1) {
                    Button(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    page = (pagerState.currentPage + 1).coerceAtMost(pageCount - 1),
                                    animationSpec = CritSpringFloat
                                )
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = OnboardingBg
                        ),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Text(
                            text = "Continue",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OnboardingBg
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!authError.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF2B1215),
                                border = BorderStroke(1.dp, Color(0xFF7F1D1D)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = authError,
                                    color = Color(0xFFFCA5A5),
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        Button(
                            onClick = onContinueWithGoogle,
                            enabled = !isSigningIn,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = OnboardingBg,
                                disabledContainerColor = Color.White.copy(alpha = 0.85f),
                                disabledContentColor = OnboardingBg
                            ),
                            contentPadding = PaddingValues(vertical = 15.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(
                                    color = OnboardingBg,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Signing in...",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnboardingBg
                                )
                            } else {
                                GoogleMarkBadge()
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Continue with Google",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnboardingBg
                                )
                            }
                        }

                        TextButton(
                            onClick = onContinueAsGuest,
                            enabled = !isSigningIn,
                            modifier = Modifier.height(40.dp)
                        ) {
                            Text(
                                text = "Continue offline as Guest",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = OnboardingSecondaryText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlideBrandReveal(isFocused: Boolean) {
    val scaleAnim = remember { Animatable(0.88f) }
    val glowAnim = remember { Animatable(0f) }
    val taglineAlpha = remember { Animatable(0f) }

    LaunchedEffect(isFocused) {
        if (isFocused) {
            scaleAnim.snapTo(0.88f)
            glowAnim.snapTo(0f)
            taglineAlpha.snapTo(0f)
            launch { scaleAnim.animateTo(1f, CritSpringFloat) }
            launch { glowAnim.animateTo(1f, tween(650, easing = FastOutSlowInEasing)) }
            delay(180)
            taglineAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
    }

    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.size(260.dp)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        OnboardingElectricBlue.copy(alpha = 0.28f * glowAnim.value),
                        OnboardingIceBlue.copy(alpha = 0.12f * glowAnim.value),
                        Color.Transparent
                    )
                ),
                radius = size.minDimension / 2f
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.graphicsLayer {
                scaleX = scaleAnim.value
                scaleY = scaleAnim.value
            }
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                OnboardingElectricBlue.copy(alpha = 0.28f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                AstraLogoMark(
                    size = 76.dp,
                    tint = Color.White
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.alpha(taglineAlpha.value)
            ) {
                AstraWordmark(
                    modifier = Modifier.width(188.dp),
                    tint = Color.White
                )
                Text(
                    text = "PERSONAL PERFORMANCE OS",
                    color = OnboardingIceBlue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}

@Composable
private fun SlideNutritionMacros(isFocused: Boolean) {
    val ringSweep = remember { Animatable(0f) }
    var showCard by remember { mutableStateOf(false) }
    var showProtein by remember { mutableStateOf(false) }
    var showCarbs by remember { mutableStateOf(false) }
    var showFat by remember { mutableStateOf(false) }

    LaunchedEffect(isFocused) {
        if (isFocused) {
            showCard = false
            showProtein = false
            showCarbs = false
            showFat = false
            ringSweep.snapTo(0f)
            showCard = true
            delay(100)
            launch { ringSweep.animateTo(0.78f, tween(780, easing = FastOutSlowInEasing)) }
            delay(160)
            showProtein = true
            delay(90)
            showCarbs = true
            delay(90)
            showFat = true
        }
    }

    AnimatedVisibility(
        visible = showCard,
        enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.94f, animationSpec = CritSpringFloat)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = OnboardingCard,
            border = BorderStroke(1.dp, OnboardingBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.size(148.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 12.dp.toPx()
                        val diameter = size.minDimension - strokePx
                        val topLeft = Offset(strokePx / 2f, strokePx / 2f)
                        val arcSize = Size(diameter, diameter)
                        drawArc(
                            color = Color(0xFF1F1F23),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(OnboardingElectricBlue, OnboardingIceBlue, OnboardingElectricBlue)
                            ),
                            startAngle = -90f,
                            sweepAngle = 360f * ringSweep.value,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${(ringSweep.value * 2400).toInt()}",
                            color = OnboardingPrimaryText,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineMedium.tabular()
                        )
                        Text(
                            text = "of 2,400 kcal",
                            color = OnboardingSecondaryText,
                            fontSize = 12.sp,
                            style = MaterialTheme.typography.labelMedium.tabular()
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showProtein,
                            enter = fadeIn(tween(240)) + slideInVertically(animationSpec = tween(260)) { it / 3 }
                        ) {
                            MacroPreviewPill("Protein", "148g", OnboardingElectricBlue)
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showCarbs,
                            enter = fadeIn(tween(240)) + slideInVertically(animationSpec = tween(260)) { it / 3 }
                        ) {
                            MacroPreviewPill("Carbs", "210g", OnboardingIceBlue)
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showFat,
                            enter = fadeIn(tween(240)) + slideInVertically(animationSpec = tween(260)) { it / 3 }
                        ) {
                            MacroPreviewPill("Fat", "58g", OnboardingGold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroPreviewPill(label: String, value: String, dotColor: Color) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0E0E10),
        border = BorderStroke(1.dp, Color(0xFF1F1F23)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(label, color = OnboardingSecondaryText, fontSize = 11.sp)
            }
            Text(
                text = value,
                color = OnboardingPrimaryText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium.tabular()
            )
        }
    }
}

@Composable
private fun SlideWorkoutProgression(isFocused: Boolean) {
    var row1 by remember { mutableStateOf(false) }
    var row2 by remember { mutableStateOf(false) }
    var row3 by remember { mutableStateOf(false) }

    LaunchedEffect(isFocused) {
        if (isFocused) {
            row1 = false
            row2 = false
            row3 = false
            delay(80)
            row1 = true
            delay(170)
            row2 = true
            delay(170)
            row3 = true
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AnimatedVisibility(
            visible = row1,
            enter = fadeIn(tween(260)) + slideInVertically(animationSpec = tween(280)) { it / 3 }
        ) {
            MilestoneRowCard(
                title = "Bench Press · 80 kg × 8",
                subtitle = "Completed 4 working sets",
                accentColor = OnboardingElectricBlue,
                isPr = false
            )
        }
        AnimatedVisibility(
            visible = row2,
            enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.92f, animationSpec = CritSpringFloat)
        ) {
            MilestoneRowCard(
                title = "New PR Detected",
                subtitle = "1RM climbed to 101.3 kg (+3.8 kg)",
                accentColor = OnboardingGold,
                isPr = true
            )
        }
        AnimatedVisibility(
            visible = row3,
            enter = fadeIn(tween(260)) + slideInVertically(animationSpec = tween(280)) { it / 3 }
        ) {
            MilestoneRowCard(
                title = "Volume +12% this week",
                subtitle = "Consistent progressive overload",
                accentColor = OnboardingEmerald,
                isPr = false
            )
        }
    }
}

@Composable
private fun MilestoneRowCard(
    title: String,
    subtitle: String,
    accentColor: Color,
    isPr: Boolean
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = OnboardingCard,
        border = BorderStroke(1.dp, if (isPr) OnboardingGold.copy(alpha = 0.6f) else OnboardingBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPr) Icons.Default.EmojiEvents else Icons.Default.Check,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = OnboardingPrimaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    color = OnboardingSecondaryText,
                    fontSize = 12.sp
                )
            }
            if (isPr) {
                Surface(
                    shape = CircleShape,
                    color = OnboardingGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, OnboardingGold.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "PR",
                        color = OnboardingGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SlideWeeklyTrends(isFocused: Boolean) {
    val pathProgress = remember { Animatable(0f) }
    var showCallouts by remember { mutableStateOf(false) }

    LaunchedEffect(isFocused) {
        if (isFocused) {
            showCallouts = false
            pathProgress.snapTo(0f)
            delay(100)
            pathProgress.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
            showCallouts = true
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = OnboardingCard,
        border = BorderStroke(1.dp, OnboardingBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = null,
                        tint = OnboardingElectricBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Consistency Index",
                        color = OnboardingPrimaryText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "Last 7 Days",
                    color = OnboardingSecondaryText,
                    fontSize = 12.sp
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val points = listOf(
                        Offset(0f, h * 0.78f),
                        Offset(w * 0.18f, h * 0.66f),
                        Offset(w * 0.36f, h * 0.70f),
                        Offset(w * 0.56f, h * 0.42f),
                        Offset(w * 0.76f, h * 0.32f),
                        Offset(w * 0.96f, h * 0.16f)
                    )

                    // Subtle grid lines
                    for (i in 1..3) {
                        val y = h * (i / 4f)
                        drawLine(
                            color = Color(0xFF1F1F24),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    val fullPath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            val prev = points[i - 1]
                            val cur = points[i]
                            val midX = (prev.x + cur.x) / 2f
                            cubicTo(midX, prev.y, midX, cur.y, cur.x, cur.y)
                        }
                    }

                    val measure = PathMeasure().apply { setPath(fullPath, false) }
                    val drawn = Path()
                    measure.getSegment(0f, measure.length * pathProgress.value, drawn, true)

                    drawPath(
                        path = drawn,
                        color = OnboardingElectricBlue.copy(alpha = 0.25f),
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = drawn,
                        brush = Brush.horizontalGradient(listOf(OnboardingElectricBlue, OnboardingIceBlue)),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    if (pathProgress.value > 0.05f) {
                        val pos = measure.getPosition(measure.length * pathProgress.value)
                        drawCircle(
                            color = OnboardingIceBlue.copy(alpha = 0.35f),
                            radius = 9.dp.toPx(),
                            center = pos
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 4.5.dp.toPx(),
                            center = pos
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = showCallouts,
                enter = fadeIn(tween(320)) + slideInVertically(animationSpec = tween(300)) { it / 4 }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TrendCalloutPill(
                        label = "7-Day Streak",
                        value = "100%",
                        accent = OnboardingElectricBlue,
                        modifier = Modifier.weight(1f)
                    )
                    TrendCalloutPill(
                        label = "Readiness",
                        value = "92%",
                        accent = OnboardingEmerald,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TrendCalloutPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0E0E10),
        border = BorderStroke(1.dp, Color(0xFF1F1F23)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = OnboardingSecondaryText, fontSize = 12.sp)
            Text(
                text = value,
                color = accent,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall.tabular()
            )
        }
    }
}

@Composable
private fun SlideAuthShowcase(isFocused: Boolean) {
    val scaleAnim = remember { Animatable(0.9f) }
    LaunchedEffect(isFocused) {
        if (isFocused) {
            scaleAnim.snapTo(0.9f)
            scaleAnim.animateTo(1f, CritSpringFloat)
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scaleAnim.value
                scaleY = scaleAnim.value
            }
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            OnboardingElectricBlue.copy(alpha = 0.24f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            AstraLogoMark(size = 52.dp, tint = OnboardingIceBlue)
        }
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = OnboardingCard,
            border = BorderStroke(1.dp, OnboardingBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VaultCheckRow("Isolated personal SQLite vault per account")
                VaultCheckRow("Instant Google account switching & sign-out")
                VaultCheckRow("Offline-first workout photos backed up to Supabase")
            }
        }
    }
}

@Composable
private fun VaultCheckRow(label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(OnboardingElectricBlue.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = OnboardingIceBlue,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = label,
            color = OnboardingPrimaryText,
            fontSize = 13.sp,
            textAlign = TextAlign.Start
        )
    }
}

@Composable
private fun GoogleMarkBadge() {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(Color(0xFFF3F4F6)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "G",
            color = Color(0xFF1D4ED8),
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
