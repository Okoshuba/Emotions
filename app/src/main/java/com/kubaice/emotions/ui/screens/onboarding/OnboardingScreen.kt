package com.kubaice.emotions.ui.screens.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.navigation.compose.hiltViewModel
import com.kubaice.emotions.R

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.spacing_medium)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.onboarding_welcome_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_large)))

        OutlinedTextField(
            value = uiState.name,
            onValueChange = viewModel::onNameChange,
            label = { Text(stringResource(R.string.label_name)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))

        OutlinedTextField(
            value = uiState.age,
            onValueChange = viewModel::onAgeChange,
            label = { Text(stringResource(R.string.label_age)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

        Text(
            text = stringResource(R.string.label_gender),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
        ) {
            GenderOption(
                label = stringResource(R.string.gender_male),
                isSelected = uiState.gender == "М",
                onSelect = { viewModel.onGenderChange("М") },
                modifier = Modifier.weight(1f)
            )
            GenderOption(
                label = stringResource(R.string.gender_female),
                isSelected = uiState.gender == "Ж",
                onSelect = { viewModel.onGenderChange("Ж") },
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

        OutlinedTextField(
            value = uiState.zodiac,
            onValueChange = viewModel::onZodiacChange,
            label = { Text(stringResource(R.string.label_zodiac)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_large)))

        Button(
            onClick = { viewModel.completeOnboarding() },
            modifier = Modifier.fillMaxWidth(),
            enabled = uiState.name.isNotBlank() && uiState.age.isNotBlank() && uiState.gender.isNotBlank()
        ) {
            Text(stringResource(R.string.btn_start_journey))
        }
    }
}

@Composable
fun GenderOption(
    label: String,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(dimensionResource(R.dimen.onboarding_gender_option_height))
            .clickable { onSelect() },
        shape = RoundedCornerShape(dimensionResource(R.dimen.onboarding_gender_option_corner_radius)),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        border = BorderStroke(
            width = dimensionResource(R.dimen.border_width_thin),
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
