package com.ptilou.app.domain.model

data class ExerciceDecouverte(
    val competence: CompetenceDecouverte,
    val question: String,
    val propositions: List<String>,
    val bonneReponseIndex: Int,
    // Horloge à dessiner (heures 1..12, minutes), uniquement pour « Lire l'heure ».
    val horloge: Pair<Int, Int>? = null
)
