package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Default editorial theme for Maktabati.
 * Deep library emerald-teal primary paired with warm parchment/gold accents.
 */
internal object MaktabatiColorScheme : BaseColorScheme() {

    override val darkScheme = darkColorScheme(
        primary = Color(0xFF7AD6CB),
        onPrimary = Color(0xFF003732),
        primaryContainer = Color(0xFF0F4F4A),
        onPrimaryContainer = Color(0xFFB5F0E8),
        inversePrimary = Color(0xFF0D6B64),
        secondary = Color(0xFFE5C170),
        onSecondary = Color(0xFF3E2E00),
        secondaryContainer = Color(0xFF1A4B47),
        onSecondaryContainer = Color(0xFFD0F0EA),
        tertiary = Color(0xFF8FD49A),
        onTertiary = Color(0xFF063916),
        tertiaryContainer = Color(0xFF19512A),
        onTertiaryContainer = Color(0xFFBFF1C5),
        background = Color(0xFF0F1413),
        onBackground = Color(0xFFE3E8E6),
        surface = Color(0xFF0F1413),
        onSurface = Color(0xFFE3E8E6),
        surfaceVariant = Color(0xFF1B2322),
        onSurfaceVariant = Color(0xFFBFC8C5),
        surfaceTint = Color(0xFF7AD6CB),
        inverseSurface = Color(0xFFE3E8E6),
        inverseOnSurface = Color(0xFF18201F),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        outline = Color(0xFF869390),
        outlineVariant = Color(0xFF3B4745),
        surfaceContainerLowest = Color(0xFF0A0F0E),
        surfaceContainerLow = Color(0xFF141B1A),
        surfaceContainer = Color(0xFF192120),
        surfaceContainerHigh = Color(0xFF222C2A),
        surfaceContainerHighest = Color(0xFF2C3735),
    )

    override val lightScheme = lightColorScheme(
        primary = Color(0xFF0B5F59),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFBDEBE4),
        onPrimaryContainer = Color(0xFF00201D),
        inversePrimary = Color(0xFF7AD6CB),
        secondary = Color(0xFF8C6516),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD5EDE8),
        onSecondaryContainer = Color(0xFF0B3532),
        tertiary = Color(0xFF246A39),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFB9F0C3),
        onTertiaryContainer = Color(0xFF00210B),
        background = Color(0xFFFBF9F5),
        onBackground = Color(0xFF171D1C),
        surface = Color(0xFFFBF9F5),
        onSurface = Color(0xFF171D1C),
        surfaceVariant = Color(0xFFECEAE2),
        onSurfaceVariant = Color(0xFF424D4B),
        surfaceTint = Color(0xFF0B5F59),
        inverseSurface = Color(0xFF2A3230),
        inverseOnSurface = Color(0xFFF0F2EE),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        outline = Color(0xFF717D7A),
        outlineVariant = Color(0xFFC7CFCC),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF5F2EC),
        surfaceContainer = Color(0xFFEEEBE3),
        surfaceContainerHigh = Color(0xFFE8E4DA),
        surfaceContainerHighest = Color(0xFFE1DDD2),
    )
}
