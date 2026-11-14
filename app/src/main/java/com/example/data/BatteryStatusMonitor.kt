package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class BatteryStatusMonitor(private val context: Context) {

  fun observeBatteryStatus(): Flow<BatteryStatus> = callbackFlow {
    fun emitFromIntent(intent: Intent?) {
      if (intent == null) return
      val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
      val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
      val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
      val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
      val charging =
        status == BatteryManager.BATTERY_STATUS_CHARGING ||
          status == BatteryManager.BATTERY_STATUS_FULL
      trySend(BatteryStatus(levelPercent = pct, isCharging = charging))
    }

    val receiver =
      object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
          emitFromIntent(intent)
        }
      }

    val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
    val initialIntent =
      ContextCompat.registerReceiver(
        context,
        receiver,
        filter,
        ContextCompat.RECEIVER_NOT_EXPORTED,
      )
    emitFromIntent(initialIntent)

    awaitClose {
      runCatching { context.unregisterReceiver(receiver) }
    }
  }
}
