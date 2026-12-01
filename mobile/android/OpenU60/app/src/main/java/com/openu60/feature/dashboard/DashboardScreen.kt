package com.openu60.feature.dashboard

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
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
import com.openu60.ui.theme.AppColorTokens
import com.openu60.ui.theme.AppTextStyles
import com.openu60.ui.theme.AppTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pixel-matched to the Figma file (https://www.figma.com/design/8Tq3dOrgvys6ItUUiXNCAt),
 * frame "02 · نمای کلی" (node 1:162, light) / "FA · نمای کلی · شب آبی" (node 1:883, dark).
 * Every spacing/radius/font-size value below is taken directly from that frame; colors come
 * from [AppTheme] (see ui/theme/Color.kt), which encodes the same two Figma variants.
 *
 * Two design elements have no equivalent in [DashboardViewModel] yet and are rendered as
 * visually-complete "coming soon" placeholders instead of being omitted:
 *  - the VPN tunnel card (no WireGuard/VPN client exists in the app)
 *  - the guest Wi-Fi line in the Wi-Fi overview card ([WifiStatus] has no guest-network fields)
 */
private val CardRadius = 20.dp

/**
 * The Figma file lays these rows out with a fixed left-to-right child order (Persian text is
 * right-aligned *within* each cell, but the cells themselves are not mirrored for RTL — there is
 * no `dir="rtl"` on these containers in the exported design). Compose's `Row` normally mirrors
 * child order under a right-to-left [LocalLayoutDirection] (the Persian locale), which would
 * swap these pairs/triples left-for-right and no longer match the design. Locking the direction
 * to LTR here reproduces the exact Figma order regardless of locale; it only affects which side
 * each child lands on, not the (separately bidi-shaped) text inside them.
 */
@Composable
private fun FigmaOrderRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    content: @Composable RowScope.() -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier,
            horizontalArrangement = horizontalArrangement,
            verticalAlignment = verticalAlignment,
            content = content,
        )
    }
}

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
    val colors = AppTheme.colors

    PullToRefreshBox(
        isRefreshing = isLoading,
        onRefresh = { viewModel.refresh() },
        modifier = Modifier
            .fillMaxSize()
            .background(colors.backgroundCanvas),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 8.dp, bottom = 24.dp),
        ) {
            if (error != null) {
                Card(
                    shape = RoundedCornerShape(CardRadius),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                ) {
                    Text(
                        error!!,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (isAirplaneMode) {
                AlertBanner(
                    icon = Icons.Default.AirplanemodeActive,
                    text = stringResource(R.string.dashboard_airplane_mode),
                    containerColor = colors.warningSurface,
                    contentColor = colors.warningHeading,
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (isMobileDataOff && !isAirplaneMode) {
                AlertBanner(
                    icon = Icons.Default.MobiledataOff,
                    text = stringResource(R.string.dashboard_mobile_data_off),
                    containerColor = colors.warningSurface,
                    contentColor = colors.warningHeading,
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (simPukRequired) {
                AlertBanner(
                    icon = Icons.Default.SimCardAlert,
                    text = stringResource(R.string.dashboard_sim_puk_required),
                    containerColor = colors.dangerSurface,
                    contentColor = colors.dangerHeading,
                )
                Spacer(modifier = Modifier.height(12.dp))
            } else if (simPinRequired) {
                AlertBanner(
                    icon = Icons.Default.SimCardAlert,
                    text = stringResource(R.string.dashboard_sim_pin_required),
                    containerColor = colors.warningSurface,
                    contentColor = colors.warningHeading,
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            DashboardHeader(colors = colors)
            Spacer(modifier = Modifier.height(32.dp))

            ConnectionHeroCard(
                colors = colors,
                networkTypeLabel = if (hasCellularSignal) operatorInfo.displayNetworkType(nrSignal.isConnected, lteSignal) else "",
                providerLabel = operatorInfo.provider,
                isConnected = isInternetUp,
                uploadBytesPerSec = speed.uploadBytesPerSec,
                downloadBytesPerSec = speed.downloadBytesPerSec,
            )
            Spacer(modifier = Modifier.height(16.dp))

            DeviceMetricsRow(
                colors = colors,
                devicesCount = connectedDevices.size,
                temperatureC = thermal.cpuTemp,
                batteryPercent = battery.capacity,
            )
            Spacer(modifier = Modifier.height(16.dp))

            TunnelSummaryCard(colors = colors)
            Spacer(modifier = Modifier.height(16.dp))

            if (wifiStatus.wifiOn) {
                WifiOverviewCard(
                    colors = colors,
                    wifiStatus = wifiStatus,
                    connectedDeviceCount = connectedDevices.size,
                    onClick = onNavigateToWifi,
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            SignalSummaryCard(
                colors = colors,
                nrSignal = nrSignal,
                lteSignal = lteSignal,
                wcdmaSignal = wcdmaSignal,
                onClick = onNavigateToSignal,
            )
            Spacer(modifier = Modifier.height(16.dp))

            SyncCaptionText(colors = colors, lastUpdatedMillis = lastUpdated)
        }
    }
}

// MARK: - Header (brand line + title + subtitle)

@Composable
private fun DashboardHeader(colors: AppColorTokens, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FigmaOrderRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("U60 / PRO", style = AppTextStyles.brandAccent, color = colors.textAccent)
            Text("FARSHAD", style = AppTextStyles.brandSecondary, color = colors.textSecondary)
        }
        Text(
            stringResource(R.string.dashboard_header_title),
            style = AppTextStyles.headerTitle,
            color = colors.textPrimary,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            stringResource(R.string.dashboard_header_subtitle),
            style = AppTextStyles.headerSubtitle,
            color = colors.textSecondary,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// MARK: - Alert banner (airplane mode / mobile data off / SIM PIN-PUK)

@Composable
private fun AlertBanner(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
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
            Text(text, style = AppTextStyles.alertBanner, color = contentColor)
        }
    }
}

// MARK: - Connection hero card (network identity, speeds, traffic history)

@Composable
private fun ConnectionHeroCard(
    colors: AppColorTokens,
    networkTypeLabel: String,
    providerLabel: String,
    isConnected: Boolean,
    uploadBytesPerSec: Double,
    downloadBytesPerSec: Double,
    modifier: Modifier = Modifier,
) {
    // Rolling window of recent download-speed samples, kept purely as UI state — the
    // ViewModel only exposes the current instantaneous speed, not a history buffer.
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
            .background(colors.surfaceHero)
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (networkTypeLabel.isNotBlank() || providerLabel.isNotBlank()) {
            FigmaOrderRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(networkTypeLabel, style = AppTextStyles.heroNetworkType, color = colors.textHeroAccent)
                Text(providerLabel, style = AppTextStyles.heroProvider, color = colors.textOnHero)
            }
        }

        Text(
            text = if (isConnected) stringResource(R.string.dashboard_status_connected) else stringResource(R.string.dashboard_status_disconnected),
            style = AppTextStyles.heroHeadline,
            color = colors.textOnAction,
            modifier = Modifier.fillMaxWidth(),
        )

        FigmaOrderRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val up = DeviceParser.speedComponents(uploadBytesPerSec)
            Column(modifier = Modifier.weight(1f)) {
                // Figma shows only "↑ 42.8" at this size — the unit ("Mbps") is a separate,
                // smaller caption below, not part of the big number.
                AnimatedNumber(
                    value = up.number,
                    decimalPlaces = up.decimalPlaces,
                    prefix = "\u2191  ",
                    style = AppTextStyles.heroUploadValue,
                    color = colors.textOnHero,
                )
                Text(
                    stringResource(R.string.dashboard_upload_label) + " \u00B7" + up.unit,
                    style = AppTextStyles.heroMetricLabel,
                    color = colors.textOnHero,
                )
            }
            val down = DeviceParser.speedComponents(downloadBytesPerSec)
            Column(modifier = Modifier.weight(1f)) {
                AnimatedNumber(
                    value = down.number,
                    decimalPlaces = down.decimalPlaces,
                    prefix = "\u2193  ",
                    style = AppTextStyles.heroDownloadValue,
                    color = colors.textOnAction,
                )
                Text(
                    stringResource(R.string.dashboard_download_label) + " \u00B7" + down.unit,
                    style = AppTextStyles.heroMetricLabel,
                    color = colors.textOnHero,
                )
            }
        }

        if (downloadSamples.isNotEmpty()) {
            TrafficHistoryChart(
                samples = downloadSamples,
                barColor = colors.chartHistory,
                highlightColor = colors.chartHighlight,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                stringResource(R.string.dashboard_traffic_history_caption),
                style = AppTextStyles.heroChartCaption,
                color = colors.chartCaption,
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
    // Time-series bars always flow oldest→newest left-to-right, like any chart axis — this is
    // not mirrored for RTL (matches both the Figma file and standard RTL chart conventions).
    FigmaOrderRow(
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
    colors: AppColorTokens,
    devicesCount: Int,
    temperatureC: Double,
    batteryPercent: Int,
    modifier: Modifier = Modifier,
) {
    FigmaOrderRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MetricCard(
            modifier = Modifier.weight(1f),
            colors = colors,
            value = localizedDigits(devicesCount.toString()),
            label = stringResource(R.string.dashboard_devices_metric_label),
        )
        MetricCard(
            modifier = Modifier.weight(1f),
            colors = colors,
            value = localizedDigits("${temperatureC.toInt()}\u00B0"),
            label = stringResource(R.string.dashboard_temperature_label),
        )
        MetricCard(
            modifier = Modifier.weight(1f),
            colors = colors,
            value = localizedDigits("$batteryPercent%"),
            label = stringResource(R.string.dashboard_battery),
        )
    }
}

@Composable
private fun MetricCard(
    colors: AppColorTokens,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(CardRadius))
            .background(colors.surfaceCard)
            .padding(14.dp),
    ) {
        Text(value, style = AppTextStyles.metricValue, color = colors.textPrimary)
        Text(label, style = AppTextStyles.metricLabel, color = colors.textSecondary)
    }
}

// MARK: - Secure connection (VPN tunnel) summary card
//
// There is no VPN-tunnel client (WireGuard/V2Ray) wired up in this app yet, so the card
// renders the full Figma layout (heading link, subtitle, description, "add config" button)
// but as a "coming soon" placeholder: the button is non-functional and shows a short message
// instead of silently doing nothing or being omitted.

@Composable
private fun TunnelSummaryCard(colors: AppColorTokens, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val comingSoonMessage = stringResource(R.string.dashboard_tunnel_coming_soon_toast)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardRadius))
            .background(colors.surfaceCard)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FigmaOrderRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                stringResource(R.string.dashboard_tunnel_management_link),
                style = AppTextStyles.tunnelManageLink,
                color = colors.textAccent,
            )
            Text(
                stringResource(R.string.dashboard_tunnel_title),
                style = AppTextStyles.tunnelTitle,
                color = colors.textPrimary,
            )
        }
        Text(
            stringResource(R.string.dashboard_tunnel_subtitle, "WireGuard"),
            style = AppTextStyles.tunnelSubtitle,
            color = colors.textPrimary,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            stringResource(R.string.dashboard_tunnel_description),
            style = AppTextStyles.tunnelDescription,
            color = colors.textSecondary,
            modifier = Modifier.fillMaxWidth(),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(CardRadius))
                .background(colors.surfaceAccent)
                .clickable {
                    Toast.makeText(context, comingSoonMessage, Toast.LENGTH_SHORT).show()
                }
                .padding(12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                stringResource(R.string.dashboard_tunnel_button, "WireGuard"),
                style = AppTextStyles.tunnelButton,
                color = colors.textAccent,
                textAlign = TextAlign.Center,
            )
        }
    }
}

