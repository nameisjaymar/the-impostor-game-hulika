package com.hulika.app.ui.screens.home

import androidx.lifecycle.ViewModel
import com.hulika.app.data.model.Word
import com.hulika.app.data.model.WordCategory
import com.hulika.app.data.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class WordBrowseViewModel @Inject constructor(
    private val wordRepository: WordRepository
) : ViewModel() {

    val categories: List<WordCategory> = wordRepository.getCategories()
    val allWords: List<Word> = wordRepository.getAllWords()
    val totalCount: Int = wordRepository.getTotalWordCount()

    fun getWordsByCategory(categoryId: String): List<Word> {
        return wordRepository.getWordsByCategory(categoryId)
    }
}
