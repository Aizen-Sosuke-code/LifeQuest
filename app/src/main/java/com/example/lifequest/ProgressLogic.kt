package com.example.lifequest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DayStat(val day:String,val count:Int,val xp:Int,val coins:Int)
object ProgressLogic {
    fun date(offset:Int=0):String = SimpleDateFormat("yyyy-MM-dd",Locale.US).format(Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR,offset) }.time)
    fun streak(days:Set<String>):Int {
        var offset=if(date() in days) 0 else -1
        var count=0
        while(date(offset) in days) { count++; offset-- }
        return count
    }
    fun level(xp:Int)=xp/100+1
}
