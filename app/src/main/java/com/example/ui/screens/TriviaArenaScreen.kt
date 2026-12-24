package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.TriviaEventItem
import com.example.ui.components.GoldTagPill
import com.example.ui.components.MuseumSectionHeader
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.JadeSuccess
import com.example.viewmodel.TriviaMode
import com.example.viewmodel.TriviaUiState
import kotlin.math.roundToInt

@Composable
fun TriviaArenaScreen(
    uiState: TriviaUiState,
    onSwitchMode: (TriviaMode) -> Unit,
    onAnswerDuel: (String) -> Unit,
    onGuessedYearChange: (Int) -> Unit,
    onSubmitYearGuess: () -> Unit,
    onNextRound: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .testTag("trivia_arena_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "trivia_header") {
                MuseumSectionHeader(
                    eyebrow = "CHRONO DETECTIVE ARENA",
                    title = stringResource(R.string.trivia_title),
                    subtitle = stringResource(R.string.trivia_subtitle)
                )
            }

            // Scoreboard & Rank Banner
            item(key = "trivia_scoreboard") {
                Card(
                    shape = RoundedCornerShape(22.dp),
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GoldTagPill(
                                text = uiState.rankTitle,
                                icon = Icons.Rounded.EmojiEvents
                            )
                            Text(
                                text = "第 ${uiState.roundNumber} 轮",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatPillBox(
                                label = stringResource(R.string.trivia_score),
                                value = "${uiState.score}",
                                accent = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            StatPillBox(
                                label = stringResource(R.string.trivia_streak),
                                value = "${uiState.streak}",
                                accent = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.weight(1f)
                            )
                            StatPillBox(
                                label = stringResource(R.string.trivia_best),
                                value = "${uiState.bestStreak}",
                                accent = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Mode Switcher
            item(key = "trivia_mode_switcher") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = uiState.mode == TriviaMode.CHRONO_DUEL,
                        onClick = { onSwitchMode(TriviaMode.CHRONO_DUEL) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.CompareArrows,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.testTag("mode_chrono_duel")
                    ) {
                        Text(stringResource(R.string.trivia_mode_duel))
                    }
                    SegmentedButton(
                        selected = uiState.mode == TriviaMode.YEAR_GUESSER,
                        onClick = { onSwitchMode(TriviaMode.YEAR_GUESSER) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.testTag("mode_year_guesser")
                    ) {
                        Text(stringResource(R.string.trivia_mode_year))
                    }
                }
            }

            // Active Game Stage
            item(key = "trivia_stage") {
                if (uiState.mode == TriviaMode.CHRONO_DUEL) {
                    ChronoDuelStage(
                        uiState = uiState,
                        onChoose = onAnswerDuel
                    )
                } else {
                    YearGuesserStage(
                        uiState = uiState,
                        onYearChange = onGuessedYearChange,
                        onSubmit = onSubmitYearGuess
                    )
                }
            }

            // Animated Reveal Feedback & Next Round CTA
            item(key = "trivia_feedback") {
                AnimatedVisibility(
                    visible = uiState.isRoundRevealed,
                    enter = fadeIn() + slideInVertically { it / 3 }
                ) {
                    val accentColor = if (uiState.lastRoundCorrect) JadeSuccess else CrimsonAlert
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = accentColor.copy(alpha = 0.14f)
                        ),
                        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.65f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (uiState.lastRoundCorrect) {
                                        Icons.Rounded.CheckCircle
                                    } else {
                                        Icons.Rounded.Cancel
                                    },
                                    contentDescription = null,
                                    tint = accentColor
                                )
                                Text(
                                    text = if (uiState.lastRoundCorrect) {
                                        "${stringResource(R.string.trivia_correct)} (+${uiState.lastRoundPoints} 分)"
                                    } else {
                                        stringResource(R.string.trivia_wrong)
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = accentColor
                                )
                            }

                            Text(
                                text = uiState.feedbackDetail,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Button(
                                onClick = onNextRound,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("trivia_next_round_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(stringResource(R.string.trivia_next_round))
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(88.dp)) }
        }
    }
}

@Composable
private fun ChronoDuelStage(
    uiState: TriviaUiState,
    onChoose: (String) -> Unit
) {
    val left = uiState.duelLeft ?: return
    val right = uiState.duelRight ?: return
    val earlierId = if (left.year <= right.year) left.id else right.id

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.trivia_duel_prompt),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )

        DuelChoiceCard(
            item = left,
            optionBadge = "事件 A",
            revealed = uiState.isRoundRevealed,
            isEarlier = left.id == earlierId,
            wasSelected = uiState.selectedDuelId == left.id,
            onClick = { onChoose(left.id) },
            testTag = "duel_option_left"
        )

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            GoldTagPill(
                text = "VS · 谁更早诞生？",
                icon = Icons.Rounded.LocalFireDepartment
            )
        }

        DuelChoiceCard(
            item = right,
            optionBadge = "事件 B",
            revealed = uiState.isRoundRevealed,
            isEarlier = right.id == earlierId,
            wasSelected = uiState.selectedDuelId == right.id,
            onClick = { onChoose(right.id) },
            testTag = "duel_option_right"
        )
    }
}

@Composable
private fun DuelChoiceCard(
    item: TriviaEventItem,
    optionBadge: String,
    revealed: Boolean,
    isEarlier: Boolean,
    wasSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            revealed && isEarlier -> JadeSuccess
            revealed && wasSelected && !isEarlier -> CrimsonAlert
            else -> MaterialTheme.colorScheme.outlineVariant
        },
        label = "duel_border_color"
    )

    Card(
        onClick = onClick,
        enabled = !revealed,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(if (revealed && (isEarlier || wasSelected)) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GoldTagPill(text = "$optionBadge · ${item.region}")
                if (revealed) {
                    Text(
                        text = item.formattedYear,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isEarlier) JadeSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = item.hint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun YearGuesserStage(
    uiState: TriviaUiState,
    onYearChange: (Int) -> Unit,
    onSubmit: () -> Unit
) {
    val target = uiState.yearTarget ?: return
    val formattedGuess = if (uiState.guessedYear < 0) {
        "公元前 ${-uiState.guessedYear} 年"
    } else {
        "公元 ${uiState.guessedYear} 年"
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Psychology,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.trivia_year_prompt),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            GoldTagPill(text = target.region)

            Text(
                text = target.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "线索：${target.hint}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "你的时空锁定",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formattedGuess,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("year_guess_display")
                    )
                }
            }

            Slider(
                value = uiState.guessedYear.toFloat(),
                onValueChange = { onYearChange(it.roundToInt()) },
                valueRange = -2600f..2000f,
                enabled = !uiState.isRoundRevealed,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("year_guess_slider")
            )

            if (!uiState.isRoundRevealed) {
                Button(
                    onClick = onSubmit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_year_guess_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(stringResource(R.string.trivia_submit_guess))
                }
            }
        }
    }
}

@Composable
private fun StatPillBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
