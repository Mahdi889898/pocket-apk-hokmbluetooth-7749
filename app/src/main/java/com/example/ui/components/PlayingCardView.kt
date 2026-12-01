package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.Card
import com.example.game.Rank
import com.example.game.Suit
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldBright
import com.example.ui.theme.CrimsonSuit
import com.example.ui.theme.IvoryCard
import com.example.ui.theme.IvoryCardShade
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.ObsidianSuit
import com.example.ui.theme.TableTheme
import com.example.ui.theme.WarmMutedText

@Composable
fun FeltTableBackground(
    tableTheme: TableTheme = TableTheme.ROYAL_EMERALD,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tableTheme.deepColor)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.44f)
            val radius = maxOf(size.width, size.height) * 0.78f

            // Multi-stop luxury felt spotlight gradient
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        tableTheme.centerColor,
                        tableTheme.midColor,
                        tableTheme.deepColor
                    ),
                    center = center,
                    radius = radius
                )
            )

            // Warm chandelier ambient overhead glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        tableTheme.accentBright.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height * 0.36f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width / 2f, size.height * 0.36f)
            )

            // Cross-hatch subtle velvet felt texture
            val step = 16.dp.toPx()
            val weaveColor = Color.White.copy(alpha = 0.022f)
            var x = -size.height
            while (x < size.width + size.height) {
                drawLine(
                    color = weaveColor,
                    start = Offset(x, 0f),
                    end = Offset(x + size.height, size.height),
                    strokeWidth = 0.9.dp.toPx()
                )
                x += step
            }

            // Outer carved walnut/mahogany beveled rail border
            val railStroke = 12.dp.toPx()
            drawRoundRect(
                color = tableTheme.railColor.copy(alpha = 0.94f),
                topLeft = Offset(0f, 0f),
                size = Size(size.width, size.height),
                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                style = Stroke(width = railStroke)
            )

            // Inner shadow right inside the wooden rail
            val shadowInset = 7.dp.toPx()
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.38f),
                topLeft = Offset(shadowInset, shadowInset),
                size = Size(size.width - shadowInset * 2, size.height - shadowInset * 2),
                cornerRadius = CornerRadius(26.dp.toPx(), 26.dp.toPx()),
                style = Stroke(width = 3.dp.toPx())
            )

            // Double brass filigree inlay border
            val outerInset = 11.dp.toPx()
            drawRoundRect(
                color = tableTheme.accentColor.copy(alpha = 0.52f),
                topLeft = Offset(outerInset, outerInset),
                size = Size(size.width - outerInset * 2, size.height - outerInset * 2),
                cornerRadius = CornerRadius(26.dp.toPx(), 26.dp.toPx()),
                style = Stroke(width = 1.7.dp.toPx())
            )
            val innerInset = 17.dp.toPx()
            drawRoundRect(
                color = tableTheme.accentColor.copy(alpha = 0.22f),
                topLeft = Offset(innerInset, innerInset),
                size = Size(size.width - innerInset * 2, size.height - innerInset * 2),
                cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
                style = Stroke(width = 0.9.dp.toPx())
            )

            // Brass corner studs for classic Persian luxury card table finish
            val pinOffset = 22.dp.toPx()
            val corners = listOf(
                Offset(pinOffset, pinOffset),
                Offset(size.width - pinOffset, pinOffset),
                Offset(pinOffset, size.height - pinOffset),
                Offset(size.width - pinOffset, size.height - pinOffset)
            )
            corners.forEach { corner ->
                drawCircle(
                    color = tableTheme.accentColor.copy(alpha = 0.45f),
                    radius = 3.2.dp.toPx(),
                    center = corner
                )
                drawCircle(
                    color = tableTheme.accentBright.copy(alpha = 0.7f),
                    radius = 1.4.dp.toPx(),
                    center = corner
                )
            }

            // Center Persian 8-pointed Shamseh medallion
            val cx = size.width / 2f
            val cy = size.height * 0.44f
            val medRadius = minOf(size.width, size.height) * 0.22f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        tableTheme.accentColor.copy(alpha = 0.11f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = medRadius * 1.4f
                ),
                radius = medRadius * 1.4f,
                center = Offset(cx, cy)
            )

            drawCircle(
                color = tableTheme.accentColor.copy(alpha = 0.18f),
                radius = medRadius,
                center = Offset(cx, cy),
                style = Stroke(width = 1.3.dp.toPx())
            )
            drawCircle(
                color = tableTheme.accentColor.copy(alpha = 0.11f),
                radius = medRadius * 0.74f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx())
            )

            // Two rotated squares forming an 8-point Shamseh star
            val sqSize = medRadius * 1.18f
            listOf(0f, 45f).forEach { angle ->
                rotate(degrees = angle, pivot = Offset(cx, cy)) {
                    drawRect(
                        color = tableTheme.accentColor.copy(alpha = 0.14f),
                        topLeft = Offset(cx - sqSize / 2f, cy - sqSize / 2f),
                        size = Size(sqSize, sqSize),
                        style = Stroke(width = 1.1.dp.toPx())
                    )
                }
            }
        }
        content()
    }
}

