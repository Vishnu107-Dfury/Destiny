package com.viznu.destiny.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardTravel
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import com.viznu.destiny.ui.theme.DestinySignatureFontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viznu.destiny.domain.model.BudgetTierEstimate
import com.viznu.destiny.ui.theme.DestinyRadii
import com.viznu.destiny.ui.theme.DestinySpacing
import com.viznu.destiny.ui.theme.DestinyTheme
import com.viznu.destiny.ui.theme.DestinyThemeTokens

@Composable
fun DestinyPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(DestinyRadii.Small),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.5.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(DestinySpacing.sm))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun DestinySecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 50.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 13.dp),
        enabled = enabled,
        shape = RoundedCornerShape(DestinyRadii.Small),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(DestinySpacing.sm))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Editorial Card Container — uses surface container elevation instead of 1dp borders.
 * Keeps optional backgroundColor/borderColor parameters with defaults for compatibility.
 */
@Composable
fun DestinyCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    @Suppress("UNUSED_PARAMETER") borderColor: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(DestinyRadii.Card)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = shape,
        color = backgroundColor,
        tonalElevation = 1.dp
    ) {
        Box(modifier = Modifier.padding(DestinySpacing.lg)) {
            content()
        }
    }
}

@Composable
fun DestinySignatureWordmark(
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "Destiny",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = DestinySignatureFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    lineHeight = 32.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            // Curved dotted flight trail left behind by the mono-pink flamingo at the right corner
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 1.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .width(18.dp)
                        .height(16.dp)
                ) {
                    val trailPath = Path().apply {
                        moveTo(0f, size.height * 0.85f)
                        quadraticBezierTo(size.width * 0.45f, size.height * 0.25f, size.width, size.height * 0.48f)
                    }
                    drawPath(
                        path = trailPath,
                        color = Color(0xFFE8789F).copy(alpha = 0.78f),
                        style = Stroke(
                            width = 1.8.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 5f), 0f)
                        )
                    )
                }
                MonoPinkFlamingoMark(size = 19.dp)
            }
        }
        val swoopColor = MaterialTheme.colorScheme.primary
        Canvas(
            modifier = Modifier
                .width(76.dp)
                .height(5.dp)
        ) {
            val path = Path().apply {
                moveTo(0f, size.height * 0.7f)
                quadraticBezierTo(size.width * 0.45f, 0f, size.width, size.height * 0.8f)
            }
            drawPath(
                path = path,
                color = swoopColor,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun DestinyTopBar(
    temperatureText: String = "",
    onMenuClick: () -> Unit,
    onNotificationsClick: () -> Unit = {},
    showNotificationBadge: Boolean = false,
    onWeatherClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    isMenuOpen: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .statusBarsPadding()
            .padding(horizontal = DestinySpacing.lg, vertical = DestinySpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DestinySpacing.sm)
        ) {
            DestinyBirdLogo(size = 32.dp)
            DestinySignatureWordmark()
        }

        // Notification bell icon at top-left side of the hamburger button + staggered burger menu
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = onNotificationsClick,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications and updates",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                    if (showNotificationBadge) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }

            AnimatedHamburgerButton(
                isOpen = isMenuOpen,
                onClick = onMenuClick
            )
        }
    }
}

