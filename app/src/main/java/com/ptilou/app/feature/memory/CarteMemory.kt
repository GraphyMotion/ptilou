package com.ptilou.app.feature.memory

data class CarteMemory(
    val id: Int,
    val symbole: String,
    // Les deux cartes d'une paire ont le même numéro (« 7+7 » et « 14 »).
    val paire: Int,
    val retournee: Boolean = false,
    val trouvee: Boolean = false
)
