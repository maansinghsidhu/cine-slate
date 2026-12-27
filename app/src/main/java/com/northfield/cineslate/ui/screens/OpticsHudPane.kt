package com.northfield.cineslate.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.northfield.cineslate.domain.AnamorphicSqueeze
import com.northfield.cineslate.domain.AspectFrameGuide
import com.northfield.cineslate.domain.CameraSensorPreset
import com.northfield.cineslate.domain.DofCalculation
import com.northfield.cineslate.domain.FovCalculation
import com.northfield.cineslate.ui.canvas.OpticsFovComparatorCanvas
import com.northfield.cineslate.ui.state.OpticsUiState
import com.northfield.cineslate.ui.theme.monoMetricStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OpticsHudPane(
    opticsState: OpticsUiState,
    sensors: List<CameraSensorPreset>,
    activeSensor: CameraSensorPreset,
    fov: FovCalculation,
    dof: DofCalculation,
    isPro: Boolean,
    onUpdateOptics: (
        sensorId: String?,
        focalLengthMm: Double?,
        comparisonFocalMm: Double?,
        apertureTStop: Double?,
        subjectDistanceMeters: Double?,
        aspectGuide: AspectFrameGuide?,
        squeeze: AnamorphicSqueeze?,
    ) -> Unit,
    onAddCustomSensor: (name: String, widthMm: Double, heightMm: Double, cocMm: Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCustomSensorDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("optics_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "fov_canvas") {
            OpticsFovComparatorCanvas(
                sensor = activeSensor,
                focalLengthMm = opticsState.focalLengthMm,
                comparisonFocalMm = opticsState.comparisonFocalMm,
                aspectGuide = opticsState.aspectGuide,
                squeeze = opticsState.squeeze,
                horizontalFovDeg = fov.horizontalDeg,
            )
        }

        item(key = "telemetry_grid") {
            OpticsTelemetryCard(opticsState = opticsState, fov = fov, dof = dof)
        }

        item(key = "sensor_chips") {
            SensorChipStrip(
                sensors = sensors,
                activeSensor = activeSensor,
                isPro = isPro,
                onSelectSensor = { id -> onUpdateOptics(id, null, null, null, null, null, null) },
                onShowCustomDialog = { showCustomSensorDialog = true },
            )
        }

        item(key = "lens_controls") {
            LensControlsCard(
                opticsState = opticsState,
                isPro = isPro,
                onUpdateOptics = onUpdateOptics,
            )
        }
    }

    if (showCustomSensorDialog) {
        CustomSensorDialog(
            onDismiss = { showCustomSensorDialog = false },
            onSave = { name, w, h, coc ->
                onAddCustomSensor(name, w, h, coc)
                showCustomSensorDialog = false
            },
        )
    }
}

