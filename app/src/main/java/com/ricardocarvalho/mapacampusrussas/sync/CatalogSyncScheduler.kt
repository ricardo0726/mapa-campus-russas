package com.ricardocarvalho.mapacampusrussas.sync

import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.Operation
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.ricardocarvalho.mapacampusrussas.domain.SyncPolicy
import java.util.concurrent.TimeUnit

class CatalogSyncScheduler(private val work: WorkManager) {
    private val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    fun schedulePeriodic(): Operation {
        val hours = SyncPolicy.interval.inWholeHours
        val request = PeriodicWorkRequestBuilder<PoiSyncWorker>(hours, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()
        return work.enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    fun requestCheck() {
        val request = OneTimeWorkRequestBuilder<PoiSyncWorker>()
            .setConstraints(constraints)
            .build()
        work.enqueueUniqueWork(ON_OPEN, ExistingWorkPolicy.KEEP, request)
    }

    companion object {
        const val PERIODIC = "catalog.periodic"
        const val ON_OPEN = "catalog.on-open"
    }
}
