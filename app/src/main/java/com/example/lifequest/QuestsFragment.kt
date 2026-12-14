package com.example.lifequest

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton

class QuestsFragment : Fragment(R.layout.fragment_quests) {

    private lateinit var db: DatabaseHelper
    private lateinit var container: androidx.recyclerview.widget.RecyclerView
    private lateinit var search: EditText

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        db = DatabaseHelper(requireContext())

        container = view.findViewById(R.id.questsList)
        search = view.findViewById(R.id.searchQuest)
        container.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())

        view.findViewById<MaterialButton>(
            R.id.btnAddQuest
        ).setOnClickListener {
            showQuestDialog()
        }

        search.doAfterTextChanged {
            showQuests(it.toString())
        }

        showQuests()
    }

    private fun showQuests(
        query: String = search.text.toString()
    ) {

        val context = requireContext()

        

        val quests = db.getQuests().filter {
            it.title.contains(query, ignoreCase = true)
        }

        val detail = childFragmentManager.findFragmentById(R.id.detailPane) as? QuestDetailFragment
        detail?.refresh()
        container.adapter = QuestAdapter(quests, { quest ->
            if (resources.configuration.smallestScreenWidthDp >= 600) {
                childFragmentManager.beginTransaction().replace(R.id.detailPane, QuestDetailFragment.create(quest.id)).addToBackStack(null).commit()
            } else startActivity(android.content.Intent(context,QuestDetailActivity::class.java).putExtra("id",quest.id))
        }, { quest -> showQuestDialog(quest) }, { quest ->
            AlertDialog.Builder(context).setTitle("Delete quest?").setMessage(quest.title).setNegativeButton("Cancel",null).setPositiveButton("Delete") { _,_ -> db.deleteQuest(quest.id);showQuests() }.show()
        }, { quest -> db.completeQuest(quest.id);showQuests() })
    }

    override fun onResume(){ super.onResume(); if(::search.isInitialized && view!=null) showQuests() }

    private fun showQuestDialog(
        quest: Quest? = null
    ) {

        val context = requireContext()

        val form = LinearLayout(context).apply {

            orientation = LinearLayout.VERTICAL

            val p = UiHelper.dp(context, 20)

            setPadding(p, p, p, p)
        }

        val title = EditText(context).apply {

            hint = "Quest name"

            setText(quest?.title ?: "")

            inputType = InputType.TYPE_CLASS_TEXT
        }

        val icon = EditText(context).apply {

            hint = "Emoji"

            setText(quest?.icon ?: "⚔️")
        }

        val xp = EditText(context).apply {

            hint = "XP"

            inputType = InputType.TYPE_CLASS_NUMBER

            setText(quest?.xp?.toString() ?: "50")
        }

        val coins = EditText(context).apply {

            hint = "Coins"

            inputType = InputType.TYPE_CLASS_NUMBER

            setText(quest?.coins?.toString() ?: "25")
        }

        form.addView(title)
        form.addView(icon)
        form.addView(xp)
        form.addView(coins)

        val dialog = AlertDialog.Builder(context)
            .setTitle(
                if (quest == null) {
                    "New quest"
                } else {
                    "Edit quest"
                }
            )
            .setView(form)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)
            .create()

        dialog.show()

        dialog.getButton(
            AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener {

            val name = title.text.toString().trim()
            val xpValue = xp.text.toString().toIntOrNull()
            val coinValue = coins.text.toString().toIntOrNull()

            if (
                name.isEmpty() ||
                xpValue == null ||
                coinValue == null ||
                xpValue !in 1..10000 ||
                coinValue !in 1..10000
            ) {

                Toast.makeText(
                    context,
                    "Enter valid values (1-10000)",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val emoji = icon.text.toString().ifBlank {
                "⚔️"
            }

            if (quest == null) {

                db.addQuest(
                    name,
                    emoji,
                    xpValue,
                    coinValue
                )

            } else {

                db.updateQuest(
                    quest.copy(
                        title = name,
                        icon = emoji,
                        xp = xpValue,
                        coins = coinValue
                    )
                )
            }

            showQuests()

            dialog.dismiss()
        }
    }

    override fun onDestroyView() {
        if (::db.isInitialized) db.close()
        super.onDestroyView()
    }
}