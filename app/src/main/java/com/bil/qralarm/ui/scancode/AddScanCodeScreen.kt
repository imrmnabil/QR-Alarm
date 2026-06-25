package com.bil.qralarm.ui.scancode

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bil.qralarm.scanner.CameraScanner
import com.bil.qralarm.scanner.ScannedBarcode
import com.bil.qralarm.ui.components.MiniCodeGlyph
import com.bil.qralarm.ui.components.ScannerOverlay
import com.bil.qralarm.ui.components.isQrFormat
import com.bil.qralarm.ui.permissions.CameraPermissionGate
import com.bil.qralarm.ui.theme.QRAlarmTheme

private val ScanDark = Color(0xFF15131A)

@Composable
fun AddScanCodeScreen(
    onClose: () -> Unit,
    viewModel: AddScanCodeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    AddScanCodeContent(
        state = state,
        onClose = onClose,
        onSetName = viewModel::setName,
        onSave = { viewModel.save(onClose) },
        onRescan = viewModel::rescan,
        viewfinder = {
            CameraPermissionGate(rationale = "Camera access is needed to scan a code.") {
                CameraScanner(
                    onScanned = viewModel::onScanned,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        },
    )
}

/** Stateless content. [viewfinder] hosts the live camera so previews can swap in a placeholder. */
@Composable
private fun AddScanCodeContent(
    state: AddCodeState,
    onClose: () -> Unit,
    onSetName: (String) -> Unit,
    onSave: () -> Unit,
    onRescan: () -> Unit,
    viewfinder: @Composable () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        Row(
            Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                "Scan a code",
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        val captured = state.captured
        if (captured == null) {
            ScannerStep(viewfinder = viewfinder)
        } else {
            CapturedStep(
                captured = captured,
                name = state.name,
                onSetName = onSetName,
                onSave = onSave,
                onRescan = onRescan,
            )
        }
    }
}

@Composable
private fun ScannerStep(viewfinder: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(1f))
        Text(
            "Point your camera at any QR code or barcode",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        // Framed camera viewport with brackets + animated scan line.
        Box(
            Modifier
                .padding(top = 28.dp)
                .size(280.dp)
                .clip(RoundedCornerShape(40.dp))
                .background(ScanDark),
            contentAlignment = Alignment.Center,
        ) {
            viewfinder()
            ScannerOverlay(
                bracketColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Text(
            "Hold steady — it’ll capture automatically",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 20.dp),
        )
        Spacer(Modifier.weight(1.4f))
    }
}

@Composable
private fun CapturedStep(
    captured: ScannedBarcode,
    name: String,
    onSetName: (String) -> Unit,
    onSave: () -> Unit,
    onRescan: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(1f))

        Box(
            Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            MiniCodeGlyph(
                isQr = isQrFormat(captured.format),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }

        Text(
            "Code captured",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 18.dp),
        )

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Column(
                Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    captured.rawValue,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                )
                Box(
                    Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    Text(
                        captured.format,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = onSetName,
            label = { Text("Name (e.g. Toothpaste)") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        )

        Spacer(Modifier.weight(1f))

        PillButton(
            text = "Save code",
            onClick = onSave,
            container = MaterialTheme.colorScheme.primary,
            content = MaterialTheme.colorScheme.onPrimary,
        )
        Spacer(Modifier.size(12.dp))
        PillButton(
            text = "Rescan",
            onClick = onRescan,
            container = MaterialTheme.colorScheme.surfaceContainerHigh,
            content = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.size(24.dp))
    }
}

@Composable
private fun PillButton(
    text: String,
    onClick: () -> Unit,
    container: Color,
    content: Color,
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = container,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = content,
            modifier = Modifier.padding(vertical = 16.dp),
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun AddScanCodeScannerPreview() {
    QRAlarmTheme(dynamicColor = false) {
        AddScanCodeContent(
            state = AddCodeState(),
            onClose = {},
            onSetName = {},
            onSave = {},
            onRescan = {},
            viewfinder = { Box(Modifier.fillMaxSize().background(ScanDark)) },
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun AddScanCodeCapturedPreview() {
    QRAlarmTheme(dynamicColor = false) {
        AddScanCodeContent(
            state = AddCodeState(
                captured = ScannedBarcode(rawValue = "https://example.com/toothpaste", format = "QR code"),
                name = "Toothpaste",
            ),
            onClose = {},
            onSetName = {},
            onSave = {},
            onRescan = {},
            viewfinder = {},
        )
    }
}
