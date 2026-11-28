package org.nasgorsu.nasgorsu.ui.component

import androidx.compose.runtime.Composable
import org.nasgorsu.nasgorsu.domain.model.KernelStatus

@Composable
inline fun KsuIsValid(
    status: KernelStatus,
    content: @Composable () -> Unit,
) {
    if (status.isFullFeatured) {
        content()
    }
}
