package dev.anilbeesetti.nextplayer.core.ui.theme

import android.content.Context
import android.graphics.Typeface
import android.os.Build
import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.AndroidFont
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.res.ResourcesCompat
import dev.anilbeesetti.nextplayer.core.ui.R

private const val BRICOLAGE_VARIABLE_ASSET = "fonts/bricolage_grotesque_variable.ttf"

@OptIn(ExperimentalTextApi::class)
private object VariableAssetFontLoader : AndroidFont.TypefaceLoader {
    override fun loadBlocking(context: Context, font: AndroidFont): Typeface? {
        val vFont = font as? VariableAssetFont ?: return null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                Typeface.Builder(context.assets, vFont.assetPath)
                    .setFontVariationSettings(vFont.variationAxisSettings)
                    .build()
            }.getOrNull()?.let { return it }
        }
        return ResourcesCompat.getFont(context, vFont.fallbackResId)
    }

    override suspend fun awaitLoad(context: Context, font: AndroidFont): Typeface? =
        loadBlocking(context, font)
}

@OptIn(ExperimentalTextApi::class)
private class VariableAssetFont(
    val assetPath: String,
    val fallbackResId: Int,
    override val weight: FontWeight,
    override val style: FontStyle = FontStyle.Normal,
    val variationAxisSettings: String,
    variationSettings: FontVariation.Settings,
) : AndroidFont(FontLoadingStrategy.Blocking, VariableAssetFontLoader, variationSettings) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is VariableAssetFont) return false
        return assetPath == other.assetPath &&
            fallbackResId == other.fallbackResId &&
            weight == other.weight &&
            style == other.style &&
            variationAxisSettings == other.variationAxisSettings
    }

    override fun hashCode(): Int {
        var result = assetPath.hashCode()
        result = 31 * result + fallbackResId
        result = 31 * result + weight.hashCode()
        result = 31 * result + style.hashCode()
        result = 31 * result + variationAxisSettings.hashCode()
        return result
    }
}

// Bundled fonts from prototype.html
@OptIn(ExperimentalTextApi::class)
val BricolageGrotesque = FontFamily(
    Font(R.font.bricolage_grotesque_regular, FontWeight.Normal),
    Font(R.font.bricolage_grotesque_medium, FontWeight.Medium),
    Font(R.font.bricolage_grotesque_bold, FontWeight.Bold),
    VariableAssetFont(
        assetPath = BRICOLAGE_VARIABLE_ASSET,
        fallbackResId = R.font.bricolage_grotesque_bold,
        weight = FontWeight.ExtraBold,
        variationAxisSettings = "'wght' 800, 'wdth' 100",
        variationSettings = FontVariation.Settings(
            FontVariation.weight(800),
            FontVariation.width(100f),
        ),
    ),
)

@OptIn(ExperimentalTextApi::class)
val BricolageGrotesqueCondensed = FontFamily(
    VariableAssetFont(
        assetPath = BRICOLAGE_VARIABLE_ASSET,
        fallbackResId = R.font.bricolage_grotesque_bold,
        weight = FontWeight.ExtraBold,
        variationAxisSettings = "'wght' 800, 'wdth' 75",
        variationSettings = FontVariation.Settings(
            FontVariation.weight(800),
            FontVariation.width(75f),
        ),
    ),
)

val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
    Font(R.font.jetbrains_mono_bold, FontWeight.Bold),
)

private val defaultTypography = Typography()

// Whole app uses Bricolage Grotesque across all Material3 typography styles
val Typography = Typography(
    displayLarge = defaultTypography.displayLarge.copy(fontFamily = BricolageGrotesque),
    displayMedium = defaultTypography.displayMedium.copy(fontFamily = BricolageGrotesque),
    displaySmall = defaultTypography.displaySmall.copy(fontFamily = BricolageGrotesque),
    headlineLarge = defaultTypography.headlineLarge.copy(fontFamily = BricolageGrotesque),
    headlineMedium = defaultTypography.headlineMedium.copy(fontFamily = BricolageGrotesque),
    headlineSmall = defaultTypography.headlineSmall.copy(fontFamily = BricolageGrotesque),
    titleLarge = defaultTypography.titleLarge.copy(fontFamily = BricolageGrotesque),
    titleMedium = defaultTypography.titleMedium.copy(fontFamily = BricolageGrotesque),
    titleSmall = defaultTypography.titleSmall.copy(fontFamily = BricolageGrotesque),
    bodyLarge = defaultTypography.bodyLarge.copy(fontFamily = BricolageGrotesque),
    bodyMedium = defaultTypography.bodyMedium.copy(fontFamily = BricolageGrotesque),
    bodySmall = defaultTypography.bodySmall.copy(fontFamily = BricolageGrotesque),
    labelLarge = defaultTypography.labelLarge.copy(fontFamily = BricolageGrotesque),
    labelMedium = defaultTypography.labelMedium.copy(fontFamily = BricolageGrotesque),
    labelSmall = defaultTypography.labelSmall.copy(fontFamily = BricolageGrotesque),
)
