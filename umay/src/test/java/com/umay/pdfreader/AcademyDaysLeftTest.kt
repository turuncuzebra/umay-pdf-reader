package com.umay.pdfreader

import com.umay.pdfreader.*
import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

/**
 * v48 (ONARIM) — Yıl sınırını aşan geri sayım hatası.
 * Eski formül `yıl*1000 + yılınGünü` 4 Oca 2027 için "656 gün" veriyordu.
 */
class AcademyDaysLeftTest {

    private fun at(year: Int, month0: Int, day: Int, hour: Int = 9): Long =
        Calendar.getInstance().apply {
            clear()
            set(year, month0, day, hour, 0, 0)
        }.timeInMillis

    @Test
    fun yilSiniriAsilirkenGunSayisiDogru() {
        val now = at(2026, Calendar.DECEMBER, 14)
        val exam = at(2027, Calendar.JANUARY, 4)
        assertEquals(21, Academy.daysLeft(exam, now))
    }

    @Test
    fun ayniGunSifir() {
        val now = at(2026, Calendar.DECEMBER, 14, 8)
        val exam = at(2026, Calendar.DECEMBER, 14, 17)
        assertEquals(0, Academy.daysLeft(exam, now))
    }

    @Test
    fun dunEksiBir() {
        val now = at(2026, Calendar.DECEMBER, 14)
        val dun = at(2026, Calendar.DECEMBER, 13)
        assertEquals(-1, Academy.daysLeft(dun, now))
    }

    @Test
    fun uzunAralikDogru() {
        val now = at(2026, Calendar.DECEMBER, 14)
        val sonra = at(2028, Calendar.JANUARY, 4)
        assertEquals(386, Academy.daysLeft(sonra, now))
    }
}
