package com.example.lifequest
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import androidx.fragment.app.Fragment
class StatsFragment: Fragment(R.layout.fragment_stats) {
 override fun onResume(){ super.onResume(); val c=requireContext(); val page=requireView().findViewById<LinearLayout>(R.id.page); page.removeAllViews()
 DatabaseHelper(c).use { db ->
 val history=db.history(); val total=history.sumOf{it.count}; val max=history.maxOfOrNull{it.xp}?.coerceAtLeast(1)?:1
 page.addView(UiHelper.text(c,"Statistics",32f,R.color.purple,true))
 page.addView(UiHelper.text(c,"${db.getXp()} XP • ${db.getCoins()} Coins • $total completions"))
 page.addView(UiHelper.text(c,"Current streak: ${db.streak()} days",20f,R.color.gold,true))
 val card=UiHelper.card(c); card.addView(UiHelper.text(c,"Last 7 days",20f,bold=true))
 for(i in 6 downTo 0){ val day=ProgressLogic.date(-i); val stat=history.find{it.day==day}; card.addView(UiHelper.text(c,"$day   ${stat?.xp?:0} XP • ${stat?.count?:0} quests")); card.addView(ProgressBar(c,null,android.R.attr.progressBarStyleHorizontal).apply{this.max=max;progress=stat?.xp?:0}) }
 page.addView(card); page.addView(UiHelper.button(c,"Activity history").apply{setOnClickListener{startActivity(android.content.Intent(c,HistoryActivity::class.java))}})
 }
 }
}
