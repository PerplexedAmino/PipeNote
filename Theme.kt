package com.pyrizedsoftware.pipenotesx

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Typeface
import android.util.Base64
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import java.io.File
import java.io.FileOutputStream

// Brand & Surface Tokens
val Brand50 = Color(0xFFFFF7ED)
val Brand100 = Color(0xFFFFEDD5)
val Brand200 = Color(0xFFFED7AA)
val Brand300 = Color(0xFFFDBA74)
val Brand400 = Color(0xFFFB923C)
val Brand500 = Color(0xFFF97316)
val Brand600 = Color(0xFFFF6B00)
val Brand700 = Color(0xFFC2410C)
val Brand800 = Color(0xFF9A3412)
val Brand900 = Color(0xFF7C2D12)

val Zinc50 = Color(0xFFFAFAFA)
val Zinc100 = Color(0xFFF4F4F5)
val Zinc200 = Color(0xFFE4E4E7)
val Zinc300 = Color(0xFFD4D4D8)
val Zinc400 = Color(0xFFA1A1AA)
val Zinc500 = Color(0xFF71717A)
val Zinc600 = Color(0xFF52525B)
val Zinc700 = Color(0xFF3F3F46)
val Zinc800 = Color(0xFF27272A)
val Zinc900 = Color(0xFF18181B)
val Zinc950 = Color(0xFF09090B)

val PipeNoteLightColorScheme: ColorScheme = lightColorScheme(
    primary = Brand600,
    onPrimary = Color.White,
    primaryContainer = Brand50,
    onPrimaryContainer = Brand700,
    secondary = Brand500,
    onSecondary = Color.White,
    secondaryContainer = Brand100,
    onSecondaryContainer = Brand800,
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    background = Zinc100,
    onBackground = Zinc800,
    surface = Color.White,
    onSurface = Zinc800,
    surfaceVariant = Zinc50,
    onSurfaceVariant = Zinc500,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Zinc50,
    surfaceContainer = Zinc100,
    surfaceContainerHigh = Zinc200,
    surfaceContainerHighest = Zinc300,
    outline = Zinc300,
    outlineVariant = Zinc200,
    error = Color(0xFFEF4444),
    onError = Color.White
)

val PipeNoteDarkColorScheme: ColorScheme = darkColorScheme(
    primary = Brand600,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF431407),
    onPrimaryContainer = Brand300,
    secondary = Brand400,
    onSecondary = Zinc950,
    secondaryContainer = Brand900,
    onSecondaryContainer = Brand100,
    tertiary = Color(0xFFFBBF24),
    onTertiary = Zinc950,
    background = Zinc950,
    onBackground = Zinc100,
    surface = Zinc900,
    onSurface = Zinc100,
    surfaceVariant = Zinc800,
    onSurfaceVariant = Zinc400,
    surfaceContainerLowest = Zinc950,
    surfaceContainerLow = Zinc900,
    surfaceContainer = Zinc800,
    surfaceContainerHigh = Zinc700,
    surfaceContainerHighest = Zinc600,
    outline = Zinc700,
    outlineVariant = Zinc800,
    error = Color(0xFFF87171),
    onError = Zinc950
)

val PipeNoteTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 9.sp,
        lineHeight = 12.sp
    )
)

data class CanvasPaperStyle(
    val sheetColor: Color,
    val borderColor: Color,
    val textColor: Color,
    val patternLineColor: Color,
    val canvasTheme: CanvasTheme
)

@Composable
fun rememberCanvasPaperStyle(
    themeKey: String,
    darkMode: Boolean
): CanvasPaperStyle {
    val theme = CanvasTheme.fromKey(themeKey)
    val sheetColor = if (darkMode) Zinc900 else Color.White
    val borderColor = if (darkMode) Zinc800 else Zinc200
    val textColor = if (darkMode) Zinc100 else Zinc800
    val patternLineColor = if (darkMode) {
        Color(0xFFD6D3D1).copy(alpha = 0.14f)
    } else {
        Color(0xFF78716C).copy(alpha = 0.20f)
    }
    return remember(theme, darkMode) {
        CanvasPaperStyle(
            sheetColor = sheetColor,
            borderColor = borderColor,
            textColor = textColor,
            patternLineColor = patternLineColor,
            canvasTheme = theme
        )
    }
}

/**
 * Resolves explicit Android Typefaces and Compose FontFamilies so OEM skins
 * (ColorOS, RealmeUI, MIUI, OneUI) always display distinct typography.
 */
