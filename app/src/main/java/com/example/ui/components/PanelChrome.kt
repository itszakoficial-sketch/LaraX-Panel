package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.PanelOptionId
import com.example.ui.theme.ButtonBottomActive
import com.example.ui.theme.ButtonBottomInactive
import com.example.ui.theme.ButtonMidActive
import com.example.ui.theme.ButtonMidInactive
import com.example.ui.theme.ButtonReflectionActive
import com.example.ui.theme.ButtonReflectionInactive
import com.example.ui.theme.ButtonTopActive
import com.example.ui.theme.ButtonTopInactive
import com.example.ui.theme.ChromeBright
import com.example.ui.theme.ChromeDark
import com.example.ui.theme.ChromeLight
import com.example.ui.theme.ChromeMid
import com.example.ui.theme.ChromeMuted
import com.example.ui.theme.DividerLine
import com.example.ui.theme.Exo2FontFamily
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PanelBg
import com.example.ui.theme.PanelHeaderBgBottom
import com.example.ui.theme.PanelHeaderBgTop
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.StatusBg

/**
 * Outer metallic brushed-silver window container matching Painel LaraX V1.0.
 */
@Composable
fun MetallicWindowFrame(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val outerChromeBrush = Brush.linearGradient(
        colorStops = arrayOf(
            0.0f to ChromeBright,
            0.14f to ChromeMid,
            0.34f to ChromeDark,
            0.52f to ChromeLight,
            0.70f to ChromeDark,
            0.88f to ChromeLight,
            1.0f to ChromeBright,
        ),
    )
    Box(
        modifier = modifier
            .drawBehind {
                // Soft white/silver ambient halo behind window frame
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x30FFFFFF), Color(0x0AFFFFFF), Color.Transparent),
                        center = center,
                        radius = maxOf(size.width, size.height) * 0.65f,
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                        cornerRadius.toPx() + 8.dp.toPx(),
                        cornerRadius.toPx() + 8.dp.toPx(),
                    ),
                )
            }
            .clip(shape)
            .background(PanelBg)
            .border(width = 1.8.dp, brush = outerChromeBrush, shape = shape)
            .drawWithContent {
                drawContent()
                // Crisp specular glint along top-center chrome rail
                val topGlowStart = size.width * 0.10f
                val topGlowEnd = size.width * 0.90f
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, ChromeBright.copy(alpha = 0.7f), Color.Transparent),
                        startX = topGlowStart,
                        endX = topGlowEnd,
                    ),
                    start = Offset(topGlowStart, 1.5f),
                    end = Offset(topGlowEnd, 1.5f),
                    strokeWidth = 2.dp.toPx(),
                )
                // Bottom subtle highlight line
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, ChromeBright.copy(alpha = 0.5f), Color.Transparent),
                        startX = size.width * 0.15f,
                        endX = size.width * 0.85f,
                    ),
                    start = Offset(size.width * 0.15f, size.height - 1.5f),
                    end = Offset(size.width * 0.85f, size.height - 1.5f),
                    strokeWidth = 1.5.dp.toPx(),
                )
            },
    ) {
        content()
    }
}

/**
 * Title bar: [LX logo] | Painel LaraX | V1.0 and joined [ - | X ] controls (48dp touch targets).
 */
