package com.example.lifequest
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
class QuestDetailActivity:AppCompatActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContentView(R.layout.activity_detail);findViewById<View>(R.id.detailBack).setOnClickListener{finish()};if(savedInstanceState==null)supportFragmentManager.beginTransaction().add(R.id.detailPane,QuestDetailFragment.create(intent.getIntExtra("id",-1))).commit()}}
class QuestDetailFragment:Fragment(){companion object{fun create(id:Int)=QuestDetailFragment().apply{arguments=Bundle().apply{putInt("id",id)}}}
 override fun onCreateView(inflater:LayoutInflater,container:ViewGroup?,savedInstanceState:Bundle?):View{val c=requireContext();val root=LinearLayout(c).apply{orientation=LinearLayout.VERTICAL;setPadding(24,24,24,24);setBackgroundColor(c.getColor(R.color.background))};render(root);return root}
 fun refresh(){(view as? LinearLayout)?.let{render(it)}}
 private fun render(root:LinearLayout){val c=requireContext();root.removeAllViews();val q=DatabaseHelper(c).use{db->db.getQuests().find{it.id==arguments?.getInt("id")}};root.addView(UiHelper.text(c,q?.let{"${it.icon} ${it.title}"}?:"Quest unavailable",26f,R.color.purple,true));if(q!=null){root.addView(UiHelper.text(c,"${q.xp} XP • ${q.coins} Coins"));root.addView(UiHelper.text(c,if(q.completed)"Completed today" else "Pending today"));root.addView(UiHelper.text(c,"Daily mission: complete once per day to earn rewards."))}}
}
