package com.bil.qralarm.ui.permissions

import android.Manifest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

/**
 * Renders [content] once the camera permission is granted; otherwise shows a
 * rationale with a button to request it.
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraPermissionGate(
    rationale: String,
    content: @Composable () -> Unit,
) {
    val permission = rememberPermissionState(Manifest.permission.CAMERA)

    if (permission.status.isGranted) {
        content()
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(rationale, textAlign = TextAlign.Center)
            Button(
                onClick = { permission.launchPermissionRequest() },
                modifier = Modifier.padding(top = 16.dp),
            ) { Text("Grant camera access") }
        }
    }
}
