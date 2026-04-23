package com.example.rda1_lab8_retofinal_mmmjk

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extensión para crear el DataStore asociado al Context
private val Context.dataStore by preferencesDataStore(name = "review_prefs")

class ReviewPreferences(private val context: Context) {

    // Clave para el borrador del comentario en disco
    private val DRAFT_KEY = stringPreferencesKey("draft_content")

    // Flujo de lectura: emite el valor guardado en disco cada vez que cambia
    val draftContent: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[DRAFT_KEY] ?: ""
    }

    // Función de escritura: guarda el borrador en disco
    suspend fun saveDraft(content: String) {
        context.dataStore.edit { prefs ->
            prefs[DRAFT_KEY] = content
        }
    }
}