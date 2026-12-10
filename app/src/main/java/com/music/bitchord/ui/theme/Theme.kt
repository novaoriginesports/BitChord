package com.music.bitchord.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.music.bitchord.R
import com.music.bitchord.data.settings.AppFont
import com.music.bitchord.data.settings.AppPalette

// NOVA MUSIC — Apple Modern palette, adapted as NOVA's own visual system.
val NovaDeepForest = Color(0xFF1D1D1F) // Legacy dark ink, retained for existing artwork surfaces
val NovaForest = Color(0xFF2C2C2E) // Legacy elevated surface, retained for existing artwork surfaces
val NovaMoss = Color(0xFF8E8E93) // Secondary gray
val NovaSage = Color(0xFFAAAAAA) // Muted gray
val NovaMist = Color(0xFFF5F5F7) // Soft white canvas
val NovaCharcoal = Color(0xFF3A3A3C) // Legacy dark surface variant

// NOVA AMOLED foundation: true black canvas with restrained charcoal elevation.
val NovaAmoledBlack = Color(0xFF000000)
val NovaAmoledSurface = Color(0xFF0A0A0A)
val NovaAmoledSurfaceVariant = Color(0xFF171717)
val NovaAmoledOutline = Color(0xFF454545)

// Electric blue is the new NOVA accent; legacy names stay stable for callers.
val NovaBlue = Color(0xFF007AFF)
val NovaBlueGlow = Color(0xFF409CFF)
val NovaBlueMist = Color(0xFFD6E9FF)
val AccentRed = Color(0xFFFF453A)

private val DarkColors = darkColorScheme(
    primary = NovaBlue,
    onPrimary = Color.White,
    secondary = NovaSage,
    onSecondary = NovaAmoledBlack,
    tertiary = NovaBlueGlow,
    onTertiary = Color.White,
    background = NovaAmoledBlack,
    onBackground = Color(0xFFF7F7F7),
    surface = NovaAmoledSurface,
    onSurface = Color(0xFFF7F7F7),
    surfaceVariant = NovaAmoledSurfaceVariant,
    onSurfaceVariant = Color(0xFFB8B8B8),
    outline = NovaAmoledOutline,
)

private val LightColors = lightColorScheme(
    primary = NovaBlue,
    onPrimary = Color.White,
    secondary = NovaMoss,
    onSecondary = Color.White,
    tertiary = NovaBlueGlow,
    onTertiary = Color.White,
    background = NovaMist,
    onBackground = NovaDeepForest,
    surface = Color.White,
    onSurface = NovaDeepForest,
    surfaceVariant = Color(0xFFE5E5EA),
    onSurfaceVariant = NovaCharcoal,
    outline = NovaMoss,
)

/**
 * SF Pro Display, the face Apple Music itself is set in, drawn one weight
 * lighter than it is asked for.
 *
 * Measured against Apple Music's own screens, every weight here came out a
 * cut heavier than the same text there: its titles are Semibold where these
 * asked for Bold, its metadata Medium where these asked for Semibold. The
 * shift is made once, in the family, so it reaches the type scale and every
 * weight set in place alike and keeps the steps between them: Heavy draws
 * Bold, Bold draws Semibold, Semibold draws Medium, Medium draws Regular.
 * Regular stays Regular — no lighter cut is bundled, and Apple's body text is
 * Regular too. A FontWeight in this app therefore names the step it sits at in
 * the scale, not the cut it draws.
 *
 * Compose synthesises nothing, so a weight outside these falls back to the
 * nearest one listed.
 */
val SFProDisplay = FontFamily(
    Font(R.font.sf_pro_display_regular, FontWeight.W400),
    Font(R.font.sf_pro_display_regular, FontWeight.W500),
    Font(R.font.sf_pro_display_medium, FontWeight.W600),
    Font(R.font.sf_pro_display_semibold, FontWeight.W700),
    Font(R.font.sf_pro_display_bold, FontWeight.W800),
)

/*
 * Letter spacing measured off Apple Music's own screens: the spacing the
 * bundled Display cut needs, at the weight it draws, to set a line to the
 * width Apple sets it. Apple sets text under 20pt in SF Pro Text, which is
 * spaced looser than Display, so the small sizes open up — about +0.25 to
 * +0.4 at 12 to 14 — and the spacing closes as the size grows, to just under
 * nothing for semibold titles at 18 to 24. The large titles had nothing to
 * measure against and follow the same trend.
 */
