package com.example.leefapp2.ui.screens

import android.Manifest
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.leefapp2.ui.navigation.NavigationRoutes
import com.example.leefapp2.viewmodel.LeafViewModel
import com.example.leefapp2.viewmodel.LeafUiState
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.shouldShowRationale
import org.koin.core.context.GlobalContext
import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts


@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val contentResolver = context.contentResolver
    val viewModel: LeafViewModel = remember { GlobalContext.get().get<LeafViewModel>() }
    val uiState by viewModel.uiState.collectAsState()

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val inputStream = contentResolver.openInputStream(it)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            if (bitmap != null) {
                viewModel.classifyLeaf(bitmap) {
                    navController.navigate(NavigationRoutes.RESULTS)
                }
            }
        }
    }

    val permissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.CAMERA,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_IMAGES
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }
        )
    )

    var showPermissionRationale by remember { mutableStateOf(false) }
    var permissionToRequest by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Leaf Identification",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Button(
            onClick = {
                when {
                    permissionsState.allPermissionsGranted -> {
                        navController.navigate(NavigationRoutes.CAMERA)
                    }
                    permissionsState.permissions[0].status.shouldShowRationale -> {
                        showPermissionRationale = true
                        permissionToRequest = Manifest.permission.CAMERA
                    }
                    else -> {
                        permissionsState.launchMultiplePermissionRequest()
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Camera,
                contentDescription = "Camera",
                modifier = Modifier.padding(end = 8.dp)
            )
            Text("Take Photo")
        }

        Button(
            onClick = {
                when {
                    permissionsState.allPermissionsGranted -> {
                        // Launch image picker
                        galleryLauncher.launch("image/*")
                    }
                    permissionsState.permissions[1].status.shouldShowRationale -> {
                        showPermissionRationale = true
                        permissionToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Manifest.permission.READ_MEDIA_IMAGES
                        } else {
                            Manifest.permission.READ_EXTERNAL_STORAGE
                        }
                    }
                    else -> {
                        permissionsState.launchMultiplePermissionRequest()
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Image,
                contentDescription = "Gallery",
                modifier = Modifier.padding(end = 8.dp)
            )
            Text("Select from Gallery")
        }
    }

    if (showPermissionRationale) {
        AlertDialog(
            onDismissRequest = { showPermissionRationale = false },
            title = { Text("Permission Required") },
            text = {
                Text(
                    when (permissionToRequest) {
                        Manifest.permission.CAMERA -> "Camera permission is required to take photos of leaves."
                        Manifest.permission.READ_MEDIA_IMAGES -> "Storage permission is required to select leaf images from your gallery."
                        Manifest.permission.READ_EXTERNAL_STORAGE -> "Storage permission is required to select leaf images from your gallery."
                        else -> "This permission is required for the app to function properly."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionRationale = false
                        permissionsState.launchMultiplePermissionRequest()
                    }
                ) {
                    Text("Grant Permission")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showPermissionRationale = false }
                ) {
                    Text("Not Now")
                }
            }
        )
    }
} 