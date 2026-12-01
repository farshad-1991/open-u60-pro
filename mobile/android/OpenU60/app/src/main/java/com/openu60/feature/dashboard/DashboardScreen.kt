package com.openu60.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.openu60.R
import com.openu60.core.components.AnimatedNumber
import com.openu60.core.model.DeviceParser
import com.openu60.core.model.LTESignal
import com.openu60.core.model.NRSignal
import com.openu60.core.model.WCDMASignal
import com.openu60.core.model.WifiStatus
import com.openu60.core.network.AuthState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// MARK: - Design tokens (local to the Dashboard redesign; mirrors the Figma design file)

private val HeroBackgroundColor = Color(0xFF132B48)
private val HeroOnColor = Color(0xFFD3DFEE)
private val HeroAccentColor = Color(0xFF7EEAD4)
private val HeroChartBarColor = Color(0xFF3A6482)
private val HeroChartHighlightColor = Color(0xFF66E3C2)
private val HeroCaptionColor = Color(0xFFB6CDE0)
private val AccentSurfaceColor = Color(0xFFE9EFFF)
private val SuccessSurfaceColor = Color(0xFFE8F3F0)
private val SuccessHeadingColor = Color(0xFF116453)
private val SuccessTextColor = Color(0xFF275C53)
private val WarningSurfaceColor = Color(0xFFFFF3E0)
private val WarningHeadingColor = Color(0xFFE65100)
private val WarningTextColor = Color(0xFF8A4B00)
private val DangerSurfaceColor = Color(0xFFFBE9E7)
private val DangerHeadingColor = Color(0xFFB3261E)
private val DangerTextColor = Color(0xFF8C1D18)
private val CardRadius = 20.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToSignal: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToWifi: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val authState by viewModel.authState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val nrSignal by viewModel.nrSignal.collectAsState()
    val lteSignal by viewModel.lteSignal.collectAsState()
    val wcdmaSignal by viewModel.wcdmaSignal.collectAsState()
    val operatorInfo by viewModel.operatorInfo.collectAsState()
    val battery by viewModel.battery.collectAsState()
    val thermal by viewModel.thermal.collectAsState()
    val speed by viewModel.speed.collectAsState()
    val wifiStatus by viewModel.wifiStatus.collectAsState()
    val connectedDevices by viewModel.connectedDevices.collectAsState()
    val isAirplaneMode by viewModel.isAirplaneMode.collectAsState()
    val isMobileDataOff by viewModel.isMobileDataOff.collectAsState()
    val simPinRequired by viewModel.simPinRequired.collectAsState()
    val simPukRequired by viewModel.simPukRequired.collectAsState()
    val lastUpdated by viewModel.lastUpdated.collectAsState()

    if (authState != AuthState.LOGGED_IN) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.Router,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(stringResource(R.string.status_not_connected), style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    stringResource(R.string.dashboard_login_prompt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onNavigateToLogin) {
                    Text(stringResource(R.string.action_login))
                }
            }
        }
        return
    }

    val hasCellularSignal = nrSignal.isConnected || lteSignal.isConnected || wcdmaSignal.isConnected
    val isInternetUp = hasCellularSignal && !isAirplaneMode && !isMobileDataOff

    PullToRefreshBox(
        isRefreshing = isLoading,
        onRefresh = { viewModel.refresh() },
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Error card
            if (error != null) {
                Card(
                    shape = RoundedCornerShape(CardRadius),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                    ),
                ) {
                    Text(
                        error!!,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }

            // Airplane mode banner
            if (isAirplaneMode) {
                AlertBanner(
                    icon = Icons.Default.AirplanemodeActive,
                    text = stringResource(R.string.dashboard_airplane_mode),
                )
            }

            // Mobile data off banner
            if (isMobileDataOff && !isAirplaneMode) {
                AlertBanner(
                    icon = Icons.Default.MobiledataOff,
                    text = stringResource(R.string.dashboard_mobile_data_off),
                )
            }

            // SIM PIN/PUK required banner
            if (simPukRequired) {
                AlertBanner(
                    icon = Icons.Default.SimCardAlert,
                    text = stringResource(R.string.dashboard_sim_puk_required),
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.error,
                )
            } else if (simPinRequired) {
                AlertBanner(
                    icon = Icons.Default.SimCardAlert,
                    text = stringResource(R.string.dashboard_sim_pin_required),
                )
            }

            DashboardHeader()

            ConnectionHeroCard(
                networkTypeLabel = if (hasCellularSignal) operatorInfo.displayNetworkType(nrSignal.isConnected, lteSignal) else "",
                providerLabel = operatorInfo.provider,
                isConnected = isInternetUp,
                uploadBytesPerSec = speed.uploadBytesPerSec,
                downloadBytesPerSec = speed.downloadBytesPerSec,
            )

            DeviceMetricsRow(
                devicesCount = connectedDevices.size,
                temperatureC = thermal.cpuTemp,
                batteryPercent = battery.capacity,
            )

            TunnelSummaryCard()

            if (wifiStatus.wifiOn) {
                WifiOverviewCard(
                    wifiStatus = wifiStatus,
                    connectedDeviceCount = connectedDevices.size,
                    onClick = onNavigateToWifi,
                )
            }

            SignalSummaryCard(
                nrSignal = nrSignal,
                lteSignal = lteSignal,
                wcdmaSignal = wcdmaSignal,
                onClick = onNavigateToSignal,
            )

            SyncCaptionText(lastUpdatedMillis = lastUpdated)
        }
    }
}

