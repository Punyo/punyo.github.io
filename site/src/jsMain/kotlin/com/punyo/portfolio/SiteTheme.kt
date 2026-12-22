package com.punyo.portfolio

import com.varabyte.kobweb.compose.ui.graphics.Color
import com.varabyte.kobweb.silk.init.InitSilk
import com.varabyte.kobweb.silk.init.InitSilkContext
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import com.varabyte.kobweb.silk.theme.colors.palette.background
import com.varabyte.kobweb.silk.theme.colors.palette.color
import com.varabyte.kobweb.silk.theme.colors.palette.focusOutline
import com.varabyte.kobweb.silk.theme.colors.palette.link

private object ColorScheme {
    val accentLight = Color.rgb(0x3D5F90)
    val backgroundLight = Color.rgb(0xFAF8FF)
    val onBackgroundLight = Color.rgb(0x1A1B21)
    val mutedLight = Color.rgb(0x45464F)
    val outlineVariantLight = Color.rgb(0xC6C6D0)
    val surfaceContainerLowLight = Color.rgb(0xF4F3FA)

    val accentDark = Color.rgb(0xA6C8FF)
    val backgroundDark = Color.rgb(0x121318)
    val onBackgroundDark = Color.rgb(0xE3E1E9)
    val mutedDark = Color.rgb(0xC6C6D0)
    val outlineVariantDark = Color.rgb(0x45464F)
    val surfaceContainerLowDark = Color.rgb(0x1A1B21)
}

/**
 * @property nearBackground A useful color to apply to a container that should differentiate itself from the background
 *   but just a little.
 * @property rule Thin divider lines.
 * @property muted Secondary text such as dates.
 * @property accent Links and the current page marker only.
 */
class SitePalette(
    val nearBackground: Color,
    val rule: Color,
    val muted: Color,
    val accent: Color,
)

object SitePalettes {
    val light = SitePalette(
        nearBackground = ColorScheme.surfaceContainerLowLight,
        rule = ColorScheme.outlineVariantLight,
        muted = ColorScheme.mutedLight,
        accent = ColorScheme.accentLight,
    )
    val dark = SitePalette(
        nearBackground = ColorScheme.surfaceContainerLowDark,
        rule = ColorScheme.outlineVariantDark,
        muted = ColorScheme.mutedDark,
        accent = ColorScheme.accentDark,
    )
}

fun ColorMode.toSitePalette(): SitePalette {
    return when (this) {
        ColorMode.LIGHT -> SitePalettes.light
        ColorMode.DARK -> SitePalettes.dark
    }
}

@InitSilk
fun initTheme(ctx: InitSilkContext) {
    ctx.theme.palettes.light.background = ColorScheme.backgroundLight
    ctx.theme.palettes.light.color = ColorScheme.onBackgroundLight
    ctx.theme.palettes.light.link.default = ColorScheme.accentLight
    ctx.theme.palettes.light.link.visited = ColorScheme.accentLight
    ctx.theme.palettes.light.focusOutline = ColorScheme.accentLight
    ctx.theme.palettes.dark.background = ColorScheme.backgroundDark
    ctx.theme.palettes.dark.color = ColorScheme.onBackgroundDark
    ctx.theme.palettes.dark.link.default = ColorScheme.accentDark
    ctx.theme.palettes.dark.link.visited = ColorScheme.accentDark
    ctx.theme.palettes.dark.focusOutline = ColorScheme.accentDark
}
