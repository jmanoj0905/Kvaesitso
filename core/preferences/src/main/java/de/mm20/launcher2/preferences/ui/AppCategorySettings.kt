package de.mm20.launcher2.preferences.ui

import kotlinx.serialization.Serializable

@Serializable
data class AppCategorySettings(
    val columns: Int = 2,
    val cardSize: CategoryDisplaySize = CategoryDisplaySize.MEDIUM,
    val iconSize: CategoryDisplaySize = CategoryDisplaySize.MEDIUM,
    val previewCount: Int = 4,
    val showLabels: Boolean = true,
    val sort: CategoryPreviewSort = CategoryPreviewSort.ALPHABETICAL,
    val order: List<String> = emptyList(),
) {
    internal fun sanitized() = copy(
        columns = columns.coerceIn(1, 3),
        previewCount = previewCount.coerceIn(2, 8),
        order = order.filter(String::isNotBlank).distinct(),
    )
}

@Serializable
enum class CategoryDisplaySize { SMALL, MEDIUM, LARGE }

@Serializable
enum class CategoryPreviewSort { ALPHABETICAL, MOST_USED }
