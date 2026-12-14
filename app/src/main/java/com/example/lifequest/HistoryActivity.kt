package com.example.lifequest
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
class HistoryActivity:AppCompatActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState); val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(24,48,24,24);setBackgroundColor(getColor(R.color.background))};root.addView(UiHelper.button(this,"Back").apply{setOnClickListener{finish()}});root.addView(UiHelper.text(this,"Activity history",28f,R.color.purple,true));val data=DatabaseHelper(this).use{it.history()};val list=ListView(this);list.adapter=HistoryAdapter(data);root.addView(list,LinearLayout.LayoutParams(-1,0,1f));list.setOnItemClickListener{_,_,i,_->val d=data[i];androidx.appcompat.app.AlertDialog.Builder(this).setTitle(d.day).setMessage("${d.count} quests\n${d.xp} XP\n${d.coins} Coins earned").setPositiveButton("OK",null).show()};setContentView(root)}
 class HistoryAdapter(private val data:List<DayStat>):BaseAdapter(){override fun getCount()=data.size;override fun getItem(position:Int)=data[position];override fun getItemId(position:Int)=position.toLong();override fun getView(position:Int,convertView:View?,parent:ViewGroup):View {val d=getItem(position);return (convertView as? TextView?:UiHelper.text(parent.context,"",18f)).apply{text="📅 ${d.day} • ${d.count} quests • ${d.xp} XP";setPadding(16,24,16,24)}}}
}