@Composable
fun PlayingCardFront(
    card: Card,
    modifier: Modifier = Modifier,
    width: Dp = 68.dp,
    height: Dp = 102.dp,
    isTrump: Boolean = false,
    isLegal: Boolean = true,
    isSelected: Boolean = false,
    isWinningCard: Boolean = false,
    accentColor: Color = BrassGold,
    onClick: (() -> Unit)? = null
) {
    val liftOffset by animateDpAsState(
        targetValue = if (isSelected) (-22).dp else 0.dp,
        animationSpec = spring(stiffness = 480f, dampingRatio = 0.72f),
        label = "cardLift"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isWinningCard -> JadeSuccess
            isSelected -> BrassGoldBright
            isTrump -> accentColor
            else -> Color(0xFFD5CCB8)
        },
        label = "cardBorder"
    )
    val suitColor = if (card.suit.isRed) CrimsonSuit else ObsidianSuit
    val contentAlpha = if (isLegal) 1f else 0.54f
    val cardDescription = "${card.rank.persianName} ${card.suit.persianName}"
    val isCourt = card.rank == Rank.KING || card.rank == Rank.QUEEN || card.rank == Rank.JACK
    val isCompact = width < 62.dp

    Surface(
        modifier = modifier
            .offset(y = liftOffset)
            .size(width = width, height = height)
            .shadow(
                elevation = when {
                    isWinningCard -> 18.dp
                    isSelected -> 16.dp
                    isTrump -> 8.dp
                    else -> 6.dp
                },
                shape = RoundedCornerShape(12.dp),
                ambientColor = if (isWinningCard) JadeSuccess else Color.Black,
                spotColor = if (isSelected || isWinningCard) borderColor else Color.Black
            )
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
            .semantics { contentDescription = cardDescription }
            .testTag("card_${card.id}"),
        shape = RoundedCornerShape(12.dp),
        color = IvoryCard,
        border = BorderStroke(
            width = when {
                isSelected || isWinningCard -> 2.4.dp
                isTrump -> 1.7.dp
                else -> 1.dp
            },
            color = borderColor
        )
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(IvoryCard, IvoryCardShade.copy(alpha = 0.52f))
                        )
                    )
                    .alpha(contentAlpha)
            ) {
                if (isCourt) {
                    CourtCardArtworkLayer(
                        card = card,
                        suitColor = suitColor,
                        accentColor = accentColor,
                        isTrump = isTrump,
                        isCompact = isCompact
                    )
                } else if (card.rank == Rank.ACE) {
                    AceCardArtworkLayer(
                        card = card,
                        suitColor = suitColor,
                        accentColor = accentColor,
                        isCompact = isCompact
                    )
                } else {
                    NumberCardPipsLayer(
                        card = card,
                        suitColor = suitColor,
                        isCompact = isCompact
                    )
                }

                // Crisp Top-Left Corner Index (always readable when fanned!)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 3.dp, top = 3.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (isCourt) IvoryCard.copy(alpha = 0.88f) else Color.Transparent
                        )
                        .padding(horizontal = 2.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = card.rank.symbol,
                        color = suitColor,
                        fontSize = if (isCompact) 12.sp else 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 13.sp
                    )
                    Text(
                        text = card.suit.symbol,
                        color = suitColor,
                        fontSize = if (isCompact) 11.sp else 13.sp,
                        lineHeight = 12.sp
                    )
                }

                // Trump Gold Star Badge
                if (isTrump) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 3.dp, top = 3.dp)
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "★",
                            color = accentColor,
                            fontSize = 10.sp,
                            lineHeight = 10.sp
                        )
                    }
                }

                // Bottom-Right Corner Index
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(1.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 3.dp, bottom = 2.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            if (isCourt) IvoryCard.copy(alpha = 0.88f) else Color.Transparent
                        )
                        .padding(horizontal = 2.dp)
                ) {
                    Text(
                        text = card.suit.symbol,
                        color = suitColor.copy(alpha = 0.82f),
                        fontSize = if (isCompact) 9.sp else 10.sp
                    )
                    Text(
                        text = card.rank.symbol,
                        color = suitColor.copy(alpha = 0.85f),
                        fontSize = if (isCompact) 10.sp else 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CourtCardArtworkLayer(
    card: Card,
    suitColor: Color,
    accentColor: Color,
    isTrump: Boolean,
    isCompact: Boolean
) {
    val drawableRes = when (card.rank) {
        Rank.KING -> R.drawable.img_court_king
        Rank.QUEEN -> R.drawable.img_court_queen
        Rank.JACK -> R.drawable.img_court_jack
        else -> R.drawable.img_court_king
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = if (isCompact) 5.dp else 6.dp,
                end = if (isCompact) 5.dp else 6.dp,
                top = if (isCompact) 5.dp else 6.dp,
                bottom = if (isCompact) 5.dp else 6.dp
            )
            .clip(RoundedCornerShape(7.dp))
            .border(
                width = 1.1.dp,
                color = if (isTrump) accentColor else suitColor.copy(alpha = 0.42f),
                shape = RoundedCornerShape(7.dp)
            )
            .background(IvoryCard)
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = "${card.rank.persianName} ${card.suit.persianName}",
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(0f, -0.18f),
            modifier = Modifier.fillMaxSize()
        )
        // Subtle warm bottom vignette for legibility
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(18.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, IvoryCard.copy(alpha = 0.72f))
                    )
                )
        )
    }
}