@Composable
fun AnimatedHamburgerButton(
    isOpen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val topRotation by animateFloatAsState(
        targetValue = if (isOpen) 45f else 0f,
        animationSpec = tween(260),
        label = "TopBarRot"
    )
    val bottomRotation by animateFloatAsState(
        targetValue = if (isOpen) -45f else 0f,
        animationSpec = tween(260),
        label = "BotBarRot"
    )
    val topOffsetY by animateDpAsState(
        targetValue = if (isOpen) 6.dp else 0.dp,
        animationSpec = tween(260),
        label = "TopBarOffset"
    )
    val bottomOffsetY by animateDpAsState(
        targetValue = if (isOpen) (-6).dp else 0.dp,
        animationSpec = tween(260),
        label = "BotBarOffset"
    )
    val middleAlpha by animateFloatAsState(
        targetValue = if (isOpen) 0f else 1f,
        animationSpec = tween(180),
        label = "MidBarAlpha"
    )
    val middleWidth by animateDpAsState(
        targetValue = if (isOpen) 6.dp else 14.dp,
        animationSpec = tween(240),
        label = "MidBarWidth"
    )

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 3.dp,
        modifier = modifier.size(48.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.End
        ) {
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(2.5.dp)
                    .graphicsLayer {
                        translationY = topOffsetY.toPx()
                        rotationZ = topRotation
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .background(MaterialTheme.colorScheme.onSurface)
            )
            Box(
                modifier = Modifier
                    .width(middleWidth)
                    .height(2.5.dp)
                    .graphicsLayer { alpha = middleAlpha }
                    .clip(RoundedCornerShape(999.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
            Box(
                modifier = Modifier
                    .width(if (isOpen) 20.dp else 17.dp)
                    .height(2.5.dp)
                    .graphicsLayer {
                        translationY = bottomOffsetY.toPx()
                        rotationZ = bottomRotation
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .background(MaterialTheme.colorScheme.onSurface)
            )
        }
    }
}

@Composable
fun DestinyQuickActionPills(
    onPlanTripClick: () -> Unit,
    onSharedExpensesClick: () -> Unit = {},
    onExploreClick: () -> Unit,
    onDiscoveryClick: () -> Unit = {},
    onTodoClick: () -> Unit,
    onTravelAssistanceClick: () -> Unit,
    weatherLabel: String = "Weather",
    weatherTemp: Int? = null,
    weatherCondition: String = "",
    rainProbability: Int = 0,
    windSpeedKm: Int = 0,
    onWeatherClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ext = DestinyThemeTokens.extendedColors
    val condLower = weatherCondition.lowercase()
    val hasRain = condLower.contains("rain") || condLower.contains("shower") || condLower.contains("thunder") || rainProbability >= 30
    val hasCloud = hasRain || condLower.contains("cloud") || condLower.contains("mist") || condLower.contains("fog") || condLower.contains("overcast")
    val pillTempText = weatherTemp?.let { "${it}°" } ?: weatherLabel

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = DestinySpacing.lg, vertical = DestinySpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(DestinySpacing.sm)
    ) {
        item(key = "pill_plan") {
            ActionPillChip("Plan Trip", Icons.Default.CardTravel, MaterialTheme.colorScheme.primary, onPlanTripClick)
        }
        item(key = "pill_expenses") {
            ActionPillChip("Shared Expenses", Icons.Rounded.AccountBalanceWallet, ext.settledGreen, onSharedExpensesClick)
        }
        item(key = "pill_discovery") {
            ActionPillChip("Discovery", Icons.Default.AutoAwesome, MaterialTheme.colorScheme.primary, onDiscoveryClick)
        }
        item(key = "pill_weather") {
            Surface(
                onClick = onWeatherClick,
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 4.dp,
                tonalElevation = 2.dp,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = DestinySpacing.md, vertical = DestinySpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Mini painted atmospheric Weather scene (Sun/Moon + Cloud + Rain/Wind)
                    Canvas(modifier = Modifier.size(22.dp)) {
                        val w = size.width
                        val h = size.height
                        if (!hasRain) {
                            drawCircle(
                                color = Color(0xFFFACC15),
                                radius = w * 0.24f,
                                center = androidx.compose.ui.geometry.Offset(w * 0.65f, h * 0.34f)
                            )
                        }
                        if (hasCloud) {
                            drawCircle(Color(0xFFE2E8F0), radius = w * 0.22f, center = androidx.compose.ui.geometry.Offset(w * 0.36f, h * 0.48f))
                            drawCircle(Color(0xFFF8FAFC), radius = w * 0.25f, center = androidx.compose.ui.geometry.Offset(w * 0.56f, h * 0.44f))
                            drawRoundRect(
                                color = Color(0xFFF1F5F9),
                                topLeft = androidx.compose.ui.geometry.Offset(w * 0.20f, h * 0.46f),
                                size = androidx.compose.ui.geometry.Size(w * 0.58f, h * 0.24f),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.12f)
                            )
                        }
                        if (hasRain) {
                            drawLine(Color(0xFF38BDF8), androidx.compose.ui.geometry.Offset(w * 0.34f, h * 0.74f), androidx.compose.ui.geometry.Offset(w * 0.29f, h * 0.90f), strokeWidth = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                            drawLine(Color(0xFF38BDF8), androidx.compose.ui.geometry.Offset(w * 0.52f, h * 0.74f), androidx.compose.ui.geometry.Offset(w * 0.47f, h * 0.90f), strokeWidth = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                            drawLine(Color(0xFF38BDF8), androidx.compose.ui.geometry.Offset(w * 0.70f, h * 0.74f), androidx.compose.ui.geometry.Offset(w * 0.65f, h * 0.90f), strokeWidth = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                        }
                    }
                    Text(
                        text = pillTempText,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (weatherTemp != null) {
                        Text(
                            text = "• ${rainProbability}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF38BDF8)
                        )
                        Text(
                            text = "• ${windSpeedKm}km/h",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF67E8F9)
                        )
                    }
                }
            }
        }
        item(key = "pill_explore") {
            ActionPillChip("Explore", Icons.Default.Explore, ext.oceanAccent, onExploreClick)
        }
        item(key = "pill_todo") {
            ActionPillChip("To-Do List", Icons.Default.Checklist, ext.ratingAmber, onTodoClick)
        }
    }
}

@Composable
private fun ActionPillChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 4.dp,
        tonalElevation = 2.dp,
        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = DestinySpacing.lg, vertical = DestinySpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DestinySpacing.sm)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DestinyNavWheelGraphic(
    rotationDegrees: Float,
    rimColor: Color,
    hubAccentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(28.dp)
            .graphicsLayer { rotationZ = rotationDegrees }
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension * 0.43f

        // Outer steering/travel wheel rim
        drawCircle(
            color = rimColor,
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
        )
        // Subtle inner rim highlight
        drawCircle(
            color = rimColor.copy(alpha = 0.32f),
            radius = radius * 0.78f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )
        // 3 radial spokes forming the classic Y steering wheel (upper-left, upper-right, bottom)
        listOf(210.0, 330.0, 90.0).forEach { angleDeg ->
            val rad = Math.toRadians(angleDeg)
            val startR = radius * 0.28f
            val endR = radius * 0.94f
            drawLine(
                color = rimColor,
                start = Offset(
                    cx + (startR * cos(rad)).toFloat(),
                    cy + (startR * sin(rad)).toFloat()
                ),
                end = Offset(
                    cx + (endR * cos(rad)).toFloat(),
                    cy + (endR * sin(rad)).toFloat()
                ),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        // Center hub ring & coral accent dot
        drawCircle(
            color = rimColor,
            radius = radius * 0.30f,
            center = Offset(cx, cy),
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
            color = hubAccentColor,
            radius = radius * 0.17f,
            center = Offset(cx, cy)
        )
    }
}

@Composable
fun DestinyBottomNav(
    selectedIndex: Int,
    onHomeClick: () -> Unit,
    onGroupChatClick: () -> Unit,
    onAddExpensesClick: () -> Unit,
    onStartJourneyClick: () -> Unit,
    modifier: Modifier = Modifier,
    initialExpanded: Boolean = false
) {
    val items = listOf(
        Triple("Home", Icons.Outlined.Home to Icons.Rounded.Home, onHomeClick),
        Triple("Chat", Icons.Outlined.Forum to Icons.Rounded.Forum, onGroupChatClick),
        Triple("My Wallet", Icons.Outlined.AccountBalanceWallet to Icons.Rounded.AccountBalanceWallet, onAddExpensesClick),
        Triple("Map", Icons.Outlined.Map to Icons.Rounded.Map, onStartJourneyClick)
    )

    var isExpanded by remember { mutableStateOf(initialExpanded) }
    val wheelDiameter = 56.dp

    val wheelRotation by animateFloatAsState(
        targetValue = if (isExpanded) 360f else 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "WheelRollRotation"
    )
    val revealFraction by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "WheelNavReveal"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 14.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        val expandedWidth = maxWidth.coerceAtLeast(wheelDiameter)
        val containerWidth by animateDpAsState(
            targetValue = if (isExpanded) expandedWidth else wheelDiameter,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            label = "WheelBarWidth"
        )

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = if (isExpanded || revealFraction > 0.05f) {
                MaterialTheme.colorScheme.surfaceContainerHighest
            } else {
                MaterialTheme.colorScheme.primaryContainer
            },
            border = BorderStroke(
                width = 1.4.dp,
                color = if (isExpanded) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)
                } else {
                    MaterialTheme.colorScheme.primary
                }
            ),
            shadowElevation = if (isExpanded) 12.dp else 8.dp,
            tonalElevation = 0.dp,
            modifier = Modifier
                .width(containerWidth)
                .height(wheelDiameter)
                .clip(RoundedCornerShape(999.dp))
                .clipToBounds()
        ) {
            Row(
                modifier = Modifier
                    .wrapContentWidth(align = Alignment.Start, unbounded = true)
                    .width(expandedWidth)
                    .height(wheelDiameter)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Bottom-left Rolling Wheel Toggle Button
                Surface(
                    onClick = { isExpanded = !isExpanded },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .size(48.dp)
                        .semantics {
                            contentDescription = if (isExpanded) {
                                "Close navigation bar"
                            } else {
                                "Open navigation bar"
                            }
                        }
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        DestinyNavWheelGraphic(
                            rotationDegrees = wheelRotation,
                            rimColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            hubAccentColor = Color(0xFFFE1256)
                        )
                    }
                }

                // 4 Navigation Items unrolling smoothly from left to right
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 4.dp, end = 2.dp)
                        .graphicsLayer {
                            alpha = revealFraction.coerceIn(0f, 1f)
                            translationX = (1f - revealFraction) * -28.dp.toPx()
                        },
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { idx, (label, icons, onClick) ->
                        val isSelected = idx == selectedIndex
                        val icon = if (isSelected) icons.second else icons.first
                        Surface(
                            onClick = {
                                if (isExpanded) {
                                    onClick()
                                }
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                Color.Transparent
                            },
                            border = if (isSelected) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                            } else {
                                null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 46.dp)
                                .semantics {
                                    contentDescription = label
                                    selected = isSelected
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 5.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.5.sp,
                                        lineHeight = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DestinyBottomNavCollapsedPreview() {
    DestinyTheme(darkTheme = false) {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background).padding(vertical = 8.dp)) {
            DestinyBottomNav(
                selectedIndex = 0,
                onHomeClick = {},
                onGroupChatClick = {},
                onAddExpensesClick = {},
                onStartJourneyClick = {},
                initialExpanded = false
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DestinyBottomNavExpandedDarkPreview() {
    DestinyTheme(darkTheme = true) {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background).padding(vertical = 8.dp)) {
            DestinyBottomNav(
                selectedIndex = 2,
                onHomeClick = {},
                onGroupChatClick = {},
                onAddExpensesClick = {},
                onStartJourneyClick = {},
                initialExpanded = true
            )
        }
    }
}

@Composable
fun FinzoFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shadowElevation = 6.dp,
        modifier = modifier
            .size(60.dp)
            .defaultMinSize(minWidth = 56.dp, minHeight = 56.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            FinzoMascot(size = 42.dp, mood = FinzoMood.EXCITED)
        }
    }
}

@Composable
fun CheckpointProgressCard(
    destination: String,
    completedCount: Int,
    totalCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = if (totalCount > 0) (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) else 0f
    DestinyCard(
        onClick = onClick,
        backgroundColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DestinySpacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DestinySpacing.sm),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Route,
                        contentDescription = "Route checkpoints",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Private Journey Checkpoints",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(DestinySpacing.sm))
                Text(
                    text = "$completedCount of $totalCount done",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
            Text(
                text = "Tap to manage stops on your route to $destination",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

enum class ExpenseLedgerType {
    PERSONAL,
    OWED,
    SETTLED,
    CONTRIBUTION
}

@Composable
fun ExpenseLedgerRow(
    type: ExpenseLedgerType,
    label: String,
    amountText: String,
    modifier: Modifier = Modifier
) {
    val ext = DestinyThemeTokens.extendedColors
    val (bgColor, accentColor, badgeText) = when (type) {
        ExpenseLedgerType.PERSONAL -> Triple(ext.personalExpenseSurface, MaterialTheme.colorScheme.onSurface, "Personal")
        ExpenseLedgerType.OWED -> Triple(ext.owedRed.copy(alpha = 0.12f), ext.owedRed, "You owe")
        ExpenseLedgerType.SETTLED -> Triple(ext.settledGreen.copy(alpha = 0.12f), ext.settledGreen, "Settled")
        ExpenseLedgerType.CONTRIBUTION -> Triple(ext.participantBlue.copy(alpha = 0.12f), ext.participantBlue, "Contribution")
    }

    Surface(
        shape = RoundedCornerShape(DestinyRadii.Small),
        color = bgColor,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = DestinySpacing.md, vertical = DestinySpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = amountText,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = accentColor
            )
        }
    }
}

@Composable
fun TierBudgetCard(
    tier: BudgetTierEstimate,
    subtitle: String,
    isRecommended: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(DestinyRadii.Card)
    Surface(
        shape = shape,
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surfaceContainerLow,
        border = if (isRecommended || isSelected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else null,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(DestinySpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DestinySpacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DestinySpacing.sm)
                    ) {
                        Text(
                            text = "${tier.tierName} Budget",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isRecommended) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "Best value",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(DestinySpacing.md))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₹${tier.perPersonCost.toInt()} / person",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Est. total: ₹${tier.totalCost.toInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TierBreakdownItem("Transport", tier.transportCost)
                TierBreakdownItem("Stay", tier.accommodationCost)
                TierBreakdownItem("Food", tier.foodCost)
                TierBreakdownItem("Sights", tier.attractionCost)
                TierBreakdownItem("Other", tier.otherCost)
            }
        }
    }
}

