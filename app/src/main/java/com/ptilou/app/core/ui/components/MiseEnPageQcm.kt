package com.ptilou.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp

@Composable
fun ecranBas(): Boolean = LocalConfiguration.current.screenHeightDp < 480

// Question puis choix, l'un sous l'autre. Téléphone couché : question à gauche, choix à
// droite, sinon il fallait défiler pour voir les réponses.
@Composable
fun MiseEnPageQcm(question: @Composable ColumnScope.() -> Unit, choix: @Composable ColumnScope.() -> Unit) {
    if (ecranBas()) {
        Row(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Colonne(Modifier.weight(1f).fillMaxHeight(), question)
            Colonne(Modifier.weight(1f).fillMaxHeight(), choix)
        }
    } else {
        Colonne(Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 8.dp)) {
            question()
            choix()
        }
    }
}

@Composable
private fun Colonne(modifier: Modifier, contenu: @Composable ColumnScope.() -> Unit) = Column(
    modifier = modifier.verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
    content = contenu
)
