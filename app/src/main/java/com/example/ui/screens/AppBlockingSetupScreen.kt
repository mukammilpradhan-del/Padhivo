package com.example.ui.screens

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

data class BlockableApp(
    val name: String,
    val packageName: String,
    val category: String,
    val iconRes: String
)

@Composable
fun AppBlockingSetupScreen(
    onBack: () -> Unit,
    onSetupComplete: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) } // 0: Permissions Setup, 1: Select Apps to Block

    // Permission states
    var usageAccessGranted by remember { mutableStateOf(false) }
    var overlayGranted by remember { mutableStateOf(false) }
    var accessibilityGranted by remember { mutableStateOf(false) }
    var notificationGranted by remember { mutableStateOf(false) }

    // App blocking list state
    val defaultApps = listOf(
        BlockableApp("Instagram", "com.instagram.android", "Social Media", "ig"),
        BlockableApp("YouTube", "com.google.android.youtube", "Entertainment", "yt"),
        BlockableApp("WhatsApp", "com.whatsapp", "Messaging", "wa"),
        BlockableApp("Facebook", "com.facebook.katana", "Social Media", "fb"),
        BlockableApp("Snapchat", "com.snapchat.android", "Social Media", "sc"),
        BlockableApp("Telegram", "org.telegram.messenger", "Messaging", "tg"),
        BlockableApp("Free Fire", "com.dts.freefireth", "Games", "ff"),
        BlockableApp("PUBG Mobile", "com.tencent.ig", "Games", "pubg"),
        BlockableApp("Netflix", "com.netflix.mediaclient", "Entertainment", "netflix"),
        BlockableApp("Twitter / X", "com.twitter.android", "Social Media", "x")
    )

    var searchQuery by remember { mutableStateOf("") }
    val blockedAppSelection = remember { mutableStateMapOf<String, Boolean>().apply { defaultApps.forEach { put(it.packageName, true) } } }

    val lifecycleOwner = LocalLifecycleOwner.current

    fun checkPermissions() {
        // 1. Usage Stats
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), context.packageName)
        } else {
            appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), context.packageName)
        }
        usageAccessGranted = mode == AppOpsManager.MODE_ALLOWED

        // 2. Overlay Permission
        overlayGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(context)
        } else {
            true
        }

        // 3. Notification Permission
        notificationGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        // 4. Accessibility (simplified check)
        accessibilityGranted = false // Standard check or user toggle
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                checkPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        checkPermissions()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        notificationGranted = isGranted
    }

    val filteredApps = defaultApps.filter { it.name.contains(searchQuery, ignoreCase = true) || it.category.contains(searchQuery, ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080808))
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            // Header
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
                        text = "App Blocking & Shield",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tab Selector
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xFF161616),
                contentColor = Color(0xFFFFD700)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("1. Permissions", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("2. Select Apps", fontWeight = FontWeight.Bold) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedTab == 0) {
                // Tab 0: Step-by-Step Permission Setup
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "To block addictive apps and enforce strict study hours, Padhivo requires the following permissions:",
                            color = Color(0xFFAAAAAA),
                            fontSize = 14.sp
                        )
                    }

                    // Step 1: Usage Access
                    item {
                        PermissionStepCard(
                            stepNumber = "Step 1",
                            title = "Usage Access Permission",
                            description = "Required to detect when you open distractor apps like Instagram or YouTube during study sessions.",
                            isGranted = usageAccessGranted,
                            onAction = {
                                try {
                                    context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                                } catch (e: Exception) {
                                    context.startActivity(Intent(Settings.ACTION_SETTINGS))
                                }
                            },
                            actionLabel = "Enable Usage Access"
                        )
                    }

                    // Step 2: Display Over Other Apps
                    item {
                        PermissionStepCard(
                            stepNumber = "Step 2",
                            title = "Display Over Other Apps",
                            description = "Required to show the strict focus blocking screen when you try to open a blocked app.",
                            isGranted = overlayGranted,
                            onAction = {
                                try {
                                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    context.startActivity(Intent(Settings.ACTION_SETTINGS))
                                }
                            },
                            actionLabel = "Enable Overlay"
                        )
                    }

                    // Step 3: Accessibility Service
                    item {
                        PermissionStepCard(
                            stepNumber = "Step 3",
                            title = "Accessibility Service (Optional Shield)",
                            description = "Ensures instant app-blocking response time. Your personal data remains strictly private on your device.",
                            isGranted = accessibilityGranted,
                            onAction = {
                                try {
                                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                                } catch (e: Exception) {
                                    context.startActivity(Intent(Settings.ACTION_SETTINGS))
                                }
                            },
                            actionLabel = "Enable Accessibility"
                        )
                    }

                    // Step 4: Notifications
                    item {
                        PermissionStepCard(
                            stepNumber = "Step 4",
                            title = "Notifications & Reminders",
                            description = "Allows Padhivo to notify you about study session progress, reminders, and daily goals.",
                            isGranted = notificationGranted,
                            onAction = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                }
                            },
                            actionLabel = "Allow Notifications"
                        )
                    }
                }
            } else {
                // Tab 1: Select Apps to Block
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search apps to block...", color = Color(0xFFAAAAAA)) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFFAAAAAA)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFFD700),
                            unfocusedBorderColor = Color(0xFF333333),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Select apps to restrict during focus",
                            color = Color(0xFFAAAAAA),
                            fontSize = 13.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { defaultApps.forEach { blockedAppSelection[it.packageName] = true } }) {
                                Text("Select All", color = Color(0xFFFFD700), fontSize = 12.sp)
                            }
                            TextButton(onClick = { defaultApps.forEach { blockedAppSelection[it.packageName] = false } }) {
                                Text("Deselect All", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredApps) { app ->
                            val isSelected = blockedAppSelection[app.packageName] == true
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { blockedAppSelection[app.packageName] = !isSelected },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFF1E1E1E) else Color(0xFF141414)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color(0xFF2C2C2C),
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = when(app.category) {
                                                        "Social Media" -> Icons.Default.Share
                                                        "Entertainment" -> Icons.Default.PlayCircle
                                                        "Messaging" -> Icons.Default.Chat
                                                        "Games" -> Icons.Default.SportsEsports
                                                        else -> Icons.Default.Apps
                                                    },
                                                    contentDescription = null,
                                                    tint = Color(0xFFFFD700),
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = app.name,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                fontSize = 16.sp
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = app.category,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFFAAAAAA)
                                            )
                                        }
                                    }

                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { blockedAppSelection[app.packageName] = it },
                                        colors = CheckboxDefaults.colors(checkedColor = Color(0xFFFFD700))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bottom Continue / Save Button
        Button(
            onClick = {
                if (selectedTab == 0) {
                    selectedTab = 1
                } else {
                    onSetupComplete()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White)
        ) {
            Text(
                text = if (selectedTab == 0) "Next: Select Apps to Block" else "Save & Start Focus Session",
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun PermissionStepCard(
    stepNumber: String,
    title: String,
    description: String,
    isGranted: Boolean,
    onAction: () -> Unit,
    actionLabel: String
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF2C2C2C)
                    ) {
                        Text(
                            text = stepNumber,
                            color = Color(0xFFFFD700),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 15.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isGranted) Color(0xFF1B5E20) else Color(0xFF4A1515)
                ) {
                    Text(
                        text = if (isGranted) "Granted ✓" else "Pending",
                        color = if (isGranted) Color(0xFF81C784) else Color(0xFFE57373),
                        fontSize = 11.sp,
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
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700))
                ) {
                    Text(
                        text = actionLabel,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
