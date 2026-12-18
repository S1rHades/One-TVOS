package app.pill.launcher.ui

import androidx.compose.foundation.layout.absoluteOffset
import app.pill.launcher.tr
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import app.pill.launcher.AppCategory
import app.pill.launcher.AppEntry

/** Narrowest an app card may get; the grid fits as many columns as this allows. */
val AppCardMinWidth = 106.dp
val AppCardHeight = 104.dp
private val CardShape = RoundedCornerShape(16.dp)
private val ChipShape = RoundedCornerShape(50)

/**
 * The chips above All apps: All, then each kind of app the TV has. OK on a chip picks it
 * and a white pill glides to it; focus alone only outlines it, so passing over the chips
 * (or coming up from the grid) never changes what's shown.
 */
@Composable
@OptIn(ExperimentalComposeUiApi::class)
fun CategoryChips(
    categories: List<AppCategory?>,
    selected: AppCategory?,
    onSelect: (AppCategory?) -> Unit,
    firstFocus: FocusRequester,
    modifier: Modifier = Modifier,
) {
    ChipRow(
        labels = categories.map { it?.title ?: tr("All") },
        selected = categories.indexOf(selected).coerceAtLeast(0),
        onSelect = { onSelect(categories[it]) },
        firstFocus = firstFocus,
        modifier = modifier,
    )
}

/**
 * A row of chips, one picked: OK on a chip picks it and a white pill glides to it; focus
 * alone lifts it. Used above All apps and on the Files page.
 */
@Composable
@OptIn(ExperimentalComposeUiApi::class)
fun ChipRow(
    labels: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    firstFocus: FocusRequester,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    // Where each chip sits, so the pill can glide between them
    val placed = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }
    val index = selected.coerceIn(0, (labels.size - 1).coerceAtLeast(0))
    val spot = placed[index]
    // Coming into the chips from above or below, focus lands on the one that is selected
    val chipFocus = remember(labels.size) { List(labels.size) { FocusRequester() } }
    val x by animateDpAsState(with(density) { (spot?.first ?: 0f).toDp() }, Motion.glide(), label = "chipX")
    val w by animateDpAsState(with(density) { (spot?.second ?: 0f).toDp() }, Motion.glide(), label = "chipW")
    // The chip with focus, or -1: focus shows as a lift and a soft glow, never a dark ring
    var focusedChip by remember { mutableIntStateOf(-1) }
    val pillLift by animateFloatAsState(if (focusedChip == index) 1f else 0f, FocusSpring, label = "chipPillLift")
    Box(modifier) {
        Box(
            Modifier
                // Measured from the left edge, so placed from it too, whichever way the row runs
                .align(androidx.compose.ui.AbsoluteAlignment.TopLeft)
                .absoluteOffset(x = x)
                .width(w)
                .height(38.dp)
                .graphicsLayer {
                    alpha = if (spot == null) 0f else 1f
                    val sc = 1f + 0.08f * pillLift
                    scaleX = sc
                    scaleY = sc
                }
                .shadow((8 + 14 * pillLift).dp, ChipShape, ambientColor = Color.White, spotColor = Color.White)
                .background(Palette.Focus, ChipShape),
        )
        Row(
            Modifier
                .focusProperties { enter = { chipFocus.getOrNull(index) ?: FocusRequester.Default } }
                .focusGroup(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            for ((i, label) in labels.withIndex()) {
                val on = i == index
                val focused = focusedChip == i
                // An unselected chip with focus brightens and lifts; the selected one lifts with its pill
                val lift by animateFloatAsState(if (focused) 1f else 0f, FocusSpring, label = "chipLift")
                val fill by animateColorAsState(
                    when {
                        on -> Color.Transparent
                        focused -> Color(0x4DFFFFFF)
                        else -> Color(0x1FFFFFFF)
                    },
                    tween(Motion.Quick),
                    label = "chipFill",
                )
                val edge by animateColorAsState(
                    when {
                        on -> Color.Transparent
                        focused -> Color(0xB3FFFFFF)
                        else -> Color(0x33FFFFFF)
                    },
                    tween(Motion.Quick),
                    label = "chipEdge",
                )
                val fg by animateColorAsState(if (on) Palette.Ink else Palette.TextPrimary, tween(Motion.Quick), label = "chipText")
                Box(
                    Modifier
                        .onPlaced { placed[i] = it.positionInParent().x to it.size.width.toFloat() }
                        .graphicsLayer {
                            val sc = 1f + 0.08f * lift
                            scaleX = sc
                            scaleY = sc
                        }
                        .height(38.dp)
                        .clip(ChipShape)
                        .background(fill)
                        .border(1.5.dp, edge, ChipShape)
                        .focusRequester(chipFocus[i])
                        .then(if (i == index) Modifier.focusRequester(firstFocus) else Modifier)
                        .onFocusChanged { if (it.isFocused) focusedChip = i else if (focusedChip == i) focusedChip = -1 }
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSelect(i) }
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, color = fg, fontSize = 16.sp, fontWeight = FontWeight(560), maxLines = 1)
                }
            }
        }
    }
}

/**
 * An app in All apps: a frosted card in the app's own colour, its icon, name and kind.
 * OK opens the app; holding OK (or Menu) opens its menu. Focus lifts it, rings it in
 * white as a focused favourite is, and lets its colour glow.
 */
@Composable
fun AppCard(
    app: AppEntry,
    showPinBadge: Boolean,
    onOpen: () -> Unit,
    onMenu: (okHeld: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val input = rememberTileInput(onOpen, onMenu)
    val active = input.active
    val scale by animateFloatAsState(if (active) 1.1f else 1f, FocusSpring, label = "cardScale")
    val ring by animateFloatAsState(if (active) 1f else 0f, tween(Motion.Quick), label = "cardRing")
    // No shadow at rest: drawing one under every card is costly on TV hardware
    val lift by animateDpAsState(if (active) 24.dp else 0.dp, label = "cardLift")
    val accent = Color(app.accent)

    Box(
        modifier
            .zIndex(if (active) 1f else 0f)
            .height(AppCardHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(input.modifier),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    shadowElevation = lift.toPx()
                    shape = CardShape
                    ambientShadowColor = accent
                    spotShadowColor = accent
                }
                .glass(CardShape)
                .background(
                    Brush.linearGradient(listOf(accent.copy(alpha = 0.55f), accent.copy(alpha = 0.22f)), start = Offset.Zero, end = Offset.Infinite),
                    CardShape,
                )
                .border(1.dp, Color(0x33FFFFFF), CardShape),
        )
        // The same white ring as a focused favourite: thick enough to find from the sofa
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = ring }.border(3.5.dp, Palette.Focus, CardShape))
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            AppIcon(app, depth = { 0f }, modifier = Modifier.size(38.dp).clip(Squircle))
            Spacer(Modifier.weight(1f))
            Text(
                app.label,
                style = TextStyle(fontFamily = Flex, color = Palette.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight(650), shadow = TextShadow),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (app.category != AppCategory.Other) {
                Text(
                    app.category.title,
                    style = TextStyle(fontFamily = Flex, color = Palette.TextSecondary, fontSize = 12.sp, shadow = TextShadow),
                    maxLines = 1,
                )
            }
        }
        if (showPinBadge) PinBadge(Modifier.align(Alignment.TopEnd).padding(8.dp))
    }
}
