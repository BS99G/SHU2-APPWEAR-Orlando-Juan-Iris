package com.example.wear.presentation

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.example.wear.presentation.theme.NotaRapidaWearTheme
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable
import java.nio.charset.StandardCharsets

// --- Constantes Clave ---
// Esta "dirección" DEBE SER IDÉNTICA a la del celular.
private const val MESSAGE_PATH = "/enviar_nota"
private const val TAG = "AppWearable"
// -------------------------

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Usa el nombre corregido aquí
            NotaRapidaWearTheme {
                PantallaReceptor()
            }
        }
    }
}

@Composable
fun PantallaReceptor() {
    // 1. Creamos un 'estado' para guardar el mensaje.
    // Compose 'observará' esta variable y redibujará la pantalla si cambia.
    var mensajeRecibido by remember { mutableStateOf("Esperando nota...") }
    val context = LocalContext.current

    // 2. Usamos DisposableEffect para registrar y quitar el 'listener'
    //    de forma segura, atado al ciclo de vida de la pantalla.
    DisposableEffect(context) {
        // Creamos el cliente de mensajería
        val messageClient = Wearable.getMessageClient(context)

        // Creamos el 'listener' (el receptor)
        val listener = MessageClient.OnMessageReceivedListener { messageEvent: MessageEvent ->
            Log.d(TAG, "¡Mensaje recibido!")

            // 3. Verificamos que el mensaje venga por la 'dirección' (path) correcta
            if (messageEvent.path == MESSAGE_PATH) {
                // 4. Convertimos los bytes del mensaje a un String
                val mensaje = String(messageEvent.data, StandardCharsets.UTF_8)

                // 5. ¡Actualizamos el 'estado'!
                //    Esto hará que la pantalla de Compose se redibuje sola.
                mensajeRecibido = mensaje
                Log.i(TAG, "Mensaje procesado: $mensaje")
            }
        }

        // 6. Le decimos al cliente que empiece a escuchar
        messageClient.addListener(listener)
        Log.d(TAG, "Listener registrado.")

        // 7. 'onDispose' es lo que se ejecuta cuando la pantalla se cierra.
        //    Es CRUCIAL quitar el listener para evitar fugas de memoria.
        onDispose {
            messageClient.removeListener(listener)
            Log.d(TAG, "Listener quitado.")
        }
    }

    // --- Esta es la Interfaz de Usuario (UI) ---
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Nota Recibida:",
            style = MaterialTheme.typography.title3
        )
        Text(
            text = mensajeRecibido,
            style = MaterialTheme.typography.body1,
            textAlign = TextAlign.Center,
            fontSize = 20.sp
        )
    }
}

@Preview(device = "id:wearos_small_round", showSystemUi = true)
@Composable
fun DefaultPreview() {
    NotaRapidaWearTheme {
        PantallaReceptor()
    }
}