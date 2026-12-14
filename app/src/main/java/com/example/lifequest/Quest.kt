package com.example.lifequest

data class Quest(
    val id: Int,
    val title: String,
    val icon: String,
    val xp: Int,
    val coins: Int,
    var completed: Boolean = false
)