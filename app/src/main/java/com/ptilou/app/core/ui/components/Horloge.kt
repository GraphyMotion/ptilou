package com.ptilou.app.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import com.ptilou.app.core.ui.theme.Grandstander
import com.ptilou.app.core.ui.theme.PtilouBlue
import com.ptilou.app.core.ui.theme.PtilouOrange
import com.ptilou.app.core.ui.theme.PtilouTextDark
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Horloge à aiguilles : heures courte et orange, minutes longue et bleue. L'aiguille des
// heures avance avec les minutes, comme sur une vraie horloge.
@Composable
fun Horloge(heure: Int, minute: Int, taille: Dp, modifier: Modifier = Modifier) {
    val mesureur = rememberTextMeasurer()
    Canvas(modifier.size(taille).semantics { contentDescription = "Horloge à aiguilles" }) {
        val rayon = size.minDimension / 2
        fun point(tour: Float, distance: Float): Offset {
            val angle = tour * 2 * PI.toFloat() - PI.toFloat() / 2
            return center + Offset(cos(angle), sin(angle)) * (rayon * distance)
        }

        drawCircle(Color.White)
        drawCircle(PtilouTextDark, radius = rayon * 0.96f, style = Stroke(rayon * 0.06f))
        val style = TextStyle(color = PtilouTextDark, fontFamily = Grandstander, fontWeight = FontWeight.Bold, fontSize = (rayon * 0.2f).toSp())
        for (h in 1..12) {
            val texte = mesureur.measure("$h", style)
            drawText(texte, topLeft = point(h / 12f, 0.76f) - Offset(texte.size.width / 2f, texte.size.height / 2f))
        }
        drawLine(PtilouOrange, center, point((heure + minute / 60f) / 12f, 0.42f), rayon * 0.1f, StrokeCap.Round)
        drawLine(PtilouBlue, center, point(minute / 60f, 0.62f), rayon * 0.06f, StrokeCap.Round)
        drawCircle(PtilouTextDark, radius = rayon * 0.07f)
    }
}
