package de.mm20.launcher2.badges.providers

import de.mm20.launcher2.badges.Badge
import de.mm20.launcher2.notifications.NotificationRepository
import de.mm20.launcher2.search.Application
import de.mm20.launcher2.search.Searchable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

internal class NotificationBadgeProvider(scope: CoroutineScope) : BadgeProvider, KoinComponent {
    // Scan each notification batch once for all visible apps, including duplicate
    // icons in Favorites and the app browser.
    private val badges = get<NotificationRepository>().notifications.map { notifications ->
        notifications.asSequence().filter { it.canShowBadge }.groupBy { it.packageName }
            .mapValues { (_, items) ->
                var count = 0
                var progressSum = 0.0
                var progressCount = 0
                for (item in items) {
                    if (!item.isGroupSummary) count += item.number
                    val progress = item.progress ?: continue
                    val max = item.progressMax ?: continue
                    progressSum += progress.toFloat() / max
                    progressCount++
                }
                Badge(
                    number = count,
                    progress = if (progressCount > 0) progressSum.toFloat() / progressCount else null,
                )
            }
    }.distinctUntilChanged().shareIn(scope, SharingStarted.WhileSubscribed(replayExpirationMillis = 0), 1)

    override fun getBadge(searchable: Searchable): Flow<Badge?> {
        if (searchable !is Application) return flowOf(null)
        val packageName = searchable.componentName.packageName
        return badges.map { it[packageName] }.distinctUntilChanged()
    }
}
