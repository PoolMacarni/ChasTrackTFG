package com.example.cashtrack.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cashtrack.ApiKeys
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.launch

// --- PALETA DE COLORES GLOBAL CONFIGURADA ---

// Modelo de datos para nuestros mensajes
data class MensajeChat(val texto: String, val esUsuario: Boolean)

@Composable
fun PantallaChatbot(onBack: () -> Unit) {
    // ⚠️ ATENCIÓN: Por seguridad, te recomiendo generar una nueva clave
    val apiKey = ApiKeys.GEMINI_API_KEY
    val TAG = "GEMINI_DEBUG" // Etiqueta para buscar rápido en Logcat

    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    // Configuración del modelo Gemini
    val generativeModel = remember {
        android.util.Log.i(TAG, "Inicializando GenerativeModel con gemini-2.5-flash")
        GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = apiKey,
            systemInstruction = content {
                text("Eres un asistente financiero experto e inteligente integrado en la app 'CashTrack'. Tu tono es amable, profesional, conciso y motivador. Ayudas al usuario a entender sus gastos, ahorrar dinero y tomar mejores decisiones financieras. Tus respuestas deben ser breves, ideales para la pantalla de un móvil.")
            }
        )
    }

    // Inicializamos el chat
    val chat = remember {
        android.util.Log.i(TAG, "Iniciando sesión de chat (startChat)")
        generativeModel.startChat()
    }

    // Estados de la UI
    var mensajes by remember {
        mutableStateOf(listOf(MensajeChat("¡Hola! Soy tu asistente de CashTrack. ¿En qué te puedo ayudar hoy con tus finanzas?", false)))
    }
    var inputText by remember { mutableStateOf("") }
    var isTyping by remember { mutableStateOf(false) }

    LaunchedEffect(mensajes.size) {
        if (mensajes.isNotEmpty()) {
            listState.animateScrollToItem(mensajes.size - 1)
        }
    }

    Scaffold(
        containerColor = BrandBackground,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(BrandBorder)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = BrandPrimaryText)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Asistente AI", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = BrandPrimaryText)
                    Text("Con la tecnología de Gemini", fontSize = 12.sp, color = BrandSecondaryText)
                }
            }
        },
        bottomBar = {
            Surface(modifier = Modifier.fillMaxWidth(), color = BrandSurface, shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .navigationBarsPadding(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(BrandBackground)
                            .border(1.dp, BrandBorder, RoundedCornerShape(24.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        if (inputText.isEmpty()) {
                            Text("Escribe tu consulta...", color = BrandSecondaryText.copy(alpha = 0.5f), fontSize = 15.sp)
                        }
                        BasicTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 15.sp, color = BrandOnSurface),
                            maxLines = 4
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank() && !isTyping) {
                                val mensajeUsuario = inputText
                                inputText = ""
                                mensajes = mensajes + MensajeChat(mensajeUsuario, true)
                                isTyping = true

                                android.util.Log.d(TAG, "--------------------------------------------------")
                                android.util.Log.d(TAG, "🚀 ENVIANDO PETICIÓN: '$mensajeUsuario'")
                                android.util.Log.d(TAG, "--------------------------------------------------")

                                scope.launch {
                                    try {
                                        val response = chat.sendMessage(mensajeUsuario)
                                        android.util.Log.d(TAG, "✅ RESPUESTA OK. Recibidos: ${response.text?.length} caracteres.")

                                        response.text?.let {
                                            mensajes = mensajes + MensajeChat(it, false)
                                        }
                                    } catch (e: Exception) {
                                        // AQUI ESTÁ EL BLINDAJE: Destripamos el error en Logcat
                                        android.util.Log.e(TAG, "💥 ERROR CRÍTICO AL LLAMAR A GEMINI 💥")
                                        android.util.Log.e(TAG, "Clase de excepción: ${e.javaClass.simpleName}")
                                        android.util.Log.e(TAG, "Mensaje exacto: ${e.message}")
                                        android.util.Log.e(TAG, "Causa subyacente: ${e.cause}")
                                        e.printStackTrace() // Imprime toda la pila de llamadas rojas
                                        android.util.Log.e(TAG, "--------------------------------------------------")

                                        val mensajeError = if (e.message?.contains("404") == true) {
                                            "Error 404: El modelo de IA especificado no existe o no tienes acceso. (Revisa el Logcat)"
                                        } else if (e.message?.contains("429") == true || e.message?.contains("quota") == true) {
                                            "Error 429: Cuota de peticiones superada en Google AI Studio."
                                        } else if (e.message?.contains("API key not valid") == true) {
                                            "Error de Autenticación: La API Key no es válida."
                                        } else {
                                            "Error interno: ${e.javaClass.simpleName}. Revisa el Logcat de Android Studio para ver el fallo exacto."
                                        }
                                        mensajes = mensajes + MensajeChat(mensajeError, false)

                                    } finally {
                                        isTyping = false
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (inputText.isNotBlank()) BrandPrimaryContainer else BrandBorder),
                        enabled = !isTyping
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Enviar", tint = if (inputText.isNotBlank()) Color.White else BrandSecondaryText)
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(mensajes) { msg ->
                BurbujaMensaje(mensaje = msg)
            }
            if (isTyping) {
                item {
                    Text(
                        text = "El asistente está escribiendo...",
                        fontSize = 12.sp,
                        color = BrandSecondaryText,
                        modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BurbujaMensaje(mensaje: MensajeChat) {
    val arranjo = if (mensaje.esUsuario) Arrangement.End else Arrangement.Start
    val colorFondo = if (mensaje.esUsuario) BrandPrimaryContainer else BrandSurface
    val colorTexto = if (mensaje.esUsuario) Color.White else BrandOnSurface
    val forma = if (mensaje.esUsuario) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 4.dp)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp)
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = arranjo) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .wrapContentWidth(if (mensaje.esUsuario) Alignment.End else Alignment.Start)
        ) {
            Box(
                modifier = Modifier
                    .clip(forma)
                    .background(colorFondo)
                    .border(if (!mensaje.esUsuario) 1.dp else 0.dp, BrandBorder, forma)
                    .padding(12.dp)
            ) {
                Text(
                    text = mensaje.texto,
                    color = colorTexto,
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )
            }
        }
    }
}