package com.ptilou.app.domain.generator

import kotlin.random.Random

// Un calcul et son résultat. Tous les résultats sont différents : chaque carte n'a qu'une jumelle.
fun pairesCalcul(nombre: Int = 8): List<Pair<String, Int>> = generateSequence {
    when (Random.nextInt(4)) {
        0 -> Random.nextInt(3, 13).let { "$it+$it" to it * 2 }
        1 -> {
            val a = listOf(2, 3, 4, 5, 10).random()
            val b = Random.nextInt(2, 10)
            "$a×$b" to a * b
        }
        2 -> {
            val a = Random.nextInt(4, 10)
            val b = Random.nextInt(4, 10)
            "$a+$b" to a + b
        }
        else -> {
            val a = Random.nextInt(11, 21)
            val b = Random.nextInt(2, 10)
            "$a-$b" to a - b
        }
    }
}.distinctBy { it.second }.take(nombre).toList()
