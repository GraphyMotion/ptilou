package com.ptilou.app.domain.generator

// Paquet de cartes : toute la banque passe une fois, mélangée, avant qu'un élément ne
// revienne (et jamais deux fois de suite quand on remélange).
internal class Paquet<T>(private val banque: List<T>) {
    private val reste = ArrayDeque<T>()
    private var dernier: T? = null

    fun tirer(): T {
        if (reste.isEmpty()) {
            reste += banque.shuffled()
            if (reste.size > 1 && reste.first() == dernier) reste.addLast(reste.removeFirst())
        }
        return reste.removeFirst().also { dernier = it }
    }
}