@Composable
private fun OpticsTelemetryCard(
    opticsState: OpticsUiState,
    fov: FovCalculation,
    dof: DofCalculation,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TelemetryStat(
                    label = "H-FoV",
                    value = String.format(Locale.US, "%.1f°", fov.horizontalDeg),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("optics_hfov_value"),
                )
                TelemetryStat(
                    label = "V-FoV",
                    value = String.format(Locale.US, "%.1f°", fov.verticalDeg),
                    modifier = Modifier.weight(1f),
                )
                TelemetryStat(
                    label = "35mm EQ",
                    value = "${fov.equivalent35mmFocalLengthMm.toInt()}mm",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("optics_eq_value"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TelemetryStat(
                    label = "FRAME @ ${String.format(Locale.US, "%.1fm", opticsState.subjectDistanceMeters)}",
                    value = String.format(Locale.US, "%.2f × %.2fm", fov.sceneWidthMeters, fov.sceneHeightMeters),
                    modifier = Modifier.weight(1f),
                )
                TelemetryStat(
                    label = "HYPERFOCAL",
                    value = String.format(Locale.US, "%.2fm", dof.hyperfocalMeters),
                    modifier = Modifier.weight(1f),
                )
                TelemetryStat(
                    label = "TOTAL DoF",
                    value = if (dof.isInfinityFar) "∞" else String.format(Locale.US, "%.2fm", dof.totalDofMeters),
                    modifier = Modifier.weight(1f),
                )
            }
            val dofLine = if (dof.isInfinityFar) {
                "Near Focus: ${String.format(Locale.US, "%.2fm", dof.nearLimitMeters)} · Far Focus: Infinity"
            } else {
                val near = String.format(Locale.US, "%.2fm", dof.nearLimitMeters)
                val far = String.format(Locale.US, "%.2fm", dof.farLimitMeters)
                "Near: $near · Far: $far (${dof.inFrontPct}% / ${dof.behindPct}%)"
            }
            Text(
                text = dofLine,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

@Composable
private fun SensorChipStrip(
    sensors: List<CameraSensorPreset>,
    activeSensor: CameraSensorPreset,
    isPro: Boolean,
    onSelectSensor: (String) -> Unit,
    onShowCustomDialog: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Camera Sensor Gate", style = MaterialTheme.typography.titleSmall)
            OutlinedButton(onClick = onShowCustomDialog) {
                Text(if (isPro) "+ Custom Sensor" else "+ Custom (Pro)")
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            sensors.forEach { preset ->
                FilterChip(
                    selected = preset.id == activeSensor.id,
                    onClick = { onSelectSensor(preset.id) },
                    label = { Text(preset.name) },
                    modifier = Modifier.testTag("sensor_chip_${preset.id}"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LensControlsCard(
    opticsState: OpticsUiState,
    isPro: Boolean,
    onUpdateOptics: (
        sensorId: String?,
        focalLengthMm: Double?,
        comparisonFocalMm: Double?,
        apertureTStop: Double?,
        subjectDistanceMeters: Double?,
        aspectGuide: AspectFrameGuide?,
        squeeze: AnamorphicSqueeze?,
    ) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Prime Focal Length: ${opticsState.focalLengthMm.toInt()} mm",
                style = MaterialTheme.typography.labelLarge,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(18, 24, 35, 50, 85, 135).forEach { mm ->
                    FilterChip(
                        selected = opticsState.focalLengthMm.toInt() == mm,
                        onClick = { onUpdateOptics(null, mm.toDouble(), null, null, null, null, null) },
                        label = { Text("${mm}mm") },
                        modifier = Modifier.testTag("lens_chip_$mm"),
                    )
                }
            }
            Slider(
                value = opticsState.focalLengthMm.toFloat(),
                onValueChange = { onUpdateOptics(null, it.toDouble(), null, null, null, null, null) },
                valueRange = 12f..200f,
                modifier = Modifier.testTag("optics_focal_slider"),
            )
            Text(
                text = "Compare Lens B: ${opticsState.comparisonFocalMm.toInt()} mm",
                style = MaterialTheme.typography.labelLarge,
            )
            Slider(
                value = opticsState.comparisonFocalMm.toFloat(),
                onValueChange = { onUpdateOptics(null, null, it.toDouble(), null, null, null, null) },
                valueRange = 14f..200f,
            )
            val tStop = String.format(Locale.US, "%.1f", opticsState.apertureTStop)
            val dist = String.format(Locale.US, "%.1fm", opticsState.subjectDistanceMeters)
            Text(
                text = "Aperture: T$tStop   ·   Subject Dist: $dist",
                style = MaterialTheme.typography.labelLarge,
            )
            Slider(
                value = opticsState.apertureTStop.toFloat(),
                onValueChange = { onUpdateOptics(null, null, null, it.toDouble(), null, null, null) },
                valueRange = 1.4f..22f,
            )
            Slider(
                value = opticsState.subjectDistanceMeters.toFloat(),
                onValueChange = { onUpdateOptics(null, null, null, null, it.toDouble(), null, null) },
                valueRange = 0.5f..25f,
            )
            LensAspectAndSqueezeSection(opticsState = opticsState, isPro = isPro, onUpdateOptics = onUpdateOptics)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LensAspectAndSqueezeSection(
    opticsState: OpticsUiState,
    isPro: Boolean,
    onUpdateOptics: (
        sensorId: String?,
        focalLengthMm: Double?,
        comparisonFocalMm: Double?,
        apertureTStop: Double?,
        subjectDistanceMeters: Double?,
        aspectGuide: AspectFrameGuide?,
        squeeze: AnamorphicSqueeze?,
    ) -> Unit,
) {
    Text("Aspect Frame Guide", style = MaterialTheme.typography.labelMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        AspectFrameGuide.entries.forEach { guide ->
            FilterChip(
                selected = opticsState.aspectGuide == guide,
                onClick = { onUpdateOptics(null, null, null, null, null, guide, null) },
                label = { Text(guide.label) },
            )
        }
    }
    Text("Anamorphic Desqueeze", style = MaterialTheme.typography.labelMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        AnamorphicSqueeze.entries.forEach { sq ->
            FilterChip(
                selected = opticsState.squeeze == sq,
                onClick = { onUpdateOptics(null, null, null, null, null, null, sq) },
                label = {
                    Text(if (sq != AnamorphicSqueeze.SPHERICAL_1X && !isPro) "${sq.label} (Pro)" else sq.label)
                },
            )
        }
    }
}

@Composable
private fun CustomSensorDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, widthMm: Double, heightMm: Double, cocMm: Double) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var wText by remember { mutableStateOf("28.0") }
    var hText by remember { mutableStateOf("18.7") }
    var cocText by remember { mutableStateOf("0.022") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom Sensor Gate") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Camera / Gate Name") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = wText,
                    onValueChange = { wText = it },
                    label = { Text("Width (mm)") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = hText,
                    onValueChange = { hText = it },
                    label = { Text("Height (mm)") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = cocText,
                    onValueChange = { cocText = it },
                    label = { Text("Circle of Confusion (mm)") },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name.ifBlank { "Custom Gate" },
                        wText.toDoubleOrNull() ?: 28.0,
                        hText.toDoubleOrNull() ?: 18.7,
                        cocText.toDoubleOrNull() ?: 0.022,
                    )
                },
            ) {
                Text("Save Sensor")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun TelemetryStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = monoMetricStyle(sizeSp = 17, bold = true),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
