package com.zacksimpson.measure.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.SimpleLightScreen
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightBottomBar
import com.thelightphone.sdk.ui.LightGrid
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.gridUnitsAsDp
import com.thelightphone.sdk.ui.lightClickable

data class ViewOption(val key: String, val label: String)

// tuned for the 4-item tools menu, where this asymmetry is invisible (that list
// never reaches the bottom of the screen either way). kept as-is only for short
// lists; see topPaddingUnits/bottomPaddingUnits below for longer ones.
private const val TunedTopPaddingUnits = 6.5f
private const val TunedBottomPaddingUnits = 4f
private const val MaxItemSpacingUnits = 2.25f

private const val ShortListMaxCount = 4

// one Heading-variant line's rendered height in grid units, measured off-device
// (step between item centers at the tuned 2.25-unit spacing was ~4.575 units,
// so height = 4.575 - 2.25 = 2.325), plus a small margin for safety.
private const val ItemHeightUnits = 2.35f
private const val SafetyMarginUnits = 0.5f

// room the bottom bar takes when it's showing, so the list sizes itself to what's left.
private const val BottomBarUnits = 4.5f

// the menu sits a little lower than centered when the bar is showing.
private const val MenuShiftDownUnits = 1f

// longer lists give up padding before they give up the tuned item spacing, so
// every option list in the app reads with the same gap between rows regardless
// of how many rows there are. splits whatever's left evenly top and bottom.
// coerced to 0 rather than going negative, so a list long enough to eat the
// entire budget just sits flush instead of overlapping itself.
private fun paddingBudgetUnits(itemCount: Int, heightUnits: Float): Float {
    val contentHeight = itemCount * ItemHeightUnits + (itemCount - 1) * MaxItemSpacingUnits
    return (heightUnits - contentHeight - SafetyMarginUnits).coerceAtLeast(0f)
}

private fun topPaddingUnits(itemCount: Int, heightUnits: Float): Float =
    if (itemCount <= ShortListMaxCount) TunedTopPaddingUnits else paddingBudgetUnits(itemCount, heightUnits) / 2f

private fun bottomPaddingUnits(itemCount: Int, heightUnits: Float): Float =
    if (itemCount <= ShortListMaxCount) TunedBottomPaddingUnits else paddingBudgetUnits(itemCount, heightUnits) / 2f

// no scrolling, ever: this never shows a list longer than one screen can hold.
// item spacing only shrinks below the tuned 2.25 units if a list ever grows long
// enough that even zero padding wouldn't fit it otherwise. LightGrid.HEIGHT is a
// width-based unit here like everywhere else in this screen, valid because the
// LP3's fixed 1080x1240 resolution makes one width unit equal one height unit in px.
private fun itemSpacingUnits(itemCount: Int, heightUnits: Float): Float {
    if (itemCount <= 1) return MaxItemSpacingUnits
    val budget = heightUnits - topPaddingUnits(itemCount, heightUnits) - bottomPaddingUnits(itemCount, heightUnits) - SafetyMarginUnits
    val fitSpacing = (budget - itemCount * ItemHeightUnits) / (itemCount - 1)
    return minOf(MaxItemSpacingUnits, fitSpacing)
}

// centered, tap a line to return its key.
class OptionsScreen(
    sealedActivity: SealedLightActivity,
    private val options: List<ViewOption>,
    // the tools menu shows a settings gear along the bottom, pickers don't.
    private val showSettings: Boolean = false,
) : SimpleLightScreen<String>(sealedActivity) {

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()

        val heightUnits = LightGrid.HEIGHT - if (showSettings) BottomBarUnits else 0f
        val shiftUnits = if (showSettings) MenuShiftDownUnits else 0f

        LightTheme(colors = themeColors) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightThemeTokens.colors.background),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(
                            top = (topPaddingUnits(options.size, heightUnits) + shiftUnits).gridUnitsAsDp(),
                            bottom = (bottomPaddingUnits(options.size, heightUnits) - shiftUnits).coerceAtLeast(0f).gridUnitsAsDp(),
                        ),
                    verticalArrangement = Arrangement.spacedBy(itemSpacingUnits(options.size, heightUnits).gridUnitsAsDp()),
                ) {
                    options.forEach { option ->
                        LightText(
                            text = option.label,
                            variant = LightTextVariant.Heading,
                            align = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .lightClickable { goBack(option.key) },
                        )
                    }
                }
                if (showSettings) {
                    LightBottomBar(
                        // empty slots keep the gear on the right
                        items = listOf(
                            null,
                            null,
                            LightBarButton.LightIcon(
                                icon = LightIcons.SETTINGS,
                                onClick = { navigateTo(screenFactory = { SettingsScreen(it) }) },
                            ),
                        ),
                    )
                }
            }
        }
    }
}
