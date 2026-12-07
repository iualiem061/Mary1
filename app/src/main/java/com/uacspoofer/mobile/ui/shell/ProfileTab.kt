@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.uacspoofer.mobile.ui.shell


import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.uacspoofer.mobile.BuildConfig
import com.uacspoofer.mobile.R
import com.uacspoofer.mobile.simorgh.PowerMode

/**
 * FX Material profile: the M3 settings hub. The identity card (logo, name, version)
 * sits in a tonal container; every section is a grouped M3 list with tonal icon
 * containers, inset dividers and chevrons.
 */
@Composable
internal fun ProfileTab(onOpen: (Route) -> Unit, onOpenEngines: () -> Unit) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val sx = LocalSx.current
    val powerFlow = remember(context) { PowerMode.flow(context) }
    val power by powerFlow.collectAsStateWithLifecycle(remember(context) { PowerMode.current(context) })
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 16.dp, end = 16.dp, top = topInset + 8.dp, bottom = bottomInset + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        item(key = "t") { ScreenTitle("پروفایل", subtitle = "هویت، داده‌ها و پشتیبانی") }
        item(key = "id") { AppIdentityRow() }
        item(key = "battery") {
            SGroup("حالت باتری") {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    SSegmented(PowerMode.entries, power, { it.titleFa }) { PowerMode.set(context, it) }
                    Spacer(Modifier.height(10.dp))
                    Text(power.subtitleFa, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, maxLines = 3)
                }
                SRow(Icons.Outlined.BatteryChargingFull, "باتری و مصرف", "بهینه‌سازی باتری اندروید و صرفه‌جویی جزئی") { onOpen(Route.BATTERY) }
            }
        }
        item(key = "conn") {
            SGroup("اتصال") {
                SRow(Icons.Outlined.Public, "سرورها و کانفیگ‌ها", "افزودن کانفیگ و اشتراک، Firefox VPN، پینگ") { onOpen(Route.SERVERS) }
                RowDivider()
                SRow(SubEngines.AUTO_ICON, "موتورها", "Auto، ترتیب امتحان و تنظیمات هر موتور") { onOpenEngines() }
                RowDivider()
                SRow(Icons.Outlined.Apps, "برنامه‌های خارج از تونل", "برنامه‌هایی که از وی‌پی‌ان عبور نکنند") { onOpen(Route.APP_BYPASS) }
                RowDivider()
                SRow(Icons.Outlined.Share, "اشتراک‌گذاری کانفیگ‌ها", "کپی، QR یا ارسال لینک کانفیگ و اشتراک") { onOpen(Route.SHARE) }
            }
        }
        item(key = "app") {
            SGroup("برنامه") {
                SRow(Icons.Outlined.Settings, "تنظیمات", "ظاهر، اتصال، امنیت و ابزارها") { onOpen(Route.SETTINGS) }
                RowDivider()
                SRow(Icons.Outlined.Palette, "شخصی‌سازی", "پوسته، رنگ و اندازه متن") { onOpen(Route.PERSONALIZE) }
                RowDivider()
                SRow(Icons.AutoMirrored.Outlined.HelpOutline, "راهنما", "آموزش گام‌به‌گام، موتورها و رفع اشکال") { onOpen(Route.GUIDE) }
            }
        }
        item(key = "tools") {
            SGroup("ابزارها") {
                SRow(Icons.Outlined.Route, "تست مسیر Xray", "بهترین مسیر برای کانفیگ انتخاب‌شده") { onOpen(Route.ROUTE_TEST) }
                RowDivider()
                SRow(Icons.Outlined.Build, "سازنده SNI", "ساخت و آزمایش کانفیگ با SNI") { onOpen(Route.SNI_MAKER) }
                RowDivider()
                SRow(Icons.AutoMirrored.Outlined.ListAlt, "لاگ زنده", "رویدادهای اتصال برای عیب‌یابی") { onOpen(Route.LIVE_LOGS) }
                RowDivider()
                SRow(Icons.Outlined.Security, "تست نشت کامل", "IP، DNS و WebRTC در browserleaks.com") {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://browserleaks.com/ip")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }
            }
        }
        item(key = "about") {
            SGroup("پشتیبانی") {
                SRow(Icons.Outlined.SupportAgent, "پشتیبانی و به‌روزرسانی", "نسخه‌ی جدید و مجوزها") { onOpen(Route.SUPPORT) }
                RowDivider()
                SRow(Icons.Outlined.BugReport, "گزارش مشکل", "فایل لاگ، گزارش خطا و مشخصات دستگاه") { onOpen(Route.REPORT) }
            }
        }
    }
}

@Composable
fun MenuRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    SRow(icon, title, subtitle, onClick = onClick)
}

/** Brand wordmark (mark + Mary VPN) on its black tile, with the version: top of About. */
@Composable
internal fun BrandWordmarkCard() {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(androidx.compose.ui.graphics.Color.Black)
            .padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(painterResource(R.drawable.brand_wordmark), "Mary VPN", Modifier.height(170.dp))
        Spacer(Modifier.height(6.dp))
        Text(
            "نسخه‌ی ${BuildConfig.VERSION_NAME} · متن‌باز (AGPL-3.0)",
            style = MaterialTheme.typography.bodySmall,
            color = androidx.compose.ui.graphics.Color(0xFFB8B8B8),
        )
    }
}

/** App name + logo in a tonal container: top of the profile. */
@Composable
internal fun AppIdentityRow() {
    val scheme = MaterialTheme.colorScheme
    val sx = LocalSx.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth().sxCard(sx),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painterResource(R.drawable.brand_logo), null,
                // White emblem art: the palette's deep tone keeps it visible on light cards too.
                Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(sx.accentDeep).padding(7.dp),
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Mary VPN", style = MaterialTheme.typography.titleLarge.fxEmphasized())
                Text(
                    "متن‌باز · نسخه‌ی ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
    }
}
