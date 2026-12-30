package com.ptilou.app.feature.accueil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.ptilou.app.core.ui.components.cadreFocus
import com.ptilou.app.core.ui.components.flechesSortent
import com.ptilou.app.core.ui.components.focusDepart
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ptilou.app.core.ui.components.BoutonPapier
import com.ptilou.app.core.ui.components.FondPapier
import com.ptilou.app.core.ui.components.HumeurPtilou
import com.ptilou.app.core.ui.components.MascotteFace
import com.ptilou.app.core.ui.components.Pieces
import com.ptilou.app.core.ui.components.Pousse
import com.ptilou.app.core.ui.components.ecranBas
import com.ptilou.app.core.ui.components.fleurir
import com.ptilou.app.core.ui.components.formeFeuille
import com.ptilou.app.core.ui.components.polygone
import com.ptilou.app.core.ui.components.pousseDe
import com.ptilou.app.core.ui.theme.PtilouBlue
import com.ptilou.app.core.ui.theme.PtilouGreen
import com.ptilou.app.core.ui.theme.PtilouRed
import com.ptilou.app.core.ui.theme.PtilouSurface
import com.ptilou.app.core.ui.theme.PtilouTronc
import com.ptilou.app.core.ui.theme.PtilouViolet
import com.ptilou.app.core.ui.theme.PtilouYellow
import com.ptilou.app.domain.ReglesJeu
import com.ptilou.app.domain.model.Accessoire
import com.ptilou.app.domain.model.CompetenceCalcul
import com.ptilou.app.domain.model.CompetenceDecouverte
import com.ptilou.app.domain.model.CompetenceEcriture
import com.ptilou.app.domain.model.CompetenceLecture

private class Matiere(val nom: String, val couleur: Color, val pousses: List<Pousse>, val ouvrir: () -> Unit, val depart: Boolean)

private val HIBOU = 132.dp
private val FEUILLE = 88.dp

