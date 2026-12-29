package com.ptilou.app.feature.decouverte

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.style.TextAlign
import com.ptilou.app.core.ui.components.Horloge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ptilou.app.core.ui.components.BarreSuperieure
import com.ptilou.app.core.ui.components.BoutonSuivant
import com.ptilou.app.core.ui.components.ConfettiOverlay
import com.ptilou.app.core.ui.components.JaugeSession
import com.ptilou.app.core.ui.components.MascotteFace
import com.ptilou.app.core.ui.components.MiseEnPageQcm
import com.ptilou.app.core.ui.components.ecranBas
import com.ptilou.app.core.ui.components.tailleMascotteAdaptee
import com.ptilou.app.core.ui.theme.PtilouGreen
import com.ptilou.app.core.ui.theme.PtilouOrange
import com.ptilou.app.core.ui.theme.PtilouRed

@Composable
fun DecouverteExerciceScreen(
    onRetourAccueil: () -> Unit,
    onRetourArriere: () -> Unit,
    viewModel: DecouverteExerciceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val pieces by viewModel.pieces.collectAsState()

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                BarreSuperieure(onRetourArriere = onRetourArriere, onRetourAccueil = onRetourAccueil, pieces = pieces)
                MiseEnPageQcm(question = {
                    val horloge = uiState.exercice.horloge
                    val ecranBas = ecranBas()
                    // Écran peu haut : l'horloge prend la place de la mascotte.
                    if (horloge == null || !ecranBas) {
                        MascotteFace(humeur = uiState.humeur, taille = if (horloge == null) tailleMascotteAdaptee() else 64.dp)
                    }

                    JaugeSession(bonnesReponses = uiState.bonnesReponsesSession, modifier = Modifier.padding(top = 8.dp))

                    Text(
                        text = uiState.exercice.question,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                    if (horloge != null) {
                        Horloge(horloge.first, horloge.second, taille = if (ecranBas) 150.dp else 220.dp, modifier = Modifier.padding(top = 8.dp))
                    }
                    TextButton(onClick = { viewModel.ecouter() }, modifier = Modifier.padding(bottom = 8.dp)) {
                        Text("🔊 Écouter")
                    }
                }, choix = {
                    uiState.exercice.propositions.forEachIndexed { index, proposition ->
                        val estBonneReponse = index == uiState.exercice.bonneReponseIndex
                        val estSelectionnee = index == uiState.selectionIndex
                        val couleurBouton = when {
                            !uiState.aRepondu -> ButtonDefaults.buttonColors()
                            estBonneReponse -> ButtonDefaults.buttonColors(containerColor = PtilouGreen)
                            estSelectionnee -> ButtonDefaults.buttonColors(containerColor = PtilouRed)
                            else -> ButtonDefaults.buttonColors()
                        }
                        Button(
                            onClick = { viewModel.choisir(index) },
                            enabled = !uiState.aRepondu,
                            colors = couleurBouton,
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .fillMaxWidth(0.85f)
                        ) {
                            Text(proposition, style = MaterialTheme.typography.titleLarge)
                        }
                    }

                    if (uiState.messageReessai != null) {
                        Text(
                            text = uiState.messageReessai!!,
                            color = PtilouOrange,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }

                    if (uiState.aRepondu) {
                        BoutonSuivant(onClick = { viewModel.exerciceSuivant() })
                    }
                })
            }

            ConfettiOverlay(
                declenche = uiState.celebrationDeclenchee,
                onTermine = { viewModel.celebrationTerminee() }
            )
        }
    }
}
