package com.khti.fastikvpn.ui.screens.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.khti.fastikvpn.R
import com.khti.fastikvpn.core.constants.Dimens
import com.khti.fastikvpn.core.model.ConnectionState
import com.khti.fastikvpn.core.theme.FastikTheme

@Composable
fun VpnConnectButton(
    connectionState: ConnectionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .padding(Dimens.SpacingXl)
            .size(Dimens.FirstCircle)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        FastikTheme.colors.connectGradientStart,
                        FastikTheme.colors.connectGradientEnd
                    )
                )
            )
            .alpha(if (enabled) 1f else 0.5f)
            .clickable(
                enabled = enabled && connectionState != ConnectionState.CONNECTING
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (connectionState == ConnectionState.CONNECTING) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(64.dp))
        } else {
            Image(
                painter = painterResource(id = R.drawable.ic_shield),
                contentDescription = "VPN Shield",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.tint(Color.White, BlendMode.SrcIn)
            )
        }
    }
}
