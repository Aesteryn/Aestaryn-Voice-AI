package ai.aestaryn.voice;
import android.app.*;import android.os.*;import android.content.*;import android.widget.*;import android.speech.tts.TextToSpeech;
public class MainActivity extends Activity {
 TextToSpeech tts; boolean ready;
 public void onCreate(Bundle b){super.onCreate(b); LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(32,64,32,32);setContentView(l);
 TextView title=new TextView(this);title.setText("Aestaryn Voice AI");title.setTextSize(28);l.addView(title);
 EditText input=new EditText(this);input.setText("Привет! Проверка синтеза речи.");l.addView(input);
 Button play=new Button(this);play.setText("Прослушать");l.addView(play);play.setOnClickListener(v->{if(ready)tts.speak(input.getText().toString(),0,null,"test");else Toast.makeText(this,"Движок не готов",0).show();});
 Button settings=new Button(this);settings.setText("Системные настройки TTS");l.addView(settings);settings.setOnClickListener(v->{try{startActivity(new Intent("com.android.settings.TTS_SETTINGS"));}catch(Exception e){startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));}});
 tts=new TextToSpeech(this,status->{ready=status==TextToSpeech.SUCCESS;},getPackageName());}
 protected void onDestroy(){if(tts!=null)tts.shutdown();super.onDestroy();}
}