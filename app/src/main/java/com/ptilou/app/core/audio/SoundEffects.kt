package com.ptilou.app.core.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

internal const val ECHANTILLONS_PAR_S = 22050

// Une lame de xylophone : fréquence (Hz) et moment où on la frappe (ms).
internal data class Note(val frequence: Double, val debutMs: Int, val force: Double = 1.0)

private const val SOL4 = 392.0
private const val LA4 = 440.0
private const val DO5 = 523.25
private const val MI5 = 659.25
private const val SOL5 = 783.99
private const val LA5 = 880.0
private const val DO6 = 1046.5

internal val BONNE_REPONSE = listOf(Note(DO5, 0), Note(MI5, 90), Note(SOL5, 180))
// Deux notes douces qui montent : jamais un buzzer, l'enfant ne doit pas se sentir « puni ».
internal val ENCOURAGEMENT = listOf(Note(SOL4, 0, 0.6), Note(LA4, 170, 0.6))
internal val RECOMPENSE = listOf(
    Note(DO5, 0), Note(MI5, 110), Note(SOL5, 220), Note(LA5, 330), Note(SOL5, 440),
    Note(DO5, 600, 0.8), Note(MI5, 600, 0.8), Note(SOL5, 600, 0.8), Note(DO6, 600)
)

// Chaque note est une sinusoïde qui s'éteint, avec un partiel aigu très bref (le « toc » de
// la mailloche). L'attaque de 4 ms évite un claquement.
internal fun xylophone(notes: List<Note>): ShortArray {
    val total = (notes.maxOf { it.debutMs } + 600) * ECHANTILLONS_PAR_S / 1000
    val mix = DoubleArray(total)
    for (n in notes) {
        val debut = n.debutMs * ECHANTILLONS_PAR_S / 1000
        for (i in debut until total) {
            val t = (i - debut).toDouble() / ECHANTILLONS_PAR_S
            val w = 2 * PI * n.frequence * t
            mix[i] += n.force * minOf(1.0, t / 0.004) *
                (sin(w) * exp(-7 * t) + 0.25 * sin(4 * w) * exp(-30 * t))
        }
    }
    return normaliser(mix)
}

// Bulle qui éclate : un « bloup » court dont la hauteur grimpe.
internal fun bulle(): ShortArray {
    val total = ECHANTILLONS_PAR_S * 130 / 1000
    var phase = 0.0
    return normaliser(DoubleArray(total) { i ->
        val t = i.toDouble() / ECHANTILLONS_PAR_S
        phase += 2 * PI * (380 + 5200 * t) / ECHANTILLONS_PAR_S
        sin(phase) * minOf(1.0, t / 0.004) * exp(-28 * t)
    })
}

private fun normaliser(mix: DoubleArray): ShortArray {
    val max = mix.maxOf { kotlin.math.abs(it) }
    val fondu = ECHANTILLONS_PAR_S / 50 // 20 ms : pas de clic à la fin
    return ShortArray(mix.size) { i ->
        (mix[i] / max * 0.55 * minOf(1.0, (mix.size - 1 - i).toDouble() / fondu) * Short.MAX_VALUE).toInt().toShort()
    }
}

// Sons calculés dans l'appli : aucun fichier audio à embarquer, aucune licence à gérer.
object SoundEffects {
    private val bonneReponse by lazy { piste(xylophone(BONNE_REPONSE)) }
    private val encouragement by lazy { piste(xylophone(ENCOURAGEMENT)) }
    private val recompense by lazy { piste(xylophone(RECOMPENSE)) }
    private val bulle by lazy { piste(bulle()) }

    fun jouerBonneReponse() = jouer { bonneReponse }
    fun jouerEncouragement() = jouer { encouragement }
    fun jouerRecompense() = jouer { recompense }
    fun jouerBulle() = jouer { bulle }

    private fun piste(son: ShortArray) = AudioTrack.Builder()
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .setAudioFormat(
            AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(ECHANTILLONS_PAR_S)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
        )
        .setTransferMode(AudioTrack.MODE_STATIC)
        .setBufferSizeInBytes(son.size * 2)
        .build()
        .apply { write(son, 0, son.size) }

    // Si l'appareil refuse la piste : pas de son, mais pas de plantage.
    private fun jouer(piste: () -> AudioTrack) {
        runCatching {
            piste().run {
                stop()
                reloadStaticData()
                play()
            }
        }
    }
}
