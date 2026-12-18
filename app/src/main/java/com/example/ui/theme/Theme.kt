package com.example.ui.theme

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.util.Locale

private val DarkColorScheme = darkColorScheme(
    primary = LuminousRose,
    onPrimary = Color(0xFF4B0F23),
    primaryContainer = DeepWineContainer,
    onPrimaryContainer = SoftBlushContainer,
    secondary = LuminousGold,
    onSecondary = Color(0xFF3E2C00),
    secondaryContainer = DeepAmberContainer,
    onSecondaryContainer = ChampagneContainer,
    tertiary = TerracottaRose,
    onTertiary = Color(0xFF3B0912),
    tertiaryContainer = Color(0xFF5D232C),
    onTertiaryContainer = TerracottaContainer,
    background = VelvetBackground,
    onBackground = IvoryTextDark,
    surface = VelvetSurface,
    onSurface = IvoryTextDark,
    surfaceVariant = VelvetSurfaceHigh,
    onSurfaceVariant = RoseMistTextDark,
    surfaceContainerLow = VelvetSurface,
    surfaceContainer = VelvetSurfaceHigh,
    surfaceContainerHigh = Color(0xFF382A2F),
    outline = DarkWarmOutline,
    outlineVariant = Color(0xFF3E3034),
)

private val LightColorScheme = lightColorScheme(
    primary = RoseBurgundy,
    onPrimary = Color.White,
    primaryContainer = SoftBlushContainer,
    onPrimaryContainer = OnSoftBlush,
    secondary = ChampagneGold,
    onSecondary = Color.White,
    secondaryContainer = ChampagneContainer,
    onSecondaryContainer = OnChampagne,
    tertiary = TerracottaRose,
    onTertiary = Color.White,
    tertiaryContainer = TerracottaContainer,
    onTertiaryContainer = OnTerracotta,
    background = IvoryBackground,
    onBackground = EspressoText,
    surface = WarmCardSurface,
    onSurface = EspressoText,
    surfaceVariant = WarmLinenSurface,
    onSurfaceVariant = MutedMauveText,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = WarmCardSurface,
    surfaceContainer = WarmLinenSurface,
    surfaceContainerHigh = WarmLinenHigh,
    outline = WarmOutline,
    outlineVariant = Color(0xFFE9DBD5),
)

val GlamBookShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

val LocalAppContext = staticCompositionLocalOf<Context> {
    error("LocalAppContext not provided")
}

@Composable
@ReadOnlyComposable
fun appString(@StringRes id: Int): String = LocalAppContext.current.getString(id)

@Composable
@ReadOnlyComposable
fun appString(@StringRes id: Int, vararg formatArgs: Any): String =
    LocalAppContext.current.getString(id, *formatArgs)

@Composable
fun GlamBookTheme(
    languageCode: String = "en",
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val baseContext = LocalContext.current
    val localizedContext = remember(baseContext, languageCode) {
        val locale = Locale.forLanguageTag(languageCode)
        val config = Configuration(baseContext.resources.configuration).apply {
            setLocale(locale)
        }
        baseContext.createConfigurationContext(config)
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalAppContext provides localizedContext) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = GlamBookShapes,
            content = content,
        )
    }
}
