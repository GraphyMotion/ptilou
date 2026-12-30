package com.ptilou.app.feature.jeux

import com.ptilou.app.core.ui.components.focusDepart
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ptilou.app.core.ui.components.BarreSuperieure
import com.ptilou.app.core.ui.components.BoutonPapier
import com.ptilou.app.core.ui.components.FondPapier
import com.ptilou.app.core.ui.theme.PtilouBlue
import com.ptilou.app.core.ui.theme.PtilouRed
import com.ptilou.app.core.ui.theme.PtilouViolet
import com.ptilou.app.domain.JeuPtilou

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JeuxScreen(
    onOuvrirMemory: (calculs: Boolean) -> Unit,
    onOuvrirBulles: () -> Unit,
    onRetourAccueil: () -> Unit,
    onRetourArriere: () -> Unit,
    viewModel: JeuxViewModel = hiltViewModel()
) {
    val pieces by viewModel.pieces.collectAsState()
    val credits by viewModel.credits.collectAsState()
    val records by viewModel.records.collectAsState()

    val bouton: @Composable (String, JeuPtilou, String, Color, () -> Unit) -> Unit = { titre, jeu, unite, couleur, ouvrir ->
        BoutonPapier(
            onClick = { viewModel.lancerPartie(ouvrir) },
            enabled = credits > 0,
            couleur = couleur,
            graine = jeu.ordinal,
            modifier = Modifier.focusDepart(jeu == JeuPtilou.BULLES && credits > 0).width(290.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(titre, style = MaterialTheme.typography.titleLarge)
                Text(
                    records[jeu]?.let { "🏆 ${pluriel(it, unite)}" } ?: "Pas encore de record",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }

    FondPapier {
        Column(modifier = Modifier.fillMaxSize()) {
            BarreSuperieure(onRetourArriere = onRetourArriere, onRetourAccueil = onRetourAccueil, pieces = pieces)
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Choisis ton jeu", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "🎮 ${pluriel(credits, "partie")} à jouer",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    bouton("🫧 Bulles à calcul", JeuPtilou.BULLES, "point", PtilouBlue, onOuvrirBulles)
                    bouton("🧮 Mémory calculs", JeuPtilou.MEMORY_CALCULS, "essai", PtilouViolet) { onOuvrirMemory(true) }
                    bouton("🃏 Mémory images", JeuPtilou.MEMORY_IMAGES, "essai", PtilouRed) { onOuvrirMemory(false) }
                }
            }
        }
    }
}
