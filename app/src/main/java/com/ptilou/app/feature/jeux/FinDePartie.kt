package com.ptilou.app.feature.jeux

import com.ptilou.app.core.ui.components.focusDepart
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ptilou.app.core.ui.components.BoutonPapier
import com.ptilou.app.core.ui.components.Etoiles
import com.ptilou.app.core.ui.components.papier
import com.ptilou.app.core.ui.theme.PtilouOrangeDark
import com.ptilou.app.domain.ResultatJeu

fun pluriel(n: Int, mot: String) = "$n $mot${if (n > 1) "s" else ""}"

@Composable
fun FinDePartie(phrase: String, unite: String, resultat: ResultatJeu, credits: Int, onRejouer: () -> Unit) {
    // L'enfant appuie encore vite quand la partie s'arrête : une seconde sans touches,
    // sinon il relançait une partie ou quittait le jeu sans le vouloir.
    var pret by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(1000); pret = true }
    Column(
        modifier = Modifier.fillMaxSize().onPreviewKeyEvent { !pret && it.key != Key.Back }.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.papier(graine = 4).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(phrase, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Etoiles(resultat.etoiles, 3, taille = 48.dp)
            Text(
                text = when (resultat.etoiles) {
                    0 -> "Réessaie, tu vas y arriver !"
                    3 -> "Champion ! Trois étoiles !"
                    else -> "Bien joué ! Tu peux faire encore mieux."
                },
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (resultat.nouveauRecord) "🏆 Nouveau record !" else "🏆 Ton record : ${pluriel(resultat.record, unite)}",
                color = PtilouOrangeDark,
                style = MaterialTheme.typography.bodyLarge
            )
            if (credits > 0) {
                BoutonPapier(onClick = onRejouer, modifier = Modifier.focusDepart()) { Text("Rejouer (encore ${pluriel(credits, "partie")})") }
            } else {
                Text(
                    "Fais des exercices pour gagner d'autres parties.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
