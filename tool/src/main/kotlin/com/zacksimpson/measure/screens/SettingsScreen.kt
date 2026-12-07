package com.zacksimpson.measure.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.SimpleLightScreen
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.gridUnitsAsDp
import com.thelightphone.sdk.ui.lightClickable
import com.zacksimpson.measure.data.SettingsRepository
import com.zacksimpson.measure.data.UnitSystem
import com.zacksimpson.measure.data.UnitSystemSetting
import kotlinx.coroutines.launch

// laid out like the sdk weather tool's settings: back arrow, "Settings" title, and
// a small label over the current value, tap the row to flip it.
class SettingsScreen(sealedActivity: SealedLightActivity) : SimpleLightScreen<Unit>(sealedActivity) {

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        val repo = remember { SettingsRepository(lightContext.dataStore) }
        val selected by repo.unitSystem.collectAsState(initial = UnitSystemSetting.current)
        val scope = rememberCoroutineScope()

        LightTheme(colors = themeColors) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightThemeTokens.colors.background),
            ) {
                LightTopBar(
                    leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = { goBack(Unit) }),
                    center = LightTopBarCenter.Text("Settings"),
                    modifier = Modifier.padding(bottom = 1f.gridUnitsAsDp()),
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 1f.gridUnitsAsDp()),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .lightClickable {
                                val next = if (selected == UnitSystem.METRIC) UnitSystem.IMPERIAL else UnitSystem.METRIC
                                scope.launch { repo.setUnitSystem(next) }
                            }
                            .padding(vertical = 0.75f.gridUnitsAsDp()),
                    ) {
                        LightText(text = "Units", variant = LightTextVariant.Detail)
                        LightText(
                            text = if (selected == UnitSystem.METRIC) "Metric" else "Imperial",
                            variant = LightTextVariant.Heading,
                        )
                    }
                }
            }
        }
    }
}
