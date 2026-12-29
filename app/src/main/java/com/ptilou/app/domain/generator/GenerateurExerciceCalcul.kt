package com.ptilou.app.domain.generator

import com.ptilou.app.domain.model.CompetenceCalcul
import com.ptilou.app.domain.model.ExerciceCalcul
import kotlin.random.Random

// Génération procédurale déterministe (pas d'IA) : gratuite, infinie, 100% juste
// mathématiquement, fonctionne hors-ligne. Calibrée sur les repères Eduscol CE1.
object GenerateurExerciceCalcul {

    // Les derniers exercices, pour ne pas les reposer tout de suite (le plus petit réservoir,
    // la division par 2, a 10 calculs différents : 6 laisse toujours du choix).
    private val recents = ArrayDeque<ExerciceCalcul>()

    fun genererPour(competence: CompetenceCalcul, palier: Int): ExerciceCalcul {
        val exercice = generateSequence { generer(competence, palier) }.first { it !in recents }
        recents.addLast(exercice)
        if (recents.size > 6) recents.removeFirst()
        return exercice
    }

    private fun generer(competence: CompetenceCalcul, palier: Int): ExerciceCalcul = when (competence) {
        CompetenceCalcul.ADDITION_SANS_RETENUE -> addition(competence, palier, avecRetenue = false)
        CompetenceCalcul.ADDITION_AVEC_RETENUE -> addition(competence, palier, avecRetenue = true)
        CompetenceCalcul.SOUSTRACTION_SANS_RETENUE -> soustraction(competence, palier, avecRetenue = false)
        CompetenceCalcul.SOUSTRACTION_AVEC_RETENUE -> soustraction(competence, palier, avecRetenue = true)
        CompetenceCalcul.TABLES_MULTIPLICATION -> tableMultiplication(palier)
        CompetenceCalcul.DIVISION -> division(palier)
        CompetenceCalcul.PROBLEMES_UNE_ETAPE -> problemeUneEtape(palier)
        CompetenceCalcul.COMPARAISON_NOMBRES -> comparaisonNombres(palier)
        CompetenceCalcul.SUITE_NUMERIQUE -> suiteNumerique(palier)
        CompetenceCalcul.NOMBRE_AVANT_APRES -> nombreAvantApres(palier)
        CompetenceCalcul.DECOMPOSITION_NOMBRES -> decompositionNombres(palier)
        CompetenceCalcul.MONNAIE -> monnaie(palier)
    }

    // Numération : jusqu'à 100 (Facile/Moyen), jusqu'à 1000 (Difficile), conforme aux
    // repères Eduscol CE1. Pas d'écriture des nombres en toutes lettres — trop de pièges
    // orthographiques en français (quatre-vingts, soixante-dix...) pour une génération fiable.
    private fun plafondNumeration(palier: Int) = when (palier) {
        0 -> 100
        1 -> 300
        else -> 1000
    }

    private fun comparaisonNombres(palier: Int): ExerciceCalcul {
        val max = plafondNumeration(palier)
        val a = Random.nextInt(1, max)
        var b: Int
        do {
            b = Random.nextInt(1, max)
        } while (b == a)
        val demanderLePlusGrand = Random.nextBoolean()
        val reponse = if (demanderLePlusGrand) maxOf(a, b) else minOf(a, b)
        val consigne = if (demanderLePlusGrand) "le plus grand" else "le plus petit"
        return ExerciceCalcul(CompetenceCalcul.COMPARAISON_NOMBRES, "Quel est $consigne nombre : $a ou $b ?", reponse)
    }

    private fun suiteNumerique(palier: Int): ExerciceCalcul {
        val max = plafondNumeration(palier)
        val pas = when {
            palier >= 2 && Random.nextBoolean() -> 100
            else -> if (Random.nextBoolean()) 10 else 1
        }
        val debut = Random.nextInt(0, (max - pas * 4).coerceAtLeast(1))
        val termes = (0..2).map { debut + it * pas }
        val reponse = debut + 3 * pas
        return ExerciceCalcul(CompetenceCalcul.SUITE_NUMERIQUE, "${termes.joinToString(", ")}, ? ", reponse)
    }

