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
                    val restored=if(resume) prefs.getString("session",null) else null
                    if(restored!=null) {
                        try {
                            val obj=JSONObject(restored); val ids=obj.getJSONArray("ids")
                            val byId=all.associateBy{it.id}
                            questions=(0 until ids.length()).mapNotNull{byId[ids.getInt(it)]}
                            index=obj.getInt("index")
                            val a=obj.getJSONObject("answers")
                            a.keys().forEach { key -> answers[key.toInt()]=a.getString(key) }
                        } catch(e:Exception){ questions=emptyList() }
                    } else {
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
        val obj=JSONObject().put("ids",JSONArray(questions.map{it.id})).put("index",index)
        val a=JSONObject(); answers.forEach{(k,v)->a.put(k.toString(),v)}
        obj.put("answers",a); prefs.edit().putString("session",obj.toString()).apply()
    }
    private fun render(){
        screen()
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
        q.options.forEachIndexed{i,option->
            val b=button("${('A'+i)}.  $option",secondary=true){
                if(!answers.containsKey(q.id)){answers[q.id]=option; persist(); render()}
            }
            b.gravity=android.view.Gravity.START or android.view.Gravity.CENTER_VERTICAL
            if(selected!=null){
                b.isClickable=false
                if(option==q.answer || option==selected){
                    b.backgroundTintList=ColorStateList.valueOf(if(option==q.answer) 0xFF16784B.toInt() else 0xFFB92F3D.toInt())
                    b.setTextColor(Color.WHITE)
                    b.text=(if(option==q.answer) "✓  " else "✗  ")+b.text
                }
            }
        }
        if(selected!=null) label(if(selected==q.answer) "Correct answer!" else "Incorrect. Review the highlighted answer.",16,true)
        val saved=prefs.getStringSet("saved",emptySet())!!.toMutableSet()
        button(if(saved.contains(q.id.toString())) "Remove bookmark" else "Bookmark question",secondary=true){
            if(!saved.add(q.id.toString()))saved.remove(q.id.toString())
            prefs.edit().putStringSet("saved",saved).apply(); render()
        }
        val next=button(if(index==questions.lastIndex) "Finish quiz" else "Next question"){
            if(index==questions.lastIndex) complete() else {index++;persist();render()}
        }
        next.isEnabled=selected!=null
        if(index>0) button("Previous question",secondary=true){index--;persist();render()}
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
        prefs.edit().remove("session").putStringSet("mistakes",mistakes).putInt("sessions",prefs.getInt("sessions",0)+1).putInt("answered",prefs.getInt("answered",0)+answers.size).putInt("correct",prefs.getInt("correct",0)+correct).apply()
        startActivity(Intent(this,ResultActivity::class.java).putExtra("score",correct).putExtra("total",questions.size).putExtra("wrong",wrong));finish()
    }
}
