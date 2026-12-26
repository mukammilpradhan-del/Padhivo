package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PermissionsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var notificationGranted by remember { mutableStateOf(false) }
    var cameraGranted by remember { mutableStateOf(false) }
    var micGranted by remember { mutableStateOf(false) }
    var showBatteryDialog by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        notificationGranted = isGranted
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        cameraGranted = isGranted
    }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        micGranted = isGranted
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080808))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Permissions & Privacy",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        item {
            Text(
                text = "To provide an elite study and focus experience, ReGain requires select system permissions and background optimizations. Follow the steps below.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFAAAAAA)
            )
        }

        // Battery / Background Optimization Guide Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = Color(0xFFFFD700))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = "App Background Usage & Battery", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                        }
                    }
                    Text(
                        text = "Ensure uninterrupted focus sessions, strict blocking, and timely reminders by allowing unrestricted background usage.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFAAAAAA)
                    )
                    Button(
                        onClick = { showBatteryDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700))
                    ) {
                        Text("View Step-by-Step Guide", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 1. Notification
        item {
            PermissionCard(
                title = "1. Notification Permission",
                description = "Send study reminders, daily learning notifications, homework reminders, exam alerts and learning progress updates.",
                isGranted = notificationGranted,
                onRequest = {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                },
                onOpenSettings = {
                    openAppSettings(context)
                }
            )
        }

        // 2. Microphone
        item {
            PermissionCard(
                title = "2. Microphone Permission",
                description = "Allow students to ask questions using voice input and use voice-based learning features.",
                isGranted = micGranted,
                onRequest = {
                    micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                onOpenSettings = {
                    openAppSettings(context)
                }
            )
        }

        // 3. Camera
        item {
            PermissionCard(
                title = "3. Camera Permission",
                description = "Allow students to scan homework, textbook pages, handwritten notes and questions.",
                isGranted = cameraGranted,
                onRequest = {
                    cameraLauncher.launch(Manifest.permission.CAMERA)
                },
                onOpenSettings = {
                    openAppSettings(context)
                }
            )
        }

        // 4. Photos and Videos
        item {
            PermissionCard(
                title = "4. Photos and Videos Permission",
                description = "Allow students to upload homework images, study materials, notes and educational videos.",
                isGranted = true,
                onRequest = {},
                onOpenSettings = {}
            )
        }

        // 5. Internet
        item {
            PermissionCard(
                title = "5. Internet Permission",
                description = "Enable AI-powered answers, online classes, educational content and cloud-based learning.",
                isGranted = true,
                onRequest = {},
                onOpenSettings = {}
            )
        }

        // 6. Vibration
        item {
            PermissionCard(
                title = "6. Vibration Permission",
                description = "Provide vibration alerts for study reminders and notifications where supported.",
                isGranted = true,
                onRequest = {},
                onOpenSettings = {}
            )
        }

        // 7. File Access
        item {
            PermissionCard(
                title = "7. File Access (PDF & Documents)",
                description = "Allow students to select and upload PDF books, notes, documents and other study materials using Android's official file picker.",
                isGranted = true,
                onRequest = {},
                onOpenSettings = {}
            )
        }
    }

    if (showBatteryDialog) {
        BatteryOptimizationDialog(onDismiss = { showBatteryDialog = false })
    }
}

@Composable
fun PermissionCard(
    title: String,
    description: String,
    isGranted: Boolean,
    onRequest: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161616))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 16.sp
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isGranted) Color(0xFF1B5E20) else Color(0xFF4A1515)
                ) {
                    Text(
                        text = if (isGranted) "Granted" else "Action Required",
                        color = if (isGranted) Color(0xFF81C784) else Color(0xFFE57373),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFAAAAAA)
            )

            if (!isGranted) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onOpenSettings) {
                        Text("Settings", color = Color(0xFFFFD700))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onRequest,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700))
                    ) {
                        Text("Grant", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

fun openAppSettings(context: android.content.Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
    }
    context.startActivity(intent)
}
