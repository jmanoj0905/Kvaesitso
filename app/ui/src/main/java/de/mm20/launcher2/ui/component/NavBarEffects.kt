package de.mm20.launcher2.ui.component

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.roundToInt

@Composable
fun NavBarEffects(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val owner = LocalLifecycleOwner.current
    var battery by remember { mutableStateOf<Intent?>(null) }
    var intensity by remember { mutableIntStateOf(0) }

    LaunchedEffect(context, owner) {
        owner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    battery = intent
                }
            }
            context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            try {
                awaitCancellation()
            } finally {
                context.unregisterReceiver(receiver)
                battery = null
            }
        }
    }

    // Cancel the delayed current check immediately if the charger is disconnected.
    LaunchedEffect(battery) {
        val status = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val plugged = (battery?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        if (!plugged || !charging) {
            intensity = 0
            return@LaunchedEffect
        }
        val manager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        var current = manager.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        if (current <= 0) {
            intensity = 5
            delay(1000)
            current = manager.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        }
        intensity = if (current > 0) (current / 100000f).roundToInt().coerceAtLeast(1) else 5
    }

    var bubbles by remember { mutableStateOf(arrayOf<Bubble>()) }

    val dp = LocalDensity.current.density

    LaunchedEffect(intensity, dp) {
        bubbles = Array(intensity) { FloatArray(6) }
        if (intensity == 0) return@LaunchedEffect
        // Alternate two buffers instead of allocating an array per bubble every frame.
        var newBubbles = Array(intensity) { FloatArray(6) }
        while (isActive) {
            withInfiniteAnimationFrameMillis {}
            for (i in newBubbles.indices) {
                val bubble = newBubbles[i]
                val oldBubble = bubbles[i]
                if (oldBubble.lifetime <= 0f) {
                    bubble.posX = (Math.random() * 48 - 24).toFloat() * dp
                    bubble.posY = 0f
                    bubble.deltaX = (Math.random() - 0.5).toFloat() * 1f * dp
                    bubble.deltaY = Math.random().toFloat() * 3f * dp
                    bubble.radius = (Math.random() * 2 + 2).toFloat() * dp
                    bubble.lifetime = (Math.random() * 80 + 40).toInt().toFloat()
                } else {
                    bubble.posX = oldBubble.deltaX + oldBubble.posX
                    bubble.posY = oldBubble.deltaY + oldBubble.posY
                    bubble.lifetime = oldBubble.lifetime - 1
                    bubble.deltaX = oldBubble.deltaX
                    bubble.deltaY = oldBubble.deltaY
                    bubble.radius = oldBubble.radius
                }
            }
            val previous = bubbles
            bubbles = newBubbles
            newBubbles = previous
        }
    }

    Canvas(modifier = modifier) {
        for (bubble in bubbles) {
            val x = size.width / 2 + bubble.posX
            val y = size.height - bubble.posY
            drawCircle(
                color = Color.White,
                radius = bubble.radius,
                alpha = bubble.lifetime / 255,
                center = Offset(x, y)
            )
        }
    }
}

typealias Bubble = FloatArray

inline var Bubble.posX: Float
    get() = this[0]
    set(value) {
        this[0] = value
    }

inline var Bubble.posY: Float
    get() = this[1]
    set(value) {
        this[1] = value
    }

inline var Bubble.deltaX: Float
    get() = this[2]
    set(value) {
        this[2] = value
    }

inline var Bubble.deltaY: Float
    get() = this[3]
    set(value) {
        this[3] = value
    }

inline var Bubble.radius: Float
    get() = this[4]
    set(value) {
        this[4] = value
    }

inline var Bubble.lifetime: Float
    get() = this[5]
    set(value) {
        this[5] = value
    }