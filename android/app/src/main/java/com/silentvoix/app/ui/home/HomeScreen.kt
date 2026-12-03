package com.silentvoix.app.ui.home

import androidx.compose.material3.IconButton
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.VerticalDivider
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import com.silentvoix.app.domain.progress.Milestone
import com.silentvoix.app.ui.common.pressBounce
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.silentvoix.app.R
import com.silentvoix.app.domain.history.DayCount
import com.silentvoix.app.domain.history.EntryDay
import com.silentvoix.app.domain.history.HistoryEntry
import com.silentvoix.app.domain.history.HistoryStats
import com.silentvoix.app.domain.history.entryDay
import com.silentvoix.app.domain.history.historyStats
import com.silentvoix.app.recognition.HandPose
import com.silentvoix.app.recognition.SupportedGesture
import com.silentvoix.app.recognition.SupportedGestures
import com.silentvoix.app.ui.common.HandGlyph
import com.silentvoix.app.ui.common.SectionLabel
import com.silentvoix.app.ui.common.rememberHapticTap
import com.silentvoix.app.ui.theme.StagePalette
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val TwoColumnMinWidth = 840.dp
private val PagePadding = 20.dp
private val TimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val ShortDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM")
private const val RecentCount = 3

/**
 * Where the app opens: what you can do (translate, speak), how much you have used it, and the last
 * few phrases. Nothing here touches the camera; it starts only from the Translate action.
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onStartTranslate: () -> Unit,
    onOpenSpeak: () -> Unit,
    onOpenHistory: () -> Unit,
    hapticsEnabled: Boolean,
    onSpeak: (String) -> Unit,
    celebrated: Set<Milestone>,
    contentPadding: PaddingValues,
) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val celebration by viewModel.celebration.collectAsStateWithLifecycle()
    val tap = rememberHapticTap(hapticsEnabled)
    val nowMillis = System.currentTimeMillis()
    val zone = ZoneId.systemDefault()

    val stats = remember(entries, nowMillis / 60_000, zone) { historyStats(entries, nowMillis, zone) }
    LaunchedEffect(stats, celebrated) { viewModel.onStats(stats, celebrated) }

    HomeContent(
        entries = entries,
        nowMillis = nowMillis,
        zone = zone,
        celebration = celebration,
        onDismissCelebration = {
            tap()
            viewModel.dismissCelebration()
        },
        isDarkTheme = isDarkTheme,
        onToggleTheme = {
            tap()
            onToggleTheme()
        },
        onStartTranslate = {
            tap()
            onStartTranslate()
        },
        onOpenSpeak = {
            tap()
            onOpenSpeak()
        },
        onOpenHistory = {
            tap()
            onOpenHistory()
        },
        onSpeak = {
            tap()
            onSpeak(it)
        },
        contentPadding = contentPadding,
    )
}

/** Stateless dashboard; [nowMillis] and [zone] decide the greeting and "today" so screenshots are stable. */
@Composable
internal fun HomeContent(
    entries: List<HistoryEntry>,
    nowMillis: Long,
    zone: ZoneId,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onStartTranslate: () -> Unit,
    onOpenSpeak: () -> Unit,
    onOpenHistory: () -> Unit,
    onSpeak: (String) -> Unit,
    contentPadding: PaddingValues,
    celebration: Milestone? = null,
    onDismissCelebration: () -> Unit = {},
) {
    val stats = remember(entries, nowMillis, zone) { historyStats(entries, nowMillis, zone) }
    val now = remember(nowMillis, zone) { Instant.ofEpochMilli(nowMillis).atZone(zone) }
    val scroll = rememberScrollState()

    val hero: @Composable () -> Unit = { HeroCard(onStart = onStartTranslate) }
    val speak: @Composable () -> Unit = { SpeakCard(onClick = onOpenSpeak) }
    val cheer: @Composable () -> Unit = {
        AnimatedVisibility(
            visible = celebration != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            // Keeps the last milestone on screen while the card animates away.
            var shown by remember { mutableStateOf(celebration) }
            if (celebration != null) shown = celebration
            shown?.let { CelebrationCard(milestone = it, onDismiss = onDismissCelebration) }
        }
    }
    val activity: @Composable () -> Unit = { ActivitySection(stats = stats, today = now.toLocalDate()) }
    val recent: @Composable () -> Unit = {
        RecentSection(
            entries = entries.take(RecentCount),
            nowMillis = nowMillis,
            zone = zone,
            onSpeak = onSpeak,
            onOpenHistory = onOpenHistory,
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
    ) {
        val twoColumns = maxWidth >= TwoColumnMinWidth
        val gestures: @Composable () -> Unit = {
            GestureSection(bleed = if (twoColumns) 0.dp else PagePadding, onSpeak = onSpeak)
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = if (twoColumns) 1120.dp else 640.dp)
                    .fillMaxWidth()
                    .padding(start = PagePadding, end = PagePadding, top = 12.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Header(
                    hour = now.hour,
                    date = now.toLocalDate(),
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                )
                if (twoColumns) {
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                            hero()
                            speak()
                            gestures()
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                            cheer()
                            activity()
                            recent()
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        hero()
                        speak()
                        cheer()
                    }
                    activity()
                    gestures()
                    recent()
                }
            }
        }
    }
}

