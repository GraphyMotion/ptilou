package com.ptilou.app.feature.calcul

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ptilou.app.core.ui.components.FormePapier
import com.ptilou.app.core.ui.components.papier
import com.ptilou.app.core.ui.theme.PtilouBackground
import com.ptilou.app.core.ui.theme.PtilouTextDark
import com.ptilou.app.core.ui.theme.PtilouYellow

private val COLONNE = 54.dp

// Représentation "posée" d'une addition/soustraction, comme apprise à l'école : les nombres
// alignés en colonnes, un chiffre à écrire par colonne en partant des unités (case jaune).
// Simplification assumée : pas de case dédiée à la retenue (l'enfant la gère mentalement
// ou sur une ardoise à côté), seule la réponse finale est vérifiée.
@Composable
fun CalculPose(operandeA: Int, operandeB: Int, operateur: Char, colonnes: Int, saisie: String, enabled: Boolean) {
    Column(horizontalAlignment = Alignment.End) {
        LigneChiffres("$operandeA", colonnes)
        LigneChiffres("$operandeB", colonnes, "$operateur".replace('-', '−'))
        HorizontalDivider(
            thickness = 4.dp,
            color = PtilouTextDark,
            modifier = Modifier.padding(bottom = 6.dp).width(COLONNE * (colonnes + 1))
        )
        Row {
            repeat(colonnes) { index ->
                val active = enabled && index == colonnes - 1 - saisie.length
                CaseReponse(saisie.padStart(colonnes)[index].toString(), active, index)
            }
        }
    }
}

@Composable
fun CaseReponse(texte: String, active: Boolean, graine: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(COLONNE, 58.dp)
            .padding(3.dp)
            .papier(if (active) PtilouYellow else PtilouBackground, graine)
            .then(if (active) Modifier.border(2.dp, PtilouTextDark, FormePapier(graine)) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(texte.trim(), style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
private fun LigneChiffres(nombre: String, colonnes: Int, operateur: String = "") {
    Row(Modifier.height(44.dp), verticalAlignment = Alignment.CenterVertically) {
        (listOf(operateur) + nombre.padStart(colonnes).map { it.toString() }).forEach {
            Box(modifier = Modifier.width(COLONNE), contentAlignment = Alignment.Center) {
                Text(it.trim(), style = MaterialTheme.typography.headlineLarge)
            }
        }
    }
}
