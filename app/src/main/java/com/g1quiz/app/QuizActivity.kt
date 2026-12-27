package com.g1quiz.app

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import android.widget.ProgressBar
import androidx.appcompat.app.AlertDialog
import com.g1quiz.app.data.QuestionRepository
import com.g1quiz.app.models.Question
import org.json.JSONObject
import org.json.JSONArray
import kotlin.concurrent.thread

class QuizActivity : ModernUi() {
    private var questions=listOf<Question>()
    private var index=0
    private val answers=mutableMapOf<Int,String>()
    private var finished=false
    private var pending:String?=null
    private var seed=0L
    private var loaded=false
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        screen(); label("Loading questions…",24,true)
        val resume=savedInstanceState!=null || intent.getBooleanExtra("resume",false)
        val length=intent.getIntExtra("length",0)
        thread {
            val result=runCatching { QuestionRepository.loadQuestions(applicationContext) }
            runOnUiThread {
                if(isFinishing || isDestroyed) return@runOnUiThread
                result.fold(onSuccess={ all ->
                    val restored=if(resume) prefs.getString("session_v3",null) else null
                    if(restored!=null) {
                        try {
                            val obj=JSONObject(restored); val ids=obj.getJSONArray("ids")
                            seed=obj.optLong("seed",0L)
                            pending=if(obj.isNull("pending")) null else obj.optString("pending")
                            val byId=all.associateBy{it.id}
                            questions=(0 until ids.length()).mapNotNull{byId[ids.getInt(it)]}
                            index=obj.getInt("index")
                            val a=obj.getJSONObject("answers")
                            a.keys().forEach { key -> answers[key.toInt()]=a.getString(key) }
                        } catch(e:Exception){ questions=emptyList() }
                    } else {
                        seed=kotlin.random.Random.nextLong()
                        val selected=when(length){
                            -1->all.filter{prefs.getStringSet("saved",emptySet())!!.contains(it.id.toString())}
                            -2->all.filter{prefs.getStringSet("mistakes",emptySet())!!.contains(it.id.toString())}
                            else->all
                        }.shuffled()
                        questions=if(length>0) selected.take(length) else selected
                    }
                    if(questions.isEmpty()){ screen(); label("No questions available",24,true); button("Back"){finish()}; return@fold }
                    index=index.coerceIn(0,questions.lastIndex)
                    loaded=true; persist(); render()
                },onFailure={screen(); label("Unable to load questions",24,true); button("Back"){finish()}})
            }
        }
        onBackPressedDispatcher.addCallback(this,object:androidx.activity.OnBackPressedCallback(true){
            override fun handleOnBackPressed(){ if(!loaded){finish();return}; AlertDialog.Builder(this@QuizActivity).setTitle("Leave quiz?").setMessage("Your progress is saved.").setNegativeButton("Continue",null).setPositiveButton("Save & exit"){_,_->finish()}.show() }
        })
    }
    private fun persist(){
        if(!loaded || finished)return
        val obj=JSONObject().put("ids",JSONArray(questions.map{it.id})).put("index",index).put("seed",seed).put("pending",pending ?: JSONObject.NULL)
        val a=JSONObject(); answers.forEach{(k,v)->a.put(k.toString(),v)}
        obj.put("answers",a); prefs.edit().putString("session_v3",obj.toString()).apply()
    }
    private fun render(){
        screen(true)
        val q=questions[index]; val selected=answers[q.id]
        label("PRACTICE  •  ${index+1} / ${questions.size}",13,true,muted)
        val progress=ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal).apply{max=questions.size; progress=answers.size; progressTintList=ColorStateList.valueOf(blue)}
        add(progress)
        val c=card(); label(q.questionText.orEmpty(),22,true,ink,c)
        val res=q.image?.let{resources.getIdentifier(it,"drawable",packageName)}?:0
        if(res!=0){
            val image=ImageView(this).apply{setImageResource(res); adjustViewBounds=true; scaleType=ImageView.ScaleType.FIT_CENTER; contentDescription="Road sign illustration"; maxHeight=dp(240)}
            add(image,c)
            image.setOnClickListener{
                val large=ImageView(this).apply{setImageResource(res); adjustViewBounds=true; setPadding(dp(12),dp(12),dp(12),dp(12))}
                AlertDialog.Builder(this).setView(large).setPositiveButton("Close",null).show()
            }
        }
        label("CHOOSE YOUR ANSWER",12,true,muted)
        val positional=Regex("""\b(above|below|all of these|any of these|both [a-d]\b|[a-d] and [a-d]\b)""",RegexOption.IGNORE_CASE)
        val options=if(q.options.any{positional.containsMatchIn(it)}) q.options else q.options.shuffled(kotlin.random.Random(seed xor q.id.toLong()))
        options.forEachIndexed { i, option ->
            val confirmed=selected!=null
            val active=if(confirmed) selected==option else pending==option
            val correct=confirmed && option==q.answer
            val incorrect=confirmed && active && !correct
            val accent=when { correct->0xFF16784B.toInt(); incorrect->0xFFB92F3D.toInt(); active->if(dark) 0xFFADC9FF.toInt() else blue; else->muted }
            val fill=when { correct->if(dark) 0xFF173D30.toInt() else 0xFFE1F4E9.toInt(); incorrect->if(dark) 0xFF522831.toInt() else 0xFFFCE5E5.toInt(); active->if(dark) 0xFF253B60.toInt() else 0xFFEAF0FF.toInt(); else->surface }
            val card=com.google.android.material.card.MaterialCardView(this).apply {
                radius=dp(16).toFloat(); cardElevation=0f; setCardBackgroundColor(fill)
                strokeColor=accent; strokeWidth=dp(if(active || correct) 2 else 1)
                isClickable=!confirmed; isFocusable=true; isCheckable=true; isChecked=active
                minimumHeight=dp(64)
                contentDescription="${('A'+i)}. $option" + when { correct->", correct answer"; incorrect->", incorrect answer"; active->", selected"; else->"" }
            }
            val row=android.widget.LinearLayout(this).apply { orientation=android.widget.LinearLayout.HORIZONTAL; gravity=android.view.Gravity.CENTER_VERTICAL; setPadding(dp(14),dp(12),dp(14),dp(12)); minimumHeight=dp(64) }
            val letter=android.widget.TextView(this).apply { text="${('A'+i)}"; textSize=16f; setTextColor(accent); gravity=android.view.Gravity.CENTER; setTypeface(null,android.graphics.Typeface.BOLD) }
            row.addView(letter,android.widget.LinearLayout.LayoutParams(dp(32),-2))
            val answer=android.widget.TextView(this).apply { text=option; textSize=16f; setTextColor(ink); gravity=android.view.Gravity.START; setLineSpacing(dp(3).toFloat(),1f) }
            row.addView(answer,android.widget.LinearLayout.LayoutParams(0,-2,1f).apply{marginStart=dp(8);marginEnd=dp(8)})
            val indicator=android.widget.TextView(this).apply { text=when{correct->"✓";incorrect->"✗";active->"◉";else->"○"}; textSize=22f; setTextColor(accent); gravity=android.view.Gravity.CENTER }
            row.addView(indicator,android.widget.LinearLayout.LayoutParams(dp(28),-2))
            card.addView(row); add(card,gap=12)
            if(!confirmed) card.setOnClickListener { pending=option; persist(); render() }
        }
        if(selected!=null) label(if(selected==q.answer) "Correct answer!" else "Incorrect. Review the highlighted answer.",16,true)
        val saved=prefs.getStringSet("saved",emptySet())!!.toMutableSet()
        button(if(saved.contains(q.id.toString())) "Remove bookmark" else "Bookmark question",secondary=true){
            if(!saved.add(q.id.toString()))saved.remove(q.id.toString())
            prefs.edit().putStringSet("saved",saved).apply(); render()
        }
        val next=button(if(selected==null) "Check answer" else if(index==questions.lastIndex) "Finish quiz" else "Next question",footer){
            if(selected==null){
                pending?.let { answers[q.id]=it }; pending=null; persist(); render()
            } else if(index==questions.lastIndex) complete() else { index++; pending=null; persist(); render() }
        }
        next.isEnabled=selected!=null || pending!=null
        if(index>0) button("Previous question",secondary=true){index--;pending=null;persist();render()}
        button("Save & exit",secondary=true){finish()}
        button("End quiz",secondary=true){AlertDialog.Builder(this).setTitle("Finish this session?").setMessage("Unanswered questions will be counted separately.").setNegativeButton("Continue",null).setPositiveButton("Finish"){_,_->complete()}.show()}
    }
    private fun complete(){
        if(finished)return
        finished=true
        val correct=questions.count{answers[it.id]==it.answer}
        val wrong=answers.size-correct
        val mistakes=prefs.getStringSet("mistakes",emptySet())!!.toMutableSet()
        questions.forEach{q-> answers[q.id]?.let{if(it==q.answer)mistakes.remove(q.id.toString())else mistakes.add(q.id.toString())}}
        prefs.edit().remove("session_v3").putStringSet("mistakes",mistakes).putInt("sessions",prefs.getInt("sessions",0)+1).putInt("answered",prefs.getInt("answered",0)+answers.size).putInt("correct",prefs.getInt("correct",0)+correct).apply()
        startActivity(Intent(this,ResultActivity::class.java).putExtra("score",correct).putExtra("total",questions.size).putExtra("wrong",wrong));finish()
    }
}
