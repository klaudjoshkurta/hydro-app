package com.klaudjoshkurta.fishbowl.data.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.klaudjoshkurta.fishbowl.domain.model.DayRange
import com.klaudjoshkurta.fishbowl.domain.repository.DayBoundaryRepository
import com.klaudjoshkurta.fishbowl.utils.dayRangeAt
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.transformLatest
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SystemDayBoundaryRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : DayBoundaryRepository {

    override fun today(): DayRange = dayRangeAt(System.currentTimeMillis())

    override fun timeZone(): TimeZone = TimeZone.getDefault()

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeToday(): Flow<DayRange> =
        merge(flowOf(Unit), clockChanges())
            .transformLatest {
                while (true) {
                    val today = today()
                    emit(today)
                    // Coroutine delays pause during deep sleep, so wake at least every minute to
                    // notice a midnight that passed while the device was asleep.
                    val untilMidnight = today.endMillis - System.currentTimeMillis()
                    delay(untilMidnight.coerceIn(1L, MAX_WAIT_MS))
                }
            }
            .distinctUntilChanged()

    private fun clockChanges(): Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                // The framework resets the default TimeZone before delivering these broadcasts.
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        awaitClose { context.unregisterReceiver(receiver) }
    }

    private companion object {
        const val MAX_WAIT_MS = 60_000L
    }
}
