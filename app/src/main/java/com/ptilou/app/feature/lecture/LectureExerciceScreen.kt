package com.ptilou.app.feature.lecture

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
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ptilou.app.core.ui.components.BarreSuperieure
import com.ptilou.app.core.ui.components.BoutonSuivant
import com.ptilou.app.core.ui.components.ChoixQcm
import com.ptilou.app.core.ui.components.ConfettiOverlay
import com.ptilou.app.core.ui.components.EnTeteExercice
import com.ptilou.app.core.ui.components.FondPapier
import com.ptilou.app.core.ui.components.MessageReessai
import com.ptilou.app.core.ui.components.MiseEnPageQcm

@Composable
fun LectureExerciceScreen(
    onRetourAccueil: () -> Unit,
    onRetourArriere: () -> Unit,
    viewModel: LectureExerciceViewModel = hiltViewModel()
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
                    if (exercice.texte.isNotBlank()) {
                        Text(
                            text = exercice.texte,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 26.sp, lineHeight = 36.sp),
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                    Text(text = exercice.question, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleLarge)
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