@Composable
private fun AceCardArtworkLayer(
    card: Card,
    suitColor: Color,
    accentColor: Color,
    isCompact: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(5.dp)
            .border(
                width = 0.8.dp,
                color = accentColor.copy(alpha = 0.48f),
                shape = RoundedCornerShape(7.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = minOf(size.width, size.height) * 0.42f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = r
                ),
                radius = r,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.35f),
                radius = r * 0.76f,
                center = Offset(cx, cy),
                style = Stroke(width = 0.9.dp.toPx())
            )
        }
        Text(
            text = card.suit.symbol,
            color = suitColor,
            fontSize = if (isCompact) 28.sp else 36.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun NumberCardPipsLayer(
    card: Card,
    suitColor: Color,
    isCompact: Boolean
) {
    // Classic structured playing card pip rows
    val rows: List<Int> = when (card.rank) {
        Rank.TWO -> listOf(1, 1)
        Rank.THREE -> listOf(1, 1, 1)
        Rank.FOUR -> listOf(2, 2)
        Rank.FIVE -> listOf(2, 1, 2)
        Rank.SIX -> listOf(2, 2, 2)
        Rank.SEVEN -> listOf(2, 1, 2, 2)
        Rank.EIGHT -> listOf(2, 2, 2, 2)
        Rank.NINE -> listOf(2, 2, 1, 2, 2)
        Rank.TEN -> listOf(2, 1, 2, 2, 1, 2)
        else -> listOf(1)
    }
    val pipSize = when {
        rows.size >= 5 -> if (isCompact) 8.sp else 9.5.sp
        rows.size == 4 -> if (isCompact) 9.sp else 11.sp
        else -> if (isCompact) 11.sp else 13.sp
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = if (isCompact) 14.dp else 17.dp,
                end = if (isCompact) 12.dp else 14.dp,
                top = if (isCompact) 12.dp else 14.dp,
                bottom = if (isCompact) 12.dp else 14.dp
            ),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        rows.forEach { countInRow ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (countInRow == 1) Arrangement.Center else Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(countInRow) {
                    Text(
                        text = card.suit.symbol,
                        color = suitColor,
                        fontSize = pipSize,
                        lineHeight = pipSize
                    )
                }
            }
        }
    }
}

