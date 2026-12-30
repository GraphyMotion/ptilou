package com.ptilou.app.feature.calcul

import com.ptilou.app.core.ui.components.focusDepart
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ptilou.app.core.ui.components.BarreSuperieure
import com.ptilou.app.core.ui.components.BoutonPapier
import com.ptilou.app.core.ui.components.FondPapier
import com.ptilou.app.core.ui.theme.PtilouGreen
import com.ptilou.app.core.ui.theme.PtilouYellow
import com.ptilou.app.core.ui.components.BoutonPapier
import com.ptilou.app.core.ui.components.FondPapier
import com.ptilou.app.domain.model.CompetenceCalcul

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalculDifficulteScreen(
    skillCode: String,
    onNiveauChoisi: (Int) -> Unit,
    onRetourAccueil: () -> Unit,
    onRetourArriere: () -> Unit,
    viewModel: CalculDifficulteViewModel = hiltViewModel()
) {
    val competence = CompetenceCalcul.parCode(skillCode)
    val pieces by viewModel.pieces.collectAsState()

    FondPapier {
        Column(modifier = Modifier.fillMaxSize()) {
            BarreSuperieure(onRetourArriere = onRetourArriere, onRetourAccueil = onRetourAccueil, pieces = pieces)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = competence.libelle, style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Choisis ton niveau",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BoutonPapier(onClick = { onNiveauChoisi(0) }, modifier = Modifier.focusDepart(), couleur = PtilouGreen) { Text("Facile · 🪙 x1") }
                    BoutonPapier(onClick = { onNiveauChoisi(1) }, couleur = PtilouYellow) { Text("Moyen · 🪙 x2") }
                    BoutonPapier(onClick = { onNiveauChoisi(2) }) { Text("Difficile · 🪙 x3") }
                }
            }
        }
    }
}
