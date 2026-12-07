package com.zacksimpson.measure.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.SimpleLightScreen
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightBottomBar
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightScrollBarPosition
import com.thelightphone.sdk.ui.LightScrollView
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.designVerticalPxToSp
import com.thelightphone.sdk.ui.gridUnitsAsDp
import com.thelightphone.sdk.ui.lightClickable
import com.zacksimpson.measure.data.CalcHistoryEntry
import com.zacksimpson.measure.data.PendingHistoryResult

// one tick up from the heading size, so the result is the one thing the eye lands on.
private const val RESULT_SCALE = 1.25f

// most recent results across every calculator, newest first. plain read-only list,
// no picker semantics, so this doesn't reuse OptionsScreen. each entry is the
// expression in small type over the result, left-aligned.
class CalcHistoryScreen(
    sealedActivity: SealedLightActivity,
    private val history: List<CalcHistoryEntry>,
) : SimpleLightScreen<Unit>(sealedActivity) {

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()

        LightTheme(colors = themeColors) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightThemeTokens.colors.background),
            ) {
                LightTopBar(center = LightTopBarCenter.Text("History"))
                if (history.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        LightText(text = "No history yet", variant = LightTextVariant.Copy)
                    }
                } else {
                    LightScrollView(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        scrollBarPosition = LightScrollBarPosition.Inside,
                    ) {
                        history.forEach { entry -> HistoryRow(entry) }
                    }
                }
                LightBottomBar(
                    items = listOf(LightBarButton.LightIcon(icon = LightIcons.CLOSE, onClick = { goBack(Unit) })),
                )
            }
        }
    }

    @Composable
    private fun HistoryRow(entry: CalcHistoryEntry) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .lightClickable(enabled = entry.tool.isNotEmpty()) {
                    PendingHistoryResult.set(entry.result)
                    openTool(entry.tool)
                }
                .padding(horizontal = 2.25f.gridUnitsAsDp(), vertical = 1f.gridUnitsAsDp()),
        ) {
            if (entry.expression.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                    Text(
                        text = styledFractions(entry.expression),
                        style = scaled(LightThemeTokens.typography.subheading),
                        color = LightThemeTokens.colors.content,
                        maxLines = 1,
                    )
                }
            }
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                Text(
                    text = styledFractions(entry.result),
                    style = scaled(LightThemeTokens.typography.heading, RESULT_SCALE),
                    color = LightThemeTokens.colors.content,
                    maxLines = 1,
                )
            }
        }
    }
}

// the sdk's own px-to-sp scaling for a type token, same as LightText applies, for
// text that needs an AnnotatedString (LightText only takes a plain String).
@Composable
private fun scaled(base: TextStyle, factor: Float = 1f): TextStyle = base.copy(
    fontSize = (base.fontSize.value * factor).designVerticalPxToSp(),
    lineHeight = (base.lineHeight.value * factor).designVerticalPxToSp(),
    letterSpacing = if (base.letterSpacing == TextUnit.Unspecified) {
        base.letterSpacing
    } else {
        base.letterSpacing.value.designVerticalPxToSp()
    },
)
