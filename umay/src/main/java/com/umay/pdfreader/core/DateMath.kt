package com.umay.pdfreader.core

import com.umay.pdfreader.*
import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*
import com.umay.pdfreader.weather.*
import com.umay.pdfreader.prayer.*
import com.umay.pdfreader.vault.*
import com.umay.pdfreader.shelf.*
import com.umay.pdfreader.ai.*
import com.umay.pdfreader.tts.*

/**
 * v46 — Takvim ve widget hesapları (saf fonksiyonlar).
 *
 * `java.util.Calendar.DAY_OF_WEEK`: Pazar = 1 ... Cumartesi = 7.
 * Uygulama haftayı Pazartesi = 0 ile çizer. Eski kod `dow - 1` yazdığı için
 * Pazar günü 1 gün kayıyordu.
 */
object DateMath {

    /** Calendar.DAY_OF_WEEK → Pazartesi=0 ... Pazar=6 */
    fun mondayFirstColumn(dayOfWeek: Int): Int = (dayOfWeek + 5) % 7

    /**
     * Bugünden `dayDelta` gün sonraki bir derse kalan dakika.
     * @param nowMinuteOfDay şu anki dakika (0..1439)
     * @param dayDelta 0 = bugün, 1 = yarın ...
     * @param slotMinuteOfDay dersin dakikası (0..1439)
     */
    fun minutesUntil(nowMinuteOfDay: Int, dayDelta: Int, slotMinuteOfDay: Int): Int =
        (24 * 60 - nowMinuteOfDay) + (dayDelta - 1) * 24 * 60 + slotMinuteOfDay
}
