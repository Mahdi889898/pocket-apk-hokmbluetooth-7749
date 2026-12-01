package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.game.Card
import com.example.game.ClientGameSnapshot
import com.example.game.GamePhase
import com.example.game.PlayedCard
import com.example.game.QuickChatBanner
import com.example.game.SeatPlayer
import com.example.game.Suit
import com.example.ui.components.FeltTableBackground
import com.example.ui.components.OpponentMiniCardFan
import com.example.ui.components.PlayingCardFront
import com.example.ui.components.TableThemePickerRow
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BluetoothBlue
import com.example.ui.theme.CrimsonSuit
import com.example.ui.theme.IvoryCard
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.ObsidianSuit
import com.example.ui.theme.RubyDanger
import com.example.ui.theme.TableTheme
import com.example.ui.theme.WarmMutedText
import com.example.viewmodel.HokmUiState
import com.example.viewmodel.SessionRole
import kotlin.math.abs

private val QUICK_CHAT_PHRASES = listOf(
    "بزن!",
    "عالی بود!",
    "بُرش!",
    "دست‌خوش!",
    "خوش‌شانس!",
    "حواست باشه!"
)

@Composable
fun GameTableScreen(
    state: HokmUiState,
    legalCards: Set<Card>,
    onChooseTrump: (Suit) -> Unit,
    onRedealTrumpHand: () -> Unit,
    onCardTapped: (Card) -> Unit,
    onPlaySelectedCard: () -> Unit,
    onNextHand: () -> Unit,
    onRematch: () -> Unit,
    onSendQuickChat: (String) -> Unit,
    onSelectTableTheme: (TableTheme) -> Unit,
    onDismissNotice: () -> Unit,
    onExitMatch: () -> Unit
) {
    var showExitDialog by remember { mutableStateOf(false) }
    var showQuickChatBar by remember { mutableStateOf(false) }
    var showThemePickerDialog by remember { mutableStateOf(false) }

    BackHandler {
        showExitDialog = true
    }

    val snap = state.snapshot
    val haptic = LocalHapticFeedback.current
    val tableTheme = TableTheme.fromId(state.profile.tableThemeId)

    LaunchedEffect(snap?.currentTurnSeat, snap?.phase) {
        if (state.profile.hapticsEnabled &&
            snap != null &&
            snap.currentTurnSeat == snap.mySeat &&
            (snap.phase == GamePhase.PLAYING_TRICK || snap.phase == GamePhase.CHOOSING_TRUMP)
        ) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    FeltTableBackground(tableTheme = tableTheme) {
        if (snap == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "در حال همگام‌سازی میز بازی...",
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText
                )
            }
        } else {
            val myTeam = if (snap.mySeat % 2 == 0) 1 else 2
            val myTricks = if (myTeam == 1) snap.team1Tricks else snap.team2Tricks
            val oppTricks = if (myTeam == 1) snap.team2Tricks else snap.team1Tricks
            val myMatchScore = if (myTeam == 1) snap.team1MatchScore else snap.team2MatchScore
            val oppMatchScore = if (myTeam == 1) snap.team2MatchScore else snap.team1MatchScore

            val topSeat = (snap.mySeat + 2) % 4
            val rightSeat = (snap.mySeat + 1) % 4
            val leftSeat = (snap.mySeat + 3) % 4
            val isMyTurn = snap.currentTurnSeat == snap.mySeat

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Luxury Scoreboard + Trump Medallion + Utility Controls
                LuxuryScoreboardHud(
                    snap = snap,
                    role = state.role,
                    tableTheme = tableTheme,
                    myMatchScore = myMatchScore,
                    oppMatchScore = oppMatchScore,
                    myTricks = myTricks,
                    oppTricks = oppTricks,
                    onOpenThemePicker = { showThemePickerDialog = true },
                    onToggleChat = { showQuickChatBar = !showQuickChatBar },
                    onRequestExit = { showExitDialog = true }
                )

                // Status notice pill
                AnimatedVisibility(visible = state.statusNotice != null || snap.statusBanner != null) {
                    val bannerText = state.statusNotice ?: snap.statusBanner ?: ""
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = tableTheme.deepColor.copy(alpha = 0.9f),
                            border = BorderStroke(1.1.dp, tableTheme.accentColor.copy(alpha = 0.7f)),
                            shadowElevation = 4.dp,
                            modifier = Modifier.clickable(onClick = onDismissNotice)
                        ) {
                            Text(
                                text = bannerText,
                                style = MaterialTheme.typography.labelMedium,
                                color = tableTheme.accentBright,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Main Center Table Felt (Top Partner, Left/Right Opponents, Center Trick)
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val tableWidth = maxWidth
                    val tableHeight = maxHeight
                    val trickCardW = if (tableWidth < 380.dp) 62.dp else 74.dp
                    val trickCardH = if (tableWidth < 380.dp) 94.dp else 110.dp

                    // Recessed Center Trick Platter with Luxury Double Filigree Ring
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(if (tableWidth < 380.dp) 196.dp else 232.dp)
                    ) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.22f),
                                    tableTheme.accentColor.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            )
                        )
                        drawCircle(
                            color = tableTheme.accentColor.copy(alpha = 0.3f),
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                        drawCircle(
                            color = tableTheme.accentBright.copy(alpha = 0.14f),
                            radius = size.minDimension * 0.45f,
                            style = Stroke(width = 0.9.dp.toPx())
                        )
                    }

                    // Top Partner Seat
                    snap.players.getOrNull(topSeat)?.let { partner ->
                        TableSeatBadge(
                            player = partner,
                            roleLabel = "یار شما",
                            teamColor = JadeSuccess,
                            cardCount = snap.handCounts.getOrElse(topSeat) { 0 },
                            isHakem = snap.hakemSeat == topSeat,
                            isTurn = snap.currentTurnSeat == topSeat &&
                                (snap.phase == GamePhase.PLAYING_TRICK || snap.phase == GamePhase.CHOOSING_TRUMP),
                            tableTheme = tableTheme,
                            chatBanner = state.activeQuickChats[topSeat],
                            showMiniFan = true,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 2.dp)
                        )
                    }

                    // Left Opponent Seat
                    snap.players.getOrNull(leftSeat)?.let { leftPlayer ->
                        TableSeatBadge(
                            player = leftPlayer,
                            roleLabel = "حریف",
                            teamColor = RubyDanger,
                            cardCount = snap.handCounts.getOrElse(leftSeat) { 0 },
                            isHakem = snap.hakemSeat == leftSeat,
                            isTurn = snap.currentTurnSeat == leftSeat &&
                                (snap.phase == GamePhase.PLAYING_TRICK || snap.phase == GamePhase.CHOOSING_TRUMP),
                            tableTheme = tableTheme,
                            chatBanner = state.activeQuickChats[leftSeat],
                            compact = true,
                            showMiniFan = true,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 2.dp)
                        )
                    }

                    // Right Opponent Seat
                    snap.players.getOrNull(rightSeat)?.let { rightPlayer ->
                        TableSeatBadge(
                            player = rightPlayer,
                            roleLabel = "حریف",
                            teamColor = RubyDanger,
                            cardCount = snap.handCounts.getOrElse(rightSeat) { 0 },
                            isHakem = snap.hakemSeat == rightSeat,
                            isTurn = snap.currentTurnSeat == rightSeat &&
                                (snap.phase == GamePhase.PLAYING_TRICK || snap.phase == GamePhase.CHOOSING_TRUMP),
                            tableTheme = tableTheme,
                            chatBanner = state.activeQuickChats[rightSeat],
                            compact = true,
                            showMiniFan = true,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 2.dp)
                        )
                    }

                    // Center Trick Cards (Animated slide-in from each player's seat)
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(
                                width = (tableWidth * 0.6f).coerceAtLeast(196.dp),
                                height = (tableHeight * 0.58f).coerceAtLeast(186.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        val offsetX = if (tableWidth < 380.dp) 44.dp else 56.dp
                        val offsetY = if (tableHeight < 360.dp) 36.dp else 48.dp

                        snap.currentTrick.forEach { played ->
                            key(played.card.id, played.seatIndex) {
                                val isWinning = snap.phase == GamePhase.TRICK_PAUSE &&
                                    snap.lastTrickWinnerSeat == played.seatIndex
                                val (targetX, targetY, startX, startY, tilt) = when (played.seatIndex) {
                                    snap.mySeat -> TrickPlacement(0.dp, offsetY, 0.dp, offsetY + 60.dp, -2f)
                                    topSeat -> TrickPlacement(0.dp, -offsetY, 0.dp, -offsetY - 60.dp, 2f)
                                    rightSeat -> TrickPlacement(offsetX, 0.dp, offsetX + 60.dp, 0.dp, 5f)
                                    leftSeat -> TrickPlacement(-offsetX, 0.dp, -offsetX - 60.dp, 0.dp, -5f)
                                    else -> TrickPlacement(0.dp, 0.dp, 0.dp, 0.dp, 0f)
                                }
                                AnimatedTrickCard(
                                    played = played,
                                    placement = TrickPlacement(targetX, targetY, startX, startY, tilt),
                                    cardWidth = trickCardW,
                                    cardHeight = trickCardH,
                                    isTrump = played.card.suit == snap.trumpSuit,
                                    isWinning = isWinning,
                                    accentColor = tableTheme.accentColor
                                )
                            }
                        }
                    }

                    // Choosing Trump Overlay (with optional under-10 card swap button!)
                    if (snap.phase == GamePhase.CHOOSING_TRUMP) {
                        ChoosingTrumpOverlay(
                            isMyHakem = snap.hakemSeat == snap.mySeat,
                            hakemName = snap.players.getOrNull(snap.hakemSeat)?.name ?: "حاکم",
                            canRedealTrumpHand = snap.canRedealTrumpHand,
                            tableTheme = tableTheme,
                            onChooseTrump = onChooseTrump,
                            onRedealTrumpHand = onRedealTrumpHand,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    // Hand Over Overlay
                    if (snap.phase == GamePhase.HAND_OVER && snap.lastHandSummary != null) {
                        HandOverOverlay(
                            snap = snap,
                            myTeam = myTeam,
                            tableTheme = tableTheme,
                            canControlNext = state.role != SessionRole.CLIENT,
                            onNextHand = onNextHand,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    // Match Over Overlay
                    if (snap.phase == GamePhase.MATCH_OVER) {
                        MatchOverOverlay(
                            snap = snap,
                            myTeam = myTeam,
                            tableTheme = tableTheme,
                            canRematch = state.role != SessionRole.CLIENT,
                            onRematch = onRematch,
                            onExit = onExitMatch,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }

                // Quick Chat Bar
                AnimatedVisibility(visible = showQuickChatBar) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(QUICK_CHAT_PHRASES) { phrase ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = tableTheme.midColor,
                                border = BorderStroke(1.dp, tableTheme.accentColor.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        onSendQuickChat(phrase)
                                        showQuickChatBar = false
                                    }
                            ) {
                                Text(
                                    text = phrase,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = IvoryText,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                // My Seat Status + Confirm Play Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val myPlayer = snap.players.getOrNull(snap.mySeat)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isMyTurn) tableTheme.accentColor else tableTheme.midColor,
                            border = BorderStroke(1.2.dp, tableTheme.accentBright.copy(alpha = 0.75f)),
                            shadowElevation = if (isMyTurn) 6.dp else 0.dp
                        ) {
                            Text(
                                text = buildString {
                                    append(myPlayer?.name ?: "شما")
                                    if (snap.hakemSeat == snap.mySeat) append(" • 👑 حاکم")
                                    if (isMyTurn && snap.phase == GamePhase.PLAYING_TRICK) append(" • نوبت شما!")
                                },
                                color = if (isMyTurn) tableTheme.deepColor else IvoryText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        state.activeQuickChats[snap.mySeat]?.let { myChat ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = tableTheme.accentBright
                            ) {
                                Text(
                                    text = myChat.message,
                                    color = tableTheme.deepColor,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    if (state.selectedCardId != null && isMyTurn && snap.phase == GamePhase.PLAYING_TRICK) {
                        Button(
                            onClick = {
                                if (state.profile.hapticsEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                onPlaySelectedCard()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tableTheme.accentBright,
                                contentColor = tableTheme.deepColor
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("confirm_play_card_button")
                        ) {
                            Text(
                                text = "پخش کارت",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Bottom Player Curved Hand Fan
                PlayerHandFan(
                    hand = snap.myHand,
                    trumpSuit = snap.trumpSuit,
                    legalCards = legalCards,
                    selectedCardId = state.selectedCardId,
                    isMyTurn = isMyTurn && snap.phase == GamePhase.PLAYING_TRICK,
                    accentColor = tableTheme.accentColor,
                    onCardClick = { card ->
                        if (state.profile.hapticsEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onCardTapped(card)
                    }
                )
            }
        }
    }

    if (showThemePickerDialog) {
        Dialog(onDismissRequest = { showThemePickerDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = tableTheme.deepColor,
                border = BorderStroke(1.5.dp, tableTheme.accentColor)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = tableTheme.accentBright
                        )
                        Text(
                            text = "تغییر پس‌زمینه و تم میز",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TableThemePickerRow(
                        selectedTheme = tableTheme,
                        onSelectTheme = { chosen ->
                            onSelectTableTheme(chosen)
                            showThemePickerDialog = false
                        }
                    )
                    TextButton(
                        onClick = { showThemePickerDialog = false },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("بستن")
                    }
                }
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("خروج از میز بازی؟") },
            text = {
                Text(
                    if (state.role == SessionRole.HOST) {
                        "با خروج شما به عنوان میزبان، اتاق برای سایر بازیکنان بسته می‌شود."
                    } else {
                        "آیا مطمئن هستید که می‌خواهید از بازی خارج شوید؟"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        onExitMatch()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RubyDanger),
                    modifier = Modifier.testTag("confirm_exit_game_button")
                ) {
                    Text("خروج", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("ادامه بازی")
                }
            }
        )
    }
}

private data class TrickPlacement(
    val targetX: Dp,
    val targetY: Dp,
    val startX: Dp,
    val startY: Dp,
    val tiltDegrees: Float
)

@Composable
private fun AnimatedTrickCard(
    played: PlayedCard,
    placement: TrickPlacement,
    cardWidth: Dp,
    cardHeight: Dp,
    isTrump: Boolean,
    isWinning: Boolean,
    accentColor: Color
) {
    val progress = remember(played.card.id) { Animatable(0f) }
    LaunchedEffect(played.card.id) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f)
        )
    }
    val p = progress.value
    val curX = placement.startX + (placement.targetX - placement.startX) * p
    val curY = placement.startY + (placement.targetY - placement.startY) * p
    val scale = 0.72f + (0.28f * p) + if (isWinning) 0.06f else 0f

    PlayingCardFront(
        card = played.card,
        width = cardWidth,
        height = cardHeight,
        isTrump = isTrump,
        isWinningCard = isWinning,
        accentColor = accentColor,
        modifier = Modifier
            .offset(x = curX, y = curY)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = placement.tiltDegrees * p
            }
    )
}

@Composable
private fun LuxuryScoreboardHud(
    snap: ClientGameSnapshot,
    role: SessionRole,
    tableTheme: TableTheme,
    myMatchScore: Int,
    oppMatchScore: Int,
    myTricks: Int,
    oppTricks: Int,
    onOpenThemePicker: () -> Unit,
    onToggleChat: () -> Unit,
    onRequestExit: () -> Unit
) {
    val kotAlert = when {
        myTricks >= 5 && oppTricks == 0 -> "🔥 شانس کُت برای تیم ما!"
        oppTricks >= 5 && myTricks == 0 -> "⚠️ مراقب کُت حریف باشید!"
        else -> null
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = tableTheme.deepColor.copy(alpha = 0.88f),
        border = BorderStroke(1.3.dp, tableTheme.accentColor.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = tableTheme.midColor,
                        border = BorderStroke(1.dp, tableTheme.accentColor.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "دست ${snap.handNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = tableTheme.accentBright,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    if (role == SessionRole.HOST || role == SessionRole.CLIENT) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = BluetoothBlue.copy(alpha = 0.16f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BluetoothConnected,
                                    contentDescription = "متصل با بلوتوث",
                                    tint = BluetoothBlue,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "بلوتوث",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BluetoothBlue
                                )
                            }
                        }
                    }
                    if (kotAlert != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = AmberWarning.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = kotAlert,
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberWarning,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onOpenThemePicker,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("game_theme_picker_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "تغییر تم میز",
                            tint = tableTheme.accentBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleChat,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("quick_chat_toggle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubbleOutline,
                            contentDescription = "پیام کوتاه",
                            tint = tableTheme.accentBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onRequestExit,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("exit_game_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                            contentDescription = "خروج از بازی",
                            tint = WarmMutedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Dual Team Scoreboard + Center Trump Medallion
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TeamScorePanel(
                    teamName = "تیم ما",
                    accentColor = JadeSuccess,
                    matchScore = myMatchScore,
                    targetHands = snap.targetHands,
                    tricksWon = myTricks,
                    tableTheme = tableTheme,
                    modifier = Modifier.weight(1f)
                )

                TrumpCenterMedallion(
                    trumpSuit = snap.trumpSuit,
                    tableTheme = tableTheme
                )

                TeamScorePanel(
                    teamName = "تیم حریف",
                    accentColor = RubyDanger,
                    matchScore = oppMatchScore,
                    targetHands = snap.targetHands,
                    tricksWon = oppTricks,
                    tableTheme = tableTheme,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TeamScorePanel(
    teamName: String,
    accentColor: Color,
    matchScore: Int,
    targetHands: Int,
    tricksWon: Int,
    tableTheme: TableTheme,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = tableTheme.midColor.copy(alpha = 0.8f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = teamName,
                    style = MaterialTheme.typography.labelMedium,
                    color = IvoryText,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = tableTheme.accentColor.copy(alpha = 0.18f),
                    border = BorderStroke(0.8.dp, tableTheme.accentColor.copy(alpha = 0.65f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "دست‌های برد",
                            tint = tableTheme.accentBright,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "برد $matchScore/$targetHands",
                            style = MaterialTheme.typography.labelSmall,
                            color = tableTheme.accentBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(targetHands.coerceAtMost(7)) { idx ->
                    val won = idx < matchScore
                    Box(
                        modifier = Modifier
                            .size(width = 8.dp, height = 4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (won) tableTheme.accentBright else Color.White.copy(alpha = 0.14f)
                            )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "گرفته‌شده",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmMutedText
                )
                Text(
                    text = "$tricksWon از ۷",
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                repeat(7) { idx ->
                    val filled = idx < tricksWon
                    val segColor by animateColorAsState(
                        targetValue = if (filled) accentColor else Color.White.copy(alpha = 0.12f),
                        label = "trickSeg"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(segColor)
                    )
                }
            }
        }
    }
}

@Composable
private fun TrumpCenterMedallion(
    trumpSuit: Suit?,
    tableTheme: TableTheme
) {
    val suitColor = when {
        trumpSuit == null -> tableTheme.accentBright
        trumpSuit.isRed -> CrimsonSuit
        else -> ObsidianSuit
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (trumpSuit != null) IvoryCard else tableTheme.midColor,
        border = BorderStroke(1.8.dp, tableTheme.accentBright),
        shadowElevation = 6.dp,
        modifier = Modifier.size(width = 64.dp, height = 74.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (trumpSuit != null) {
                Text(
                    text = trumpSuit.symbol,
                    color = suitColor,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 26.sp
                )
                Text(
                    text = trumpSuit.persianName,
                    color = ObsidianSuit,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold
                )
            } else {
                Text(
                    text = "👑",
                    fontSize = 20.sp
                )
                Text(
                    text = "تعیین حکم",
                    color = tableTheme.accentBright,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun TableSeatBadge(
    player: SeatPlayer,
    roleLabel: String,
    teamColor: Color,
    cardCount: Int,
    isHakem: Boolean,
    isTurn: Boolean,
    tableTheme: TableTheme,
    chatBanner: QuickChatBanner?,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    showMiniFan: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "turnPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isTurn) {
            tableTheme.accentBright.copy(alpha = pulseAlpha)
        } else {
            tableTheme.accentColor.copy(alpha = 0.4f)
        },
        label = "seatTurnBorder"
    )
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isTurn) tableTheme.accentColor.copy(alpha = 0.28f) else tableTheme.deepColor.copy(alpha = 0.84f),
            border = BorderStroke(
                width = if (isTurn) 2.2.dp else 1.dp,
                color = borderColor
            ),
            shadowElevation = if (isTurn) 10.dp else 3.dp
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.padding(
                    horizontal = if (compact) 8.dp else 12.dp,
                    vertical = if (compact) 6.dp else 7.dp
                )
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 28.dp else 32.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    teamColor.copy(alpha = 0.42f),
                                    tableTheme.deepColor
                                )
                            )
                        )
                        .border(1.4.dp, if (isTurn) tableTheme.accentBright else teamColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = player.name.take(1),
                        color = IvoryText,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column {
                    Text(
                        text = buildString {
                            if (isHakem) append("👑 ")
                            append(player.name)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = IvoryText,
                        fontWeight = if (isTurn || isHakem) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = if (compact) 80.dp else 136.dp)
                    )
                    Text(
                        text = "$roleLabel • $cardCount کارت",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isTurn) tableTheme.accentBright else WarmMutedText
                    )
                }
            }
        }

        if (showMiniFan && cardCount > 0) {
            OpponentMiniCardFan(
                cardCount = cardCount,
                tableTheme = tableTheme
            )
        }

        AnimatedVisibility(
            visible = chatBanner != null,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut()
        ) {
            chatBanner?.let { banner ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = tableTheme.accentBright
                ) {
                    Text(
                        text = banner.message,
                        color = tableTheme.deepColor,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChoosingTrumpOverlay(
    isMyHakem: Boolean,
    hakemName: String,
    canRedealTrumpHand: Boolean,
    tableTheme: TableTheme,
    onChooseTrump: (Suit) -> Unit,
    onRedealTrumpHand: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .widthIn(max = 370.dp),
        shape = RoundedCornerShape(24.dp),
        color = tableTheme.deepColor.copy(alpha = 0.96f),
        border = BorderStroke(1.8.dp, tableTheme.accentBright),
        shadowElevation = 14.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isMyHakem) {
                Text(
                    text = "👑 شما حاکم هستید!",
                    style = MaterialTheme.typography.titleMedium,
                    color = tableTheme.accentBright,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "با توجه به ۵ کارت اول خود، خال حکم را انتخاب کنید:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmMutedText,
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Suit.entries.forEach { suit ->
                        val suitColor = if (suit.isRed) CrimsonSuit else ObsidianSuit
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(70.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onChooseTrump(suit) }
                                .testTag("choose_trump_${suit.name}"),
                            shape = RoundedCornerShape(14.dp),
                            color = IvoryCard,
                            border = BorderStroke(1.5.dp, tableTheme.accentColor)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = suit.symbol,
                                    color = suitColor,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = suit.persianName,
                                    color = ObsidianSuit,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (canRedealTrumpHand) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AmberWarning.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.75f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "همه ۵ کارت اول شما زیر ۱۰ هستند؛ می‌توانید کارت‌ها را تعویض کنید!",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberWarning,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onRedealTrumpHand,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("redeal_under_ten_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AmberWarning,
                                    contentColor = tableTheme.deepColor
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = "تعویض کارت‌ها (زیر ۱۰)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "👑 $hakemName حاکم است",
                    style = MaterialTheme.typography.titleMedium,
                    color = tableTheme.accentBright,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "در حال انتظار برای انتخاب خال حکم...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmMutedText
                )
            }
        }
    }
}

@Composable
private fun PlayerHandFan(
    hand: List<Card>,
    trumpSuit: Suit?,
    legalCards: Set<Card>,
    selectedCardId: String?,
    isMyTurn: Boolean,
    accentColor: Color,
    onCardClick: (Card) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(142.dp)
            .padding(top = 20.dp, bottom = 4.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        if (hand.isEmpty()) return@BoxWithConstraints

        val cardWidth = if (maxWidth < 380.dp) 62.dp else 72.dp
        val cardHeight = if (maxWidth < 380.dp) 94.dp else 108.dp
        val availableWidth = (maxWidth - 10.dp).coerceAtLeast(cardWidth)
        val step = if (hand.size <= 1) {
            0.dp
        } else {
            ((availableWidth - cardWidth) / (hand.size - 1)).coerceIn(22.dp, cardWidth + 6.dp)
        }
        val totalSpan = cardWidth + step * (hand.size - 1)
        val midIndex = (hand.size - 1) / 2f

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .width(totalSpan)
                    .height(cardHeight + 10.dp)
            ) {
                hand.forEachIndexed { index, card ->
                    val isLegal = !isMyTurn || card in legalCards
                    val isSelected = selectedCardId == card.id
                    val normalizedOffset = if (midIndex == 0f) 0f else (index - midIndex) / midIndex
                    val arcDropY = if (isSelected) 0.dp else (abs(normalizedOffset) * abs(normalizedOffset) * 7f).dp
                    val fanRotation = if (isSelected) 0f else normalizedOffset * 5.5f

                    PlayingCardFront(
                        card = card,
                        width = cardWidth,
                        height = cardHeight,
                        isTrump = card.suit == trumpSuit,
                        isLegal = isLegal,
                        isSelected = isSelected,
                        accentColor = accentColor,
                        onClick = { onCardClick(card) },
                        modifier = Modifier
                            .offset(x = step * index, y = arcDropY)
                            .graphicsLayer { rotationZ = fanRotation }
                    )
                }
            }
        }
    }
}

@Composable
private fun HandOverOverlay(
    snap: ClientGameSnapshot,
    myTeam: Int,
    tableTheme: TableTheme,
    canControlNext: Boolean,
    onNextHand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = snap.lastHandSummary ?: return
    val didWeWin = summary.winningTeam == myTeam
    val title = when {
        summary.isHakemKot -> if (didWeWin) "حاکم‌کُت! (+۳ امتیاز)" else "حاکم‌کُت شدید! (+۳ برای حریف)"
        summary.isKot -> if (didWeWin) "کُت! (+۲ امتیاز)" else "کُت شدید! (+۲ برای حریف)"
        else -> if (didWeWin) "این دست را بردید! (+۱)" else "حریف این دست را برد (+۱)"
    }
    val nextHakemName = snap.players.getOrNull(summary.nextHakemSeat)?.name ?: "حاکم"

    Surface(
        modifier = modifier
            .padding(horizontal = 20.dp)
            .widthIn(max = 350.dp),
        shape = RoundedCornerShape(24.dp),
        color = tableTheme.deepColor.copy(alpha = 0.96f),
        border = BorderStroke(1.8.dp, if (didWeWin) JadeSuccess else tableTheme.accentBright),
        shadowElevation = 14.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = if (didWeWin) JadeSuccess else tableTheme.accentBright,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = IvoryText,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "دورهای گرفته‌شده: تیم ۱ (${summary.team1Tricks}) — تیم ۲ (${summary.team2Tricks})",
                style = MaterialTheme.typography.bodyMedium,
                color = WarmMutedText
            )
            Text(
                text = "دست‌های برد کل: ${snap.team1MatchScore} به ${snap.team2MatchScore} (هدف: ${snap.targetHands})",
                style = MaterialTheme.typography.bodyMedium,
                color = tableTheme.accentBright,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "حاکم دست بعد: 👑 $nextHakemName",
                style = MaterialTheme.typography.labelLarge,
                color = IvoryText
            )

            if (canControlNext) {
                Button(
                    onClick = onNextHand,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("next_hand_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tableTheme.accentColor,
                        contentColor = tableTheme.deepColor
                    )
                ) {
                    Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("شروع دست بعدی", fontWeight = FontWeight.Bold)
                }
            } else {
                Text(
                    text = "منتظر شروع دست بعدی توسط میزبان...",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmMutedText
                )
            }
        }
    }
}

@Composable
private fun MatchOverOverlay(
    snap: ClientGameSnapshot,
    myTeam: Int,
    tableTheme: TableTheme,
    canRematch: Boolean,
    onRematch: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val myScore = if (myTeam == 1) snap.team1MatchScore else snap.team2MatchScore
    val oppScore = if (myTeam == 1) snap.team2MatchScore else snap.team1MatchScore
    val didWeWin = myScore > oppScore

    Surface(
        modifier = modifier
            .padding(horizontal = 20.dp)
            .widthIn(max = 360.dp),
        shape = RoundedCornerShape(26.dp),
        color = tableTheme.deepColor.copy(alpha = 0.97f),
        border = BorderStroke(2.dp, tableTheme.accentBright),
        shadowElevation = 16.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_victory_crown),
                contentDescription = "تاج قهرمانی حکم",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(116.dp)
                    .clip(CircleShape)
            )
            Text(
                text = if (didWeWin) "قهرمان مسابقه شدید!" else "حریف برنده مسابقه شد",
                style = MaterialTheme.typography.headlineSmall,
                color = if (didWeWin) tableTheme.accentBright else IvoryText,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "نتیجه نهایی دست‌های برد: تیم ما $myScore — حریف $oppScore",
                style = MaterialTheme.typography.titleSmall,
                color = if (didWeWin) JadeSuccess else WarmMutedText
            )

            if (canRematch) {
                Button(
                    onClick = onRematch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("rematch_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tableTheme.accentColor,
                        contentColor = tableTheme.deepColor
                    )
                ) {
                    Icon(imageVector = Icons.Rounded.Replay, contentDescription = null)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("بازی مجدد", fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = onExit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("match_over_exit_button"),
                border = BorderStroke(1.dp, tableTheme.accentColor.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = IvoryText)
            ) {
                Text("بازگشت به صفحه اصلی")
            }
        }
    }
}
