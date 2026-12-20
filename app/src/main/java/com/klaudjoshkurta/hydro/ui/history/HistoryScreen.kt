package com.klaudjoshkurta.hydro.ui.history

import com.klaudjoshkurta.hydro.ui.components.HydroIconButton
import com.klaudjoshkurta.hydro.ui.components.HydroTextButton
import com.klaudjoshkurta.hydro.ui.components.PressBounce
import com.klaudjoshkurta.hydro.ui.components.HydroBottomSheet

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.klaudjoshkurta.hydro.utils.label
import com.klaudjoshkurta.hydro.utils.drawableRes
import kotlinx.coroutines.launch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.utils.StickerImage
import com.klaudjoshkurta.hydro.utils.stickerPop
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

// Use local calendar days as keys, independent of the length of a daylight-saving day.
private const val DAY_MS = 86_400_000L
private fun localDay(): Long {
    val now = System.currentTimeMillis()
    return (now + TimeZone.getDefault().getOffset(now)) / DAY_MS
}

@Composable
internal fun rememberToday(): Long = produceState(localDay()) {
    while (true) {
        val midnight = Calendar.getInstance().apply {
            add(Calendar.DATE, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        delay((midnight.timeInMillis - System.currentTimeMillis()).coerceAtLeast(1L))
        value = localDay()
    }
}.value

private val utc = TimeZone.getTimeZone("UTC")
private fun dayFormat(pattern: String, locale: Locale) = SimpleDateFormat(pattern, locale).apply { timeZone = utc }

private class Month(day: Long, locale: Locale) {
    private val first = Calendar.getInstance(utc, locale).apply {
        timeInMillis = day * DAY_MS
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val start = first.timeInMillis / DAY_MS
    val end = start + first.getActualMaximum(Calendar.DAY_OF_MONTH) - 1
    val offset = (first.get(Calendar.DAY_OF_WEEK) - first.firstDayOfWeek + 7) % 7
    val title = dayFormat("LLLL yyyy", locale).format(first.time)
    val weekdays = List(7) { dayFormat("EEEEE", locale).format((start - offset + it) * DAY_MS) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HistoryScreen(
    today: Long,
    history: Map<Long, List<IntakeEntry>>,
    sessionStart: Long,
    onDayChanged: (Long, List<IntakeEntry>) -> Unit,
    stickers: List<ImageBitmap>?,
    goalMl: Int,
    onNavigateBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val feedback = LocalHapticFeedback.current
    fun tap() = feedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
    var selected by rememberSaveable(today) { mutableLongStateOf(today) }
    var showDetails by rememberSaveable(today) { mutableStateOf(false) }
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val date = remember(locale) {
        dayFormat(android.text.format.DateFormat.getBestDateTimePattern(locale, "EEEyMMMd"), locale)
    }
    val firstLogged = sessionStart
    val samples = remember(firstLogged) { sampleHistory(firstLogged) }
    val entries = remember(samples, history) { samples + history }
    val totals = remember(entries) { entries.mapValues { (_, drinks) -> drinks.sumOf { it.amountMl } } }
    val firstDay = samples.keys.minOrNull() ?: firstLogged
    val months = remember(today, firstDay, locale) {
        generateSequence(Month(today, locale)) { month ->
            if (month.start > firstDay) Month(month.start - 1, locale) else null
        }.toList()
    }
    fun select(day: Long) {
        tap()
        selected = day
        showDetails = true
    }
    CompositionLocalProvider(LocalRippleConfiguration provides null) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(R.string.history)) },
                    navigationIcon = {
                        HydroIconButton(onClick = {
                            tap()
                            onNavigateBack()
                        }) {
                            Icon(painterResource(R.drawable.ic_arrow_right), stringResource(R.string.back), Modifier.rotate(180f))
                        }
                    },
                    actions = {
                        HydroTextButton(
                            onClick = {
                                tap()
                                selected = today
                                scope.launch { listState.animateScrollToItem(0) }
                            },
                            enabled = selected != today || listState.canScrollBackward,
                        ) { Text(stringResource(R.string.today)) }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background),
                )
            },
        ) { padding ->
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                items(months, key = { it.start }) { month ->
                    MonthGrid(month, selected, firstDay..today, totals, goalMl, ::select)
                }
                item {
                    Text(stringResource(R.string.history_samples),
                        style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
            }
        }
        if (showDetails) {
            val label = date.format(selected * DAY_MS)
            DailyIntakeSheet(
                title = if (selected == today) stringResource(R.string.today_date, label) else label,
                drinks = entries[selected].orEmpty(),
                stickers = stickers,
                goalMl = goalMl,
                isSample = selected in samples,
                onChange = { onDayChanged(selected, it) },
                onDismiss = { showDetails = false },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DailyIntakeSheet(
    title: String,
    drinks: List<IntakeEntry>,
    stickers: List<ImageBitmap>?,
    goalMl: Int,
    isSample: Boolean,
    onChange: (List<IntakeEntry>) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    HydroBottomSheet(onDismissRequest = onDismiss) {
        val intake = drinks.sumOf { it.amountMl }
        val timeFormat = android.text.format.DateFormat.getTimeFormat(LocalContext.current)
        val feedback = LocalHapticFeedback.current
        var editing by rememberSaveable { mutableStateOf<Int?>(null) }
        val ordered = remember(drinks) { drinks.indices.reversed().sortedByDescending { drinks[it].timeMillis } }
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                Text("$intake ml", style = MaterialTheme.typography.displaySmall,
                    color = colors.primary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.goal_percent, intake * 100L / goalMl, goalMl), style = MaterialTheme.typography.bodyLarge)
                LinearProgressIndicator(
                    progress = { (intake.toFloat() / goalMl).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    color = if (intake >= goalMl) colors.secondary else colors.primary,
                )
                if (drinks.isEmpty()) {
                    Text(stringResource(R.string.history_empty), color = colors.onSurfaceVariant)
                } else {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.drinks, drinks.size), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        if (isSample) Text(stringResource(R.string.sample_data), style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                    }
                }
            }
            items(ordered) { index ->
                val drink = drinks[index]
                IntakeRow(drink, timeFormat.format(drink.timeMillis), stickers) {
                    feedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                    editing = index
                }
            }
        }
        editing?.let { index ->
            EditIntakeDialog(
                drink = drinks[index],
                onDismiss = { editing = null },
                onCommit = { updated ->
                    editing = null
                    onChange(drinks.toMutableList().apply {
                        if (updated == null) removeAt(index) else this[index] = updated
                    })
                },
            )
        }
    }
}

@Composable
private fun IntakeRow(drink: IntakeEntry, time: String, stickers: List<ImageBitmap>?, onClick: () -> Unit) {
    val container = drink.container
    val sticker = stickers?.getOrNull(container?.ordinal ?: stickers.lastIndex)
    val size = if (container == null) 36.dp else 56.dp
    Row(
        modifier = Modifier.fillMaxWidth()
            .clickable(interactionSource = null, indication = PressBounce, role = Role.Button, onClickLabel = stringResource(R.string.edit_drink), onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
            if (sticker != null) {
                Image(sticker, null, Modifier.size(size).stickerPop())
            } else {
                StickerImage(container?.drawableRes() ?: R.drawable.ic_plus, null, size,
                    outlineWidth = 2.dp, shadowBlur = 2.dp, shadowOffsetY = 1.dp)
            }
        }
        Column(Modifier.weight(1f)) {
            Text("${drink.amountMl} ml", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(container?.label() ?: stringResource(R.string.custom_amount), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(time, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MonthGrid(
    month: Month,
    selected: Long,
    availableDays: LongRange,
    totals: Map<Long, Int>,
    goalMl: Int,
    onSelect: (Long) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            month.title,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            month.weekdays.forEach { label ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(label, style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                }
            }
        }
        val weeks = (month.end - month.start + month.offset).toInt() / 7 + 1
        repeat(weeks) { week ->
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { column ->
                    val day = month.start - month.offset + week * 7 + column
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        if (day in month.start..month.end) {
                            DayCell(
                                number = (day - month.start + 1).toInt(),
                                amount = totals[day] ?: 0,
                                goal = goalMl,
                                isSelected = selected == day,
                                available = day in availableDays,
                                onClick = { onSelect(day) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(number: Int, amount: Int, goal: Int, isSelected: Boolean, available: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.fillMaxWidth().height(52.dp)
            .clickable(interactionSource = null, indication = PressBounce, enabled = available, role = Role.Button, onClick = onClick)
            .semantics {
                selected = isSelected
                if (available) stateDescription = "$amount ml"
            },
        contentAlignment = Alignment.Center,
    ) {
        if (available) {
            Canvas(Modifier.size(38.dp)) {
                val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(colors.outlineVariant.copy(alpha = 0.55f), style = stroke)
                drawArc(if (amount >= goal) colors.secondary else colors.primary, -90f,
                    360f * (amount.toFloat() / goal).coerceAtMost(1f), false, style = stroke)
            }
        }
        Box(
            Modifier.size(32.dp).background(if (isSelected) colors.primary else androidx.compose.ui.graphics.Color.Transparent, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("$number", style = MaterialTheme.typography.labelLarge, color = when {
                isSelected -> colors.onPrimary
                !available -> colors.onSurface.copy(alpha = 0.35f)
                else -> colors.onSurface
            })
        }
    }
}
