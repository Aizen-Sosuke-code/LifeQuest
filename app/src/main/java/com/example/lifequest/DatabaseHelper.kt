package com.example.lifequest

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "lifequest.db", null, 2) {

    private val prefs = context.getSharedPreferences(
        "lifequest_data",
        Context.MODE_PRIVATE
    )

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL("""
            CREATE TABLE quests (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                icon TEXT NOT NULL,
                xp INTEGER NOT NULL,
                coins INTEGER NOT NULL,
                completed INTEGER DEFAULT 0
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE rewards (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                icon TEXT NOT NULL,
                price INTEGER NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE player (
                id INTEGER PRIMARY KEY,
                xp INTEGER DEFAULT 0,
                coins INTEGER DEFAULT 0
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE purchases (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                price INTEGER NOT NULL,
                purchased_at TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent())

        createHistory(db)
        val initialQuests = listOf(
            Quest(1, "Read a book", "📚", 30, 15),
            Quest(2, "Workout", "💪", 40, 20),
            Quest(3, "Learn programming", "💻", 60, 30),
            Quest(4, "Go to university", "🎓", 50, 25)
        )

        var totalXp = 0
        var totalCoins = 0

        for (quest in initialQuests) {

            val completed = prefs.getBoolean(
                "quest_${quest.id}", false
            )

            val values = ContentValues().apply {
                put("id", quest.id)
                put("title", quest.title)
                put("icon", quest.icon)
                put("xp", quest.xp)
                put("coins", quest.coins)
                put("completed", if (completed) 1 else 0)
            }

            db.insertOrThrow("quests", null, values)

            if (completed) {
                record(db, quest)
                totalXp += quest.xp
                totalCoins += quest.coins
            }
        }

        db.execSQL(
            "INSERT INTO player VALUES (1, ?, ?)",
            arrayOf<Any>(totalXp, totalCoins)
        )

        val rewards = listOf(
            Reward(0, "Play games - 1 hour", "🎮", 50),
            Reward(0, "Coffee break", "☕", 30),
            Reward(0, "Watch a movie", "🎬", 70),
            Reward(0, "Favorite food", "🍕", 100),
            Reward(0, "Rest day", "🏝️", 150)
        )

        for (reward in rewards) {

            val values = ContentValues().apply {
                put("title", reward.title)
                put("icon", reward.icon)
                put("price", reward.price)
            }

            db.insertOrThrow("rewards", null, values)
        }
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        if (oldVersion < 2) {
            createHistory(db)
            db.execSQL("INSERT INTO activity_log(day,quest_id,title,xp,coins) SELECT date('now','localtime'),id,title,xp,coins FROM quests WHERE completed=1")
        }
    }

    fun getQuests(): MutableList<Quest> {

        resetDaily()
        val list = mutableListOf<Quest>()

        readableDatabase.rawQuery(
            "SELECT * FROM quests ORDER BY id DESC",
            null
        ).use { cursor ->

            while (cursor.moveToNext()) {

                list.add(
                    Quest(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getInt(3),
                        cursor.getInt(4),
                        cursor.getInt(5) == 1
                    )
                )
            }
        }

        return list
    }

    fun addQuest(
        title: String,
        icon: String,
        xp: Int,
        coins: Int
    ) {

        val values = ContentValues().apply {
            put("title", title)
            put("icon", icon)
            put("xp", xp)
            put("coins", coins)
            put("completed", 0)
        }

        writableDatabase.insertOrThrow(
            "quests", null, values
        )
    }

    fun updateQuest(quest: Quest): Boolean {

        val values = ContentValues().apply {
            put("title", quest.title)
            put("icon", quest.icon)
            put("xp", quest.xp)
            put("coins", quest.coins)
        }

        return writableDatabase.update(
            "quests",
            values,
            "id = ? AND completed = 0",
            arrayOf(quest.id.toString())
        ) > 0
    }

    fun deleteQuest(id: Int): Boolean {

        return writableDatabase.delete(
            "quests",
            "id = ? AND completed = 0",
            arrayOf(id.toString())
        ) > 0
    }

    fun completeQuest(id: Int): Boolean {

        resetDaily()
        val db = writableDatabase
        db.beginTransaction()

        try {

            val quest = getQuests().find {
                it.id == id
            } ?: return false

            if (quest.completed) return false

            db.execSQL(
                "UPDATE quests SET completed = 1 WHERE id = ?",
                arrayOf<Any>(id)
            )

            db.execSQL(
                """
                UPDATE player
                SET xp = xp + ?, coins = coins + ?
                WHERE id = 1
                """.trimIndent(),
                arrayOf<Any>(quest.xp, quest.coins)
            )

            record(db, quest)
            db.setTransactionSuccessful()

            return true

        } finally {
            db.endTransaction()
        }
    }

    fun getXp(): Int {

        readableDatabase.rawQuery(
            "SELECT xp FROM player WHERE id = 1",
            null
        ).use {

            return if (it.moveToFirst()) {
                it.getInt(0)
            } else 0
        }
    }

    fun getCoins(): Int {

        readableDatabase.rawQuery(
            "SELECT coins FROM player WHERE id = 1",
            null
        ).use {

            return if (it.moveToFirst()) {
                it.getInt(0)
            } else 0
        }
    }

    fun getRewards(): MutableList<Reward> {

        val list = mutableListOf<Reward>()

        readableDatabase.rawQuery(
            "SELECT * FROM rewards ORDER BY id",
            null
        ).use { cursor ->

            while (cursor.moveToNext()) {

                list.add(
                    Reward(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getInt(3)
                    )
                )
            }
        }

        return list
    }

    fun addReward(
        title: String,
        icon: String,
        price: Int
    ) {

        val values = ContentValues().apply {
            put("title", title)
            put("icon", icon)
            put("price", price)
        }

        writableDatabase.insertOrThrow(
            "rewards", null, values
        )
    }

    fun buyReward(id: Int): Boolean {

        val db = writableDatabase

        db.beginTransaction()

        try {

            val reward = getRewards().find {
                it.id == id
            } ?: return false

            if (getCoins() < reward.price) {
                return false
            }

            db.execSQL(
                "UPDATE player SET coins = coins - ? WHERE id = 1",
                arrayOf<Any>(reward.price)
            )

            val values = ContentValues().apply {
                put("title", reward.title)
                put("price", reward.price)
            }

            db.insertOrThrow("purchases", null, values)

            db.setTransactionSuccessful()

            return true

        } finally {
            db.endTransaction()
        }
    }

    fun getPurchases(): List<String> {

        val list = mutableListOf<String>()

        readableDatabase.rawQuery(
            """
            SELECT title, price, purchased_at
            FROM purchases
            ORDER BY id DESC
            """.trimIndent(),
            null
        ).use { cursor ->

            while (cursor.moveToNext()) {

                list.add(
                    "${cursor.getString(0)} — " +
                            "${cursor.getInt(1)} Coins\n" +
                            cursor.getString(2)
                )
            }
        }

        return list
    }

    private fun createHistory(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE activity_log(day TEXT NOT NULL, quest_id INTEGER NOT NULL, title TEXT NOT NULL, xp INTEGER NOT NULL, coins INTEGER NOT NULL, PRIMARY KEY(day,quest_id))")
        db.execSQL("CREATE TABLE daily_state(id INTEGER PRIMARY KEY, day TEXT NOT NULL)")
        db.execSQL("INSERT INTO daily_state VALUES(1,date('now','localtime'))")
    }
    private fun record(db: SQLiteDatabase, q: Quest) {
        db.execSQL("INSERT INTO activity_log VALUES(date('now','localtime'),?,?,?,?)", arrayOf<Any>(q.id,q.title,q.xp,q.coins))
    }
    fun resetDaily() {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.execSQL("UPDATE quests SET completed=CASE WHEN EXISTS(SELECT 1 FROM activity_log WHERE quest_id=quests.id AND day=date('now','localtime')) THEN 1 ELSE 0 END WHERE EXISTS(SELECT 1 FROM daily_state WHERE day<>date('now','localtime'))")
            db.execSQL("UPDATE daily_state SET day=date('now','localtime') WHERE id=1")
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }
    fun history(): List<DayStat> {
        val result = mutableListOf<DayStat>()
        readableDatabase.rawQuery("SELECT day,COUNT(*),SUM(xp),SUM(coins) FROM activity_log GROUP BY day ORDER BY day DESC",null).use { c ->
            while(c.moveToNext()) result.add(DayStat(c.getString(0),c.getInt(1),c.getInt(2),c.getInt(3)))
        }
        return result
    }
    fun streak(): Int = ProgressLogic.streak(history().map { it.day }.toSet())
}
