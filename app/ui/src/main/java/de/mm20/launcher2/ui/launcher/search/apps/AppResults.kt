package de.mm20.launcher2.ui.launcher.search.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LeadingIconTab
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Text
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import de.mm20.launcher2.profiles.Profile
import de.mm20.launcher2.search.Application
import de.mm20.launcher2.applications.AppCategory
import de.mm20.launcher2.ui.R
import de.mm20.launcher2.ui.launcher.search.common.grid.GridItem
import de.mm20.launcher2.ui.launcher.search.common.grid.GridResults
import de.mm20.launcher2.ui.launcher.search.common.list.ListItem
import de.mm20.launcher2.ui.launcher.search.common.list.ListResults
import de.mm20.launcher2.ui.layout.BottomReversed
import de.mm20.launcher2.ui.locals.LocalGridSettings
import java.text.Collator

fun LazyListScope.AppResults(
    onProfileSelected: (Profile) -> Unit = {},
    profiles: List<Profile> = emptyList(),
    selectedProfile: Profile? = null,
    profileStates: Map<Profile.Type, Profile.State> = emptyMap(),
    showProfileLockControls: Boolean = false,
    onProfileLockChange: ((Profile, Boolean) -> Unit)? = null,
    apps: List<Application>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    highlightedItem: Application? = null,
    columns: Int,
    reverse: Boolean,
    showList: Boolean,
    categorized: Boolean = false,
    browseAllApps: Boolean = false,
    categoryContent: (LazyListScope.() -> Unit)? = null,
    onCustomizeCategories: (() -> Unit)? = null,
    onModeSelected: (Boolean) -> Unit = {},
    layoutDirection: LayoutDirection = LayoutDirection.Ltr,
) {

    val profileIndex by derivedStateOf {
        profiles.indexOf(selectedProfile).takeIf { it >= 0 } ?: 0
    }
    val selectedProfileType by derivedStateOf {
        selectedProfile?.type ?: Profile.Type.Personal
    }

    val isProfileLocked by derivedStateOf {
        profileStates[selectedProfileType]?.locked == true
    }

    val before = if (profiles.size > 1) {
         @Composable {
            Column(
                verticalArrangement = if (reverse) Arrangement.BottomReversed else Arrangement.Top,
            ) {
                PrimaryScrollableTabRow(
                    selectedTabIndex = profileIndex,
                    containerColor = Color.Transparent,
                    edgePadding = 16.dp,
                    divider = {}
                ) {
                    for (profile in profiles) {
                        val selected = profile.type == selectedProfileType
                        LeadingIconTab(
                            selected = selected,
                            text = {
                                Text(
                                    when (profile.type) {
                                        Profile.Type.Personal -> stringResource(R.string.apps_profile_main)
                                        Profile.Type.Work -> stringResource(R.string.apps_profile_work)
                                        Profile.Type.Private -> stringResource(R.string.apps_profile_private)
                                    }
                                )
                            },
                            icon = {
                                when (profile.type) {
                                    Profile.Type.Personal -> Icon(
                                        painterResource(if (selected) R.drawable.person_24px_filled else R.drawable.person_24px),
                                        contentDescription = null
                                    )

                                    Profile.Type.Work -> Icon(
                                        painterResource(if (selected) R.drawable.enterprise_24px_filled else R.drawable.enterprise_24px),
                                        contentDescription = null
                                    )

                                    Profile.Type.Private -> Icon(
                                        painterResource(if (selected) R.drawable.encrypted_24px_filled else R.drawable.encrypted_24px),
                                        contentDescription = null
                                    )
                                }
                            },
                            onClick = {
                                onProfileSelected(profile)
                            }
                        )
                    }
                }

                if (!showList || isProfileLocked) {
                    HorizontalDivider()
                }

                if (selectedProfile != null && selectedProfile?.type != Profile.Type.Personal) {
                    if (isProfileLocked) {
                        Column(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant,
                                    MaterialTheme.shapes.small
                                )
                                .background(
                                    MaterialTheme.colorScheme.surfaceContainer,
                                    MaterialTheme.shapes.small
                                )
                                .padding(vertical = 64.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                painterResource(if (selectedProfileType == Profile.Type.Work) R.drawable.enterprise_off_48px else R.drawable.lock_48px),
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                            Text(
                                stringResource(
                                    if (selectedProfileType == Profile.Type.Work) R.string.profile_work_profile_state_locked
                                    else R.string.profile_private_profile_state_locked
                                ),
                                modifier = Modifier.padding(top = 8.dp),
                                color = MaterialTheme.colorScheme.secondary,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            if (showProfileLockControls) {
                                Button(
                                    modifier = Modifier.padding(top = 32.dp),
                                    onClick = {
                                        onProfileLockChange?.invoke(
                                            selectedProfile!!,
                                            false
                                        )
                                    },
                                    contentPadding = ButtonDefaults.TextButtonWithIconContentPadding,
                                ) {
                                    Icon(
                                        painterResource(if (selectedProfileType == Profile.Type.Work) R.drawable.enterprise_20px else R.drawable.lock_open_20px),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(end = ButtonDefaults.IconSpacing)
                                            .size(ButtonDefaults.IconSize)
                                    )
                                    Text(
                                        stringResource(
                                            if (selectedProfileType == Profile.Type.Work) R.string.profile_work_profile_action_unlock
                                            else R.string.profile_private_profile_action_unlock
                                        )
                                    )
                                }
                            }
                        }
                    } else if (showProfileLockControls) {
                        FilledTonalButton(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            onClick = {
                                onProfileLockChange?.invoke(
                                    selectedProfile,
                                    true
                                )
                            },
                            contentPadding = ButtonDefaults.TextButtonWithIconContentPadding,
                        ) {
                            Icon(
                                painterResource(if (selectedProfileType == Profile.Type.Work) R.drawable.enterprise_off_20px else R.drawable.lock_20px),
                                contentDescription = null,
                                modifier = Modifier
                                    .padding(end = ButtonDefaults.IconSpacing)
                                    .size(ButtonDefaults.IconSize)
                            )
                            Text(
                                stringResource(
                                    if (selectedProfileType == Profile.Type.Work) R.string.profile_work_profile_action_lock
                                    else R.string.profile_private_profile_action_lock
                                )
                            )
                        }
                    }
                }
            }
        }
    } else null
    if (browseAllApps && !reverse) {
        before?.let { content -> item(key = "apps-profile-controls") { content() } }
        item(key = "apps-browse-tabs") {
            BrowseTabs(categorized, onModeSelected, onCustomizeCategories)
        }
    }
    if (categorized) {
        if (!isProfileLocked) {
            categoryContent?.invoke(this)
        }
        if (browseAllApps && reverse) {
            addBrowseControls(before, categorized, onModeSelected, onCustomizeCategories)
        }
    } else if (showList) {
        val sortedApps = if (browseAllApps) sortApps(apps) else apps
        val displayedApps = if (browseAllApps && reverse) sortedApps.asReversed() else sortedApps
        ListResults(
            key = "apps",
            items = if (isProfileLocked) emptyList() else displayedApps,
            before = if (browseAllApps) null else before?.let { { it() } },
            selectedIndex = selectedIndex,
            itemContent = { app, showDetails, index ->
                ListItem(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (browseAllApps) Modifier.browseSwipe(onModeSelected, layoutDirection) else Modifier),
                    item = app,
                    showDetails = showDetails,
                    onShowDetails = { onSelect(if(it) index else -1) },
                    highlight = highlightedItem?.key == app.key
                )
            },
            reverse = reverse,
        )
        if (browseAllApps && reverse) {
            addBrowseControls(before, categorized = false, onModeSelected = onModeSelected)
        }
    } else {
        val displayedApps = if (browseAllApps) sortApps(apps) else apps
        GridResults(
            key = "apps",
            items = if (isProfileLocked) emptyList() else displayedApps,
            before = if (browseAllApps) null else before,
            itemContent = { app ->
                if (browseAllApps) {
                    Box(Modifier.browseSwipe(onModeSelected, layoutDirection)) {
                        GridItem(item = app, showLabels = LocalGridSettings.current.showLabels, highlight = app.key == highlightedItem?.key)
                    }
                } else {
                    GridItem(item = app, showLabels = LocalGridSettings.current.showLabels, highlight = app.key == highlightedItem?.key)
                }
            },
            reverse = reverse,
            columns = columns,
            preserveItemOrderInReverse = browseAllApps,
        )
        if (browseAllApps && reverse) {
            addBrowseControls(before, categorized = false, onModeSelected = onModeSelected)
        }
    }

}