private val BitChordTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 34.sp, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 30.sp, letterSpacing = (-0.4).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.W700, fontSize = 22.sp, letterSpacing = (-0.25).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.W700, fontSize = 20.sp, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 16.sp, letterSpacing = 0.05.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 16.sp, letterSpacing = 0.2.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 14.sp, letterSpacing = 0.3.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 12.sp, letterSpacing = 0.25.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.W600, fontSize = 11.sp, letterSpacing = 0.3.sp),
).withFamily(SFProDisplay)

/**
 * SF Pro Display as the app first shipped it, before [SFProDisplay] moved every
 * weight a cut lighter: each weight draws its own cut, Heavy included. Kept for
 * [AppFont.LEGACY].
 */
val SFProDisplayLegacy = FontFamily(
    Font(R.font.sf_pro_display_regular, FontWeight.W400),
    Font(R.font.sf_pro_display_medium, FontWeight.W500),
    Font(R.font.sf_pro_display_semibold, FontWeight.W600),
    Font(R.font.sf_pro_display_bold, FontWeight.W700),
    Font(R.font.sf_pro_display_heavy, FontWeight.W800),
)

// Heavy, tight typography — the original scale [AppFont.LEGACY] restores.
private val LegacyTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 34.sp, letterSpacing = (-0.8).sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 30.sp, letterSpacing = (-0.7).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.W700, fontSize = 22.sp, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.W700, fontSize = 20.sp, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 16.sp, letterSpacing = (-0.2).sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 16.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 14.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 12.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.W600, fontSize = 11.sp),
).withFamily(SFProDisplayLegacy)

/** Applies [family] to every style in the scale, so nothing is left on Roboto. */
private fun Typography.withFamily(family: FontFamily) = Typography(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family),
)

@Composable
fun BitChordTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    font: AppFont = AppFont.DEFAULT,
    palette: AppPalette = AppPalette.AMOLED,
    content: @Composable () -> Unit,
) {
    val primary = Color(palette.primary)
    val secondary = Color(palette.secondary)
    val tertiary = Color(palette.tertiary)
    val colors = if (darkTheme) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color.White,
            secondary = secondary,
            onSecondary = Color.Black,
            tertiary = tertiary,
            onTertiary = Color.White,
            background = Color(palette.background),
            onBackground = Color(0xFFF7F7F7),
            surface = Color(palette.surface),
            onSurface = Color(0xFFF7F7F7),
            surfaceVariant = Color(palette.surfaceVariant),
            onSurfaceVariant = Color(0xFFCACACA),
            outline = Color(palette.secondary).copy(alpha = 0.55f),
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            secondary = secondary,
            onSecondary = Color.Black,
            tertiary = tertiary,
            onTertiary = Color.White,
            // Keep each selected palette recognisable in Light mode too:
            // its dark base is softly lifted into readable paper-like surfaces,
            // while the palette's own primary/secondary/tertiary remain intact.
            background = lerp(Color(0xFFF5F5F7), Color(palette.background), 0.10f),
            onBackground = Color(0xFF17171A),
            surface = lerp(Color.White, Color(palette.surface), 0.07f),
            onSurface = Color(0xFF17171A),
            surfaceVariant = lerp(Color(0xFFE9E9ED), Color(palette.surfaceVariant), 0.16f),
            onSurfaceVariant = Color(0xFF3A3A3C),
            outline = secondary.copy(alpha = 0.55f),
        )
    }
    MaterialTheme(
        colorScheme = colors,
        typography = when (font) {
            AppFont.DEFAULT -> BitChordTypography
            AppFont.LEGACY -> LegacyTypography
        },
        content = content,
    )
}

/**
 * Draws the status and navigation bar glyphs dark or light.
 *
 * `enableEdgeToEdge()` decides this from the *system* dark-mode setting, which
 * is the wrong input the moment the in-app theme disagrees with it: Light theme
 * on a phone in dark mode left white icons on a white bar, invisible. The bars
 * have to follow the content the app is actually painting. The player supplies
 * its own stable light-icon value and paints contrast behind it; every other
 * surface follows the theme. Hence a parameter rather than reading it here.
 */
@Composable
fun SystemBarIcons(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val window = findWindow(view) ?: return
    SideEffect {
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = dark
            isAppearanceLightNavigationBars = dark
        }
    }
}
