package com.g1quiz.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatDelegate

class MainActivity : ModernUi() {
    override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState) }
    override fun onResume() {
        super.onResume()
        screen()
        label("ONTARIO  •  G1 PRACTICE",12,true,muted)
        label("G1 Quiz",36,true)
        label("Build confidence for your knowledge test.",16,false,muted)
        val stats=card()
        label("YOUR PROGRESS",12,true,muted,stats)
        val answered=prefs.getInt("answered",0)
        val correct=prefs.getInt("correct",0)
        label(if(answered==0) "Ready to begin?" else "${correct*100/answered}% accuracy",26,true,ink,stats)
        label("${prefs.getInt("sessions",0)} sessions  •  $answered answered",14,false,muted,stats)
        if(prefs.contains("session_v3")) button("Continue unfinished quiz"){ launch(0,true) }
        val practice=card()
        label("Practice quiz",23,true,ink,practice)
        label("Instant feedback. Learn at your own pace.",15,false,muted,practice)
        listOf(10,20,40,0).forEach { n -> button(if(n==0) "All questions" else "$n questions",practice,n!=20){ launch(n,false) } }
        val more=card()
        label("Review",22,true,ink,more)
        button("Saved questions",more,true){ launch(-1,false) }
        button("Review mistakes",more,true){ launch(-2,false) }
        button("Appearance",secondary=true){
            val choices=arrayOf("System","Light","Dark")
            androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Appearance").setItems(choices){_,i->
                val mode=listOf(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,AppCompatDelegate.MODE_NIGHT_NO,AppCompatDelegate.MODE_NIGHT_YES)[i]
                prefs.edit().putInt("theme",mode).apply(); AppCompatDelegate.setDefaultNightMode(mode)
            }.show()
        }
        button("Renjith Rajan • M4mallu@GitHub",secondary=true){
            startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/m4mallu/G1QuizApp")))
        }
    }
    private fun launch(n:Int,resume:Boolean){
        val go={ startActivity(Intent(this,QuizActivity::class.java).putExtra("length",n).putExtra("resume",resume)); Unit }
        if(!resume && prefs.contains("session_v3")) androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Start a new quiz?").setMessage("Your unfinished session will be replaced if questions are available.").setNegativeButton("Cancel",null).setPositiveButton("Start"){_,_->go()}.show() else go()
    }
}
