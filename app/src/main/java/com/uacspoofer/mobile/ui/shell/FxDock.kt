package com.uacspoofer.mobile.ui.shell

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class DockItem(val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

/**
 * FX AURORA COMMAND RAIL — the bottom navigation, level six:
 *
 *  - a flat strip pinned to the bottom edge (opaque chrome, hairline top) with five
 *    equal slots separated by thin vertical rules;
 *  - the active slot glows: a soft radial halo behind the glyph, the filled glyph pops
 *    in on a fast spring, the label lights accent;
 *  - a bright comet bar rides the top hairline between slots on a spring, with a soft
 *    aura under it — the rail's one piece of jewellery;
 *  - every slot is a full-height 58dp touch target.
 */
@Composable
internal fun FxDock(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val sx = LocalSx.current
    val anim = sx.anim != AnimLevel.OFF
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(58.dp)
            .background(sx.nav)
            .border(1.dp, sx.hairline),
    ) {
        val n = DOCK.size
        val slotW = maxWidth / n
        // The comet: the bright bar on the top hairline, sliding between slots on a
        // spring, with its soft aura underneath. Raw x offsets do not mirror in RTL:
        // slide from the right edge when the layout is right-to-left.
        val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
        val cometW = slotW * 0.44f
        val travel = maxWidth - cometW
        val f = if (rtl) 1f - selected / (n - 1f) else selected / (n - 1f)
        val cometX by animateDpAsState(travel * f, animationSpec = FxMotion.fast(anim), label = "rail-comet")
        Box(Modifier.offset(x = cometX).size(cometW, 7.dp).background(Brush.verticalGradient(listOf(sx.accent.copy(alpha = 0.0f), sx.accent.copy(alpha = 0.30f))), RoundedCornerShape(0.dp)))
        Box(
            Modifier
                .offset(x = cometX + (cometW - cometW * 0.62f) / 2f)
                .size(cometW * 0.62f, 3.dp)
                .background(Brush.horizontalGradient(listOf(lerp(sx.accent, Color.White, 0.25f), sx.accent)), RoundedCornerShape(50)),
        )
        Row(Modifier.fillMaxSize()) {
            DOCK.forEachIndexed { i, item ->
                RailSlot(item, on = i == selected, anim = anim, onSelect = { onSelect(i) })
                if (i < DOCK.lastIndex) {
                    Box(
                        Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .padding(vertical = 15.dp)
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
    val lift by animateFloatAsState(if (on) 1f else 0f, animationSpec = FxMotion.fast(anim), label = "rail-pop")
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
        // The active slot's halo: a soft radial bloom behind the glyph.
        if (on) {
            Box(
                Modifier
                    .size(46.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(sx.accent.copy(alpha = if (sx.light) 0.16f else 0.22f), Color.Transparent),
                        ),
                        CircleShape,
                    ),
            )
        }
        Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
            Icon(
                if (on) item.selectedIcon else item.icon,
                item.label,
                tint = if (on) sx.accent else sx.textFaint,
                modifier = Modifier
                    .size(width = 22.dp, height = 22.dp)
                    .graphicsLayer { scaleX = 0.86f + 0.14f * lift; scaleY = 0.86f + 0.14f * lift }
                    .offset(y = (-1f * lift).dp),
            )
            Spacer(Modifier.height(3.dp))
            androidx.compose.material3.Text(
                item.label,
                style = TextStyle(
                    fontFamily = Vazir,
                    fontSize = 10.sp * sx.textScale,
                    fontWeight = if (on) FontWeight.Medium else FontWeight.Normal,
                    color = if (on) sx.accent else sx.textFaint,
                    textAlign = TextAlign.Center,
                    textDirection = TextDirection.Content,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
