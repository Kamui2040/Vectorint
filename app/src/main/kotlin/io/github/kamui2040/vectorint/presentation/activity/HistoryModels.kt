package io.github.kamui2040.vectorint.presentation.activity

import io.github.kamui2040.vectorint.core.ActivityId
import io.github.kamui2040.vectorint.core.CategoryId
import io.github.kamui2040.vectorint.core.CustomCategory
import io.github.kamui2040.vectorint.core.Direction
import java.time.LocalDate

internal sealed interface ActivityHistoryUiState {
    data object Loading : ActivityHistoryUiState

    data object Empty : ActivityHistoryUiState

    data class Ready(
        val items: List<ActivityHistoryItemUi>,
        val customCategories: List<CustomCategory> = emptyList(),
    ) : ActivityHistoryUiState

    data object LoadFailed : ActivityHistoryUiState
}

internal data class ActivityHistoryItemUi(
    val id: ActivityId,
    val name: String,
    val direction: Direction,
    val amount: String,
    val timing: ActivityTimingUi,
    val accountName: String = "Main",
    val categoryId: CategoryId? = null,
    val tags: List<String> = emptyList(),
    val dateStart: LocalDate? = null,
    val dateEnd: LocalDate? = dateStart,
)

internal sealed interface ActivityTimingUi {
    data class PlannedDate(
        val date: String,
    ) : ActivityTimingUi

    data class PlannedMonth(
        val month: String,
    ) : ActivityTimingUi

    data class ConfirmedDate(
        val date: String,
    ) : ActivityTimingUi
}