// MARK: - Header

@Composable
private fun DashboardHeader(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            stringResource(R.string.dashboard_header_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            stringResource(R.string.dashboard_header_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// MARK: - Alert banner (airplane mode / mobile data off / SIM PIN-PUK)

@Composable
private fun AlertBanner(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = WarningSurfaceColor,
    contentColor: Color = WarningHeadingColor,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(CardRadius),
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = contentColor)
            Spacer(modifier = Modifier.width(12.dp))
            Text(text, color = contentColor)
        }
    }
}

// MARK: - Connection hero card (network identity, speeds, traffic history)

@Composable
private fun ConnectionHeroCard(
    networkTypeLabel: String,
    providerLabel: String,
    isConnected: Boolean,
    uploadBytesPerSec: Double,
    downloadBytesPerSec: Double,
    modifier: Modifier = Modifier,
) {
    // Rolling window of recent download-speed samples, kept purely as UI state
    // (the ViewModel only exposes the current instantaneous speed).
    val downloadSamples = remember { mutableStateListOf<Float>() }
    LaunchedEffect(downloadBytesPerSec) {
        downloadSamples.add(downloadBytesPerSec.toFloat())
        while (downloadSamples.size > 20) {
            downloadSamples.removeAt(0)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardRadius))
            .background(HeroBackgroundColor)
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (networkTypeLabel.isNotBlank() || providerLabel.isNotBlank()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    networkTypeLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = HeroAccentColor,
                )
                Text(
                    providerLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = HeroOnColor,
                )
            }
        }

        Text(
            text = if (isConnected) stringResource(R.string.dashboard_status_connected) else stringResource(R.string.dashboard_status_disconnected),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val up = DeviceParser.speedComponents(uploadBytesPerSec)
            Column(modifier = Modifier.weight(1f)) {
                AnimatedNumber(
                    value = up.number,
                    decimalPlaces = up.decimalPlaces,
                    prefix = "\u2191 ",
                    suffix = up.unit,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = HeroOnColor,
                )
                Text(
                    stringResource(R.string.dashboard_upload_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = HeroOnColor,
                )
            }
            val down = DeviceParser.speedComponents(downloadBytesPerSec)
            Column(modifier = Modifier.weight(1f)) {
                AnimatedNumber(
                    value = down.number,
                    decimalPlaces = down.decimalPlaces,
                    prefix = "\u2193 ",
                    suffix = down.unit,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
                Text(
                    stringResource(R.string.dashboard_download_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = HeroOnColor,
                )
            }
        }

        if (downloadSamples.isNotEmpty()) {
            TrafficHistoryChart(
                samples = downloadSamples,
                barColor = HeroChartBarColor,
                highlightColor = HeroChartHighlightColor,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                stringResource(R.string.dashboard_traffic_history_caption),
                style = MaterialTheme.typography.labelSmall,
                color = HeroCaptionColor,
            )
        }
    }
}

@Composable
private fun TrafficHistoryChart(
    samples: List<Float>,
    barColor: Color,
    highlightColor: Color,
    modifier: Modifier = Modifier,
    highlightCount: Int = 5,
) {
    val maxValue = (samples.maxOrNull() ?: 0f).coerceAtLeast(1f)
    Row(
        modifier = modifier.height(60.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        samples.forEachIndexed { index, sample ->
            val fraction = (sample / maxValue).coerceIn(0.05f, 1f)
            val isRecent = index >= samples.size - highlightCount
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(fraction)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (isRecent) highlightColor else barColor),
            )
        }
    }
}

// MARK: - Device metrics row (devices / temperature / battery)

@Composable
private fun DeviceMetricsRow(
    devicesCount: Int,
    temperatureC: Double,
    batteryPercent: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MetricCard(
            modifier = Modifier.weight(1f),
            value = devicesCount.toString(),
            label = stringResource(R.string.dashboard_devices_metric_label),
        )
        MetricCard(
            modifier = Modifier.weight(1f),
            value = "${temperatureC.toInt()}\u00B0",
            label = stringResource(R.string.dashboard_temperature_label),
        )
        MetricCard(
            modifier = Modifier.weight(1f),
            value = "$batteryPercent%",
            label = stringResource(R.string.dashboard_battery),
            valueColor = batteryColor(batteryPercent),
        )
    }
}

