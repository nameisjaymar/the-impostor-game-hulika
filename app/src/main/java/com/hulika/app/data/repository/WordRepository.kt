package com.hulika.app.data.repository

import android.content.Context
import com.google.gson.Gson
import com.hulika.app.data.model.Word
import com.hulika.app.data.model.WordCategory
import com.hulika.app.data.model.WordDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WordRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var cachedDatabase: WordDatabase? = null

    private fun loadDatabase(): WordDatabase {
        cachedDatabase?.let { return it }

        val json = context.assets.open("words_database.json")
            .bufferedReader()
            .use { it.readText() }

        val db = Gson().fromJson(json, WordDatabase::class.java)
        cachedDatabase = db
        return db
    }

    fun getCategories(): List<WordCategory> = loadDatabase().categories

    fun getCategoryIds(): List<String> = loadDatabase().categories.map { it.id }

    fun getWordsByCategory(categoryId: String): List<Word> {
        val category = loadDatabase().categories.find { it.id == categoryId } ?: return emptyList()
        return category.words.map { entry ->
            Word(
                display = entry.display,
                english = entry.english,
                tagalog = entry.tagalog,
                category = category.nameEn,
                categoryIcon = category.icon
            )
        }
    }

    fun getAllWords(): List<Word> {
        return loadDatabase().categories.flatMap { category ->
            category.words.map { entry ->
                Word(
                    display = entry.display,
                    english = entry.english,
                    tagalog = entry.tagalog,
                    category = category.nameEn,
                    categoryIcon = category.icon
                )
            }
        }
    }

    fun getRandomWord(categoryFilter: String = "all"): Word {
        val words = if (categoryFilter == "all") {
            getAllWords()
        } else {
            getWordsByCategory(categoryFilter)
        }
        return words.random()
    }

    fun getTotalWordCount(): Int = getAllWords().size
}
