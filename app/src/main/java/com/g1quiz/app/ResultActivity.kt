package com.g1quiz.app
import android.content.Intent
import android.os.Bundle
class ResultActivity : ModernUi() {
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        val score=intent.getIntExtra("score",0)
        val total=intent.getIntExtra("total",0)
        val wrong=intent.getIntExtra("wrong",0)
        screen(); label("SESSION COMPLETE",12,true,muted); label("Your results",32,true)
        val c=card()
        label(if(total>0) "${score*100/total}%" else "0%",48,true,ink,c)
        label("$score of $total correct",20,true,ink,c)
        label("Correct: $score",18,false,ink,c)
        label("Incorrect: $wrong",18,false,ink,c)
        label("Unanswered: ${total-score-wrong}",18,false,ink,c)
        if(wrong>0)button("Review mistakes"){startActivity(Intent(this,QuizActivity::class.java).putExtra("length",-2));finish()}
        button("Try another quiz",secondary=true){startActivity(Intent(this,QuizActivity::class.java).putExtra("length",total));finish()}
        button("Back to home",secondary=true){finish()}
    }
}
