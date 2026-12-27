package com.g1quiz.app

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

open class ModernUi : AppCompatActivity() {
    protected lateinit var body: LinearLayout
    protected lateinit var footer: LinearLayout
    protected val blue = Color.rgb(36,87,214)
    protected val dark get() = resources.configuration.uiMode and 48 == 32
    protected val ink get() = if (dark) 0xFFF0F4FF.toInt() else 0xFF17233B.toInt()
    protected val muted get() = if (dark) 0xFFB9C6DF.toInt() else 0xFF53637D.toInt()
    protected val surface get() = if (dark) 0xFF233149.toInt() else Color.WHITE
    protected fun dp(n:Int) = (n * resources.displayMetrics.density + .5f).toInt()
    protected fun shape(color:Int, radius:Int=20) = GradientDrawable().apply { setColor(color); cornerRadius=dp(radius).toFloat() }
    protected fun screen(fixedFooter:Boolean=false) {
        val scroll=ScrollView(this).apply { isFillViewport=true; setBackgroundColor(if(dark) 0xFF101827.toInt() else 0xFFF3F6FC.toInt()) }
        body=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(20),dp(24),dp(20),dp(24)) }
        scroll.addView(body)
        if(fixedFooter){
            val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(if(dark) 0xFF101827.toInt() else 0xFFF3F6FC.toInt()) }
            root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
            footer=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(20),dp(4),dp(20),dp(12)); setBackgroundColor(surface) }
            root.addView(footer,LinearLayout.LayoutParams(-1,-2)); setContentView(root)
        } else setContentView(scroll)
    }
    protected fun add(v:android.view.View, parent:LinearLayout=body, gap:Int=10) {
        parent.addView(v,LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(gap) })
    }
    protected fun label(s:String,size:Int=16,bold:Boolean=false,color:Int=ink,parent:LinearLayout=body):TextView {
        return TextView(this).apply { text=s; textSize=size.toFloat(); setTextColor(color); if(bold) setTypeface(null,Typeface.BOLD); setLineSpacing(dp(3).toFloat(),1f); add(this,parent) }
    }
    protected fun card():LinearLayout = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; background=shape(surface); setPadding(dp(18),dp(12),dp(18),dp(18)); add(this) }
    protected fun button(s:String, parent:LinearLayout=body, secondary:Boolean=false, action:()->Unit):MaterialButton {
        return MaterialButton(this).apply { text=s; isAllCaps=false; textSize=16f; minimumHeight=dp(56); cornerRadius=dp(16); backgroundTintList=ColorStateList.valueOf(if(secondary) surface else blue); setTextColor(if(secondary) ink else Color.WHITE); setOnClickListener { action() }; add(this,parent) }
    }
    protected val prefs get() = getSharedPreferences("g1_v2",Context.MODE_PRIVATE)
}
