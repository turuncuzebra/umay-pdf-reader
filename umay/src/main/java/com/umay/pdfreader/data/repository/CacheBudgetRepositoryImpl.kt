package com.umay.pdfreader.data.repository

import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import com.umay.pdfreader.weather.*
import com.umay.pdfreader.prayer.*
import com.umay.pdfreader.vault.*
import com.umay.pdfreader.shelf.*
import com.umay.pdfreader.ai.*
import com.umay.pdfreader.tts.*
import com.umay.pdfreader.*

import com.umay.pdfreader.data.CacheKeeper
import com.umay.pdfreader.domain.repository.CacheBudgetRepository
import java.io.File

/**
 * v5.2 — CacheBudgetRepository uygulaması: CacheKeeper ince sarmalayıcısı.
 */
class CacheBudgetRepositoryImpl : CacheBudgetRepository {

    override val maxBytes: Long get() = CacheKeeper.MAX_CACHE_BYTES

    override fun trim(dir: File?, prefix: String): Long =
        CacheKeeper.trim(dir, prefix)

    override fun human(bytes: Long): String = CacheKeeper.human(bytes)
}
