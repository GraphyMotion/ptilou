package com.ptilou.app.domain.generator

import kotlin.random.Random

// Une règle du jeu des bulles : [tirage] propose un texte et sa valeur, [juste] dit s'il faut l'éclater.
class ConsigneBulles(val texte: String, val juste: (Int) -> Boolean, private val tirage: () -> Pair<String, Int>) {
    fun bulle(bonne: Boolean): Pair<String, Int> = generateSequence(tirage).first { juste(it.second) == bonne }
}

private fun nombre(max: Int): () -> Pair<String, Int> = { Random.nextInt(1, max + 1).let { "$it" to it } }

fun consignesBulles(): List<ConsigneBulles> {
    val table = listOf(3, 4, 5).random()
    val plancher = Random.nextInt(4, 7) * 10
    val plafond = Random.nextInt(4, 7) * 10
    val somme = Random.nextInt(10, 21)
    val dizaine = Random.nextInt(2, 8) * 10
    return listOf(
        ConsigneBulles("les nombres pairs", { it % 2 == 0 }, nombre(99)),
        ConsigneBulles("les nombres impairs", { it % 2 == 1 }, nombre(99)),
        ConsigneBulles("la table de $table", { it % table == 0 }, nombre(table * 10)),
        ConsigneBulles("les nombres plus grands que $plancher", { it > plancher }, nombre(99)),
        ConsigneBulles("les nombres plus petits que $plafond", { it < plafond }, nombre(99)),
        ConsigneBulles("les nombres entre $dizaine et ${dizaine + 20}", { it in dizaine + 1 until dizaine + 20 }) {
            // Autour des bornes seulement, et jamais pile dessus : « entre » serait ambigu.
            generateSequence { Random.nextInt(dizaine - 15, dizaine + 36) }
                .first { it != dizaine && it != dizaine + 20 }.let { "$it" to it }
        },
        ConsigneBulles("les calculs qui font $somme", { it == somme }) {
            val a = Random.nextInt(1, somme)
            val b = (somme - a + Random.nextInt(-2, 3)).coerceAtLeast(1)
            "$a+$b" to a + b
        }
    ).shuffled()
}
