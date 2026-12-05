package com.uacspoofer.mobile.ui.shell

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Shared building blocks for every full-screen page of the app (settings, engine settings,
 * tools, support, guide). FX Vision anatomy: large collapsing titles, thick glass slabs and
 * the brand gradient for every active control.
 */

/**
 * Page with a large title that collapses into a compact bar as the body scrolls, and a
 * scrolling body. Draws its own status/nav bar padding.
 */
@Composable
internal fun SubPage(
    title: String,
    onBack: () -> Unit,
    subtitle: String? = null,
    listState: LazyListState = rememberLazyListState(),
    actions: @Composable RowScope.() -> Unit = {},
    spacing: Dp = 12.dp,
    content: LazyListScope.() -> Unit,
) {
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val collapsed by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 40 } }
    Column(Modifier.fillMaxSize()) {
        CollapsingHeader(title, subtitle, collapsed, onBack, Modifier.padding(top = top), actions)
        LazyColumn(
            Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottom + 28.dp),
            verticalArrangement = Arrangement.spacedBy(spacing),
            content = content,
        )
    }
}

/** Large title when open, compact title bar once the user scrolls into the content. */
@Composable
private fun CollapsingHeader(
    title: String,
    subtitle: String?,
    collapsed: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val sx = LocalSx.current
    val dur = if (sx.anim == AnimLevel.OFF) 0 else 200
    Box(modifier.fillMaxWidth().height(if (subtitle.isNullOrBlank()) 64.dp else 78.dp)) {
        AnimatedContent(
            targetState = collapsed,
            transitionSpec = {
                if (targetState) {
                    (slideInVertically(tween(dur)) { -it } + fadeIn(tween(dur))) togetherWith fadeOut(tween(dur / 2))
                } else {
                    fadeIn(tween(dur / 2)) togetherWith (slideOutVertically(tween(dur)) { -it } + fadeOut(tween(dur)))
                }
            },
            label = "collapse",
        ) { small ->
            if (small) {
                Row(
                    Modifier.fillMaxSize().padding(start = 6.dp, end = 10.dp, top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RoundIconButtonFlat(Icons.AutoMirrored.Outlined.ArrowBack, onBack, size = 40.dp, iconSize = 20.dp, description = "بازگشت")
                    Spacer(Modifier.width(10.dp))
                    SText(title, size = 17.sp, weight = FontWeight.Bold, modifier = Modifier.weight(1f).semantics { heading() })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, content = actions)
                }
            } else {
                Row(
                    Modifier.fillMaxSize().padding(start = 6.dp, end = 10.dp, top = 8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    RoundIconButtonFlat(Icons.AutoMirrored.Outlined.ArrowBack, onBack, size = 40.dp, iconSize = 20.dp, description = "بازگشت")
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        SText(title, size = 26.sp, weight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
                        if (!subtitle.isNullOrBlank()) SText(subtitle, size = 12.5.sp, color = sx.textDim, maxLines = 2)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, content = actions)
                }
            }
        }
    }
}

/** Header row for pages that lay out their own body. */
@Composable
internal fun PageHeader(
    title: String,
    onBack: () -> Unit,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val sx = LocalSx.current
    Row(
        modifier.fillMaxWidth().padding(start = 6.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundIconButtonFlat(Icons.AutoMirrored.Outlined.ArrowBack, onBack, size = 40.dp, iconSize = 20.dp, description = "بازگشت")
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            SText(title, size = 22.sp, weight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
            if (!subtitle.isNullOrBlank()) SText(subtitle, size = 12.5.sp, color = sx.textDim, maxLines = 2)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

/** A titled slab holding rows separated by hairlines. */
@Composable
internal fun SGroup(title: String? = null, modifier: Modifier = Modifier, footer: String? = null, content: @Composable ColumnScope.() -> Unit) {
    val sx = LocalSx.current
    Column(modifier.fillMaxWidth()) {
        if (title != null) {
            SectionTitle(title)
        }
        Column(Modifier.fillMaxWidth().sxCard(sx), content = content)
        if (footer != null) {
            SText(footer, size = 12.sp, color = sx.textFaint, maxLines = 4, modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 6.dp))
        }
    }
}

/** Icon + title + subtitle + optional trailing; chevron when clickable and no trailing. */
@Composable
internal fun SRow(
    icon: ImageVector?,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    tint: Color = LocalSx.current.accent,
    subtitleColor: Color = LocalSx.current.textDim,
    titleLtr: Boolean = false,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val sx = LocalSx.current
    Row(
        modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.sxClick(onClick) else Modifier)
            .defaultMinSize(minHeight = 64.dp)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            IconBox(icon, size = 40.dp, tint = tint)
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            SText(title, size = 15.5.sp, weight = FontWeight.SemiBold, maxLines = 2, ltr = titleLtr)
            if (!subtitle.isNullOrBlank()) SText(subtitle, size = 12.5.sp, color = subtitleColor, maxLines = 3)
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        } else if (onClick != null) {
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, null, tint = sx.textFaint, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
internal fun SToggleRow(icon: ImageVector?, title: String, subtitle: String?, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    SRow(icon, title, subtitle, onClick = if (enabled) ({ onChange(!checked) }) else null, trailing = { SToggle(checked, onChange, enabled) })
}

/** Hairline inset to line up with the row text. */
@Composable
internal fun RowDivider(inset: Dp = 68.dp) {
    Box(Modifier.fillMaxWidth().padding(start = inset).height(1.dp).background(LocalSx.current.hairline.copy(alpha = 0.6f)))
}

@Composable
internal fun SButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    color: Color? = null,
) {
    val sx = LocalSx.current
    val base = color ?: sx.accent
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier
            .clip(shape)
            .then(
                if (primary && enabled) Modifier
                    .shadow(10.dp, shape, ambientColor = base.copy(alpha = 0.35f), spotColor = base.copy(alpha = 0.50f))
                    .background(Brush.horizontalGradient(listOf(base, lerp(base, sx.accent2, if (color == null) 0.5f else 0f))))
                else Modifier
                    .background(if (enabled) base.copy(alpha = 0.12f) else sx.glassFillHigh)
            )
            .then(if (!primary && enabled) Modifier.border(1.dp, sx.hairline.copy(alpha = 0.8f), shape) else Modifier)
            .then(if (enabled) Modifier.sxClick(onClick) else Modifier)
            .defaultMinSize(minHeight = 52.dp)
            .padding(horizontal = 22.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = fgColor(sx, primary, enabled, color), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        SText(text, size = 15.sp, weight = FontWeight.Bold, color = fgColor(sx, primary, enabled, color))
    }
}

private fun fgColor(sx: SxColors, primary: Boolean, enabled: Boolean, color: Color?): Color = when {
    !enabled -> sx.textFaint
    primary -> if (color == null) sx.onAccent else Color.White
    else -> sx.accent
}

/** Soft notice slab (info, success, warning) on tinted glass. */
@Composable
internal fun SNote(text: String, modifier: Modifier = Modifier, tone: Color = LocalSx.current.accent, icon: ImageVector = Icons.Outlined.Info) {
    val sx = LocalSx.current
    val shape = RoundedCornerShape(sx.radius.coerceAtMost(20.dp))
    Row(
        modifier.fillMaxWidth().clip(shape)
            .background(tone.copy(alpha = if (sx.light) 0.09f else 0.15f))
            .border(1.dp, tone.copy(alpha = if (sx.light) 0.22f else 0.32f), shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(icon, null, tint = tone, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        SText(text, size = 13.sp, color = sx.text, maxLines = 12, modifier = Modifier.weight(1f))
    }
}

/** Flat text field in the slab style. */
@Composable
internal fun SField(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    ltr: Boolean = false,
    number: Boolean = false,
    minHeight: Dp = 52.dp,
    password: Boolean = false,
) {
    val sx = LocalSx.current
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier.fillMaxWidth().clip(shape).background(sx.glassFillHigh)
            .border(1.dp, sx.hairline.copy(alpha = 0.8f), shape)
            .defaultMinSize(minHeight = minHeight)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (value.isEmpty()) SText(placeholder, size = 14.sp, color = sx.textFaint, maxLines = 2)
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = singleLine,
            keyboardOptions = when {
                password -> KeyboardOptions(keyboardType = KeyboardType.Password)
                number -> KeyboardOptions(keyboardType = KeyboardType.Number)
                else -> KeyboardOptions.Default
            },
            visualTransformation = if (password) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            textStyle = TextStyle(
                fontFamily = if (ltr) androidx.compose.ui.text.font.FontFamily.Monospace else Vazir,
                fontSize = 14.sp * sx.textScale,
                color = sx.text,
                textDirection = if (ltr) TextDirection.Ltr else TextDirection.Content,
            ),
            cursorBrush = SolidColor(sx.accent),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Segmented control (two to five options): the active option rides a brand-gradient pill. */
@Composable
internal fun <T> SSegmented(options: List<T>, selected: T, label: (T) -> String, modifier: Modifier = Modifier, onSelect: (T) -> Unit) {
    val sx = LocalSx.current
    val shape = RoundedCornerShape(50)
    Row(Modifier.then(modifier).fillMaxWidth().clip(shape).background(sx.glassFill).border(1.dp, sx.hairline.copy(alpha = 0.8f), shape).padding(4.dp)) {
        options.forEach { o ->
            val on = o == selected
            Box(
                Modifier.weight(1f).clip(shape)
                    .background(
                        when {
                            on && sx.light -> Brush.linearGradient(listOf(Color.White, Color.White))
                            on -> Brush.horizontalGradient(listOf(sx.accent.copy(alpha = 0.85f), sx.accent2.copy(alpha = 0.55f)))
                            else -> Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                        }
                    )
                    .then(if (on) Modifier.border(1.dp, sx.specular.copy(alpha = 0.5f), shape) else Modifier)
                    .sxClick { onSelect(o) }.padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                SText(label(o), size = 13.5.sp, weight = if (on) FontWeight.Bold else FontWeight.Medium, color = if (on) sx.onAccent else sx.textDim)
            }
        }
    }
}

/** Radio option row. */
@Composable
internal fun SRadioRow(title: String, subtitle: String?, selected: Boolean, onClick: () -> Unit) {
    val sx = LocalSx.current
    Row(Modifier.fillMaxWidth().sxClick(onClick).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(22.dp).clip(CircleShape).border(2.dp, if (selected) sx.accent else sx.textFaint, CircleShape),
            contentAlignment = Alignment.Center,
        ) { if (selected) Box(Modifier.size(11.dp).clip(CircleShape).background(sx.accent)) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            SText(title, size = 15.5.sp, weight = FontWeight.SemiBold)
            if (!subtitle.isNullOrBlank()) SText(subtitle, size = 12.5.sp, color = sx.textDim, maxLines = 3)
        }
    }
}

/** Small coloured tag ("متصل", "پیشنهادی") on a glass capsule. */
@Composable
internal fun STag(text: String, color: Color = LocalSx.current.accent) {
    Box(Modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.14f)).border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 2.dp)) {
        SText(text, size = 11.sp, color = color, weight = FontWeight.SemiBold)
    }
}

/** Paragraph text for guide and info pages (no line cap). */
@Composable
internal fun SParagraph(text: String, modifier: Modifier = Modifier, color: Color = LocalSx.current.textDim, size: androidx.compose.ui.unit.TextUnit = 13.5.sp) {
    SText(text, modifier = modifier, size = size, color = color, maxLines = Int.MAX_VALUE)
}
