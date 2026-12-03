package io.github.kamui2040.vectorint.presentation.activity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.kamui2040.vectorint.R
import io.github.kamui2040.vectorint.core.CategoryId
import io.github.kamui2040.vectorint.core.CustomCategory
import io.github.kamui2040.vectorint.core.Direction
import io.github.kamui2040.vectorint.core.PredefinedCategory
import io.github.kamui2040.vectorint.presentation.category.categoryInfo
import io.github.kamui2040.vectorint.presentation.format.RegionalFormatter
import io.github.kamui2040.vectorint.presentation.recurring.RecurringDatePickerDialog
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HistoryFilterControls(
    filters: HistoryFilters,
    items: List<ActivityHistoryItemUi>,
    customCategories: List<CustomCategory>,
    onChange: (HistoryFilters) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var categoryMenu by rememberSaveable { mutableStateOf(false) }
    var dateField by rememberSaveable { mutableStateOf<String?>(null) }
    val categoryLabel = when (val key = filters.categoryKey) {
        null -> stringResource(R.string.history_all_categories)
        "" -> stringResource(R.string.category_other)
        else -> categoryInfo(CategoryId(key), customCategories).name
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { expanded = !expanded }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.history_filters))
                Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null)
            }
            if (filters != HistoryFilters()) {
                TextButton(onClick = { onChange(HistoryFilters()) }) {
                    Text(stringResource(R.string.history_reset))
                }
            }
        }
        if (expanded) {
            Text(stringResource(R.string.category_section), style = MaterialTheme.typography.titleSmall)
            Box {
                OutlinedButton(onClick = { categoryMenu = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(categoryLabel)
                }
                DropdownMenu(
                    expanded = categoryMenu,
                    onDismissRequest = { categoryMenu = false },
                    modifier = Modifier.heightIn(max = 360.dp),
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.history_all_categories)) },
                        onClick = {
                            onChange(filters.copy(categoryKey = null))
                            categoryMenu = false
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.category_other)) },
                        onClick = {
                            onChange(filters.copy(categoryKey = ""))
                            categoryMenu = false
                        },
                    )
                    val categoryIds = PredefinedCategory.entries.filter { it.parentId == null }.flatMap { parent ->
                        listOf(parent.id) + PredefinedCategory.childrenOf(parent.id).map { it.id }
                    } + customCategories.map { it.id }
                    categoryIds.forEach { id ->
                        DropdownMenuItem(
                            text = { Text(categoryInfo(id, customCategories).name) },
                            onClick = {
                                onChange(filters.copy(categoryKey = id.value))
                                categoryMenu = false
                            },
                        )
                    }
                }
            }
            Text(stringResource(R.string.activity_direction), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = filters.direction == null,
                    onClick = { onChange(filters.copy(direction = null)) },
                    label = { Text(stringResource(R.string.history_all_directions)) },
                )
                Direction.entries.forEach { direction ->
                    FilterChip(
                        selected = filters.direction == direction,
                        onClick = { onChange(filters.copy(direction = direction)) },
                        label = {
                            Text(
                                stringResource(
                                    if (direction == Direction.EXPENSE) R.string.activity_expense else R.string.activity_income,
                                ),
                            )
                        },
                    )
                }
            }
            Text(stringResource(R.string.recurring_date_range), style = MaterialTheme.typography.titleSmall)
            Text(stringResource(R.string.history_date_help), style = MaterialTheme.typography.bodySmall)
            HistoryDateField(
                label = stringResource(R.string.history_from),
                date = filters.from,
                onSelect = { dateField = "from" },
                onClear = { onChange(filters.copy(from = null)) },
            )
            HistoryDateField(
                label = stringResource(R.string.history_to),
                date = filters.to,
                onSelect = { dateField = "to" },
                onClear = { onChange(filters.copy(to = null)) },
            )
            if (!filters.validRange) {
                Text(
                    stringResource(R.string.history_invalid_range),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            Text(stringResource(R.string.history_tag_filter), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = filters.tags.isEmpty(),
                    onClick = { onChange(filters.copy(tags = emptySet())) },
                    label = { Text(stringResource(R.string.history_all_tags)) },
                )
                (items.flatMap { it.tags }.toSet() + filters.tags).sorted().forEach { tag ->
                    FilterChip(
                        selected = tag in filters.tags,
                        onClick = {
                            val tags = if (tag in filters.tags) filters.tags - tag else filters.tags + tag
                            onChange(filters.copy(tags = tags))
                        },
                        label = { Text(tag) },
                    )
                }
            }
        }
    }
    dateField?.let { field ->
        RecurringDatePickerDialog(
            initialDate = (if (field == "from") filters.from else filters.to) ?: LocalDate.now(),
            onDismiss = { dateField = null },
            onDateSelected = { date ->
                onChange(if (field == "from") filters.copy(from = date) else filters.copy(to = date))
                dateField = null
            },
        )
    }
}

@Composable
private fun HistoryDateField(
    label: String,
    date: LocalDate?,
    onSelect: () -> Unit,
    onClear: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onSelect, modifier = Modifier.weight(1f)) {
            val value = date?.let { RegionalFormatter().formatDate(it) } ?: stringResource(R.string.history_any_date)
            Text("$label: $value")
        }
        if (date != null) {
            TextButton(onClick = onClear) {
                Text(stringResource(R.string.history_any_date))
            }
        }
    }
}