@Composable
fun AccueilScreen(
    onOuvrirCalcul: () -> Unit = {},
    onOuvrirLecture: () -> Unit = {},
    onOuvrirEcriture: () -> Unit = {},
    onOuvrirDecouverte: () -> Unit = {},
    onOuvrirProgression: () -> Unit = {},
    onOuvrirGarderobe: () -> Unit = {},
    onOuvrirJeu: () -> Unit = {},
    viewModel: AccueilViewModel = hiltViewModel()
) {
    val accessoireEquipe by viewModel.accessoireEquipe.collectAsState()
    val voixFrancaiseDisponible by viewModel.voixFrancaiseDisponible.collectAsState()
    val pieces by viewModel.pieces.collectAsState()
    val prenom by viewModel.prenom.collectAsState()
    val progressionJeu by viewModel.progressionJeu.collectAsStateWithLifecycle()

    var afficherDialoguePrenom by remember { mutableStateOf(false) }
    var brouillonPrenom by remember { mutableStateOf("") }

    fun validerPrenom() {
        if (brouillonPrenom.isBlank()) return
        viewModel.enregistrerPrenom(brouillonPrenom.trim())
        afficherDialoguePrenom = false
    }

    LaunchedEffect(prenom) {
        if (prenom?.isBlank() == true) afficherDialoguePrenom = true
    }

    val masteries by viewModel.masteries.collectAsStateWithLifecycle()
    fun pousses(codes: List<String>) = codes.map { pousseDe(masteries[it]?.score ?: 0f) }

    // Télé : au retour d'une matière, la sélection revient sur sa feuille.
    var derniere by rememberSaveable { mutableStateOf("Calcul") }

    val matieres = listOf(
        Matiere("Calcul", PtilouRed, pousses(CompetenceCalcul.entries.map { it.code }), { derniere = "Calcul"; onOuvrirCalcul() }, depart = derniere == "Calcul"),
        Matiere("Lecture", PtilouBlue, pousses(CompetenceLecture.entries.map { it.code }), { derniere = "Lecture"; onOuvrirLecture() }, depart = derniere == "Lecture"),
        Matiere("Découverte", PtilouViolet, pousses(CompetenceDecouverte.entries.map { it.code }), { derniere = "Découverte"; onOuvrirDecouverte() }, depart = derniere == "Découverte"),
        Matiere("Écriture", PtilouGreen, pousses(CompetenceEcriture.entries.map { it.code }), { derniere = "Écriture"; onOuvrirEcriture() }, depart = derniere == "Écriture")
    )
    val boutons: @Composable () -> Unit = {
        Boutons(
            texteJeu = progressionJeu.run {
                val manque = ReglesJeu.SEUIL_JEU_QUOTIDIEN - pointsCycleActuel
                when {
                    creditsDisponibles > 0 -> "🎮 Jeux : $creditsDisponibles partie${if (creditsDisponibles > 1) "s" else ""}"
                    manque > 0 -> "🔒 Jeux : encore $manque point${if (manque > 1) "s" else ""}"
                    else -> "🔒 Jeux : essaie une autre matière !"
                }
            },
            jeuDebloque = progressionJeu.creditsDisponibles > 0,
            onOuvrirJeu, onOuvrirProgression, onOuvrirGarderobe,
            onInstallerVoix = if (voixFrancaiseDisponible) null else ({ viewModel.installerVoixFrancaise() })
        )
    }

    FondPapier(soleil = true) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(start = 20.dp, end = 16.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (prenom.isNullOrBlank()) "Salut !" else "Salut $prenom !",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    TextButton(
                        onClick = {
                            brouillonPrenom = prenom.orEmpty()
                            afficherDialoguePrenom = true
                        },
                        modifier = Modifier.cadreFocus(CircleShape).semantics { contentDescription = "Changer le prénom" }
                    ) { Text("✏️") }
                }
                Pieces(pieces)
            }
            if (ecranBas()) {
                ArbreCouche(matieres, accessoireEquipe, boutons)
            } else {
                BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    // L'arbre prend la hauteur que laissent les boutons ; petit écran : on défile.
                    val hauteurArbre = (maxHeight - 146.dp).coerceAtLeast(400.dp)
                    Column(
                        Modifier.widthIn(max = 600.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 16.dp)
                    ) {
                        ArbreDebout(matieres, accessoireEquipe, hauteurArbre)
                        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { boutons() }
                    }
                }
            }
        }
    }

    if (afficherDialoguePrenom) {
        AlertDialog(
            onDismissRequest = {
                if (!prenom.isNullOrBlank()) afficherDialoguePrenom = false
            },
            title = { Text("Comment tu t'appelles ?") },
            text = {
                OutlinedTextField(
                    value = brouillonPrenom,
                    onValueChange = { brouillonPrenom = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { validerPrenom() }),
                    modifier = Modifier.flechesSortent(),
                    label = { Text("Prénom") }
                )
            },
            confirmButton = {
                BoutonPapier(
                    onClick = { validerPrenom() },
                    enabled = brouillonPrenom.isNotBlank()
                ) {
                    Text("Valider")
                }
            }
        )
    }
}

// Ptilou perché en haut du tronc, une feuille par matière, à droite puis à gauche.
@Composable
private fun ArbreDebout(matieres: List<Matiere>, accessoire: Accessoire?, hauteur: Dp) {
    val pas = (hauteur - HIBOU - FEUILLE) / 3
    fun haut(i: Int) = HIBOU - 6.dp + pas * i
    Box(
        Modifier.fillMaxWidth().height(hauteur).drawBehind {
            // Le tronc descend derrière les boutons, jusque dans la colline.
            tronc(size.width / 2, (HIBOU - 14.dp).toPx(), size.height + 400.dp.toPx())
            matieres.indices.forEach { i ->
                val sens = if (i % 2 == 0) 1 else -1
                val y = (haut(i) + FEUILLE * 0.6f).toPx()
                branche(Offset(size.width / 2, y + 26.dp.toPx()), Offset(size.width * (0.5f + sens * 0.1f), y))
            }
        }
    ) {
        MascotteFace(HumeurPtilou.CONTENT, accessoire, Modifier.align(Alignment.TopCenter), HIBOU)
        matieres.forEachIndexed { i, matiere ->
            val aDroite = i % 2 == 0
            Feuille(
                matiere, tigeADroite = !aDroite,
                Modifier
                    .align(if (aDroite) Alignment.TopEnd else Alignment.TopStart)
                    .offset(y = haut(i))
                    .padding(horizontal = 10.dp)
                    .fillMaxWidth(0.44f)
            )
        }
    }
}

