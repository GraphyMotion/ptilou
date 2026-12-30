package com.ptilou.app.feature.ecriture

import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.focus.focusProperties
import com.ptilou.app.core.ui.components.ecranBas
import com.ptilou.app.core.ui.components.estTele
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ptilou.app.core.ui.components.BarreSuperieure
import com.ptilou.app.core.ui.components.BoutonPapier
import com.ptilou.app.core.ui.components.FondPapier
import com.ptilou.app.core.ui.components.ConfettiOverlay
import com.ptilou.app.core.ui.components.EnTeteExercice
import com.ptilou.app.core.ui.components.FeuilleExercice
import com.ptilou.app.core.ui.components.FormeColline
import com.ptilou.app.core.ui.components.MessageReessai
import com.ptilou.app.core.ui.components.PanneauResultat
import com.ptilou.app.core.ui.theme.PtilouColline
import com.ptilou.app.core.ui.theme.PtilouTextDark
import com.ptilou.app.core.ui.theme.PtilouYellow

@Composable
fun EcritureExerciceScreen(
    onRetourAccueil: () -> Unit,
    onRetourArriere: () -> Unit,
    viewModel: EcritureExerciceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val pieces by viewModel.pieces.collectAsState()
    // Saisie vidée pour la 2e chance seulement : après la réponse finale, l'enfant compare la sienne.
    val saisieVidee = uiState.tentativesEchouees > 0
    var saisie by remember(uiState.exercice, saisieVidee) { mutableStateOf(TextFieldValue()) }
    val focusRequester = remember { FocusRequester() }

    fun validerSaisie() {
        viewModel.valider(saisie.text)
    }

    // Curseur toujours en fin de mot : les touches de Ptilou écrivent et effacent à la fin.
    fun ecrire(texte: String) {
        saisie = TextFieldValue(texte, TextRange(texte.length))
    }

    val hauteurEcran = LocalConfiguration.current.screenHeightDp
    val avecClavier = !uiState.aRepondu
    // Télé : le champ retenait les flèches ; la sélection se déplace sur les touches de Ptilou.
    val tele = estTele()
    val couche = ecranBas()

    LaunchedEffect(uiState.exercice, uiState.tentativesEchouees, hauteurEcran) {
        if (!tele) focusRequester.requestFocus()
    }

    val champ: @Composable () -> Unit = {
        SansClavierSysteme {
            OutlinedTextField(
                value = saisie,
                onValueChange = { saisie = it },
                enabled = !uiState.aRepondu,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 28.sp, lineHeight = 36.sp, textAlign = TextAlign.Center),
                // Après la réponse, son mot reste bien lisible pour comparer.
                colors = OutlinedTextFieldDefaults.colors(disabledTextColor = PtilouTextDark, disabledBorderColor = PtilouTextDark),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    capitalization = KeyboardCapitalization.None,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { validerSaisie() }),
                modifier = Modifier
                    .width(260.dp)
                    .focusProperties { canFocus = !tele }
                    .focusRequester(focusRequester)
                    .onPreviewKeyEvent { event ->
                        val entree = event.key == Key.Enter || event.key == Key.NumPadEnter
                        if (entree && event.type == KeyEventType.KeyUp) validerSaisie()
                        entree
                    }
            )
        }
    }

    FondPapier(colline = false) {
        Box(
            Modifier.fillMaxSize().onPreviewKeyEvent { event ->
                // Clavier branché sur la télé : le champ n'a pas le focus, on écrit pour lui.
                val lettre = event.utf16CodePoint.toChar()
                if (!tele || uiState.aRepondu || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when {
                    lettre.isLetter() || lettre == '\'' -> ecrire(saisie.text + lettre)
                    event.key == Key.Backspace -> ecrire(saisie.text.dropLast(1))
                    else -> return@onPreviewKeyEvent false
                }
                true
            }
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Le clavier prend 220 dp : on retire le décoratif selon la hauteur qui reste.
                if (!avecClavier || hauteurEcran >= 480) {
                    BarreSuperieure(onRetourArriere = onRetourArriere, onRetourAccueil = onRetourAccueil, pieces = pieces)
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (avecClavier && couche) {
                        // Téléphone couché : le clavier ne laisse la place que pour l'essentiel.
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            BoutonPapier(onClick = { viewModel.ecouter() }, couleur = PtilouYellow) { Text("🔊 Écouter") }
                            champ()
                        }
                        MessageReessai(uiState.messageReessai)
                    } else {
                        EnTeteExercice(uiState.humeur, uiState.bonnesReponsesSession, { viewModel.ecouter() })
                        FeuilleExercice {
                            if (hauteurEcran >= 700) {
                                Text(
                                    text = "Écoute bien le mot et écris-le.",
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }

                            champ()

                            MessageReessai(uiState.messageReessai)
                        }
                    }
                }
                if (avecClavier) {
                    ClavierDictee(
                        onLettre = { ecrire(saisie.text + it) },
                        onEffacer = { ecrire(saisie.text.dropLast(1)) },
                        onValider = { validerSaisie() }
                    )
                } else {
                    PanneauResultat(
                        if (uiState.dernierResultatCorrect == true) "Bravo, c'est ça !"
                        else "Pas tout à fait, le mot était : ${uiState.exercice.motAEcrire}",
                        onSuivant = { viewModel.exerciceSuivant() },
                        modifier = Modifier.fillMaxWidth().background(PtilouColline, FormeColline).padding(top = 28.dp, start = 16.dp, end = 16.dp, bottom = 24.dp)
                    )
                }
            }

            ConfettiOverlay(
                declenche = uiState.celebrationDeclenchee,
                onTermine = { viewModel.celebrationTerminee() }
            )
        }
    }
}
