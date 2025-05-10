package com.kubaice.emotions.ui.screens.tips

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.kubaice.emotions.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipsScreen() {
    val tips = listOf(
        R.string.tip_1,
        R.string.tip_2,
        R.string.tip_3,
        R.string.tip_4,
        R.string.tip_5
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.tips_title)) }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(dimensionResource(R.dimen.spacing_medium))
        ) {
            items(tips) { tipRes ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = dimensionResource(R.dimen.spacing_small))
                ) {
                    Row(
                        modifier = Modifier.padding(dimensionResource(R.dimen.spacing_medium)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_medium)))
                        Text(text = stringResource(tipRes), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
