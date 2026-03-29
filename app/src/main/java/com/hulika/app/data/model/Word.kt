package com.hulika.app.data.model

data class Word(
    val display: String,
    val english: String,
    val tagalog: String,
    val category: String = "",
    val categoryIcon: String = ""
)

data class WordCategory(
    val id: String,
    val name: String,
    val nameEn: String,
    val icon: String,
    val words: List<WordEntry>
)

data class WordEntry(
    val display: String,
    val english: String,
    val tagalog: String
)

data class WordDatabase(
    val categories: List<WordCategory>
)