/** Today's date over a greeting for the time of day, with the light/dark switch. */
@Composable
private fun Header(
    hour: Int,
    date: LocalDate,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val greeting = when (hour) {
        in 5..10 -> R.string.home_greeting_morning
        in 11..13 -> R.string.home_greeting_noon
        in 14..17 -> R.string.home_greeting_afternoon
        else -> R.string.home_greeting_evening
    }
    val weekday = stringArrayResource(R.array.weekday_long)[date.dayOfWeek.value - 1]
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.home_date, weekday, date.dayOfMonth, date.monthValue),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(greeting),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() },
            )
        }
        // The icon shows where a tap leads: the moon while the app is light, the sun while dark.
        IconButton(onClick = onToggleTheme, modifier = Modifier.size(48.dp)) {
            Icon(
                imageVector = ImageVector.vectorResource(
                    if (isDarkTheme) R.drawable.ic_light_mode else R.drawable.ic_dark_mode,
                ),
                contentDescription = stringResource(
                    if (isDarkTheme) R.string.home_theme_to_light else R.string.home_theme_to_dark,
                ),
            )
        }
    }
}

/** The screen's main action: what the camera does, and the button that opens it. */
@Composable
private fun HeroCard(onStart: () -> Unit) {
    OutlinedCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(StagePalette.Ink),
                ) {
                    HandGlyph(
                        pose = HandPose.OpenPalm,
                        bone = StagePalette.Guide,
                        joint = StagePalette.OnInk,
                        strokeWidth = 1.5.dp,
                        modifier = Modifier
                            .matchParentSize()
                            .padding(6.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.home_hero_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = stringResource(R.string.home_hero_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Button(
                onClick = onStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = MaterialTheme.shapes.small,
            ) {
                Icon(ImageVector.vectorResource(R.drawable.ic_videocam), contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(stringResource(R.string.home_hero_action), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** A plain card: white on the page, a hairline instead of a shadow or a fill colour. */
@Composable
private fun OutlinedCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = MaterialTheme.shapes.large
    val color = MaterialTheme.colorScheme.surfaceContainerLowest
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    if (onClick == null) {
        Surface(modifier = modifier.fillMaxWidth(), shape = shape, color = color, border = border, content = content)
    } else {
        val press = remember { MutableInteractionSource() }
        Surface(
            onClick = onClick,
            interactionSource = press,
            modifier = modifier
                .fillMaxWidth()
                .pressBounce(press),
            shape = shape,
            color = color,
            border = border,
            content = content,
        )
    }
}

/** A quiet note when [milestone] is reached, with a way to put it away. */
@Composable
private fun CelebrationCard(milestone: Milestone, onDismiss: () -> Unit) {
    val (title, body) = when (milestone) {
        Milestone.STREAK_3 -> R.string.milestone_streak_3_title to R.string.milestone_streak_3_body
        Milestone.STREAK_7 -> R.string.milestone_streak_7_title to R.string.milestone_streak_7_body
        Milestone.STREAK_30 -> R.string.milestone_streak_30_title to R.string.milestone_streak_30_body
        Milestone.TOTAL_10 -> R.string.milestone_total_10_title to R.string.milestone_total_10_body
        Milestone.TOTAL_50 -> R.string.milestone_total_50_title to R.string.milestone_total_50_body
        Milestone.TOTAL_100 -> R.string.milestone_total_100_title to R.string.milestone_total_100_body
    }
    OutlinedCard(modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = stringResource(title), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.milestone_dismiss)) }
        }
    }
}

/** The other way to be heard: type or pick a phrase. A quieter row than the hero. */
@Composable
private fun SpeakCard(onClick: () -> Unit) {
    OutlinedCard(onClick = onClick) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_chat),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = stringResource(R.string.home_speak_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(R.string.home_speak_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Three headline numbers and the week's bar chart, in one card. */
@Composable
private fun ActivitySection(stats: HistoryStats, today: LocalDate) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel(text = stringResource(R.string.home_section_activity))
        OutlinedCard {
            Column {
                Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                    StatCell(stringResource(R.string.home_stat_today), stats.today, Modifier.weight(1f))
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    StatCell(stringResource(R.string.home_stat_total), stats.total, Modifier.weight(1f))
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    StatCell(stringResource(R.string.home_stat_favourites), stats.favourites, Modifier.weight(1f))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.home_week_title),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { heading() },
                        )
                        Text(
                            text = stringResource(R.string.home_week_total, stats.weekTotal),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (stats.weekTotal == 0) {
                        Text(
                            text = stringResource(R.string.home_week_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        WeekBars(week = stats.week, today = today)
                    }
                    val notes = listOfNotNull(
                        if (stats.streakDays >= 2) stringResource(R.string.home_streak, stats.streakDays) else null,
                        stats.topPhrase?.let { stringResource(R.string.home_top_phrase, it) },
                    )
                    if (notes.isNotEmpty()) {
                        Text(
                            text = notes.joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.home_stat_description, label, value)
    Column(
        modifier = modifier
            .clearAndSetSemantics { contentDescription = description }
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Text(text = value.toString(), style = MaterialTheme.typography.headlineSmall, maxLines = 1)
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private val BarAreaHeight = 80.dp

/**
 * Phrases per day for the last week, oldest on the left. One series, so one colour and no legend;
 * only the busiest day and today carry a number, and each day reads out its own count to TalkBack.
 */
@Composable
private fun WeekBars(week: List<DayCount>, today: LocalDate) {
    val longNames = stringArrayResource(R.array.weekday_long)
    val shortNames = stringArrayResource(R.array.weekday_short)
    val max = week.maxOf { it.count }.coerceAtLeast(1)
    // Bars grow up from the baseline one after another when the chart appears.
    val growth = remember { List(week.size) { Animatable(0f) } }
    LaunchedEffect(Unit) {
        growth.forEachIndexed { index, bar ->
            launch {
                delay(index * 30L)
                bar.animateTo(1f, tween(durationMillis = 360))
            }
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        week.forEachIndexed { index, day ->
            val weekdayIndex = day.date.dayOfWeek.value - 1
            val isToday = day.date == today
            val description = stringResource(R.string.home_week_bar_description, longNames[weekdayIndex], day.count)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clearAndSetSemantics { contentDescription = description },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = if (day.count > 0 && (day.count == max || isToday)) day.count.toString() else "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                Box(modifier = Modifier.height(BarAreaHeight), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        modifier = Modifier
                            .width(16.dp)
                            // An empty day keeps a sliver on the baseline so the week still reads as seven days.
                            .height(
                                if (day.count == 0) {
                                    3.dp
                                } else {
                                    maxOf(8.dp, BarAreaHeight * (day.count / max.toFloat())) * growth[index].value.coerceAtLeast(0f)
                                },
                            )
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(
                                if (day.count == 0) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.primary,
                            ),
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = shortNames[weekdayIndex],
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isToday) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * What the model can read, as a row of hand shapes; tapping one speaks its phrase. On a phone the
 * row runs to both screen edges ([bleed] is the page's side padding), so a card cut off at the
 * edge reads as "there is more", not as a clipped box.
 */
@Composable
private fun GestureSection(bleed: Dp, onSpeak: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel(text = stringResource(R.string.home_section_gestures))
        Row(
            modifier = Modifier
                .layout { measurable, constraints ->
                    val extra = bleed.roundToPx()
                    val placeable = measurable.measure(constraints.copy(maxWidth = constraints.maxWidth + 2 * extra))
                    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra, 0) }
                }
                .then(if (bleed == 0.dp) Modifier.clip(MaterialTheme.shapes.large) else Modifier)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = bleed),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SupportedGestures.forEach { gesture -> GestureCard(gesture = gesture, onSpeak = onSpeak) }
        }
        Text(
            text = stringResource(R.string.home_gestures_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun GestureCard(gesture: SupportedGesture, onSpeak: (String) -> Unit) {
    val phrase = stringResource(gesture.phraseRes)
    val name = stringResource(gesture.nameRes)
    val description = stringResource(R.string.home_gesture_description, name, phrase)
    OutlinedCard(
        onClick = { onSpeak(phrase) },
        modifier = Modifier
            .width(140.dp)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Column(modifier = Modifier.padding(6.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(StagePalette.Ink),
            ) {
                HandGlyph(
                    pose = gesture.pose,
                    bone = StagePalette.Guide,
                    joint = StagePalette.OnInk,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                )
            }
            Column(modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 4.dp)) {
                Text(text = phrase, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** The newest few phrases, each one tap from being spoken again. */
@Composable
private fun RecentSection(
    entries: List<HistoryEntry>,
    nowMillis: Long,
    zone: ZoneId,
    onSpeak: (String) -> Unit,
    onOpenHistory: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(
                text = stringResource(R.string.home_section_recent),
                modifier = Modifier.weight(1f),
            )
            if (entries.isNotEmpty()) {
                TextButton(onClick = onOpenHistory) { Text(stringResource(R.string.home_recent_all)) }
            }
        }
        OutlinedCard {
            if (entries.isEmpty()) {
                Text(
                    text = stringResource(R.string.home_recent_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            } else {
                Column {
                    entries.forEachIndexed { index, entry ->
                        RecentRow(entry = entry, nowMillis = nowMillis, zone = zone, onSpeak = onSpeak)
                        if (index < entries.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentRow(entry: HistoryEntry, nowMillis: Long, zone: ZoneId, onSpeak: (String) -> Unit) {
    val time = Instant.ofEpochMilli(entry.createdAtMillis).atZone(zone)
    val day = when (val entryDay = entryDay(entry.createdAtMillis, nowMillis, zone)) {
        EntryDay.Today -> stringResource(R.string.history_day_today)
        EntryDay.Yesterday -> stringResource(R.string.history_day_yesterday)
        is EntryDay.Earlier -> entryDay.date.format(ShortDateFormat)
    }
    val replayDescription = stringResource(R.string.history_replay_description, entry.text)
    Row(
        modifier = Modifier
            .heightIn(min = 64.dp)
            .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = entry.text, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = "$day · ${time.format(TimeFormat)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(
            onClick = { onSpeak(entry.text) },
            modifier = Modifier.semantics { contentDescription = replayDescription },
            colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.primary),
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_volume_up),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
