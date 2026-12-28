package com.g1quiz.app.data
import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.g1quiz.app.models.Question
object QuestionRepository{
 @Volatile private var cached:List<Question>?=null
 @Synchronized fun load(context:Context):List<Question>{
  cached?.let{return it}
  val type=object:TypeToken<List<Question>>(){}.type
  val list:List<Question> = context.assets.open("questions.json").bufferedReader().use{Gson().fromJson(it,type)}
  require(list.size==133 && list.map{it.id}.toSet().size==133 && list.all{it.question.isNotBlank() && it.options.size==4 && it.options.toSet().size==4 && it.answer in it.options && context.resources.getIdentifier(it.image,"drawable",context.packageName)!=0}){"Invalid question database"}
  cached=list;return list
 }
}
