package app.pill.launcher.ui

import app.pill.launcher.tr
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.pill.launcher.nextLetters
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Canvas
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.pill.launcher.AppEntry
import app.pill.launcher.matchesQuery
import app.pill.launcher.nearlyMatches
import app.pill.launcher.searchKey
import kotlinx.coroutines.delay

private const val PANEL_MS = 260
private const val ContentLag = 150
private val CardShape = RoundedCornerShape(28.dp)

/**
 * Finds installed apps by name. A floating card below the bar: the search field on top,
 * a grid of letters on the left (seven to a row, so any letter is a few presses away; OK
 * adds one, no keyboard needed) and the matches on the right, filling in as letters are
 * added (Right from the grid's edge reaches them). OK on the field opens the TV keyboard.
 * Letters that match no app are dimmed. [onSystemSearch], when the TV has a system search
 * (Google / Assistant), adds a shortcut to it under the letters.
 */
@Composable
fun SearchPanel(
    apps: List<AppEntry>,
    pins: List<String>,
    onOpen: (AppEntry) -> Unit,
    onMenu: (AppEntry, okHeld: Boolean) -> Unit,
    onSystemSearch: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val field = remember { FocusRequester() }
    val strip = remember { FocusRequester() }
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
    val close = { visible.targetState = false }
    val matches = remember(query, apps) { match(apps, query) }

    LaunchedEffect(Unit) {
        delay(150)
        runCatching { strip.requestFocus() }
    }
    LaunchedEffect(visible.isIdle, visible.currentState) {
        if (visible.isIdle && !visible.currentState) onDismiss()
    }
    val scrimAlpha by rememberDim(visible.targetState, PANEL_MS)

    Dialog(onDismissRequest = close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().alpha(scrimAlpha).background(Palette.Scrim))
            TopNav(NavItem.Search)
            AnimatedVisibility(
                visibleState = visible,
                modifier = Modifier.align(Alignment.TopCenter),
                enter = slideInVertically(tween(PANEL_MS, easing = FastOutSlowInEasing)) { -it / 4 } + fadeIn(tween(PANEL_MS)),
                exit = slideOutVertically(tween(PANEL_MS, easing = FastOutSlowInEasing)) { -it / 4 } + fadeOut(tween(PANEL_MS)),
            ) {
                Column(
                    Modifier
                        .padding(top = NavRoom, start = 48.dp, end = 48.dp)
                        .fillMaxWidth()
                        // The card grows to the matches instead of jumping to its new height
                        .animateContentSize(tween(Motion.Quick, easing = FastOutSlowInEasing))
                        .shadow(32.dp, CardShape)
                        .glass(CardShape)
                        .padding(24.dp)
                        // The words come once the glass is there to hide the home screen
                        // behind them, and go before it: never text over text
                        .animateEnterExit(
                            enter = fadeIn(tween(160, delayMillis = ContentLag)),
                            exit = fadeOut(tween(100)),
                        ),
                ) {
                    SearchField(query, { query = it }, Modifier.focusRequester(field))
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Column(Modifier.width(LetterGridWidth)) {
                            LetterGrid(
                                next = remember(query, apps) { nextLetters(apps.map { it.label }, query) },
                                onKey = { key ->
                                    query = when (key) {
                                        DeleteKey -> query.dropLast(1)
                                        SpaceKey -> if (query.isEmpty() || query.endsWith(" ")) query else "$query "
                                        else -> query + key.lowercase()
                                    }
                                },
                                firstFocus = strip,
                            )
                            if (onSystemSearch != null) {
                                Spacer(Modifier.height(12.dp))
                                SystemSearchRow(onSystemSearch)
                            }
                        }
                        // The matches, beside the letters, as they come
                        Column(Modifier.weight(1f).heightIn(min = 120.dp)) {
                            when {
                                query.isBlank() -> Hint(tr("Pick letters, or OK on the search field for the keyboard"))
                                matches.isEmpty() -> Hint(tr("No apps match “%1\$s”", query.trim()))
                                else -> {
                                    Text(
                                        if (matches.size == 1) tr("1 app") else tr("%1\$s apps", matches.size),
                                        color = Palette.TextSecondary,
                                        fontSize = 15.sp,
                                        modifier = Modifier.padding(start = 8.dp, bottom = 4.dp),
                                    )
                                    LazyVerticalGrid(
                                        columns = GridCells.Adaptive(112.dp),
                                        contentPadding = PaddingValues(4.dp),
                                        modifier = Modifier.heightIn(max = ResultsHeight),
                                    ) {
                                        items(matches, key = { it.pkg }) { app ->
                                            AppTile(
                                                app = app,
                                                iconSize = 72.dp,
                                                showPinBadge = app.pkg in pins,
                                                onOpen = { onOpen(app) },
                                                onMenu = { held -> onMenu(app, held) },
                                                modifier = Modifier.animateItem(),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Name matches first, then names containing the query anywhere, alphabetically within each. */
private fun match(apps: List<AppEntry>, query: String): List<AppEntry> {
    val q = searchKey(query).trim()
    if (q.isEmpty()) return emptyList()
    // Accents, case and hyphens aside; and with nothing found, one slip allowed
    val hits = apps.filter { matchesQuery(it.label, q) }.ifEmpty { apps.filter { nearlyMatches(it.label, q) } }
    return hits.sortedWith(compareBy({ !searchKey(it.label).startsWith(q) }, { it.label.lowercase() }))
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit, modifier: Modifier) {
    var focused by remember { mutableStateOf(false) }
    val border by animateColorAsState(if (focused) Palette.Focus else Palette.Hairline, label = "fieldBorder")
    val shape = RoundedCornerShape(18.dp)
    BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        textStyle = TextStyle(fontFamily = Flex, color = Palette.TextPrimary, fontSize = 24.sp),
        cursorBrush = SolidColor(Palette.Focus),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused },
        decorationBox = { inner ->
            Row(
                Modifier
                    .clip(shape)
                    .background(Color(0x14FFFFFF))
                    .border(2.dp, border, shape)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SearchIcon(tint = Palette.TextSecondary, iconSize = 24.dp)
                Spacer(Modifier.width(16.dp))
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text(tr("Search apps"), color = Palette.TextTertiary, fontSize = 24.sp)
                    inner()
                }
            }
        },
    )
}

@Composable
private fun Hint(text: String) {
    Text(text, color = Palette.TextSecondary, fontSize = 17.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp))
}

@Composable
private fun SystemSearchRow(onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    val bg by animateColorAsState(if (focused) Palette.Focus else Color(0x0FFFFFFF), tween(160), label = "sysBg")
    val fg = if (focused) Palette.Ink else Palette.TextPrimary
    Row(
        Modifier
            .clip(shape)
            .background(bg)
            .onFocusChanged { focused = it.isFocused }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SearchIcon(tint = fg, iconSize = 20.dp)
        Spacer(Modifier.width(12.dp))
        Text(tr("Search the TV, films and shows"), color = fg, fontSize = 17.sp, fontWeight = FontWeight.Medium)
    }
}

private const val DeleteKey = "⌫"
private const val SpaceKey = "Space"
private const val DigitsKey = "123"
private const val LettersKey = "ABC"
private val KeyShape = RoundedCornerShape(12.dp)

/** Keys a row in the letter grid; a few keys are two or three wide. */
private const val GridColumns = 7
private val KeyGap = 6.dp
private val KeyHeight = 46.dp
private val LetterGridWidth = 380.dp
private val ResultsHeight = 300.dp

/** The keys of the letter grid, row by row: A to Z with Delete, then Space and the digits switch. */
private val LetterRows: List<List<String>> = listOf(
    "ABCDEFG".map { it.toString() },
    "HIJKLMN".map { it.toString() },
    "OPQRSTU".map { it.toString() },
    "VWXYZ".map { it.toString() } + DeleteKey,
    listOf(SpaceKey, DigitsKey),
)

/** The digits, the same shape: 0 to 9 with Delete, then Space and the letters switch. */
private val DigitRows: List<List<String>> = listOf(
    "1234567".map { it.toString() },
    "890".map { it.toString() } + DeleteKey,
    listOf(SpaceKey, LettersKey),
)

/** How many columns [key] takes in the grid. */
private fun span(key: String): Int = when (key) {
    DeleteKey -> 2
    SpaceKey -> 4
    DigitsKey, LettersKey -> 3
    else -> 1
}

/**
 * The letters in a grid seven keys wide, the shape of a TV keyboard, so any key is at most
 * a few presses from any other (the single row it replaced was up to 30). OK adds the
 * focused letter; 123 switches to digits and ABC back. Letters that no app's name
 * continues with are dimmed (they still work). Focus starts on A.
 */
@Composable
private fun LetterGrid(next: Set<Char>?, onKey: (String) -> Unit, firstFocus: FocusRequester) {
    var digits by remember { mutableStateOf(false) }
    var switched by remember { mutableStateOf(false) }
    val switchFocus = remember { FocusRequester() }
    // Latin letters run from A on the left in every language
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(KeyGap)) {
            for (row in if (digits) DigitRows else LetterRows) {
                Row(horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
                    for (key in row) {
                        val letter = key.singleOrNull()
                        val possible = next == null || letter == null || !letter.isLetterOrDigit() || letter.lowercaseChar() in next
                        val wide = span(key)
                        LetterKey(
                            key = key,
                            possible = possible,
                            onClick = {
                                when (key) {
                                    DigitsKey -> {
                                        digits = true
                                        switched = true
                                    }
                                    LettersKey -> {
                                        digits = false
                                        switched = true
                                    }
                                    else -> onKey(key)
                                }
                            },
                            modifier = Modifier
                                .width(keyWidth(wide))
                                .then(if (key == "A" || key == "1") Modifier.focusRequester(firstFocus) else Modifier)
                                .then(if (key == DigitsKey || key == LettersKey) Modifier.focusRequester(switchFocus) else Modifier),
                        )
                    }
                }
            }
        }
    }
    // After switching, focus stays on the switch, now the other way round
    LaunchedEffect(digits) { if (switched) runCatching { switchFocus.requestFocus() } }
}

/** The width of a key [span] columns wide, gaps included, so rows line up. */
private fun keyWidth(span: Int): androidx.compose.ui.unit.Dp {
    val one = (LetterGridWidth - KeyGap * (GridColumns - 1)) / GridColumns
    return one * span + KeyGap * (span - 1)
}

@Composable
private fun LetterKey(key: String, possible: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    var focused by remember { mutableStateOf(false) }
    val bg by animateColorAsState(if (focused) Palette.Focus else Color(0x1AFFFFFF), tween(Motion.Quick), label = "keyBg")
    val fg by animateColorAsState(if (focused) Palette.Ink else Palette.TextPrimary, tween(Motion.Quick), label = "keyFg")
    val scale by animateFloatAsState(if (focused) 1.1f else 1f, FocusSpring, label = "keyScale")
    Box(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (possible || focused) 1f else 0.38f
            }
            .height(KeyHeight)
            .clip(KeyShape)
            .background(bg)
            .semantics {
                contentDescription = when (key) {
                    DeleteKey -> tr("Delete")
                    SpaceKey -> tr("Space")
                    DigitsKey -> tr("Digits")
                    LettersKey -> tr("Letters")
                    else -> key
                }
            }
            .onFocusChanged { focused = it.isFocused }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (key == DeleteKey) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DeleteIcon(fg, 18.dp)
            Text(tr("Delete"), color = fg, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        } else Text(
            when (key) {
                SpaceKey -> tr("Space")
                else -> key
            },
            color = fg,
            fontSize = if (key.length > 1) 16.sp else 20.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

/** Outlined delete key: a tag pointing back, with a cross inside, in the stroke of [SearchIcon]. */
@Composable
private fun DeleteIcon(tint: Color, iconSize: Dp) {
    Canvas(Modifier.size(iconSize)) {
        val s = size.minDimension
        val stroke = s * 0.1f
        val tag = Path().apply {
            moveTo(s * 0.34f, s * 0.2f)
            lineTo(s * 0.92f, s * 0.2f)
            lineTo(s * 0.92f, s * 0.8f)
            lineTo(s * 0.34f, s * 0.8f)
            lineTo(s * 0.06f, s * 0.5f)
            close()
        }
        drawPath(tag, tint, style = Stroke(width = stroke, join = StrokeJoin.Round))
        drawLine(tint, Offset(s * 0.48f, s * 0.36f), Offset(s * 0.76f, s * 0.64f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(s * 0.76f, s * 0.36f), Offset(s * 0.48f, s * 0.64f), stroke, StrokeCap.Round)
    }
}
