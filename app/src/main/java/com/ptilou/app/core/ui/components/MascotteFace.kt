package com.ptilou.app.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ptilou.app.core.ui.theme.PtilouOrange
import com.ptilou.app.core.ui.theme.PtilouSurface
import com.ptilou.app.core.ui.theme.PtilouTextDark
import com.ptilou.app.core.ui.theme.PtilouYellow
import com.ptilou.app.domain.model.Accessoire
import com.ptilou.app.domain.model.PositionAccessoire

enum class HumeurPtilou { NEUTRE, CONTENT, REFLECHIT, DORT }

// Sur téléphone (surtout en paysage), la mascotte en taille normale pousse l'exercice hors
// de l'écran : on la réduit quand la hauteur disponible est faible.
@Composable
fun tailleMascotteAdaptee(): Dp =
    if (LocalConfiguration.current.screenHeightDp < 600) 80.dp else 140.dp

private val Aile = Color(0xFFC8571B)
private val Ventre = Color(0xFFFFD9A8)

private fun forme(vararg xy: Float) = polygone(List(xy.size / 2) { Offset(xy[it * 2], xy[it * 2 + 1]) })

private val corps = forme(
    -46f, -52f, -22f, -38f, 0f, -43f, 23f, -38f, 47f, -53f, 51f, 7f, 36f, 45f, 1f, 60f, -35f, 46f, -51f, 9f
)
private val ventre = forme(-26f, 26f, 0f, 14f, 27f, 27f, 18f, 48f, 0f, 55f, -18f, 48f)
private val aileGauche = forme(-49f, -4f, -61f, 32f, -34f, 40f)
private val aileDroite = forme(50f, -4f, 61f, 32f, 34f, 40f)
private val aileGaucheLevee = forme(-48f, 24f, -62f, -20f, -44f, -8f)
private val aileDroiteLevee = forme(49f, 24f, 62f, -20f, 45f, -8f)
private val bec = forme(-8f, 5f, 8f, 5f, 0f, 21f)

// Ptilou le hibou, en papier découpé, dans un repère de 124 unités centré sur lui.
private fun DrawScope.dessinerHibou(humeur: HumeurPtilou) {
    val content = humeur == HumeurPtilou.CONTENT
    drawPath(corps, PtilouOrange)
    drawPath(ventre, Ventre)
    drawPath(if (content) aileGaucheLevee else aileGauche, Aile)
    drawPath(if (content) aileDroiteLevee else aileDroite, Aile)
    for (x in listOf(-18f, 18f)) {
        val oeil = Offset(x, -10f)
        if (humeur == HumeurPtilou.DORT) {
            drawPath(
                Path().apply { moveTo(x - 13f, -10f); quadraticTo(x, 3f, x + 13f, -10f) },
                PtilouTextDark, style = Stroke(4f, cap = StrokeCap.Round)
            )
            continue
        }
        drawCircle(PtilouSurface, 18f, oeil)
        // Content : grands yeux brillants. Réfléchit : regard en haut, vers la question.
        val pupille = oeil + if (humeur == HumeurPtilou.REFLECHIT) Offset(6f, -6f) else Offset(-x * 0.1f, 2f)
        drawCircle(PtilouTextDark, if (content) 11f else 8f, pupille)
        drawCircle(PtilouSurface, if (content) 4f else 2.5f, pupille + Offset(3f, -4f))
    }
    drawPath(bec, PtilouYellow)
}

@Composable
fun MascotteFace(
    humeur: HumeurPtilou = HumeurPtilou.NEUTRE,
    accessoire: Accessoire? = null,
    modifier: Modifier = Modifier,
    taille: Dp = 140.dp
) {
    // Les positions des accessoires sont réglées pour 140 dp : on les met à l'échelle.
    val f = taille.value / 140f
    Box(modifier = modifier.size(taille), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(taille)) {
            withTransform({
                translate(center.x, center.y)
                scale(size.minDimension / 124f, size.minDimension / 124f, Offset.Zero)
            }) { dessinerHibou(humeur) }
        }

        if (accessoire != null) {
            // Tête (entre les aigrettes), visage (couvre les deux yeux), cou (sous le bec),
            // ou objet tenu au bout de l'aile droite.
            val (decalageX, decalageY, taillePolice) = when (accessoire.position) {
                PositionAccessoire.TETE -> Triple(0.dp, (-58).dp, 40.sp)
                PositionAccessoire.VISAGE -> Triple(0.dp, (-11).dp, 88.sp)
                PositionAccessoire.COU -> Triple(0.dp, 34.dp, 36.sp)
                PositionAccessoire.OBJET -> Triple(66.dp, 18.dp, 36.sp)
            }
            Text(
                text = accessoire.emoji,
                fontSize = taillePolice * f,
                lineHeight = taillePolice * f,
                modifier = Modifier.offset(x = decalageX * f, y = decalageY * f)
            )
        }
    }
}
