package com.ptilou.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ptilou.app.core.ui.model.CompetenceUi

// Écran générique "menu de compétences" partagé par tous les modules (calcul, lecture, ...).
// [couleur] : celle de la feuille de la matière sur l'arbre de l'accueil.
@Composable
fun MenuCompetencesScreen(
    titre: String,
    couleur: Color,
    competences: List<CompetenceUi>,
    onCompetenceChoisie: (String) -> Unit,
    onRetourAccueil: () -> Unit,
    onRetourArriere: () -> Unit,
    pieces: Int = 0
) {
    FondPapier {
        Column(modifier = Modifier.fillMaxSize()) {
            BarreSuperieure(onRetourArriere = onRetourArriere, onRetourAccueil = onRetourAccueil, pieces = pieces)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Text(titre, style = MaterialTheme.typography.headlineMedium) }
                items(competences, key = { it.code }) { item ->
                    BoutonPapier(
                        onClick = { onCompetenceChoisie(item.code) },
                        couleur = couleur,
                        graine = item.code.hashCode(),
                        marges = PaddingValues(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(text = item.libelle, style = MaterialTheme.typography.titleLarge)
                            if (item.maitrise) Text(text = "⭐ Maîtrisé !", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
