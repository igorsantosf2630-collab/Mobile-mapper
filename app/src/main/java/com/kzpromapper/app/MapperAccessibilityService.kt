package com.kzpromapper.app
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
class MapperAccessibilityService:AccessibilityService(){
 override fun onAccessibilityEvent(event:AccessibilityEvent?){}
 override fun onInterrupt(){}
 override fun onKeyEvent(event:KeyEvent):Boolean{
  if(event.action!=KeyEvent.ACTION_DOWN||event.repeatCount>0)return false
  val p=getSharedPreferences("kz_mapper",MODE_PRIVATE)
  val names=listOf("Atirar","Pular","Agachar","Recarregar","Interagir","Habilidade")
  val name=names.firstOrNull{p.getInt("key_"+it,defaultKey(it))==event.keyCode}?:return false
  val dm=resources.displayMetrics
  val x=p.getFloat("x_"+name,defaultX(name))*dm.widthPixels
  val y=p.getFloat("y_"+name,defaultY(name))*dm.heightPixels
  if (Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
   try {
    val process=Shizuku.newProcess(arrayOf("input","tap",x.toInt().toString(),y.toInt().toString()),null,null)
    Thread { try { process.waitFor() } catch (_: Exception) {} }.start()
    return true
   } catch (_: Exception) {}
  }
  val path=Path().apply{moveTo(x,y)}
  val gesture=GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path,0,55)).build()
  dispatchGesture(gesture,null,null);return true
 }
 private fun defaultKey(n:String)=when(n){"Atirar"->KeyEvent.KEYCODE_J;"Pular"->KeyEvent.KEYCODE_SPACE;"Agachar"->KeyEvent.KEYCODE_C;"Recarregar"->KeyEvent.KEYCODE_R;"Interagir"->KeyEvent.KEYCODE_F;else->KeyEvent.KEYCODE_E}
 private fun defaultX(n:String)=when(n){"Atirar"->.86f;"Pular"->.88f;"Agachar"->.78f;"Recarregar"->.68f;"Interagir"->.55f;else->.72f}
 private fun defaultY(n:String)=when(n){"Atirar"->.72f;"Pular"->.48f;"Agachar"->.82f;"Recarregar"->.76f;"Interagir"->.72f;else->.58f}
}