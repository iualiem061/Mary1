package com.uacspoofer.mobile.ui.shell

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class DockItem(val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

/**
 * FxDock — the floating expressive navigation dock replacing the standard NavigationBar
 * (per the mobile-design-android skill: pill indicator on the active destination, active
 * labels in the secondary role colour — not onSurface).
 *
 *  - floating 26dp-radius container over content, horizontally inset, spring-elevated in light;
 *  - the pill indicator slides between destinations on a fast spatial spring
 *    (Modifier.offset follows the layout direction, so RTL mirrors for free);
 *  - active icon flips to its filled glyph and rides the pill; label emphasizes;
 *  - 66dp tall, every slot is a full-height 48dp+ touch target.
 */
@Composable
internal fun FxDock(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val sx = LocalSx.current
    val anim = sx.anim != AnimLevel.OFF
    val container = if (sx.light) Color.White else lerp(sx.surfaceHigh, Color(0xFF0A84FF), 0.06f)
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .height(66.dp)
            .shadow(
                if (sx.light) 14.dp else 0.dp,
                RoundedCornerShape(26.dp),
                clip = false,
                ambientColor = Color(0x14000000),
                spotColor = Color(0x28004499),
            )
            .clip(RoundedCornerShape(26.dp))
            .background(
                if (sx.light) {
                    Brush.verticalGradient(listOf(container, container))
                } else {
                    Brush.verticalGradient(listOf(container, lerp(container, Color.Black, 0.14f)))
                },
            ),
    ) {
        val n = DOCK.size
        // One shared pill slides between the five destinations — a single spring element.
        val itemW = maxWidth / n
        val pillW = itemW - 10.dp
        val travel = maxWidth - pillW
        val f = selected / (n - 1f)
        val pillX by animateDpAsState(travel * f, animationSpec = FxSprings.fast(anim), label = "dock-pill")
        Box(
            Modifier
                .offset(x = pillX)
                .size(pillW, 34.dp)
                .align(Alignment.CenterStart)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(lerp(sx.accent, Color.White, 0.14f), sx.accent))),
        )
        Row(Modifier.fillMaxSize()) {
            DOCK.forEachIndexed { i, item ->
                DockSlot(item, on = i == selected, anim = anim, onSelect = { onSelect(i) })
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.DockSlot(
    item: DockItem,
    on: Boolean,
    anim: Boolean,
    onSelect: () -> Unit,
) {
    val sx = LocalSx.current
    val source = remember { MutableInteractionSource() }
    val lift by animateFloatAsState(if (on) 1f else 0f, animationSpec = FxSprings.effects(anim), label = "dock-icon")
    Box(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(interactionSource = source, indication = null, onClick = onSelect)
            .semantics {
                role = Role.Tab
                contentDescription = item.label
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                if (on) item.selectedIcon else item.icon,
                item.label,
                tint = if (on) sx.onAccent else sx.textFaint,
                modifier = Modifier.size(width = 26.dp, height = 26.dp).offset(y = (-1.5f * lift).dp),
            )
            Spacer(Modifier.height(3.dp))
            SText(
                item.label,
                size = 10.5.sp,
                weight = if (on) FontWeight.Bold else FontWeight.Medium,
                // Skill rule: active nav labels use the secondary role colour.
                color = if (on) sx.secondary else sx.textFaint,
                maxLines = 1,
            )
        }
    }
}

private val DOCK = listOf(
    DockItem("اتصال", IconsOff.power, IconsOn.power),
    DockItem("مکان‌ها", IconsOff.globe, IconsOn.globe),
    DockItem("موتورها", IconsOff.star, IconsOn.star),
    DockItem("سرعت", IconsOff.speed, IconsOn.speed),
    DockItem("پروفایل", IconsOff.person, IconsOn.person),
)

private object IconsOff {
    val power = Icons.Outlined.PowerSettingsNew
    val globe = Icons.Outlined.Language
    val star = Icons.Outlined.Star
    val speed = Icons.Outlined.Speed
    val person = Icons.Outlined.Person
}

private object IconsOn {
    val power = Icons.Filled.PowerSettingsNew
    val globe = Icons.Filled.Language
    val star = Icons.Filled.Star
    val speed = Icons.Filled.Speed
    val person = Icons.Filled.Person
}
