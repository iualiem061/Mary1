package com.uacspoofer.mobile.ui.shell

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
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
 * Shared page blocks for every full-screen page of the app (settings, engine settings,
 * tools, support, guide) — restyled to the FX Vista language:
 * a large collapsing quiet title, FLAT groups (hairlines, no container cards),
 * ghost icon circles, flat rectangular primary buttons, underline segmented controls.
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
    spacing: Dp = 14.dp,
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
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = bottom + 28.dp),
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
    val anim = sx.anim != AnimLevel.OFF
    Box(modifier.fillMaxWidth().height(if (subtitle.isNullOrBlank()) 64.dp else 78.dp)) {
        AnimatedContent(
            targetState = collapsed,
            transitionSpec = {
                if (targetState) {
                    (slideInVertically(FxMotion.standard(anim)) { -it } + fadeIn(FxMotion.effects(anim))) togetherWith fadeOut(FxMotion.effects(anim))
                } else {
                    fadeIn(FxMotion.effects(anim)) togetherWith (slideOutVertically(FxMotion.standard(anim)) { -it } + fadeOut(FxMotion.effects(anim)))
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
                    SText(title, size = 17.sp, weight = FontWeight.Medium, modifier = Modifier.weight(1f).semantics { heading() })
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
                        SText(title, size = 27.sp, weight = FontWeight.Medium, modifier = Modifier.semantics { heading() })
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
            SText(title, size = 24.sp, weight = FontWeight.Medium, modifier = Modifier.semantics { heading() })
            if (!subtitle.isNullOrBlank()) SText(subtitle, size = 12.5.sp, color = sx.textDim, maxLines = 2)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

/**
 * A titled Vista group: no container card — the micro-label section head, then the rows
 * straight on the stage (callers separate rows with [RowDivider]).
 */
@Composable
internal fun SGroup(title: String? = null, modifier: Modifier = Modifier, footer: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth()) {
        if (title != null) {
            SectionTitle(title)
        }
        Column(Modifier.fillMaxWidth(), content = content)
        if (footer != null) {
            SText(footer, size = 12.sp, color = LocalSx.current.textFaint, maxLines = 4, modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 6.dp))
        }
    }
}

/** Flat row: ghost icon, title, subtitle, chevron — on the stage, not in a card. */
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
            .padding(horizontal = 4.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            IconBox(icon, size = 38.dp, tint = tint)
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            SText(title, size = 15.5.sp, weight = FontWeight.Medium, maxLines = 2, ltr = titleLtr)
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
internal fun RowDivider(inset: Dp = 56.dp) {
    Box(Modifier.fillMaxWidth().padding(start = inset).height(1.dp).background(LocalSx.current.hairline.copy(alpha = 0.6f))))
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
    // Vista buttons: flat rectangles — filled for the primary role, hairline for secondary.
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier
            .clip(shape)
            .then(
                if (primary && enabled) Modifier
                    .background(base)
                else Modifier
                    .background(if (enabled) base.copy(alpha = if (sx.light) 0.08f else 0.12f) else sx.surfaceHigh)
                    .border(1.dp, sx.hairline, shape)
            )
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
        SText(text, size = 15.sp, weight = FontWeight.SemiBold, color = fgColor(sx, primary, enabled, color))
    }
}

private fun fgColor(sx: SxColors, primary: Boolean, enabled: Boolean, color: Color?): Color = when {
    !enabled -> sx.textFaint
    primary -> if (color == null) sx.onAccent else Color.White
    else -> sx.accent
}

/** Soft notice: an accent rule on the leading edge and the text — a quote, not a slab. */
@Composable
internal fun SNote(text: String, modifier: Modifier = Modifier, tone: Color = LocalSx.current.accent, icon: ImageVector = Icons.Outlined.Info) {
    val sx = LocalSx.current
    Row(
        modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(Modifier.width(3.dp).height(56.dp).background(tone))
        Spacer(Modifier.width(12.dp))
        Icon(icon, null, tint = tone, modifier = Modifier.size(19.dp).padding(top = 1.dp))
        Spacer(Modifier.width(9.dp))
        SText(text, size = 13.sp, color = sx.textDim, maxLines = 12, modifier = Modifier.weight(1f))
    }
}

/** Flat field: hairline panel, no fill. */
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
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier.fillMaxWidth().clip(shape).background(Color.Transparent)
            .border(1.dp, sx.hairline, shape)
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

/** Underline tabs: the Vista segmented control — a sliding accent rule under the active text. */
@Composable
internal fun <T> SSegmented(options: List<T>, selected: T, label: (T) -> String, modifier: Modifier = Modifier, onSelect: (T) -> Unit) {
    val sx = LocalSx.current
    val anim = sx.anim != AnimLevel.OFF
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val n = options.size.coerceAtLeast(1)
        val slotW = maxWidth / n
        val ruleW = slotW * 0.44f
        val travel = maxWidth - ruleW
        val idx = options.indexOf(selected).coerceAtLeast(0)
        val f = if (n > 1) idx / (n - 1f) else 0f
        val ruleX by androidx.compose.animation.core.animateDpAsState(travel * f, animationSpec = FxSprings.fast(anim), label = "seg-rule")
        Column(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth()) {
                options.forEach { o ->
                    val on = o == selected
                    Box(
                        Modifier.weight(1f).sxClick { onSelect(o) }.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        SText(label(o), size = 13.5.sp, weight = if (on) FontWeight.SemiBold else FontWeight.Normal, color = if (on) sx.accent else sx.textDim)
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(sx.hairline)) {
                Box(Modifier.offset(x = ruleX).size(ruleW, 2.dp).background(sx.accent))
            }
        }
    }
}

/** Radio option row — flat, hairline style. */
@Composable
internal fun SRadioRow(title: String, subtitle: String?, selected: Boolean, onClick: () -> Unit) {
    val sx = LocalSx.current
    Row(Modifier.fillMaxWidth().sxClick(onClick).padding(horizontal = 4.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(22.dp).clip(androidx.compose.foundation.shape.CircleShape)
                .border(1.5.dp, if (selected) sx.accent else sx.textFaint, androidx.compose.foundation.shape.CircleShape),
            contentAlignment = Alignment.Center,
        ) { if (selected) Box(Modifier.size(10.dp).background(sx.accent, androidx.compose.foundation.shape.CircleShape)) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            SText(title, size = 15.5.sp, weight = FontWeight.Medium)
            if (!subtitle.isNullOrBlank()) SText(subtitle, size = 12.5.sp, color = sx.textDim, maxLines = 3)
        }
    }
}

/** Small coloured tag on a hairline capsule. */
@Composable
internal fun STag(text: String, color: Color = LocalSx.current.accent) {
    val sx = LocalSx.current
    Box(Modifier.clip(RoundedCornerShape(50)).border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 2.dp)) {
        SText(text, size = 11.sp, color = color, weight = FontWeight.SemiBold)
    }
}

/** Paragraph text for guide and info pages (no line cap). */
@Composable
internal fun SParagraph(text: String, modifier: Modifier = Modifier, color: Color = LocalSx.current.textDim, size: androidx.compose.ui.unit.TextUnit = 13.5.sp) {
    SText(text, modifier = modifier, size = size, color = color, maxLines = Int.MAX_VALUE)
}
