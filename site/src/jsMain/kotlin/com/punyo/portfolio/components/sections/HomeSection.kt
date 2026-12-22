package com.punyo.portfolio.components.sections

import androidx.compose.runtime.Composable
import com.punyo.portfolio.components.ui.LedgerRowStyle
import com.punyo.portfolio.components.ui.itemHeadingModifier
import com.punyo.portfolio.components.ui.linkTextModifier
import com.punyo.portfolio.components.ui.metaTextModifier
import com.punyo.portfolio.components.ui.ruleAboveModifier
import com.punyo.portfolio.components.ui.sectionHeadingModifier
import com.punyo.portfolio.components.widgets.ExternalLink
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.components.graphics.Image
import com.varabyte.kobweb.silk.components.navigation.Link
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.toModifier
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.*

data class HomeSocialLink(
    val label: String,
    val href: String,
)

data class HomeSkillCategory(
    val title: String,
    val items: List<String>,
)

data class HomeCertification(
    val name: String,
    val date: String,
)

val HeroSectionStyle = CssStyle {
    base {
        Modifier
            .fillMaxWidth()
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .alignItems(AlignItems.FlexStart)
            .gap(1.cssRem)
    }
    Breakpoint.MD {
        Modifier
            .flexDirection(FlexDirection.Row)
            .alignItems(AlignItems.Center)
            .gap(2.cssRem)
    }
}

@Composable
fun ProfileSection(
    name: String,
    specialty: String,
    affiliation: String,
    message: String,
    avatarSrc: String,
    socialLinks: List<HomeSocialLink>,
) {
    val colorMode = ColorMode.current
    Div(HeroSectionStyle.toModifier().toAttrs()) {
        Image(
            src = avatarSrc,
            alt = "",
            modifier = Modifier
                .size(7.cssRem)
                .minWidth(7.cssRem)
                .borderRadius(50.percent)
        )

        Div {
            H1(Modifier.margin(0.px).fontSize(2.6.cssRem).fontWeight(700).toAttrs()) {
                Text(name)
            }
            P(Modifier.margin(0.px).fontSize(1.3.cssRem).fontWeight(700).toAttrs()) {
                Text(specialty)
            }
            P(metaTextModifier(colorMode).toAttrs()) {
                Text(affiliation)
            }
            P(Modifier.margin(top = 0.5.cssRem, bottom = 0.px).toAttrs()) {
                Text(message)
            }
            Div(
                Modifier
                    .display(DisplayStyle.Flex)
                    .gap(1.25.cssRem)
                    .margin(top = 0.5.cssRem)
                    .toAttrs()
            ) {
                socialLinks.forEach { link ->
                    ExternalLink(href = link.href, modifier = linkTextModifier(colorMode)) {
                        Text(link.label)
                    }
                }
            }
        }
    }
}

@Composable
fun FeaturedWorksSection(projects: List<WorkProject>) {
    val colorMode = ColorMode.current
    HomeSection(title = "代表作") {
        Div(listModifier(gap = 1.75).toAttrs()) {
            projects.forEach { project ->
                Article(LedgerRowStyle.toModifier().toAttrs()) {
                    P(metaTextModifier(colorMode).toAttrs()) { Text(project.period.orEmpty()) }
                    Div {
                        H3(itemHeadingModifier().toAttrs()) { Text(project.name) }
                        WorkMeta(
                            period = null,
                            role = project.role ?: project.techStack.joinToString("、"),
                        )
                        project.summary?.let { summary ->
                            P(Modifier.margin(top = 0.35.cssRem, bottom = 0.25.cssRem).toAttrs()) { Text(summary) }
                        }
                        Link(
                            "/works#${project.id}",
                            "詳細を読む",
                            linkTextModifier(colorMode).ariaLabel("${project.name}の詳細を読む"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExperienceSection(timeline: TimelineState) {
    val colorMode = ColorMode.current
    HomeSection(title = "実務経験") {
        if (timeline is TimelineState.Loaded) {
            Div(listModifier(gap = 0.9).toAttrs()) {
                timeline.entries.filter { it.isWork }.forEach { entry ->
                    Div(LedgerRowStyle.toModifier().toAttrs()) {
                        P(metaTextModifier(colorMode).toAttrs()) { Text(entry.date) }
                        Div {
                            H3(itemHeadingModifier().fontSize(1.cssRem).toAttrs()) { Text(entry.title) }
                            P(metaTextModifier(colorMode).toAttrs()) { Text(entry.summary) }
                        }
                    }
                }
            }
        }
        P(Modifier.margin(0.px).toAttrs()) {
            Link("/timeline", "経歴をTimelineで読む", linkTextModifier(colorMode))
        }
    }
}

@Composable
fun SkillsSection(categories: List<HomeSkillCategory>, note: String) {
    HomeSection(title = "技術") {
        Div(listModifier(gap = 0.9).toAttrs()) {
            categories.forEach { category ->
                Div(LedgerRowStyle.toModifier().toAttrs()) {
                    H3(metaTextModifier(ColorMode.current).toAttrs()) { Text(category.title) }
                    // A list, so each name can wrap as a unit and is announced as a separate item.
                    Ul(
                        Modifier
                            .display(DisplayStyle.Flex)
                            .flexWrap(FlexWrap.Wrap)
                            .margin(0.px)
                            .padding(0.px)
                            .styleModifier {
                                property("list-style", "none")
                                property("column-gap", "1.25em")
                            }
                            .toAttrs()
                    ) {
                        category.items.forEach { item ->
                            Li { Text(item) }
                        }
                    }
                }
            }
            Div(LedgerRowStyle.toModifier().toAttrs()) {
                Span {}
                P(Modifier.margin(0.px).toAttrs()) { Text(note) }
            }
        }
    }
}

@Composable
fun CertificationSection(certifications: List<HomeCertification>) {
    HomeSection(title = "保有資格") {
        Div(listModifier(gap = 0.5).toAttrs()) {
            certifications.forEach { certification ->
                Div(LedgerRowStyle.toModifier().toAttrs()) {
                    P(metaTextModifier(ColorMode.current).toAttrs()) { Text(certification.date) }
                    P(Modifier.margin(0.px).toAttrs()) { Text(certification.name) }
                }
            }
        }
    }
}

@Composable
fun HobbyNote(text: String) {
    val colorMode = ColorMode.current
    Footer(ruleAboveModifier(colorMode).fillMaxWidth().padding(top = 1.cssRem).toAttrs()) {
        P(metaTextModifier(colorMode).toAttrs()) { Text(text) }
    }
}

private fun listModifier(gap: Double): Modifier = Modifier
    .fillMaxWidth()
    .display(DisplayStyle.Flex)
    .flexDirection(FlexDirection.Column)
    .gap(gap.cssRem)

@Composable
private fun HomeSection(title: String, content: @Composable () -> Unit) {
    Section(
        listModifier(gap = 1.25)
            .then(ruleAboveModifier(ColorMode.current))
            .padding(top = 1.5.cssRem)
            .toAttrs()
    ) {
        H2(sectionHeadingModifier().toAttrs()) { Text(title) }
        content()
    }
}
