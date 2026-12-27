package com.yourvpn.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourvpn.app.Prefs

// Source code AlphaPost ke blog par share hota hai (Naveed, 28 Nov)
const val REPO = "https://alphapost.io/blog"

@Composable
fun AboutScreen(version: String, onBack: () -> Unit, open: (String) -> Unit, openVpnSettings: () -> Unit) {
    var smart by remember { mutableStateOf(Prefs.smart) }
    var auto by remember { mutableStateOf(Prefs.autoConnect) }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Slab(radius = 15.dp, depth = 4.dp, onClick = onBack) { Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) { Ico(I.BACK, C.ink2, 20.dp) } }
            Spacer(Modifier.width(12.dp))
            Text("Settings", color = C.ink, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }

        Head("Connection")
        Toggle("Smart connect", "If a server does not answer, try the next one in the same country", smart) { smart = it; Prefs.smart = it }
        Spacer(Modifier.height(10.dp))
        Toggle("Connect when I open the app", "Uses your last server", auto) { auto = it; Prefs.autoConnect = it }
        Spacer(Modifier.height(10.dp))
        Row1(I.LOCK, C.green2, "Always on and kill switch", "Open Android VPN settings, pick F.A Streams, turn on Always on and Block connections without VPN", openVpnSettings)

        Head("Free sources inside")
        Source1("VPN Gate", "Volunteer servers in many countries, run by the University of Tsukuba, Japan. OpenVPN.", C.blue2) { open("https://www.vpngate.net/en/") }
        Spacer(Modifier.height(10.dp))
        Source1("VPNBook", "Free OpenVPN servers in the US, Canada, UK, Germany and France. Login is filled for you.", C.cyan) { open("https://www.vpnbook.com/") }
        Spacer(Modifier.height(10.dp))
        Source1("Cloudflare WARP", "Fast WireGuard tunnel on Cloudflare's network, nearest location, no data limit.", C.gold2) { open("https://one.one.one.one/") }
        Spacer(Modifier.height(10.dp))
        Source1("My configs", "Add any .ovpn or WireGuard file from a free provider like ProtonVPN Free, or your own server.", C.green2) { open("https://protonvpn.com/free-vpn") }

        Head("Good to know")
        Note("These are free public servers run by other people. Use them to open blocked sites and stay safer on public WiFi. For banking, keep the site on HTTPS.")
        Spacer(Modifier.height(8.dp))
        Note("F.A Streams has no account and no server of its own, and keeps no logs. The server you pick can see your traffic like any VPN can.")

        Spacer(Modifier.height(8.dp))
        Note("The banner at the bottom comes from the Adsterra ad network, which may collect data such as your IP address and device details.")
        Spacer(Modifier.height(8.dp))
        Note("Residential shows volunteer servers that are usually on home internet. This is not guaranteed.")

        Head("Open source")
        Row1(I.CODE, C.gold2, "Source code", "Free under GPL. Get it on the AlphaPost blog. Built on OpenVPN for Android and WireGuard.", { open(REPO) })

        Spacer(Modifier.height(18.dp))
        Text("Based on YOUR VPN by SHAHG, OpenVPN for Android (GPL v2)", color = C.dim, fontSize = 11.5.sp, modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Text("Version $version", color = C.dim, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun Head(t: String) = Text(t, color = C.ink2, fontSize = 13.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 8.dp))

@Composable
private fun Toggle(title: String, sub: String, on: Boolean, set: (Boolean) -> Unit) {
    Slab(Modifier.fillMaxWidth(), radius = 18.dp, depth = 5.dp, onClick = { set(!on) }) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = C.ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Text(sub, color = C.mute, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.width(10.dp))
            // 3D switch
            Box(Modifier.width(52.dp).height(30.dp).clip(RoundedCornerShape(15.dp)).background(if (on) C.green2 else C.s3), contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart) {
                Box(Modifier.padding(3.dp).size(24.dp).clip(CircleShape).background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.White, Color(0xFFD9E0EE)))))
            }
        }
    }
}

@Composable
private fun Row1(ic: I, col: Color, title: String, sub: String, click: () -> Unit) {
    Slab(Modifier.fillMaxWidth(), radius = 18.dp, depth = 5.dp, onClick = click) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(col.copy(alpha = .15f)), contentAlignment = Alignment.Center) { Ico(ic, col, 19.dp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = C.ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Text(sub, color = C.mute, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Ico(I.CHEV, C.dim, 16.dp)
        }
    }
}

@Composable
private fun Source1(name: String, sub: String, col: Color, click: () -> Unit) {
    Slab(Modifier.fillMaxWidth(), radius = 18.dp, depth = 5.dp, border = col.copy(alpha = .3f), onClick = click) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(col))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(name, color = C.ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Text(sub, color = C.mute, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Ico(I.CHEV, C.dim, 16.dp)
        }
    }
}

@Composable
private fun Note(t: String) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(C.s1).padding(13.dp)) {
        Text(t, color = C.ink2, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp)
    }
}
