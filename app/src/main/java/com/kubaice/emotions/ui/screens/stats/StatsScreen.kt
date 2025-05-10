package com.kubaice.emotions.ui.screens.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kubaice.emotions.R
import com.kubaice.emotions.domain.StatsPeriod
import com.kubaice.emotions.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    viewModel: StatsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val emotionsMap = mapOf(
        stringResource(R.string.emotion_happy) to EmotionHappy,
        stringResource(R.string.emotion_sad) to EmotionSad,
        stringResource(R.string.emotion_angry) to EmotionAngry,
        stringResource(R.string.emotion_anxious) to EmotionAnxious,
        stringResource(R.string.emotion_neutral) to EmotionNeutral,
        stringResource(R.string.emotion_excited) to EmotionExcited
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.stats_title)) }
            )
        }
    ) { padding ->
        if (uiState.availablePeriods.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Пока данных нет, добавьте запись на главном экране",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(dimensionResource(R.dimen.spacing_extra_large))
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(dimensionResource(R.dimen.spacing_medium))
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Period Selection Chips (Dynamic)
                if (uiState.availablePeriods.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.spacing_small),
                            Alignment.CenterHorizontally
                        )
                    ) {
                        uiState.availablePeriods.forEach { period ->
                            FilterChip(
                                selected = uiState.selectedPeriod == period,
                                onClick = { viewModel.selectPeriod(period) },
                                label = {
                                    Text(
                                        when (period) {
                                            StatsPeriod.DAY -> stringResource(R.string.stats_period_day)
                                            StatsPeriod.WEEK -> stringResource(R.string.stats_period_week)
                                            StatsPeriod.MONTH -> stringResource(R.string.stats_period_month)
                                            StatsPeriod.YEAR -> stringResource(R.string.stats_period_year)
                                        }
                                    )
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_large)))
                }

                // Donut Chart
                Box(
                    modifier = Modifier.size(dimensionResource(R.dimen.stats_donut_chart_size)),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.emotionStats.isEmpty()) {
                        Text(
                            text = stringResource(R.string.stats_no_data),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        DonutChart(stats = uiState.emotionStats, emotionsMap = emotionsMap)
                    }
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        modifier = Modifier.size(dimensionResource(R.dimen.stats_profile_icon_size)),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    )
                }

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_extra_large)))

                Text(
                    stringResource(R.string.stats_distribution_header),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(uiState.emotionStats.toList().sortedByDescending { it.second }) { (emotion, count) ->
                        val color = emotionsMap[emotion] ?: MaterialTheme.colorScheme.primary
                        val total = uiState.emotionStats.values.sum().coerceAtLeast(1)
                        val progress = count.toFloat() / total.toFloat()

                        Column(modifier = Modifier.padding(vertical = dimensionResource(R.dimen.spacing_small))) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                              ) {
                                Text(text = emotion)
                                Text(text = count.toString(), style = MaterialTheme.typography.bodyLarge)
                            }
                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_extra_small)))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth(),
                                color = color,
                                trackColor = color.copy(alpha = 0.2f),
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DonutChart(
    stats: Map<String, Int>,
    emotionsMap: Map<String, Color>,
    modifier: Modifier = Modifier
) {
    val total = stats.values.sum().toFloat()
    if (total == 0f) return

    val chartSize = dimensionResource(R.dimen.stats_donut_chart_size)
    val strokeWidth = dimensionResource(R.dimen.stats_donut_chart_stroke_width)

    Canvas(modifier = modifier.size(chartSize)) {
        var startAngle = -90f
        stats.forEach { (emotion, count) ->
            val sweepAngle = (count / total) * 360f
            drawArc(
                color = emotionsMap[emotion] ?: Color.Gray,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Butt)
            )
            startAngle += sweepAngle
        }
    }
}
