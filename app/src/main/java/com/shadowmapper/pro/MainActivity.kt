package com.shadowmapper.pro

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

private val Bg = Color(0xFF0C0F18)
private val Panel = Color(0xFF171D2B)
private val Purple = Color(0xFF9477FF)
private val Teal = Color(0xFF48DCCB)

class MainActivity : ComponentActivity() {
    private lateinit var store: ProfileStore
    private var inputStatus by mutableStateOf("Connect a mouse or keyboard to see input activity")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = ProfileStore(this)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Purple, secondary = Teal, background = Bg, surface = Panel
            )) {
                ShadowApp(
                    store = store,
                    inputStatus = inputStatus,
                    onAccessibility = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                    onExport = { content -> exportLauncher.launch("shadow-mapper-pro.json"); pendingExport = content },
                    onImport = { importLauncher.launch(arrayOf("application/json", "text/*")) }
                )
            }
        }
    }

    private var pendingExport: String = ""
    private val exportLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        uri?.let { contentResolver.openOutputStream(it)?.use { stream -> OutputStreamWriter(stream).use { w -> w.write(pendingExport) } } }
    }
    private val importLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let {
            try {
                val raw = contentResolver.openInputStream(it)?.use { s -> BufferedReader(InputStreamReader(s)).readText() } ?: ""
                store.importJson(raw)
            } catch (_: Exception) { }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            val name = KeyEvent.keyCodeToString(event.keyCode).removePrefix("KEYCODE_")
            inputStatus = "Keyboard input detected: $name"
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        val source = event.source
        if ((source and InputDevice.SOURCE_MOUSE) == InputDevice.SOURCE_MOUSE) {
            inputStatus = "Mouse input detected • X ${event.x.toInt()} • Y ${event.y.toInt()}"
        }
        return super.onGenericMotionEvent(event)
    }
}

