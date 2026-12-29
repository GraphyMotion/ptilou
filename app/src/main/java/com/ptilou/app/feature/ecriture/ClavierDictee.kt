package com.ptilou.app.feature.ecriture

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ptilou.app.core.ui.theme.PtilouGreen
import com.ptilou.app.core.ui.theme.PtilouOrange
import com.ptilou.app.core.ui.theme.PtilouSurface
import com.ptilou.app.core.ui.theme.PtilouTextDark
import kotlinx.coroutines.awaitCancellation

private val RANGEES = listOf("éèêëàâîôùç", "azertyuiop", "qsdfghjklm")
private const val DERNIERE_RANGEE = "wxcvbn'"

// Clavier de la dictée. Celui du téléphone affiche des suggestions qui donnent
// l'orthographe du mot (Gboard ignore même TYPE_TEXT_FLAG_NO_SUGGESTIONS), et ses accents
// sont cachés derrière un appui long.
@Composable
fun ClavierDictee(onLettre: (Char) -> Unit, onEffacer: () -> Unit, onValider: () -> Unit) {
    val hauteur = if (LocalConfiguration.current.screenHeightDp < 480) 38.dp else 50.dp
    Box(Modifier.fillMaxWidth().background(Color(0xFFF1E7DB)), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.widthIn(max = 720.dp).padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            RANGEES.forEach { rangee ->
                Row(Modifier.height(hauteur), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    rangee.forEach { Touche("$it") { onLettre(it) } }
                }
            }
            Row(Modifier.height(hauteur), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                DERNIERE_RANGEE.forEach { Touche("$it") { onLettre(it) } }
                Touche("⌫", 1.5f, PtilouOrange, "Effacer", onEffacer)
                Touche("✓", 1.5f, PtilouGreen, "Valider le mot", onValider)
            }
        }
    }
}

@Composable
private fun RowScope.Touche(
    texte: String,
    largeur: Float = 1f,
    fond: Color = PtilouSurface,
    description: String = texte,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(largeur)
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .background(fond)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Text(
            texte,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (fond == PtilouSurface) PtilouTextDark else Color.White
        )
    }
}

// Le champ garde le focus (curseur, clavier externe) mais n'ouvre jamais le clavier du téléphone.
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SansClavierSysteme(contenu: @Composable () -> Unit) {
    InterceptPlatformTextInput(interceptor = { _, _ -> awaitCancellation() }, content = contenu)
}
