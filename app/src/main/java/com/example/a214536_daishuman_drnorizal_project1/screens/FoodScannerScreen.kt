
package com.example.a214536_daishuman_drnorizal_project1.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.a214536_daishuman_drnorizal_project1.camera.CameraScanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodScannerScreen(
    onBarcodeDetected: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var cameraPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            cameraPermissionGranted = isGranted
        }

    LaunchedEffect(Unit) {
        if (!cameraPermissionGranted) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Food Scanner")
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Scan Food Barcode",
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = "Place the food barcode inside the camera view.",
                modifier = Modifier.padding(vertical = 12.dp)
            )

            if (cameraPermissionGranted) {

                CameraScanner(
                    onBarcodeDetected = onBarcodeDetected,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )

            } else {

                Text("Camera permission is required to scan food.")

                Button(
                    onClick = {
                        permissionLauncher.launch(
                            Manifest.permission.CAMERA
                        )
                    },
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text("Allow Camera")
                }
            }
        }
    }
}
