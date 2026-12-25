package com.ricardocarvalho.mapacampusrussas.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ricardocarvalho.mapacampusrussas.BuildConfig
import com.ricardocarvalho.mapacampusrussas.data.remote.TemporaryCatalogException
import com.ricardocarvalho.mapacampusrussas.domain.usecase.SyncPoiDataUseCase
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.io.IOException

class PoiSyncWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params), KoinComponent {
    private val monitor: NetworkMonitor by inject()
    private val sync: SyncPoiDataUseCase by inject()

    override suspend fun doWork(): Result {
        if (BuildConfig.SUPABASE_URL.isBlank()) return Result.success()
        if (!monitor.isOnline()) return retryOrStop()
        val failure = sync(automatic = true).exceptionOrNull() ?: return Result.success()
        return when (failure) {
            is IOException, is TemporaryCatalogException -> retryOrStop()
            else -> Result.failure()
        }
    }

    private fun retryOrStop() = if (runAttemptCount < 3) Result.retry() else Result.failure()
}