@Composable
fun PanelTitleBar(
    compact: Boolean,
    onMinimize: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val barHeight = if (compact) 54.dp else 56.dp
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PanelHeaderBgTop, PanelHeaderBgBottom),
                ),
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .padding(start = if (compact) 12.dp else 18.dp, end = if (compact) 6.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_lx_logo),
                contentDescription = stringResource(id = R.string.cd_lx_logo),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(if (compact) 26.dp else 32.dp)
                    .width(if (compact) 46.dp else 56.dp),
            )

            TitleDivider(height = if (compact) 22.dp else 26.dp, horizontalPadding = if (compact) 8.dp else 14.dp)

            Text(
                text = stringResource(id = R.string.panel_title_prefix),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = Exo2FontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 14.sp else 18.sp,
                    color = SoftWhite,
                ),
                maxLines = 1,
            )
            Spacer(modifier = Modifier.width(if (compact) 5.dp else 8.dp))
            Text(
                text = stringResource(id = R.string.panel_title_brand),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    fontSize = if (compact) 16.sp else 21.sp,
                    letterSpacing = 0.6.sp,
                    color = PureWhite,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (!compact) {
                TitleDivider(height = 26.dp, horizontalPadding = 14.dp)
                Text(
                    text = stringResource(id = R.string.panel_version),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = Exo2FontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 17.sp,
                        letterSpacing = 0.5.sp,
                        color = SoftWhite,
                    ),
                    maxLines = 1,
                )
            } else {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(id = R.string.panel_version),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = Exo2FontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = ChromeLight,
                    ),
                    maxLines = 1,
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            WindowControlPair(
                onMinimize = onMinimize,
                onClose = onClose,
            )
        }

        // Crisp metallic bottom divider fading subtly at edges
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.2.dp)
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to ChromeMuted.copy(alpha = 0.35f),
                            0.18f to ChromeLight,
                            0.50f to ChromeBright,
                            0.82f to ChromeLight,
                            1.0f to ChromeMuted.copy(alpha = 0.35f),
                        ),
                    ),
                ),
        )
    }
}

@Composable
private fun TitleDivider(
    height: Dp,
    horizontalPadding: Dp,
) {
    Box(
        modifier = Modifier
            .padding(horizontal = horizontalPadding)
            .width(1.dp)
            .height(height)
            .background(DividerLine.copy(alpha = 0.8f)),
    )
}

/**
 * Joined [ - | X ] box visually compact (32dp tall) with full 48x48dp accessible touch targets.
 */
@Composable
private fun WindowControlPair(
    onMinimize: () -> Unit,
    onClose: () -> Unit,
) {
    val minimizeCd = stringResource(id = R.string.cd_minimize)
    val closeCd = stringResource(id = R.string.cd_close)
    val boxShape = RoundedCornerShape(6.dp)

    Box(
        modifier = Modifier
            .width(96.dp)
            .height(48.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Visual sleek joined chrome box
        Row(
            modifier = Modifier
                .width(82.dp)
                .height(32.dp)
                .clip(boxShape)
                .background(Color(0xFF0A0A0A))
                .border(1.dp, ChromeMid.copy(alpha = 0.85f), boxShape),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(13.dp)
                        .height(1.8.dp)
                        .background(PureWhite),
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(ChromeMid.copy(alpha = 0.85f)),
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.foundation.Canvas(modifier = Modifier.size(11.dp)) {
                    drawLine(
                        color = PureWhite,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height),
                        strokeWidth = 1.8.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = PureWhite,
                        start = Offset(size.width, 0f),
                        end = Offset(0f, size.height),
                        strokeWidth = 1.8.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }

        // Full 48x48dp accessible hit targets layered over left and right halves
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .testTag("minimize_button")
                    .semantics { contentDescription = minimizeCd }
                    .clickable(
                        role = Role.Button,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true, color = ChromeBright),
                        onClick = onMinimize,
                    ),
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .testTag("close_button")
                    .semantics { contentDescription = closeCd }
                    .clickable(
                        role = Role.Button,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true, color = ChromeBright),
                        onClick = onClose,
                    ),
            )
        }
    }
}

/**
 * Glossy obsidian metallic button matching AimBot / ESP / Line / Box / Distance.
 */
