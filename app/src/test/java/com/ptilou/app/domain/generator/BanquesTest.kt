package com.ptilou.app.domain.generator

import com.ptilou.app.data.repository.serieEnCours
import com.ptilou.app.domain.model.CompetenceCalcul
import com.ptilou.app.domain.model.CompetenceDecouverte
import com.ptilou.app.domain.model.CompetenceEcriture
import com.ptilou.app.domain.model.CompetenceLecture
import com.ptilou.app.domain.model.ExerciceEcriture
import com.ptilou.app.feature.calcul.lireReponsePosee
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BanquesTest {

    @Test
    fun paquetPasseTouteLaBanqueSansRepetition() {
        val paquet = Paquet((1..10).toList())
        var precedent = 0
        repeat(200) {
            val tour = List(10) { paquet.tirer() }
            assertEquals(10, tour.toSet().size)
            assertNotEquals(precedent, tour.first())
            precedent = tour.last()
        }
    }

    @Test
    fun propositionsToutesDifferentes() {
        repeat(500) {
            for (c in CompetenceLecture.entries) GenerateurExerciceLecture.genererPour(c).let {
                assertEquals("$it", it.propositions.size, it.propositions.toSet().size)
                assertTrue("$it", it.bonneReponseIndex in it.propositions.indices)
            }
            for (c in CompetenceDecouverte.entries) GenerateurExerciceDecouverte.genererPour(c).let {
                assertEquals("$it", 3, it.propositions.toSet().size)
                assertTrue("$it", it.bonneReponseIndex in it.propositions.indices)
            }
        }
    }

    @Test
    fun heureEnLettres() {
        assertEquals("1 heure", GenerateurExerciceDecouverte.enLettres(1, 0))
        assertEquals("3 heures et quart", GenerateurExerciceDecouverte.enLettres(3, 15))
        assertEquals("12 heures et demie", GenerateurExerciceDecouverte.enLettres(12, 30))
        assertEquals("1 heure moins le quart", GenerateurExerciceDecouverte.enLettres(12, 45))
        assertEquals("4 heures moins le quart", GenerateurExerciceDecouverte.enLettres(3, 45))
    }

    @Test
    fun calculJamaisReposeDansLesSixSuivants() {
        for (palier in 0..2) for (c in CompetenceCalcul.entries) {
            List(200) { GenerateurExerciceCalcul.genererPour(c, palier).enonce }
                .windowed(7).forEach { assertEquals("$it", 7, it.toSet().size) }
        }
    }

    @Test
    fun calculPoseSansZeroInutile() {
        assertEquals(9, lireReponsePosee(listOf("", "9")))
        assertEquals(9, lireReponsePosee(listOf("0", "9")))
        assertEquals(105, lireReponsePosee(listOf("1", "0", "5")))
        assertNull(lireReponsePosee(listOf("1", "")))
        assertNull(lireReponsePosee(listOf("1", "", "5")))
        assertNull(lireReponsePosee(listOf("", "")))
    }

    @Test
    fun dicteeAccepteApostropheTypographique() {
        val e = ExerciceEcriture(CompetenceEcriture.DICTEE_MOTS_INVARIABLES, "aujourd'hui")
        assertTrue(e.estCorrect("Aujourd’hui "))
        assertFalse(e.estCorrect("aujourdhui"))
    }

    @Test
    fun serieRompueApresUnJourSansTravail() {
        assertEquals(5, serieEnCours(5, 100, 100))
        assertEquals(5, serieEnCours(5, 100, 101))
        assertEquals(0, serieEnCours(5, 100, 102))
    }
}
