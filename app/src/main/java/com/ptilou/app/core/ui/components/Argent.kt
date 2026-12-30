package com.ptilou.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.ptilou.app.core.ui.theme.PtilouOrange
import com.ptilou.app.core.ui.theme.PtilouTextDark
import com.ptilou.app.core.ui.theme.PtilouYellow
import com.ptilou.app.domain.generator.EUROS

private val Or = Color(0xFFE9B949)
private val Argente = Color(0xFFD5D8DC)

// Couleurs des vrais billets, pour que l'enfant les reconnaisse.
private fun couleurBillet(valeur: Int) = when (valeur) {
    5 -> Color(0xFFB9BFB8)
    10 -> Color(0xFFE58A80)
    20 -> Color(0xFF86B4DE)
    50 -> Color(0xFFF0A95B)
    else -> Color(0xFF93C98B)
}

@Composable
fun Euro(valeur: Int, modifier: Modifier = Modifier) {
    val description = if (valeur <= 2) "Pièce de $valeur €" else "Billet de $valeur €"
    if (valeur <= 2) {
        // 1 € : cœur argenté, tour doré. 2 € : l'inverse, et plus grande.
        val (tour, coeur) = if (valeur == 1) Or to Argente else Argente to Or
        Box(
            modifier.size(if (valeur == 1) 42.dp else 48.dp).background(tour, CircleShape)
                .border(1.5.dp, PtilouTextDark, CircleShape).padding(7.dp).background(coeur, CircleShape)
                .clearAndSetSemantics { contentDescription = description },
            contentAlignment = Alignment.Center
        ) { Text("$valeur", style = MaterialTheme.typography.labelLarge, color = PtilouTextDark) }
    } else {
        val forme = FormePapier(valeur)
        Box(
            modifier.size(76.dp, 42.dp).background(couleurBillet(valeur), forme).border(1.5.dp, PtilouTextDark, forme)
                .clearAndSetSemantics { contentDescription = description },
            contentAlignment = Alignment.Center
        ) { Text("$valeur €", style = MaterialTheme.typography.labelLarge, color = PtilouTextDark) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Argent(valeurs: List<Int>, modifier: Modifier = Modifier, suite: @Composable () -> Unit = {}) = FlowRow(
    modifier.heightIn(min = 48.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    verticalArrangement = Arrangement.spacedBy(6.dp)
) {
    valeurs.forEach { Euro(it, Modifier.align(Alignment.CenterVertically)) }
    suite()
}

// Le porte-monnaie : remplace le pavé de chiffres quand il faut payer.
@Composable
fun PaveMonnaie(onPoser: (Int) -> Unit, onEffacer: () -> Unit, onValider: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        EUROS.chunked(3).forEach { rangee ->
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rangee.forEach { valeur ->
                    Box(
                        Modifier.weight(1f).fillMaxHeight().focusDepart(valeur == 1).cadreFocus(FormePapier(valeur)).papier(graine = valeur)
                            .clickable(role = Role.Button) { onPoser(valeur) },
                        contentAlignment = Alignment.Center
                    ) { Euro(valeur) }
                }
            }
        }
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Touche("⌫", fond = PtilouOrange, description = "Effacer", onClick = onEffacer)
            Touche("✓", fond = PtilouYellow, description = "Valider", onClick = onValider)
        }
    }
}
