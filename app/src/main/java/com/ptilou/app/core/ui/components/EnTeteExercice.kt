package com.ptilou.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ptilou.app.core.ui.theme.PtilouOrangeDark
import com.ptilou.app.core.ui.theme.PtilouSurface
import com.ptilou.app.core.ui.theme.PtilouYellow

// Ptilou, les étoiles de la série et « Écouter » sur une seule ligne : le reste de l'écran
// est pour l'exercice.
@Composable
fun EnTeteExercice(humeur: HumeurPtilou, bonnesReponses: Int, onEcouter: () -> Unit) {
    val hauteur = LocalConfiguration.current.screenHeightDp
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        MascotteFace(humeur = humeur, taille = if (hauteur < 720) 72.dp else if (hauteur < 900) 96.dp else 140.dp)
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            JaugeSession(bonnesReponses)
            BoutonPapier(onClick = onEcouter, couleur = PtilouYellow, graine = 3) { Text("🔊 Écouter") }
        }
    }
}

@Composable
fun MessageReessai(message: String?) {
    if (message != null) {
        Text(
            text = message,
            textAlign = TextAlign.Center,
            color = PtilouOrangeDark,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

// Prend la place du clavier une fois la réponse donnée : résultat visible sans défiler.
@Composable
fun PanneauResultat(message: String, onSuivant: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(message, color = PtilouSurface, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleLarge)
        BoutonSuivant(onSuivant)
    }
}
