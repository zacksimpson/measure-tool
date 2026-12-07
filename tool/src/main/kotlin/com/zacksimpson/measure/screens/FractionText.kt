package com.zacksimpson.measure.screens

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em

private val fractionPattern = Regex("""(\d+)/(\d+)""")

private const val DIGIT_SIZE = 0.62
private const val SLASH_SIZE = 0.9
private const val TIGHT = 0.0
private val FRACTION_WEIGHT = FontWeight(550)
private const val NUMERATOR_RAISE = 0.27f
private const val DENOMINATOR_DROP = 0f
private const val GAP_SIZE = 0.7

// draws every "n/d" like a built-in fraction glyph: small raised numerator, slash,
// small denominator on the baseline, butted against the whole number. same
// characters as the plain text, only styled, so the plain string (with its space)
// is still what gets recorded or copied.
fun styledFractions(text: String): AnnotatedString = buildAnnotatedString {
    var last = 0
    for (match in fractionPattern.findAll(text)) {
        val start = match.range.first
        val gapBefore = start > last && text[start - 1] == ' '
        append(text.substring(last, if (gapBefore) start - 1 else start))
        if (gapBefore) withStyle(SpanStyle(fontSize = GAP_SIZE.em)) { append(" ") }
        withStyle(
            SpanStyle(
                fontSize = DIGIT_SIZE.em,
                baselineShift = BaselineShift(NUMERATOR_RAISE),
                letterSpacing = TIGHT.em,
                fontWeight = FRACTION_WEIGHT,
            ),
        ) { append(match.groupValues[1]) }
        withStyle(SpanStyle(fontSize = SLASH_SIZE.em, letterSpacing = TIGHT.em, fontWeight = FRACTION_WEIGHT)) { append("/") }
        withStyle(
            SpanStyle(
                fontSize = DIGIT_SIZE.em,
                baselineShift = BaselineShift(DENOMINATOR_DROP),
                letterSpacing = TIGHT.em,
                fontWeight = FRACTION_WEIGHT,
            ),
        ) { append(match.groupValues[2]) }
        last = match.range.last + 1
    }
    append(text.substring(last))
}
