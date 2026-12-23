package com.ricardocarvalho.mapacampusrussas.domain.usecase

import com.ricardocarvalho.mapacampusrussas.domain.model.Poi
import com.ricardocarvalho.mapacampusrussas.domain.PoiRepository
import kotlinx.coroutines.flow.Flow

/** Retorna todos os POIs do catálogo, usados para desenhar os marcadores do mapa. */
class GetPoisUseCase(
    private val repository: PoiRepository
) {
    operator fun invoke(): Flow<List<Poi>> = repository.observePois()
}
