package ai.aestaryn.voice
import android.speech.tts.*
import android.media.AudioFormat
import com.k2fsa.sherpa.onnx.*
import java.io.File
class VoiceService: TextToSpeechService() {
 @Volatile private var stopped=false
 private var engine: OfflineTts?=null
 override fun onGetLanguage()=arrayOf("rus","RUS","")
 override fun onIsLanguageAvailable(l:String,c:String,v:String)=if(l!="rus" && l!="ru") TextToSpeech.LANG_NOT_SUPPORTED else TextToSpeech.LANG_COUNTRY_AVAILABLE
 override fun onLoadLanguage(l:String,c:String,v:String)=onIsLanguageAvailable(l,c,v)
 override fun onStop(){stopped=true}
 private fun load():OfflineTts {
  engine?.let{return it}
  val root=File(filesDir,"voice")
  if(!File(root,"tokens.txt").exists()){
   fun copy(path:String,dst:File){val children=assets.list(path).orEmpty();if(children.isNotEmpty()){dst.mkdirs();children.forEach{copy("$path/$it",File(dst,it))}}else{dst.parentFile?.mkdirs();assets.open(path).use{src->dst.outputStream().use{src.copyTo(it)}}}}
   copy("voice",root)
  }
  val model=root.listFiles()?.firstOrNull{it.name.endsWith(".onnx")} ?: error("No model")
  val config=OfflineTtsConfig(model=OfflineTtsModelConfig(vits=OfflineTtsVitsModelConfig(model=model.absolutePath,tokens=File(root,"tokens.txt").absolutePath,dataDir=File(root,"espeak-ng-data").absolutePath),numThreads=2,debug=false,provider="cpu"))
  return OfflineTts(config=config).also{engine=it}
 }
 override fun onSynthesizeText(r:SynthesisRequest,c:SynthesisCallback){
  stopped=false
  try{
   val t=load()
   val audio=t.generate(text=r.charSequenceText.toString(),sid=0,speed=(r.speechRate/100f).coerceIn(0.5f,2f))
   if(stopped)return
   if(c.start(audio.sampleRate,AudioFormat.ENCODING_PCM_16BIT,1)!=TextToSpeech.SUCCESS)return
   val bytes=ByteArray(audio.samples.size*2)
   audio.samples.forEachIndexed{i,f->val s=(f.coerceIn(-1f,1f)*32767).toInt();bytes[i*2]=s.toByte();bytes[i*2+1]=(s shr 8).toByte()}
   var offset=0
   while(offset<bytes.size&&!stopped){val n=minOf(c.maxBufferSize,bytes.size-offset);if(c.audioAvailable(bytes,offset,n)!=TextToSpeech.SUCCESS)return;offset+=n}
   if(!stopped)c.done()
  }catch(e:Exception){android.util.Log.e("VoiceAI","Synthesis failed",e);c.error()}
 }
}
