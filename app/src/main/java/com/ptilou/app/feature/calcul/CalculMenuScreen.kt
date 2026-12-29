package com.ptilou.app.feature.calcul

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.ptilou.app.core.ui.components.MenuCompetencesScreen
import com.ptilou.app.core.ui.theme.PtilouRed

@Composable
fun CalculMenuScreen(
    onCompetenceChoisie: (String) -> Unit,
    onRetourAccueil: () -> Unit,
    onRetourArriere: () -> Unit,
    viewModel: CalculMenuViewModel = hiltViewModel()
) {
    val competences by viewModel.competences.collectAsState()
    val pieces by viewModel.pieces.collectAsState()
    MenuCompetencesScreen(
        titre = "Calcul",
        couleur = PtilouRed,
        competences = competences,
        onCompetenceChoisie = onCompetenceChoisie,
        onRetourAccueil = onRetourAccueil,
        onRetourArriere = onRetourArriere,
        pieces = pieces
    )
}
