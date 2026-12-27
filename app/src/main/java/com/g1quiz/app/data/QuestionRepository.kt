package com.g1quiz.app.data
import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.g1quiz.app.models.Question
object QuestionRepository {
    @Volatile private var cached:List<Question>?=null
    @Synchronized fun loadQuestions(context:Context):List<Question> {
        cached?.let{return it}
        val type=object:TypeToken<List<Question>>(){}.type
        val parsed:List<Question> = context.assets.open("questions.json").bufferedReader().use { Gson().fromJson(it,type) }
        return parsed.filter { !it.needsReview && it.options.size>=2 && it.options.contains(it.answer) && it.options.distinct().size==it.options.size }.distinctBy { it.id }.also { cached=it }
    }
}
