package hrln.interactive.sidekit.design.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * SideKit spacing tokens. The first five are Figma variables in the `spacing/` collection;
 * the rest are measured from the component sheets (Item 62:950, Action Button Frame 62:148,
 * Header frame 62:898) because Figma has no variables for them.
 *
 * All values are in canvas units: 1.dp == 1 Figma px on the 480 x 640 Sidephone frame
 * (see [hrln.interactive.sidekit.design.canvas.SidekitCanvas]).
 */
@Immutable
data class SidekitSpacing(
    // Figma variables
    val pagePadding: Dp = 10.dp,
    val pageGap: Dp = 10.dp,
    val itemOuterGap: Dp = 3.dp,
    val actionButtonGap: Dp = 10.dp,
    val actionButtonPadding: Dp = 34.dp,
    // Measured from components
    val itemPadding: Dp = 30.dp,
    val itemContentGap: Dp = 14.dp,
    /** Space above the header title. The Figma frame uses [itemPadding]; compact mode trims it. */
    val headerPaddingTop: Dp = 30.dp,
    val headerHeight: Dp = 103.dp,
    val itemHeight: Dp = 104.dp,
    /** Height of the compact list rows used by settings and file lists. */
    val compactRowHeight: Dp = 74.dp,
    val actionBarHeight: Dp = 112.dp,
    /** One small line per action button instead of up to two body-size lines. */
    val miniActionBar: Boolean = false,
    val iconSize: Dp = 40.dp,
    val tileIconSize: Dp = 44.dp
) {
    companion object {
        /**
         * The measured Figma sizes, except the top and bottom chrome: the header title sits 14
         * above its line box (a 75 tall header, 28 less than the mock) and the action bar shrinks
         * to a mini strip. On a phone with a full physical keypad (Qin F21 Pro) the buttons are
         * reached with Options/Action anyway, so the body gets the space. Chosen from
         * Settings → Compact layout.
         */
        val Compact: SidekitSpacing = SidekitSpacing(
            headerPaddingTop = 14.dp,
            headerHeight = 75.dp,
            actionBarHeight = 56.dp,
            miniActionBar = true
        )
    }
}

@Immutable
data class SidekitShapes(
    val item: RoundedCornerShape = RoundedCornerShape(ITEM_RADIUS),
    val actionButton: RoundedCornerShape = RoundedCornerShape(48.dp),
    val control: RoundedCornerShape = RoundedCornerShape(12.dp),
    /**
     * Artwork inside a list item. 24 on a 68 thumbnail keeps roughly the item's 36:104 corner
     * ratio, so the cover follows the row without turning into a circle.
     */
    val artwork: RoundedCornerShape = RoundedCornerShape(24.dp)
)

/** Material 3 large shape (16dp) on the 480-wide canvas. Shared with the focus ring. */
val ITEM_RADIUS = 22.dp
