package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.Whatsapp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BundleCatalog
import com.example.ui.components.GoldButton
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StatusConnectedGreen
import com.example.ui.theme.TextGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.MainViewModel
import com.example.vpn.VpnStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onNavigateToPlans: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val dnsChoice by viewModel.dnsChoice.collectAsState()
    val killSwitch by viewModel.killSwitchEnabled.collectAsState()
    val autoReconnect by viewModel.autoReconnectEnabled.collectAsState()
    val selectedCarrier by viewModel.selectedCarrier.collectAsState()
    val quota by viewModel.userQuota.collectAsState()
    val telemetry by viewModel.telemetry.collectAsState()

    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    val dnsOptions = listOf("Cloudflare 1.1.1.1", "Google 8.8.8.8", "Quad9 9.9.9.9", "AdGuard Private")

    // Web Admin Portal URL (opens in browser)
    val adminWebPortalUrl = "https://ais-dev-covkf7okbrlwe6taoho4ou-226750319768.europe-west2.run.app/admin"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF040711))
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Title
        item {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                    text = "SETTINGS & USAGE PLANS",
                    color = Color(0xFFF3D279),
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Real-time data bundle monitor, active plans & connection settings",
                    color = Color(0xFFB0B7C3),
                    fontSize = 12.sp
                )
            }
        }

        // REAL-TIME DATA USAGE MONITOR CARD (Requested Feature)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF091222).copy(alpha = 0.90f))
                    .border(1.5.dp, GoldPrimary, RoundedCornerShape(18.dp))
                    .padding(18.dp)
                    .testTag("realtime_data_usage_monitor")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF07381E)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DataUsage,
                                    contentDescription = "Data Monitor",
                                    tint = StatusConnectedGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "LIVE DATA BUNDLE MONITOR",
                                    color = TextGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "Real-time bandwidth consumption",
                                    color = TextMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        // Live pulse badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (telemetry.status == VpnStatus.CONNECTED) Color(0xFF07381E) else Color(0xFF1E293B))
                                .border(
                                    1.dp,
                                    if (telemetry.status == VpnStatus.CONNECTED) StatusConnectedGreen.copy(alpha = 0.7f) else Color.Transparent,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (telemetry.status == VpnStatus.CONNECTED) StatusConnectedGreen else TextMuted)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (telemetry.status == VpnStatus.CONNECTED) "STREAMING" else "IDLE",
                                    color = if (telemetry.status == VpnStatus.CONNECTED) StatusConnectedGreen else TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Remaining Data Big Display
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = quota.remainingGbText,
                                color = StatusConnectedGreen,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Remaining of ${quota.totalGbText} Total Allowance",
                                color = Color(0xFFB0B7C3),
                                fontSize = 12.sp
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${(quota.usagePercentage * 100).toInt()}% USED",
                                color = GoldAccent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${quota.usedGbText} consumed",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live Linear Gauge
                    LinearProgressIndicator(
                        progress = { quota.usagePercentage },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = GoldPrimary,
                        trackColor = Color(0xFF1E2D48)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Live Ticker Metrics (Downloaded, Uploaded, Session Duration)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF060B17))
                            .border(1.dp, Color(0xFF162544), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.ArrowDownward, contentDescription = null, tint = StatusConnectedGreen, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "DOWNLOAD", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (telemetry.status == VpnStatus.CONNECTED) telemetry.speedDownFormatted else "0 KB/s",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(modifier = Modifier.height(26.dp).width(1.dp).background(Color(0xFF162544)))

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.ArrowUpward, contentDescription = null, tint = Color(0xFF64B5F6), modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "UPLOAD", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (telemetry.status == VpnStatus.CONNECTED) telemetry.speedUpFormatted else "0 KB/s",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(modifier = Modifier.height(26.dp).width(1.dp).background(Color(0xFF162544)))

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Timer, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "SESSION", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (telemetry.status == VpnStatus.CONNECTED) telemetry.durationFormatted else "00:00",
                                color = GoldLight,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // ACTIVE PLAN & VOUCHER DETAILS CARD
        item {
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.VpnKey, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "ACTIVE PLAN SPECIFICATIONS", color = TextGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF07381E))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (quota.isExpired) "EXPIRED" else "ACTIVE",
                                color = if (quota.isExpired) Color(0xFFFF5252) else StatusConnectedGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    SettingInfoRow("Current Package", quota.planName)
                    SettingInfoRow("Voucher Code", quota.activeCode ?: "Pre-loaded Trial")
                    SettingInfoRow("Total Allocated", quota.totalGbText)
                    SettingInfoRow("Expiry Date", if (quota.expiresAt > 0) dateFormat.format(Date(quota.expiresAt)) else "30 Days")

                    Spacer(modifier = Modifier.height(14.dp))

                    GoldButton(
                        text = "VIEW MORE PLANS & DATA BUNDLES",
                        onClick = onNavigateToPlans,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "settings_view_plans_button"
                    )
                }
            }
        }

        // NETWORK PAYLOAD & DNS CONFIGURATION
        item {
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "NETWORK & SECURITY TUNNEL",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    SettingInfoRow("Active Carrier", selectedCarrier.name)
                    SettingInfoRow("Bypass Profile", selectedCarrier.payloadProfile)

                    Spacer(modifier = Modifier.height(12.dp))

                    // Kill Switch Toggle
                    SettingToggleRow(
                        title = "Kill Switch",
                        description = "Blocks all unencrypted internet traffic if VPN tunnel disconnects",
                        isChecked = killSwitch,
                        onCheckedChange = { viewModel.setKillSwitch(it) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Auto Reconnect Toggle
                    SettingToggleRow(
                        title = "Auto Reconnect",
                        description = "Resumes VPN tunnel automatically upon network handoff",
                        isChecked = autoReconnect,
                        onCheckedChange = { viewModel.setAutoReconnect(it) }
                    )
                }
            }
        }

        // SECURE DNS RESOLVER SELECTOR
        item {
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Dns, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "SECURE DNS RESOLVER", color = TextGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    dnsOptions.forEach { dns ->
                        val isSelected = dns == dnsChoice
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) NavyBorder else Color.Transparent)
                                .clickable { viewModel.setDnsChoice(dns) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = dns,
                                color = if (isSelected) TextGold else TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                            if (isSelected) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // WHATSAPP PAYMENT & SUPPORT
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF091222).copy(alpha = 0.90f))
                    .border(1.2.dp, Color(0xFF25D366).copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Whatsapp, contentDescription = null, tint = Color(0xFF25D366), modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "WHATSAPP SUPPORT & ORDERS", color = TextGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = BundleCatalog.WHATSAPP_DISPLAY,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Order bundles, submit payment proof, and receive instant TRIAL- voucher codes.",
                        color = Color(0xFFB0B7C3),
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    GoldButton(
                        text = "CHAT ON WHATSAPP",
                        onClick = { viewModel.contactWhatsAppSupport(context) },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.Whatsapp
                    )
                }
            }
        }

        // ADMIN WEB DASHBOARD LINK (Removed dashboard UI from APK, provided as link to website!)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF091222).copy(alpha = 0.90f))
                    .border(1.2.dp, GoldPrimary.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "ADMIN WEB CONSOLE", color = TextGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Log in securely to the website dashboard to generate 14-digit TRIAL- codes, deploy VLESS payloads, and manage user activations.",
                        color = Color(0xFFB0B7C3),
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF050B17))
                            .border(1.dp, GoldPrimary, RoundedCornerShape(12.dp))
                            .clickable {
                                try {
                                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(adminWebPortalUrl)).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    }
                                    context.startActivity(browserIntent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Opening Admin Web Portal...", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.OpenInNew, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "LOG IN TO ADMIN DASHBOARD (WEBSITE)",
                                color = GoldLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        }

        // App Information Footer
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "MR SANIE VPN 🇿🇦 • Version 1.0.0", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                Text(text = "South Africa Dedicated Tunnel & Zero-Rate Payloads", color = TextMuted, fontSize = 10.sp)
                Text(text = "Support him ❤️ 💙 guys", color = GoldLight, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SettingInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextSecondary, fontSize = 12.sp)
        Text(text = value, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    description: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(text = description, color = TextMuted, fontSize = 11.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = NavyBackground,
                checkedTrackColor = GoldPrimary,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = NavyCardElevated
            )
        )
    }
}
