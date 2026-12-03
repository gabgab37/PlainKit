package hrln.interactive.sidekit.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** The system font (Roboto on Dumber OS), as Android 14 and the projected apps use. */
private fun style(size: Int, lineHeight: Int) = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = FontWeight.Normal,
    fontSize = size.sp,
    lineHeight = lineHeight.sp
)

/**
 * Type scale in the system font. Sizes come from the Sidekit Figma mocks, where text-node heights
 * gave the sizes (line height ~1.21x).
 */
@Immutable
data class SidekitTypography(
    /** 24° in Sideweather. */
    val display: TextStyle = style(76, 92),
    /** Large numbers: balance, step count. */
    val numeric: TextStyle = style(60, 73),
    /** Header frame titles and the launcher clock. */
    val title: TextStyle = style(50, 61),
    val headline: TextStyle = style(42, 51),
    /** Item, button and key labels. */
    val body: TextStyle = style(36, 44),
    val bodySmall: TextStyle = style(32, 39),
    val label: TextStyle = style(30, 36),
    val caption: TextStyle = style(28, 34),
    val small: TextStyle = style(24, 29),
    val tiny: TextStyle = style(22, 27)
)
