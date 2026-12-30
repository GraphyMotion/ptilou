package com.ptilou.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import com.ptilou.app.core.ui.theme.PtilouOrange
import com.ptilou.app.core.ui.theme.PtilouYellow

// Pavé de chiffres du calcul : celui du téléphone cachait la moitié de l'écran.
@Composable
fun PaveNumerique(onChiffre: (Char) -> Unit, onEffacer: () -> Unit, onValider: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("123", "456", "789").forEach { rangee ->
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rangee.forEach { Touche("$it", depart = it == '5') { onChiffre(it) } }
            }
        }
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Touche("⌫", fond = PtilouOrange, description = "Effacer", onClick = onEffacer)
            Touche("0") { onChiffre('0') }
            Touche("✓", fond = PtilouYellow, description = "Valider", onClick = onValider)
        }
    }
}

// Même saisie avec un clavier externe. Entrée agit au relâchement : validée à l'appui, le
// relâchement cliquait aussitôt sur « Exercice suivant ». Le code de touche (et non le
// caractère) fait marcher la rangée du haut d'un clavier AZERTY sans Maj.
fun toucheExterne(event: KeyEvent, onChiffre: (Char) -> Unit, onEffacer: () -> Unit, onValider: () -> Unit): Boolean {
    val appui = event.type == KeyEventType.KeyDown
    val chiffre = when (val code = event.key.nativeKeyCode) {
        in 7..16 -> '0' + (code - 7) // KEYCODE_0..9
        in 144..153 -> '0' + (code - 144) // KEYCODE_NUMPAD_0..9
        else -> null
    }
    when {
        chiffre != null -> if (appui) onChiffre(chiffre)
        event.key == Key.Backspace -> if (appui) onEffacer()
        event.key == Key.Enter || event.key == Key.NumPadEnter -> if (!appui) onValider()
        else -> return false
    }
    return true
}
