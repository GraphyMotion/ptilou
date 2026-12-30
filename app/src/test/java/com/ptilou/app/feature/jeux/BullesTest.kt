package com.ptilou.app.feature.jeux

import org.junit.Assert.assertEquals
import org.junit.Test

class BullesTest {
    private fun bulle(bonne: Boolean) = Bulle(1, 0, 0, 0, 1, "4", bonne)
    private fun BullesUiState.toucher(fois: Int, bonne: Boolean = true) =
        (1..fois).fold(this) { etat, _ -> etat.apresToucher(bulle(bonne)) }

    @Test
    fun cinqBonnesDeSuiteRallongentLaPartie() {
        assertEquals(0, BullesUiState().toucher(4).bonusS)
        assertEquals(3, BullesUiState().toucher(5).bonusS)
        assertEquals(30, BullesUiState().toucher(200).bonusS) // plafond : la partie finit toujours
    }

    @Test
    fun uneErreurRetireUnPointEtCasseLaSerie() {
        val etat = BullesUiState().toucher(4).toucher(1, bonne = false)
        assertEquals(3 to 0, etat.score to etat.serie)
        assertEquals(0, BullesUiState().toucher(3, bonne = false).score)
    }
}
