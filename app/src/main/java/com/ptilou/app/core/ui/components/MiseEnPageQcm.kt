package com.ptilou.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ptilou.app.core.ui.theme.PtilouGreen
import com.ptilou.app.core.ui.theme.PtilouRed
import com.ptilou.app.core.ui.theme.PtilouSurface
import com.ptilou.app.core.ui.theme.PtilouYellow

// Écran large et peu haut : téléphone couché, ou télé (960 × 540 dp).
@Composable
fun ecranBas(): Boolean = LocalConfiguration.current.run {
    screenHeightDp < 480 || (screenHeightDp < 600 && screenWidthDp > screenHeightDp)
}

// Question puis choix, l'un sous l'autre. Téléphone couché : question à gauche, choix à
// droite, sinon il fallait défiler pour voir les réponses.
@Composable
fun MiseEnPageQcm(
    enTete: @Composable () -> Unit,
    question: @Composable ColumnScope.() -> Unit,
    choix: @Composable ColumnScope.() -> Unit
) {
    if (ecranBas()) {
        Row(Modifier.fillMaxSize().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Colonne(Modifier.weight(1f).fillMaxHeight()) { enTete(); FeuilleExercice(contenu = question) }
            Colonne(Modifier.weight(1f).fillMaxHeight(), choix)
        }
    } else {
        Colonne(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            enTete()
            FeuilleExercice(contenu = question)
            choix()
        }
    }
}

// La feuille blanche où se trouve l'énoncé.
@Composable
fun FeuilleExercice(modifier: Modifier = Modifier, contenu: @Composable ColumnScope.() -> Unit) = Column(
    modifier = modifier
        .padding(vertical = 8.dp)
        .widthIn(max = 640.dp)
        .fillMaxWidth()
        .papier(graine = 5)
        .padding(horizontal = 20.dp, vertical = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    content = contenu
)

// Une fois la réponse donnée : bonne réponse en vert, erreur en rouge, avec un signe en plus
// de la couleur.
@Composable
fun ChoixQcm(propositions: List<String>, bonneReponse: Int, selection: Int?, aRepondu: Boolean, onChoisir: (Int) -> Unit) {
    propositions.forEachIndexed { index, proposition ->
        val juste = aRepondu && index == bonneReponse
        val faux = aRepondu && !juste && index == selection
        BoutonPapier(
            onClick = { onChoisir(index) },
            enabled = !aRepondu,
            couleur = PtilouYellow,
            couleurInactif = if (juste) PtilouGreen else if (faux) PtilouRed else PtilouSurface,
            graine = index + 10,
            modifier = Modifier.focusDepart(index == 0 && !aRepondu, propositions).padding(vertical = 5.dp).widthIn(max = 640.dp).fillMaxWidth()
        ) {
            Text(
                (if (juste) "✓ " else if (faux) "✗ " else "") + proposition,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}

@Composable
private fun Colonne(modifier: Modifier, contenu: @Composable ColumnScope.() -> Unit) = Column(
    modifier = modifier.verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
    content = contenu
)
