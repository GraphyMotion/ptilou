package com.ptilou.app.core.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

// Vrai seulement si le clavier prend vraiment de la place. Avec un clavier externe, Android
// le déclare « visible » pour une simple bande de 24 dp : isImeVisible ferait alors
// disparaître les boutons Retour/Accueil et les pièces pendant tout l'exercice.
@Composable
fun clavierTactileOuvert(): Boolean {
    val densite = LocalDensity.current
    return WindowInsets.ime.getBottom(densite) > with(densite) { 100.dp.toPx() }
}
