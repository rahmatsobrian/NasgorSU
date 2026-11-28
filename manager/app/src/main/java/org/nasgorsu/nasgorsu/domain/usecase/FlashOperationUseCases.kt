package org.nasgorsu.nasgorsu.domain.usecase

import org.nasgorsu.nasgorsu.data.flash.FlashRepository
import org.nasgorsu.nasgorsu.domain.model.FlashOperation

class ExecuteFlashOperationUseCase(private val repository: FlashRepository) {
    operator fun invoke(operation: FlashOperation) = repository.execute(operation)
}
