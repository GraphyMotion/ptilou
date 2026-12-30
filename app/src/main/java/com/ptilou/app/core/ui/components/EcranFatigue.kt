package com.ptilou.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.ptilou.app.core.ui.theme.PtilouYellow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ptilou.app.domain.ReglesJeu

// Affiché par-dessus toute l'app quand le temps du jour est écoulé. La Surface plein écran
// bloque les touches vers les écrans dessous.
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun EcranFatigue(onAccorderBonus: () -> Unit) {
    var porteOuverte by remember { mutableStateOf(false) }

    // Prend le focus et le garde : ferme le clavier, et les flèches n'atteignent plus l'écran du dessous.
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    Box(Modifier.focusProperties { exit = { FocusRequester.Cancel } }.focusGroup()) {
        Box(Modifier.focusRequester(focus).focusable()) {
    FondPapier {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MascotteFace(humeur = HumeurPtilou.DORT, taille = tailleMascotteAdaptee())
            Text(
                text = "Ptilou est fatigué",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                text = "Tu as bien travaillé aujourd'hui. À demain !",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
            BoutonPapier(onClick = { porteOuverte = true }, couleur = PtilouYellow, modifier = Modifier.focusDepart().padding(top = 32.dp)) {
                Text("Parent : accorder ${ReglesJeu.MINUTES_BONUS} min de plus")
            }
        }
    }
        }
    }

    if (porteOuverte) {
        PorteParentale(
            onOuvert = {
                porteOuverte = false
                onAccorderBonus()
            },
            onAnnuler = { porteOuverte = false }
        )
    }
}
