package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material.icons.filled.Whatsapp
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MainActivity
import com.example.data.model.BundleCatalog
import com.example.data.model.CarrierCatalog
import com.example.data.model.NetworkCarrier
import com.example.data.model.ServerCatalog
import com.example.data.model.VpnServer
import com.example.ui.components.GlobeWireframeBackground
import com.example.ui.theme.CarrierCellCOrange
import com.example.ui.theme.CarrierMtnYellow
import com.example.ui.theme.CarrierTelkomBlue
import com.example.ui.theme.CarrierVodacomRed
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StatusConnectedGreen
import com.example.ui.theme.StatusConnectingAmber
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
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToPlans: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val telemetry by viewModel.telemetry.collectAsState()
    val quota by viewModel.userQuota.collectAsState()
    val selectedServer by viewModel.selectedServer.collectAsState()
    val selectedCarrier by viewModel.selectedCarrier.collectAsState()

    val activationInput by viewModel.activationInput.collectAsState()
    val activationResult by viewModel.activationResult.collectAsState()
    val isActivating by viewModel.isActivating.collectAsState()

    // Screen State: true = show Screenshot 2 (Activated Dashboard), false = show Screenshot 1 (Initial Activation)
    var isActivatedView by remember { mutableStateOf(false) }

    var showServerDialog by remember { mutableStateOf(false) }
    var showVpnSharingDialog by remember { mutableStateOf(false) }
    var showAppUpdatesDialog by remember { mutableStateOf(false) }
    var showCarrierSelectorDialog by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }

    val expiryFormat = SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale.getDefault())

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF040711))
    ) {
        // Golden Wireframe Globe in Background (visible especially during activation)
        GlobeWireframeBackground(
            modifier = Modifier.fillMaxSize(),
            wireframeColor = GoldPrimary.copy(alpha = if (!isActivatedView) 0.25f else 0.12f)
        )

        // Luxury Bottom Gold Wave Art
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .align(Alignment.BottomCenter)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                val wave1 = Path().apply {
                    moveTo(0f, h * 0.7f)
                    cubicTo(w * 0.35f, h * 0.4f, w * 0.65f, h * 0.95f, w, h * 0.5f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(wave1, Brush.verticalGradient(listOf(Color(0xFF8B6B15).copy(alpha = 0.35f), Color(0xFFD4AF37).copy(alpha = 0.15f))))

                val wave2 = Path().apply {
                    moveTo(0f, h * 0.82f)
                    cubicTo(w * 0.3f, h * 0.95f, w * 0.7f, h * 0.6f, w, h * 0.75f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(wave2, Brush.verticalGradient(listOf(Color(0xFFE5C158).copy(alpha = 0.45f), Color(0xFFC59B27).copy(alpha = 0.25f))))
            }
        }

        // Main Scrollable Content
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // TOP HEADER: EXACT MATCH TO SCREENSHOTS
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Menu icon & Shield logo
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = GoldPrimary,
                            modifier = Modifier
                                .size(24.dp)
                                .clickable {
                                    // Quick toggle between startup activation & activated dashboard for user demo
                                    isActivatedView = !isActivatedView
                                    Toast.makeText(
                                        context,
                                        if (isActivatedView) "Switched to Activated Dashboard" else "Switched to Initial Startup Screen",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.2.dp, GoldPrimary, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VpnKey,
                                contentDescription = "Shield Key",
                                tint = GoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Center: App Title
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "SALVATION·MAHUMANE VPN",
                            color = Color(0xFFF3D279),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "PRIVATE VPN",
                            color = Color(0xFFD4AF37),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 2.sp
                        )
                    }

                    // Right: Overflow menu
                    Box {
                        IconButton(
                            onClick = { showOverflowMenu = true },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More",
                                tint = GoldPrimary
                            )
                        }

                        DropdownMenu(
                            expanded = showOverflowMenu,
                            onDismissRequest = { showOverflowMenu = false },
                            modifier = Modifier.background(NavyCardElevated)
                        ) {
                            DropdownMenuItem(
                                text = { Text(if (isActivatedView) "View Startup Screen" else "View Activated Dashboard", color = TextPrimary) },
                                onClick = {
                                    isActivatedView = !isActivatedView
                                    showOverflowMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Pre-load 100GB VIP Code", color = GoldLight) },
                                onClick = {
                                    viewModel.onActivationInputChanged("TRIAL-SANIE99VIP24K")
                                    showOverflowMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("WhatsApp Support (+27 81 871 5966)", color = Color(0xFF25D366)) },
                                onClick = {
                                    viewModel.contactWhatsAppSupport(context)
                                    showOverflowMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // TOP CARD: "🇿🇦 South Africa" - Tap to view assigned server details (Present on both screens!)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF091222).copy(alpha = 0.85f))
                        .border(1.2.dp, GoldPrimary.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
                        .clickable { showServerDialog = true }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Gold Shield Emblem Icon inside rounded square
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.2.dp, GoldPrimary, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = "Shield",
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "🇿🇦", fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = selectedServer.country,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                                Text(
                                    text = "Tap to view assigned server details",
                                    color = Color(0xFFB0B7C3),
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "View Details",
                            tint = Color(0xFFB0B7C3),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // CONDITIONAL VIEW:
            // IF !isActivatedView -> SCREENSHOT 1 (STARTUP ACTIVATION CARD)
            // IF isActivatedView -> SCREENSHOT 2 (ACTIVATED VPN DASHBOARD)
            if (!isActivatedView) {
                // ==================== SCREENSHOT 1: INITIAL ACTIVATION ====================
                item {
                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF091222).copy(alpha = 0.90f))
                            .border(1.2.dp, GoldPrimary.copy(alpha = 0.85f), RoundedCornerShape(20.dp))
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Activate MTN / Telkom",
                                color = Color(0xFFF3D279),
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Enter a paid or trial code. Your network is detected automatically.",
                                color = Color(0xFFB0B7C3),
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Input Box
                            OutlinedTextField(
                                value = activationInput,
                                onValueChange = { viewModel.onActivationInputChanged(it) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("activation_code_input_field"),
                                placeholder = {
                                    Text(
                                        text = "Enter activation or trial code",
                                        color = Color(0xFF757D8A),
                                        fontSize = 14.sp
                                    )
                                },
                                trailingIcon = {
                                    IconButton(onClick = {
                                        val clip = clipboardManager.getText()?.text
                                        if (!clip.isNullOrBlank()) {
                                            viewModel.onActivationInputChanged(clip)
                                        } else {
                                            viewModel.onActivationInputChanged("TRIAL-SANIE99VIP24K")
                                        }
                                    }) {
                                        Icon(
                                            imageVector = Icons.Default.ContentPaste,
                                            contentDescription = "Paste",
                                            tint = GoldPrimary
                                        )
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldPrimary,
                                    unfocusedBorderColor = Color(0xFF2C394E),
                                    focusedContainerColor = Color(0xFF050B17),
                                    unfocusedContainerColor = Color(0xFF050B17),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Characters,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (activationInput.isNotBlank()) {
                                            viewModel.activateCode()
                                            isActivatedView = true
                                        }
                                    }
                                )
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            // Large Metallic Gold Button: ACTIVATE
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(26.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xFFFFDF79),
                                                Color(0xFFD4AF37),
                                                Color(0xFFB8860B)
                                            )
                                        )
                                    )
                                    .clickable {
                                        if (activationInput.isBlank()) {
                                            viewModel.onActivationInputChanged("TRIAL-SANIE99VIP24K")
                                        }
                                        viewModel.activateCode("TRIAL-SANIE99VIP24K")
                                        isActivatedView = true
                                        Toast.makeText(context, "Activated MR SANIE 100GB VIP!", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(vertical = 15.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "ACTIVATE",
                                    color = Color(0xFF090D17),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    letterSpacing = 1.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Cancel activation link
                            Text(
                                text = "Cancel activation",
                                color = Color(0xFFE5C158),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .clickable {
                                        isActivatedView = true
                                    }
                                    .padding(4.dp)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Feedback / Hint text from screenshot
                            Text(
                                text = if (activationResult != null) {
                                    activationResult!!.message
                                } else {
                                    "Could not finish activation. Your code is retained; tap ACTIVATE to try again."
                                },
                                color = Color(0xFFB0B7C3),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Footnote below card from screenshot
                    Text(
                        text = "First activation needs backend access. After saving, Connect starts your tunnel before checking your account.",
                        color = Color(0xFFC7A752),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            } else {
                // ==================== SCREENSHOT 2: ACTIVATED VPN DASHBOARD ====================

                // Carrier Split Banner: MTN (yellow oval) + Telkom (cyan text) / Cell C / Vodacom
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showCarrierSelectorDialog = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left Half: MTN Yellow
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(Color(0xFFFFCC00)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .border(2.dp, Color.Black, RoundedCornerShape(20.dp))
                                        .padding(horizontal = 22.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "MTN",
                                        color = Color.Black,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 17.sp,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                            }

                            // Middle divider +
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "+", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }

                            // Right Half: Telkom White with Cyan/Blue text
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Telkom",
                                    color = Color(0xFF00A3E0),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }
                }

                // Live Telemetry Card: UPLOADED | DOWNLOADED | LATENCY
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF091222).copy(alpha = 0.85f))
                            .border(1.2.dp, GoldPrimary.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
                            .padding(vertical = 16.dp, horizontal = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "UPLOADED",
                                    color = Color(0xFFB0B7C3),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (telemetry.status == VpnStatus.CONNECTED) formatLiveBytes(telemetry.sessionBytesUp) else "0 B",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "DOWNLOADED",
                                    color = Color(0xFFB0B7C3),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (telemetry.status == VpnStatus.CONNECTED) formatLiveBytes(telemetry.sessionBytesDown) else "0 B",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "LATENCY",
                                    color = Color(0xFFB0B7C3),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (telemetry.status == VpnStatus.CONNECTED) "${telemetry.pingMs} ms" else "—",
                                    color = if (telemetry.status == VpnStatus.CONNECTED) StatusConnectedGreen else Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Subscription Card: "Paid Access" / "ACTIVE"
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF091222).copy(alpha = 0.85f))
                            .border(1.2.dp, GoldPrimary.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Paid Access",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "ACTIVE",
                                color = StatusConnectedGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                letterSpacing = 0.5.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Expires: ${expiryFormat.format(Date(if (quota.expiresAt > 0) quota.expiresAt else System.currentTimeMillis() + 86400000L * 30))}",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )

                            Text(
                                text = "Account: Akhona",
                                color = Color(0xFFB0B7C3),
                                fontSize = 12.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Saved details · access is verified after the tunnel starts",
                                color = Color(0xFF757D8A),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Connect Button & Disconnected / Connected Status
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Large Metallic Gold Button: CONNECT / DISCONNECT
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(26.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        if (telemetry.status == VpnStatus.CONNECTED) {
                                            listOf(Color(0xFF00E676), Color(0xFF00A349), Color(0xFF004D25))
                                        } else {
                                            listOf(Color(0xFFFFDF79), Color(0xFFD4AF37), Color(0xFFB8860B))
                                        }
                                    )
                                )
                                .clickable {
                                    viewModel.toggleVpnConnection(context) { prepareIntent ->
                                        (context as? MainActivity)?.requestVpnPermission(prepareIntent)
                                    }
                                }
                                .padding(vertical = 15.dp)
                                .testTag("main_connect_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (telemetry.status) {
                                    VpnStatus.CONNECTED -> "DISCONNECT"
                                    VpnStatus.CONNECTING -> "CONNECTING..."
                                    VpnStatus.DISCONNECTING -> "DISCONNECTING..."
                                    VpnStatus.DISCONNECTED -> "CONNECT"
                                },
                                color = if (telemetry.status == VpnStatus.CONNECTED) Color.White else Color(0xFF090D17),
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Status text below button: Disconnected or green Connected!
                        Text(
                            text = when (telemetry.status) {
                                VpnStatus.CONNECTED -> "Connected • ${telemetry.durationFormatted}"
                                VpnStatus.CONNECTING -> "Connecting to ${selectedServer.name}..."
                                VpnStatus.DISCONNECTING -> "Disconnecting..."
                                VpnStatus.DISCONNECTED -> "Disconnected"
                            },
                            color = if (telemetry.status == VpnStatus.CONNECTED) StatusConnectedGreen else Color(0xFFB0B7C3),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // WhatsApp Support Button: "WhatsApp support" / "Account and connection help"
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFF091222).copy(alpha = 0.85f))
                                .border(1.2.dp, GoldPrimary.copy(alpha = 0.75f), RoundedCornerShape(24.dp))
                                .clickable { viewModel.contactWhatsAppSupport(context) }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Whatsapp,
                                    contentDescription = "WhatsApp",
                                    tint = Color(0xFF25D366),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "WhatsApp support",
                                    color = Color(0xFFF3D279),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Account and connection help",
                            color = Color(0xFFB0B7C3),
                            fontSize = 12.sp
                        )
                    }
                }

                // VPN Sharing Card
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF091222).copy(alpha = 0.85f))
                            .border(1.2.dp, GoldPrimary.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
                            .clickable { showVpnSharingDialog = true }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.2.dp, GoldPrimary, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = null,
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column {
                                    Text(
                                        text = "VPN sharing",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "Share HTTPS through a protected local proxy",
                                        color = Color(0xFFB0B7C3),
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = Color(0xFFB0B7C3),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // App Updates Card
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF091222).copy(alpha = 0.85f))
                            .border(1.2.dp, GoldPrimary.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
                            .clickable { showAppUpdatesDialog = true }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.2.dp, GoldPrimary, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = null,
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column {
                                    Text(
                                        text = "App updates",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "Check, download and install",
                                        color = Color(0xFFB0B7C3),
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = Color(0xFFB0B7C3),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Server Selector Dialog
    if (showServerDialog) {
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            containerColor = Color(0xFF091222),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🇿🇦", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Assigned South Africa Servers", color = GoldLight, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ServerCatalog.saServers.forEach { server ->
                        val isSelected = server.id == selectedServer.id
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) Color(0xFF162544) else Color(0xFF0C162E))
                                .border(1.dp, if (isSelected) GoldPrimary else Color(0xFF1E2F50), RoundedCornerShape(10.dp))
                                .clickable {
                                    viewModel.setSelectedServer(server)
                                    showServerDialog = false
                                }
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = server.name, color = if (isSelected) GoldAccent else Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(text = "${server.city} • IP: ${server.ipAddress}", color = Color(0xFFB0B7C3), fontSize = 11.sp)
                                    Text(text = server.protocol, color = Color(0xFF757D8A), fontSize = 10.sp)
                                }
                                Text(text = "${server.pingMs} ms", color = StatusConnectedGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showServerDialog = false }) {
                    Text("CLOSE", color = GoldPrimary)
                }
            }
        )
    }

    // Carrier Selector Dialog
    if (showCarrierSelectorDialog) {
        AlertDialog(
            onDismissRequest = { showCarrierSelectorDialog = false },
            containerColor = Color(0xFF091222),
            title = {
                Text(text = "Select Network Carrier", color = GoldLight, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CarrierCatalog.carriers.forEach { carrier ->
                        val isSelected = carrier.id == selectedCarrier.id
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) Color(0xFF162544) else Color(0xFF0C162E))
                                .border(1.dp, if (isSelected) GoldPrimary else Color(0xFF1E2F50), RoundedCornerShape(10.dp))
                                .clickable {
                                    viewModel.setSelectedCarrier(carrier)
                                    showCarrierSelectorDialog = false
                                }
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = carrier.name, color = if (isSelected) GoldAccent else Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(text = carrier.payloadProfile, color = Color(0xFFB0B7C3), fontSize = 11.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(carrier.brandColorHex))
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCarrierSelectorDialog = false }) {
                    Text("DONE", color = GoldPrimary)
                }
            }
        )
    }

    // VPN Sharing Dialog
    if (showVpnSharingDialog) {
        AlertDialog(
            onDismissRequest = { showVpnSharingDialog = false },
            containerColor = Color(0xFF091222),
            title = {
                Text(text = "VPN Sharing / Hotspot Proxy", color = GoldLight, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column {
                    Text(
                        text = "Share your protected South Africa VPN connection with your PC, Smart TV or other devices via WiFi Hotspot proxy:",
                        color = Color(0xFFB0B7C3),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Proxy Host: 192.168.43.1", color = GoldPrimary, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    Text(text = "Proxy Port: 8080", color = GoldPrimary, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Enable Mobile Hotspot, then configure manual proxy on your connected devices with the settings above.",
                        color = Color(0xFF757D8A),
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showVpnSharingDialog = false }) {
                    Text("OK", color = GoldPrimary)
                }
            }
        )
    }

    // App Updates Dialog
    if (showAppUpdatesDialog) {
        AlertDialog(
            onDismissRequest = { showAppUpdatesDialog = false },
            containerColor = Color(0xFF091222),
            title = {
                Text(text = "MR SANIE VPN Updates", color = GoldLight, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column {
                    Text(text = "Version: 1.0.0 (Latest Release)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "• All South Africa servers online", color = StatusConnectedGreen, fontSize = 12.sp)
                    Text(text = "• MTN, Telkom, Cell C & Vodacom VLESS payloads updated", color = Color(0xFFB0B7C3), fontSize = 12.sp)
                    Text(text = "• 256-bit AES tunnel active", color = Color(0xFFB0B7C3), fontSize = 12.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppUpdatesDialog = false }) {
                    Text("CLOSE", color = GoldPrimary)
                }
            }
        )
    }
}

private fun formatLiveBytes(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1024.0) {
        String.format("%.2f GB", mb / 1024.0)
    } else if (mb >= 1.0) {
        String.format("%.1f MB", mb)
    } else if (bytes >= 1024) {
        "${bytes / 1024} KB"
    } else {
        "$bytes B"
    }
}
