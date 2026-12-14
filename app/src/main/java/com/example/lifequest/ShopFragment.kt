package com.example.lifequest

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton

class ShopFragment : Fragment(R.layout.fragment_shop) {

    private lateinit var db: DatabaseHelper
    private lateinit var balance: TextView
    private lateinit var container: LinearLayout

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        db = DatabaseHelper(requireContext())

        balance = view.findViewById(R.id.shopBalance)

        container = view.findViewById(R.id.rewardsList)

        view.findViewById<MaterialButton>(
            R.id.btnAddReward
        ).setOnClickListener {
            showAddReward()
        }

        view.findViewById<MaterialButton>(
            R.id.btnHistory
        ).setOnClickListener {
            showHistory()
        }

        showRewards()
    }

    override fun onResume(){super.onResume();if(::db.isInitialized && view!=null)showRewards()}

    private fun showRewards() {

        val context = requireContext()

        val coins = db.getCoins()

        balance.text = "🪙 $coins Coins"

        container.removeAllViews()

        for (reward in db.getRewards()) {

            val card = UiHelper.card(context)

            card.addView(
                UiHelper.text(
                    context,
                    "${reward.icon} ${reward.title}",
                    20f,
                    bold = true
                )
            )

            card.addView(
                UiHelper.text(
                    context,
                    "${reward.price} Coins",
                    16f,
                    R.color.gold
                )
            )

            val button = UiHelper.button(
                context,
                if (coins >= reward.price) {
                    "Buy reward"
                } else {
                    "Not enough coins"
                }
            )

            button.isEnabled = coins >= reward.price

            button.setOnClickListener {

                AlertDialog.Builder(context)
                    .setTitle("Buy reward?")
                    .setMessage(
                        "${reward.title}\n" +
                                "Price: ${reward.price} Coins"
                    )
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Buy") { _, _ ->

                        if (db.buyReward(reward.id)) {

                            Toast.makeText(
                                context,
                                "Reward unlocked!",
                                Toast.LENGTH_SHORT
                            ).show()

                        } else {

                            Toast.makeText(
                                context,
                                "Not enough coins",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        showRewards()
                    }
                    .show()
            }

            card.addView(button)

            container.addView(card)
        }
    }

    private fun showAddReward() {

        val context = requireContext()

        val form = LinearLayout(context).apply {

            orientation = LinearLayout.VERTICAL

            val p = UiHelper.dp(context, 20)

            setPadding(p, p, p, p)
        }

        val title = EditText(context).apply {
            hint = "Reward name"
        }

        val icon = EditText(context).apply {
            hint = "Emoji"
            setText("🎁")
        }

        val price = EditText(context).apply {

            hint = "Price in coins"

            inputType = InputType.TYPE_CLASS_NUMBER
        }

        form.addView(title)
        form.addView(icon)
        form.addView(price)

        val dialog = AlertDialog.Builder(context)
            .setTitle("Create reward")
            .setView(form)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)
            .create()

        dialog.show()

        dialog.getButton(
            AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener {

            val name = title.text.toString().trim()

            val cost = price.text.toString().toIntOrNull()

            if (
                name.isEmpty() ||
                cost == null ||
                cost !in 1..100000
            ) {

                Toast.makeText(
                    context,
                    "Enter a valid name and price",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            db.addReward(
                name,
                icon.text.toString().ifBlank { "🎁" },
                cost
            )

            showRewards()

            dialog.dismiss()
        }
    }

    private fun showHistory() {

        val history = db.getPurchases()

        if (history.isEmpty()) {

            AlertDialog.Builder(requireContext())
                .setTitle("Purchase history")
                .setMessage("No purchases yet")
                .setPositiveButton("OK", null)
                .show()

        } else {

            AlertDialog.Builder(requireContext())
                .setTitle("Purchase history")
                .setItems(history.toTypedArray(), null)
                .setPositiveButton("Close", null)
                .show()
        }
    }

    override fun onDestroyView() {
        if (::db.isInitialized) db.close()
        super.onDestroyView()
    }
}