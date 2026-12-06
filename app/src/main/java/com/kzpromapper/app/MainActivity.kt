package com.kzpromapper.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF09090D)
private val Panel = Color(0xFF15131B)
private val Purple = Color(0xFF9B5CFF)
private val Muted = Color(0xFFAAA4B5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KZMapperApp(getSharedPreferences("kz_mapper", Context.MODE_PRIVATE)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KZMapperApp(prefs: android.content.SharedPreferences) {
    var general by remember { mutableFloatStateOf(prefs.getFloat("general", 95f)) }
    var redDot by remember { mutableFloatStateOf(prefs.getFloat("redDot", 90f)) }
    var scope2 by remember { mutableFloatStateOf(prefs.getFloat("scope2", 85f)) }
    var scope4 by remember { mutableFloatStateOf(prefs.getFloat("scope4", 80f)) }
    var awm by remember { mutableFloatStateOf(prefs.getFloat("awm", 50f)) }
    var freeLook by remember { mutableFloatStateOf(prefs.getFloat("freeLook", 75f)) }
    var hudSize by remember { mutableFloatStateOf(prefs.getFloat("hudSize", 48f)) }
    var hudOpacity by remember { mutableFloatStateOf(prefs.getFloat("hudOpacity", 80f)) }
    var profileName by remember { mutableStateOf(prefs.getString("profile", "Principal") ?: "Principal") }
    var status by remember { mutableStateOf("Personalize e salve suas preferências") }

    MaterialTheme(colorScheme = darkColorScheme(primary = Purple, background = Bg, surface = Panel, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(containerColor = Bg, topBar = {
            TopAppBar(title = {
                Column {
                    Text("KZ PRO", fontWeight = FontWeight.Black, fontSize = 22.sp, color = Color.White)
                    Text("MAPPER • GAMING EDITION", fontSize = 9.sp, color = Purple, letterSpacing = 2.sp)
                }
            }, actions = { Icon(Icons.Default.SportsEsports, null, tint = Purple, modifier = Modifier.padding(end = 18.dp).size(28.dp)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Bg))
        }) { padding ->
            Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("PAINEL DE MOBILIDADE", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                                Text("Sua configuração,\nseu ritmo.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 29.sp)
                            }
                            Icon(Icons.Default.Bolt, null, tint = Purple, modifier = Modifier.size(54.dp))
                        }
                        Text("Organize suas preferências para o Free Fire.", color = Muted, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(onClick = { general=100f; redDot=95f; scope2=90f; scope4=85f; awm=55f; freeLook=80f; status="Preset Equilibrado aplicado" }, label = { Text("Equilibrado") }, leadingIcon = { Icon(Icons.Default.Tune, null) })
                            AssistChip(onClick = { general=100f; redDot=100f; scope2=95f; scope4=90f; awm=60f; freeLook=85f; status="Preset Rápido aplicado" }, label = { Text("Rápido") }, leadingIcon = { Icon(Icons.Default.Bolt, null) })
                        }
                    }
                }
                SectionTitle("SENSIBILIDADE", "Valores de referência para ajustar no jogo")
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingSlider("Geral", general) { general = it }
                        SettingSlider("Ponto vermelho", redDot) { redDot = it }
                        SettingSlider("Mira 2x", scope2) { scope2 = it }
                        SettingSlider("Mira 4x", scope4) { scope4 = it }
                        SettingSlider("Mira AWM", awm) { awm = it }
                        SettingSlider("Olhadinha", freeLook) { freeLook = it }
                    }
                }
                SectionTitle("HUD", "Tamanho e transparência de referência")
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingSlider("Tamanho dos botões", hudSize) { hudSize = it }
                        SettingSlider("Opacidade", hudOpacity) { hudOpacity = it }
                        Text("Use esses valores como referência ao ajustar o HUD manualmente no jogo.", color = Muted, fontSize = 11.sp)
                    }
                }
                SectionTitle("PERFIL", "Salve suas preferências neste aparelho")
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = profileName, onValueChange = { profileName = it }, label = { Text("Nome do perfil") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Purple, focusedLabelColor = Purple))
                        Button(onClick = {
                            prefs.edit().putFloat("general",general).putFloat("redDot",redDot).putFloat("scope2",scope2).putFloat("scope4",scope4).putFloat("awm",awm).putFloat("freeLook",freeLook).putFloat("hudSize",hudSize).putFloat("hudOpacity",hudOpacity).putString("profile",profileName).apply()
                            status = "Perfil '$profileName' salvo neste aparelho"
                        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Purple), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.Save, null); Spacer(Modifier.width(8.dp)); Text("SALVAR CONFIGURAÇÃO", fontWeight = FontWeight.Bold)
                        }
                        Text(status, color = Muted, fontSize = 11.sp)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 22.dp)) {
                    Icon(Icons.Default.Info, null, tint = Purple, modifier = Modifier.size(16.dp))
                    Text("App auxiliar: não modifica o Free Fire nem aplica ajustes automaticamente.", color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp)
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun SettingSlider(label: String, value: Float, onChange: (Float) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
            Text(value.toInt().toString(), color = Purple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Slider(value = value, onValueChange = onChange, valueRange = 0f..200f, colors = SliderDefaults.colors(thumbColor = Purple, activeTrackColor = Purple, inactiveTrackColor = Color(0xFF393342)))
    }
}
