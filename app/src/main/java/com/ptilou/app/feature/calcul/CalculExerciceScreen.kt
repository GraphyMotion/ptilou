package com.ptilou.app.feature.calcul

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ptilou.app.core.ui.components.BarreSuperieure
import com.ptilou.app.core.ui.components.ConfettiOverlay
import com.ptilou.app.core.ui.components.EnTeteExercice
import com.ptilou.app.core.ui.components.FeuilleExercice
import com.ptilou.app.core.ui.components.FondPapier
import com.ptilou.app.core.ui.components.FormeColline
import com.ptilou.app.core.ui.components.MessageReessai
import com.ptilou.app.core.ui.components.PanneauResultat
import com.ptilou.app.core.ui.components.PaveNumerique
import com.ptilou.app.core.ui.components.ecranBas
import com.ptilou.app.core.ui.components.toucheExterne
import com.ptilou.app.core.ui.theme.PtilouColline

@Composable
fun CalculExerciceScreen(
    onRetourAccueil: () -> Unit,
    onRetourArriere: () -> Unit,
    viewModel: CalculExerciceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val pieces by viewModel.pieces.collectAsState()
    val exercice = uiState.exercice
    val enPose = exercice.operandeA != null && exercice.operandeB != null && exercice.operateur != null
    val colonnes = if (enPose) {
        maxOf(exercice.operandeA!!, exercice.operandeB!!, exercice.reponseAttendue).toString().length
    } else 0

    // Saisie vidée pour la 2e chance seulement : après la réponse finale, l'enfant compare la sienne.
    val saisieVidee = uiState.tentativesEchouees > 0
    var saisie by remember(exercice, saisieVidee) { mutableStateOf("") }

    // Calcul posé : on écrit de droite à gauche, en commençant par les unités.
    val onChiffre: (Char) -> Unit = {
        if (saisie.length < (if (enPose) colonnes else 4)) saisie = if (enPose) it + saisie else saisie + it
    }
    val onEffacer = { saisie = if (enPose) saisie.drop(1) else saisie.dropLast(1) }
    val onValider: () -> Unit = { saisie.toIntOrNull()?.let(viewModel::valider) }

    // Focus sur l'écran entier pour recevoir les touches d'un clavier externe.
    val focus = remember { FocusRequester() }
    LaunchedEffect(exercice, uiState.aRepondu) { if (!uiState.aRepondu) focus.requestFocus() }

    val feuille: @Composable (Modifier) -> Unit = { modifier ->
        Column(
            modifier = modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EnTeteExercice(uiState.humeur, uiState.bonnesReponsesSession, { viewModel.ecouter() })
            FeuilleExercice {
                if (enPose) {
                    CalculPose(exercice.operandeA!!, exercice.operandeB!!, exercice.operateur!!, colonnes, saisie, !uiState.aRepondu)
                } else {
                    Text(
                        text = exercice.enonce,
                        textAlign = TextAlign.Center,
                        // Les énoncés de problèmes font plusieurs lignes : police de lecture, plus petite.
                        style = if (exercice.enonce.length > 25) MaterialTheme.typography.bodyLarge
                        else MaterialTheme.typography.headlineLarge
                    )
                    CaseReponse(saisie, !uiState.aRepondu, graine = 1, Modifier.padding(top = 8.dp).widthIn(min = 120.dp))
                }
                MessageReessai(uiState.messageReessai)
            }
        }
    }
    val bas: @Composable (Modifier) -> Unit = { modifier ->
        if (uiState.aRepondu) {
            PanneauResultat(
                if (uiState.dernierResultatCorrect == true) "Bravo, c'est ça !"
                else "Pas tout à fait, la réponse était ${exercice.reponseAttendue}.",
                onSuivant = { viewModel.exerciceSuivant() },
                modifier = modifier
            )
        } else {
            PaveNumerique(onChiffre, onEffacer, onValider, modifier)
        }
    }

    // Petit téléphone : touches moins hautes, sinon les cases réponse passent dessous.
    val hauteurPave = if (LocalConfiguration.current.screenHeightDp < 720) 200.dp else 272.dp

    FondPapier(colline = false) {
        Box(
            Modifier
                .fillMaxSize()
                .focusRequester(focus)
                .onPreviewKeyEvent { !uiState.aRepondu && toucheExterne(it, onChiffre, onEffacer, onValider) }
                .focusable()
        ) {
            if (ecranBas()) {
                Row(Modifier.fillMaxSize()) {
                    Column(Modifier.weight(1.2f)) {
                        BarreSuperieure(onRetourArriere = onRetourArriere, onRetourAccueil = onRetourAccueil, pieces = pieces)
                        feuille(Modifier.weight(1f).fillMaxWidth())
                    }
                    Box(Modifier.weight(1f).background(PtilouColline).padding(12.dp)) { bas(Modifier.fillMaxSize()) }
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    BarreSuperieure(onRetourArriere = onRetourArriere, onRetourAccueil = onRetourAccueil, pieces = pieces)
                    feuille(Modifier.weight(1f).fillMaxWidth())
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .background(PtilouColline, FormeColline)
                            .padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 16.dp),
                        contentAlignment = Alignment.Center
                    ) { bas(Modifier.widthIn(max = 480.dp).fillMaxWidth().height(hauteurPave)) }
                }
            }
        }
        ConfettiOverlay(declenche = uiState.celebrationDeclenchee, onTermine = { viewModel.celebrationTerminee() })
    }
}
