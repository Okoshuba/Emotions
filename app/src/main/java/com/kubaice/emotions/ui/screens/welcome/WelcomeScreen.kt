package com.kubaice.emotions.ui.screens.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import com.kubaice.emotions.R

@Composable
fun WelcomeScreen() {

    WelcomeScreenContent()
}

@Composable
private fun WelcomeScreenContent() {

    Column(
        modifier = Modifier
            .background(colorResource(R.color.background_primary))
    ) {

    }
}

@Composable
@Preview
fun WelcomeScreenPreview() {

    WelcomeScreenContent()
}