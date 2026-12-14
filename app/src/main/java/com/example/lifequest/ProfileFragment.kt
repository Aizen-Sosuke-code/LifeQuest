package com.example.lifequest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
class ProfileFragment: Fragment(R.layout.fragment_profile) {
 override fun onViewCreated(view:View,savedInstanceState:Bundle?){ super.onViewCreated(view,savedInstanceState); val c=requireContext(); val page=view.findViewById<LinearLayout>(R.id.page); val prefs=c.getSharedPreferences("profile",0)
 val header=RelativeLayout(c);header.addView(UiHelper.text(c,"Profile",32f,R.color.purple,true));page.addView(header)
 val name=EditText(c).apply{hint="Player name";setText(prefs.getString("name","Player"));setSingleLine()}; page.addView(name)
 val avatars=arrayOf("🧙","🦊","🤖","🦸"); val avatar=Spinner(c).apply{adapter=ArrayAdapter(c,android.R.layout.simple_spinner_dropdown_item,avatars);setSelection(prefs.getInt("avatar",0).coerceIn(0,3))}; page.addView(avatar)
 page.addView(UiHelper.button(c,"Save profile").apply{setOnClickListener{val n=name.text.toString().trim();if(n.isBlank()||n.length>40){name.error="Enter 1–40 characters"}else{prefs.edit().putString("name",n).putInt("avatar",avatar.selectedItemPosition).apply();Toast.makeText(c,"Saved",Toast.LENGTH_SHORT).show()}}})
 DatabaseHelper(c).use{db-> val xp=db.getXp(); val level=ProgressLogic.level(xp); page.addView(UiHelper.text(c,"Level $level • ${if(level>=5) "Master" else if(level>=3) "Explorer" else "Beginner"}",22f,R.color.purple,true)); val count=db.history().sumOf{it.count}; val achievements=listOf("First quest" to (count>=1),"Level 5" to (level>=5),"1000 XP" to (xp>=1000),"7 day streak" to (db.streak()>=7),"First reward" to db.getPurchases().isNotEmpty()); val unlocked=prefs.getStringSet("achievements",emptySet())!!.toMutableSet(); achievements.filter{it.second}.forEach{unlocked.add(it.first)};prefs.edit().putStringSet("achievements",unlocked).apply(); page.addView(UiHelper.text(c,"Achievements",24f,bold=true)); achievements.forEach{(label,_)->page.addView(UiHelper.text(c,(if(label in unlocked) "🏆 " else "🔒 ")+label))}
 page.addView(UiHelper.button(c,"Share progress").apply{setOnClickListener{startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,"LifeQuest: Level $level, $xp XP")},"Share progress"))}}) }
 page.addView(Switch(c).apply{text="Dark mode";isChecked=prefs.getBoolean("dark",true);setOnCheckedChangeListener{_,checked->prefs.edit().putBoolean("dark",checked).apply();AppCompatDelegate.setDefaultNightMode(if(checked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO)}})
 page.addView(UiHelper.button(c,"Android developer website").apply{setOnClickListener{try{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://developer.android.com")))}catch(e:android.content.ActivityNotFoundException){Toast.makeText(c,"No browser installed",Toast.LENGTH_SHORT).show()}}})
 }
}
