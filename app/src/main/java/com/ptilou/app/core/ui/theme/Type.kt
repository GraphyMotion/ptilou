@file:OptIn(ExperimentalTextApi::class)

package com.ptilou.app.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ptilou.app.R

// Titres et boutons.
val Grandstander = FontFamily(
    Font(R.font.grandstander, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(750)))
)

// Textes à lire : Andika est dessinée pour les lecteurs débutants (a, g, l, I bien distincts).
val Andika = FontFamily(
    Font(R.font.andika_regular, FontWeight.Normal),
    Font(R.font.andika_bold, FontWeight.Bold)
)

private fun titre(taille: Int) =
    TextStyle(fontFamily = Grandstander, fontWeight = FontWeight.Bold, fontSize = taille.sp, lineHeight = (taille * 1.2).sp)

private fun texte(taille: Int) =
    TextStyle(fontFamily = Andika, fontWeight = FontWeight.Normal, fontSize = taille.sp, lineHeight = (taille * 1.35).sp)

// Tailles de police volontairement grandes : lisibilité pour un lecteur débutant CE1
val PtilouTypography = Typography(
    headlineLarge = titre(40),
    headlineMedium = titre(32),
    headlineSmall = titre(26),
    titleLarge = titre(24),
    bodyLarge = texte(22),
    bodyMedium = texte(18),
    bodySmall = texte(16),
    labelLarge = titre(20)
)
