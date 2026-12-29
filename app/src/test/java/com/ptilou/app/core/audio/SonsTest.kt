package com.ptilou.app.core.audio

import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class SonsTest {
    // Ni silence, ni saturation, ni clic au début ou à la fin.
    @Test
    fun sonsPropres() {
        for (son in listOf(xylophone(BONNE_REPONSE), xylophone(ENCOURAGEMENT), xylophone(RECOMPENSE), bulle())) {
            val max = son.maxOf { abs(it.toInt()) }
            assertTrue("volume $max", max in 15000..20000)
            assertTrue(abs(son.first().toInt()) < 300 && abs(son.last().toInt()) < 300)
        }
    }
}
