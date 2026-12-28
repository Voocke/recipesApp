package com.example.recipes.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.roundToIntRect
import androidx.compose.ui.unit.toSize
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.ScriptLabel
import com.example.recipes.ui.theme.accentColor
import dev.chrisbanes.haze.HazeState

/** The same corners on the button and the menu, so that one can turn into the other. */
private val MenuShape = RoundedCornerShape(24.dp)
private val MenuWidth = 240.dp
private val MenuPadding = 8.dp
private val RowHeight = 48.dp

/** Cuts a long list in the middle of a row, which shows that it can be scrolled. */
private val MaxMenuHeight = RowHeight * 6.5f + MenuPadding

/** Length of the fade at the edge behind which there are more options. */
private val FadeLength = 32.dp

// Springs without bounce that settle in about 0.3 s and 0.2 s
private const val OPENING_STIFFNESS = 440f
private const val CLOSING_STIFFNESS = 990f

/** Connects a [GlassMenuButton] with the [GlassMenu] that it opens. */
@Stable
class GlassMenuState internal constructor(isExpanded: MutableState<Boolean>, openness: State<Float>) {
    var isExpanded by isExpanded

    /** 0 when the menu is the size of the button, 1 when it is fully open. */
    internal val openness by openness
    internal var buttonBounds by mutableStateOf(Rect.Zero)

    /** The button and the menu replace each other at the very start of the movement. */
    internal val menuAlpha: Float get() = (openness / 0.2f).coerceIn(0f, 1f)
    internal val optionsAlpha: Float get() = ((openness - 0.3f) / 0.6f).coerceIn(0f, 1f)
}

@Composable
fun rememberGlassMenuState(): GlassMenuState {
    val isExpanded = remember { mutableStateOf(false) }
    val openness = animateFloatAsState(
        targetValue = if (isExpanded.value) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = if (isExpanded.value) OPENING_STIFFNESS else CLOSING_STIFFNESS
        ),
        label = "menuOpenness"
    )
    return remember { GlassMenuState(isExpanded, openness) }
}

/**
 * Button that shows the chosen option and turns into a menu.
 *
 * @param isActive Whether the choice changes what is on the page, so the button should stand out.
 */
@Composable
fun GlassMenuButton(
    state: GlassMenuState,
    text: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (isActive) Color.White else InkDark
    Row(
        modifier = modifier
            .onGloballyPositioned { state.buttonBounds = Rect(it.positionInRoot(), it.size.toSize()) }
            .graphicsLayer { alpha = 1f - state.menuAlpha }
            .clip(MenuShape)
            .background(if (isActive) accentColor else Color.White)
            .border(1.dp, if (isActive) accentColor else DottedBorderColor, MenuShape)
            .clickable(role = Role.DropdownList, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(start = 18.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = ScriptLabel,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            imageVector = Icons.Default.UnfoldMore,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Glass menu that grows out of its [GlassMenuButton]. Must cover the whole page and be above its content.
 *
 * @param options The first one is separated from the rest by a line.
 * @param hazeState State passed to `Modifier.hazeSource` on the content behind the menu.
 * @param safeArea Edges of the page that the menu must not cover.
 */
@Composable
fun GlassMenu(
    state: GlassMenuState,
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    hazeState: HazeState,
    safeArea: PaddingValues,
    modifier: Modifier = Modifier
) {
    val isVisible by remember(state) { derivedStateOf { state.isExpanded || state.openness > 0f } }
    if (!isVisible) return

    BackHandler(enabled = state.isExpanded) { state.isExpanded = false }

    var pagePosition by remember { mutableStateOf(Offset.Zero) }
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { pagePosition = it.positionInRoot() }
    ) {
        val highestTop = safeArea.calculateTopPadding()
        val lowestBottom = maxHeight - safeArea.calculateBottomPadding()
        val menuHeight = minOf(RowHeight * options.size + MenuPadding * 2, MaxMenuHeight, lowestBottom - highestTop)

        if (state.isExpanded) {
            // A tap anywhere outside closes the menu
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = null,
                        indication = null,
                        onClickLabel = "Закрыть меню",
                        onClick = { state.isExpanded = false }
                    )
            )
        }

        Box(
            modifier = Modifier
                .graphicsLayer { alpha = state.menuAlpha }
                // The size changes instead of the scale, so the glass bends the content correctly on the way
                .layout { measurable, constraints ->
                    val button = state.buttonBounds.translate(-pagePosition)
                    val top = button.top
                        .coerceAtMost((lowestBottom - menuHeight).toPx())
                        .coerceAtLeast(highestTop.toPx())
                    val menu = Rect(Offset(button.left, top), Size(MenuWidth.toPx(), menuHeight.toPx()))
                    val bounds = lerp(button, menu, state.openness).roundToIntRect()
                    val placeable = measurable.measure(Constraints.fixed(bounds.width, bounds.height))
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        placeable.place(bounds.topLeft)
                    }
                }
                .shadow(12.dp, MenuShape, clip = false, ambientColor = InkDark, spotColor = InkDark)
                .glass(hazeState, MenuShape, tint = GlassTint.MENU)
                .semantics { paneTitle = title }
        ) {
            // Opens with the chosen option in sight
            val listState = rememberLazyListState(initialFirstVisibleItemIndex = (selectedIndex - 3).coerceAtLeast(0))
            LazyColumn(
                state = listState,
                modifier = Modifier
                    // The glass uncovers the options, they don't shrink with it
                    .wrapContentSize(Alignment.TopStart, unbounded = true)
                    .size(MenuWidth, menuHeight)
                    .graphicsLayer {
                        alpha = state.optionsAlpha
                        // The fade must erase only the options, not the glass under them
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .fadeScrollableEdges(listState)
                    .selectableGroup(),
                contentPadding = PaddingValues(vertical = MenuPadding)
            ) {
                itemsIndexed(options) { index, option ->
                    MenuOption(
                        text = option,
                        isSelected = index == selectedIndex,
                        isEnabled = state.isExpanded,
                        hasDivider = index == 0 && options.size > 1,
                        onClick = {
                            onSelect(index)
                            state.isExpanded = false
                        }
                    )
                }
            }
        }
    }
}

/** Makes the list transparent towards the edges where it can be scrolled further. */
private fun Modifier.fadeScrollableEdges(listState: LazyListState): Modifier = drawWithContent {
    drawContent()
    val fade = FadeLength.toPx()
    if (listState.canScrollBackward) {
        drawRect(
            brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black), startY = 0f, endY = fade),
            blendMode = BlendMode.DstIn
        )
    }
    if (listState.canScrollForward) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.Black, Color.Transparent),
                startY = size.height - fade,
                endY = size.height
            ),
            blendMode = BlendMode.DstIn
        )
    }
}

@Composable
private fun MenuOption(
    text: String,
    isSelected: Boolean,
    isEnabled: Boolean,
    hasDivider: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(RowHeight)
            .drawBehind {
                if (hasDivider) {
                    val y = size.height - 0.5.dp.toPx()
                    drawLine(InkDark.copy(alpha = 0.15f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                }
            }
            .selectable(selected = isSelected, enabled = isEnabled, role = Role.RadioButton, onClick = onClick)
            .padding(start = 14.dp, end = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // The place for the check mark is always there, so that the names are aligned
        Box(modifier = Modifier.size(20.dp)) {
            if (isSelected) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = InkDark)
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = ScriptLabel,
            color = InkDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
