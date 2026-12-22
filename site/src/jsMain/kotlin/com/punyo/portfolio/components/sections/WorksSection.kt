package com.punyo.portfolio.components.sections

import androidx.compose.runtime.Composable
import com.punyo.portfolio.components.ui.itemHeadingModifier
import com.punyo.portfolio.components.ui.linkTextModifier
import com.punyo.portfolio.components.ui.metaTextModifier
import com.punyo.portfolio.components.widgets.ExternalLink
import com.punyo.portfolio.toSitePalette
import com.varabyte.kobweb.compose.css.TextDecorationLine
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.components.graphics.Image
import com.varabyte.kobweb.silk.components.navigation.Link
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.*

sealed class WorkMedia {
    data class Image(val src: String, val alt: String) : WorkMedia()
    data class Video(val src: String, val label: String) : WorkMedia()
}

data class WorkLink(
    val label: String,
    val url: String,
    val isExternal: Boolean = true,
)

/**
 * @property id Anchor on the works page, so other pages can link to this entry.
 * @property summary Excerpt of the description shown on the home page for featured works.
 */
class WorkProject(
    val id: String,
    val name: String,
    val period: String? = null,
    val role: String? = null,
    val summary: String? = null,
    val media: List<WorkMedia> = emptyList(),
    val description: @Composable () -> Unit,
    val techStack: List<String> = emptyList(),
    val links: List<WorkLink> = emptyList(),
)

data class WorkYearSection(
    val year: String,
    val projects: List<WorkProject>,
)

val WorkEntryStyle = CssStyle {
    base {
        Modifier.fillMaxWidth().styleModifier { property("overflow-wrap", "break-word") }
    }
    cssRule(" p") {
        Modifier.margin(topBottom = 0.6.cssRem, leftRight = 0.px)
    }
}

@Composable
fun WorkProjectEntry(project: WorkProject) {
    val colorMode = ColorMode.current
    Article(WorkEntryStyle.toModifier().id(project.id).toAttrs()) {
        H3(itemHeadingModifier().toAttrs()) {
            Text(project.name)
        }

        WorkMeta(project.period, project.role)

        if (project.media.isNotEmpty()) {
            WorkMediaGrid(project.media)
        }

        project.description()

        if (project.techStack.isNotEmpty()) {
            P(metaTextModifier(colorMode).toAttrs()) {
                Text("使用技術：${project.techStack.joinToString("、")}")
            }
        }

        if (project.links.isNotEmpty()) {
            WorkLinks(project.links)
        }
    }
}

/** Period and role on one line, separated by space rather than punctuation. */
@Composable
fun WorkMeta(period: String?, role: String?) {
    if (period == null && role == null) return

    P(
        metaTextModifier(ColorMode.current)
            .display(DisplayStyle.Flex)
            .flexWrap(FlexWrap.Wrap)
            .styleModifier {
                property("column-gap", "1.2em")
                property("margin", "0.15rem 0 0")
            }
            .toAttrs()
    ) {
        period?.let { Span { Text(it) } }
        role?.let { Span { Text(it) } }
    }
}

@Composable
private fun WorkLinks(links: List<WorkLink>) {
    val colorMode = ColorMode.current
    Div(
        Modifier
            .display(DisplayStyle.Flex)
            .flexWrap(FlexWrap.Wrap)
            .gap(1.25.cssRem)
            .margin(top = 0.5.cssRem)
            .toAttrs()
    ) {
        links.forEach { link ->
            when {
                link.isExternal -> {
                    ExternalLink(href = link.url, modifier = linkTextModifier(colorMode)) {
                        Text(link.label)
                    }
                }

                link.url.isNotEmpty() -> {
                    Link(link.url, link.label, linkTextModifier(colorMode))
                }

                // A link that no longer leads anywhere, such as a delisted store page.
                else -> {
                    Span(
                        Modifier
                            .color(colorMode.toSitePalette().muted)
                            .textDecorationLine(TextDecorationLine.LineThrough)
                            .toAttrs()
                    ) {
                        Text(link.label)
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkMediaGrid(media: List<WorkMedia>) {
    val itemModifier = Modifier
        .fillMaxWidth()
        .maxWidth(180.px)
        .styleModifier { property("height", "auto") }
        .display(DisplayStyle.Block)

    Div(
        Modifier
            .display(DisplayStyle.Grid)
            .styleModifier {
                property("grid-template-columns", "repeat(auto-fill, minmax(140px, 1fr))")
                property("align-items", "start")
            }
            .gap(0.75.cssRem)
            .margin(top = 0.9.cssRem, bottom = 0.3.cssRem)
            .toAttrs()
    ) {
        media.forEach { item ->
            when (item) {
                is WorkMedia.Video -> {
                    Video(
                        itemModifier
                            .styleModifier { property("aspect-ratio", "320 / 694") }
                            .toAttrs {
                                attr("src", item.src)
                                attr("controls", "")
                                attr("playsinline", "")
                                attr("preload", "auto")
                                attr("aria-label", item.label)
                            }
                    )
                }

                is WorkMedia.Image -> {
                    Image(
                        src = item.src,
                        alt = item.alt,
                        modifier = itemModifier,
                    )
                }
            }
        }
    }
}
