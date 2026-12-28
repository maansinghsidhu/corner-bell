package com.northfield.cornerbell.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.northfield.cornerbell.data.local.ThemeModePreference

@Composable
fun CornerBellTheme(
    themeMode: ThemeModePreference = ThemeModePreference.DARK,
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeModePreference.DARK -> true
        ThemeModePreference.LIGHT -> false
        ThemeModePreference.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalContext.current
        if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (isDark) CornerBellDarkColorScheme else CornerBellLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CornerBellTypography,
        content = content,
    )
}
