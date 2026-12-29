package com.ptilou.app.core.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp

// Prend le focus dès qu'il apparaît : avec un clavier externe, Entrée enchaîne sur l'exercice
// suivant (sinon le focus tombait sur la flèche Retour, et Entrée quittait l'exercice).
@Composable
fun BoutonSuivant(onClick: () -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Button(onClick = onClick, modifier = Modifier.padding(top = 16.dp).focusRequester(focus)) {
        Text("Exercice suivant")
    }
}
