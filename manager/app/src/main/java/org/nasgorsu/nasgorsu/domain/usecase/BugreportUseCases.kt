package org.nasgorsu.nasgorsu.domain.usecase

import java.io.File
import org.nasgorsu.nasgorsu.data.logging.BugreportRepository

class GenerateBugreportUseCase(
    private val repository: BugreportRepository,
) {
    operator fun invoke(): File = repository.create()
}
