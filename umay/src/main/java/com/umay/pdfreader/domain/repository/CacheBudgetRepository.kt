package com.umay.pdfreader.domain.repository

import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import com.umay.pdfreader.weather.*
import com.umay.pdfreader.prayer.*
import com.umay.pdfreader.vault.*
import com.umay.pdfreader.shelf.*
import com.umay.pdfreader.ai.*
import com.umay.pdfreader.tts.*
import com.umay.pdfreader.*

import java.io.File

/**
 * v5.2 (ADIM C temizliği) — Önbellek bütçesi (100 MB) domain sözleşmesi.
 * Altında yatan: CacheKeeper.
 */
interface CacheBudgetRepository {

    /** Bütçe tavanı (bayt). */
    val maxBytes: Long

    /** Önekli dosyaları bütçe içinde tutar; kalan toplam boyutu döndürür. */
    fun trim(dir: File?, prefix: String): Long

    /** Bayt → okunabilir metin ("42.3 MB") — locale-bağımsız. */
    fun human(bytes: Long): String
}
