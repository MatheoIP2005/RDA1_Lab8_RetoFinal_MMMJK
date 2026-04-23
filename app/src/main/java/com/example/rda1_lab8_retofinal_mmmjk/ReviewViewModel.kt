package com.example.rda1_lab8_retofinal_mmmjk

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class ReviewViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val reviewPrefs: ReviewPreferences
) : ViewModel() {

    // Puntaje: sobrevive a rotación (vive en ViewModel)
    var rating by mutableIntStateOf(savedStateHandle.get<Int>("rating_key") ?: 0)
        private set

    // Comentario: sobrevive a rotación Y muerte del proceso (SavedStateHandle)
    var comment by androidx.compose.runtime.mutableStateOf(
        savedStateHandle.get<String>("comment_key") ?: ""
    )
        private set

    // Borrador: leído desde disco (DataStore), sobrevive al cierre total
    val draftFromDisk = reviewPrefs.draftContent.asLiveData()

    // Actualiza el puntaje y lo guarda en SavedStateHandle
    fun updateRating(newRating: Int) {
        rating = newRating
        savedStateHandle["rating_key"] = newRating
    }

    // Actualiza el comentario y lo guarda en SavedStateHandle
    fun updateComment(newComment: String) {
        comment = newComment
        savedStateHandle["comment_key"] = newComment
    }

    // Guarda el borrador en disco (DataStore) al pulsar "Guardar Borrador"
    fun saveDraft() {
        viewModelScope.launch {
            reviewPrefs.saveDraft(comment)
        }
    }
}