package com.ptilou.app.feature.jeux

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.key
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.runtime.setValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.focusable
import com.ptilou.app.core.ui.components.focusDepart
import com.ptilou.app.core.ui.components.estOk
import com.ptilou.app.core.ui.components.estTele
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ptilou.app.core.ui.components.BarreSuperieure
import com.ptilou.app.core.ui.components.Etoiles
import com.ptilou.app.core.ui.components.FondPapier
import com.ptilou.app.core.ui.components.papier
import com.ptilou.app.core.ui.theme.PtilouOrange
import com.ptilou.app.core.ui.theme.PtilouSurface
import com.ptilou.app.core.ui.theme.PtilouTextDark
import com.ptilou.app.core.ui.theme.PtilouYellow
import kotlin.math.roundToInt

// Teintes claires : le nombre se lit en foncé sur toutes.
private val couleursBulles = listOf(PtilouOrange, Color(0xFF8CC4EE), Color(0xFFA5D86E), PtilouYellow, Color(0xFFF7A8B8))
private val TAILLE_BULLE = 76.dp

@Composable
fun BullesScreen(
    onRetourAccueil: () -> Unit,
    onRetourArriere: () -> Unit,
    viewModel: BullesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val pieces by viewModel.pieces.collectAsState()
    val credits by viewModel.credits.collectAsState()

    FondPapier {
        Column(modifier = Modifier.fillMaxSize()) {
            BarreSuperieure(onRetourArriere = onRetourArriere, onRetourAccueil = onRetourAccueil, pieces = pieces)
            uiState.resultat?.let {
                FinDePartie("${pluriel(it.score, "point")} !", "point", it, credits, viewModel::rejouer)
                return@Column
            }
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp).papier(graine = 9).padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    "Éclate ${uiState.consigne}",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🫧 ${uiState.score}", style = MaterialTheme.typography.titleLarge)
                    Etoiles(uiState.serie, SERIE_BONUS, taille = 22.dp)
                    Text("⏱️ ${uiState.secondesRestantes} s", style = MaterialTheme.typography.titleLarge)
                }
            }
            // Télécommande : ◀ ▶ choisissent une colonne, ▲ ▼ une bulle dans la colonne, OK l'éclate.
            val tele = estTele()
            var viseur by remember { mutableIntStateOf(1) }
            val etat by rememberUpdatedState(uiState)
            var choisie by remember { mutableStateOf<Long?>(null) }
            fun colonne() = etat.bulles.filter { it.couloir == viseur && System.currentTimeMillis() - it.neeA < it.dureeMs * 0.95 }.sortedBy { it.neeA }
            fun visee() = colonne().let { c -> c.firstOrNull { it.id == choisie } ?: c.firstOrNull() }
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize().clipToBounds().padding(horizontal = 8.dp)
                    .focusDepart()
                    .onPreviewKeyEvent { event ->
                        val sens = when (event.key) { Key.DirectionLeft -> -1; Key.DirectionRight -> 1; else -> 0 }
                        val rang = when (event.key) { Key.DirectionUp -> -1; Key.DirectionDown -> 1; else -> 0 }
                        if (!tele || (sens == 0 && rang == 0 && !event.estOk())) return@onPreviewKeyEvent false
                        if (event.type == KeyEventType.KeyDown && event.nativeKeyEvent.repeatCount == 0) {
                            if (sens != 0) {
                                viseur = (viseur + sens).coerceIn(0, COULOIRS_BULLES - 1)
                                choisie = null
                            } else if (rang != 0) colonne().let { c ->
                                choisie = c.getOrNull((c.indexOfFirst { it.id == visee()?.id } + rang).coerceIn(0, maxOf(0, c.size - 1)))?.id
                            }
                            else visee()?.let { viewModel.eclater(it.id) }
                        }
                        true
                    }
                    .then(if (tele) Modifier.focusable() else Modifier)
            ) {
                val maintenant = produceState(System.currentTimeMillis()) {
                    while (true) withFrameMillis { value = System.currentTimeMillis() }
                }
                val largeur = constraints.maxWidth.toFloat() / COULOIRS_BULLES
                val hauteur = constraints.maxHeight
                val idVise by remember { derivedStateOf { maintenant.value; if (tele) visee()?.id else null } }
                if (tele) {
                    Box(
                        Modifier.offset { IntOffset((largeur * viseur).roundToInt(), 0) }
                            .size(maxWidth / COULOIRS_BULLES, maxHeight).background(PtilouSurface.copy(alpha = 0.35f))
                    )
                }
                uiState.bulles.forEach { bulle ->
                    key(bulle.id) {
                        Box(
                            modifier = Modifier
                                .offset {
                                    val taille = TAILLE_BULLE.toPx()
                                    val avance = (maintenant.value - bulle.neeA).toFloat() / bulle.dureeMs
                                    IntOffset(
                                        (largeur * bulle.couloir + (largeur - taille) / 2).roundToInt(),
                                        (hauteur - avance * (hauteur + taille)).roundToInt()
                                    )
                                }
                                .size(TAILLE_BULLE)
                                .clip(CircleShape)
                                .background(couleursBulles[bulle.couleur])
                                .border(if (bulle.id == idVise) 6.dp else 3.dp, if (bulle.id == idVise) PtilouTextDark else PtilouSurface, CircleShape)
                                .focusProperties { canFocus = !tele }
                                .clickable { viewModel.eclater(bulle.id) },
                            contentAlignment = Alignment.Center
                        ) { Text(bulle.texte, style = MaterialTheme.typography.titleLarge, color = PtilouTextDark, maxLines = 1) }
                    }
                }
                (uiState.message ?: "Flèches pour viser, OK pour éclater".takeIf { tele && uiState.score == 0 })?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp).papier(graine = 2).padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
