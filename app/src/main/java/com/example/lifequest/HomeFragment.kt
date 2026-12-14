package com.example.lifequest

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var db: DatabaseHelper

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        db = DatabaseHelper(requireContext())

        refresh()
    }

    override fun onResume() {
        super.onResume()

        if (::db.isInitialized && view != null) {
            refresh()
        }
    }

    private fun refresh() {

        val root = requireView()
        val context = requireContext()

        val xp = db.getXp()
        val coins = db.getCoins()
        val level = xp / 100 + 1

        val quests = db.getQuests()

        root.findViewById<TextView>(
            R.id.tvLevel
        ).text = "Level $level"

        root.findViewById<TextView>(
            R.id.tvXp
        ).text = "${xp % 100} / 100 XP"

        root.findViewById<TextView>(
            R.id.tvCoins
        ).text = "🪙 $coins Coins"

        root.findViewById<TextView>(
            R.id.tvTotalXp
        ).text = "$xp Total XP"

        root.findViewById<ProgressBar>(
            R.id.xpProgress
        ).progress = xp % 100

        root.findViewById<TextView>(
            R.id.tvCompleted
        ).text = "Completed: " +
                "${quests.count { it.completed }} / ${quests.size}"

        val container = root.findViewById<LinearLayout>(
            R.id.questContainer
        )

        container.removeAllViews()

        for (quest in quests) {

            val card = UiHelper.card(context)

            card.addView(
                UiHelper.text(
                    context,
                    "${quest.icon} ${quest.title}",
                    18f,
                    bold = true
                )
            )

            card.addView(
                UiHelper.text(
                    context,
                    "+${quest.xp} XP • +${quest.coins} Coins",
                    13f,
                    R.color.purple
                )
            )

            val button = UiHelper.button(
                context,
                if (quest.completed) {
                    "✓ Completed"
                } else {
                    "Complete quest"
                }
            )

            button.isEnabled = !quest.completed

            button.setOnClickListener {

                val oldLevel = db.getXp() / 100 + 1

                if (db.completeQuest(quest.id)) {

                    val newLevel = db.getXp() / 100 + 1

                    val message = if (newLevel > oldLevel) {
                        "LEVEL UP! Level $newLevel"
                    } else {
                        "+${quest.xp} XP, +${quest.coins} Coins"
                    }

                    Toast.makeText(
                        context,
                        message,
                        Toast.LENGTH_SHORT
                    ).show()
                }

                refresh()
            }

            card.addView(button)
            container.addView(card)
        }
    }

    override fun onDestroyView() {
        if (::db.isInitialized) db.close()
        super.onDestroyView()
    }
}