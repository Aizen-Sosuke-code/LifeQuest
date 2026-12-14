package com.example.lifequest
import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
class LifeQuestApp: Application() {
 override fun onCreate(){ super.onCreate(); AppCompatDelegate.setDefaultNightMode(if(getSharedPreferences("profile",0).getBoolean("dark",true)) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO) }
}
