package com.kubaice.emotions.ui.screens.home

import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.kubaice.emotions.R
import com.kubaice.emotions.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    val emotionsMap = mapOf(
        stringResource(R.string.emotion_happy) to EmotionHappy,
        stringResource(R.string.emotion_sad) to EmotionSad,
        stringResource(R.string.emotion_angry) to EmotionAngry,
        stringResource(R.string.emotion_anxious) to EmotionAnxious,
        stringResource(R.string.emotion_neutral) to EmotionNeutral,
        stringResource(R.string.emotion_excited) to EmotionExcited
    )

    val selectedColor by animateColorAsState(
        targetValue = emotionsMap[uiState.selectedEmotion] ?: MaterialTheme.colorScheme.primary,
        label = "colorAnimation"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            R.string.home_title,
                            uiState.userModel?.name.orEmpty()),
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(dimensionResource(R.dimen.spacing_medium))
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(R.string.home_feeling_question),
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                emotionsMap.keys.forEach { emotionName ->
                    FilterChip(
                        selected = uiState.selectedEmotion == emotionName,
                        onClick = { viewModel.onEmotionTypeChange(emotionName) },
                        label = { Text(emotionName) },
                        modifier = Modifier.padding(dimensionResource(R.dimen.spacing_extra_small)),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = selectedColor
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_large)))
            Text(stringResource(R.string.label_intensity, uiState.intensity))
            Slider(
                value = uiState.intensity.toFloat(),
                onValueChange = { viewModel.onIntensityChange(it.toInt()) },
                valueRange = 1f..10f,
                steps = 9,
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))
            OutlinedTextField(
                value = uiState.note,
                onValueChange = viewModel::onNoteChange,
                label = { Text(stringResource(R.string.label_note_optional)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_large)))
            Button(
                onClick = { viewModel.saveEmotion() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = selectedColor,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text(stringResource(R.string.btn_save))
            }
        }
    }
}
