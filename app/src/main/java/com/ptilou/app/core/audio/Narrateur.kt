package com.ptilou.app.core.audio

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.ptilou.app.data.local.PtilouPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

private const val MOTEUR_GOOGLE = "com.google.android.tts"

// [numero] sur [total], pour l'espace parent ; [internet] : le texte est lu par un serveur.
data class VoixActuelle(val numero: Int, val total: Int, val internet: Boolean)

// Lecture à voix haute des consignes/mots — utile pour un enfant de CE1 dont la lecture
// n'est pas encore fluide. Synthèse vocale native Android (gratuite, pas d'assets audio) :
// dépend du pack de voix française installé sur l'appareil (pas garanti par défaut).
@Singleton
class Narrateur @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferences: PtilouPreferences
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var tts: TextToSpeech? = null
    private var pret = false
    // Le moteur se lie de façon asynchrone : un texte demandé avant (ex. 1er mot de dictée)
    // était perdu ou lu avec la voix par défaut. On garde le dernier et on le lit à l'init.
    private var texteEnAttente: String? = null

    private var voix: List<Voice> = emptyList()
    private var dernierTexte = ""

    private val _voixActuelle = MutableStateFlow<VoixActuelle?>(null)
    val voixActuelle: StateFlow<VoixActuelle?> = _voixActuelle.asStateFlow()

    private val _voixFrancaiseDisponible = MutableStateFlow(true)
    val voixFrancaiseDisponible: StateFlow<Boolean> = _voixFrancaiseDisponible.asStateFlow()

    init {
        // Le moteur de Google a les voix les plus naturelles ; absent, Android prend celui par défaut.
        tts = TextToSpeech(context, { statut ->
            if (statut == TextToSpeech.SUCCESS) scope.launch { preparer() }
            else _voixFrancaiseDisponible.value = false
        }, MOTEUR_GOOGLE)
    }

    private suspend fun preparer() {
        val moteur = tts ?: return
        val resultat = moteur.setLanguage(Locale.FRANCE)
        _voixFrancaiseDisponible.value = resultat != TextToSpeech.LANG_MISSING_DATA &&
            resultat != TextToSpeech.LANG_NOT_SUPPORTED
        moteur.setSpeechRate(0.95f) // à peine plus lent : plus bas, la voix devient mécanique
        moteur.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) = Unit
            override fun onDone(id: String?) = Unit

            @Deprecated("Remplacé par onError(id, code), mais abstrait")
            override fun onError(id: String?) = Unit

            override fun onError(id: String?, code: Int) {
                scope.launch { lireHorsLigne() }
            }
        })
        val defaut = moteur.voice
        voix = runCatching { moteur.voices.orEmpty() }.getOrDefault(emptySet())
            .filter {
                it.locale.language == "fr" && it.locale.country == "FR" &&
                    TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features.orEmpty()
            }
            .sortedWith(compareBy({ it.isNetworkConnectionRequired }, { it.name }))
        val choisie = preferences.voix.first()
        (voix.firstOrNull { it.name == choisie } ?: defaut)?.let(::utiliser)
        pret = true
        texteEnAttente?.let { lire(it) }
        texteEnAttente = null
    }

    private fun utiliser(v: Voice) {
        tts?.voice = v
        val i = voix.indexOfFirst { it.name == v.name }
        _voixActuelle.value = if (i < 0) null else VoixActuelle(i + 1, voix.size, v.isNetworkConnectionRequired)
    }

    // Espace parent : passe à la voix suivante et la fait entendre.
    fun voixSuivante() {
        if (voix.isEmpty()) return
        val suivante = voix[(_voixActuelle.value?.numero ?: 0) % voix.size]
        utiliser(suivante)
        scope.launch { preferences.enregistrerVoix(suivante.name) }
        lire("Bonjour, je suis Ptilou ! Combien font sept plus cinq ?")
    }

    // Voix par Internet sans connexion : on relit avec une voix de l'appareil, sans oublier le choix.
    private fun lireHorsLigne() {
        val moteur = tts ?: return
        val choisie = moteur.voice?.takeIf { it.isNetworkConnectionRequired } ?: return
        moteur.voice = voix.firstOrNull { !it.isNetworkConnectionRequired } ?: return
        moteur.speak(dernierTexte, TextToSpeech.QUEUE_FLUSH, null, "secours")
        moteur.voice = choisie
    }

    fun lire(texte: String) {
        if (texte.isBlank()) return
        if (!pret) {
            texteEnAttente = texte
            return
        }
        dernierTexte = texte
        tts?.speak(texte, TextToSpeech.QUEUE_FLUSH, null, "lecture")
    }

    fun ouvrirInstallationVoixFrancaise() {
        val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}
