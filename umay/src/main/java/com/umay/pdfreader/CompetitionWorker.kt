package com.umay.pdfreader

import com.umay.pdfreader.*
import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * v58 (12.6) — Proje yarışmalarını günde bir kez tazeler.
 *
 * Kaynak: `BuildConfig.COMPETITION_FEED_URL` (JSON). Adres boşsa işçi
 * kurulmaz; uygulama sabit listeyle çalışır. Ağ yoksa iş bekler
 * (`NetworkType.CONNECTED`), kota/veri harcaması olmaz.
 */
class CompetitionWorker(ctx: Context, params: WorkerParameters) :
    CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            CompetitionFeed.loadCached(applicationContext)
            val n = CompetitionFeed.refresh(applicationContext)
            if (n < 0) Result.retry() else Result.success()
        } catch (t: Throwable) {
            BookStore.logError(applicationContext, "CompetitionWorker", t)
            Result.retry()
        }
    }

    companion object {
        private const val NAME = "umay_competitions"

        fun schedule(ctx: Context) {
            if (!CompetitionFeed.configured) return
            try {
                val req = PeriodicWorkRequestBuilder<CompetitionWorker>(24, TimeUnit.HOURS)
                    .setConstraints(
                        Constraints.Builder()
                            .setRequiredNetworkType(NetworkType.CONNECTED)
                            .build()
                    )
                    .build()
                WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(
                    NAME, ExistingPeriodicWorkPolicy.KEEP, req
                )
            } catch (t: Throwable) {
                BookStore.logError(ctx, "CompetitionWorker.schedule", t)
            }
        }
    }
}