    private fun nombreAvantApres(palier: Int): ExerciceCalcul {
        val max = plafondNumeration(palier)
        val n = Random.nextInt(1, max)
        val demanderApres = Random.nextBoolean()
        return if (demanderApres) {
            ExerciceCalcul(CompetenceCalcul.NOMBRE_AVANT_APRES, "Quel nombre vient juste après $n ?", n + 1)
        } else {
            ExerciceCalcul(CompetenceCalcul.NOMBRE_AVANT_APRES, "Quel nombre vient juste avant $n ?", n - 1)
        }
    }

    private fun decompositionNombres(palier: Int): ExerciceCalcul {
        val max = plafondNumeration(palier)
        val n = Random.nextInt(10, max)
        return if (Random.nextBoolean()) {
            ExerciceCalcul(CompetenceCalcul.DECOMPOSITION_NOMBRES, "Combien de dizaines entières y a-t-il dans $n ?", n / 10)
        } else {
            ExerciceCalcul(CompetenceCalcul.DECOMPOSITION_NOMBRES, "Dans $n, combien reste-t-il d'unités après avoir enlevé les dizaines ?", n % 10)
        }
    }

    // Opérations posées : nombres à 3 chiffres en Difficile (programme CE1 : 245 + 437).
    private fun plafondOperation(palier: Int) = when (palier) {
        0 -> 20
        1 -> 50
        else -> 999
    }

    private fun plafondProbleme(palier: Int) = when (palier) {
        0 -> 20
        1 -> 50
        else -> 100
    }

    // Vrai si une colonne au moins (unités, dizaines, centaines) demande une retenue.
    internal fun aUneRetenue(a: Int, b: Int, operateur: Char): Boolean =
        listOf(1, 10, 100).any { rang ->
            val chiffreA = a / rang % 10
            val chiffreB = b / rang % 10
            if (operateur == '+') chiffreA + chiffreB >= 10 else chiffreB > chiffreA
        }

    private fun addition(competence: CompetenceCalcul, palier: Int, avecRetenue: Boolean): ExerciceCalcul {
        val max = plafondOperation(palier)
        while (true) {
            val a = Random.nextInt(1, max)
            val b = Random.nextInt(1, max - a + 1)
            if (aUneRetenue(a, b, '+') == avecRetenue) {
                return ExerciceCalcul(competence, "$a + $b = ?", a + b, a, b, '+')
            }
        }
    }

    private fun soustraction(competence: CompetenceCalcul, palier: Int, avecRetenue: Boolean): ExerciceCalcul {
        val max = plafondOperation(palier)
        while (true) {
            val a = Random.nextInt(2, max)
            val b = Random.nextInt(1, a)
            if (aUneRetenue(a, b, '-') == avecRetenue) {
                return ExerciceCalcul(competence, "$a - $b = ?", a - b, a, b, '-')
            }
        }
    }

    private fun tables(palier: Int) = when (palier) {
        0 -> listOf(2)
        1 -> listOf(2, 5, 10)
        else -> listOf(2, 3, 4, 5, 10)
    }

    private fun tableMultiplication(palier: Int): ExerciceCalcul {
        val table = tables(palier).random()
        val facteur = Random.nextInt(0, 11)
        return ExerciceCalcul(CompetenceCalcul.TABLES_MULTIPLICATION, "$table x $facteur = ?", table * facteur)
    }

    // Division CE1 = partage exact, construite à l'envers depuis les tables déjà connues
    // (dividende = diviseur × quotient) : toujours un résultat entier, jamais de reste.
    private fun division(palier: Int): ExerciceCalcul {
        val diviseur = tables(palier).random()
        val quotient = Random.nextInt(1, 11)
        return ExerciceCalcul(CompetenceCalcul.DIVISION, "${diviseur * quotient} ÷ $diviseur = ?", quotient)
    }

    private data class Modele(val texte: String, val soustraction: Boolean)

