package com.ptilou.app.feature.jeux

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ptilou.app.data.local.PtilouPreferences
import com.ptilou.app.data.repository.GamificationRepository
import com.ptilou.app.domain.JeuPtilou
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

// Choisir un jeu consomme une partie ; "Rejouer" dans chaque jeu en consomme une autre.
@HiltViewModel
class JeuxViewModel @Inject constructor(
    private val gamification: GamificationRepository,
    preferences: PtilouPreferences
) : ViewModel() {

    val pieces: StateFlow<Int> = gamification.observerPieces()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val credits: StateFlow<Int> = gamification.observerCreditsJeuDisponibles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val records: StateFlow<Map<JeuPtilou, Int>> = preferences.records
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Un second appui rapide pendant la transition d'écran ne doit pas coûter une 2e partie.
    private var lancementEnCours = false

    fun lancerPartie(ouvrir: () -> Unit) {
        if (lancementEnCours) return
        lancementEnCours = true
        viewModelScope.launch {
            if (gamification.consommerPartieJeu()) ouvrir()
            delay(1000)
            lancementEnCours = false
        }
    }
}
