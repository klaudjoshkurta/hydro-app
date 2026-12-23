package com.klaudjoshkurta.fishbowl.ui.history

import com.klaudjoshkurta.fishbowl.ui.components.FishbowlIconButton
import com.klaudjoshkurta.fishbowl.ui.components.FishbowlTextButton
import com.klaudjoshkurta.fishbowl.ui.components.FishbowlBottomSheet

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.klaudjoshkurta.fishbowl.utils.label
import com.klaudjoshkurta.fishbowl.ui.home.rememberContainerSticker
import com.klaudjoshkurta.fishbowl.utils.drawableRes
import kotlinx.coroutines.launch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import com.klaudjoshkurta.fishbowl.R
import com.klaudjoshkurta.fishbowl.utils.StickerImage
import com.klaudjoshkurta.fishbowl.utils.stickerPop
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlShapes
import com.klaudjoshkurta.fishbowl.ui.theme.Space
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlType
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlStickers
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlSizes
import com.klaudjoshkurta.fishbowl.ui.components.rememberFishbowlFeedback
import com.klaudjoshkurta.fishbowl.ui.components.WithoutRipple
import com.klaudjoshkurta.fishbowl.ui.components.bounceClickable
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewData
import com.klaudjoshkurta.fishbowl.ui.home.components.rememberCarouselStickers
import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer

// Days are local calendar day keys (see utils.localDayKey), independent of the length of a
// daylight-saving day. Formatting them in UTC shows the local date they stand for.
private const val DAY_MS = 86_400_000L

private val utc = TimeZone.getTimeZone("UTC")
private fun dayFormat(pattern: String, locale: Locale) = SimpleDateFormat(pattern, locale).apply { timeZone = utc }

internal data class Month(val start: Long, val end: Long, val offset: Int, val title: String)

// Month keys stay stable when a new month is inserted at the top.
internal class HistoryCalendar(locale: Locale) {
    private val calendar = Calendar.getInstance(utc, locale)
    private val titleFormat = dayFormat("LLLL yyyy", locale)
    val weekdays: List<String>

    init {
        val format = dayFormat("EEEEE", locale)
        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        weekdays = List(7) { format.format(calendar.timeInMillis + it * DAY_MS) }
    }

    fun key(day: Long): Int {
        calendar.timeInMillis = day * DAY_MS
        return calendar.get(Calendar.YEAR) * 12 + calendar.get(Calendar.MONTH)
    }

