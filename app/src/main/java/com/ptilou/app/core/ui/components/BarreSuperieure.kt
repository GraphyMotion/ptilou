package com.ptilou.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

// Barre du haut partagée par tous les écrans : retour arrière + retour à l'accueil à
// gauche, total de pièces gagnées à droite. Indispensable en plein écran immersif (plus de
// barre système pour revenir) ; gros boutons, faciles à toucher pour un enfant.
@Composable
fun BarreSuperieure(
    onRetourArriere: () -> Unit,
    onRetourAccueil: () -> Unit,
    pieces: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().statusBarsPadding().padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BoutonIcone(Icons.AutoMirrored.Filled.ArrowBack, "Retour", 1, onRetourArriere)
            BoutonIcone(Icons.Default.Home, "Retour à l'accueil", 2, onRetourAccueil)
        }
        Pieces(pieces)
    }
}

@Composable
private fun BoutonIcone(icone: ImageVector, description: String, graine: Int, onClick: () -> Unit) =
    BoutonPapier(onClick, Modifier.size(56.dp), graine = graine, marges = PaddingValues(0.dp)) {
        Icon(icone, contentDescription = description, modifier = Modifier.size(34.dp))
    }

@Composable
fun Pieces(pieces: Int, modifier: Modifier = Modifier) = Text(
    text = "🪙 $pieces",
    style = MaterialTheme.typography.titleLarge,
    modifier = modifier.papier(graine = 4).padding(horizontal = 12.dp, vertical = 6.dp)
)