@Composable
fun GlossyPanelButton(
    option: PanelOptionId,
    isActive: Boolean,
    showStatusPill: Boolean,
    buttonHeight: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.72f),
        label = "btn_scale",
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "btn_glow",
    )
    val borderTopColor by animateColorAsState(
        targetValue = if (isActive) PureWhite else Color(0xFFB5B5B5),
        animationSpec = tween(durationMillis = 200),
        label = "border_top",
    )
    val borderBottomColor by animateColorAsState(
        targetValue = if (isActive) ChromeLight else ChromeMuted,
        animationSpec = tween(durationMillis = 200),
        label = "border_bottom",
    )
    val topBgColor by animateColorAsState(
        targetValue = if (isActive) ButtonTopActive else ButtonTopInactive,
        animationSpec = tween(durationMillis = 200),
        label = "bg_top",
    )
    val midBgColor by animateColorAsState(
        targetValue = if (isActive) ButtonMidActive else ButtonMidInactive,
        animationSpec = tween(durationMillis = 200),
        label = "bg_mid",
    )
    val bottomBgColor by animateColorAsState(
        targetValue = if (isActive) ButtonBottomActive else ButtonBottomInactive,
        animationSpec = tween(durationMillis = 200),
        label = "bg_bot",
    )
    val reflectionColor by animateColorAsState(
        targetValue = if (isActive) ButtonReflectionActive else ButtonReflectionInactive,
        animationSpec = tween(durationMillis = 200),
        label = "bg_ref",
    )

    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(buttonHeight)
            .scale(scale)
            .testTag(option.testTag)
            .semantics { selected = isActive }
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to topBgColor,
                        0.45f to midBgColor,
                        0.72f to bottomBgColor,
                        1.0f to reflectionColor,
                    ),
                ),
            )
            .border(
                width = if (isActive) 1.5.dp else 1.2.dp,
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to borderTopColor,
                        0.5f to ChromeMid,
                        1.0f to borderBottomColor,
                    ),
                ),
                shape = shape,
            )
            .drawWithContent {
                drawContent()
                if (glowAlpha > 0.01f) {
                    // Iconic bright white specular light bar on top center edge (matches AimBot!)
                    val beamWidth = size.width * 0.42f
                    val beamStart = (size.width - beamWidth) / 2f
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                PureWhite.copy(alpha = 0.28f * glowAlpha),
                                Color.Transparent,
                            ),
                            center = Offset(size.width / 2f, 0f),
                            radius = size.width * 0.34f,
                        ),
                        size = size,
                    )
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                PureWhite.copy(alpha = 0.95f * glowAlpha),
                                Color.Transparent,
                            ),
                            startX = beamStart,
                            endX = beamStart + beamWidth,
                        ),
                        start = Offset(beamStart, 1.5.dp.toPx()),
                        end = Offset(beamStart + beamWidth, 1.5.dp.toPx()),
                        strokeWidth = 3.2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
            .clickable(
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = ChromeBright),
                onClick = onClick,
            )
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
        ) {
            PanelOptionIcon(
                option = option,
                tint = PureWhite.copy(alpha = if (isActive) 1f else 0.90f),
                modifier = Modifier.size(if (buttonHeight >= 52.dp) 26.dp else 23.dp),
            )
            Spacer(modifier = Modifier.width(if (buttonHeight >= 52.dp) 20.dp else 16.dp))
            Text(
                text = stringResource(id = option.labelRes),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = Exo2FontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    fontSize = if (buttonHeight >= 52.dp) 18.sp else 16.sp,
                    letterSpacing = 0.4.sp,
                    color = PureWhite.copy(alpha = if (isActive) 1f else 0.92f),
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (showStatusPill) {
                Box(
                    modifier = Modifier
                        .size(width = 8.dp, height = 8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isActive) PureWhite else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (isActive) PureWhite else ChromeMuted,
                            shape = RoundedCornerShape(4.dp),
                        ),
                )
            }
        }
    }
}

/**
 * Right hero artwork showing the monochrome LaraX character + crown + brush logo.
 */
@Composable
fun LaraXHeroArtwork(
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.background(Color.Black)) {
        Image(
            painter = painterResource(id = R.drawable.larax_artwork),
            contentDescription = stringResource(id = R.string.cd_larax_artwork),
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        )
        // Subtle vignette blending edges seamlessly into obsidian panel interior
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to PanelBg.copy(alpha = 0.72f),
                            0.12f to Color.Transparent,
                            0.90f to Color.Transparent,
                            1.0f to PanelBg.copy(alpha = 0.55f),
                        ),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to PanelBg.copy(alpha = 0.35f),
                            0.15f to Color.Transparent,
                            0.84f to Color.Transparent,
                            1.0f to PanelBg.copy(alpha = 0.85f),
                        ),
                    ),
                ),
        )
    }
}

/**
 * Bottom chamfered status bar with the double diagonal slash matching the reference image.
 */
