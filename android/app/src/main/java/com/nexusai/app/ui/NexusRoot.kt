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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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

@Composable
fun NexusRoot() {
    val context = LocalContext.current
    val prefs = remember { Preferences(context) }
    val repository = remember { RecommendationRepository(context) }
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

    var selectedDomains by remember { mutableStateOf(prefs.selectedDomains) }
    var enabledPackages by remember { mutableStateOf(prefs.enabledPackages) }
    var difficulty by remember { mutableStateOf(prefs.difficulty) }
    var apiUrl by remember { mutableStateOf(prefs.apiBaseUrl) }
    var feedItems by remember { mutableStateOf<List<Recommendation>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var offline by remember { mutableStateOf(false) }
    var refreshKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedDomains, difficulty, refreshKey) {
        loading = true
        val result = repository.fetch(
            packageName = "",
            domains = selectedDomains.toList(),
            difficulty = difficulty,
            limit = 30,
        )
        feedItems = result.items
        offline = result.offline
        loading = false
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Header() }

        item {
            Text(
                "Technical picks for you",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "Free, open-source recommendations across AI, software, semiconductors, cybersecurity and more.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (!PermissionUtils.hasOverlay(context)) {
                            PermissionUtils.openOverlaySettings(context)
                            Toast.makeText(context, "Enable 'Display over other apps' first", Toast.LENGTH_LONG).show()
                        } else {
                            ContextCompat.startForegroundService(context, Intent(context, AssistantService::class.java))
                            Toast.makeText(context, "NEXUS assistant started", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) { Text("Start assistant") }
                OutlinedButton(
                    onClick = {
                        context.stopService(Intent(context, AssistantService::class.java))
                        Toast.makeText(context, "NEXUS assistant stopped", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f),
                ) { Text("Stop") }
            }
        }

        if (!hasUsage || !hasOverlay) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Setup needed for Instagram/YouTube suggestions", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(
                            "To show technical suggestions while you use Instagram, YouTube, Chrome, etc., grant these permissions:",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (!hasUsage) {
                            PermissionRow("Usage access (detect which app is open)", onGrant = { PermissionUtils.openUsageSettings(context) })
                        }
                        if (!hasOverlay) {
                            PermissionRow("Display over other apps (floating bubble)", onGrant = { PermissionUtils.openOverlaySettings(context) })
                        }
                        if (!hasNotifications && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            PermissionRow("Notifications (optional)", onGrant = { notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) })
                        }
                        TextButton(onClick = { PermissionUtils.openBatterySettings(context) }) {
                            Text("Open battery settings (recommended on Samsung)")
                        }
                    }
                }
            }
        }

        item {
            Text("Difficulty", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val options = listOf("mixed" to "All", "beginner" to "Beginner", "intermediate" to "Intermediate", "advanced" to "Advanced")
                items(options) { (value, label) ->
                    FilterChip(
                        selected = difficulty == value,
                        onClick = {
                            difficulty = value
                            prefs.difficulty = value
                        },
                        label = { Text(label) },
                    )
                }
            }
        }

        item {
            Text("Domains", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Preferences.DOMAINS) { domain ->
                    FilterChip(
                        selected = selectedDomains.contains(domain),
                        onClick = {
                            selectedDomains = if (selectedDomains.contains(domain)) selectedDomains - domain else selectedDomains + domain
                            prefs.selectedDomains = selectedDomains
                        },
                        label = { Text(domain) },
                    )
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (offline) "Showing offline picks (free, no account needed)" else "Live picks from your API",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { refreshKey++ }) { Text("Refresh") }
            }
        }

        item {
            val saved = prefs.savedLinks.toList().sortedDescending()
            if (saved.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("Saved / Shared to NEXUS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                saved.take(8).forEach { entry ->
                    val parts = entry.split("|||", limit = 2)
                    val title = parts.getOrNull(0).orEmpty()
                    val link = parts.getOrNull(1).orEmpty()
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 2)
                                Text(link, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                            TextButton(onClick = { PermissionUtils.openUrl(context, link) }) { Text("Open") }
                            TextButton(onClick = { prefs.removeSavedLink(entry); refreshKey++ }) { Text("X") }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                HorizontalDivider()
            }
        }

        if (loading) {
            item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        } else {
            if (feedItems.isEmpty()) {
                item {
                    Text("No picks for this filter. Try All difficulty or more domains.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(feedItems, key = { it.id }) { item ->
                RecommendationCard(
                    item = item,
                    reason = if (offline) "Free offline pick" else "Matched to your selected domains",
                    onOpen = { PermissionUtils.openUrl(context, item.url) },
                    onSave = {
                        prefs.saveLink(item.title, item.url)
                        refreshKey++
                    },
                    onHide = {
                        prefs.dismiss(item.id)
                        feedItems = feedItems.filterNot { it.id == item.id }
                    },
                )
            }
            item {
                TextButton(onClick = { prefs.resetDismissed(); refreshKey++ }) { Text("Reset hidden picks") }
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
            Text("Apps to assist (for floating suggestions)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Preferences.PACKAGE_LABELS.entries.toList()) { entry ->
                    FilterChip(
                        selected = enabledPackages.contains(entry.key),
                        onClick = {
                            enabledPackages = if (enabledPackages.contains(entry.key)) enabledPackages - entry.key else enabledPackages + entry.key
                            prefs.enabledPackages = enabledPackages
                        },
                        label = { Text(entry.value) },
                    )
                }
            }
        }

        item {
            Text("Recommendation API (optional)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = apiUrl,
                onValueChange = { apiUrl = it },
                label = { Text("Base URL (leave empty for free offline mode)") },
                placeholder = { Text("https://your-service.onrender.com/") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = {
                prefs.apiBaseUrl = apiUrl
                refreshKey++
                Toast.makeText(context, "Saved", Toast.LENGTH_SHORT).show()
            }) { Text("Save URL") }
        }

        item {
            Text(
                "NEXUS AI runs alongside other apps and never modifies their feeds. " +
                    "It uses app-name metadata only (no screen scraping). Everything here is free/open-source.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PermissionRow(text: String, onGrant: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(text, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        OutlinedButton(onClick = onGrant, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
            Text("Grant", fontSize = 12.sp)
        }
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
            Text("NEXUS AI", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "Technical intelligence while you use Instagram, YouTube, Chrome & more",
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun RecommendationCard(
    item: Recommendation,
    reason: String,
    onOpen: () -> Unit,
    onSave: () -> Unit,
    onHide: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                "${item.domain} · ${item.difficulty} · ${item.sourceType}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(4.dp))
            Text(item.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text(reason, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onOpen, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                    Text("Open", fontSize = 12.sp)
                }
                OutlinedButton(onClick = onSave, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                    Text("Save", fontSize = 12.sp)
                }
                TextButton(onClick = onHide, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)) {
                    Text("Hide", fontSize = 12.sp)
                }
            }
            Text(item.subdomain, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
