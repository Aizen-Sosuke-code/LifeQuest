package com.example.lifequest
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
class QuestAdapter(private val items:List<Quest>,private val detail:(Quest)->Unit,private val edit:(Quest)->Unit,private val delete:(Quest)->Unit,private val complete:(Quest)->Unit):RecyclerView.Adapter<QuestAdapter.Holder>(){
 class Holder(val card:MaterialCardView,val body:LinearLayout):RecyclerView.ViewHolder(card)
 override fun onCreateViewHolder(parent:ViewGroup,viewType:Int):Holder{val c=parent.context;val card=MaterialCardView(c).apply{layoutParams=RecyclerView.LayoutParams(-1,-2).apply{bottomMargin=UiHelper.dp(c,12)};radius=UiHelper.dp(c,16).toFloat();setCardBackgroundColor(c.getColor(R.color.card_color))};val body=LinearLayout(c).apply{orientation=LinearLayout.VERTICAL;val p=UiHelper.dp(c,14);setPadding(p,p,p,p)};card.addView(body);return Holder(card,body)}
 override fun getItemCount()=items.size
 override fun onBindViewHolder(h:Holder,position:Int){val q=items[position];val c=h.body.context;h.body.removeAllViews();h.body.addView(UiHelper.text(c,"${q.icon} ${q.title}",20f,bold=true));h.body.addView(UiHelper.text(c,"+${q.xp} XP • +${q.coins} Coins",14f,R.color.purple));h.card.setOnClickListener{detail(q)};h.body.addView(UiHelper.button(c,"Details").apply{setOnClickListener{detail(q)}});if(q.completed)h.body.addView(UiHelper.text(c,"✓ Completed",14f,R.color.green))else{listOf("Complete" to complete,"Edit" to edit,"Delete" to delete).forEach{(label,action)->h.body.addView(UiHelper.button(c,label).apply{setOnClickListener{action(q)}})}}}
}
