package com.raastaable.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object RaastaColors {
    // RaastaAble Emerald Brand Tokens
    val TealPrimaryLight = Color(0xFF16A34A)
    val TealContainerLight = Color(0xFFE8F8EE)
    val OnTealContainerLight = Color(0xFF0A4D24)

    val TealPrimaryDark = Color(0xFF22C55E)
    val TealContainerDark = Color(0xFF0E3D23)
    val OnTealContainerDark = Color(0xFFBDF7D4)

    // Pastel Quick-Action Tile Surfaces (Light & Dark)
    val MintTileLight = Color(0xFFE8F8EE)
    val MintIconLight = Color(0xFF16A34A)
    val LavenderTileLight = Color(0xFFF3EEFF)
    val LavenderIconLight = Color(0xFF7C3AED)
    val PeachTileLight = Color(0xFFFEF0EC)
    val PeachIconLight = Color(0xFFDC2626)
    val SkyTileLight = Color(0xFFEDF4FF)
    val SkyIconLight = Color(0xFF2563EB)

    val MintTileDark = Color(0xFF103320)
    val LavenderTileDark = Color(0xFF261B3D)
    val PeachTileDark = Color(0xFF3B1A18)
    val SkyTileDark = Color(0xFF16253D)

    val PaperLight = Color(0xFFFFFFFF)
    val SurfaceCardLight = Color(0xFFF8FAFC)
    val SurfaceVariantLight = Color(0xFFF1F5F9)
    val InkLight = Color(0xFF0F172A)
    val InkMutedLight = Color(0xFF475569)
    val OutlineLight = Color(0xFFE2E8F0)

    val ObsidianDark = Color(0xFF0D1017)
    val SurfaceCardDark = Color(0xFF161B26)
    val SurfaceVariantDark = Color(0xFF212838)
    val InkDark = Color(0xFFF1F5F9)
    val InkMutedDark = Color(0xFF94A3B8)
    val OutlineDark = Color(0xFF334155)

    // Semantic Dual-Encoded Accessibility Status Colors
    val AccessibleLight = Color(0xFF15803D)
    val AccessibleBgLight = Color(0xFFDCFCE7)
    val AccessibleDark = Color(0xFF4ADE80)
    val AccessibleBgDark = Color(0xFF103824)

    val BarrierLight = Color(0xFFB91C1C)
    val BarrierBgLight = Color(0xFFFEE2E2)
    val BarrierDark = Color(0xFFF87171)
    val BarrierBgDark = Color(0xFF451A1A)

    val CautionLight = Color(0xFFB45309)
    val CautionBgLight = Color(0xFFFEF3C7)
    val CautionDark = Color(0xFFFBBF24)
    val CautionBgDark = Color(0xFF422D0A)

    val UnknownLight = Color(0xFF475569)
    val UnknownBgLight = Color(0xFFE2E8F0)
    val UnknownDark = Color(0xFF94A3B8)
    val UnknownBgDark = Color(0xFF283244)

    val ReverifyLight = Color(0xFF4338CA)
    val ReverifyBgLight = Color(0xFFE0E7FF)
    val ReverifyDark = Color(0xFF818CF8)
    val ReverifyBgDark = Color(0xFF1E224A)
}

private val LightColorScheme = lightColorScheme(
    primary = RaastaColors.TealPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = RaastaColors.TealContainerLight,
    onPrimaryContainer = RaastaColors.OnTealContainerLight,
    secondary = Color(0xFF2563EB),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF1E3A8A),
    background = RaastaColors.PaperLight,
    onBackground = RaastaColors.InkLight,
    surface = RaastaColors.SurfaceCardLight,
    onSurface = RaastaColors.InkLight,
    surfaceVariant = RaastaColors.SurfaceVariantLight,
    onSurfaceVariant = RaastaColors.InkMutedLight,
    outline = RaastaColors.OutlineLight,
    outlineVariant = Color(0xFFE2E8F0),
    error = RaastaColors.BarrierLight,
    onError = Color.White,
    errorContainer = RaastaColors.BarrierBgLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColorScheme = darkColorScheme(
    primary = RaastaColors.TealPrimaryDark,
    onPrimary = Color(0xFF032410),
    primaryContainer = RaastaColors.TealContainerDark,
    onPrimaryContainer = RaastaColors.OnTealContainerDark,
    secondary = Color(0xFF60A5FA),
    onSecondary = Color(0xFF0A1D3D),
    secondaryContainer = Color(0xFF1E3A8A),
    onSecondaryContainer = Color(0xFFDBEAFE),
    background = RaastaColors.ObsidianDark,
    onBackground = RaastaColors.InkDark,
    surface = RaastaColors.SurfaceCardDark,
    onSurface = RaastaColors.InkDark,
    surfaceVariant = RaastaColors.SurfaceVariantDark,
    onSurfaceVariant = RaastaColors.InkMutedDark,
    outline = RaastaColors.OutlineDark,
    outlineVariant = Color(0xFF263042),
    error = RaastaColors.BarrierDark,
    onError = Color(0xFF450A0A),
    errorContainer = RaastaColors.BarrierBgDark,
    onErrorContainer = Color(0xFFFECACA)
)

val RaastaTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

val RaastaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object RaastaSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val minTouchTarget = 48.dp
}

@Composable
fun RaastaAbleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = RaastaTypography,
        shapes = RaastaShapes,
        content = content
    )
}
