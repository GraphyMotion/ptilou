package com.ptilou.app.feature.progression

import com.ptilou.app.core.ui.components.focusDepart
import com.ptilou.app.core.ui.components.FormePapier
import com.ptilou.app.core.ui.components.ligneTele
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ptilou.app.core.ui.components.BarreSuperieure
import com.ptilou.app.core.ui.components.BoutonPapier
import com.ptilou.app.core.ui.components.FondPapier
import com.ptilou.app.core.ui.components.PorteParentale
import com.ptilou.app.core.ui.components.papier
import com.ptilou.app.core.ui.model.CompetenceUi
import com.ptilou.app.core.ui.theme.PtilouOrange
import com.ptilou.app.core.ui.theme.PtilouYellow

@Composable
fun ProgressionScreen(
    onRetourAccueil: () -> Unit,
    onRetourArriere: () -> Unit,
    onOuvrirParent: () -> Unit,
    viewModel: ProgressionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var porteOuverte by remember { mutableStateOf(false) }

    if (porteOuverte) {
        PorteParentale(
            onOuvert = { porteOuverte = false; onOuvrirParent() },
            onAnnuler = { porteOuverte = false }
        )
    }

    FondPapier {
        Column(modifier = Modifier.fillMaxSize()) {
            BarreSuperieure(onRetourArriere = onRetourArriere, onRetourAccueil = onRetourAccueil, pieces = uiState.pieces)

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) { item { Column {
                Text(text = "Ma progression", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "🔥 ${uiState.streak.streakActuel} jour(s) d'affilée (record : ${uiState.streak.streakMax})",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text(
                    text = "🏅 ${uiState.nombreBadges} badge(s) obtenu(s)",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = "Une compétence maîtrisée = une fleur sur ton arbre !",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
                BoutonPapier(onClick = { porteOuverte = true }, couleur = PtilouYellow, modifier = Modifier.focusDepart().padding(vertical = 8.dp)) {
                    Text("👨‍👩‍👦 Espace parent")
                }
            } }

                items(uiState.competences, key = { it.code }) { item ->
                    LigneCompetence(item)
                }
            }
        }
    }
}

@Composable
private fun LigneCompetence(item: CompetenceUi) {
    Column(Modifier.fillMaxWidth().ligneTele(FormePapier(item.code.hashCode())).papier(graine = item.code.hashCode()).padding(16.dp)) {
            Text(text = item.libelle, style = MaterialTheme.typography.titleLarge)
            LinearProgressIndicator(
                progress = { item.score.coerceIn(0f, 1f) },
                color = PtilouOrange,
                strokeCap = StrokeCap.Butt,
                gapSize = 0.dp,
                drawStopIndicator = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .height(12.dp)
            )
            if (item.maitrise) {
                Text(text = "Maîtrisé !", style = MaterialTheme.typography.bodyMedium)
            }
    }
}
