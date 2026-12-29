package com.ptilou.app.feature.decouverte

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ptilou.app.core.ui.components.BarreSuperieure
import com.ptilou.app.core.ui.components.BoutonSuivant
import com.ptilou.app.core.ui.components.ChoixQcm
import com.ptilou.app.core.ui.components.ConfettiOverlay
import com.ptilou.app.core.ui.components.EnTeteExercice
import com.ptilou.app.core.ui.components.FondPapier
import com.ptilou.app.core.ui.components.Horloge
import com.ptilou.app.core.ui.components.MessageReessai
import com.ptilou.app.core.ui.components.MiseEnPageQcm
import com.ptilou.app.core.ui.components.ecranBas

@Composable
fun DecouverteExerciceScreen(
    onRetourAccueil: () -> Unit,
    onRetourArriere: () -> Unit,
    viewModel: DecouverteExerciceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val pieces by viewModel.pieces.collectAsState()
    val exercice = uiState.exercice

    FondPapier {
        Column(modifier = Modifier.fillMaxSize()) {
            BarreSuperieure(onRetourArriere = onRetourArriere, onRetourAccueil = onRetourAccueil, pieces = pieces)
            MiseEnPageQcm(
                enTete = { EnTeteExercice(uiState.humeur, uiState.bonnesReponsesSession, { viewModel.ecouter() }) },
                question = {
                    Text(text = exercice.question, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                    exercice.horloge?.let { (heure, minute) ->
                        Horloge(heure, minute, taille = if (ecranBas()) 130.dp else 190.dp, modifier = Modifier.padding(top = 8.dp))
                    }
                    MessageReessai(uiState.messageReessai)
                },
                choix = {
                    ChoixQcm(exercice.propositions, exercice.bonneReponseIndex, uiState.selectionIndex, uiState.aRepondu) {
                        viewModel.choisir(it)
                    }
                    if (uiState.aRepondu) BoutonSuivant(onClick = { viewModel.exerciceSuivant() })
                }
            )
        }
        ConfettiOverlay(declenche = uiState.celebrationDeclenchee, onTermine = { viewModel.celebrationTerminee() })
    }
}
