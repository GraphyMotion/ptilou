package com.ptilou.app.feature.calcul

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ptilou.app.core.ui.components.BarreSuperieure
import com.ptilou.app.core.ui.components.BoutonSuivant
import com.ptilou.app.core.ui.components.ConfettiOverlay
import com.ptilou.app.core.ui.components.JaugeSession
import com.ptilou.app.core.ui.components.MascotteFace
import com.ptilou.app.core.ui.components.clavierTactileOuvert
import com.ptilou.app.core.ui.components.tailleMascotteAdaptee
import com.ptilou.app.core.ui.theme.PtilouGreen
import com.ptilou.app.core.ui.theme.PtilouOrange
import com.ptilou.app.core.ui.theme.PtilouRed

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

    // Saisie vidée pour la 2e chance seulement : après la réponse finale, l'enfant compare la sienne.
    val saisieVidee = uiState.tentativesEchouees > 0
    var saisie by remember(exercice, saisieVidee) { mutableStateOf("") }
    val colonnesPose = remember(exercice) {
        if (enPose) {
            maxOf(exercice.operandeA!!.toString().length, exercice.operandeB!!.toString().length, exercice.reponseAttendue.toString().length)
        } else 0
    }
    var chiffresSaisis by remember(exercice, saisieVidee) { mutableStateOf(List(colonnesPose) { "" }) }
    val focusRequester = remember { FocusRequester() }

    fun validerSaisie() {
        if (enPose) {
            lireReponsePosee(chiffresSaisis)?.let(viewModel::valider)
        } else {
            saisie.toIntOrNull()?.let(viewModel::valider)
        }
    }

    val clavier = LocalSoftwareKeyboardController.current
    val clavierOuvert = clavierTactileOuvert()

    LaunchedEffect(exercice, uiState.tentativesEchouees) {
        if (!enPose) {
            focusRequester.requestFocus()
            clavier?.show()
        }
    }

    // Réponse définitive : on ferme le clavier pour que le résultat et les points se voient
    // sans défiler (sur téléphone le clavier occupe la moitié de l'écran).
    LaunchedEffect(uiState.aRepondu) {
        if (uiState.aRepondu) clavier?.hide()
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize().imePadding()) {
                // Clavier ouvert sur téléphone : il reste trop peu de hauteur, on masque tout
                // ce qui est décoratif pour garder le calcul et la saisie visibles.
                if (!clavierOuvert) {
                    BarreSuperieure(onRetourArriere = onRetourArriere, onRetourAccueil = onRetourAccueil, pieces = pieces)
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 32.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!clavierOuvert) {
                        MascotteFace(humeur = uiState.humeur, taille = tailleMascotteAdaptee())
                        JaugeSession(bonnesReponses = uiState.bonnesReponsesSession, modifier = Modifier.padding(top = 8.dp))
                    }

                    if (!enPose) {
                        Text(
                            text = exercice.enonce,
                            textAlign = TextAlign.Center,
                            // Les énoncés de problèmes font plusieurs lignes : police plus petite.
                            style = if (exercice.enonce.length > 25) MaterialTheme.typography.titleLarge
                            else MaterialTheme.typography.headlineLarge,
                            modifier = Modifier.padding(top = if (clavierOuvert) 0.dp else 16.dp)
                        )
                    }

                    if (!clavierOuvert) {
                        TextButton(onClick = { viewModel.ecouter() }) {
                            Text("🔊 Écouter")
                        }
                    }

                    if (enPose) {
                        CalculPose(
                            operandeA = exercice.operandeA!!,
                            operandeB = exercice.operandeB!!,
                            operateur = exercice.operateur!!,
                            reponseAttendue = exercice.reponseAttendue,
                            chiffresSaisis = chiffresSaisis,
                            onChiffreChange = { index, valeur ->
                                chiffresSaisis = chiffresSaisis.toMutableList().also { it[index] = valeur }
                            },
                            onValider = { validerSaisie() },
                            enabled = !uiState.aRepondu
                        )
                    } else {
                        OutlinedTextField(
                            value = saisie,
                            onValueChange = { saisie = it.filter(Char::isDigit) },
                            enabled = !uiState.aRepondu,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { validerSaisie() }),
                            modifier = Modifier
                                .padding(top = 24.dp)
                                .width(160.dp)
                                .focusRequester(focusRequester)
                                .onPreviewKeyEvent { event ->
                                    // Prise en charge d'un clavier externe (Bluetooth/USB) : la touche
                                    // Entrée du pavé numérique ne déclenche pas toujours l'action IME.
                                    val entree = event.key == Key.Enter || event.key == Key.NumPadEnter
                                    if (entree && event.type == KeyEventType.KeyUp) validerSaisie()
                                    entree
                                }
                        )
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
                        val correct = uiState.dernierResultatCorrect == true
                        Text(
                            text = if (correct) "Bravo, c'est ça !" else "Pas tout à fait, la réponse était ${uiState.exercice.reponseAttendue}.",
                            textAlign = TextAlign.Center,
                            color = if (correct) PtilouGreen else PtilouRed,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                        BoutonSuivant(onClick = { viewModel.exerciceSuivant() })
                    } else {
                        val peutValider = if (enPose) lireReponsePosee(chiffresSaisis) != null else saisie.isNotBlank()
                        Button(
                            onClick = { validerSaisie() },
                            enabled = peutValider,
                            modifier = Modifier.padding(top = 16.dp)
                        ) {
                            Text("Valider")
                        }
                    }
                }
            }

            ConfettiOverlay(
                declenche = uiState.celebrationDeclenchee,
                onTermine = { viewModel.celebrationTerminee() }
            )
        }
    }
}
