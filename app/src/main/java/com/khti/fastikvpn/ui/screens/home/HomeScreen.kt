package com.khti.fastikvpn.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.khti.fastikvpn.core.constants.Dimens
import com.khti.fastikvpn.core.model.ConnectionState
import com.khti.fastikvpn.ui.mainscreen.components.AppTopBar
import com.khti.fastikvpn.ui.screens.home.components.ConnectionStatusText
import com.khti.fastikvpn.ui.screens.home.components.IpInfoRow
import com.khti.fastikvpn.ui.screens.home.components.StatusDetails
import com.khti.fastikvpn.ui.screens.home.components.VpnConnectButton

@Composable
fun HomeScreen(
    state: HomeUiState,
    onConnectClick: () -> Unit,
    onIpCardClick: () -> Unit,
    onPingRefreshClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val requestConnect = rememberVpnPermissionRequest(onReady = onConnectClick)

    Box(modifier = modifier.fillMaxSize().padding(Dimens.ScreenPadding)) {
        AppTopBar(modifier = Modifier.align(Alignment.TopStart).padding(top = 24.dp))

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(modifier = Modifier.size(48.dp))

            VpnConnectButton(
                connectionState = state.connectionState,
                onClick = {
                    if (state.connectionState == ConnectionState.DISCONNECTED) {
                        requestConnect()
                    } else {
                        onConnectClick()
                    }
                },
                enabled = state.isAuthorized
            )

            ConnectionStatusText(
                connectionState = state.connectionState,
                modifier = Modifier.padding(top = 24.dp)
            )

            StatusDetails(
                error = state.error,
                session = state.session,
                isConnected = state.connectionState == ConnectionState.CONNECTED
            )
        }

        IpInfoRow(
            ipAddress = state.ipAddress,
            isIpLoading = state.isIpLoading,
            pingMs = state.pingMs,
            isPingLoading = state.isPingLoading,
            isPingVisible = state.isPingVisible,
            canRefreshPing = state.connectionState == ConnectionState.CONNECTED,
            onCardClick = onIpCardClick,
            onRefreshPingClick = onPingRefreshClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = Dimens.SpacingM)
        )
    }
}
