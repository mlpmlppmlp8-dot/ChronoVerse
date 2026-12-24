package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.EventCategory
import com.example.model.HistoricalEvent
import com.example.ui.components.BundledArtworkImage
import com.example.ui.components.CelestialOrbitBackdrop
import com.example.ui.components.GoldTagPill
import com.example.ui.components.MuseumEmptyState
import com.example.viewmodel.SelectedDate
import com.example.viewmodel.TodayHistoryUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayHistoryScreen(
    uiState: TodayHistoryUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSelectDate: (Int, Int) -> Unit,
    onStepDay: (Boolean) -> Unit,
    onJumpToday: () -> Unit,
    onJumpRandom: () -> Unit,
    onSelectCategory: (EventCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onRetrySync: () -> Unit,
    onEventClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    var showTimeDialSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .testTag("today_history_list"),
            contentPadding = PaddingValues(bottom = 112.dp)
        ) {
            // 1. Atmospheric Parallax Hero Banner
            item(key = "hero_header", contentType = "hero") {
                TodayHeroHeader(
                    uiState = uiState,
                    isDarkTheme = isDarkTheme,
                    scrollOffsetProvider = {
                        if (listState.firstVisibleItemIndex == 0) {
                            listState.firstVisibleItemScrollOffset.toFloat()
                        } else {
                            420f
                        }
                    },
                    onToggleTheme = onToggleTheme,
                    onOpenTimeDial = { showTimeDialSheet = true },
                    onStepDay = onStepDay,
                    onJumpToday = onJumpToday,
                    onJumpRandom = onJumpRandom
                )
            }

            // 2. Search Bar & Live Sync Indicator
            item(key = "search_controls", contentType = "controls") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("today_search_input"),
                        placeholder = {
                            Text(
                                text = stringResource(R.string.today_search_hint),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchChange("") },
                                    modifier = Modifier.testTag("clear_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "清除搜索"
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    )

                    AnimatedVisibility(
                        visible = uiState.isSyncing,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                            Text(
                                text = stringResource(R.string.today_syncing),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 3. Category Filter Strip
            item(key = "category_strip", contentType = "chips") {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = EventCategory.entries,
                        key = { it.name }
                    ) { category ->
                        val selected = uiState.selectedCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(category) },
                            label = {
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
                        )
                    }
                }
            }

            // 4. Status Meta Row
            item(key = "status_row", contentType = "meta") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoldTagPill(
                            text = if (uiState.isLiveData) {
                                stringResource(R.string.today_live_badge)
                            } else {
                                stringResource(R.string.today_curated_badge)
                            },
                            icon = if (uiState.isLiveData) Icons.Rounded.Public else Icons.Rounded.HistoryEdu
                        )
                        Text(
                            text = "共 ${uiState.events.size} 条史料",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onRetrySync,
                        modifier = Modifier.testTag("sync_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.today_retry),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // 5. Empty State or Editorial Timeline Event Cards
            if (uiState.events.isEmpty()) {
                item(key = "empty_events", contentType = "empty") {
                    MuseumEmptyState(
                        icon = Icons.Rounded.Explore,
                        title = stringResource(R.string.today_empty_title),
                        description = stringResource(R.string.today_empty_desc),
                        action = {
                            FilledTonalButton(
                                onClick = {
                                    onSearchChange("")
                                    onSelectCategory(EventCategory.ALL)
                                },
                                modifier = Modifier.testTag("reset_filter_button")
                            ) {
                                Text("重置全部筛选")
                            }
                        }
                    )
                }
            } else {
                items(
                    items = uiState.events,
                    key = { it.id },
                    contentType = { "event_card" }
                ) { event ->
                    HistoricalTimelineCard(
                        event = event,
                        onClick = { onEventClick(event.id) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }

    if (showTimeDialSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showTimeDialSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            TimeMachineDialSheetContent(
                initialDate = uiState.selectedDate,
                onConfirm = { m, d ->
                    onSelectDate(m, d)
                    showTimeDialSheet = false
                }
            )
        }
    }
}

@Composable
private fun TodayHeroHeader(
    uiState: TodayHistoryUiState,
    isDarkTheme: Boolean,
    scrollOffsetProvider: () -> Float,
    onToggleTheme: () -> Unit,
    onOpenTimeDial: () -> Unit,
    onStepDay: (Boolean) -> Unit,
    onJumpToday: () -> Unit,
    onJumpRandom: () -> Unit
) {
    val backgroundColor = MaterialTheme.colorScheme.background
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(292.dp)
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
    ) {
        BundledArtworkImage(
            drawableRes = R.drawable.img_hero_chronicle_1798096521858,
            contentDescription = stringResource(R.string.cd_hero_art),
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val offset = scrollOffsetProvider()
                    translationY = offset * 0.35f
                    scaleX = 1.06f
                    scaleY = 1.06f
                }
        )

        // Cinematic dark gradient veil ensuring razor-sharp legibility in both light and dark modes
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xAA0C0F17),
                            Color(0x880C0F17),
                            backgroundColor.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        CelestialOrbitBackdrop(
            modifier = Modifier.fillMaxSize(),
            ringColor = Color(0xFFE6BE6C)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar inside Hero
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.today_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE6BE6C)
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFF6F1E8)
                    )
                }

                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("theme_toggle_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0x551B2233),
                        border = BorderStroke(1.dp, Color(0x66E6BE6C)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = stringResource(R.string.toggle_theme),
                                tint = Color(0xFFE6BE6C),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Center Monumental Date Display with Prev/Next Steppers
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { onStepDay(false) },
                    modifier = Modifier.testTag("prev_day_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0x55111521),
                        border = BorderStroke(1.dp, Color(0x55E6BE6C)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.today_prev_day),
                                tint = Color(0xFFF4EFE6),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenTimeDial)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("hero_date_picker_trigger")
                ) {
                    Text(
                        text = uiState.selectedDate.displayTitle,
                        style = MaterialTheme.typography.displayLarge,
                        color = Color(0xFFFDF5E6)
                    )
                    Text(
                        text = if (uiState.isToday) "历史上的今日风云 · 点击拨动时空" else "时空穿越坐标 · 点击切换日期",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFE6BE6C)
                    )
                }

                IconButton(
                    onClick = { onStepDay(true) },
                    modifier = Modifier.testTag("next_day_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0x55111521),
                        border = BorderStroke(1.dp, Color(0x55E6BE6C)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = stringResource(R.string.today_next_day),
                                tint = Color(0xFFF4EFE6),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Action Bar: Time Dial, Random Jump, Back to Today
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onOpenTimeDial,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_time_dial_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.today_pick_date), maxLines = 1)
                }

                FilledTonalButton(
                    onClick = onJumpRandom,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("random_day_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color(0xCC1E263A),
                        contentColor = Color(0xFFF4EFE6)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Casino,
                        contentDescription = null,
                        tint = Color(0xFFE6BE6C),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.today_random_day), maxLines = 1)
                }

                if (!uiState.isToday) {
                    IconButton(
                        onClick = onJumpToday,
                        modifier = Modifier.testTag("jump_today_button")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Today,
                                    contentDescription = stringResource(R.string.today_jump_today),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoricalTimelineCard(
    event: HistoricalEvent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("event_card_${event.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left Monumental Year Column & Golden Rail
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(68.dp)
            ) {
                Text(
                    text = event.yearBadgeSuffix,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = event.formattedYear,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(34.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                event.yearsAgoFrom()?.let { ago ->
                    Text(
                        text = ago.replace("距今 ", ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            // Right Editorial Content
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GoldTagPill(
                        text = event.category.label,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    GoldTagPill(
                        text = event.region,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = event.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Optional Crisp Thumbnail via Coil
            if (!event.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(event.thumbnailUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = stringResource(R.string.cd_event_thumb),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                )
            }
        }
    }
}

@Composable
private fun TimeMachineDialSheetContent(
    initialDate: SelectedDate,
    onConfirm: (Int, Int) -> Unit
) {
    var pickedMonth by remember { mutableIntStateOf(initialDate.month) }
    var pickedDay by remember { mutableIntStateOf(initialDate.day) }
    val maxDay = SelectedDate.daysInMonth(pickedMonth)
    if (pickedDay > maxDay) pickedDay = maxDay

    val legendaryDates = remember {
        listOf(
            Triple("登月奇迹", 7, 20),
            Triple("晶体管诞生", 12, 23),
            Triple("君士坦丁堡", 5, 29),
            Triple("发现新大陆", 10, 12),
            Triple("地出瞬间", 12, 24)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.today_time_dial_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.today_time_dial_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Legendary Quick Presets
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(legendaryDates, key = { it.first }) { (label, m, d) ->
                FilterChip(
                    selected = pickedMonth == m && pickedDay == d,
                    onClick = {
                        pickedMonth = m
                        pickedDay = d
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("$label · ${m}/${d}") }
                )
            }
        }

        // Month selector
        Text(
            text = "选择月份（${pickedMonth} 月）",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items((1..12).toList(), key = { it }) { m ->
                val active = m == pickedMonth
                FilterChip(
                    selected = active,
                    onClick = { pickedMonth = m },
                    label = { Text("${m}月") },
                    modifier = Modifier.testTag("dial_month_$m")
                )
            }
        }

        // Day selector
        Text(
            text = "选择日期（${pickedDay} 日）",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items((1..maxDay).toList(), key = { it }) { d ->
                val active = d == pickedDay
                FilterChip(
                    selected = active,
                    onClick = { pickedDay = d },
                    label = { Text("${d}日") },
                    modifier = Modifier.testTag("dial_day_$d")
                )
            }
        }

        Button(
            onClick = { onConfirm(pickedMonth, pickedDay) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("confirm_time_travel_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "${stringResource(R.string.today_confirm_travel)} · ${pickedMonth}月${pickedDay}日",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
