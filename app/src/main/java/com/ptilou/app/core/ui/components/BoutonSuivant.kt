package com.ptilou.app.core.ui.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp

// Prend le focus dès qu'il apparaît : avec un clavier externe, Entrée enchaîne sur l'exercice
// suivant (sinon le focus tombait sur la flèche Retour, et Entrée quittait l'exercice). C'est
// la boîte qui prend le focus : un bouton le refuse quand on vient de toucher l'écran.
@Composable
fun BoutonSuivant(onClick: () -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Box(
        Modifier
            .padding(top = 16.dp)
            .focusRequester(focus)
            .onPreviewKeyEvent { event ->
                val entree = event.key == Key.Enter || event.key == Key.NumPadEnter
                if (entree && event.type == KeyEventType.KeyUp) onClick()
                entree
            }
            .focusable()
    ) {
        BoutonPapier(onClick) { Text("Exercice suivant") }
    }
}
