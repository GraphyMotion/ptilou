package com.ptilou.app.domain.generator

import com.ptilou.app.domain.model.CompetenceEcriture
import com.ptilou.app.domain.model.ExerciceEcriture

// Banque statique de mots à dicter (rédigée à la main, comme pour la lecture) : la
// narration lit le mot à voix haute, l'enfant l'écrit sans jamais le voir affiché.
object GenerateurExerciceEcriture {

    private val motsFrequents = listOf(
        "chat", "chien", "maison", "école", "table", "chaise", "fenêtre", "jardin",
        "soleil", "lune", "arbre", "fleur", "livre", "crayon", "cahier", "ballon",
        "vélo", "voiture", "bateau", "oiseau",
        // Pas de mots avec « œ » : trop difficile à taper au clavier pour un enfant de CE1.
        "lapin", "pomme", "porte", "lit", "main", "pied", "tête", "jouet",
        "gâteau", "route", "ville", "neige", "pluie", "nuage", "étoile", "poisson",
        "cheval", "mouton", "vache", "poule",
        // Noms fréquents tirés de Lexique 3.83 (lexique.org, CC BY-SA 4.0), triés à la main.
        "nuit", "jour", "bras", "rue", "eau", "ciel", "train", "mer", "vent", "feu", "nez",
        "mur", "pain", "roi", "lait", "toit", "bain", "loup", "fruit", "sac", "matin",
        "enfant", "maman", "papa", "ami", "chapeau", "manteau", "cadeau", "avion", "camion",
        "souris", "bébé", "bouton", "dessin", "chanson", "cousin", "voisin", "copain"
    )

    private val motsInvariables = listOf(
        "dans", "avec", "sur", "sous", "pour", "chez", "mais", "donc",
        "très", "alors", "aussi", "encore", "toujours", "jamais", "beaucoup",
        "puis", "ensuite", "aujourd'hui", "hier", "demain",
        "devant", "derrière", "loin", "près", "vite", "bien", "après", "avant",
        "souvent", "maintenant", "comme", "quand"
    )

    // Mots qui ont un homophone : dictés seuls, l'enfant peut écrire « mère » pour « mer » et
    // être corrigé à tort. Comme en classe, on donne le mot, une phrase, puis le mot.
    private val phrases = mapOf(
        "mer" to "Le bateau navigue sur la mer.",
        "eau" to "Je bois un verre d'eau.",
        "pain" to "Je mange du pain avec du beurre.",
        "lit" to "Je dors dans mon lit.",
        "vent" to "Le vent fait voler les feuilles.",
        "nez" to "J'ai le nez qui coule.",
        "mur" to "Le mur de la maison est blanc.",
        "roi" to "Le roi porte une couronne.",
        "lait" to "La vache donne du lait.",
        "main" to "Je lève la main en classe.",
        "toit" to "Le chat est monté sur le toit.",
        "bain" to "Je prends mon bain le soir.",
        "ami" to "Léo est un ami de mon frère.",
        "dans" to "Le livre est dans le sac.",
        "sur" to "Le verre est sur la table.",
        "sous" to "Le chat dort sous la table.",
        "mais" to "Il pleut, mais je sors.",
        "très" to "Il fait très froid.",
        "près" to "J'habite près de l'école.",
        "puis" to "Je mange, puis je joue.",
        "quand" to "Je souris quand je suis content."
    )

    private val paquets = mapOf(
        CompetenceEcriture.DICTEE_MOTS_FREQUENTS to Paquet(motsFrequents),
        CompetenceEcriture.DICTEE_MOTS_INVARIABLES to Paquet(motsInvariables)
    )

    fun genererPour(competence: CompetenceEcriture): ExerciceEcriture {
        val mot = paquets.getValue(competence).tirer()
        return ExerciceEcriture(competence, mot, phrases[mot])
    }
}
