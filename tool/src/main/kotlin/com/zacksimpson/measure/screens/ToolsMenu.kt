package com.zacksimpson.measure.screens

import com.thelightphone.sdk.SimpleLightScreen
import com.zacksimpson.measure.MainScreen

// every calculator's LIST icon opens the same menu. shared here instead of
// duplicated per screen since, unlike the calculator grids, this content and
// routing never differs by which screen opened it.
private val toolOptions = listOf(
    ViewOption("fraction-calc", "Fraction"),
    ViewOption("standard", "Decimal"),
    ViewOption("carpentry-calc", "Carpentry"),
    ViewOption("convert-units", "Convert"),
    ViewOption("ruler", "Ruler"),
)

// currentKey is the tool the calling screen already is, so selecting it is a
// no-op instead of navigating to itself.
fun SimpleLightScreen<*>.openToolsMenu(currentKey: String) {
    navigateTo(
        screenFactory = { OptionsScreen(it, toolOptions, showSettings = true) },
        resultCallback = { key ->
            if (key != currentKey) openTool(key)
        },
    )
}

// opens a tool by its menu key, also how history takes a result back to the
// calculator it came from.
fun SimpleLightScreen<*>.openTool(key: String) {
    when (key) {
        "standard" -> navigateTo(screenFactory = { MainScreen(it) })
        "fraction-calc" -> navigateTo(screenFactory = { FractionCalcScreen(it) })
        "carpentry-calc" -> navigateTo(screenFactory = { CarpentryCalcScreen(it) })
        "convert-units" -> navigateTo(screenFactory = { ConvertUnitsScreen(it) })
        "ruler" -> navigateTo(screenFactory = { RulerScreen(it) })
        else -> {
            val label = toolOptions.first { it.key == key }.label
            navigateTo(screenFactory = { UnimplementedScreen(it, "$label: not built yet.") })
        }
    }
}