@Composable
fun ChamferedStatusBar(
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val barHeight = if (compact) 52.dp else 54.dp
    val slantWidth = if (compact) 28.dp else 44.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .testTag("status_bar")
            .clickable(
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = ChromeBright),
                onClick = onClick,
            )
            .drawBehind {
                val slant = slantWidth.toPx()
                val fillPath = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(slant, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(path = fillPath, color = StatusBg)

                // Outer diagonal metallic stroke + top horizontal line
                val primaryStroke = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(slant, 1.dp.toPx())
                    lineTo(size.width, 1.dp.toPx())
                }
                drawPath(
                    path = primaryStroke,
                    brush = Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to ChromeMid,
                            0.15f to ChromeBright,
                            0.70f to ChromeLight,
                            1.0f to ChromeMuted,
                        ),
                    ),
                    style = Stroke(width = 1.6.dp.toPx()),
                )

                // Signature parallel double slash line to the left
                val gap = 6.dp.toPx()
                drawLine(
                    color = ChromeMid.copy(alpha = 0.72f),
                    start = Offset(-gap, size.height),
                    end = Offset(slant - gap, 1.dp.toPx()),
                    strokeWidth = 1.2.dp.toPx(),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = slantWidth + if (compact) 6.dp else 14.dp, end = if (compact) 14.dp else 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            SignalBarsIcon(
                tint = PureWhite,
                modifier = Modifier
                    .width(if (compact) 26.dp else 30.dp)
                    .height(if (compact) 20.dp else 24.dp),
            )
            Spacer(modifier = Modifier.width(if (compact) 10.dp else 16.dp))
            Text(
                text = stringResource(id = R.string.status_connected),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = if (compact) 15.sp else 17.sp,
                    color = SoftWhite,
                ),
                maxLines = 1,
            )
            Box(
                modifier = Modifier
                    .padding(horizontal = if (compact) 8.dp else 12.dp)
                    .width(1.dp)
                    .height(if (compact) 18.dp else 20.dp)
                    .background(DividerLine.copy(alpha = 0.85f)),
            )
            Text(
                text = stringResource(id = R.string.status_game),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = Exo2FontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    fontSize = if (compact) 16.sp else 18.sp,
                    letterSpacing = 0.3.sp,
                    color = PureWhite,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.width(if (compact) 8.dp else 10.dp))
            Image(
                painter = painterResource(id = R.drawable.ic_ff_flame),
                contentDescription = stringResource(id = R.string.cd_ff_logo),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(if (compact) 24.dp else 28.dp),
            )
        }
    }
}

/**
 * Minimized floating metallic pill to restore the panel cleanly.
 */
@Composable
fun MinimizedPanelPill(
    activeCount: Int,
    onRestore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val restoreCd = stringResource(id = R.string.cd_restore)
    val shape = RoundedCornerShape(28.dp)
    Row(
        modifier = modifier
            .height(54.dp)
            .testTag("restore_pill")
            .semantics { contentDescription = restoreCd }
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(ButtonTopActive, PanelBg),
                ),
            )
            .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(ChromeLight, PureWhite, ChromeLight),
                ),
                shape = shape,
            )
            .clickable(
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = ChromeBright),
                onClick = onRestore,
            )
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_lx_logo),
            contentDescription = stringResource(id = R.string.cd_lx_logo),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .height(26.dp)
                .width(44.dp),
        )
        Text(
            text = stringResource(id = R.string.minimized_label),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = OrbitronFontFamily,
                fontSize = 15.sp,
            ),
            maxLines = 1,
        )
        if (activeCount > 0) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(PureWhite)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = activeCount.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
    }
}

/**
 * Closed state launcher button so closing never leaves a dead-end empty screen.
 */
@Composable
fun ClosedPanelPlaceholder(
    onReopen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(PanelBg)
            .border(1.5.dp, ChromeMid, shape)
            .padding(horizontal = 32.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_lx_logo),
            contentDescription = stringResource(id = R.string.cd_lx_logo),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .height(48.dp)
                .width(84.dp)
                .alpha(0.95f),
        )
        Box(
            modifier = Modifier
                .height(48.dp)
                .testTag("reopen_button")
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ButtonTopActive, ButtonBottomActive),
                    ),
                )
                .border(1.4.dp, ChromeBright, RoundedCornerShape(12.dp))
                .clickable(
                    role = Role.Button,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true, color = ChromeBright),
                    onClick = onReopen,
                )
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(id = R.string.reopen_panel),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = Exo2FontFamily,
                    fontSize = 16.sp,
                ),
                maxLines = 1,
            )
        }
    }
}
