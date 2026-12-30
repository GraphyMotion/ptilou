package com.ptilou.app.feature.memory

import com.ptilou.app.core.ui.components.ecranBas
import com.ptilou.app.core.ui.components.FormePapier
import com.ptilou.app.core.ui.components.cadreFocus
import com.ptilou.app.core.ui.components.focusDepart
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ptilou.app.core.ui.components.BarreSuperieure
import com.ptilou.app.core.ui.components.FondPapier
import com.ptilou.app.core.ui.components.papier
import com.ptilou.app.core.ui.theme.PtilouSurface
import com.ptilou.app.core.ui.theme.PtilouBlue
import com.ptilou.app.core.ui.theme.PtilouOrange
import com.ptilou.app.core.ui.theme.PtilouTextDark
import com.ptilou.app.domain.JeuPtilou
import com.ptilou.app.feature.jeux.FinDePartie
import com.ptilou.app.feature.jeux.pluriel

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
            uiState.resultat?.let {
                FinDePartie("Toutes les paires en ${pluriel(it.score, "essai")} !", "essai", it, creditsJeu, viewModel::rejouer)
                return@Column
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = if (viewModel.jeu == JeuPtilou.MEMORY_CALCULS) "Trouve le calcul et son résultat" else "Trouve les images pareilles", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                Text(
                    text = "${uiState.pairesTrouvees} / ${uiState.cartes.size / 2} paires · ${pluriel(uiState.essais, "essai")}",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                )

                // Téléphone couché : 2 rangées de 8 tiennent en hauteur, pas 4 rangées de 4.
                val parLigne = if (ecranBas()) 8 else 4
                val cote = ((LocalConfiguration.current.screenWidthDp - 48) / parLigne - 8).coerceAtMost(84).dp
                uiState.cartes.chunked(parLigne).forEach { ligne ->
                    Row {
                        ligne.forEach { carte ->
                            CarteMemoryVue(
                                carte = carte,
                                cote = cote,
                                onClick = { viewModel.retournerCarte(carte.id) }
                            )
                        }
                    }
                }

            }
        }
    }
}

@Composable
private fun CarteMemoryVue(carte: CarteMemory, cote: Dp, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(4.dp)
            .size(cote)
            .focusDepart(carte.id == 0)
            .cadreFocus(FormePapier(carte.id))
            // Toujours cliquable (le jeu ignore une carte déjà retournée) : désactivée, elle perdait la sélection.
            .clickable(onClick = onClick)
            .papier(
                if (carte.trouvee) PtilouOrange else if (carte.retournee) PtilouSurface else PtilouBlue,
                graine = carte.id
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (carte.retournee || carte.trouvee) carte.symbole else "?",
            color = if (carte.retournee || carte.trouvee) PtilouTextDark else PtilouSurface,
            // « 10×5 » doit tenir sur la carte.
            style = if (carte.symbole.length > 2 && (carte.retournee || carte.trouvee) && carte.symbole[0].isDigit()) {
                MaterialTheme.typography.titleLarge
            } else MaterialTheme.typography.headlineMedium,
            maxLines = 1
        )
    }
}
