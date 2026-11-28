package org.nasgorsu.nasgorsu.domain.usecase

import org.nasgorsu.nasgorsu.data.update.ManagerUpdateRepository
import org.nasgorsu.nasgorsu.domain.model.ManagerUpdateChannel
import org.nasgorsu.nasgorsu.domain.model.ManagerUpdateInfo

class CheckManagerUpdateUseCase(
    private val repository: ManagerUpdateRepository,
) {
    suspend operator fun invoke(channel: ManagerUpdateChannel): ManagerUpdateInfo? = when (channel) {
        ManagerUpdateChannel.STABLE -> repository.checkStableUpdate()
        ManagerUpdateChannel.BETA -> repository.checkBetaUpdate()
    }
}
