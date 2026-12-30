package com.ptilou.app.feature.calcul

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ptilou.app.core.ui.components.papier
import com.ptilou.app.core.ui.theme.PtilouTextDark
import com.ptilou.app.core.ui.theme.PtilouYellow

// Le même nombre de points des deux côtés (10 au plus) : l'enfant voit ce qu'est un double.
@Composable
fun Domino(points: Int, modifier: Modifier = Modifier) {
    Canvas(
        modifier.papier(PtilouYellow, graine = 3).size(220.dp, 64.dp)
            .semantics { contentDescription = "Domino : $points points de chaque côté" }
    ) {
        val pas = size.width / 2 / 6
        drawLine(PtilouTextDark, Offset(size.width / 2, 8.dp.toPx()), Offset(size.width / 2, size.height - 8.dp.toPx()), 3.dp.toPx())
        repeat(2) { cote ->
            repeat(points) { i ->
                val centre = Offset(size.width / 2 * cote + pas * (i % 5 + 1), size.height * (if (points <= 5) 0.5f else if (i < 5) 0.32f else 0.68f))
                drawCircle(PtilouTextDark, 6.dp.toPx(), centre)
            }
        }
    }
}