@Composable
private fun TierBreakdownItem(label: String, amount: Double) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("₹${amount.toInt()}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun ModeOptionCard(
    badge: String,
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    extraContent: @Composable () -> Unit = {}
) {
    val shape = RoundedCornerShape(DestinyRadii.Card)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(DestinySpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DestinySpacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(DestinySpacing.xs)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(DestinySpacing.md))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            extraContent()
        }
    }
}

@Composable
fun DestinyBackButton(
    onClick: () -> Unit,
    contentDescription: String = "Back",
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun DestinyTopAppBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .statusBarsPadding()
            .height(58.dp)
            .padding(horizontal = DestinySpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBackClick != null) {
            DestinyBackButton(onClick = onBackClick)
            Spacer(modifier = Modifier.width(DestinySpacing.sm))
        } else {
            Spacer(modifier = Modifier.width(DestinySpacing.sm))
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        actions()
    }
}

@Composable
fun DestinyEmptyState(
    title: String,
    description: String,
    buttonText: String,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    mood: FinzoMood = FinzoMood.CURIOUS
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(DestinySpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        FinzoMascot(size = 132.dp, mood = mood)
        Spacer(modifier = Modifier.height(DestinySpacing.lg))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(DestinySpacing.sm))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(DestinySpacing.xl))
        DestinyPrimaryButton(
            text = buttonText,
            onClick = onButtonClick,
            modifier = Modifier.fillMaxWidth(0.75f)
        )
    }
}