// Téléphone couché : le tronc à gauche, deux longues branches portent les feuilles.
@Composable
private fun ArbreCouche(matieres: List<Matiere>, accessoire: Accessoire?, boutons: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxSize().drawBehind {
            val x = size.width * 0.14f
            tronc(x, 96.dp.toPx(), size.height + 40.dp.toPx())
            branche(Offset(x, 104.dp.toPx()), Offset(size.width * 0.66f, 49.dp.toPx()))
            branche(Offset(x, 178.dp.toPx()), Offset(size.width * 0.66f, 129.dp.toPx()))
        }
    ) {
        Box(Modifier.fillMaxWidth(0.28f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
            MascotteFace(HumeurPtilou.CONTENT, accessoire, taille = 112.dp)
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(end = 16.dp, top = 6.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            matieres.chunked(2).forEach { paire ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    paire.forEach { Feuille(it, tigeADroite = false, Modifier.weight(1f).height(72.dp)) }
                }
            }
            boutons()
        }
    }
}

@Composable
private fun Feuille(matiere: Matiere, tigeADroite: Boolean, modifier: Modifier) = BoutonPapier(
    onClick = matiere.ouvrir,
    couleur = matiere.couleur,
    forme = if (tigeADroite) FeuilleGauche else FeuilleDroite,
    marges = PaddingValues(0.dp),
    modifier = modifier
        .height(FEUILLE)
        .focusDepart(matiere.depart)
        .fleurir(if (tigeADroite) FeuilleGauche else FeuilleDroite, matiere.pousses)
        .semantics { stateDescription = "${matiere.pousses.count { it == Pousse.FLEUR }} fleurs sur ${matiere.pousses.size}" }
) {
    Text(matiere.nom, style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
}

private val FeuilleDroite = formeFeuille()
private val FeuilleGauche = formeFeuille(tigeADroite = true)

@Composable
private fun Boutons(
    texteJeu: String,
    jeuDebloque: Boolean,
    onOuvrirJeu: () -> Unit,
    onOuvrirProgression: () -> Unit,
    onOuvrirGarderobe: () -> Unit,
    onInstallerVoix: (() -> Unit)?
) {
    val serre = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
    BoutonPapier(
        onClick = onOuvrirJeu, enabled = jeuDebloque, graine = 1, marges = serre,
        modifier = Modifier.fillMaxWidth()
    ) { Text(texteJeu, textAlign = TextAlign.Center) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Mes progrès" to onOuvrirProgression, "Garde-robe" to onOuvrirGarderobe).forEachIndexed { i, (nom, action) ->
            BoutonPapier(action, Modifier.weight(1f), couleur = PtilouYellow, graine = 2 + i, marges = serre) { Text(nom) }
        }
    }
    if (onInstallerVoix != null) {
        BoutonPapier(onInstallerVoix, Modifier.fillMaxWidth(), couleur = PtilouSurface, graine = 6, marges = serre) {
            Text("🔊 Installer la voix française", textAlign = TextAlign.Center)
        }
    }
}

private fun DrawScope.tronc(x: Float, haut: Float, bas: Float) {
    val l = 17.dp.toPx()
    drawPath(
        polygone(listOf(
            Offset(x - l, haut), Offset(x + l * 0.9f, haut), Offset(x + l * 1.1f, haut + (bas - haut) * 0.5f),
            Offset(x + l * 1.9f, bas), Offset(x - l * 1.7f, bas), Offset(x - l * 0.8f, haut + (bas - haut) * 0.4f)
        )),
        PtilouTronc
    )
}

private fun DrawScope.branche(depart: Offset, arrivee: Offset) {
    val e = 8.dp.toPx()
    drawPath(
        polygone(listOf(depart - Offset(0f, e), arrivee - Offset(0f, e * 0.5f), arrivee + Offset(0f, e * 0.5f), depart + Offset(0f, e))),
        PtilouTronc
    )
}
