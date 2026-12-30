package com.ptilou.app.domain.generator

import com.ptilou.app.data.repository.serieEnCours
import com.ptilou.app.domain.JeuPtilou
import com.ptilou.app.domain.model.CompetenceCalcul
import com.ptilou.app.domain.model.CompetenceDecouverte
import com.ptilou.app.domain.model.CompetenceEcriture
import com.ptilou.app.domain.model.CompetenceLecture
import com.ptilou.app.domain.model.ExerciceEcriture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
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
            List(200) { GenerateurExerciceCalcul.genererPour(c, palier) }
                .windowed(7).forEach { assertEquals("$it", 7, it.toSet().size) }
        }
    }

    @Test
    fun additionsATrouEtDoublesJustes() {
        for (palier in 0..2) repeat(2000) {
            val trou = GenerateurExerciceCalcul.genererPour(CompetenceCalcul.ADDITIONS_A_TROU, palier)
            assertTrue("$trou", trou.reponseAttendue > 0)
            Regex("(.+) \\+ (.+) = (\\d+)").matchEntire(trou.enonce.replace("?", "${trou.reponseAttendue}"))?.let {
                val (a, b, total) = it.destructured
                assertEquals("$trou", total.toInt(), a.toInt() + b.toInt())
            }
            val d = GenerateurExerciceCalcul.genererPour(CompetenceCalcul.DOUBLES_MOITIES, palier)
            val n = Regex("\\d+").find(d.enonce)!!.value.toInt()
            assertTrue("$d", d.reponseAttendue == n * 2 || d.reponseAttendue * 2 == n)
        }
    }

    @Test
    fun jeuxDeCalculJustes() {
        fun valeur(t: String) = Regex("(\\d+)([+×-])(\\d+)").matchEntire(t)!!.destructured.let { (a, op, b) ->
            when (op) { "+" -> a.toInt() + b.toInt(); "-" -> a.toInt() - b.toInt(); else -> a.toInt() * b.toInt() }
        }
        repeat(500) {
            val paires = pairesCalcul()
            assertEquals(8, paires.map { it.second }.toSet().size)
            paires.forEach { (calcul, resultat) -> assertEquals(calcul, resultat, valeur(calcul)) }
            for (c in consignesBulles()) for (bonne in listOf(true, false)) {
                val (texte, v) = c.bulle(bonne)
                assertEquals("${c.texte} : $texte", bonne, c.juste(v))
                assertEquals(texte, v, if ("+" in texte) valeur(texte) else texte.toInt())
            }
        }
    }

    @Test
    fun etoilesDesJeux() {
        assertEquals(listOf(0, 1, 2, 3), listOf(7, 8, 24, 25).map(JeuPtilou.BULLES::etoiles))
        assertEquals(listOf(3, 2, 1), listOf(16, 22, 23).map(JeuPtilou.MEMORY_CALCULS::etoiles))
    }

    @Test
    fun monnaieJuste() {
        for (somme in 1..100) assertEquals(somme, decomposerEuros(somme).sum())
        for (palier in 0..2) repeat(2000) {
            val e = GenerateurExerciceCalcul.genererPour(CompetenceCalcul.MONNAIE, palier)
            assertTrue("$e", e.reponseAttendue in 1..100)
            // Payable avec les 12 pièces et billets que la feuille accepte.
            if (e.aPayer) assertTrue("$e", decomposerEuros(e.reponseAttendue).size <= 12)
            if (e.argent.size > 1) assertEquals("$e", e.argent.sum(), e.reponseAttendue)
        }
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
