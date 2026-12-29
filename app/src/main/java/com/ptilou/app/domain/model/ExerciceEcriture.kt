package com.ptilou.app.domain.model

data class ExerciceEcriture(
    val competence: CompetenceEcriture,
    val motAEcrire: String,
    // Phrase lue en plus quand le mot seul est ambigu à l'oral (mer / mère, pain / pin).
    val phrase: String? = null
) {
    val texteDicte: String get() = if (phrase == null) motAEcrire else "$motAEcrire. $phrase $motAEcrire."

    // Certains claviers tapent l'apostrophe typographique (aujourd’hui) : ce n'est pas une faute.
    fun estCorrect(saisie: String): Boolean =
        saisie.trim().replace('’', '\'').equals(motAEcrire, ignoreCase = true)
}