@Composable
fun DestinySkeleton(
    modifier: Modifier = Modifier,
    height: Dp = 20.dp,
    shape: RoundedCornerShape = RoundedCornerShape(8.dp)
) {
    val transition = rememberInfiniteTransition(label = "SkeletonTransition")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SkeletonTranslate"
    )
    val shimmerColors = listOf(
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f),
        MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.3f),
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f)
    )
    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnim, y = translateAnim)
    )
    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(brush)
    )
}

@Preview(showBackground = true)
@Composable
private fun DestinyComponentsLightPreview() {
    DestinyTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DestinyTopBar("24°C", onMenuClick = {}, onWeatherClick = {}, onProfileClick = {})
            CheckpointProgressCard("Munnar", 2, 4, onClick = {})
            ExpenseLedgerRow(ExpenseLedgerType.OWED, "You owe Arun", "₹300")
            ExpenseLedgerRow(ExpenseLedgerType.SETTLED, "All group balances cleared", "₹0")
            DestinyBottomNav(0, {}, {}, {}, {})
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DestinyComponentsDarkPreview() {
    DestinyTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DestinyTopBar("24°C", onMenuClick = {}, onWeatherClick = {}, onProfileClick = {})
            CheckpointProgressCard("Munnar", 2, 4, onClick = {})
            ExpenseLedgerRow(ExpenseLedgerType.CONTRIBUTION, "Priya contributed", "₹1,200")
            DestinyBottomNav(1, {}, {}, {}, {})
        }
    }
}
