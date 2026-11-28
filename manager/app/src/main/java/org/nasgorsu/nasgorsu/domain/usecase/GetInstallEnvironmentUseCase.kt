package org.nasgorsu.nasgorsu.domain.usecase

import org.nasgorsu.nasgorsu.data.flash.FlashRepository
import org.nasgorsu.nasgorsu.domain.model.InstallEnvironment

class GetInstallEnvironmentUseCase(
    private val repository: FlashRepository,
) {
    fun cached(): InstallEnvironment? = repository.installEnvironment.value

    suspend operator fun invoke(forceRefresh: Boolean = false) = repository.getInstallEnvironment(forceRefresh)
}
