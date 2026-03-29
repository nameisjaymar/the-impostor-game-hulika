package com.hulika.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hulika.app.data.local.SettingsDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    val displayName = settingsDataStore.displayName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val avatar = settingsDataStore.avatar
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "tarsier")

    fun setDisplayName(name: String) {
        viewModelScope.launch { settingsDataStore.setDisplayName(name) }
    }

    fun setAvatar(avatar: String) {
        viewModelScope.launch { settingsDataStore.setAvatar(avatar) }
    }
}
