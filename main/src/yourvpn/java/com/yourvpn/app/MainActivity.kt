package com.yourvpn.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yourvpn.app.ui.AboutScreen
import com.yourvpn.app.ui.AdBanner
import com.yourvpn.app.ui.C
import com.yourvpn.app.ui.HomeScreen
import com.yourvpn.app.ui.ServersScreen

class MainActivity : ComponentActivity() {

    private var pending: Pair<Server, List<Server>>? = null
    private var picked by mutableStateOf<Server?>(null)
    private var screen by mutableStateOf("home")
    private var pasteOpen by mutableStateOf(false)

    private var residential by mutableStateOf(false)

    // Android ki VPN ijazat
    private val askVpn = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val p = pending; pending = null
        if (r.resultCode == RESULT_OK && p != null) Engine.connect(p.first, p.second)
        else toast("F.A Streams needs the VPN permission to protect you")
    }

    private val pickFile = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importUri(uri)
    }

    private val askNotify = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Engine.init(this)
        Repo.init(this)
        residential = Prefs.residential
        picked = Prefs.lastServer?.let { if (it == Sources.WARP_SERVER.id) Sources.WARP_SERVER else null }
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            askNotify.launch(Manifest.permission.POST_NOTIFICATIONS)

        setContent {
            val st by Engine.ui.collectAsState()
            val list by Repo.state.collectAsState()

            // Pichhla server list aate hi wapas
            LaunchedEffect(list.servers) {
                if (picked == null) Prefs.lastServer?.let { id -> Repo.find(id)?.let { if (it.fits(residential)) picked = it } }
            }
            // App khulte hi connect (settings se)
            var autoDone by remember { mutableStateOf(false) }
            LaunchedEffect(list.loading) {
                if (!autoDone && !list.loading && list.servers.size > 1 && Prefs.autoConnect && st.phase == Phase.OFF) { autoDone = true; power(st) }
            }

            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(C.bg2, C.bg, C.bg)))) {
                Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                  Box(Modifier.weight(1f).fillMaxWidth()) {
                    BackHandler(screen != "home") { screen = "home" }
                    AnimatedContent(screen, transitionSpec = {
                        val dir = if (targetState == "home") -1 else 1
                        (slideInHorizontally { it * dir / 5 } + fadeIn()) togetherWith (slideOutHorizontally { -it * dir / 5 } + fadeOut())
                    }, label = "nav") { sc ->
                        when (sc) {
                            "servers" -> ServersScreen(
                                list, residential, ::setMode, (if (st.phase != Phase.OFF) st.server else picked)?.id,
                                onBack = { screen = "home" },
                                onPick = { s -> picked = s; Prefs.lastServer = s.id; screen = "home"; startVpn(s) },
                                onRefresh = { Repo.refresh(true) },
                                onImport = { pickFile.launch(arrayOf("*/*")) },
                                onPaste = { pasteOpen = true },
                                onDelete = { s -> Sources.removeMine(this@MainActivity, s); Repo.reloadMine() },
                            )
                            "about" -> AboutScreen(versionName(), onBack = { screen = "home" }, open = ::open, openVpnSettings = ::openVpnSettings)
                            else -> HomeScreen(
                                st, list, picked, residential, ::setMode,
                                onPower = { power(st) },
                                onServers = { screen = "servers" },
                                onSettings = { screen = "about" },
                                onQuick = { s -> picked = s; Prefs.lastServer = s.id; startVpn(s) },
                                open = ::open,
                            )
                        }
                    }
                  }
                  // Sirf yahi ek ad: har screen ke neeche
                  AdBanner(st.phase)
                }
                if (pasteOpen) PasteDialog { name, text ->
                    pasteOpen = false
                    if (text != null) addConfig(name, text)
                }
            }
        }
    }

    private fun setMode(res: Boolean) {
        residential = res; Prefs.residential = res
        if (picked?.fits(res) == false) picked = null
    }

    private fun power(st: VpnUi) {
        when (st.phase) {
            Phase.ON, Phase.CONNECTING -> Engine.disconnect()
            else -> {
                val s = picked ?: Repo.best(residential)
                if (s != null) startVpn(s) else toast("No residential server yet. Refresh the list or try Data Center.")
            }
        }
    }

    private fun startVpn(s: Server) {
        val backups = Repo.backupsFor(s)
        val intent = VpnService.prepare(this)
        if (intent != null) { pending = s to backups; askVpn.launch(intent) }
        else Engine.connect(s, backups)
    }

    private fun importUri(uri: Uri) {
        try {
            val text = contentResolver.openInputStream(uri)?.use { it.readBytes() }?.let { String(it) } ?: return
            if (text.length > 200_000) { toast("This file is too big to be a VPN config"); return }
            var name = "My VPN"
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) name = c.getString(0).substringBeforeLast('.')
            }
            addConfig(name, text)
        } catch (e: Exception) { toast("Could not read that file") }
    }

    private fun addConfig(name: String, text: String) {
        val s = Sources.addMine(this, name, text)
        if (s == null) { toast("That does not look like an OpenVPN or WireGuard config"); return }
        Repo.reloadMine(); picked = s; Prefs.lastServer = s.id
        toast("Added ${s.name}")
    }

    private fun open(url: String) {
        try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) { toast("No browser found") }
    }

    private fun openVpnSettings() {
        try { startActivity(Intent(Settings.ACTION_VPN_SETTINGS)) } catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
    }

    private fun versionName(): String = try { packageManager.getPackageInfo(packageName, 0).versionName?.removeSuffix("-o2") ?: "" } catch (_: Exception) { "" }

    private fun toast(t: String) = Toast.makeText(this, t, Toast.LENGTH_LONG).show()
}

@Composable
private fun PasteDialog(done: (String, String?) -> Unit) {
    var name by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    val colors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = C.ink, unfocusedTextColor = C.ink, focusedBorderColor = C.gold2, unfocusedBorderColor = C.line,
        cursorColor = C.gold2, focusedLabelColor = C.gold2, unfocusedLabelColor = C.mute,
    )
    AlertDialog(
        onDismissRequest = { done("", null) },
        containerColor = C.s1, shape = RoundedCornerShape(24.dp),
        title = { Text("Paste a config", color = C.ink, fontWeight = FontWeight.Black) },
        text = {
            Column {
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true, colors = colors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(text, { text = it }, label = { Text("OpenVPN or WireGuard text") }, colors = colors,
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp).heightIn(min = 140.dp, max = 260.dp))
            }
        },
        confirmButton = { TextButton({ done(name.ifBlank { "My VPN" }, text) }) { Text("Add", color = C.gold2, fontWeight = FontWeight.Black) } },
        dismissButton = { TextButton({ done("", null) }) { Text("Cancel", color = C.mute, fontWeight = FontWeight.Bold) } },
    )
}
