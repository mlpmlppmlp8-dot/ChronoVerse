package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.WorldEpoch
import com.example.ui.components.BundledArtworkImage
import com.example.ui.components.GoldTagPill
import com.example.ui.components.MuseumSectionHeader
import com.example.ui.components.toDrawableRes
import com.example.viewmodel.AtlasUiState
import com.example.viewmodel.CivilizationSnapshot
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CivilizationAtlasScreen(
    uiState: AtlasUiState,
    onYearChange: (Int) -> Unit,
    onSelectCivilization: (String) -> Unit,
    onEpochClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val quickYears = remember {
        listOf(
            "大金字塔" to -2560,
            "轴心时代" to -480,
            "秦汉罗马" to -200,
            "盛唐巴格达" to 750,
            "大航海" to 1492,
            "工业蒸汽" to 1850,
            "星辰大海" to 1969
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp)
                .testTag("atlas_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Header
            item(key = "atlas_header") {
                MuseumSectionHeader(
                    eyebrow = "FIVE MILLENNIA COSMIC ORBIT",
                    title = stringResource(R.string.atlas_title),
                    subtitle = stringResource(R.string.atlas_subtitle)
                )
            }

            // 2. Interactive Cosmic Astrolabe & Time Scrubber Card
            item(key = "astrolabe_stage") {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.atlas_slice_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = uiState.formattedYear,
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("atlas_year_display")
                                )
                            }
                            GoldTagPill(
                                text = "6 大文明共时",
                                icon = Icons.Rounded.AutoAwesome
                            )
                        }

                        // Custom GPU-smooth Astrolabe Orbit Visualization
                        CivilizationStarOrbitCanvas(
                            selectedYear = uiState.selectedYear,
                            snapshots = uiState.snapshots,
                            selectedCivId = uiState.selectedCivilizationId,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFF0E1320))
                        )

                        // Interactive Year Scrubber Slider (-3000 to 2026)
                        Column {
                            Slider(
                                value = uiState.selectedYear.toFloat(),
                                onValueChange = { onYearChange(it.roundToInt()) },
                                valueRange = -3000f..2026f,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("atlas_year_slider")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("3000 BCE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("公元元年", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("2026 CE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        // Iconic Era Quick-Jump Chips
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(quickYears, key = { it.first }) { (label, yr) ->
                                val isClose = kotlin.math.abs(uiState.selectedYear - yr) <= 40
                                FilterChip(
                                    selected = isClose,
                                    onClick = { onYearChange(yr) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.testTag("preset_year_$yr")
                                )
                            }
                        }
                    }
                }
            }

            // 3. Six Civilizations Synchronous Snapshot Strip
            item(key = "civ_selector_strip") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(
                        items = uiState.snapshots,
                        key = { it.track.id }
                    ) { snapshot ->
                        val selected = snapshot.track.id == uiState.selectedCivilizationId
                        val accent = Color(snapshot.track.accentColorHex)
                        Surface(
                            onClick = { onSelectCivilization(snapshot.track.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                width = if (selected) 1.6.dp else 1.dp,
                                color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.testTag("civ_chip_${snapshot.track.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                                Column {
                                    Text(
                                        text = snapshot.track.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = snapshot.activePhase.empireName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Focused Civilization Spotlight Card
            uiState.selectedSnapshot?.let { active ->
                item(key = "civ_spotlight") {
                    CivilizationSpotlightCard(
                        snapshot = active,
                        formattedYear = uiState.formattedYear
                    )
                }
            }

            // 5. Six World Epochs Gallery
            item(key = "epochs_header") {
                Spacer(modifier = Modifier.height(6.dp))
                MuseumSectionHeader(
                    eyebrow = "SIX GRAND CHAPTERS",
                    title = stringResource(R.string.atlas_epochs_title),
                    subtitle = stringResource(R.string.atlas_epochs_subtitle)
                )
            }

            items(
                items = uiState.epochs,
                key = { it.id },
                contentType = { "epoch_card" }
            ) { epoch ->
                EpochShowcaseCard(
                    epoch = epoch,
                    onClick = { onEpochClick(epoch.id) }
                )
            }

            item { Spacer(modifier = Modifier.height(88.dp)) }
        }
    }
}

@Composable
private fun CivilizationStarOrbitCanvas(
    selectedYear: Int,
    snapshots: List<CivilizationSnapshot>,
    selectedCivId: String,
    modifier: Modifier = Modifier
) {
    val normalizedProgress = ((selectedYear + 3000f) / 5026f).coerceIn(0f, 1f)
    val animatedAngleOffset by animateFloatAsState(
        targetValue = normalizedProgress * 300f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "orbit_rotation"
    )

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.52f)
            val maxR = size.minDimension * 0.43f

            // Deep starlight radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x38E6BE6C), Color(0x0A82B6FF), Color.Transparent),
                    center = center,
                    radius = maxR * 1.45f
                ),
                radius = maxR * 1.45f,
                center = center
            )

            // Concentric astrolabe rings & degree ticks
            listOf(0.38f, 0.66f, 0.96f).forEachIndexed { idx, factor ->
                val r = maxR * factor
                drawCircle(
                    color = Color(0xFFE6BE6C).copy(alpha = 0.16f + idx * 0.05f),
                    radius = r,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Progress golden sweep arc on outermost ring
            drawArc(
                color = Color(0xFFE6BE6C).copy(alpha = 0.72f),
                startAngle = -90f,
                sweepAngle = 360f * normalizedProgress,
                useCenter = false,
                topLeft = Offset(center.x - maxR * 0.96f, center.y - maxR * 0.96f),
                size = androidx.compose.ui.geometry.Size(maxR * 1.92f, maxR * 1.92f),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Plot the 6 civilizations as luminous celestial planets along orbital rings
            snapshots.forEachIndexed { index, snap ->
                val accent = Color(snap.track.accentColorHex)
                val isSelected = snap.track.id == selectedCivId
                val orbitFraction = if (index % 2 == 0) 0.66f else 0.96f
                val angleDeg = (index * 60f) + animatedAngleOffset * (if (index % 2 == 0) 1f else 0.65f) - 90f
                val rad = Math.toRadians(angleDeg.toDouble())
                val px = center.x + (maxR * orbitFraction * cos(rad)).toFloat()
                val py = center.y + (maxR * orbitFraction * sin(rad)).toFloat()
                val nodeCenter = Offset(px, py)

                // Connecting golden ray to center when selected
                if (isSelected) {
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xAAFFE6B0), accent),
                            start = center,
                            end = nodeCenter
                        ),
                        start = center,
                        end = nodeCenter,
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = accent.copy(alpha = 0.28f),
                        radius = 18.dp.toPx(),
                        center = nodeCenter
                    )
                }

                drawCircle(
                    color = accent,
                    radius = if (isSelected) 7.5.dp.toPx() else 5.dp.toPx(),
                    center = nodeCenter
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = if (isSelected) 2.6.dp.toPx() else 1.8.dp.toPx(),
                    center = nodeCenter
                )
            }

            // Center astrolabe core sun
            drawCircle(
                color = Color(0xFFE6BE6C),
                radius = 7.dp.toPx(),
                center = center
            )
            drawCircle(
                color = Color(0xFF0E1320),
                radius = 3.dp.toPx(),
                center = center
            )
        }

        // Subtle overlay badge in top-right corner
        Text(
            text = "ASTROLABE · 3000 BCE — 2026 CE",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xAAE6BE6C),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        )
    }
}

@Composable
private fun CivilizationSpotlightCard(
    snapshot: CivilizationSnapshot,
    formattedYear: String
) {
    val accent = Color(snapshot.track.accentColorHex)
    val phase = snapshot.activePhase

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GoldTagPill(
                    text = "${snapshot.track.name} · ${snapshot.track.regionTag}",
                    containerColor = accent.copy(alpha = 0.2f),
                    contentColor = accent
                )
                Text(
                    text = formattedYear,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = phase.empireName,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = phase.highlight,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationCity,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text("核心都城", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(phase.capital, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text("文明丰碑", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(phase.landmark, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EpochShowcaseCard(
    epoch: WorldEpoch,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("epoch_card_${epoch.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 8.5f)
            ) {
                BundledArtworkImage(
                    drawableRes = epoch.artwork.toDrawableRes(),
                    contentDescription = epoch.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xCC0C0F17))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = epoch.spanText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE6BE6C)
                    )
                    Text(
                        text = epoch.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFF7F2E8)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = epoch.subtitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = epoch.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "进入纪元详情",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