    private val modelesProblemes = listOf(
        Modele("Léa a %d bonbons. Sa maman lui en donne %d de plus. Combien de bonbons a-t-elle maintenant ?", false),
        Modele("Il y a %d élèves dans la cour. %d élèves de plus arrivent. Combien y a-t-il d'élèves maintenant ?", false),
        Modele("Tom a %d billes. Il en gagne %d. Combien de billes a-t-il maintenant ?", false),
        Modele("Tom a %d billes. Il en perd %d. Combien lui en reste-t-il ?", true),
        Modele("Il y a %d gâteaux sur la table. On en mange %d. Combien en reste-t-il ?", true),
        Modele("Léa avait %d images. Elle en donne %d à son frère. Combien lui en reste-t-il ?", true),
        Modele("Dans un bus, il y a %d passagers. %d passagers descendent. Combien en reste-t-il ?", true),
        Modele("Un livre a %d pages. Zoé en a déjà lu %d. Combien de pages lui reste-t-il à lire ?", true),
        Modele("Dans une boîte, il y a %d perles rouges et %d perles bleues. Combien y a-t-il de perles en tout ?", false),
        Modele("Le matin, la boulangère vend %d croissants. L'après-midi, elle en vend %d. Combien en a-t-elle vendu en tout ?", false)
    )

    private val paquetProblemes = Paquet(modelesProblemes)

    private fun problemeUneEtape(palier: Int): ExerciceCalcul {
        val modele = paquetProblemes.tirer()
        val max = plafondProbleme(palier)
        val a: Int
        val b: Int
        val reponse: Int
        if (modele.soustraction) {
            a = Random.nextInt(3, max)
            b = Random.nextInt(2, a)
            reponse = a - b
        } else {
            a = Random.nextInt(2, max - 1)
            b = Random.nextInt(2, max - a + 1)
            reponse = a + b
        }
        return ExerciceCalcul(CompetenceCalcul.PROBLEMES_UNE_ETAPE, modele.texte.format(a, b), reponse)
    }

    private val articles = listOf("Un ballon", "Un livre", "Une trousse", "Une toupie", "Un puzzle", "Une peluche", "Un jeu")

    // Euros entiers seulement : les centimes arrivent avec les nombres à virgule.
    private fun monnaie(palier: Int): ExerciceCalcul {
        val max = listOf(15, 50, 100)[palier.coerceIn(0, 2)]
        return when (Random.nextInt(3)) {
            0 -> compterArgent(max, nombre = 3 + palier.coerceAtMost(2))
            1 -> {
                val billet = if (palier == 0) 10 else if (palier == 1) 20 else listOf(50, 100).random()
                val prix = Random.nextInt(1, billet)
                ExerciceCalcul(
                    CompetenceCalcul.MONNAIE,
                    "${articles.random()} coûte $prix €. Tu donnes un billet de $billet €. Combien te rend-on ?",
                    billet - prix,
                    argent = listOf(billet)
                )
            }
            else -> {
                val prix = Random.nextInt(max / 5, max)
                ExerciceCalcul(
                    CompetenceCalcul.MONNAIE, "${articles.random()} coûte $prix €. Pose la somme exacte.", prix, aPayer = true
                )
            }
        }
    }

    private fun compterArgent(max: Int, nombre: Int): ExerciceCalcul {
        val valeurs = EUROS.filter { it <= max / 2 }
        val argent = generateSequence { List(nombre) { valeurs.random() } }.first { it.sum() <= max }.sortedDescending()
        return ExerciceCalcul(CompetenceCalcul.MONNAIE, "Combien d'euros y a-t-il ?", argent.sum(), argent = argent)
    }
}

// Pièces (1, 2) et billets.
val EUROS = listOf(1, 2, 5, 10, 20, 50)

// Le moins de pièces et de billets possible, pour montrer une bonne façon de payer.
fun decomposerEuros(somme: Int): List<Int> {
    var reste = somme
    return EUROS.sortedDescending().flatMap { v -> List(reste / v) { v }.also { reste %= v } }
}
