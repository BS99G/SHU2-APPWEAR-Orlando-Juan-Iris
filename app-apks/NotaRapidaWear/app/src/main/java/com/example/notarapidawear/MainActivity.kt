package com.example.notarapidawear // ¡Reemplaza esto con tu nombre de paquete real!

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.notarapidawear.ui.theme.NotaRapidaWearTheme
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

// --- Constantes Clave ---
// Esta es la "dirección" a la que enviamos el mensaje.
// Debe ser IDÉNTICA en la app del reloj.
private const val MESSAGE_PATH = "/enviar_nota"
private const val TAG = "AppCelular"
// -------------------------

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NotaRapidaWearTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PantallaEnviarNota()
                }
            }
        }
    }
}

@Composable
fun PantallaEnviarNota() {
    // El 'context' es necesario para acceder al MessageClient
    val context = LocalContext.current
    // 'scope' es para lanzar la tarea de envío en un hilo secundario
    val scope = rememberCoroutineScope()
    // 'texto' guarda lo que el usuario escribe en el campo
    var texto by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Escribe tu nota para el reloj:")

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = texto,
            onValueChange = { texto = it },
            label = { Text("Mensaje") },
            modifier = Modifier.width(300.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            if (texto.isNotBlank()) {
                Log.d(TAG, "Botón presionado. Enviando: $texto")
                // Lanzamos la coroutina para enviar el mensaje
                scope.launch {
                    enviarMensajeAWearables(context, texto)
                }
            } else {
                Log.d(TAG, "Texto vacío, no se envía nada.")
            }
        }) {
            Text("Enviar al Reloj")
        }
    }
}

/**
 * Función clave que busca TODOS los wearables conectados
 * y les envía el mensaje.
 */
private suspend fun enviarMensajeAWearables(context: Context, mensaje: String) {
    // Usamos withContext(Dispatchers.IO) porque es una tarea de red
    // y no queremos bloquear el hilo principal (UI)
    withContext(Dispatchers.IO) {
        try {
            // 1. Obtener los nodos (relojes) conectados
            val nodeClient = Wearable.getNodeClient(context)
            val nodosConectados = nodeClient.connectedNodes.await()

            if (nodosConectados.isEmpty()) {
                Log.w(TAG, "No se encontró ningún wearable conectado.")
                return@withContext
            }

            // 2. Obtener el MessageClient
            val messageClient = Wearable.getMessageClient(context)

            // 3. Enviar el mensaje a CADA nodo conectado
            nodosConectados.forEach { nodo ->
                Log.d(TAG, "Intentando enviar a: ${nodo.displayName} (ID: ${nodo.id})")

                // Convertimos el string a un arreglo de Bytes
                val datos = mensaje.toByteArray()

                // Enviamos el mensaje
                messageClient.sendMessage(nodo.id, MESSAGE_PATH, datos)
                    .addOnSuccessListener {
                        Log.i(TAG, "¡Mensaje enviado exitosamente a ${nodo.displayName}!")
                    }
                    .addOnFailureListener {
                        Log.e(TAG, "Error al enviar mensaje a ${nodo.displayName}", it)
                    }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error al buscar nodos o enviar mensaje", e)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    NotaRapidaWearTheme {
        PantallaEnviarNota()
    }
}