private fun LazyListScope.addBrowseControls(
    before: (@Composable () -> Unit)?,
    categorized: Boolean,
    onModeSelected: (Boolean) -> Unit,
    onCustomizeCategories: (() -> Unit)? = null,
) {
    item(key = "apps-browse-tabs") {
        BrowseTabs(categorized, onModeSelected, onCustomizeCategories)
    }
    before?.let { content -> item(key = "apps-profile-controls") { content() } }
}

@Composable
private fun BrowseTabs(
    categorized: Boolean,
    onModeSelected: (Boolean) -> Unit,
    onCustomizeCategories: (() -> Unit)?,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        PrimaryScrollableTabRow(
            selectedTabIndex = if (categorized) 0 else 1,
            modifier = Modifier.weight(1f),
            containerColor = Color.Transparent,
            edgePadding = 16.dp,
            divider = {},
        ) {
            Tab(
                selected = categorized,
                onClick = { onModeSelected(true) },
                text = { Text(stringResource(R.string.apps_view_categories)) },
            )
            Tab(
                selected = !categorized,
                onClick = { onModeSelected(false) },
                text = { Text(stringResource(R.string.apps_view_az)) },
            )
        }
        if (categorized && onCustomizeCategories != null) {
            IconButton(onClick = onCustomizeCategories) {
                Icon(
                    painterResource(R.drawable.settings_24px),
                    contentDescription = stringResource(R.string.apps_customize_categories),
                )
            }
        }
    }
}

