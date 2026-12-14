package com.umay.pdfreader

import com.umay.pdfreader.*
import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import com.umay.pdfreader.weather.*
import com.umay.pdfreader.prayer.*
import com.umay.pdfreader.vault.*
import com.umay.pdfreader.shelf.*
import com.umay.pdfreader.ai.*
import com.umay.pdfreader.tts.*

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class DateMathTest {

    @Test
    fun pazartesi_sifirinci_sutun() {
        assertEquals(0, DateMath.mondayFirstColumn(Calendar.MONDAY))
    }

    @Test
    fun pazar_altinci_sutun() {
        // Eski kod (1 - 1 = 0) Pazar'ı Pazartesi sütununa koyuyordu.
        assertEquals(6, DateMath.mondayFirstColumn(Calendar.SUNDAY))
    }

    @Test
    fun cumartesi_besinci_sutun() {
        assertEquals(5, DateMath.mondayFirstColumn(Calendar.SATURDAY))
    }

    @Test
    fun tum_gunler_0_6_araliginda() {
        for (dow in 1..7) {
            val col = DateMath.mondayFirstColumn(dow)
            assert(col in 0..6) { "dow=$dow col=$col" }
        }
    }

    @Test
    fun yarin_ayni_saat() {
        // 10:00'dan yarın 09:00'a = 23 saat = 1380 dk
        assertEquals(1380, DateMath.minutesUntil(600, 1, 540))
    }

    @Test
    fun dort_gun_sonra() {
        // 10:00'dan 4 gün sonra 09:00'a = 3 tam gün + 23 saat
        assertEquals(3 * 1440 + 1380, DateMath.minutesUntil(600, 4, 540))
    }

    @Test
    fun bir_hafta_sonra() {
        assertEquals(6 * 1440 + 1380, DateMath.minutesUntil(600, 7, 540))
    }
}
