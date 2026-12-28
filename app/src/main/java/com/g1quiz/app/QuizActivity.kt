package com.g1quiz.app
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.activity.OnBackPressedCallback
import com.google.android.material.card.MaterialCardView
import com.g1quiz.app.data.QuestionRepository
import com.g1quiz.app.models.Question
import org.json.JSONArray
import org.json.JSONObject
import kotlin.concurrent.thread
import kotlin.random.Random
class QuizActivity:ModernUi(){
 private var questions=listOf<Question>();private var index=0;private var seed=0L;private var pending:String?=null;private val answers=mutableMapOf<Int,String>();private var loaded=false;private var finished=false
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);screen();label("Loading questions…",24,true)
  val resume=savedInstanceState!=null||intent.getBooleanExtra("resume",false);val length=intent.getIntExtra("length",0)
  thread{val result=runCatching{QuestionRepository.load(applicationContext)};runOnUiThread{if(isFinishing||isDestroyed)return@runOnUiThread
   result.fold(onSuccess={all->
    val restored=if(resume)prefs.getString("session_v4",null) else null
    if(restored!=null){runCatching{val o=JSONObject(restored);val ids=o.getJSONArray("ids");val map=all.associateBy{it.id};questions=(0 until ids.length()).mapNotNull{map[ids.getInt(it)]}.distinctBy{it.id};index=o.getInt("index");seed=o.getLong("seed");val a=o.getJSONObject("answers");a.keys().forEach{k->val id=k.toInt();val v=a.getString(k);if(questions.any{it.id==id&&v in it.options})answers[id]=v};pending=if(o.isNull("pending"))null else o.optString("pending").takeIf{v->questions.getOrNull(index)?.options?.contains(v)==true}}.onFailure{questions=emptyList();answers.clear();prefs.edit().remove("session_v4").apply()}}
    else{seed=Random.nextLong();val selected=when(length){-1->all.filter{it.id.toString() in prefs.getStringSet("saved",emptySet()).orEmpty()};-2->all.filter{it.id.toString() in prefs.getStringSet("mistakes",emptySet()).orEmpty()};else->all}.shuffled();questions=if(length>0)selected.take(length)else selected}
    if(questions.isEmpty()){screen();label("No questions available",24,true);button("Back"){finish()}}else{index=index.coerceIn(0,questions.lastIndex);loaded=true;persist();render()}
   },onFailure={screen();label("Unable to load questions",24,true);label(it.message.orEmpty());button("Back"){finish()}})
  }}
  onBackPressedDispatcher.addCallback(this,object:OnBackPressedCallback(true){override fun handleOnBackPressed(){if(!loaded){finish();return};AlertDialog.Builder(this@QuizActivity).setTitle("Leave quiz?").setMessage("Your progress is saved.").setNegativeButton("Continue",null).setPositiveButton("Save & exit"){_,_->finish()}.show()}})
 }
 private fun persist(){if(!loaded||finished)return;val a=JSONObject();answers.forEach{(k,v)->a.put(k.toString(),v)};val o=JSONObject().put("ids",JSONArray(questions.map{it.id})).put("index",index).put("seed",seed).put("pending",pending?:JSONObject.NULL).put("answers",a);prefs.edit().putString("session_v4",o.toString()).apply()}
 private fun render(keepScroll:Boolean=false){val y=if(keepScroll)scroll.scrollY else 0;screen(true);val q=questions[index];val selected=answers[q.id]
  label("PRACTICE  •  ${index+1} / ${questions.size}",13,true,muted)
  add(ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal).apply{max=questions.size;progress=answers.size;progressTintList=ColorStateList.valueOf(blue)})
  val c=card();label(q.question,22,true,ink,c);val res=resources.getIdentifier(q.image,"drawable",packageName)
  if(res!=0){val image=ImageView(this).apply{setImageResource(res);scaleType=ImageView.ScaleType.FIT_CENTER;contentDescription="Question illustration";setBackgroundColor(android.graphics.Color.WHITE)};c.addView(image,LinearLayout.LayoutParams(-1,dp(240)).apply{topMargin=dp(12)});image.setOnClickListener{val large=ImageView(this).apply{setImageResource(res);adjustViewBounds=true;setBackgroundColor(android.graphics.Color.WHITE);setPadding(dp(12),dp(12),dp(12),dp(12))};AlertDialog.Builder(this).setView(large).setPositiveButton("Close",null).show()}}
  label("CHOOSE YOUR ANSWER",12,true,muted)
  val positional=Regex("""\b(above|below|all of these|any of these|both [a-d]\b|[a-d] and [a-d]\b)""",RegexOption.IGNORE_CASE)
  val options=if(q.options.any{positional.containsMatchIn(it)})q.options else q.options.shuffled(Random(seed xor q.id.toLong()))
  options.forEachIndexed{i,option->val confirmed=selected!=null;val active=if(confirmed)selected==option else pending==option;val correct=confirmed&&option==q.answer;val incorrect=confirmed&&active&&!correct
   val accent=when{correct->if(dark)0xFF7DDCB0.toInt() else 0xFF16784B.toInt();incorrect->if(dark)0xFFFFA9AD.toInt() else 0xFFB92F3D.toInt();active->if(dark)0xFFADC9FF.toInt() else blue;else->muted}
   val fill=when{correct->if(dark)0xFF173D30.toInt() else 0xFFE1F4E9.toInt();incorrect->if(dark)0xFF522831.toInt() else 0xFFFCE5E5.toInt();active->if(dark)0xFF253B60.toInt() else 0xFFEAF0FF.toInt();else->surface}
   val card=MaterialCardView(this).apply{radius=dp(16).toFloat();cardElevation=0f;setCardBackgroundColor(fill);strokeColor=accent;strokeWidth=dp(if(active||correct)2 else 1);isClickable=!confirmed;isFocusable=true;isCheckable=true;isChecked=active;contentDescription="${'A'+i}. $option"+when{correct->", correct answer";incorrect->", incorrect answer";active->", selected";else->""}}
   val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=android.view.Gravity.CENTER_VERTICAL;setPadding(dp(14),dp(12),dp(14),dp(12));minimumHeight=dp(64)}
   row.addView(TextView(this).apply{text="${'A'+i}";textSize=16f;setTextColor(accent);gravity=android.view.Gravity.CENTER},LinearLayout.LayoutParams(dp(32),-2))
   row.addView(TextView(this).apply{text=option;textSize=16f;setTextColor(ink);setLineSpacing(dp(3).toFloat(),1f)},LinearLayout.LayoutParams(0,-2,1f).apply{marginStart=dp(8);marginEnd=dp(8)})
   row.addView(TextView(this).apply{text=when{correct->"✓";incorrect->"✗";active->"◉";else->"○"};textSize=22f;setTextColor(accent)},LinearLayout.LayoutParams(dp(28),-2));card.addView(row);add(card,gap=12);if(!confirmed)card.setOnClickListener{pending=option;persist();render(true)}
  }
  if(selected!=null)label(if(selected==q.answer)"Correct answer!" else "Incorrect. Review the highlighted answer.",16,true)
  val saved=prefs.getStringSet("saved",emptySet()).orEmpty().toMutableSet();button(if(q.id.toString() in saved)"Remove bookmark" else "Bookmark question",secondary=true){if(!saved.add(q.id.toString()))saved.remove(q.id.toString());prefs.edit().putStringSet("saved",saved).apply();render(true)}
  val next=button(if(selected==null)"Check answer" else if(index==questions.lastIndex)"Finish quiz" else "Next question",footer){if(selected==null){pending?.let{answers[q.id]=it};pending=null;persist();render(true)}else if(index==questions.lastIndex)complete()else{index++;pending=null;persist();render()}};next.isEnabled=selected!=null||pending!=null
  if(index>0)button("Previous question",secondary=true){index--;pending=null;persist();render()};button("Save & exit",secondary=true){finish()};button("End quiz",secondary=true){AlertDialog.Builder(this).setTitle("Finish this session?").setMessage("Unanswered questions are counted separately.").setNegativeButton("Continue",null).setPositiveButton("Finish"){_,_->complete()}.show()};if(keepScroll)scroll.post{scroll.scrollTo(0,y)}
 }
 private fun complete(){if(finished)return;finished=true;val correct=questions.count{answers[it.id]==it.answer};val wrong=answers.size-correct;val mistakes=prefs.getStringSet("mistakes",emptySet()).orEmpty().toMutableSet();questions.forEach{q->answers[q.id]?.let{if(it==q.answer)mistakes.remove(q.id.toString())else mistakes.add(q.id.toString())}};prefs.edit().remove("session_v4").putStringSet("mistakes",mistakes).putInt("sessions",prefs.getInt("sessions",0)+1).putInt("answered",prefs.getInt("answered",0)+answers.size).putInt("correct",prefs.getInt("correct",0)+correct).apply();startActivity(Intent(this,ResultActivity::class.java).putExtra("score",correct).putExtra("total",questions.size).putExtra("wrong",wrong));finish()}
}
