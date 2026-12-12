package de.mm20.launcher2.ui.launcher.search.apps

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import de.mm20.launcher2.applications.AppCategory
import de.mm20.launcher2.preferences.ui.AppCategorySettings
import de.mm20.launcher2.preferences.ui.CategoryDisplaySize
import de.mm20.launcher2.search.Application
import de.mm20.launcher2.ui.R
import de.mm20.launcher2.ui.component.DismissableBottomSheet
import de.mm20.launcher2.ui.component.LauncherCard
import de.mm20.launcher2.ui.launcher.search.common.grid.GridItem
import de.mm20.launcher2.ui.locals.LocalGridSettings

data class AppCategoryCardData(val category: AppCategory, val apps: List<Application>)

fun LazyListScope.AppCategoryCards(
    cards: List<AppCategoryCardData>,
    settings: AppCategorySettings,
    columns: Int,
    reverse: Boolean,
    swipeModifier: Modifier,
    onOpenCategory: (AppCategory) -> Unit,
) {
    val count = columns.coerceIn(1, 3)
    val rows = cards.chunked(count).let { if (reverse) it.reversed() else it }
    rows.forEach { row ->
        item(key = "app-category-row-${row.first().category.name}") {
            Row(
                modifier = swipeModifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { card ->
                    Box(Modifier.weight(1f)) {
                        CategoryCard(card, settings, onOpenCategory)
                    }
                }
                repeat(count - row.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryCard(
    card: AppCategoryCardData,
    settings: AppCategorySettings,
    onOpenCategory: (AppCategory) -> Unit,
) {
    val iconSize = when (settings.iconSize) {
        CategoryDisplaySize.SMALL -> 32
        CategoryDisplaySize.MEDIUM -> 44
        CategoryDisplaySize.LARGE -> 56
    }
    val previewCount = settings.previewCount.coerceIn(2, 8)
    val cardPadding = when (settings.cardSize) {
        CategoryDisplaySize.SMALL -> 8.dp
        CategoryDisplaySize.MEDIUM -> 12.dp
        CategoryDisplaySize.LARGE -> 16.dp
    }
    LauncherCard(
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button) { onOpenCategory(card.category) },
    ) {
        Column(Modifier.fillMaxWidth().padding(cardPadding)) {
            Text(
                text = stringResource(card.category.titleResource()),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            )
            val gridSettings = LocalGridSettings.current.copy(iconSize = iconSize, showLabels = settings.showLabels)
            CompositionLocalProvider(LocalGridSettings provides gridSettings) {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val minItemWidth = (iconSize + if (settings.showLabels) 24 else 16).dp
                    val itemsPerRow = (maxWidth / minItemWidth).toInt().coerceAtLeast(1)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalArrangement = Arrangement.Center,
                        maxItemsInEachRow = itemsPerRow,
                    ) {
                        card.apps.take(previewCount).forEach { app ->
                            GridItem(
                                modifier = Modifier.width(minItemWidth),
                                item = app,
                                showLabels = settings.showLabels,
                                labelMaxLines = 1,
                                viewModelScopeKey = "category-preview-${app.componentName.className}",
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppCategoryDetailsSheet(
    category: AppCategory,
    apps: List<Application>,
    onDismiss: () -> Unit,
) {
    DismissableBottomSheet(expanded = true, onDismissRequest = onDismiss) {
        val gridSettings = LocalGridSettings.current
        LazyVerticalGrid(
            columns = GridCells.Fixed(gridSettings.columnCount.coerceIn(1, 6)),
            modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(category.titleResource())) },
                    actions = {
                        FilledTonalIconButton(onClick = onDismiss) {
                            Icon(painterResource(R.drawable.close_24px), stringResource(R.string.close))
                        }
                    },
                )
            }
            items(apps, key = { "${it.key}:${it.componentName}" }) { app ->
                GridItem(
                    item = app,
                    showLabels = gridSettings.showLabels,
                    viewModelScopeKey = "category-detail-${app.componentName.className}",
                )
            }
        }
    }
}
