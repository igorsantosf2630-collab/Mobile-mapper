package com.kzpromapper.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.content.pm.PackageManager
import android.provider.Settings
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rikka.shizuku.Shizuku

private val bg = Color(0xFF0B0D12)
private val surface = Color(0xFF151922)
private val surface2 = Color(0xFF1C2330)
private val accent = Color(0xFF8B5CF6)
private val cyan = Color(0xFF35C7D8)
private val muted = Color(0xFF9AA4B2)

private data class Bind(val name: String, val key: Int, val x: Float, val y: Float)
private val defaults = listOf(
    Bind("Atirar", KeyEvent.KEYCODE_J, .86f, .72f),
    Bind("Pular", KeyEvent.KEYCODE_SPACE, .88f, .48f),
    Bind("Agachar", KeyEvent.KEYCODE_C, .78f, .82f),
    Bind("Recarregar", KeyEvent.KEYCODE_R, .68f, .76f),
    Bind("Interagir", KeyEvent.KEYCODE_F, .55f, .72f),
    Bind("Habilidade", KeyEvent.KEYCODE_E, .72f, .58f)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KzMapperScreen(this) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KzMapperScreen(ctx: Context) {
    val prefs = remember { ctx.getSharedPreferences("kz_mapper", Context.MODE_PRIVATE) }
    val bindings = remember {
        mutableStateListOf<Bind>().apply {
            defaults.forEach { b -> add(Bind(b.name, prefs.getInt("key_" + b.name, b.key),
                prefs.getFloat("x_" + b.name, b.x), prefs.getFloat("y_" + b.name, b.y))) }
        }
    }
    var tab by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("Shizuku não verificado") }

    MaterialTheme(colorScheme = darkColorScheme(primary = accent, secondary = cyan, background = bg, surface = surface)) {
        Scaffold(
            containerColor = bg,
            topBar = {
                TopAppBar(title = {
                    Column {
                        Text("KZ PRO", color = Color.White, fontWeight = FontWeight.Black, fontSize = 21.sp)
                        Text("MOBILE KEYMAPPER", color = cyan, fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = 2.sp)
                    }
                }, actions = {
                    IconButton(onClick = { tab = 2 }) { Icon(Icons.Default.Settings, "Configurações", tint = Color.White) }
                }, colors = TopAppBarDefaults.topAppBarColors(containerColor = bg))
            },
            bottomBar = {
                NavigationBar(containerColor = surface) {
                    NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Wifi, null) }, label = { Text("Conexão") })
                    NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.Keyboard, null) }, label = { Text("Mapeamento") })
                    NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Ajustes") })
                }
            }
        ) { padding ->
            LazyColumn(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 22.dp)) {
                when (tab) {
                    0 -> {
                        item {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text("PAINEL DE CONTROLE", color = muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                                    Text("Pronto para jogar?", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                }
                                Box(Modifier.size(42.dp).background(accent.copy(alpha = .16f), CircleShape), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.CheckCircle, null, tint = accent, modifier = Modifier.size(24.dp))
                                }
                            }
                        }
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(18.dp)) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Wifi, null, tint = cyan)
                                        Spacer(Modifier.width(8.dp))
                                        Text("ATIVAÇÃO POR DEPURAÇÃO WI-FI", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Text("1. Abra o Shizuku e inicie o serviço usando Depuração sem fio. 2. Volte aqui e autorize o KZ PRO.",
                                        color = muted, fontSize = 12.sp, lineHeight = 18.sp)
                                    Row(Modifier.fillMaxWidth().background(surface2, RoundedCornerShape(10.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(8.dp).background(if (status.startsWith("ADB autorizado")) Color(0xFF48D597) else Color(0xFFFFB547), CircleShape))
                                        Spacer(Modifier.width(8.dp))
                                        Text(status, color = if (status.startsWith("ADB autorizado")) Color(0xFF48D597) else Color(0xFFFFC66D), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    Button(onClick = {
                                        val launch = ctx.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
                                        if (launch != null) ctx.startActivity(launch)
                                        else ctx.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://shizuku.rikka.app/download/")))
                                    }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                        Icon(Icons.Default.Wifi, null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("ABRIR / BAIXAR SHIZUKU", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(onClick = {
                                        try { ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                                        catch (_: Exception) { ctx.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                                    }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                        Text("ABRIR DEPURAÇÃO SEM FIO")
                                    }
                                    Button(onClick = {
                                        try {
                                            if (!Shizuku.pingBinder()) {
                                                status = "Shizuku não está iniciado"
                                            } else if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                                                status = "ADB autorizado • Shizuku conectado"
                                            } else {
                                                Shizuku.requestPermission(2406)
                                                status = "Solicitação enviada • confirme a permissão"
                                            }
                                        } catch (_: Exception) {
                                            status = "Não foi possível consultar Shizuku"
                                        }
                                    }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                        Text("VERIFICAR E AUTORIZAR KZ PRO", fontWeight = FontWeight.Bold)
                                    }
                                    Text("O serviço Shizuku precisa ser iniciado manualmente por Depuração sem fio após reiniciar o celular. O KZ PRO verifica a sessão e solicita autorização própria.",
                                        color = muted, fontSize = 10.sp, lineHeight = 15.sp)
                                }
                            }
                        }
                        item { Text("DISPOSITIVOS", color = muted, fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold) }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                DeviceCard(Modifier.weight(1f), "Bluetooth", "Teclado / controle", Icons.Default.Bluetooth)
                                DeviceCard(Modifier.weight(1f), "USB / OTG", "Mouse / teclado", Icons.Default.Mouse)
                            }
                        }
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(16.dp)) {
                                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text("PERFIL ATUAL", color = cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                    Text("FREE FIRE • PERSONALIZADO", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(bindings.size.toString() + " comandos configurados • mapa salvo neste aparelho", color = muted, fontSize = 11.sp)
                                    TextButton(onClick = { tab = 1 }) { Text("EDITAR MAPEAMENTO  →") }
                                }
                            }
                        }
                    }
                    1 -> {
                        item {
                            Column {
                                Text("EDITOR DE TECLAS", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                Text("Configure cada ação e sua posição na tela", color = muted, fontSize = 12.sp)
                            }
                        }
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(16.dp)) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("LAYOUT DO JOGO", color = cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Box(Modifier.fillMaxWidth().height(150.dp).background(Color(0xFF101722), RoundedCornerShape(12.dp))
                                        .border(1.dp, Color(0xFF303B4D), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                        Text("PRÉVIA DA ÁREA DE TOQUE", color = muted, fontSize = 10.sp, letterSpacing = 1.sp)
                                        bindings.take(6).forEach { b ->
                                            Box(Modifier.offset(x = ((b.x - .5f) * 220).dp, y = ((b.y - .5f) * 110).dp)
                                                .size(27.dp).background(accent.copy(alpha = .85f), CircleShape), contentAlignment = Alignment.Center) {
                                                Text(KeyEvent.keyCodeToString(b.key).removePrefix("KEYCODE_").take(2), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    Text("Prévia ilustrativa. O editor flutuante sobre o jogo ainda será desenvolvido.", color = muted, fontSize = 10.sp)
                                }
                            }
                        }
                        items(bindings) { b ->
                            Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(14.dp)) {
                                Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(b.name.uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            Text("Tecla: " + KeyEvent.keyCodeToString(b.key).removePrefix("KEYCODE_"), color = cyan, fontSize = 11.sp)
                                        }
                                        OutlinedButton(onClick = {
                                            val i = bindings.indexOf(b)
                                            if (i >= 0) bindings[i] = b.copy(key = when (b.key) {
                                                KeyEvent.KEYCODE_J -> KeyEvent.KEYCODE_K
                                                KeyEvent.KEYCODE_SPACE -> KeyEvent.KEYCODE_W
                                                KeyEvent.KEYCODE_C -> KeyEvent.KEYCODE_V
                                                KeyEvent.KEYCODE_R -> KeyEvent.KEYCODE_T
                                                KeyEvent.KEYCODE_F -> KeyEvent.KEYCODE_G
                                                else -> KeyEvent.KEYCODE_Q
                                            })
                                        }, shape = RoundedCornerShape(9.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) { Text("TROCAR", fontSize = 10.sp) }
                                    }
                                    Text("Ponto de toque: " + (b.x * 100).toInt() + "% / " + (b.y * 100).toInt() + "%", color = muted, fontSize = 10.sp)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        NudgeButton("←", Modifier.weight(1f)) { updateBind(bindings, b) { it.copy(x = (it.x - .03f).coerceAtLeast(.05f)) } }
                                        NudgeButton("→", Modifier.weight(1f)) { updateBind(bindings, b) { it.copy(x = (it.x + .03f).coerceAtMost(.95f)) } }
                                        NudgeButton("↑", Modifier.weight(1f)) { updateBind(bindings, b) { it.copy(y = (it.y - .03f).coerceAtLeast(.05f)) } }
                                        NudgeButton("↓", Modifier.weight(1f)) { updateBind(bindings, b) { it.copy(y = (it.y + .03f).coerceAtMost(.95f)) } }
                                    }
                                }
                            }
                        }
                        item {
                            Button(onClick = {
                                bindings.forEach { prefs.edit().putInt("key_" + it.name, it.key).putFloat("x_" + it.name, it.x).putFloat("y_" + it.name, it.y).apply() }
                                status = "Configuração salva"
                            }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Text("SALVAR CONFIGURAÇÃO", fontWeight = FontWeight.Bold) }
                        }
                    }
                    else -> {
                        item { Text("CONFIGURAÇÕES", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(16.dp)) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("MÉTODO DE ATIVAÇÃO", color = cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("Depuração sem fio (ADB)", color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("O app ainda precisa da integração ADB para parear, manter a sessão autorizada e executar os comandos de entrada. Não exibimos uma conexão falsa.",
                                        color = muted, fontSize = 12.sp, lineHeight = 18.sp)
                                    OutlinedButton(onClick = {
                                        ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    }, modifier = Modifier.fillMaxWidth()) { Text("ABRIR CONFIGURAÇÕES DO ANDROID") }
                                }
                            }
                        }
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(16.dp)) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("SOBRE O KZ PRO", color = cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("KZ PRO MAPPER", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    Text("Versão de desenvolvimento • Interface renovada", color = muted, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceCard(modifier: Modifier, title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Icon(icon, null, tint = cyan, modifier = Modifier.size(22.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(subtitle, color = muted, fontSize = 10.sp)
            Text("Aguardando", color = Color(0xFFFFC66D), fontSize = 10.sp)
        }
    }
}

@Composable
private fun NudgeButton(label: String, modifier: Modifier, action: () -> Unit) {
    OutlinedButton(onClick = action, modifier = modifier.height(34.dp), contentPadding = PaddingValues(0.dp), shape = RoundedCornerShape(8.dp)) {
        Text(label, color = cyan, fontSize = 16.sp)
    }
}

private fun updateBind(bindings: MutableList<Bind>, bind: Bind, transform: (Bind) -> Bind) {
    val index = bindings.indexOf(bind)
    if (index >= 0) bindings[index] = transform(bind)
}
