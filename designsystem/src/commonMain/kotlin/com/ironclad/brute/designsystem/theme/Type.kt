package com.ironclad.brute.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import brute.designsystem.generated.resources.*

val robotoMono: FontFamily
    @Composable get() = FontFamily(
        Font(Res.font.robotomono_thin, FontWeight.Thin),
        Font(Res.font.robotomono_regular, FontWeight.Normal),
        Font(Res.font.robotomono_medium, FontWeight.Medium),
        Font(Res.font.robotomono_bold, FontWeight.Bold)
    )

val fontFamily: FontFamily
    @Composable get() = robotoMono

val Typography: Typography
    @Composable get() = Typography(
        bodySmall = TextStyle(
            color = White,
            fontFamily = fontFamily,
            fontSize = 14.sp
        ),
        headlineLarge = TextStyle(
            color = White,
            fontFamily = fontFamily,
            fontSize = 31.sp,
            fontWeight = FontWeight.SemiBold
        )
    )