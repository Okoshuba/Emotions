package com.kubaice.emotions.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import com.kubaice.emotions.R
import com.kubaice.emotions.data.db.emotion.EmotionEntity
import com.kubaice.emotions.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val monthYearFormat = SimpleDateFormat("LLLL yyyy", Locale.getDefault())
    val monthYearText = monthYearFormat.format(uiState.currentDate.time).replaceFirstChar { it.uppercase() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.calendar_title)) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = dimensionResource(R.dimen.spacing_medium))
        ) {
            // Header with Arrows
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = dimensionResource(R.dimen.spacing_small)),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.previousMonth() }) {
                    Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Previous Month")
                }
                Text(
                    text = monthYearText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { viewModel.nextMonth() }) {
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Next Month")
                }
            }

            // Days of week header
            Row(modifier = Modifier.fillMaxWidth()) {
                val daysOfWeek = listOf(
                    R.string.day_mon,
                    R.string.day_tue,
                    R.string.day_wed,
                    R.string.day_thu,
                    R.string.day_fri,
                    R.string.day_sat,
                    R.string.day_sun
                )
                daysOfWeek.forEach { dayResId ->
                    Text(
                        text = stringResource(dayResId),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))

            // Calendar Grid
            CalendarGrid(
                currentDate = uiState.currentDate,
                selectedDate = uiState.selectedDate,
                emotionsByDay = uiState.emotionsByDay,
                onDayClick = { viewModel.selectDate(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = dimensionResource(R.dimen.spacing_medium)))

            // Selected Day Emotions List
            if (uiState.selectedDate != null) {
                Text(
                    text = SimpleDateFormat("d MMMM", Locale.getDefault()).format(uiState.selectedDate!!.time),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_small))
                )

                if (uiState.emotionsForSelectedDay.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Нет записей за этот день", color = MaterialTheme.colorScheme.outline)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                        contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.spacing_medium))
                    ) {
                        items(uiState.emotionsForSelectedDay) { emotion ->
                            EmotionDetailItem(emotion)
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Выберите день, чтобы увидеть детали", color = MaterialTheme.colorScheme.outline)
                }
            }
        }
    }
}

@Composable
fun CalendarGrid(
    currentDate: Calendar,
    selectedDate: Calendar?,
    emotionsByDay: Map<Int, EmotionEntity>,
    onDayClick: (Int) -> Unit
) {
    val calendar = currentDate.clone() as Calendar
    calendar.set(Calendar.DAY_OF_MONTH, 1)

    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
    val emptyCellsBefore = if (firstDayOfWeek == Calendar.SUNDAY) 6 else firstDayOfWeek - 2

    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val totalCells = emptyCellsBefore + daysInMonth

    val emotionsMap = mapOf(
        stringResource(R.string.emotion_happy) to EmotionHappy,
        stringResource(R.string.emotion_sad) to EmotionSad,
        stringResource(R.string.emotion_angry) to EmotionAngry,
        stringResource(R.string.emotion_anxious) to EmotionAnxious,
        stringResource(R.string.emotion_neutral) to EmotionNeutral,
        stringResource(R.string.emotion_excited) to EmotionExcited
    )

    val today = Calendar.getInstance()

    LazyVerticalGrid(
        columns = GridCells.Fixed(7),
        modifier = Modifier.fillMaxWidth().heightIn(max = dimensionResource(R.dimen.calendar_grid_max_height))
    ) {
        items(totalCells) { index ->
            if (index >= emptyCellsBefore) {
                val day = index - emptyCellsBefore + 1
                val emotion = emotionsByDay[day]
                val dotColor = emotion?.let { emotionsMap[it.emotionType] } ?: Color.Transparent
                val isSelected = selectedDate?.get(Calendar.DAY_OF_MONTH) == day &&
                                 selectedDate.get(Calendar.MONTH) == currentDate.get(Calendar.MONTH) &&
                                 selectedDate.get(Calendar.YEAR) == currentDate.get(Calendar.YEAR)

                val isToday = day == today.get(Calendar.DAY_OF_MONTH) &&
                              currentDate.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
                              currentDate.get(Calendar.YEAR) == today.get(Calendar.YEAR)

                DayCell(
                    day = day,
                    dotColor = dotColor,
                    isSelected = isSelected,
                    isToday = isToday,
                    onClick = { onDayClick(day) }
                )
            } else {
                Box(modifier = Modifier.aspectRatio(1f))
            }
        }
    }
}

@Composable
fun DayCell(day: Int, dotColor: Color, isSelected: Boolean, isToday: Boolean, onClick: () -> Unit) {
    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val contentColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
        isToday -> Color.Red
        else -> MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(dimensionResource(R.dimen.spacing_tiny))
            .clip(RoundedCornerShape(dimensionResource(R.dimen.chip_corner_radius)))
            .background(backgroundColor)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = day.toString(),
            style = MaterialTheme.typography.bodyLarge,
            color = contentColor,
            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_extra_small)))
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.calendar_day_marker_size))
                .clip(CircleShape)
                .background(dotColor)
        )
    }
}

@Composable
fun EmotionDetailItem(emotion: EmotionEntity) {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    val time = sdf.format(Date(emotion.timestamp))

    val emotionsMap = mapOf(
        stringResource(R.string.emotion_happy) to EmotionHappy,
        stringResource(R.string.emotion_sad) to EmotionSad,
        stringResource(R.string.emotion_angry) to EmotionAngry,
        stringResource(R.string.emotion_anxious) to EmotionAnxious,
        stringResource(R.string.emotion_neutral) to EmotionNeutral,
        stringResource(R.string.emotion_excited) to EmotionExcited
    )
    val emotionColor = emotionsMap[emotion.emotionType] ?: MaterialTheme.colorScheme.primary

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.spacing_medium))) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(dimensionResource(R.dimen.calendar_emotion_marker_size))
                            .clip(CircleShape)
                            .background(emotionColor)
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_small)))
                    Text(text = emotion.emotionType, style = MaterialTheme.typography.titleMedium)
                }
                Text(text = time, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))

            Row(verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = { emotion.intensity / 10f },
                    modifier = Modifier
                        .weight(1f)
                        .height(dimensionResource(R.dimen.calendar_intensity_bar_height))
                        .clip(CircleShape),
                    color = emotionColor,
                    trackColor = emotionColor.copy(alpha = 0.2f)
                )
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_medium_small)))
                Text(
                    text = "${emotion.intensity}/10",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (emotion.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                Text(
                    text = emotion.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
