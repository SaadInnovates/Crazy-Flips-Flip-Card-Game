package com.example.memorygame

data class CardModel(
    val id: Int,
    val image: Int,
    val isFlipped: Boolean = false,
    val isMatched: Boolean = false
)