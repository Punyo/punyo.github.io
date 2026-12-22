package com.punyo.portfolio.pages

import androidx.compose.runtime.Composable
import com.punyo.portfolio.components.layouts.PageLayoutData
import com.punyo.portfolio.components.sections.WorkLink
import com.punyo.portfolio.components.sections.WorkMedia
import com.punyo.portfolio.components.sections.WorkProject
import com.punyo.portfolio.components.sections.WorkProjectEntry
import com.punyo.portfolio.components.sections.WorkYearSection
import com.punyo.portfolio.components.ui.pageTitleModifier
import com.punyo.portfolio.components.ui.ruleAboveModifier
import com.punyo.portfolio.components.ui.sectionHeadingModifier
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.data.add
import com.varabyte.kobweb.core.init.InitRoute
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.layout.Layout
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.TagElement
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement

private const val WIDGET_BACKGROUND = "打刻アプリ「NITechピロリン」の打刻ウィジェットは、iOS版にはあるのにAndroid版にはありませんでした。"
private const val WIDGET_PROPOSAL = "周りの友人やSNSで実装を望む声があったため、動くデモを作って大学に提案しました。"
private const val WIDGET_RESULT = "提案が採用されて技術補佐員となり、打刻の開始や時間割の確認ができる複数のウィジェットを実装しました。"

private val attendanceWidget = WorkProject(
    id = "attendance-widget",
    name = "打刻アプリのウィジェット",
    period = "2026年9月から11月",
    role = "技術補佐員（名古屋工業大学 情報基盤センター）",
    summary = WIDGET_BACKGROUND + WIDGET_PROPOSAL + WIDGET_RESULT,
    description = {
        P { Text(WIDGET_BACKGROUND) }
        P { Text(WIDGET_PROPOSAL + WIDGET_RESULT) }
    },
)

private const val SEARCH_OVERVIEW = "事前に数日分の講義室の予約状況をスクレイピングにより大学のサーバーから取得して端末内に保存し、現在空室になっている講義室と建物別の空室の数をすぐに確認できるAndroidアプリです。"
private const val SEARCH_RELEASE = "2024年10月から学内向けにGoogle Playにて配信を開始しました。"

private val nitechSearch = WorkProject(
    id = "nitech-search",
    name = "NITechSearch：名工大の講義室使用状況検索アプリ",
    period = "2024年8月～9月に制作",
    summary = SEARCH_OVERVIEW + SEARCH_RELEASE,
    media = listOf(
        WorkMedia.Video("/works/nitechvacancyviewer/video.mp4", "NITechSearchの操作を録画した動画"),
    ),
    description = {
        P {
            Text(SEARCH_OVERVIEW + "また、今日の講義室の予約状況と使用時間を部屋別に確認することもできます。")
        }
        P {
            Text(SEARCH_RELEASE)
        }
    },
    techStack = listOf("Jetpack Compose", "Retrofit", "Jsoup", "Tink"),
    links = listOf(
        WorkLink("詳細ページ", "/works/nitechvacancyviewer", isExternal = false),
        WorkLink("GitHub", "https://github.com/Punyo/NITechVacancyViewer"),
        WorkLink(
            "Google Play",
            "https://play.google.com/store/apps/details?id=com.punyo.nitechvacancyviewer"
        ),
    ),
)

private const val REGISTER_USAGE = "友人からの依頼で開発し、実際に使われました。"
private const val REGISTER_PLATFORM = "ネットワークが不安定になりやすい環境で使うため、Webではなくデスクトップアプリにしました。"

private val registerApp = WorkProject(
    id = "register-app",
    name = "レジ用アプリ",
    period = "2025年8月から10月",
    role = "Windows向け",
    summary = REGISTER_USAGE + REGISTER_PLATFORM,
    description = {
        P { Text(REGISTER_USAGE + REGISTER_PLATFORM) }
        P { Text("最初の要件は、会計中の品数と合計の表示、売上の集計、バーコードと二次元コードでの商品登録、数量変更、割引などでした。") }
        P { Text("その後の改善要求を受けて、商品の並び替え、取引の削除、マウスホイールでのスクロールを追加しました。") }
    },
    techStack = listOf("Compose Multiplatform"),
)

/** Works listed on the home page, in display order. */
val featuredProjects: List<WorkProject> = listOf(attendanceWidget, nitechSearch, registerApp)

