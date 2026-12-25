package com.ricardocarvalho.mapacampusrussas.domain

import kotlin.time.Duration.Companion.hours

object SyncPolicy {
    val interval = 24.hours

    fun isDue(lastSuccess: Long?, now: Long): Boolean =
        lastSuccess == null || lastSuccess <= 0 || lastSuccess > now ||
            now - lastSuccess >= interval.inWholeMilliseconds
}
