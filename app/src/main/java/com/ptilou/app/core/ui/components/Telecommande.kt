package com.ptilou.app.core.ui.components

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.ptilou.app.core.ui.theme.PtilouSurface
import com.ptilou.app.core.ui.theme.PtilouTextDark

// Télé : pas d'écran tactile, tout se fait avec les flèches et OK.
@Composable
fun estTele(): Boolean {
    val context = LocalContext.current
    return remember {
        (context.getSystemService(Context.UI_MODE_SERVICE) as UiModeManager).currentModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    }
}

// OK de la télécommande, ou Entrée d'un clavier.
fun KeyEvent.estOk() = key == Key.DirectionCenter || key == Key.Enter || key == Key.NumPadEnter

// Gros contour sur l'élément choisi avec les flèches ; jamais visible quand on touche l'écran.
@Composable
fun Modifier.cadreFocus(forme: Shape): Modifier {
    var choisi by remember { mutableStateOf(false) }
    val visible = choisi && LocalInputModeManager.current.inputMode == InputMode.Keyboard
    return this
        .onFocusChanged { choisi = it.isFocused }
        .zIndex(if (visible) 1f else 0f)
        .graphicsLayer { if (visible) { scaleX = 1.02f; scaleY = 1.02f } }
        .drawWithContent {
            drawContent()
            if (visible) {
                val contour = forme.createOutline(size, layoutDirection, this)
                drawOutline(contour, PtilouTextDark, style = Stroke(10.dp.toPx()))
                drawOutline(contour, PtilouSurface, style = Stroke(4.dp.toPx()))
            }
        }
}

// Sur la télé, place la sélection ici à l'arrivée sur l'écran (puis à chaque nouvelle [cle]) :
// sans ça elle partait sur la flèche Retour.
@Composable
fun Modifier.focusDepart(actif: Boolean = true, cle: Any? = Unit): Modifier {
    if (!estTele() || !actif) return this
    val focus = remember { FocusRequester() }
    LaunchedEffect(cle) { runCatching { focus.requestFocus() } }
    return focusRequester(focus)
}

// Une ligne de texte n'est pas cliquable : la rendre sélectionnable fait défiler la liste aux flèches.
@Composable
fun Modifier.ligneTele(forme: Shape): Modifier = if (estTele()) cadreFocus(forme).focusable() else this

// Un champ d'une ligne retenait ▲ et ▼ : impossible d'atteindre les boutons en dessous.
@Composable
fun Modifier.flechesSortent(): Modifier {
    val focus = LocalFocusManager.current
    return onPreviewKeyEvent { event ->
        val sens = when (event.key) {
            Key.DirectionDown -> FocusDirection.Next
            Key.DirectionUp -> FocusDirection.Previous
            else -> return@onPreviewKeyEvent false
        }
        if (event.type == KeyEventType.KeyDown) focus.moveFocus(sens)
        true
    }
}