@Composable
private fun ShadowApp(
    store: ProfileStore,
    inputStatus: String,
    onAccessibility: () -> Unit,
    onExport: (String) -> Unit,
    onImport: () -> Unit
) {
    var profiles by remember { mutableStateOf(store.all()) }
    var selected by remember { mutableStateOf(profiles.firstOrNull()) }
    var screen by remember { mutableStateOf("home") }
    var profileName by remember { mutableStateOf("") }
    var packageName by remember { mutableStateOf("") }
    var keyName by remember { mutableStateOf("W") }
    var x by remember { mutableFloatStateOf(.5f) }
    var y by remember { mutableFloatStateOf(.5f) }
    var notice by remember { mutableStateOf("") }

    fun refresh() { profiles = store.all(); selected = selected?.let { s -> profiles.firstOrNull { it.id == s.id } } ?: profiles.firstOrNull() }
    fun persist(p: GameProfile) { store.save(p); store.setActive(p); selected = p; refresh() }

    Surface(Modifier.fillMaxSize(), color = Bg) {
        Column(Modifier.fillMaxSize().padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("SHADOW MAPPER", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Text("PRO  •  INPUT CONTROL STUDIO", color = Teal, fontSize = 10.sp)
                }
                Icon(Icons.Default.SportsEsports, null, tint = Purple, modifier = Modifier.size(32.dp))
            }
            Spacer(Modifier.height(18.dp))
            if (screen == "editor") {
                EditorScreen(
                    profile = selected,
                    keyName = keyName, onKeyChange = { keyName = it },
                    x = x, onX = { x = it }, y = y, onY = { y = it },
                    onBack = { screen = "home" },
                    onSave = {
                        val p = selected
                        if (p != null) {
                            val code = KeyCodes.supported[keyName]
                            if (code == null) notice = "Unsupported key. Choose one from the list."
                            else {
                                val updated = p.copy(mappings = p.mappings + KeyMapping(keyName, code, x, y))
                                persist(updated); notice = "Mapping saved and activated."
                            }
                        }
                    },
                    onDelete = { mapping ->
                        selected?.let { persist(it.copy(mappings = it.mappings - mapping)); notice = "Mapping removed." }
                    }
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.padding(16.dp)) {
                                Text("INPUT MONITOR", color = Teal, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text(inputStatus, color = Color.White, fontSize = 13.sp)
                                Text("USB / Bluetooth HID devices supported by Android can send input events.", color = Color.LightGray, fontSize = 11.sp)
                            }
                        }
                    }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("GAME PROFILES", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            FilledTonalButton(onClick = {
                                val p = store.newProfile()
                                persist(p); profileName = p.name; packageName = p.packageName
                            }) { Icon(Icons.Default.Add, null); Text(" New") }
                        }
                    }
                    items(profiles, key = { it.id }) { p ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { selected = p; profileName = p.name; packageName = p.packageName },
                            colors = CardDefaults.cardColors(containerColor = if (selected?.id == p.id) Color(0xFF292443) else Panel),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.SportsEsports, null, tint = Purple)
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(p.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Text(if (p.packageName.isBlank()) "No target package set" else p.packageName, color = Color.LightGray, fontSize = 10.sp)
                                    }
                                    Text("${p.mappings.size} keys", color = Teal, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    item {
                        selected?.let { p ->
                            Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                    Text("PROFILE SETTINGS", color = Teal, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    OutlinedTextField(profileName, { profileName = it }, label = { Text("Profile name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(packageName, { packageName = it }, label = { Text("Target app package name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                    Button(onClick = {
                                        if (profileName.isBlank()) notice = "Enter a profile name."
                                        else { persist(p.copy(name = profileName.trim(), packageName = packageName.trim())); notice = "Profile saved and activated." }
                                    }, modifier = Modifier.fillMaxWidth()) { Text("Save & activate profile") }
                                    OutlinedButton(onClick = { screen = "editor" }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Tune, null); Text("  Open mapping editor") }
                                    OutlinedButton(onClick = { store.delete(p.id); selected = null; refresh(); notice = "Profile deleted." }, modifier = Modifier.fillMaxWidth()) { Text("Delete selected profile") }
                                }
                            }
                        }
                    }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("TOOLS", color = Teal, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                OutlinedButton(onClick = onAccessibility, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Accessibility, null); Text("  Open Android Accessibility settings") }
                                OutlinedButton(onClick = { onExport(store.exportJson()); notice = "Choose where to save the JSON file." }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.FileUpload, null); Text("  Export profiles") }
                                OutlinedButton(onClick = onImport, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.FileDownload, null); Text("  Import profiles") }
                            }
                        }
                    }
                    item {
                        Text("Only the selected app package is eligible for key-to-tap mapping. Compatibility varies by Android version and game. No anti-cheat bypass or automated macros are included.", color = Color.LightGray, fontSize = 10.sp)
                    }
                }
                NavigationBar(containerColor = Panel) {
                    NavigationBarItem(selected = true, onClick = { screen = "home" }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Profiles") })
                    NavigationBarItem(selected = false, onClick = onAccessibility, icon = { Icon(Icons.Default.Security, null) }, label = { Text("Permissions") })
                }
            }
            if (notice.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(notice, color = Teal, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun EditorScreen(
    profile: GameProfile?,
    keyName: String,
    onKeyChange: (String) -> Unit,
    x: Float, onX: (Float) -> Unit,
    y: Float, onY: (Float) -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onDelete: (KeyMapping) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            Column {
                Text("MAPPING EDITOR", color = Color.White, fontWeight = FontWeight.Bold)
                Text(profile?.name ?: "No profile", color = Color.LightGray, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Choose a physical key and the normalized screen position for its tap.", color = Color.LightGray, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("KEY", color = Teal, fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("W","A","S","D","SPACE","J","K","L","Q","E","R","F").forEach { key ->
                        FilterChip(selected = keyName == key, onClick = { onKeyChange(key) }, label = { Text(key, fontSize = 10.sp) })
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("HORIZONTAL POSITION • ${(x * 100).toInt()}%", color = Color.White, fontSize = 12.sp)
                Slider(value = x, onValueChange = onX)
                Text("VERTICAL POSITION • ${(y * 100).toInt()}%", color = Color.White, fontSize = 12.sp)
                Slider(value = y, onValueChange = onY)
                Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Add, null); Text("  Add mapping") }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("SAVED MAPPINGS", color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            items(profile?.mappings ?: emptyList()) { mapping ->
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(mapping.keyName, color = Teal, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("X ${(mapping.x * 100).toInt()}% • Y ${(mapping.y * 100).toInt()}%", color = Color.LightGray, fontSize = 11.sp)
                        IconButton(onClick = { onDelete(mapping) }) { Icon(Icons.Default.Delete, null, tint = Color(0xFFFF7272)) }
                    }
                }
            }
        }
    }
}
