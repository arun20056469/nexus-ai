package com.nexusai.app.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nexusai.app.data.Preferences
import com.nexusai.app.data.Recommendation
import com.nexusai.app.data.RecommendationRepository
import com.nexusai.app.service.AssistantService
import com.nexusai.app.util.PermissionUtils

private enum class Screen { Dashboard, Feed }

@Composable
fun NexusRoot() {
    val context = LocalContext.current
    val prefs = remember { Preferences(context) }
    var screen by remember { mutableStateOf(Screen.Dashboard) }
    var permissionTick by remember { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) permissionTick++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { permissionTick++ }

    val hasUsage = remember(permissionTick) { PermissionUtils.hasUsageAccess(context) }
    val hasOverlay = remember(permissionTick) { PermissionUtils.hasOverlay(context) }
    val hasNotifications = remember(permissionTick) { PermissionUtils.hasNotifications(context) }

    when (screen) {
        Screen.Dashboard -> DashboardScreen(
            prefs = prefs,
            hasUsageAccess = hasUsage,
            hasOverlay = hasOverlay,
            hasNotifications = hasNotifications,
            onGrantUsage = { PermissionUtils.openUsageSettings(context) },
            onGrantOverlay = { PermissionUtils.openOverlaySettings(context) },
            onGrantNotifications = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    PermissionUtils.openAppNotificationSettings(context)
                }
            },
            onOpenBattery = { PermissionUtils.openBatterySettings(context) },
            onStartAssistant = {
                if (!PermissionUtils.hasOverlay(context)) {
                    PermissionUtils.openOverlaySettings(context)
                    Toast.makeText(
                        context,
                        "Enable 'Display over other apps' first",
                        Toast.LENGTH_LONG,
                    ).show()
                } else {
                    ContextCompat.startForegroundService(
                        context,
                        Intent(context, AssistantService::class.java),
                    )
                    Toast.makeText(context, "NEXUS assistant started", Toast.LENGTH_SHORT).show()
                }
            },
            onStopAssistant = {
                context.stopService(Intent(context, AssistantService::class.java))
                Toast.makeText(context, "NEXUS assistant stopped", Toast.LENGTH_SHORT).show()
            },
            onOpenFeed = { screen = Screen.Feed },
        )

        Screen.Feed -> FeedScreen(
            prefs = prefs,
            onBack = { screen = Screen.Dashboard },
        )
    }
}

@Composable
private fun DashboardScreen(
    prefs: Preferences,
    hasUsageAccess: Boolean,
    hasOverlay: Boolean,
    hasNotifications: Boolean,
    onGrantUsage: () -> Unit,
    onGrantOverlay: () -> Unit,
    onGrantNotifications: () -> Unit,
    onOpenBattery: () -> Unit,
    onStartAssistant: () -> Unit,
    onStopAssistant: () -> Unit,
    onOpenFeed: () -> Unit,
) {
    val context = LocalContext.current
    var selectedDomains by remember { mutableStateOf(prefs.selectedDomains) }
    var enabledPackages by remember { mutableStateOf(prefs.enabledPackages) }
    var apiUrl by remember { mutableStateOf(prefs.apiBaseUrl) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Header()

        Text(
            "Set up your intelligence layer",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        PermissionCard(
            title = "Usage access",
            description = "Detect which app is open. Metadata only, never screen content.",
            granted = hasUsageAccess,
            onGrant = onGrantUsage,
        )
        PermissionCard(
            title = "Display over other apps",
            description = "Show the floating recommendation bubble and panel.",
            granted = hasOverlay,
            onGrant = onGrantOverlay,
        )
        PermissionCard(
            title = "Notifications",
            description = "Optional alerts for new technical drops.",
            granted = hasNotifications,
            onGrant = onGrantNotifications,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onStartAssistant, modifier = Modifier.weight(1f)) {
                Text("Start assistant")
            }
            OutlinedButton(onClick = onStopAssistant, modifier = Modifier.weight(1f)) {
                Text("Stop")
            }
        }

        TextButton(onClick = onOpenBattery) {
            Text("Open battery optimization settings")
        }

        Text(
            "Technical domains",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Preferences.DOMAINS.chunked(2).forEach { rowDomains ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowDomains.forEach { domain ->
                        FilterChip(
                            selected = selectedDomains.contains(domain),
                            onClick = {
                                selectedDomains = if (selectedDomains.contains(domain)) {
                                    selectedDomains - domain
                                } else {
                                    selectedDomains + domain
                                }
                                prefs.selectedDomains = selectedDomains
                            },
                            label = { Text(domain) },
                        )
                    }
                }
            }
        }

        Text(
            "Recommend inside these apps",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Preferences.PACKAGE_LABELS.entries.toList().chunked(2).forEach { rowEntries ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowEntries.forEach { entry ->
                        FilterChip(
                            selected = enabledPackages.contains(entry.key),
                            onClick = {
                                enabledPackages = if (enabledPackages.contains(entry.key)) {
                                    enabledPackages - entry.key
                                } else {
                                    enabledPackages + entry.key
                                }
                                prefs.enabledPackages = enabledPackages
                            },
                            label = { Text(entry.value) },
                        )
                    }
                }
            }
        }

        Text(
            "Recommendation API",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        OutlinedTextField(
            value = apiUrl,
            onValueChange = { apiUrl = it },
            label = { Text("Base URL (optional)") },
            placeholder = { Text("https://your-service.onrender.com/") },
            supportingText = { Text("Leave empty to use bundled offline picks") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                prefs.apiBaseUrl = apiUrl
                Toast.makeText(context, "API URL saved", Toast.LENGTH_SHORT).show()
            }) {
                Text("Save URL")
            }
            OutlinedButton(onClick = onOpenFeed) {
                Text("Open technical feed")
            }
        }

        Text(
            "NEXUS AI never injects content into other apps' native feeds. " +
                "It runs alongside them as an independent assistant.",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun Header() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(listOf(Color(0xFF4F7CFF), Color(0xFF25D0C0))),
                RoundedCornerShape(20.dp),
            )
            .padding(20.dp),
    ) {
        Column {
            Text(
                "NEXUS AI",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Universal technical intelligence for your phone",
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    description: String,
    granted: Boolean,
    onGrant: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(
                    description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (granted) {
                Text(
                    "Granted",
                    color = Color(0xFF1B9E5A),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                )
            } else {
                Button(
                    onClick = onGrant,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text("Grant", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun FeedScreen(prefs: Preferences, onBack: () -> Unit) {
    val context = LocalContext.current
    val repository = remember { RecommendationRepository(context) }
    var feedItems by remember { mutableStateOf<List<Recommendation>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var offline by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val result = repository.fetch(
            packageName = "",
            domains = prefs.selectedDomains.toList(),
            difficulty = prefs.difficulty,
            limit = 20,
        )
        feedItems = result.items
        offline = result.offline
        loading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("Back") }
            Text(
                "Technical feed",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        }

        if (offline) {
            Text(
                "Offline mode: showing bundled picks. Set a live API URL in the dashboard.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }

        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(feedItems, key = { it.id }) { item ->
                    RecommendationCard(item) { PermissionUtils.openUrl(context, item.url) }
                }
            }
        }
    }
}

@Composable
private fun RecommendationCard(item: Recommendation, onOpen: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                "${item.domain} · ${item.difficulty}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                item.description,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onOpen,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Text("Open", fontSize = 12.sp)
                }
                Text(
                    "score ${(item.relevanceScore * 100).toInt()}%",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
