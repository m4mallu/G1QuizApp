package com.g1quiz.app
import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
class QuizApplication:Application(){
    override fun onCreate(){
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(getSharedPreferences("g1_v2",MODE_PRIVATE).getInt("theme",AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM))
    }
}
