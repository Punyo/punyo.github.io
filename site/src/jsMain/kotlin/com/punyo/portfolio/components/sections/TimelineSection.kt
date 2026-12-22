package com.punyo.portfolio.components.sections

import androidx.compose.runtime.Composable
import com.punyo.portfolio.components.ui.itemHeadingModifier
import com.punyo.portfolio.components.ui.linkTextModifier
import com.punyo.portfolio.components.ui.metaTextModifier
import com.punyo.portfolio.components.widgets.ExternalLink
import com.punyo.portfolio.toSitePalette
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import com.varabyte.kobweb.silk.theme.colors.palette.color
import com.varabyte.kobweb.silk.theme.colors.palette.toPalette
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.*

@Composable
fun TimelineEntries(entries: List<TimelineEntry>) {
    Ol(plainListModifier().toAttrs()) {
        entries.forEachIndexed { index, entry ->
            TimelineItem(entry, isLast = index == entries.lastIndex)
        }
    }
}

private fun plainListModifier(): Modifier = Modifier
    .fillMaxWidth()
    .margin(0.px)
    .padding(0.px)
    .styleModifier { property("list-style", "none") }

@Composable
private fun TimelineItem(entry: TimelineEntry, isLast: Boolean) {
    val colorMode = ColorMode.current
    Li(
        Modifier
            .display(DisplayStyle.Grid)
            .styleModifier {
                property("grid-template-columns", "0.7rem minmax(0, 1fr)")
                property("column-gap", "1.1rem")
                property("overflow-wrap", "break-word")
            }
            .toAttrs()
    ) {
        // The dot and line only show order, so they are hidden from assistive technology.
        Div(
            Modifier
                .display(DisplayStyle.Flex)
                .flexDirection(FlexDirection.Column)
                .alignItems(AlignItems.Center)
                .toAttrs { attr("aria-hidden", "true") }
        ) {
            Div(
                Modifier
                    .size(0.6.cssRem)
                    .margin(top = 0.5.cssRem)
                    .borderRadius(50.percent)
                    .backgroundColor(colorMode.toPalette().color)
                    .flexShrink(0)
                    .toAttrs()
            )
            if (!isLast) {
                Div(
                    Modifier
                        .width(1.px)
                        .flexGrow(1)
                        .margin(top = 0.5.cssRem)
                        .backgroundColor(colorMode.toSitePalette().rule)
                        .toAttrs()
                )
            }
        }

        Div(Modifier.padding(bottom = if (isLast) 0.cssRem else 2.cssRem).toAttrs()) {
            P(metaTextModifier(colorMode).toAttrs()) { Text(entry.date) }
            H2(itemHeadingModifier().toAttrs()) { Text(entry.title) }
            TimelineEntryBody(entry)

            if (entry.items.isNotEmpty()) {
                // Indented behind a thin line so the collected entries read as part of this one.
                Ol(
                    plainListModifier()
                        .margin(top = 0.5.cssRem)
                        .padding(left = 1.cssRem)
                        .borderLeft(1.px, LineStyle.Solid, colorMode.toSitePalette().rule)
                        .toAttrs()
                ) {
                    entry.items.forEach { item ->
                        Li(Modifier.margin(top = 1.cssRem).toAttrs()) {
                            P(metaTextModifier(colorMode).toAttrs()) { Text(item.date) }
                            H3(itemHeadingModifier().fontSize(1.cssRem).toAttrs()) { Text(item.title) }
                            TimelineEntryBody(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineEntryBody(entry: TimelineEntry) {
    val colorMode = ColorMode.current
    if (entry.summary.isNotBlank()) {
        P(Modifier.margin(top = 0.25.cssRem, bottom = 0.px).fontSize(1.cssRem).toAttrs()) {
            Text(entry.summary)
        }
    }

    if (entry.points.isNotEmpty()) {
        Ul(
            Modifier
                .margin(top = 0.25.cssRem, bottom = 0.px)
                .padding(left = 1.2.cssRem)
                .styleModifier { property("list-style", "disc") }
                .fontSize(0.95.cssRem)
                .color(colorMode.toSitePalette().muted)
                .toAttrs()
        ) {
            entry.points.forEach { point ->
                Li { Text(point) }
            }
        }
    }

    if (entry.links.isNotEmpty()) {
        Div(
            Modifier
                .display(DisplayStyle.Flex)
                .flexWrap(FlexWrap.Wrap)
                .gap(1.cssRem)
                .margin(top = 0.35.cssRem)
                .fontSize(0.95.cssRem)
                .toAttrs()
        ) {
            entry.links.forEach { link ->
                ExternalLink(href = link.url, modifier = linkTextModifier(colorMode)) {
                    Text(link.label)
                }
            }
        }
    }
}
