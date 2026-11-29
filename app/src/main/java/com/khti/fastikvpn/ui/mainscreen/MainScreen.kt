package com.khti.fastikvpn.ui.mainscreen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khti.fastikvpn.core.model.ThemeMode
import com.khti.fastikvpn.ui.mainscreen.components.AppBottomBar
import com.khti.fastikvpn.ui.navigation.AppTab
import com.khti.fastikvpn.ui.screens.home.HomeScreen
import com.khti.fastikvpn.ui.screens.home.HomeViewModel
import com.khti.fastikvpn.ui.screens.profile.ProfileScreen
import com.khti.fastikvpn.ui.screens.settings.SettingsScreen

@Composable
fun MainScreen(
    onThemeSelected: (ThemeMode) -> Unit,
    viewModel: MainScreenViewModel = hiltViewModel()
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()

    val homeViewModel: HomeViewModel = hiltViewModel()
    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (selectedTab) {
                AppTab.HOME -> HomeScreen(
                    state = homeState,
                    onConnectClick = homeViewModel::onConnectClick,
                    onIpCardClick = homeViewModel::onIpCardClick,
                    onPingRefreshClick = homeViewModel::onPingRefreshClick
                )
                AppTab.SETTINGS -> SettingsScreen(onThemeSelected = onThemeSelected)
                AppTab.PROFILE -> ProfileScreen()
            }
        }

        AppBottomBar(
            selectedTab = selectedTab,
            onTabSelected = viewModel::onTabSelected
        )
    }
}