// MARK: - WiFi overview card

@Composable
private fun WifiOverviewCard(
    colors: AppColorTokens,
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
            .background(colors.surfaceCard)
            .clickable(onClick = onClick)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            stringResource(R.string.dashboard_wifi_overview_title),
            style = AppTextStyles.wifiTitle,
            color = colors.textPrimary,
            modifier = Modifier.fillMaxWidth(),
        )
        if (wifiStatus.ssid2g.isNotBlank() && !wifiStatus.radio2gDisabled) {
            Text(
                "${wifiStatus.ssid2g}  \u00B7  ${stringResource(R.string.dashboard_wifi_band_24)}",
                style = AppTextStyles.wifiLine,
                color = colors.textPrimary,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (wifiStatus.ssid5g.isNotBlank() && !wifiStatus.radio5gDisabled) {
            Text(
                "${wifiStatus.ssid5g}  \u00B7  ${stringResource(R.string.dashboard_wifi_band_5)}",
                style = AppTextStyles.wifiLine,
                color = colors.textPrimary,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        // Guest Wi-Fi: WifiStatus has no guest-network fields yet, so this line is shown as a
        // "coming soon" placeholder rather than omitted — the row/layout stays exactly as in
        // the Figma design, only the value is a placeholder instead of a real SSID.
        Text(
            "${stringResource(R.string.dashboard_wifi_guest_placeholder)}  \u00B7  ${stringResource(R.string.dashboard_wifi_guest_label)}",
            style = AppTextStyles.wifiLine,
            color = colors.textSecondary,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            routingCaption,
            style = AppTextStyles.wifiCaption,
            color = colors.textSecondary,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// MARK: - Signal summary card

@Composable
private fun SignalSummaryCard(
    colors: AppColorTokens,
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
    val (surfaceColor, headingColor, textColor) = signalCardColors(colors, rsrp)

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
            style = AppTextStyles.signalHeading,
            color = headingColor,
            modifier = Modifier.fillMaxWidth(),
        )
        val detailParts = buildList {
            if (rsrp != null) add("RSRP ${formatSignedNumber(rsrp.toInt())} dBm")
            if (sinr != null) add("SINR ${formatSignedNumber(sinr.toInt())} dB")
            if (bandLabel.isNotBlank()) add(bandLabel)
        }
        if (detailParts.isNotEmpty()) {
            Text(
                detailParts.joinToString("   /   "),
                style = AppTextStyles.signalDetail,
                color = textColor,
                textAlign = TextAlign.Left,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

// MARK: - Sync caption footer

@Composable
private fun SyncCaptionText(colors: AppColorTokens, lastUpdatedMillis: Long, modifier: Modifier = Modifier) {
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
        style = AppTextStyles.footerCaption,
        color = colors.textSecondary,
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

private fun signalCardColors(colors: AppColorTokens, rsrp: Double?): Triple<Color, Color, Color> {
    if (rsrp == null) return Triple(colors.dangerSurface, colors.dangerHeading, colors.dangerText)
    return when {
        rsrp >= -100 -> Triple(colors.successSurface, colors.successHeading, colors.successText)
        rsrp >= -110 -> Triple(colors.warningSurface, colors.warningHeading, colors.warningText)
        else -> Triple(colors.dangerSurface, colors.dangerHeading, colors.dangerText)
    }
}

/** Renders a negative number with a typographic minus sign ("−"), matching the Figma text. */
private fun formatSignedNumber(value: Int): String =
    if (value < 0) "\u2212${-value}" else value.toString()

private val PersianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

/**
 * The Figma Dashboard frame renders Persian/Cairo-font metric values (device count,
 * temperature, battery) with Persian-Indic digits (۰-۹), while Inter-font technical readouts
 * (Mbps, RSRP/SINR) stay in Western digits — this mirrors that split for the current locale.
 */
private fun localizedDigits(value: String): String {
    if (Locale.getDefault().language != "fa") return value
    return value.map { ch -> if (ch.isDigit()) PersianDigits[ch - '0'] else ch }.joinToString("")
}
