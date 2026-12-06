package com.bernardo.whitelabel.sample.dnd.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.bernardo.whitelabel.core.ui.theme.BrandFonts
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.alegreya
import com.bernardo.whitelabel.sample.dnd.generated.resources.alegreya_italic
import com.bernardo.whitelabel.sample.dnd.generated.resources.alegreya_sans_bold
import com.bernardo.whitelabel.sample.dnd.generated.resources.alegreya_sans_medium
import com.bernardo.whitelabel.sample.dnd.generated.resources.alegreya_sans_regular
import com.bernardo.whitelabel.sample.dnd.generated.resources.alegreya_sc_bold
import com.bernardo.whitelabel.sample.dnd.generated.resources.alegreya_sc_medium
import com.bernardo.whitelabel.sample.dnd.generated.resources.alegreya_sc_regular
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.FontResource

/**
 * The fonts of [SampleBrand], an old rulebook look: small capitals for titles, a calligraphic
 * serif for text and its sans companion for the interface. All are from the Alegreya family
 * (SIL Open Font License, see `sample/dnd/licenses/fonts/`). A fork replaces this and the files in
 * `composeResources/font/`.
 */
@Composable
internal fun sampleBrandFonts(): BrandFonts = BrandFonts(
    heading = FontFamily(
        Font(resource = Res.font.alegreya_sc_regular, weight = FontWeight.Normal),
        Font(resource = Res.font.alegreya_sc_medium, weight = FontWeight.Medium),
        Font(resource = Res.font.alegreya_sc_bold, weight = FontWeight.Bold),
    ),
    body = FontFamily(
        variableFont(resource = Res.font.alegreya, weight = FontWeight.Normal),
        variableFont(resource = Res.font.alegreya, weight = FontWeight.Medium),
        variableFont(resource = Res.font.alegreya, weight = FontWeight.SemiBold),
        variableFont(resource = Res.font.alegreya, weight = FontWeight.Bold),
        variableFont(resource = Res.font.alegreya_italic, weight = FontWeight.Normal, style = FontStyle.Italic),
        variableFont(resource = Res.font.alegreya_italic, weight = FontWeight.Bold, style = FontStyle.Italic),
    ),
    label = FontFamily(
        Font(resource = Res.font.alegreya_sans_regular, weight = FontWeight.Normal),
        Font(resource = Res.font.alegreya_sans_medium, weight = FontWeight.Medium),
        Font(resource = Res.font.alegreya_sans_bold, weight = FontWeight.Bold),
    ),
)

/** One weight of a variable font file, which holds every weight along its `wght` axis. */
@Composable
private fun variableFont(resource: FontResource, weight: FontWeight, style: FontStyle = FontStyle.Normal) = Font(
    resource = resource,
    weight = weight,
    style = style,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)
