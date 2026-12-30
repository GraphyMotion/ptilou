package com.ptilou.app.feature.jeux

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ptilou.app.core.audio.SoundEffects
import com.ptilou.app.data.local.PtilouPreferences
import com.ptilou.app.data.repository.GamificationRepository
import com.ptilou.app.domain.JeuPtilou
import com.ptilou.app.domain.ResultatJeu
import com.ptilou.app.domain.generator.consignesBulles
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

// Monte dans son couloir, du bas vers le haut, en [dureeMs].
data class Bulle(
    val id: Long, val couloir: Int, val couleur: Int, val neeA: Long, val dureeMs: Long,
    val texte: String, val bonne: Boolean
)

data class BullesUiState(
    val consigne: String = "",
    val bulles: List<Bulle> = emptyList(),
    val score: Int = 0,
    val serie: Int = 0,
    val message: String? = null,
    val bonusS: Int = 0,
    val secondesRestantes: Int = DUREE_PARTIE_S,
    val resultat: ResultatJeu? = null
)

internal fun BullesUiState.apresToucher(bulle: Bulle): BullesUiState {
    if (!bulle.bonne) {
        return copy(
            bulles = bulles - bulle, score = (score - 1).coerceAtLeast(0), serie = 0, message = "Oups, pas ${bulle.texte} !"
        )
    }
    val bonus = serie + 1 == SERIE_BONUS && bonusS < BONUS_MAX_S
    return copy(
        bulles = bulles - bulle,
        score = score + 1,
        serie = (serie + 1) % SERIE_BONUS,
        bonusS = bonusS + if (bonus) SECONDES_BONUS else 0,
        message = if (bonus) "Super série : + $SECONDES_BONUS secondes !" else null
    )
}

const val COULOIRS_BULLES = 4
const val SERIE_BONUS = 5
private const val SECONDES_BONUS = 3
private const val BONUS_MAX_S = 30
private const val DUREE_PARTIE_S = 45
private const val DUREE_CONSIGNE_MS = 15_000L
private const val INTERVALLE_APPARITION_MS = 750L

// Éclater les bulles qui suivent la consigne. Cinq bonnes de suite rallongent la partie ;
// une erreur retire un point, sinon taper partout suffirait à gagner.
@HiltViewModel
class BullesViewModel @Inject constructor(
    private val gamification: GamificationRepository,
    private val preferences: PtilouPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(BullesUiState())
    val uiState: StateFlow<BullesUiState> = _uiState.asStateFlow()

    val pieces: StateFlow<Int> = gamification.observerPieces()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val credits: StateFlow<Int> = gamification.observerCreditsJeuDisponibles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private var partie: Job? = null
    private var prochainId = 0L

    init {
        demarrer()
    }

    private fun demarrer() {
        partie?.cancel()
        _uiState.value = BullesUiState()
        partie = viewModelScope.launch {
            val consignes = consignesBulles()
            val debut = System.currentTimeMillis()
            var recents = emptyList<Int>()
            while (true) {
                val maintenant = System.currentTimeMillis()
                val ecoule = maintenant - debut
                val restant = DUREE_PARTIE_S + _uiState.value.bonusS - (ecoule / 1000).toInt()
                if (restant <= 0) break
                val consigne = consignes[(ecoule / DUREE_CONSIGNE_MS).toInt() % consignes.size]
                // Jamais un des deux derniers couloirs : les bulles ne se recouvrent pas.
                val couloir = ((0 until COULOIRS_BULLES) - recents.toSet()).random()
                recents = (recents + couloir).takeLast(2)
                val bonne = Random.nextBoolean()
                val nouvelle = Bulle(
                    prochainId++, couloir, Random.nextInt(5), maintenant,
                    // De plus en plus vite : 6 s pour traverser l'écran au début, 4 s à la fin.
                    dureeMs = (6000 - ecoule / 25).coerceAtLeast(4000),
                    texte = consigne.bulle(bonne).first, bonne = bonne
                )
                _uiState.update { etat ->
                    val change = etat.consigne != consigne.texte
                    etat.copy(
                        consigne = consigne.texte,
                        // Nouvelle règle : on repart d'un ciel vide, sinon les anciennes bulles piègent.
                        bulles = (if (change) emptyList() else etat.bulles.filter { maintenant - it.neeA < it.dureeMs }) + nouvelle,
                        secondesRestantes = restant
                    )
                }
                delay(INTERVALLE_APPARITION_MS)
            }
            SoundEffects.jouerRecompense()
            val resultat = preferences.terminerPartie(JeuPtilou.BULLES, _uiState.value.score)
            _uiState.update { it.copy(bulles = emptyList(), secondesRestantes = 0, resultat = resultat) }
        }
    }

    fun eclater(id: Long) {
        val avant = _uiState.value
        val bulle = avant.bulles.find { it.id == id } ?: return
        val apres = avant.apresToucher(bulle)
        _uiState.value = apres
        when {
            !bulle.bonne -> SoundEffects.jouerEncouragement()
            apres.bonusS > avant.bonusS -> SoundEffects.jouerBonneReponse()
            else -> SoundEffects.jouerBulle()
        }
    }

    fun rejouer() {
        viewModelScope.launch {
            if (gamification.consommerPartieJeu()) demarrer()
        }
    }
}
