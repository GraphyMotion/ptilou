package com.ptilou.app.feature.garderobe

import com.ptilou.app.core.ui.components.FormePapier
import com.ptilou.app.core.ui.components.cadreFocus
import com.ptilou.app.core.ui.components.focusDepart
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ptilou.app.core.ui.components.BarreSuperieure
import com.ptilou.app.core.ui.components.BoutonPapier
import com.ptilou.app.core.ui.components.FondPapier
import com.ptilou.app.core.ui.components.HumeurPtilou
import com.ptilou.app.core.ui.components.MascotteFace
import com.ptilou.app.core.ui.components.tailleMascotteAdaptee
import com.ptilou.app.core.ui.theme.PtilouGreen
import com.ptilou.app.core.ui.theme.PtilouSurface
import com.ptilou.app.data.repository.EtatAccessoire
import com.ptilou.app.domain.model.Accessoire

@Composable
fun GarderobeScreen(
    onRetourAccueil: () -> Unit,
    onRetourArriere: () -> Unit,
    viewModel: GarderobeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val accessoireEquipe = uiState.accessoires.firstOrNull { it.equipe }?.accessoire
    var aAcheter by remember { mutableStateOf<Accessoire?>(null) }

    // Un simple appui dépensait les pièces, et rien ne se passait quand il en manquait.
    aAcheter?.let { accessoire ->
        val manque = accessoire.cout - uiState.pieces
        AlertDialog(
            onDismissRequest = { aAcheter = null },
            title = { Text("${accessoire.emoji} ${accessoire.libelle}") },
            text = {
                Text(
                    if (manque > 0) "Il te manque encore $manque 🪙. Continue tes exercices !"
                    else "Tu veux dépenser ${accessoire.cout} 🪙 ?",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                BoutonPapier(modifier = Modifier.focusDepart(), onClick = {
                    if (manque <= 0) viewModel.acheter(accessoire)
                    aAcheter = null
                }) { Text(if (manque > 0) "D'accord" else "Oui, j'achète !") }
            },
            dismissButton = {
                if (manque <= 0) TextButton(onClick = { aAcheter = null }, modifier = Modifier.cadreFocus(FormePapier())) { Text("Non") }
            }
        )
    }

    FondPapier {
        Column(modifier = Modifier.fillMaxSize()) {
            BarreSuperieure(onRetourArriere = onRetourArriere, onRetourAccueil = onRetourAccueil, pieces = uiState.pieces)

            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MascotteFace(humeur = HumeurPtilou.CONTENT, accessoire = accessoireEquipe, taille = tailleMascotteAdaptee())
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.accessoires, key = { it.accessoire.id }) { etat ->
                    CarteAccessoire(etat, Modifier.focusDepart(etat.accessoire == uiState.accessoires.first().accessoire), onClick = {
                        if (etat.possede) viewModel.basculerEquipement(etat) else aAcheter = etat.accessoire
                    })
                }
            }
        }
    }
}

@Composable
private fun CarteAccessoire(etat: EtatAccessoire, modifier: Modifier, onClick: () -> Unit) {
    BoutonPapier(
        onClick = onClick,
        couleur = if (etat.equipe) PtilouGreen else PtilouSurface,
        graine = etat.accessoire.ordinal,
        modifier = modifier.fillMaxWidth()
    ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(etat.accessoire.emoji, fontSize = 32.sp)
                Text(
                    text = etat.accessoire.libelle,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
            Text(
                text = when {
                    etat.equipe -> "Retirer"
                    etat.possede -> "Équiper"
                    else -> "${etat.accessoire.cout} 🪙"
                },
                style = MaterialTheme.typography.labelLarge
            )
    }
}
