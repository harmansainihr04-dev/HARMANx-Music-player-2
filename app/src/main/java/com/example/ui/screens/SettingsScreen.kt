package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import kotlin.math.roundToInt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberElectricPurple
import com.example.ui.theme.CyberNeonCyan
import com.example.ui.theme.CyberSurfaceDark
import com.example.ui.theme.CyberSurfaceVariant
import com.example.ui.theme.CyberTextMuted
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import androidx.compose.foundation.border
import com.example.BuildConfig
import com.example.ui.theme.FlacBadgeGreen

@Composable
fun SettingsScreen(
    isGaplessEnabled: Boolean,
    crossfadeDurationSec: Int = 5,
    isRandomMixEnabled: Boolean = false,
    randomMixMinPct: Int = 25,
    randomMixMaxPct: Int = 85,
    onToggleGapless: () -> Unit,
    onCrossfadeDurationChange: (Int) -> Unit = {},
    onToggleRandomMix: () -> Unit = {},
    onRandomMixRangeChange: (Int, Int) -> Unit = { _, _ -> },
    onResetRandomMixRanges: () -> Unit = {},
    sleepTimerRemainingSec: Int? = null,
    onSetSleepTimer: (Int) -> Unit = {},
    cacheSizeBytes: Long = 0L,
    onClearCache: () -> Unit = {},
    onScanStorageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Screen Header
        Column {
            Text(
                text = "AUDIO SETTINGS",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    color = CyberNeonCyan,
                    letterSpacing = 2.sp
                )
            )
            Text(
                text = "Device Configuration & Audio DSP Routing",
                style = MaterialTheme.typography.labelSmall.copy(color = CyberTextSecondary)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Gapless Playback & Crossfade Card (Apple Music Style)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberSurfaceDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = CyberElectricPurple,
                            modifier = Modifier.size(28.dp)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Gapless Playback",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                            )
                            Text(
                                text = "Smooth crossfade & zero-gap track transitions",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = CyberTextSecondary,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }

                    Switch(
                        checked = isGaplessEnabled,
                        onCheckedChange = { onToggleGapless() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberElectricPurple,
                            checkedTrackColor = CyberSurfaceVariant
                        ),
                        modifier = Modifier.testTag("gapless_setting_switch")
                    )
                }

                AnimatedVisibility(visible = isGaplessEnabled) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Crossfade Duration",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = CyberTextPrimary
                                )
                            )
                            Text(
                                text = if (crossfadeDurationSec == 0) "0s (Pure Gapless)" else "${crossfadeDurationSec}s",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = CyberNeonCyan
                                )
                            )
                        }

                        Slider(
                            value = crossfadeDurationSec.toFloat(),
                            onValueChange = { onCrossfadeDurationChange(kotlin.math.round(it).toInt()) },
                            valueRange = 0f..12f,
                            steps = 11,
                            colors = SliderDefaults.colors(
                                thumbColor = CyberElectricPurple,
                                activeTrackColor = CyberElectricPurple,
                                inactiveTrackColor = CyberSurfaceVariant,
                                activeTickColor = CyberNeonCyan,
                                inactiveTickColor = CyberTextMuted
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("crossfade_duration_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "0s",
                                style = MaterialTheme.typography.labelSmall.copy(color = CyberTextMuted)
                            )
                            Text(
                                text = "Default: 5s end / 4s skip",
                                style = MaterialTheme.typography.labelSmall.copy(color = CyberTextSecondary)
                            )
                            Text(
                                text = "12s",
                                style = MaterialTheme.typography.labelSmall.copy(color = CyberTextMuted)
                            )
                        }
                    }
                }
            }
        }



        Spacer(modifier = Modifier.height(16.dp))

        // Random Mix Card (Single 0%–100% range slider for local tracks > 60s)
        var mixRangeSlider by remember(randomMixMinPct, randomMixMaxPct) {
            mutableStateOf(randomMixMinPct.toFloat()..randomMixMaxPct.toFloat())
        }
        val liveMin = mixRangeSlider.start.roundToInt()
        val liveMax = mixRangeSlider.endInclusive.roundToInt()
        val isCustomRange = liveMin != 25 || liveMax != 85

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberSurfaceDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shuffle,
                            contentDescription = null,
                            tint = if (isRandomMixEnabled) CyberNeonCyan else CyberElectricPurple,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Random Mix",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                            )
                            Text(
                                text = "Mix range: $liveMin% – $liveMax% (local songs > 60s)",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = CyberTextSecondary,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }

                    Switch(
                        checked = isRandomMixEnabled,
                        onCheckedChange = { onToggleRandomMix() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberNeonCyan,
                            checkedTrackColor = CyberSurfaceVariant
                        ),
                        modifier = Modifier.testTag("random_mix_setting_switch")
                    )
                }

                AnimatedVisibility(visible = isRandomMixEnabled) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Mix Window (0% – 100%)",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = CyberTextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CyberNeonCyan.copy(alpha = 0.16f))
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "$liveMin% – $liveMax%",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = CyberNeonCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        RangeSlider(
                            value = mixRangeSlider,
                            onValueChange = { updated ->
                                val minV = updated.start.roundToInt().coerceIn(0, 95)
                                val maxV = updated.endInclusive.roundToInt().coerceIn((minV + 5).coerceAtMost(100), 100)
                                mixRangeSlider = minV.toFloat()..maxV.toFloat()
                            },
                            onValueChangeFinished = {
                                onRandomMixRangeChange(
                                    mixRangeSlider.start.roundToInt(),
                                    mixRangeSlider.endInclusive.roundToInt()
                                )
                            },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = CyberNeonCyan,
                                activeTrackColor = CyberNeonCyan,
                                inactiveTrackColor = CyberSurfaceVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("random_mix_range_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "0%",
                                style = MaterialTheme.typography.labelSmall.copy(color = CyberTextMuted)
                            )
                            Text(
                                text = "50%",
                                style = MaterialTheme.typography.labelSmall.copy(color = CyberTextMuted)
                            )
                            Text(
                                text = "100%",
                                style = MaterialTheme.typography.labelSmall.copy(color = CyberTextMuted)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Saved automatically • Drag thumbs to adjust",
                                style = MaterialTheme.typography.labelSmall.copy(color = CyberTextMuted),
                                modifier = Modifier.weight(1f)
                            )
                            if (isCustomRange) {
                                TextButton(
                                    onClick = {
                                        mixRangeSlider = 25f..85f
                                        onResetRandomMixRanges()
                                    },
                                    modifier = Modifier.testTag("random_mix_reset_ranges_btn")
                                ) {
                                    Text(
                                        text = "Reset",
                                        color = CyberNeonCyan,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Sleep Timer Card (Smooth Volume Fade-Out)
        val contextForTimer = LocalContext.current
        val keyboardController = LocalSoftwareKeyboardController.current
        val focusManager = LocalFocusManager.current
        var customMinutesText by remember { mutableStateOf("") }
        var selectedPresetMinutes by remember(sleepTimerRemainingSec == null) {
            mutableStateOf<Int?>(null)
        }

        val applyCustomTimer: () -> Unit = {
            val mins = customMinutesText.trim().toIntOrNull()
            if (mins != null && mins > 0) {
                val clamped = mins.coerceAtMost(999)
                selectedPresetMinutes = null
                onSetSleepTimer(clamped)
                customMinutesText = clamped.toString()
                keyboardController?.hide()
                focusManager.clearFocus()
                Toast.makeText(contextForTimer, "Sleep timer set for $clamped min", Toast.LENGTH_SHORT).show()
            } else if (mins == 0) {
                selectedPresetMinutes = null
                onSetSleepTimer(0)
                customMinutesText = ""
                keyboardController?.hide()
                focusManager.clearFocus()
                Toast.makeText(contextForTimer, "Sleep timer turned off", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(contextForTimer, "Enter valid minutes (1-999)", Toast.LENGTH_SHORT).show()
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberSurfaceDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bedtime,
                            contentDescription = null,
                            tint = CyberNeonCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Sleep Timer",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                            )
                            Text(
                                text = if (sleepTimerRemainingSec != null) {
                                    val mins = sleepTimerRemainingSec / 60
                                    val secs = sleepTimerRemainingSec % 60
                                    "Fading out & pausing in ${mins}m ${secs.toString().padStart(2, '0')}s"
                                } else {
                                    "Auto fade-out & pause music after set time"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (sleepTimerRemainingSec != null) CyberNeonCyan else CyberTextSecondary,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }

                    // Manual Minutes Input Box (Top-Right)
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CyberSurfaceVariant)
                            .border(
                                1.dp,
                                if (customMinutesText.isNotEmpty()) CyberNeonCyan.copy(alpha = 0.65f)
                                else CyberTextMuted.copy(alpha = 0.3f),
                                RoundedCornerShape(10.dp)
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .fillMaxHeight()
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (customMinutesText.isEmpty()) {
                                Text(
                                    text = "min",
                                    color = CyberTextMuted,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            BasicTextField(
                                value = customMinutesText,
                                onValueChange = { input ->
                                    val digits = input.filter { it.isDigit() }.take(3)
                                    customMinutesText = digits
                                },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = CyberNeonCyan,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                ),
                                cursorBrush = SolidColor(CyberNeonCyan),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { applyCustomTimer() }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sleep_timer_manual_input")
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(22.dp)
                                .background(CyberTextMuted.copy(alpha = 0.25f))
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .clickable { applyCustomTimer() }
                                .padding(horizontal = 12.dp)
                                .testTag("sleep_timer_manual_set_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Set",
                                color = CyberNeonCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val timerOptions = listOf(0 to "Off", 15 to "15m", 30 to "30m", 45 to "45m", 60 to "60m")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    timerOptions.forEach { (minutes, label) ->
                        val isSelected = if (minutes == 0) {
                            sleepTimerRemainingSec == null
                        } else {
                            sleepTimerRemainingSec != null && (
                                selectedPresetMinutes == minutes ||
                                    (selectedPresetMinutes == null && customMinutesText.isEmpty() && ((sleepTimerRemainingSec + 59) / 60) in (minutes - 14)..minutes)
                            )
                        }
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (minutes == 0) {
                                    selectedPresetMinutes = null
                                    customMinutesText = ""
                                } else {
                                    selectedPresetMinutes = minutes
                                    customMinutesText = ""
                                }
                                onSetSleepTimer(minutes)
                            },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberNeonCyan.copy(alpha = 0.2f),
                                selectedLabelColor = CyberNeonCyan,
                                containerColor = CyberSurfaceVariant,
                                labelColor = CyberTextSecondary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Online Data Saver & Preload Cache Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberSurfaceDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CleaningServices,
                            contentDescription = null,
                            tint = CyberElectricPurple,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Preload & Artwork Cache",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                            )
                            val sizeLabel = if (cacheSizeBytes < 1024L * 1024L) {
                                "${(cacheSizeBytes / 1024L).coerceAtLeast(0L)} KB"
                            } else {
                                String.format("%.1f MB", cacheSizeBytes / (1024.0 * 1024.0))
                            }
                            Text(
                                text = "Low-data 100p art + next-song preload • Used: $sizeLabel",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = CyberTextSecondary,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onClearCache,
                        modifier = Modifier.testTag("clear_cache_button")
                    ) {
                        Text("Clear", color = CyberNeonCyan, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Android Auto Support Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberSurfaceDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = CyberNeonCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ANDROID AUTO & VEHICLE READY",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = CyberNeonCyan,
                            letterSpacing = 1.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Fully enabled for Android Auto car displays, steering wheel controls, and Google Assistant voice commands while driving.",
                    style = MaterialTheme.typography.bodySmall.copy(color = CyberTextSecondary)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "How to enable this app in Android Auto:",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = CyberTextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                val autoSteps = listOf(
                    "Open the Settings app on your phone.",
                    "Go to Connected devices or search for Android Auto.",
                    "Scroll down to the bottom of the Android Auto settings page to find the Version section.",
                    "Tap on the Version number 10 times until a message pops up confirming that developer settings are enabled.",
                    "Tap the three-dot menu in the top-right corner of the screen and select Developer settings.",
                    "Scroll down and check the box next to Unknown sources.",
                    "Close developer mode (optional).",
                    "Reconnect it to your car."
                )

                autoSteps.forEachIndexed { index, step ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "${index + 1}.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = CyberNeonCyan
                            ),
                            modifier = Modifier.width(20.dp)
                        )
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodySmall.copy(color = CyberTextSecondary),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Device Storage Scanner Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberSurfaceDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AudioFile,
                        contentDescription = null,
                        tint = Color(0xFF4ADE80),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "STORAGE SCANNER",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4ADE80),
                            letterSpacing = 1.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Scan your internal and external storage to find and import music and audio tracks.",
                    style = MaterialTheme.typography.bodySmall.copy(color = CyberTextSecondary)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onScanStorageClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF22C55E).copy(alpha = 0.15f),
                        contentColor = Color(0xFF4ADE80)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF22C55E).copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_rescan_btn")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color(0xFF4ADE80))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Rescan Device Storage", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Background Playback & Battery Optimization Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberSurfaceDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.BatteryChargingFull,
                        contentDescription = null,
                        tint = CyberNeonCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "BACKGROUND PLAYBACK PROTECTION",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = CyberNeonCyan,
                            letterSpacing = 1.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Spacer(modifier = Modifier.height(14.dp))

                val context = LocalContext.current
                Button(
                    onClick = {
                        try {
                            val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            try {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) {}
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberNeonCyan.copy(alpha = 0.15f),
                        contentColor = CyberNeonCyan
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CyberNeonCyan.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_battery_opt_btn")
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(18.dp), tint = CyberNeonCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Battery Optimization Settings", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Info & Creator Card
        val infoContext = LocalContext.current
        Surface(
            onClick = {
                try {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://www.instagram.com/harm4n_saini")
                    )
                    infoContext.startActivity(intent)
                } catch (_: Exception) {
                    Toast.makeText(
                        infoContext,
                        "Instagram: @harm4n_saini",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(
                    1.dp,
                    CyberNeonCyan.copy(alpha = 0.2f),
                    RoundedCornerShape(16.dp)
                )
                .testTag("settings_creator_instagram_card"),
            color = CyberSurfaceDark,
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = CyberTextMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "HARMANX Music Player • v${BuildConfig.VERSION_NAME} • Hi-Res & Online Engine",
                        style = MaterialTheme.typography.labelSmall.copy(color = CyberTextMuted)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    color = CyberTextSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                            ) {
                                append("Created by ")
                            }
                            withStyle(
                                SpanStyle(
                                    color = CyberNeonCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                append("@harm4n_saini")
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = "Open Instagram @harm4n_saini",
                    tint = CyberNeonCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

