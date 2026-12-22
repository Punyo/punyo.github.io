package com.punyo.portfolio.components.ui

import com.punyo.portfolio.toSitePalette
import com.varabyte.kobweb.compose.css.TextDecorationLine
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import org.jetbrains.compose.web.css.*

/**
 * A two-column row (date or label, then content) that stacks on narrow screens. Every dated list and labelled list on
 * the site shares this left axis.
 */
val LedgerRowStyle = CssStyle {
    base {
        Modifier
            .fillMaxWidth()
            .display(DisplayStyle.Grid)
            .styleModifier {
                property("grid-template-columns", "minmax(0, 1fr)")
                property("align-items", "baseline")
                property("row-gap", "0.2rem")
                property("overflow-wrap", "break-word")
            }
    }
    Breakpoint.MD {
        Modifier.styleModifier {
            property("grid-template-columns", "12rem minmax(0, 1fr)")
            property("column-gap", "1.5rem")
        }
    }
}

fun pageTitleModifier(): Modifier = Modifier
    .margin(0.px)
    .fontSize(2.cssRem)
    .fontWeight(700)

fun sectionHeadingModifier(): Modifier = Modifier
    .margin(0.px)
    .fontSize(1.4.cssRem)
    .fontWeight(700)

fun itemHeadingModifier(): Modifier = Modifier
    .margin(0.px)
    .fontSize(1.15.cssRem)
    .fontWeight(700)

fun metaTextModifier(colorMode: ColorMode): Modifier = Modifier
    .margin(0.px)
    .fontSize(0.9.cssRem)
    .color(colorMode.toSitePalette().muted)

fun ruleAboveModifier(colorMode: ColorMode): Modifier = Modifier
    .borderTop(1.px, LineStyle.Solid, colorMode.toSitePalette().rule)

fun linkTextModifier(colorMode: ColorMode): Modifier = Modifier
    .color(colorMode.toSitePalette().accent)
    .fontWeight(600)
    .textDecorationLine(TextDecorationLine.Underline)
    .styleModifier { property("text-underline-offset", "0.2em") }
