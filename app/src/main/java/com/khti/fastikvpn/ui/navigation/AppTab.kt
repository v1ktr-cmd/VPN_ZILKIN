package com.khti.fastikvpn.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.khti.fastikvpn.R

// Вкладки нижнего меню
enum class AppTab(
    @DrawableRes val iconRes: Int,
    @StringRes val labelRes: Int
) {
    HOME(R.drawable.ic_home, R.string.tab_home),
    SETTINGS(R.drawable.ic_settings, R.string.tab_settings),
    PROFILE(R.drawable.ic_user, R.string.tab_profile)
}
