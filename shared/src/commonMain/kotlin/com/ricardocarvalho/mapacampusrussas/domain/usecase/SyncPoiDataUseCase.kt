package com.ricardocarvalho.mapacampusrussas.domain.usecase

import com.ricardocarvalho.mapacampusrussas.domain.PoiRepository

/** Dispara a sincronização do catálogo local com o Supabase. */
class SyncPoiDataUseCase(
    private val repository: PoiRepository
) {
    suspend operator fun invoke(): Result<Unit> = repository.syncWithRemote()
}
