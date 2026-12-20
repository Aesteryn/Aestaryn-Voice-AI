package ai.aestaryn.voice;
import android.speech.tts.*;import java.util.Locale;
public class VoiceService extends TextToSpeechService {
 protected String[] onGetLanguage(){return new String[]{"rus","RUS",""};}
 protected int onIsLanguageAvailable(String l,String c,String v){return TextToSpeech.LANG_MISSING_DATA;}
 protected int onLoadLanguage(String l,String c,String v){return onIsLanguageAvailable(l,c,v);}
 protected void onStop(){}
 protected void onSynthesizeText(SynthesisRequest r,SynthesisCallback c){c.error(TextToSpeech.ERROR_NOT_INSTALLED_YET);}
}