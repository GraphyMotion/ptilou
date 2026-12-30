package com.ptilou.app.feature.calcul

import com.ptilou.app.core.ui.components.estOk
import com.ptilou.app.core.ui.components.estTele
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
import com.ptilou.app.core.ui.components.Argent
import com.ptilou.app.core.ui.components.BarreSuperieure
import com.ptilou.app.core.ui.components.ConfettiOverlay
import com.ptilou.app.core.ui.components.EnTeteExercice
import com.ptilou.app.core.ui.components.FeuilleExercice
import com.ptilou.app.core.ui.components.FondPapier
import com.ptilou.app.core.ui.components.FormeColline
import com.ptilou.app.core.ui.components.MessageReessai
import com.ptilou.app.core.ui.components.PanneauResultat
import com.ptilou.app.core.ui.components.PaveMonnaie
import com.ptilou.app.core.ui.components.PaveNumerique
import com.ptilou.app.core.ui.components.ecranBas
import com.ptilou.app.core.ui.components.toucheExterne
import com.ptilou.app.core.ui.theme.PtilouColline
import com.ptilou.app.domain.generator.decomposerEuros
import com.ptilou.app.domain.model.CompetenceCalcul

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
    val aTrou = exercice.competence == CompetenceCalcul.ADDITIONS_A_TROU && "= " in exercice.enonce
    val colonnes = if (enPose) {
        maxOf(exercice.operandeA!!, exercice.operandeB!!, exercice.reponseAttendue).toString().length
    } else 0

    // Saisie vidée pour la 2e chance seulement : après la réponse finale, l'enfant compare la sienne.
    val saisieVidee = uiState.tentativesEchouees > 0
    var saisie by remember(exercice, saisieVidee) { mutableStateOf("") }

    // « Pose la somme exacte » : ce que l'enfant a sorti du porte-monnaie.
    var argentPose by remember(exercice, saisieVidee) { mutableStateOf(emptyList<Int>()) }

    // Calcul posé : on écrit de droite à gauche, en commençant par les unités.
    val onChiffre: (Char) -> Unit = {
        if (!exercice.aPayer && saisie.length < (if (enPose) colonnes else 4)) saisie = if (enPose) it + saisie else saisie + it
    }
    val onEffacer: () -> Unit = {
        if (exercice.aPayer) argentPose = argentPose.dropLast(1)
        else saisie = if (enPose) saisie.drop(1) else saisie.dropLast(1)
    }
    val onValider: () -> Unit = {
        (if (exercice.aPayer) argentPose.sum().takeIf { it > 0 } else saisie.toIntOrNull())?.let(viewModel::valider)
    }

    // Focus sur l'écran entier pour recevoir les touches d'un clavier externe.
    // Sur la télé, c'est le pavé qui le prend, et OK appuie sur la touche choisie.
    val tele = estTele()
    val focus = remember { FocusRequester() }
    LaunchedEffect(exercice, uiState.aRepondu) { if (!tele && !uiState.aRepondu) focus.requestFocus() }

    // La feuille suit l'argent posé ou la réponse écrite quand elle dépasse l'écran.
    val defilement = rememberScrollState()
    LaunchedEffect(defilement.maxValue, argentPose, saisie) {
        if (argentPose.isNotEmpty() || (!enPose && saisie.isNotEmpty())) {
            defilement.animateScrollTo(defilement.maxValue)
        }
    }

    val feuille: @Composable (Modifier) -> Unit = { modifier ->
        Column(
            modifier = modifier.verticalScroll(defilement).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EnTeteExercice(uiState.humeur, uiState.bonnesReponsesSession, { viewModel.ecouter() })
            FeuilleExercice {
                if (enPose) {
                    CalculPose(exercice.operandeA!!, exercice.operandeB!!, exercice.operateur!!, colonnes, saisie, !uiState.aRepondu)
                } else if (aTrou) {
                    // La case à remplir est dans l'addition, à la place du « ? ».
                    val (avant, apres) = exercice.enonce.split("?").map { it.trim() }
                    val style = if (ecranBas()) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineLarge
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (avant.isNotEmpty()) Text(avant, style = style)
                        CaseReponse(saisie, !uiState.aRepondu, graine = 1, Modifier.widthIn(min = 88.dp))
                        Text(apres, style = style, softWrap = false)
                    }
                } else {
                    if (!ecranBas()) exercice.domino?.let { Domino(it, Modifier.padding(bottom = 8.dp)) }
                    Text(
                        text = exercice.enonce,
                        textAlign = TextAlign.Center,
                        // Les énoncés de problèmes font plusieurs lignes : police de lecture, plus petite.
                        style = when {
                            exercice.enonce.length > 25 -> MaterialTheme.typography.bodyLarge
                            exercice.enonce.length > 14 -> MaterialTheme.typography.headlineMedium
                            else -> MaterialTheme.typography.headlineLarge
                        }
                    )
                    if (exercice.aPayer) {
                        Argent(argentPose, Modifier.padding(top = 8.dp))
                    } else {
                        // À côté de l'argent plutôt que dessous : sur un petit téléphone elle passait sous le pavé.
                        Argent(exercice.argent, Modifier.padding(top = 8.dp)) {
                            CaseReponse(saisie, !uiState.aRepondu, graine = 1, Modifier.widthIn(min = 120.dp))
                        }
                    }
                }
                MessageReessai(uiState.messageReessai)
            }
        }
    }
    val bas: @Composable (Modifier) -> Unit = { modifier ->
        if (uiState.aRepondu) {
            PanneauResultat(
                if (uiState.dernierResultatCorrect == true) "Bravo, c'est ça !"
                else if (exercice.aPayer) "Pas tout à fait. Tu pouvais poser : ${decomposerEuros(exercice.reponseAttendue).joinToString(" + ")} €."
                else "Pas tout à fait, la réponse était ${exercice.reponseAttendue}.",
                onSuivant = { viewModel.exerciceSuivant() },
                modifier = modifier
            )
        } else if (exercice.aPayer) {
            // Douze au plus : au-delà, la feuille déborde.
            PaveMonnaie({ if (argentPose.size < 12) argentPose = argentPose + it }, onEffacer, onValider, modifier)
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
                .onPreviewKeyEvent { !uiState.aRepondu && !(tele && it.estOk()) && toucheExterne(it, onChiffre, onEffacer, onValider) }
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