@Composable
private fun MetricCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueColor: Color = Color.Unspecified,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(CardRadius))
            .background(MaterialTheme.colorScheme.surface)
            .padding(14.dp),
    ) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (valueColor != Color.Unspecified) valueColor else MaterialTheme.colorScheme.onSurface,
        )
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// MARK: - Secure connection (VPN tunnel) summary card
//
// There is no VPN-tunnel client (WireGuard/V2Ray) wired up in this app yet, so this
// card intentionally stays informational ("coming soon") instead of faking a status.

@Composable
private fun TunnelSummaryCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardRadius))
            .background(MaterialTheme.colorScheme.surface)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.dashboard_tunnel_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(AccentSurfaceColor)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    stringResource(R.string.dashboard_tunnel_badge),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Text(
            stringResource(R.string.dashboard_tunnel_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// MARK: - WiFi overview card

@Composable
private fun WifiOverviewCard(
    wifiStatus: WifiStatus,
    connectedDeviceCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val routingCaption = stringResource(
        R.string.dashboard_wifi_routing_caption,
        stringResource(R.string.dashboard_route_direct),
        connectedDeviceCount,
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardRadius))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            stringResource(R.string.dashboard_wifi_overview_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        if (wifiStatus.ssid2g.isNotBlank() && !wifiStatus.radio2gDisabled) {
            Text(
                "${wifiStatus.ssid2g}  \u00B7  ${stringResource(R.string.dashboard_wifi_band_24)}",
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        if (wifiStatus.ssid5g.isNotBlank() && !wifiStatus.radio5gDisabled) {
            Text(
                "${wifiStatus.ssid5g}  \u00B7  ${stringResource(R.string.dashboard_wifi_band_5)}",
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Text(
            routingCaption,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// MARK: - Signal summary card

@Composable
private fun SignalSummaryCard(
    nrSignal: NRSignal,
    lteSignal: LTESignal,
    wcdmaSignal: WCDMASignal,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rsrp = nrSignal.rsrp ?: lteSignal.rsrp ?: wcdmaSignal.rscp
    val sinr = nrSignal.sinr ?: lteSignal.sinr
    val bandLabel = when {
        nrSignal.isConnected -> "n${nrSignal.band}"
        lteSignal.isConnected -> "B${lteSignal.band}"
        wcdmaSignal.isConnected -> "WCDMA"
        else -> ""
    }
    val (surfaceColor, headingColor, textColor) = signalCardColors(rsrp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardRadius))
            .background(surfaceColor)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            stringResource(signalHeadingRes(rsrp)),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = headingColor,
        )
        val detailParts = buildList {
            if (rsrp != null) add("RSRP ${rsrp.toInt()} dBm")
            if (sinr != null) add("SINR ${sinr.toInt()} dB")
            if (bandLabel.isNotBlank()) add(bandLabel)
        }
        if (detailParts.isNotEmpty()) {
            Text(
                detailParts.joinToString("   /   "),
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
            )
        }
    }
}

// MARK: - Sync caption footer

@Composable
private fun SyncCaptionText(lastUpdatedMillis: Long, modifier: Modifier = Modifier) {
    val text = if (lastUpdatedMillis <= 0L) {
        stringResource(R.string.dashboard_sync_pending)
    } else {
        val formatted = remember(lastUpdatedMillis) {
            SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(lastUpdatedMillis))
        }
        stringResource(R.string.dashboard_sync_caption, formatted)
    }
    Text(
        text,
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

// MARK: - Shared helpers

private fun signalHeadingRes(rsrp: Double?): Int {
    if (rsrp == null) return R.string.dashboard_signal_heading_none
    return when {
        rsrp >= -80 -> R.string.dashboard_signal_heading_excellent
        rsrp >= -100 -> R.string.dashboard_signal_heading_good
        rsrp >= -110 -> R.string.dashboard_signal_heading_fair
        else -> R.string.dashboard_signal_heading_poor
    }
}

private fun signalCardColors(rsrp: Double?): Triple<Color, Color, Color> {
    if (rsrp == null) return Triple(DangerSurfaceColor, DangerHeadingColor, DangerTextColor)
    return when {
        rsrp >= -100 -> Triple(SuccessSurfaceColor, SuccessHeadingColor, SuccessTextColor)
        rsrp >= -110 -> Triple(WarningSurfaceColor, WarningHeadingColor, WarningTextColor)
        else -> Triple(DangerSurfaceColor, DangerHeadingColor, DangerTextColor)
    }
}

private fun batteryColor(capacity: Int): Color {
    return when {
        capacity > 50 -> Color(0xFF4CAF50)
        capacity > 20 -> Color(0xFFFF9800)
        else -> Color(0xFFF44336)
    }
}
