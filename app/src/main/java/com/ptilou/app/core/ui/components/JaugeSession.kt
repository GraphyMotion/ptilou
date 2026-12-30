package com.ptilou.app.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val EtoilePleine = Color(0xFFF08A24)
private val EtoileVide = Color(0xFF93C4B4)

@Composable
fun JaugeSession(bonnesReponses: Int, modifier: Modifier = Modifier) {
    val etoilesRemplies = if (bonnesReponses == 0) 0 else ((bonnesReponses - 1) % 5) + 1
    Etoiles(etoilesRemplies, 5, modifier)
}

@Composable
fun Etoiles(remplies: Int, total: Int, modifier: Modifier = Modifier, taille: Dp = 28.dp) {
    Row(
        modifier = modifier.semantics { contentDescription = "$remplies étoiles sur $total" },
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(total) { index ->
            Canvas(Modifier.size(taille)) {
                val pointes = List(10) { i ->
                    val angle = PI.toFloat() * i / 5 - PI.toFloat() / 2
                    center + Offset(cos(angle), sin(angle)) * (size.width / 2 * if (i % 2 == 0) 1f else 0.48f)
                }
                drawPath(polygone(pointes), if (index < remplies) EtoilePleine else EtoileVide)
            }
        }
    }
}
