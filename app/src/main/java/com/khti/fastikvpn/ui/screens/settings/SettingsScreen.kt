package com.khti.fastikvpn.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.khti.fastikvpn.R
import com.khti.fastikvpn.core.constants.Dimens
import com.khti.fastikvpn.core.model.ThemeMode
import com.khti.fastikvpn.core.theme.FastikTheme

@Composable
fun SettingsScreen(
    onThemeSelected: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().padding(Dimens.ScreenPadding)) {
        Text(
            text = "Настройки",
            style = MaterialTheme.typography.headlineMedium,
            color = FastikTheme.colors.title,
            modifier = Modifier.align(Alignment.TopStart).padding(top = 24.dp)
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.theme_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                modifier = Modifier.padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { onThemeSelected(ThemeMode.DARK) }) {
                    Text(stringResource(R.string.theme_dark))
                }
                Button(onClick = { onThemeSelected(ThemeMode.LIGHT) }) {
                    Text(stringResource(R.string.theme_light))
                }
                Button(onClick = { onThemeSelected(ThemeMode.SYSTEM) }) {
                    Text(stringResource(R.string.theme_system))
                }
            }
        }
    }
}
