package com.ptilou.app.domain.model

data class ExerciceCalcul(
    val competence: CompetenceCalcul,
    val enonce: String,
    val reponseAttendue: Int,
    // Renseignés uniquement pour addition/soustraction : permettent d'afficher
    // l'opération "posée" en colonnes, comme apprise à l'école. Null pour les tables
    // de multiplication et les problèmes, affichés sous forme de phrase.
    val operandeA: Int? = null,
    val operandeB: Int? = null,
    val operateur: Char? = null,
    // « La monnaie » : pièces et billets montrés (en euros), ou somme à poser soi-même.
    val argent: List<Int> = emptyList(),
    val aPayer: Boolean = false,
    // Double en Facile : le domino à dessiner, avec ce nombre de points de chaque côté.
    val domino: Int? = null
)
