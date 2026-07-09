package com.chameleon.game.model

data class Player(
    val id: Int,
    val name: String,
    val score: Int = 0,
    val hasSeenRole: Boolean = false
)
