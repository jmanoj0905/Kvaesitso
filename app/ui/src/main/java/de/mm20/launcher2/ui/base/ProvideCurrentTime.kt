package de.mm20.launcher2.ui.base

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.shareIn

/** Minute precision for dates, alarms and clocks that don't display seconds. */
val LocalTime = compositionLocalOf { System.currentTimeMillis() }

private val LocalSecondTicks = staticCompositionLocalOf<Flow<Long>> { secondTicks() }

private fun secondTicks() = flow {
    while (true) {
        val now = System.currentTimeMillis()
        emit(now - now % 1000L)
        delay(1000L - now % 1000L)
    }
}

@Composable
internal fun currentTimeWithSeconds(): Long {
    val time by LocalSecondTicks.current.collectAsStateWithLifecycle(
        initialValue = System.currentTimeMillis(),
        minActiveState = Lifecycle.State.RESUMED,
    )
    return time
}

@Composable
fun ProvideCurrentTime(content: @Composable () -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    var time by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(context, lifecycleOwner) {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                time = System.currentTimeMillis()
            }
        }
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            context.registerReceiver(receiver, filter)
            try {
                time = System.currentTimeMillis()
                awaitCancellation()
            } finally {
                context.unregisterReceiver(receiver)
            }
        }
    }

    // All second-sensitive consumers share a single timer. Stop it with the last one.
    val scope = rememberCoroutineScope()
    val seconds = remember(scope) {
        secondTicks().shareIn(scope, SharingStarted.WhileSubscribed(replayExpirationMillis = 0), 1)
    }
    CompositionLocalProvider(LocalTime provides time, LocalSecondTicks provides seconds, content = content)
}
