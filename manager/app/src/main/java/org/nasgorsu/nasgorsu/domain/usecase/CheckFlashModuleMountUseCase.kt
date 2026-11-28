package org.nasgorsu.nasgorsu.domain.usecase

import org.nasgorsu.nasgorsu.data.flash.FlashRepository

class CheckFlashModuleMountUseCase(private val repository: FlashRepository) {
    suspend operator fun invoke(uri: String) = repository.moduleNeedsMount(uri)
}
