package com.yourvpn.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourvpn.app.ListState
import com.yourvpn.app.Phase
import com.yourvpn.app.Server
import com.yourvpn.app.Source
import com.yourvpn.app.VpnUi
import com.yourvpn.app.bytesText
import com.yourvpn.app.fits
import com.yourvpn.app.flagOf
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    st: VpnUi, list: ListState, picked: Server?, residential: Boolean, onMode: (Boolean) -> Unit,
    onPower: () -> Unit, onServers: () -> Unit, onSettings: () -> Unit,
    onQuick: (Server) -> Unit, open: (String) -> Unit,
) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        // ---- sar ----
        Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Logo(38.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("F.A Streams", color = C.ink, fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Text("Free. Fast. Simple.", color = C.mute, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Slab(top = C.s2, bottom = C.s1, radius = 15.dp, depth = 4.dp, onClick = onSettings) {
                Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) { Ico(I.GEAR, C.ink2, 20.dp) }
            }
        }

        // ---- halat ki patti ----
        val (word, col) = when (st.phase) {
            Phase.ON -> "Protected" to C.green2
            Phase.CONNECTING -> "Connecting" to C.blue2
            Phase.ERROR -> "Not connected" to C.red2
            Phase.OFF -> "Not protected" to C.gold2
        }
        Box(Modifier.fillMaxWidth().padding(top = 10.dp), contentAlignment = Alignment.Center) {
            Row(
                Modifier.clip(RoundedCornerShape(30.dp)).background(col.copy(alpha = .12f)).border(1.dp, col.copy(alpha = .4f), RoundedCornerShape(30.dp))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(9.dp).clip(CircleShape).background(col))
                Spacer(Modifier.width(8.dp))
                Ico(if (st.phase == Phase.ON) I.SHIELD else I.LOCK, col, 15.dp)
                Spacer(Modifier.width(6.dp))
                Text(word, color = col, fontWeight = FontWeight.Black, fontSize = 14.sp)
            }
        }

        // ---- power ----
        Box(Modifier.fillMaxWidth().padding(top = 4.dp), contentAlignment = Alignment.Center) {
            PowerButton(st.phase, onPower)
        }

        // ---- waqt aur paighaam ----
        var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
        LaunchedEffect(st.phase) { while (st.phase == Phase.ON) { now = System.currentTimeMillis(); delay(1000) } }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            AnimatedContent(st.phase, label = "t") { ph ->
                when (ph) {
                    Phase.ON -> Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(st.ipWhere.ifEmpty { st.server?.country ?: "Connected" }, color = C.green1, fontSize = 24.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                        Text(if (st.ip.isNotEmpty()) "IP ${st.ip}" else "Checking IP…", color = C.ink, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Text(clock((now - st.since).coerceAtLeast(0)), color = C.mute, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Phase.CONNECTING -> Text(st.msg.ifEmpty { "Connecting" } + "…", color = C.blue1, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Phase.ERROR -> Text("Tap to try again", color = C.red1, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Phase.OFF -> Text("Tap to connect", color = C.ink, fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
            }
            val sub = when (st.phase) {
                Phase.ERROR -> st.msg
                Phase.ON -> "Your traffic is going through the tunnel"
                else -> if (st.ip.isNotEmpty()) "Your real IP ${st.ip}" + if (st.ipWhere.isNotEmpty()) "  ·  ${st.ipWhere}" else "" else "One tap, no sign up, no limits"
            }
            Text(sub, color = if (st.phase == Phase.ERROR) C.red1 else C.mute, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, start = 10.dp, end = 10.dp))
        }

        Spacer(Modifier.height(18.dp))

        // ---- raftar ----
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(Modifier.weight(1f), I.DOWN, "Download", rateText(st.rxRate), bytesText(st.rx), C.green2)
            StatCard(Modifier.weight(1f), I.UP, "Upload", rateText(st.txRate), bytesText(st.tx), C.blue2)
        }

        Spacer(Modifier.height(12.dp))

        ModeSwitch(residential, onMode)
        Spacer(Modifier.height(12.dp))

        // ---- chuna hua server ----
        val s = st.server.takeIf { st.phase != Phase.OFF } ?: picked
        Slab(Modifier.fillMaxWidth(), onClick = onServers) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                if (s == null) {
                    Box(Modifier.size(46.dp).clip(CircleShape).background(C.gold2.copy(alpha = .15f)), contentAlignment = Alignment.Center) { Ico(I.BOLT, C.gold2, 22.dp) }
                } else ServerFlag(s, 46.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (s == null) "Fastest server" else s.country, color = C.ink, fontSize = 16.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (s != null) { Pill(s.source.short, srcColor(s.source)); Spacer(Modifier.width(6.dp)) }
                        Text(if (s == null) "We pick the best one for you" else s.name, color = C.mute, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Text("Change", color = C.gold2, fontWeight = FontWeight.Black, fontSize = 13.sp)
                Ico(I.CHEV, C.gold2, 16.dp)
            }
        }

        Spacer(Modifier.height(14.dp))

        // ---- mulk: jhanda dabane se us ke IP dikhte hain, IP dabane se connect ----
        Text("Countries (swipe, tap a flag to see IPs)", color = C.ink2, fontSize = 13.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        val quick = remember(list.servers, residential) { quickList(list, residential) }
        var open by remember(residential) { mutableStateOf<String?>(null) }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            quick.forEach { q ->
                Slab(Modifier.width(76.dp), radius = 16.dp, depth = 5.dp, border = if (open == groupOf(q)) C.gold2 else C.line,
                    onClick = { open = if (open == groupOf(q)) null else groupOf(q) }) {
                    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        ServerFlag(q, 34.dp)
                        Spacer(Modifier.height(5.dp))
                        Text(if (q.source == Source.WARP) "WARP" else q.cc, color = C.ink, fontSize = 12.5.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
        open?.let { group ->
            val servers = list.servers.filter { it.fits(residential) && it.source != Source.MINE && groupOf(it) == group }.sortedByDescending { it.score }
            servers.forEach { sv ->
                Spacer(Modifier.height(8.dp))
                Slab(Modifier.fillMaxWidth(), radius = 16.dp, depth = 4.dp, onClick = { open = null; onQuick(sv) }) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        ServerFlag(sv, 30.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(sv.host, color = C.ink, fontSize = 14.5.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(sv.country + if (sv.ping > 0) "  ·  ${sv.ping} ms" else "", color = C.mute, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Text("Connect", color = C.gold2, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // ---- kitne server ----
        val mine = list.servers.filter { it.fits(residential) }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CountTile(Modifier.weight(1f), "${mine.size}", "Free servers", C.gold2)
            CountTile(Modifier.weight(1f), "${mine.map { it.cc }.filter { it.isNotEmpty() }.distinct().size}", "Countries", C.blue2)
            CountTile(Modifier.weight(1f), "${mine.map { it.source }.distinct().size}", "Free sources", C.green2)
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun ModeSwitch(residential: Boolean, onMode: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp)).background(C.s1).border(1.dp, C.line, RoundedCornerShape(30.dp)).padding(4.dp)) {
        listOf(false to "DATA CENTER", true to "RESIDENTIAL").forEach { (value, label) ->
            val on = value == residential
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(26.dp)).background(if (on) C.gold2 else Color.Transparent)
                    .clickable { onMode(value) }.padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) { Text(label, color = if (on) Color(0xFF1B1300) else C.mute, fontSize = 13.sp, fontWeight = FontWeight.Black) }
        }
    }
}

@Composable
private fun StatCard(m: Modifier, ic: I, label: String, rate: String, total: String, col: Color) {
    Slab(m, radius = 18.dp) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(col.copy(alpha = .15f)), contentAlignment = Alignment.Center) { Ico(ic, col, 18.dp) }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(label, color = C.mute, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                Text(rate, color = C.ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Text(total, color = C.dim, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun CountTile(m: Modifier, n: String, label: String, col: Color) {
    Slab(m, radius = 16.dp, depth = 5.dp) {
        Column(Modifier.fillMaxWidth().padding(vertical = 11.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(n, color = col, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Text(label, color = C.mute, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ServerFlag(s: Server, size: androidx.compose.ui.unit.Dp) {
    if (s.source == Source.WARP) {
        Box(Modifier.size(size).clip(CircleShape).background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(C.gold1, C.gold3))), contentAlignment = Alignment.Center) {
            Ico(I.BOLT, Color(0xFF2A1A00), size * .5f)
        }
    } else if (s.source == Source.MINE) {
        Box(Modifier.size(size).clip(CircleShape).background(C.green2.copy(alpha = .16f)).border(2.dp, C.green2.copy(alpha = .5f), CircleShape), contentAlignment = Alignment.Center) {
            Ico(I.FILE, C.green2, size * .46f)
        }
    } else FlagBadge(flagOf(s.cc), size, srcColor(s.source).copy(alpha = .45f))
}

private fun groupOf(s: Server): String = if (s.source == Source.WARP) "WARP" else s.cc

// Har mulk ka ek jhanda (Data Center mein WARP bhi)
private fun quickList(l: ListState, res: Boolean): List<Server> =
    l.servers.filter { it.fits(res) && it.source != Source.MINE && groupOf(it).isNotEmpty() }
        .sortedByDescending { it.score }
        .distinctBy { groupOf(it) }
        .sortedBy { if (it.source == Source.WARP) "" else it.country }

fun clock(ms: Long): String {
    val s = ms / 1000
    return String.format("%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60)
}

fun rateText(bps: Long): String = when {
    bps >= 1 shl 20 -> String.format("%.1f MB/s", bps / 1048576.0)
    bps >= 1024 -> String.format("%.0f KB/s", bps / 1024.0)
    else -> "$bps B/s"
}
