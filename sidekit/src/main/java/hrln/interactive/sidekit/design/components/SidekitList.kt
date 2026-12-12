package hrln.interactive.sidekit.design.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import hrln.interactive.sidekit.design.motion.BodyEntrance
import hrln.interactive.sidekit.design.motion.LocalBodyEntrance
import hrln.interactive.sidekit.design.theme.SidekitTheme

/**
 * The body's staggered entrance for the item at [index] of the list driven by [state]: rows rise
 * into place top first when a screen appears. Rows are otherwise drawn at full opacity.
 *
 * Runs in the draw phase only (scrolling and the entrance never recompose rows).
 */
@Composable
fun Modifier.listFade(state: LazyListState, index: Int): Modifier {
    val entrance = LocalBodyEntrance.current ?: return this
    return graphicsLayer {
        val info = state.layoutInfo
        val visible = info.visibleItemsInfo
        // Visible items are contiguous and ordered, so look the row up directly instead of scanning.
        val first = visible.firstOrNull()?.index ?: 0
        val item = visible.getOrNull(index - first)?.takeIf { it.index == index }
        val slot = item?.let {
            val pitch = it.size + info.mainAxisItemSpacing
            if (pitch > 0) (it.offset - info.viewportStartOffset).coerceAtLeast(0).toFloat() / pitch else 0f
        } ?: 0f
        val p = entrance.row(slot)
        alpha = p
        translationY = (1f - p) * BodyEntrance.RISE_DP.dp.toPx()
        compositingStrategy = CompositingStrategy.ModulateAlpha
    }
}

/** Vertical SideKit list: rows separated by `item-outer-gap`, with content padding from the scaffold. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SidekitList(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit,
) {
    // Rows stagger their own entrance (see listFade), so the body shouldn't also fade as a block.
    LocalBodyEntrance.current?.listDriven = true
    val density = LocalDensity.current
    val spacing = SidekitTheme.spacing
    val focusScroll = remember(contentPadding, density, spacing) {
        with(density) {
            FocusBand(
                top = contentPadding.calculateTopPadding().toPx(),
                bottom = contentPadding.calculateBottomPadding().toPx(),
            )
        }
    }
    CompositionLocalProvider(LocalBringIntoViewSpec provides focusScroll) {
        LazyColumn(
            // Coming back to the list (Up from the action bar) lands on the row focus left from.
            modifier = modifier.fillMaxSize().focusRestorer(),
            state = state,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(spacing.itemOuterGap),
            content = content,
        )
    }
}

/**
 * Where D-pad focus scrolls a list to: nowhere while the focused row is fully visible above the
 * action bar; past the last visible row the list scrolls just enough to show the next one.
 */
private class FocusBand(private val top: Float, private val bottom: Float) : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
        val end = containerSize - bottom
        return when {
            offset < top -> offset - top
            offset + size > end -> offset + size - end
            else -> 0f
        }
    }
}
