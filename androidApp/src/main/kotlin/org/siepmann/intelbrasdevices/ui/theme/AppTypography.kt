package org.siepmann.intelbrasdevices.ui.theme

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.siepmann.intelbrasdevices.R

/** O Style Guide usa só a Open Sans em dois pesos; um arquivo variável cobre os dois pelo eixo `wght`. */
@OptIn(ExperimentalTextApi::class)
private val openSans =
    FontFamily(
        AppFontWeight.entries.map { weight ->
            Font(
                resId = R.font.open_sans_variable,
                weight = FontWeight(weight.value),
                variationSettings = FontVariation.Settings(FontVariation.weight(weight.value)),
            )
        },
    )

fun appText(
    size: Int,
    weight: AppFontWeight = AppFontWeight.Regular,
): TextStyle =
    TextStyle(
        fontFamily = openSans,
        fontWeight = FontWeight(weight.value),
        fontSize = size.sp,
        color = AppColor.textPrimary,
    )
