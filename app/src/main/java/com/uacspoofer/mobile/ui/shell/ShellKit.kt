@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.uacspoofer.mobile.ui.shell


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Shared page blocks for every full-screen page of the app (settings, engine settings,
 * tools, support, guide) — Material 3 components, M3 patterns only:
 * grouped tonal lists (surface containers, inset dividers), the M3 switch, segmented
 * buttons, outlined text fields, radio rows, filled and tonal buttons.
 */

/**
 * Page with a Material 3 collapsing title bar (medium top app bar that exits on scroll)
 * and a scrolling body. Draws its own status/nav bar padding.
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
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val scroll = androidx.compose.material3.TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        state = androidx.compose.material3.rememberTopAppBarState(),
    )
    androidx.compose.material3.Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scroll.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            androidx.compose.material3.MediumTopAppBar(
                title = { Text(title, style = MaterialTheme.typography.headlineSmall.fxEmphasized(), maxLines = 1) },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, "بازگشت")
                    }
                },
                actions = { actions() },
                scrollBehavior = scroll,
                colors = androidx.compose.material3.TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = padding.calculateTopPadding(),
                bottom = bottom + 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(spacing),
            content = content,
        )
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
    Row(
        modifier.fillMaxWidth().padding(start = 6.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundIconButtonFlat(Icons.AutoMirrored.Outlined.ArrowBack, onBack, description = "بازگشت")
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall.fxEmphasized())
            if (!subtitle.isNullOrBlank()) SText(subtitle, size = 12.5.sp, color = LocalSx.current.textDim, maxLines = 2)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

/**
 * A Material 3 settings group: a tonal container (surfaceContainerLow, 24dp corners)
 * with rows separated by inset hairlines, under a micro section label.
 */
@Composable
internal fun SGroup(title: String? = null, modifier: Modifier = Modifier, footer: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth()) {
        if (title != null) {
            SectionTitle(title)
        }
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow),
            content = content,
        )
        if (footer != null) {
            SText(footer, size = 12.sp, color = LocalSx.current.textFaint, maxLines = 4, modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp))
        }
    }
}

/** M3 list row: tonal icon container, headline, supporting line, chevron. */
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
        modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.sxClick(onClick) else Modifier)
            .defaultMinSize(minHeight = 64.dp)
            .padding(horizontal = 12.dp, vertical = 12.dp),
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

/** Inset hairline aligned with the row text (the M3 grouped-list divider). */
@Composable
internal fun RowDivider(inset: Dp = 64.dp) {
    HorizontalDivider(
        modifier = Modifier.fillMaxWidth().padding(start = inset, end = 8.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
    )
}

/** Material 3 buttons: filled for the primary role, tonal for the secondary. */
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
    if (primary) {
        Button(
            onClick = onClick,
            modifier = modifier.fillMaxWidth().height(52.dp),
            enabled = enabled,
            shape = RoundedCornerShape(16.dp),
            colors = if (color != null) ButtonDefaults.buttonColors(containerColor = color) else ButtonDefaults.buttonColors(),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 13.dp),
        ) {
            if (icon != null) {
                Icon(icon, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, style = MaterialTheme.typography.titleMedium)
        }
    } else {
        androidx.compose.material3.OutlinedButton(
            onClick = onClick,
            modifier = modifier.fillMaxWidth().height(52.dp),
            enabled = enabled,
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 13.dp),
        ) {
            if (icon != null) {
                Icon(icon, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** M3 tonal notice: a filled assist container with the tone icon. */
@Composable
internal fun SNote(text: String, modifier: Modifier = Modifier, tone: Color = LocalSx.current.accent, icon: ImageVector = Icons.Outlined.Info) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(scheme.surfaceContainerHigh)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(icon, null, tint = tone, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(10.dp))
        SText(text, size = 13.sp, color = scheme.onSurfaceVariant, maxLines = 12, modifier = Modifier.weight(1f))
    }
}

/** Material 3 outlined text field with a placeholder. */
@Composable
internal fun SField(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    ltr: Boolean = false,
    number: Boolean = false,
    minHeight: Dp = 56.dp,
    password: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth().heightIn(min = minHeight),
        singleLine = singleLine,
        enabled = true,
        placeholder = {
            Text(
                placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
            )
        },
        keyboardOptions = when {
            password -> KeyboardOptions(keyboardType = KeyboardType.Password)
            number -> KeyboardOptions(keyboardType = KeyboardType.Number)
            else -> KeyboardOptions.Default
        },
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            textDirection = if (ltr) TextDirection.Ltr else TextDirection.Content,
        ),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = scheme.primary,
            unfocusedBorderColor = scheme.outlineVariant,
            cursorColor = scheme.primary,
        ),
    )
}

/** Material 3 segmented buttons — the single-choice control. */
@Composable
internal fun <T> SSegmented(options: List<T>, selected: T, label: (T) -> String, modifier: Modifier = Modifier, onSelect: (T) -> Unit) {
    SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == selected,
                onClick = { onSelect(option) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
            ) {
                Text(
                    label(option),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Radio option row — the M3 radio button with headline and supporting text. */
@Composable
internal fun SRadioRow(title: String, subtitle: String?, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            SText(title, size = 15.5.sp, weight = FontWeight.Medium)
            if (!subtitle.isNullOrBlank()) SText(subtitle, size = 12.5.sp, color = scheme.onSurfaceVariant, maxLines = 3)
        }
    }
}

/** Small coloured tag on a tonal capsule. */
@Composable
internal fun STag(text: String, color: Color = LocalSx.current.accent) {
    val scheme = MaterialTheme.colorScheme
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(lerp(color, scheme.surfaceContainerHighest, 0.78f))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        SText(text, size = 11.sp, color = color, weight = FontWeight.SemiBold)
    }
}

/** Paragraph text for guide and info pages (no line cap). */
@Composable
internal fun SParagraph(text: String, modifier: Modifier = Modifier, color: Color = LocalSx.current.textDim, size: androidx.compose.ui.unit.TextUnit = 13.5.sp) {
    SText(text, modifier = modifier, size = size, color = color, maxLines = Int.MAX_VALUE)
}
