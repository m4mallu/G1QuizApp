package com.g1quiz.app
import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
class MainActivity:ModernUi(){
 override fun onResume(){super.onResume();screen()
  label("ONTARIO  •  G1 PRACTICE",12,true,muted);label("G1 Quiz",36,true);label("Build confidence for your knowledge test.",16,false,muted)
  val c=card();label("YOUR PROGRESS",12,true,muted,c);val n=prefs.getInt("answered",0);val correct=prefs.getInt("correct",0)
  label(if(n==0)"Ready to begin?" else "${correct*100/n}% accuracy",26,true,ink,c);label("${prefs.getInt("sessions",0)} sessions  •  $n answered",14,false,muted,c)
  if(prefs.contains("session_v4"))button("Continue unfinished quiz"){launch(0,true)}
  val p=card();label("Practice quiz",23,true,ink,p);label("Instant feedback. Learn at your own pace.",15,false,muted,p)
  listOf(10,20,40,0).forEach{nq->button(if(nq==0)"All 133 questions" else "$nq questions",p,nq!=20){launch(nq,false)}}
  val review=card();label("Review",22,true,ink,review);button("Saved questions",review,true){launch(-1,false)};button("Review mistakes",review,true){launch(-2,false)}
  button("Appearance",secondary=true){AlertDialog.Builder(this).setTitle("Appearance").setItems(arrayOf("System","Light","Dark")){_,i->val mode=listOf(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,AppCompatDelegate.MODE_NIGHT_NO,AppCompatDelegate.MODE_NIGHT_YES)[i];prefs.edit().putInt("theme",mode).apply();AppCompatDelegate.setDefaultNightMode(mode)}.show()}
  button("Renjith Rajan • M4mallu@GitHub",secondary=true){runCatching{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/m4mallu/G1QuizApp")))}}
 }
 private fun launch(n:Int,resume:Boolean){val go={startActivity(Intent(this,QuizActivity::class.java).putExtra("length",n).putExtra("resume",resume));Unit};if(!resume&&prefs.contains("session_v4"))AlertDialog.Builder(this).setTitle("Start a new quiz?").setMessage("An available new session replaces your unfinished session.").setNegativeButton("Cancel",null).setPositiveButton("Start"){_,_->go()}.show() else go()}
}
