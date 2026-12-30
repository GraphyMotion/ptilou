package com.ptilou.app.feature.ecriture

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ptilou.app.core.ui.components.FormeColline
import com.ptilou.app.core.ui.components.Touche
import com.ptilou.app.core.ui.theme.PtilouColline
import com.ptilou.app.core.ui.theme.PtilouOrange
import com.ptilou.app.core.ui.theme.PtilouYellow
import kotlinx.coroutines.awaitCancellation

private val RANGEES = listOf("éèêëàâîôùç", "azertyuiop", "qsdfghjklm")
private const val DERNIERE_RANGEE = "wxcvbn'"

// Clavier de la dictée. Celui du téléphone affiche des suggestions qui donnent
// l'orthographe du mot (Gboard ignore même TYPE_TEXT_FLAG_NO_SUGGESTIONS), et ses accents
// sont cachés derrière un appui long.
@Composable
fun ClavierDictee(onLettre: (Char) -> Unit, onEffacer: () -> Unit, onValider: () -> Unit) {
    val hauteur = if (LocalConfiguration.current.screenHeightDp < 480) 38.dp else 50.dp
    val lettre = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
    Box(Modifier.fillMaxWidth().background(PtilouColline, FormeColline), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.widthIn(max = 720.dp).padding(start = 6.dp, end = 6.dp, top = 20.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            RANGEES.forEach { rangee ->
                Row(Modifier.height(hauteur), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    rangee.forEach { Touche("$it", style = lettre, depart = it == 'g') { onLettre(it) } }
                }
            }
            Row(Modifier.height(hauteur), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                DERNIERE_RANGEE.forEach { Touche("$it", style = lettre) { onLettre(it) } }
                Touche("⌫", 1.5f, PtilouOrange, "Effacer", onClick = onEffacer)
                Touche("✓", 1.5f, PtilouYellow, "Valider le mot", onClick = onValider)
            }
        }
    }
}

// Le champ garde le focus (curseur, clavier externe) mais n'ouvre jamais le clavier du téléphone.
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SansClavierSysteme(contenu: @Composable () -> Unit) {
    InterceptPlatformTextInput(interceptor = { _, _ -> awaitCancellation() }, content = contenu)
}