fun getExplicitFontFamily(style: NoteFontStyle): FontFamily {
    return when (style) {
        NoteFontStyle.SANS -> FontFamily.SansSerif
        NoteFontStyle.SERIF -> FontFamily.Serif
        NoteFontStyle.MONO -> FontFamily.Monospace
        NoteFontStyle.HANDWRITING -> {
            // Try system script/casual font files directly if OEM maps "cursive" to Roboto
            val systemCandidates = listOf(
                "/system/fonts/DancingScript-Regular.ttf",
                "/system/fonts/ComingSoon.ttf",
                "/system/fonts/CarroisGothicSC-Regular.ttf",
                "/system/fonts/NotoSerif-Italic.ttf"
            )
            val matchedFile = systemCandidates.map { File(it) }.firstOrNull { it.exists() && it.canRead() }
            if (matchedFile != null) {
                try {
                    FontFamily(Typeface.createFromFile(matchedFile))
                } catch (_: Exception) {
                    FontFamily.Cursive
                }
            } else {
                val cursiveTf = Typeface.create("cursive", Typeface.ITALIC)
                if (cursiveTf != Typeface.DEFAULT) FontFamily(cursiveTf) else FontFamily.Cursive
            }
        }
    }
}

fun resolveNoteFontFamily(
    fontKey: String,
    customFonts: List<CustomFontItem>,
    cacheDir: File
): FontFamily {
    if (fontKey.startsWith("custom-imported-font-")) {
        val index = fontKey.removePrefix("custom-imported-font-").toIntOrNull()
        val fontItem = index?.let { customFonts.getOrNull(it) }
        if (fontItem != null) {
            return try {
                val cleanBase64 = fontItem.base64OrUri.substringAfter(",")
                val bytes = Base64.decode(cleanBase64, Base64.DEFAULT)
                val fontFile = File(cacheDir, "pipenote_font_${index}_${fontItem.name.hashCode()}.ttf")
                if (!fontFile.exists() || fontFile.length() == 0L) {
                    FileOutputStream(fontFile).use { it.write(bytes) }
                }
                val tf = Typeface.createFromFile(fontFile)
                FontFamily(tf)
            } catch (_: Exception) {
                getExplicitFontFamily(NoteFontStyle.SANS)
            }
        }
    }

    return getExplicitFontFamily(NoteFontStyle.fromClass(fontKey))
}

fun decodeFilteredLogoBitmap(
    base64OrUri: String?,
    filter: LogoFilter
): ImageBitmap? {
    if (base64OrUri.isNullOrBlank()) return null
    return try {
        val cleanBase64 = base64OrUri.substringAfter(",")
        val bytes = Base64.decode(cleanBase64, Base64.DEFAULT)
        val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        val mutableBitmap = original.copy(Bitmap.Config.ARGB_8888, true)

        if (filter == LogoFilter.NONE) {
            return mutableBitmap.asImageBitmap()
        }

        val matrix = ColorMatrix()
        when (filter) {
            LogoFilter.NONE -> Unit
            LogoFilter.MONOCHROME -> {
                matrix.setSaturation(0f)
            }
            LogoFilter.INVERT -> {
                matrix.set(
                    floatArrayOf(
                        -1f, 0f, 0f, 0f, 255f,
                        0f, -1f, 0f, 0f, 255f,
                        0f, 0f, -1f, 0f, 255f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            }
            LogoFilter.WARM -> {
                matrix.setSaturation(2.0f)
                val tint = ColorMatrix().apply {
                    setScale(1.18f, 0.92f, 0.65f, 1f)
                }
                matrix.postConcat(tint)
            }
            LogoFilter.CYBER -> {
                matrix.setSaturation(2.5f)
                val cyanBoost = ColorMatrix().apply {
                    setScale(0.75f, 1.15f, 1.35f, 1f)
                }
                matrix.postConcat(cyanBoost)
            }
            LogoFilter.CONTRAST -> {
                matrix.setSaturation(0f)
                val highContrast = ColorMatrix().apply {
                    setScale(2.6f, 2.6f, 2.6f, 1f)
                }
                matrix.postConcat(highContrast)
            }
        }

        val androidCanvas = AndroidCanvas(mutableBitmap)
        val paint = Paint().apply {
            colorFilter = ColorMatrixColorFilter(matrix)
        }
        androidCanvas.drawBitmap(original, 0f, 0f, paint)
        mutableBitmap.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}

@Composable
fun PipeNoteTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PipeNoteDarkColorScheme else PipeNoteLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PipeNoteTypography,
        content = content
    )
}
