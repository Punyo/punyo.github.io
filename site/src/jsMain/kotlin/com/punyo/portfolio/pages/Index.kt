package com.punyo.portfolio.pages

import androidx.compose.runtime.Composable
import com.punyo.portfolio.components.layouts.PageLayoutData
import com.punyo.portfolio.components.sections.CertificationSection
import com.punyo.portfolio.components.sections.ExperienceSection
import com.punyo.portfolio.components.sections.FeaturedWorksSection
import com.punyo.portfolio.components.sections.HobbyNote
import com.punyo.portfolio.components.sections.HomeCertification
import com.punyo.portfolio.components.sections.HomeSkillCategory
import com.punyo.portfolio.components.sections.HomeSocialLink
import com.punyo.portfolio.components.sections.ProfileSection
import com.punyo.portfolio.components.sections.SkillsSection
import com.punyo.portfolio.components.sections.rememberTimeline
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.data.add
import com.varabyte.kobweb.core.init.InitRoute
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.layout.Layout
import org.jetbrains.compose.web.css.cssRem

@InitRoute
fun initHomePage(ctx: InitRouteContext) {
    ctx.data.add(PageLayoutData("Home"))
}

@Page
@Layout(".components.layouts.PageLayout")
@Composable
fun HomePage() {
    val timeline = rememberTimeline()

    Column(Modifier.fillMaxWidth().gap(2.5.cssRem)) {
        ProfileSection(
            name = "Punyo",
            specialty = "Androidアプリ開発",
            affiliation = "名古屋工業大学 工学部 情報工学科",
            message = "日々キーボードをしばいている名古屋の学生",
            avatarSrc = "/avatar.png",
            socialLinks = listOf(
                HomeSocialLink(label = "GitHub", href = "https://github.com/Punyo"),
                HomeSocialLink(label = "Qiita", href = "https://qiita.com/Punyo"),
            ),
        )
        FeaturedWorksSection(featuredProjects)
        ExperienceSection(timeline)
        SkillsSection(
            categories = listOf(
                HomeSkillCategory(
                    title = "言語/フレームワーク/プラットフォーム",
                    items = listOf(
                        "Android", "C", "C++", "C#", ".NET", "Unity", "Python", "Java", "Jetpack Compose", "Kotlin",
                        "Ktor",
                    ),
                ),
                HomeSkillCategory(
                    title = "ツール",
                    items = listOf(
                        "Android Studio", "Azure", "Docker", "Git", "GitHub", "GitHub Actions", "GitHub Pages",
                        "Google Play Console", "IntelliJ IDEA", "Visual Studio", "Visual Studio Code",
                    ),
                ),
            ),
            note = "インターンでは、Azure Functions/Cosmos DBを用いたバックエンドの実装や、Claude Codeの実戦での運用も経験しました。",
        )
        CertificationSection(
            certifications = listOf(
                HomeCertification(name = "TOEIC Listening & Reading Test (Score:910)", date = "2026/06"),
                HomeCertification(name = "応用情報技術者試験", date = "2025/12"),
                HomeCertification(name = "実用英語技能検定 準1級", date = "2022/03"),
            )
        )
        HobbyNote("機械いじりとおさんぽとずんだもんがすきです")
    }
}
