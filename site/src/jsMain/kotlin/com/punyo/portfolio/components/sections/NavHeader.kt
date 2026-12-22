package com.punyo.portfolio.components.sections

import androidx.compose.runtime.*
import com.punyo.portfolio.components.widgets.IconButton
import com.punyo.portfolio.toSitePalette
import com.varabyte.kobweb.browser.dom.ElementTarget
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.functions.clamp
import com.varabyte.kobweb.compose.dom.ref
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.foundation.layout.Spacer
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.silk.components.graphics.Image
import com.varabyte.kobweb.silk.components.icons.CloseIcon
import com.varabyte.kobweb.silk.components.icons.HamburgerIcon
import com.varabyte.kobweb.silk.components.icons.MoonIcon
import com.varabyte.kobweb.silk.components.icons.SunIcon
import com.varabyte.kobweb.silk.components.navigation.Link
import com.varabyte.kobweb.silk.components.navigation.UncoloredLinkVariant
import com.varabyte.kobweb.silk.components.navigation.UndecoratedLinkVariant
import com.varabyte.kobweb.silk.components.overlay.Overlay
import com.varabyte.kobweb.silk.components.overlay.OverlayVars
import com.varabyte.kobweb.silk.components.overlay.PopupPlacement
import com.varabyte.kobweb.silk.components.overlay.Tooltip
import com.varabyte.kobweb.silk.components.text.SpanText
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.animation.Keyframes
import com.varabyte.kobweb.silk.style.animation.toAnimation
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.breakpoint.displayIfAtLeast
import com.varabyte.kobweb.silk.style.breakpoint.displayUntil
import com.varabyte.kobweb.silk.style.toModifier
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import kotlinx.browser.document
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Nav
import org.jetbrains.compose.web.events.SyntheticKeyboardEvent
import org.w3c.dom.HTMLButtonElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.asList

/** Aligned with the page content column (see `PageContentStyle`). */
val NavHeaderStyle = CssStyle {
    base { Modifier.fillMaxWidth().padding(leftRight = 1.25.cssRem, topBottom = 0.75.cssRem) }
    Breakpoint.MD { Modifier.maxWidth(52.cssRem).padding(leftRight = 2.cssRem, topBottom = 0.75.cssRem) }
}

private const val MENU_ID = "side-menu"

/**
 * Pages are links in the accent color. The current page is shown in the text color with an accent bar under it, and a
 * page under a section (such as a work detail page) marks that section.
 */
@Composable
private fun NavLink(path: String, text: String, onClick: (() -> Unit)? = null) {
    val currentPath = rememberPageContext().route.path
    val isPage = currentPath == path
    val isSection = !isPage && path != "/" && currentPath.startsWith("$path/")

    var modifier: Modifier = if (onClick != null) Modifier.onClick { onClick() } else Modifier
    if (isPage || isSection) {
        modifier = modifier
            .attr("aria-current", if (isPage) "page" else "true")
            .fontWeight(FontWeight.Bold)
            .borderBottom(2.px, LineStyle.Solid, ColorMode.current.toSitePalette().accent)
    }

    Link(
        path,
        text,
        modifier = modifier,
        variant = if (isPage || isSection) UndecoratedLinkVariant.then(UncoloredLinkVariant) else UndecoratedLinkVariant
    )
}

@Composable
private fun MenuItems(onItemClick: (() -> Unit)? = null) {
    NavLink("/", "Home", onClick = onItemClick)
    NavLink("/timeline", "Timeline", onClick = onItemClick)
    NavLink("/works", "Works", onClick = onItemClick)
}

@Composable
private fun ColorModeButton() {
    var colorMode by ColorMode.currentState
    IconButton(onClick = { colorMode = colorMode.opposite }, Modifier.ariaLabel("配色を切り替える")) {
        if (colorMode.isLight) MoonIcon() else SunIcon()
    }
    Tooltip(ElementTarget.PreviousSibling, "配色を切り替える", placement = PopupPlacement.BottomRight)
}

@Composable
private fun HamburgerButton(isExpanded: Boolean, onClick: () -> Unit, onElement: (HTMLButtonElement) -> Unit) {
    IconButton(
        onClick,
        Modifier
            .ariaLabel("メニューを開く")
            .attr("aria-expanded", isExpanded.toString())
            .attr("aria-controls", MENU_ID),
        ref = ref { onElement(it) },
    ) {
        HamburgerIcon()
    }
}

@Composable
private fun CloseButton(onClick: () -> Unit) {
    IconButton(
        onClick,
        Modifier.ariaLabel("メニューを閉じる"),
        // Move keyboard focus into the menu. Scrolling is prevented because the menu is still sliding in.
        ref = ref { it.asDynamic().focus(js("({ preventScroll: true })")) },
    ) {
        CloseIcon()
    }
}

