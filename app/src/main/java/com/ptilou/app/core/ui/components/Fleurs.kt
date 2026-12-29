package com.ptilou.app.core.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.ptilou.app.core.ui.theme.PtilouSurface
import com.ptilou.app.core.ui.theme.PtilouYellow
import com.ptilou.app.domain.MasteryCalculator
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class Pousse { RIEN, BOUTON, FLEUR }

fun pousseDe(score: Float) = when {
    score >= MasteryCalculator.SEUIL_MAITRISE -> Pousse.FLEUR
    score >= 0.4f -> Pousse.BOUTON
    else -> Pousse.RIEN
}

private val Rose = Color(0xFFF58FA8)
private val VertTendre = Color(0xFF8CC152)

// Une place fixe par compétence, régulièrement espacée sur le bord de la feuille.
fun Modifier.fleurir(forme: Shape, pousses: List<Pousse>) = drawWithContent {
    drawContent()
    val contour = (forme.createOutline(size, layoutDirection, this) as? Outline.Generic)?.path ?: return@drawWithContent
    val mesure = PathMeasure().apply { setPath(contour, false) }
    pousses.forEachIndexed { i, pousse ->
        val ou = mesure.getPosition(mesure.length * (i + 0.5f) / pousses.size)
        when (pousse) {
            Pousse.FLEUR -> fleur(ou)
            Pousse.BOUTON -> {
                drawCircle(VertTendre, 6.dp.toPx(), ou)
                drawCircle(Rose, 3.5.dp.toPx(), ou - Offset(0f, 2.dp.toPx()))
            }
            Pousse.RIEN -> Unit
        }
    }
}

private fun DrawScope.fleur(centre: Offset) {
    repeat(5) {
        val angle = 2 * PI.toFloat() * it / 5 - PI.toFloat() / 2
        val petale = centre + Offset(cos(angle), sin(angle)) * 6.dp.toPx()
        drawCircle(PtilouSurface, 6.2.dp.toPx(), petale)
        drawCircle(Rose, 5.dp.toPx(), petale)
    }
    drawCircle(PtilouYellow, 4.5.dp.toPx(), centre)
}
