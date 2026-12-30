package com.ptilou.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ptilou.app.core.ui.theme.PtilouBackground
import com.ptilou.app.core.ui.theme.PtilouColline
import com.ptilou.app.core.ui.theme.PtilouRed
import com.ptilou.app.core.ui.theme.PtilouSurface
import com.ptilou.app.core.ui.theme.PtilouTextDark
import com.ptilou.app.core.ui.theme.PtilouYellow
import kotlin.random.Random

// Rectangle coupé aux ciseaux : chaque coin rentre d'un écart différent. Même graine, même découpe.
data class FormePapier(private val graine: Int = 0) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val hasard = Random(graine * 31 + 7)
        val max = with(density) { 6.dp.toPx() }.coerceAtMost(size.minDimension * 0.08f)
        fun ecart() = hasard.nextFloat() * max
        return Outline.Generic(polygone(listOf(
            Offset(ecart(), ecart()), Offset(size.width - ecart(), ecart()),
            Offset(size.width - ecart(), size.height - ecart()), Offset(ecart(), size.height - ecart())
        )))
    }
}

// Feuille d'arbre, la tige à gauche (ou à droite pour les branches de gauche).
fun formeFeuille(tigeADroite: Boolean = false) = GenericShape { t, _ ->
    fun x(v: Float) = (if (tigeADroite) 1 - v else v) * t.width
    fun y(v: Float) = v * t.height
    moveTo(x(0f), y(0.6f))
    quadraticTo(x(0.16f), y(-0.1f), x(0.74f), y(0.06f))
    quadraticTo(x(1.02f), y(0.2f), x(1f), y(0.5f))
    quadraticTo(x(0.75f), y(1.12f), x(0.27f), y(0.95f))
    quadraticTo(x(0.05f), y(0.85f), x(0f), y(0.6f))
    close()
}

// Bord supérieur irrégulier, comme une bande de papier déchirée.
val FormeColline = GenericShape { t, _ ->
    val h = minOf(t.height * 0.1f, 60f)
    moveTo(0f, h)
    lineTo(t.width * 0.28f, h * 0.2f)
    lineTo(t.width * 0.62f, h)
    lineTo(t.width * 0.88f, 0f)
    lineTo(t.width, h * 0.6f)
    lineTo(t.width, t.height)
    lineTo(0f, t.height)
    close()
}

fun polygone(points: List<Offset>) = Path().apply {
    points.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
    close()
}

fun Modifier.papier(couleur: Color = PtilouSurface, graine: Int = 0) = background(couleur, FormePapier(graine))

// Bouton pas encore disponible : papier plus terne que la feuille.
private val EtatInactif = Color(0xFFE6E1D3)

private fun encreSur(fond: Color) = if (fond.luminance() > 0.35f) PtilouTextDark else PtilouSurface

// Décor commun : ciel, colline, et le soleil sur l'accueil. Le décor passe sous la caméra,
// pas le contenu. Surface : bloque aussi les touches vers l'écran du dessous.
@Composable
fun FondPapier(colline: Boolean = true, soleil: Boolean = false, contenu: @Composable BoxScope.() -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = PtilouBackground, contentColor = PtilouTextDark) {
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    if (soleil) dessinerSoleil()
                    if (colline) dessinerColline()
                }
                .displayCutoutPadding(),
            content = contenu
        )
    }
}

private fun DrawScope.dessinerSoleil() {
    val h = 110.dp.toPx()
    val w = size.width
    drawPath(
        polygone(listOf(
            Offset.Zero, Offset(w, 0f), Offset(w, h * 0.9f), Offset(w * 0.83f, h * 1.05f), Offset(w * 0.64f, h * 0.93f),
            Offset(w * 0.4f, h * 1.1f), Offset(w * 0.22f, h * 0.96f), Offset(0f, h * 1.08f)
        )),
        PtilouYellow
    )
}

private fun DrawScope.dessinerColline() {
    val haut = size.height * 0.85f
    val d = 18.dp.toPx()
    drawPath(
        polygone(listOf(
            Offset(0f, haut), Offset(size.width * 0.22f, haut - d), Offset(size.width * 0.51f, haut - d * 0.2f),
            Offset(size.width * 0.78f, haut - d * 1.1f), Offset(size.width, haut - d * 0.3f),
            Offset(size.width, size.height), Offset(0f, size.height)
        )),
        PtilouColline
    )
}

@Composable
fun BoutonPapier(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    couleur: Color = PtilouRed,
    couleurInactif: Color = EtatInactif,
    graine: Int = 0,
    forme: Shape = FormePapier(graine),
    marges: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
    contenu: @Composable RowScope.() -> Unit
) = Button(
    onClick = onClick,
    enabled = enabled,
    shape = forme,
    colors = ButtonDefaults.buttonColors(couleur, encreSur(couleur), couleurInactif, encreSur(couleurInactif)),
    contentPadding = marges,
    modifier = modifier.heightIn(min = 52.dp).cadreFocus(forme),
    content = contenu
)

// Touche des claviers intégrés (dictée, chiffres).
@Composable
fun RowScope.Touche(
    texte: String,
    largeur: Float = 1f,
    fond: Color = PtilouSurface,
    description: String = texte,
    style: TextStyle = MaterialTheme.typography.headlineSmall,
    depart: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(largeur)
            .fillMaxHeight()
            .focusDepart(depart)
            .cadreFocus(FormePapier(texte.hashCode()))
            .clip(FormePapier(texte.hashCode()))
            .background(fond)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Text(texte, style = LocalTextStyle.current.merge(style), color = encreSur(fond))
    }
}
