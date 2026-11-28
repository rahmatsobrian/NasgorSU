package org.nasgorsu.nasgorsu.domain.usecase

import org.nasgorsu.nasgorsu.data.startup.StartupRepository

class ObserveStartupStateUseCase(
    private val repository: StartupRepository,
) {
    operator fun invoke() = repository.state
}
