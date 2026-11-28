package org.nasgorsu.nasgorsu.domain.usecase

import org.nasgorsu.nasgorsu.data.application.ApplicationControlRepository

class RebootUseCase(
    private val repository: ApplicationControlRepository,
) {
    suspend operator fun invoke(reason: String = "") = repository.reboot(reason)
}