/** Keeps Tab inside the open menu and closes it on Escape. */
private fun handleMenuKey(event: SyntheticKeyboardEvent, close: () -> Unit) {
    when (event.key) {
        "Escape" -> close()
        "Tab" -> {
            val menu = document.getElementById(MENU_ID) ?: return
            val focusable = menu.querySelectorAll("a[href], button").asList().filterIsInstance<HTMLElement>()
            val first = focusable.firstOrNull() ?: return
            val last = focusable.last()
            if (event.shiftKey && document.activeElement == first) {
                event.preventDefault()
                last.focus()
            } else if (!event.shiftKey && document.activeElement == last) {
                event.preventDefault()
                first.focus()
            }
        }
    }
}

val SideMenuSlideInAnim = Keyframes {
    from {
        Modifier.translateX(100.percent)
    }

    to {
        Modifier
    }
}

// Note: When the user closes the side menu, we don't immediately stop rendering it (at which point it would disappear
// abruptly). Instead, we start animating it out and only stop rendering it when the animation is complete.
enum class SideMenuState {
    CLOSED,
    OPEN,
    CLOSING;

    fun close() = when (this) {
        CLOSED -> CLOSED
        OPEN -> CLOSING
        CLOSING -> CLOSING
    }
}

@Composable
fun NavHeader() {
    Nav(NavHeaderStyle.toModifier().toAttrs { attr("aria-label", "サイト内") }) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Link(path = "/", variant = UndecoratedLinkVariant.then(UncoloredLinkVariant)) {
                Row(Modifier.gap(0.6.cssRem), verticalAlignment = Alignment.CenterVertically) {
                    // Block display overrides inline display of the <img> tag, so it calculates centering better
                    Image(
                        src = "/avatar.png",
                        alt = "",
                        modifier = Modifier
                            .size(2.25.cssRem)
                            .borderRadius(50.percent)
                            .display(DisplayStyle.Block)
                    )
                    SpanText("Punyo", Modifier.fontWeight(FontWeight.Bold))
                }
            }
            Spacer()

            Row(Modifier.gap(1.5.cssRem).displayIfAtLeast(Breakpoint.MD), verticalAlignment = Alignment.CenterVertically) {
                MenuItems()
                ColorModeButton()
            }

            Row(
                Modifier
                    .fontSize(1.5.cssRem)
                    .gap(1.cssRem)
                    .displayUntil(Breakpoint.MD),
                verticalAlignment = Alignment.CenterVertically
            ) {
                var menuState by remember { mutableStateOf(SideMenuState.CLOSED) }
                var menuButton by remember { mutableStateOf<HTMLButtonElement?>(null) }

                ColorModeButton()
                HamburgerButton(
                    isExpanded = menuState == SideMenuState.OPEN,
                    onClick = { menuState = SideMenuState.OPEN },
                    onElement = { menuButton = it },
                )

                if (menuState != SideMenuState.CLOSED) {
                    SideMenu(
                        menuState,
                        close = { menuState = menuState.close() },
                        onAnimationEnd = {
                            if (menuState == SideMenuState.CLOSING) {
                                menuState = SideMenuState.CLOSED
                                menuButton?.focus()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SideMenu(menuState: SideMenuState, close: () -> Unit, onAnimationEnd: () -> Unit) {
    Overlay(
        Modifier
            .setVariable(OverlayVars.BackgroundColor, Colors.Transparent)
            .onClick { close() }
    ) {
        key(menuState) { // Force recompute animation parameters when close button is clicked
            Column(
                Modifier
                    .id(MENU_ID)
                    .attr("role", "dialog")
                    .attr("aria-modal", "true")
                    .ariaLabel("メニュー")
                    .onKeyDown { handleMenuKey(it, close) }
                    .fillMaxHeight()
                    .width(clamp(8.cssRem, 33.percent, 10.cssRem))
                    .align(Alignment.CenterEnd)
                    // Close button will appear roughly over the hamburger button, so the user can close
                    // things without moving their finger / cursor much.
                    .padding(top = 1.cssRem, leftRight = 1.cssRem)
                    .gap(1.5.cssRem)
                    .backgroundColor(ColorMode.current.toSitePalette().nearBackground)
                    .animation(
                        SideMenuSlideInAnim.toAnimation(
                            duration = 200.ms,
                            timingFunction = if (menuState == SideMenuState.OPEN) AnimationTimingFunction.EaseOut else AnimationTimingFunction.EaseIn,
                            direction = if (menuState == SideMenuState.OPEN) AnimationDirection.Normal else AnimationDirection.Reverse,
                            fillMode = AnimationFillMode.Forwards
                        )
                    )
                    .borderRadius(topLeft = 2.cssRem)
                    .onClick { it.stopPropagation() }
                    .onAnimationEnd { onAnimationEnd() },
                horizontalAlignment = Alignment.End
            ) {
                CloseButton(onClick = { close() })
                Column(Modifier.padding(right = 0.75.cssRem).gap(1.5.cssRem).fontSize(1.4.cssRem), horizontalAlignment = Alignment.End) {
                    MenuItems(onItemClick = close)
                }
            }
        }
    }
}
