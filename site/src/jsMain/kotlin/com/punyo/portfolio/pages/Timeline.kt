package com.punyo.portfolio.pages

import androidx.compose.runtime.Composable
import com.punyo.portfolio.components.layouts.PageLayoutData
import com.punyo.portfolio.components.sections.TimelineEntries
import com.punyo.portfolio.components.sections.TimelineState
import com.punyo.portfolio.components.sections.rememberTimeline
import com.punyo.portfolio.components.ui.pageTitleModifier
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.attr
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.data.add
import com.varabyte.kobweb.core.init.InitRoute
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.layout.Layout
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Text

@InitRoute
fun initTimelinePage(ctx: InitRouteContext) {
    ctx.data.add(PageLayoutData("Timeline"))
}

@Page
@Layout(".components.layouts.PageLayout")
@Composable
fun TimelinePage() {
    val timeline = rememberTimeline()

    Column(
        Modifier
            .fillMaxWidth()
            .gap(2.cssRem)
            .attr("id", "timeline")
    ) {
        H1(pageTitleModifier().toAttrs()) {
            Text("Timeline")
        }
        when (timeline) {
            TimelineState.Loading -> Unit
            TimelineState.Failed -> P { Text("経歴を読み込めませんでした。ページを再読み込みしてください。") }
            is TimelineState.Loaded -> TimelineEntries(timeline.entries)
        }
    }
}