internal fun Modifier.browseSwipe(onModeSelected: (Boolean) -> Unit, layoutDirection: LayoutDirection): Modifier = pointerInput(layoutDirection, onModeSelected) {
    var distance = 0f
    val threshold = viewConfiguration.touchSlop * 4
    detectHorizontalDragGestures(
        onHorizontalDrag = { _, amount -> distance += amount },
        onDragEnd = {
            val towardCategories = if (layoutDirection == LayoutDirection.Ltr) distance > threshold else distance < -threshold
            val towardAz = if (layoutDirection == LayoutDirection.Ltr) distance < -threshold else distance > threshold
            if (towardCategories) onModeSelected(true)
            else if (towardAz) onModeSelected(false)
            distance = 0f
        },
        onDragCancel = { distance = 0f },
    )
}

internal fun AppCategory.titleResource(): Int = when (this) {
    AppCategory.SOCIAL -> R.string.apps_category_social
    AppCategory.GAMES -> R.string.apps_category_games
    AppCategory.ENTERTAINMENT -> R.string.apps_category_entertainment
    AppCategory.CREATIVITY -> R.string.apps_category_creativity
    AppCategory.PRODUCTIVITY -> R.string.apps_category_productivity
    AppCategory.FINANCE -> R.string.apps_category_finance
    AppCategory.SHOPPING -> R.string.apps_category_shopping
    AppCategory.TRAVEL_MAPS -> R.string.apps_category_travel_maps
    AppCategory.NEWS -> R.string.apps_category_news
    AppCategory.UTILITIES -> R.string.apps_category_utilities
    AppCategory.OTHER -> R.string.apps_category_other
}

internal fun sortApps(
    apps: List<Application>,
    locale: java.util.Locale = java.util.Locale.getDefault(),
): List<Application> {
    val collator = Collator.getInstance(locale).apply { strength = Collator.SECONDARY }
    return apps.sortedWith { a, b ->
        collator.compare(a.labelOverride ?: a.label, b.labelOverride ?: b.label)
    }
}

internal fun orderedAppCategories(savedOrder: List<String>): List<AppCategory> {
    val categoriesByName = AppCategory.entries.associateBy { it.name }
    return (savedOrder.mapNotNull(categoriesByName::get) + AppCategory.entries).distinct()
}
