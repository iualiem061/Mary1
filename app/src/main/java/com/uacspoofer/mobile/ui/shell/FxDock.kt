package com.uacspoofer.mobile.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.ui.graphics.Color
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
 * FX VISTA COMMAND RAIL — the bottom navigation, rebuilt as a flat rail:
 *
 *  - a single flat strip pinned to the bottom edge: opaque chrome, one hairline top edge;
 *  - five equal slots separated by thin vertical rules (the instrument-panel look);
 *  - the active slot carries an accent underline on that top edge (sliding between slots
 *    on a spring), the accent glyph and its label;
 *  - every slot is a full-height 62dp touch target.
 */
@Composable
internal fun FxDock(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val sx = LocalSx.current
    val anim = sx.anim != AnimLevel.OFF
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(62.dp)
            .background(sx.nav)
            .border(1.dp, sx.hairline),
    ) {
        val n = DOCK.size
        val slotW = maxWidth / n
        // The accent underline rides the top hairline, sliding between slots.
        val indicatorW = slotW * 0.42f
        val travel = maxWidth - indicatorW
        val f = selected / (n - 1f)
        val indicatorX by animateDpAsState(travel * f, animationSpec = FxSprings.fast(anim), label = "rail-underline")
        Box(
            Modifier
                .offset(x = indicatorX)
                .size(indicatorW, 2.dp)
                .background(sx.accent),
        )
        Row(Modifier.fillMaxSize()) {
            DOCK.forEachIndexed { i, item ->
                RailSlot(item, on = i == selected, anim = anim, onSelect = { onSelect(i) })
                if (i < DOCK.lastIndex) {
                    Box(
                        Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .padding(vertical = 16.dp)
                            .background(sx.hairline),
                    )
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.RailSlot(
    item: DockItem,
    on: Boolean,
    anim: Boolean,
    onSelect: () -> Unit,
) {
    val sx = LocalSx.current
    val source = remember { MutableInteractionSource() }
    val lift by animateFloatAsState(if (on) 1f else 0f, animationSpec = FxSprings.effects(anim), label = "rail-icon")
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
                tint = if (on) sx.accent else sx.textFaint,
                modifier = Modifier.size(width = 23.dp, height = 23.dp).offset(y = (-1f * lift).dp),
            )
            Spacer(Modifier.height(3.dp))
            androidx.compose.material3.Text(
                item.label,
                style = androidx.compose.ui.text.TextStyle(
                    fontFamily = Vazir,
                    fontSize = 10.sp * sx.textScale,
                    fontWeight = if (on) FontWeight.Medium else FontWeight.Normal,
                    color = if (on) sx.accent else sx.textFaint,
                ),
                maxLines = 1,
            )
        }
    }
}

private val DOCK = listOf(
    DockItem("اتصال", Icons.Outlined.PowerSettingsNew, Icons.Filled.PowerSettingsNew),
    DockItem("مکان‌ها", Icons.Outlined.Language, Icons.Filled.Language),
    DockItem("موتورها", Icons.Outlined.Star, Icons.Filled.Star),
    DockItem("سرعت", Icons.Outlined.Speed, Icons.Filled.Speed),
    DockItem("پروفایل", Icons.Outlined.Person, Icons.Filled.Person),
)
