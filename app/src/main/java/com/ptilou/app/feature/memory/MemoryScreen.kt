package com.ptilou.app.feature.memory

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.ptilou.app.core.ui.components.papier
import com.ptilou.app.core.ui.theme.PtilouSurface
import com.ptilou.app.core.ui.theme.PtilouBlue
import com.ptilou.app.core.ui.theme.PtilouOrange
import com.ptilou.app.core.ui.theme.PtilouOrangeDark
import com.ptilou.app.core.ui.theme.PtilouTextDark

@Composable
fun MemoryScreen(
    onRetourAccueil: () -> Unit,
    onRetourArriere: () -> Unit,
    viewModel: MemoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val pieces by viewModel.pieces.collectAsState()
    val creditsJeu by viewModel.creditsJeu.collectAsState()

    FondPapier {
        Column(modifier = Modifier.fillMaxSize()) {
            BarreSuperieure(onRetourArriere = onRetourArriere, onRetourAccueil = onRetourAccueil, pieces = pieces)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Jeu de Ptilou : Mémory", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "${uiState.pairesTrouvees} / ${uiState.cartes.size / 2} paires trouvées",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                )

                // Téléphone couché : 2 rangées de 8 tiennent en hauteur, pas 4 rangées de 4.
                val parLigne = if (LocalConfiguration.current.screenHeightDp < 480) 8 else 4
                uiState.cartes.chunked(parLigne).forEach { ligne ->
                    Row {
                        ligne.forEach { carte ->
                            CarteMemoryVue(
                                carte = carte,
                                onClick = { viewModel.retournerCarte(carte.id) }
                            )
                        }
                    }
                }

                if (uiState.jeuTermine) {
                    Text(
                        text = "Bravo, tu as trouvé toutes les paires ! 🎉",
                        color = PtilouOrangeDark,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                    if (creditsJeu > 0) {
                        BoutonPapier(onClick = { viewModel.rejouer() }, modifier = Modifier.padding(top = 8.dp)) {
                            Text("Rejouer ($creditsJeu partie${if (creditsJeu > 1) "s" else ""} restante${if (creditsJeu > 1) "s" else ""})")
                        }
                    } else {
                        Text(
                            text = "Tu as utilisé tes parties ! Continue à faire des exercices pour en débloquer d'autres.",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CarteMemoryVue(carte: CarteMemory, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(4.dp)
            .size(64.dp)
            .clickable(enabled = !carte.retournee && !carte.trouvee, onClick = onClick)
            .papier(
                if (carte.trouvee) PtilouOrange else if (carte.retournee) PtilouSurface else PtilouBlue,
                graine = carte.id
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (carte.retournee || carte.trouvee) carte.symbole else "?",
            color = if (carte.retournee || carte.trouvee) PtilouTextDark else PtilouSurface,
            style = MaterialTheme.typography.headlineMedium
        )
    }
}