val worksData: List<WorkYearSection> = listOf(
    WorkYearSection("2026", listOf(attendanceWidget)),
    WorkYearSection("2025", listOf(registerApp)),
    WorkYearSection(
        "2024", listOf(
            WorkProject(
                id = "taskmate",
                name = "TaskMate（第2回 C0deハッカソン with pixiv にて制作）",
                media = listOf(
                    WorkMedia.Video("/works/taskmate/assignmentscreen.mp4", "TaskMateの課題一覧画面を録画した動画"),
                    WorkMedia.Image("/works/taskmate/settings.png", "TaskMateの設定画面"),
                ),
                description = {
                    P {
                        Text("Moodleサーバーから情報を取得し、未提出/提出済みの課題とその期限をすぐに確認することができるAndroidアプリです。また、ユーザーが指定した時間までに課題を提出していなかった場合、指定されたアプリをロックする機能も実装されています。")
                    }
                    P {
                        Text("ハッカソンではバックエンド1人とアプリ側2人で分担して制作を行い、私はアプリ側のデータレイヤすべてと設定画面のUI（写真右）を担当しました。")
                    }
                },
                techStack = listOf("Jetpack Compose", "Ktor", "Node.js（バックエンド）"),
                links = listOf(
                    WorkLink("Qiitaでの紹介記事", "https://qiita.com/Punyo/items/15a8d9fb42ec37f57280"),
                ),
            ),
            nitechSearch,
        )
    ),
    WorkYearSection(
        "2021", listOf(
            WorkProject(
                id = "wordlist",
                name = "単語帳アプリ",
                media = listOf(
                    WorkMedia.Image("/works/wordlist/genrelist.png", "単語帳アプリの項目一覧画面"),
                    WorkMedia.Image("/works/wordlist/test.png", "単語帳アプリのテスト開始画面"),
                    WorkMedia.Image("/works/wordlist/quiz.png", "単語帳アプリの解答結果の画面"),
                    WorkMedia.Image("/works/wordlist/stat.png", "単語帳アプリの正解率の画面"),
                ),
                description = {
                    P {
                        Text("項目ごとに単語を登録でき、それらをランダムで出題する機能を有する単語帳アプリです。")
                    }
                    P {
                        Text("単語ごとの正解率を管理する機能も実装されています。")
                    }
                },
                techStack = listOf("Xamarin.Android"),
                links = listOf(
                    WorkLink("GitHub", "https://github.com/Punyo/AndroidApp"),
                ),
            ),
        )
    ),
    WorkYearSection(
        "2019", listOf(
            WorkProject(
                id = "timetable-todo",
                name = "時間割＆ToDo - 時間割、ToDoリスト",
                media = listOf(
                    WorkMedia.Image("/works/jikanwariandtodo/screenshot1.png", "時間割の設定画面"),
                    WorkMedia.Image("/works/jikanwariandtodo/screenshot2.png", "時間割の共有と読み取りの画面"),
                    WorkMedia.Image("/works/jikanwariandtodo/screenshot3.png", "ToDoの入力画面"),
                    WorkMedia.Image("/works/jikanwariandtodo/screenshot4.png", "ToDoの統計画面"),
                ),
                description = {
                    P {
                        Text("時間割とToDoリストを管理するためのAndroidアプリです。")
                    }
                    P {
                        Text("時間割機能では、どの曜日に授業があり、何時限あるのかを設定でき、最大10時限まで対応しています。授業内容はあらかじめ30種類が登録されており、さらに追加することも可能です。また、作成した時間割を二次元コードとして出力する機能も実装されています。")
                    }
                    P {
                        Text("ToDo機能では、1か月あたり最大20件のToDoを登録でき、その進捗状況を管理することができます。登録したToDoリストは3か月間保存され、完了したかどうかを追跡することができます。")
                    }
                    P {
                        TagElement<HTMLElement>("s", {}) { Text("2019年3月からGoogle Playにて配信を開始しました。") }
                        Text(" 現在は配信を停止しています")
                    }
                },
                techStack = listOf("Unity"),
                links = listOf(
                    WorkLink("Google Play 配信停止済み", "", isExternal = false),
                ),
            ),
        )
    ),
)

@InitRoute
fun initWorksPage(ctx: InitRouteContext) {
    ctx.data.add(PageLayoutData("Works"))
}

@Page
@Layout(".components.layouts.PageLayout")
@Composable
fun WorksPage() {
    val colorMode = ColorMode.current
    Column(
        Modifier
            .fillMaxWidth()
            .gap(2.5.cssRem)
            .attr("id", "works")
    ) {
        H1(pageTitleModifier().toAttrs()) {
            Text("Works")
        }
        worksData.forEach { section ->
            Section(
                ruleAboveModifier(colorMode)
                    .fillMaxWidth()
                    .padding(top = 1.5.cssRem)
                    .toAttrs()
            ) {
                H2(sectionHeadingModifier().margin(bottom = 1.25.cssRem).toAttrs()) {
                    Text(section.year)
                }
                Column(Modifier.fillMaxWidth().gap(3.cssRem)) {
                    section.projects.forEach { project ->
                        WorkProjectEntry(project)
                    }
                }
            }
        }
    }
}
