package com.tugasku.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.tugasku.app.R

// Palet tambahan yang tidak ada di ColorScheme Material 3.
// Mode terang dan gelap mengikuti token design system Stitch.
data class TugasKuColors(
    val gold: Color,
    val onGold: Color,
    val heroGreen: Color,
    val heroGreenEnd: Color,
    val success: Color,
    val warning: Color,
    val statusMasuk: Color,
    val statusOnline: Color,
    val statusSakit: Color,
    val statusKosong: Color,
    val statusLibur: Color,
    val navPill: Color,
    val navActive: Color,
)

private val LightExtras = TugasKuColors(
    gold = Color(0xFFD9B75B),
    onGold = Color(0xFF241A00),
    heroGreen = Color(0xFF0F4A38),
    heroGreenEnd = Color(0xFF0B3D2E),
    success = Color(0xFF214F3F),
    warning = Color(0xFF90741D),
    statusMasuk = Color(0xFF2E7D5B),
    statusOnline = Color(0xFF2F6FA8),
    statusSakit = Color(0xFFC65A5A),
    statusKosong = Color(0xFF8A8F98),
    statusLibur = Color(0xFFD9B75B),
    navPill = Color(0xFFFBFAF6),
    navActive = Color(0xFFDDEBE3),
)

private val DarkExtras = TugasKuColors(
    gold = Color(0xFFD9B75B),
    onGold = Color(0xFF241A00),
    heroGreen = Color(0xFF0C2E24),
    heroGreenEnd = Color(0xFF061A14),
    success = Color(0xFFA0D1BC),
    warning = Color(0xFFD9B75B),
    statusMasuk = Color(0xFF7FD0A8),
    statusOnline = Color(0xFF8FC3EF),
    statusSakit = Color(0xFFFFB4AB),
    statusKosong = Color(0xFFB4BCB7),
    statusLibur = Color(0xFFD9B75B),
    navPill = Color(0xFF101010),
    navActive = Color(0xFF1F1F1F),
)

val LocalTugasKuColors = staticCompositionLocalOf { LightExtras }

private val LightColors = lightColorScheme(
    primary = Color(0xFF0B3D2E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFBCEDD7),
    onPrimaryContainer = Color(0xFF002116),
    secondary = Color(0xFFD9B75B),
    onSecondary = Color(0xFF241A00),
    secondaryContainer = Color(0xFFFFEFCF),
    onSecondaryContainer = Color(0xFF3D2E00),
    tertiary = Color(0xFF3D6473),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDCE4DF),
    onTertiaryContainer = Color(0xFF161D1A),
    background = Color(0xFFF7F6F2),
    onBackground = Color(0xFF1A1A1A),
    surface = Color(0xFFF7F6F2),
    onSurface = Color(0xFF1A1A1A),
    surfaceVariant = Color(0xFFE3E2DF),
    onSurfaceVariant = Color(0xFF5F665F),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F1ED),
    surfaceContainer = Color(0xFFE3E2DF),
    surfaceContainerHigh = Color(0xFFD8D7D3),
    surfaceContainerHighest = Color(0xFFCDCCC8),
    outline = Color(0xFF777774),
    outlineVariant = Color(0xFFE3E2DF),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8D8C2),
    onPrimary = Color(0xFF002116),
    primaryContainer = Color(0xFF123A2C),
    onPrimaryContainer = Color(0xFFC9F5E1),
    secondary = Color(0xFFD9B75B),
    onSecondary = Color(0xFF241A00),
    secondaryContainer = Color(0xFF3D2E00),
    onSecondaryContainer = Color(0xFFFFEFCF),
    tertiary = Color(0xFFDCE4DF),
    onTertiary = Color(0xFF161D1A),
    tertiaryContainer = Color(0xFF24302B),
    onTertiaryContainer = Color(0xFFDCE4DF),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF2F4F1),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFF2F4F1),
    surfaceVariant = Color(0xFF161616),
    onSurfaceVariant = Color(0xFFB7C0BA),
    surfaceContainerLowest = Color(0xFF0F0F0F),
    surfaceContainerLow = Color(0xFF161616),
    surfaceContainer = Color(0xFF1C1C1C),
    surfaceContainerHigh = Color(0xFF242424),
    surfaceContainerHighest = Color(0xFF2C2C2C),
    outline = Color(0xFF7A857F),
    outlineVariant = Color(0xFF242424),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF5C1414),
    onErrorContainer = Color(0xFFFFDAD6),
)

// Font dibundel di res/font supaya tetap jalan tanpa internet (offline-first).
private val PlusJakarta = FontFamily(
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
)

private val OpenSans = FontFamily(
    Font(R.font.open_sans_regular, FontWeight.Normal),
    Font(R.font.open_sans_semibold, FontWeight.SemiBold),
)

private val TugasKuTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = PlusJakarta,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = PlusJakarta,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.25).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = PlusJakarta,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.15).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = PlusJakarta,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakarta,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakarta,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakarta,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = OpenSans,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = OpenSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = OpenSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakarta,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = OpenSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = OpenSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp,
    ),
)

private val TugasKuShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
)

@Composable
fun TugasKuTheme(theme: String, content: @Composable () -> Unit) {
    val darkTheme = when (theme) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                // Header selalu hijau gelap, jadi ikon status bar harus terang.
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    CompositionLocalProvider(
        LocalTugasKuColors provides if (darkTheme) DarkExtras else LightExtras,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = TugasKuTypography,
            shapes = TugasKuShapes,
            content = content,
        )
    }
}
