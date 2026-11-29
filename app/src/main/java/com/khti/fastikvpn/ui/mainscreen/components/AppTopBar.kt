package com.khti.fastikvpn.ui.mainscreen.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khti.fastikvpn.R
import com.khti.fastikvpn.core.theme.FastikTheme

@Composable
fun AppTopBar(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineMedium,
        color = FastikTheme.colors.title,
        modifier = modifier
    )
}
