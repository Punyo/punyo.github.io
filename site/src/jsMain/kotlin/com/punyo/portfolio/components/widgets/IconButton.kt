package com.punyo.portfolio.components.widgets

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.dom.ElementRefScope
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.setVariable
import com.varabyte.kobweb.silk.components.forms.Button
import com.varabyte.kobweb.silk.components.forms.ButtonVars
import org.jetbrains.compose.web.css.em
import org.w3c.dom.HTMLButtonElement
import com.punyo.portfolio.CircleButtonVariant
import com.punyo.portfolio.UncoloredButtonVariant

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    ref: ElementRefScope<HTMLButtonElement>? = null,
    content: @Composable () -> Unit,
) {
    Button(
        onClick = { onClick() },
        modifier.setVariable(ButtonVars.FontSize, 1.em), // Make button icon size relative to parent container font size
        variant = CircleButtonVariant.then(UncoloredButtonVariant),
        ref = ref,
    ) {
        content()
    }
}
