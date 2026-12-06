package com.kzpromapper.app
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
private val bg=Color(0xFF09090D); private val panel=Color(0xFF17141F); private val purple=Color(0xFF9B5CFF)
private data class Bind(val name:String,val key:Int,val x:Float,val y:Float)
private val defaults=listOf(Bind("Atirar",KeyEvent.KEYCODE_J,.86f,.72f),Bind("Pular",KeyEvent.KEYCODE_SPACE,.88f,.48f),Bind("Agachar",KeyEvent.KEYCODE_C,.78f,.82f),Bind("Recarregar",KeyEvent.KEYCODE_R,.68f,.76f),Bind("Interagir",KeyEvent.KEYCODE_F,.55f,.72f),Bind("Habilidade",KeyEvent.KEYCODE_E,.72f,.58f))
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{Screen(this)}}}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun Screen(ctx:Context){
 val prefs=remember{ctx.getSharedPreferences("kz_mapper",Context.MODE_PRIVATE)}
 val bindings=remember{mutableStateListOf<Bind>().apply{defaults.forEach{b->add(Bind(b.name,prefs.getInt("key_"+b.name,b.key),prefs.getFloat("x_"+b.name,b.x),prefs.getFloat("y_"+b.name,b.y)))}}}
 var note by remember{mutableStateOf("Conecte teclado/mouse por Bluetooth ou USB-OTG")}
 MaterialTheme(colorScheme=darkColorScheme(primary=purple,background=bg,surface=panel)){
 Scaffold(containerColor=bg,topBar={TopAppBar(title={Column{Text("KZ PRO MAPPER",fontWeight=FontWeight.Black,color=Color.White);Text("KEYBOARD • MOUSE • ANDROID",fontSize=10.sp,color=purple)}},colors=TopAppBarDefaults.topAppBarColors(containerColor=bg))}){pad->
 LazyColumn(Modifier.padding(pad).fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 item{Card(colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text("CENTRAL DE MAPEAMENTO",color=purple,fontWeight=FontWeight.Bold);Text("Transforme teclas em toques no jogo",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold);Text("Entrada por teclado e mouse Bluetooth ou USB/OTG reconhecidos pelo Android.",color=Color.LightGray,fontSize=12.sp)}}}
 item{Text("ATIVAÇÃO",color=purple,fontWeight=FontWeight.Bold)}
 item{Card(colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text("Serviço de acessibilidade",color=Color.White,fontWeight=FontWeight.SemiBold);Text("Ative o serviço KZ PRO nas configurações para receber teclas e executar gestos.",color=Color.LightGray,fontSize=12.sp);Button(onClick={ctx.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))},modifier=Modifier.fillMaxWidth()){Text("ABRIR ACESSIBILIDADE")};Text("ADB Wi-Fi e Shizuku ainda não estão integrados nesta versão.",color=Color(0xFFFFC66D),fontSize=11.sp)}}}
 item{Text("MAPA DE TECLAS",color=purple,fontWeight=FontWeight.Bold)}
 items(bindings){b->Card(colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(14.dp)){Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(b.name,color=Color.White,fontWeight=FontWeight.SemiBold);Text("Tecla: "+KeyEvent.keyCodeToString(b.key).removePrefix("KEYCODE_"),color=Color.LightGray,fontSize=11.sp);Text("Toque em: "+(b.x*100).toInt()+"% • "+(b.y*100).toInt()+"%",color=purple,fontSize=10.sp)};TextButton(onClick={val i=bindings.indexOf(b);if(i>=0)bindings[i]=Bind(b.name,if(b.key==KeyEvent.KEYCODE_J)KeyEvent.KEYCODE_K else if(b.key==KeyEvent.KEYCODE_SPACE)KeyEvent.KEYCODE_W else if(b.key==KeyEvent.KEYCODE_R)KeyEvent.KEYCODE_T else if(b.key==KeyEvent.KEYCODE_F)KeyEvent.KEYCODE_G else if(b.key==KeyEvent.KEYCODE_C)KeyEvent.KEYCODE_V else KeyEvent.KEYCODE_Q,b.x,b.y)}){Text("Trocar tecla")}};Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){TextButton(onClick={val i=bindings.indexOf(b);if(i>=0)bindings[i]=b.copy(x=(b.x-.05f).coerceAtLeast(.05f))}){Text("←")};TextButton(onClick={val i=bindings.indexOf(b);if(i>=0)bindings[i]=b.copy(x=(b.x+.05f).coerceAtMost(.95f))}){Text("→")};TextButton(onClick={val i=bindings.indexOf(b);if(i>=0)bindings[i]=b.copy(y=(b.y-.05f).coerceAtLeast(.05f))}){Text("↑")};TextButton(onClick={val i=bindings.indexOf(b);if(i>=0)bindings[i]=b.copy(y=(b.y+.05f).coerceAtMost(.95f))}){Text("↓")}}}}}
 item{Button(onClick={bindings.forEach{prefs.edit().putInt("key_"+it.name,it.key).putFloat("x_"+it.name,it.x).putFloat("y_"+it.name,it.y).apply()};note="Mapa salvo neste aparelho"},modifier=Modifier.fillMaxWidth()){Text("SALVAR MAPA")};Text(note,color=Color.LightGray,fontSize=11.sp)}
 item{Text("Protótipo funcional de teclas para toques posicionados. Mira contínua/movimento do mouse e ativação Shizuku/ADB ainda precisam de implementação e testes.",color=Color.Gray,fontSize=10.sp)}
 }}
 }}
}
