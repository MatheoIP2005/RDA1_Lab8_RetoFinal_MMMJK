package com.example.rda1_lab8_retofinal_mmmjk

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

class MainActivity : ComponentActivity() {

    private val TAG = "LIFECYCLE_DEBUG"

    // Creamos el ViewModel manualmente para pasarle ReviewPreferences
    private val viewModel: ReviewViewModel by viewModels {
        object : AbstractSavedStateViewModelFactory(this, intent.extras) {
            override fun <T : ViewModel> create(
                key: String,
                modelClass: Class<T>,
                handle: SavedStateHandle
            ): T {
                @Suppress("UNCHECKED_CAST")
                return ReviewViewModel(handle, ReviewPreferences(applicationContext)) as T
            }
        }
    }

    // Ciclo de vida
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate: La Activity se está creando")
        setContent {
            MaterialTheme {
                ReviewScreen(viewModel)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart: La Activity es visible")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: La Activity tiene el foco (interactuable)")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause: La Activity pierde el foco")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop: La Activity ya no es visible")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy: La Activity va a ser destruida")
    }
}

// Pantalla principal
@Composable
fun ReviewScreen(viewModel: ReviewViewModel) {

    // Borrador leído desde disco (DataStore)
    val draftFromDisk by viewModel.draftFromDisk.observeAsState("")

    // Cargamos el borrador del disco solo la primera vez
    LaunchedEffect(draftFromDisk) {
        if (viewModel.comment.isEmpty() && draftFromDisk.isNotEmpty()) {
            viewModel.updateComment(draftFromDisk)
        }
    }

    // BackHandler: activo solo si hay texto en el comentario
    BackHandler(enabled = viewModel.comment.isNotEmpty()) {
        Log.d("NAV", "El usuario intentó retroceder con un comentario en curso")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Reseña de Producto",
            style = MaterialTheme.typography.headlineMedium
        )

        // Puntaje con 5 botones (1 al 5)
        Text(text = "Puntaje: ${if (viewModel.rating == 0) "Sin calificar" else viewModel.rating.toString()}")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..5).forEach { numero ->
                Button(
                    onClick = { viewModel.updateRating(numero) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (viewModel.rating == numero)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text(text = numero.toString())
                }
            }
        }

        // Comentario (SavedStateHandle)
        OutlinedTextField(
            value = viewModel.comment,
            onValueChange = { viewModel.updateComment(it) },
            label = { Text("Comentario (persiste al rotar y en process death)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4
        )

        // Botón Guardar Borrador (DataStore)
        Button(
            onClick = { viewModel.saveDraft() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar Borrador")
        }
    }
}