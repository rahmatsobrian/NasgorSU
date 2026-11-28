package org.nasgorsu.nasgorsu.domain.usecase

import org.nasgorsu.nasgorsu.data.susfs.SuSFSRepository

class GetSuSFSStatusUseCase(private val repository: SuSFSRepository) {
    suspend operator fun invoke() = repository.getStatus()
}
