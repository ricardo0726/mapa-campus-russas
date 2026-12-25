package com.ricardocarvalho.mapacampusrussas.sync

import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.NetworkType
import androidx.work.WorkManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test
import org.koin.core.context.GlobalContext
import java.util.concurrent.TimeUnit

class CatalogSyncTest {
    @Test
    fun monitorEmitsCurrentConnectivityOnEachSubscription() = runBlocking {
        val monitor = GlobalContext.get().get<NetworkMonitor>()
        repeat(2) {
            val online = withTimeout(5000) { monitor.online.first() }
            assertEquals(monitor.isOnline(), online)
        }
    }

    @Test
    fun repeatedSchedulingKeepsOneDailyJobWithNetworkConstraint() {
        val scheduler = GlobalContext.get().get<CatalogSyncScheduler>()
        val work = WorkManager.getInstance(InstrumentationRegistry.getInstrumentation().targetContext)
        fun periodic() = work.getWorkInfosForUniqueWork(CatalogSyncScheduler.PERIODIC)
            .get(10, TimeUnit.SECONDS).single { !it.state.isFinished }

        scheduler.schedulePeriodic().result.get(10, TimeUnit.SECONDS)
        val first = periodic()
        scheduler.schedulePeriodic().result.get(10, TimeUnit.SECONDS)
        val second = periodic()
        assertEquals(first.id, second.id)
        assertEquals(NetworkType.CONNECTED, second.constraints.requiredNetworkType)
        assertEquals(TimeUnit.HOURS.toMillis(24), second.periodicityInfo!!.repeatIntervalMillis)
    }
}
