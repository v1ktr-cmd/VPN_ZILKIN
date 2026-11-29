package com.khti.fastikvpn.ui.screens.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.khti.fastikvpn.core.constants.Dimens
import com.khti.fastikvpn.core.theme.FastikTheme

@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().padding(Dimens.ScreenPadding)) {
        Text(
            text = "Профиль",
            style = MaterialTheme.typography.headlineMedium,
            color = FastikTheme.colors.title,
            modifier = Modifier.align(Alignment.TopStart).padding(top = 24.dp)
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Информация о профиле появится позже",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}