    fun month(key: Int): Month {
        calendar.clear()
        calendar.set(key / 12, key % 12, 1)
        val start = calendar.timeInMillis / DAY_MS
        return Month(
            start = start,
            end = start + calendar.getActualMaximum(Calendar.DAY_OF_MONTH) - 1,
            offset = (calendar.get(Calendar.DAY_OF_WEEK) - calendar.firstDayOfWeek + 7) % 7,
            title = titleFormat.format(calendar.time),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HistoryScreen(
    today: Long,
    history: Map<Long, List<IntakeEntry>>,
    totals: Map<Long, Int>,
    firstDay: Long,
    onUpdateEntry: (IntakeEntry) -> Unit,
    onDeleteEntry: (IntakeEntry) -> Unit,
    stickers: () -> List<ImageBitmap>?,
    goalMl: Int,
    onNavigateBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val feedback = rememberFishbowlFeedback()
    var selected by rememberSaveable(today) { mutableLongStateOf(today) }
    var showDetails by rememberSaveable(today) { mutableStateOf(false) }
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val date = remember(locale) {
        dayFormat(android.text.format.DateFormat.getBestDateTimePattern(locale, "EEEyMMMd"), locale)
    }
    val calendar = remember(locale) { HistoryCalendar(locale) }
    val latest = remember(calendar, today) { calendar.key(today) }
    val earliest = remember(calendar, firstDay) { calendar.key(firstDay) }
    val availableDays = remember(firstDay, today) { firstDay..today }
    val select: (Long) -> Unit = { day ->
        feedback.tap()
        selected = day
        showDetails = true
    }
    WithoutRipple {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(R.string.history)) },
                    navigationIcon = {
                        FishbowlIconButton(onClick = {
                            feedback.tap()
                            onNavigateBack()
                        }) {
                            Icon(painterResource(R.drawable.ic_arrow_right), stringResource(R.string.back), Modifier.rotate(180f))
                        }
                    },
                    actions = {
                        FishbowlTextButton(
                            onClick = {
                                feedback.tap()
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
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = Space.x4),
                contentPadding = PaddingValues(vertical = Space.x5),
                verticalArrangement = Arrangement.spacedBy(Space.x7),
            ) {
                items(count = latest - earliest + 1, key = { latest - it }) { index ->
                    val key = latest - index
                    val month = remember(calendar, key) { calendar.month(key) }
                    MonthGrid(month, calendar.weekdays, selected, availableDays, totals, goalMl, select)
                }
            }
        }
        if (showDetails) {
            val label = date.format(selected * DAY_MS)
            DailyIntakeSheet(
                title = if (selected == today) stringResource(R.string.today_date, label) else label,
                drinks = history[selected].orEmpty(),
                intake = totals[selected] ?: 0,
                stickers = stickers(),
                goalMl = goalMl,
                onUpdate = onUpdateEntry,
                onDelete = onDeleteEntry,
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
    intake: Int,
    stickers: List<ImageBitmap>?,
    goalMl: Int,
    onUpdate: (IntakeEntry) -> Unit,
    onDelete: (IntakeEntry) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    FishbowlBottomSheet(onDismissRequest = onDismiss) {
        val context = LocalContext.current
        val configuration = androidx.compose.ui.platform.LocalConfiguration.current
        val timeFormat = remember(context, configuration) {
            android.text.format.DateFormat.getTimeFormat(context)
        }
        val feedback = rememberFishbowlFeedback()
        // Track the edited drink by its row id: the list reorders when a time is changed.
        var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = Space.x6, end = Space.x6, bottom = Space.x6),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "summary", contentType = "summary") {
                Text(title, style = FishbowlType.sectionTitle)
                Spacer(Modifier.height(Space.x3))
                Text("$intake ml", style = FishbowlType.displaySmallBold,
                    color = colors.primary)
                Spacer(Modifier.height(Space.x1))
                Text(stringResource(R.string.goal_percent, intake * 100L / goalMl, goalMl), style = MaterialTheme.typography.bodyLarge)
                LinearProgressIndicator(
                    progress = { (intake.toFloat() / goalMl).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = Space.x4),
                    color = if (intake >= goalMl) colors.secondary else colors.primary,
                )
                if (drinks.isEmpty()) {
                    Text(stringResource(R.string.history_empty), color = colors.onSurfaceVariant)
                } else {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.drinks, drinks.size), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            items(drinks, key = { it.id }) { drink ->
                IntakeRow(drink, remember(timeFormat, drink.timeMillis) { timeFormat.format(drink.timeMillis) }, stickers) {
                    feedback.tap()
                    editingId = drink.id
                }
            }
        }
        // The drink may disappear underneath the dialog, for example after a reset.
        editingId?.let { id -> drinks.firstOrNull { it.id == id } }?.let { drink ->
            EditIntakeDialog(
                drink = drink,
                onDismiss = { editingId = null },
                onCommit = { updated ->
                    editingId = null
                    if (updated == null) onDelete(drink) else onUpdate(updated)
                },
            )
        }
    }
}

@Composable
private fun IntakeRow(drink: IntakeEntry, time: String, stickers: List<ImageBitmap>?, onClick: () -> Unit) {
    val container = drink.container
    val sticker = drink.customContainerId?.let { rememberContainerSticker(it) }
        ?: stickers?.getOrNull(container?.ordinal ?: stickers.lastIndex)
    val spec = if (container == null && drink.customContainerId == null) FishbowlStickers.historyCustom else FishbowlStickers.history
    Row(
        modifier = Modifier.fillMaxWidth()
            .bounceClickable(role = Role.Button, onClickLabel = stringResource(R.string.edit_drink), onClick = onClick)
            .padding(vertical = Space.compactGap),
        horizontalArrangement = Arrangement.spacedBy(Space.x3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(FishbowlStickers.history.size), contentAlignment = Alignment.Center) {
            if (sticker != null) {
                Image(sticker, null, Modifier.size(spec.size).stickerPop())
            } else {
                StickerImage(container?.drawableRes() ?: R.drawable.ic_plus, null, spec)
            }
        }
        Column(Modifier.weight(1f)) {
            Text("${drink.amountMl} ml", style = FishbowlType.rowTitle)
            Text(container?.label() ?: stringResource(if (drink.customContainerId != null) R.string.my_container else R.string.custom_amount), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(time, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MonthGrid(
    month: Month,
    weekdays: List<String>,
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
            style = FishbowlType.sectionTitle,
        )
        Row(Modifier.fillMaxWidth().padding(vertical = Space.x3)) {
            weekdays.forEach { label ->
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
        Modifier.fillMaxWidth().height(FishbowlSizes.calendarDayHeight)
            .bounceClickable(enabled = available, role = Role.Button, onClick = onClick)
            .semantics {
                selected = isSelected
                if (available) stateDescription = "$amount ml"
            },
        contentAlignment = Alignment.Center,
    ) {
        if (available) {
            Canvas(Modifier.size(FishbowlSizes.calendarProgressRing)) {
                val stroke = Stroke(width = FishbowlSizes.calendarProgressStroke.toPx(), cap = StrokeCap.Round)
                drawCircle(colors.outlineVariant.copy(alpha = 0.55f), style = stroke)
                drawArc(if (amount >= goal) colors.secondary else colors.primary, -90f,
                    360f * (amount.toFloat() / goal).coerceAtMost(1f), false, style = stroke)
            }
        }
        Box(
            Modifier.size(FishbowlSizes.calendarSelection).background(if (isSelected) colors.primary else androidx.compose.ui.graphics.Color.Transparent, FishbowlShapes.circle),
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

private const val PreviewDay = 20287L // July 18, 2025
private val previewDrinks: List<IntakeEntry>
    get() = listOf(
        IntakeEntry(250, DrinkContainer.GLASS, PreviewDay * DAY_MS + 8 * 3_600_000L, id = 1),
        IntakeEntry(500, DrinkContainer.BOTTLE, PreviewDay * DAY_MS + 11 * 3_600_000L, id = 2),
        IntakeEntry(300, null, PreviewDay * DAY_MS + 14 * 3_600_000L, id = 3),
    )

// Preview-only sample days, ordered from breakfast to evening like live entries.
private val sampleDays = listOf(
    listOf(DrinkContainer.GLASS, DrinkContainer.BOTTLE, DrinkContainer.MUG, DrinkContainer.TUMBLER, DrinkContainer.CUP, DrinkContainer.CUP),
    listOf(DrinkContainer.MUG, DrinkContainer.CUP, DrinkContainer.BOTTLE, DrinkContainer.TUMBLER),
    listOf(DrinkContainer.GLASS, DrinkContainer.MUG, DrinkContainer.MUG),
    listOf(DrinkContainer.GLASS, DrinkContainer.TUMBLER, DrinkContainer.BOTTLE, DrinkContainer.BOTTLE),
    listOf(DrinkContainer.MUG, DrinkContainer.BOTTLE, DrinkContainer.GLASS, DrinkContainer.GLASS),
    listOf(DrinkContainer.CUP, DrinkContainer.JUG, DrinkContainer.MUG, DrinkContainer.BOTTLE, DrinkContainer.CUP, DrinkContainer.CUP),
    listOf(DrinkContainer.CUP, DrinkContainer.BOTTLE),
)

/** Sixty days of made-up drinks before [firstDay]. Only for previews: never shown in the app. */
private fun sampleHistory(firstDay: Long): Map<Long, List<IntakeEntry>> {
    val hours = listOf(8, 10, 12, 15, 17, 20)
    var id = 100L
    return (1..60).associate { offset ->
        val day = firstDay - offset
        val drinks = sampleDays[(offset - 1) % sampleDays.size]
        day to drinks.mapIndexed { index, container ->
            IntakeEntry(container.amountMl, container, day * DAY_MS + hours[index] * 3_600_000L, id = id++)
        }
    }
}

@FishbowlPreview
@Composable
private fun HistoryScreenPreview() {
    PreviewSurface {
        val days = sampleHistory(PreviewDay) + (PreviewDay to previewDrinks)
        HistoryScreen(
            today = PreviewDay,
            history = days,
            totals = days.mapValues { (_, entries) -> entries.sumOf { it.amountMl } },
            firstDay = PreviewDay - 60,
            onUpdateEntry = {},
            onDeleteEntry = {},
            stickers = { null },
            goalMl = PreviewData.goalMl,
            onNavigateBack = {},
        )
    }
}

@FishbowlPreview
@Composable
private fun DailyIntakeSheetPreview() {
    PreviewSurface {
        DailyIntakeSheet(
            title = "Friday, July 18",
            drinks = previewDrinks,
            intake = 1050,
            stickers = rememberCarouselStickers(),
            goalMl = PreviewData.goalMl,
            onUpdate = {},
            onDelete = {},
            onDismiss = {},
        )
    }
}

@FishbowlPreview
@Composable
private fun MonthGridPreview() {
    PreviewSurface {
        val calendar = HistoryCalendar(Locale.US)
        MonthGrid(
            month = calendar.month(calendar.key(PreviewDay)),
            weekdays = calendar.weekdays,
            selected = PreviewDay,
            availableDays = (PreviewDay - 60)..PreviewDay,
            totals = mapOf(PreviewDay to 1050, PreviewDay - 1 to 2000, PreviewDay - 2 to 600),
            goalMl = PreviewData.goalMl,
            onSelect = {},
        )
    }
}

@FishbowlPreview
@Composable
private fun IntakeRowPreview() {
    PreviewSurface {
        IntakeRow(previewDrinks.first(), time = "08:00", stickers = null, onClick = {})
    }
}

@FishbowlPreview
@Composable
private fun DayCellsPreview() {
    PreviewSurface {
        Row {
            listOf(0, 750, 2000, 1350, 0).forEachIndexed { index, amount ->
                Box(Modifier.weight(1f)) {
                    DayCell(index + 1, amount, PreviewData.goalMl, isSelected = index == 3,
                        available = index < 4, onClick = {})
                }
            }
        }
    }
}
