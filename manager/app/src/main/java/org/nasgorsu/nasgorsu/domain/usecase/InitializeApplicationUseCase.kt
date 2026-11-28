package org.nasgorsu.nasgorsu.domain.usecase

import org.nasgorsu.nasgorsu.data.AppSettingsRepository
import org.nasgorsu.nasgorsu.data.startup.ApplicationInitializationRepository
import org.nasgorsu.nasgorsu.data.startup.StartupRepository

class InitializeApplicationUseCase(
    private val settingsRepository: AppSettingsRepository,
    private val startupRepository: StartupRepository,
    private val initializationRepository: ApplicationInitializationRepository,
) {
    suspend operator fun invoke() {
        runCatching {
            settingsRepository.preload()
            initializationRepository.initialize()
        }.onSuccess {
            startupRepository.markReady()
        }.onFailure { error ->
            startupRepository.markFailed(error)
        }
    }
}