@Composable
fun PlayingCardBack(
    modifier: Modifier = Modifier,
    width: Dp = 36.dp,
    height: Dp = 52.dp,
    cardBackColor: Color = Color(0xFF0A2B22),
    accentColor: Color = BrassGold
) {
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .shadow(4.dp, RoundedCornerShape(7.dp))
            .clip(RoundedCornerShape(7.dp))
            .background(cardBackColor)
            .border(1.2.dp, accentColor.copy(alpha = 0.88f), RoundedCornerShape(7.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            drawRect(
                color = accentColor.copy(alpha = 0.4f),
                style = Stroke(width = 0.9.dp.toPx())
            )
            val cx = size.width / 2f
            val cy = size.height / 2f
            val rx = size.width * 0.32f
            val ry = size.height * 0.32f
            val diamond = Path().apply {
                moveTo(cx, cy - ry)
                lineTo(cx + rx, cy)
                lineTo(cx, cy + ry)
                lineTo(cx - rx, cy)
                close()
            }
            drawPath(diamond, color = accentColor.copy(alpha = 0.7f), style = Stroke(width = 1.1.dp.toPx()))
            drawCircle(
                color = accentColor.copy(alpha = 0.55f),
                radius = minOf(size.width, size.height) * 0.12f,
                center = Offset(cx, cy)
            )
        }
    }
}

@Composable
fun OpponentMiniCardFan(
    cardCount: Int,
    tableTheme: TableTheme,
    modifier: Modifier = Modifier
) {
    val visibleCount = cardCount.coerceIn(0, 6)
    if (visibleCount == 0) return
    val centerIdx = (visibleCount - 1) / 2f
    Box(
        modifier = modifier.height(30.dp),
        contentAlignment = Alignment.Center
    ) {
        for (i in 0 until visibleCount) {
            val delta = i - centerIdx
            PlayingCardBack(
                width = 18.dp,
                height = 26.dp,
                cardBackColor = tableTheme.cardBackColor,
                accentColor = tableTheme.accentColor,
                modifier = Modifier
                    .offset(x = (delta * 7).dp, y = (kotlin.math.abs(delta) * 1.1f).dp)
                    .graphicsLayer { rotationZ = delta * 5f }
            )
        }
    }
}

@Composable
fun SuitChipBadge(
    suit: Suit,
    modifier: Modifier = Modifier,
    accentColor: Color = BrassGold
) {
    val suitColor = if (suit.isRed) CrimsonSuit else ObsidianSuit
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = IvoryCard,
        border = BorderStroke(1.8.dp, accentColor),
        shadowElevation = 4.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = suit.symbol,
                color = suitColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "حکم: ${suit.persianName}",
                color = ObsidianSuit,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TableThemePickerRow(
    selectedTheme: TableTheme,
    onSelectTheme: (TableTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(TableTheme.entries) { theme ->
            val isSelected = theme == selectedTheme
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectTheme(theme) }
                    .testTag("table_theme_${theme.id}"),
                shape = RoundedCornerShape(16.dp),
                color = theme.midColor.copy(alpha = 0.92f),
                border = BorderStroke(
                    width = if (isSelected) 2.2.dp else 1.dp,
                    color = if (isSelected) theme.accentBright else theme.accentColor.copy(alpha = 0.35f)
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(theme.centerColor, theme.deepColor)
                                )
                            )
                            .border(1.5.dp, theme.accentBright, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "انتخاب‌شده",
                                tint = theme.accentBright,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = theme.persianTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = IvoryText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = theme.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmMutedText
                        )
                    }
                }
            }
        }
    }
}
