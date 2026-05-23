package com.example.cashtrack.pantallas

import android.content.Context
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import android.Manifest
import android.content.pm.PackageManager
import com.example.cashtrack.ApiKeys
import com.example.cashtrack.Category
import com.example.cashtrack.RetrofitClient
import com.example.cashtrack.TransactionRequest
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.launch
import org.json.JSONObject


// ─── Colores de marca (ajusta si los tienes en otro fichero) ──────────────────
private val BrandPremium         = Color(0xFFFFB300)
// Los colores BrandBackground, BrandSurface, etc. se asume que están
// definidos en el mismo paquete (p. ej. en un archivo Theme.kt o Colors.kt).
// Si no fuera así, decláralos aquí también.
// ─────────────────────────────────────────────────────────────────────────────

// ─── Clave de API de Gemini ───────────────────────────────────────────────────
// IMPORTANTE: Mueve esta clave a local.properties o a BuildConfig para producción.
private const val GEMINI_API_KEY = ApiKeys.GEMINI_API_KEY
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Envía un [bitmap] a Gemini 1.5 Flash, extrae los campos del ticket
 * (cuantia, descripcion, category_id) y crea la transacción en el backend.
 *
 * Debe llamarse dentro de un scope de corrutina.
 */
private suspend fun procesarTicketConGemini(
    bitmap: Bitmap,
    userId: String,
    context: Context,
    onAnalizando: (Boolean) -> Unit,
    onExito: () -> Unit
) {
    onAnalizando(true)
    try {
        // 1 · Configurar el modelo
        val model = GenerativeModel(
            modelName  = "gemini-2.5-flash",
            apiKey     = GEMINI_API_KEY
        )

        // 2 · Construir el prompt con instrucciones estrictas de formato JSON
        val prompt = """
Analiza este ticket de compra. Devuelve ÚNICAMENTE un objeto JSON válido, sin explicaciones ni markdown.

Extrae estos campos:
- "cuantia": El importe total pagado (Double).
- "descripcion": Nombre del comercio o producto (String).
- "category_id": El ID correspondiente a la categoría según la siguiente lista:

LISTA DE CATEGORÍAS (USA SOLO ESTOS IDs):
- cat_1: Comida
- cat_2: Transporte
- cat_3: Ocio
- cat_4: Nómina
- cat_5: Regalo

REGLA DE CLASIFICACIÓN:
Asigna el ID que mejor encaje. Si el ticket es de un supermercado o restaurante, usa 'cat_1'. Si es gasolina o billetes, usa 'cat_2'. Si es ocio o videojuegos, usa 'cat_3'. Si es un regalo, usa 'cat_5'. Nunca inventes un ID que no esté en la lista.

Formato de respuesta:
{
  "cuantia": 0.0,
  "descripcion": "Nombre del comercio",
  "category_id": "cat_X"
}
        """.trimIndent()

        // 3 · Llamada a la API multimodal
        val inputContent = content {
            image(bitmap)
            text(prompt)
        }
        val response = model.generateContent(inputContent)
        val rawText  = response.text
            ?: throw IllegalStateException("Gemini devolvió una respuesta vacía")

        // 4 · Limpiar y parsear el JSON
        //     Gemini a veces envuelve la respuesta en ```json ... ```
        val jsonText = rawText
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        val json        = JSONObject(jsonText)
        val cuantia     = json.optDouble("cuantia", 0.0)
        val descripcion = json.optString("descripcion",  "Ticket escaneado")
        val categoryId  = json.optString("category_id", "otros")

        // 5 · Crear la transacción en el backend
        val request = TransactionRequest(
            user_id    = userId,
            tipo       = "gasto",
            category_id = categoryId,
            cuantia    = cuantia,
            descripcion = descripcion,
            recurrente = false
        )
        val apiResponse = RetrofitClient.apiService.createTransaction(request)

        // 6 · Notificar resultado
        if (apiResponse.isSuccessful) {
            Toast.makeText(
                context,
                "✅ Gasto de %.2f€ guardado: $descripcion".format(cuantia),
                Toast.LENGTH_LONG
            ).show()
            onExito()
        } else {
            Toast.makeText(
                context,
                "Error al guardar el gasto (${apiResponse.code()})",
                Toast.LENGTH_LONG
            ).show()
        }

    } catch (e: Exception) {
        Toast.makeText(
            context,
            "Error procesando el ticket: ${e.localizedMessage}",
            Toast.LENGTH_LONG
        ).show()
    } finally {
        onAnalizando(false)
    }
}


// ─────────────────────────────────────────────────────────────────────────────
// PANTALLA PRINCIPAL
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaGastos(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope   = rememberCoroutineScope()

    val sharedPref = remember { context.getSharedPreferences("CashTrackPrefs", Context.MODE_PRIVATE) }
    val userId     = sharedPref.getString("user_id", "") ?: ""

    // ── Estados de modo ───────────────────────────────────────────────────────
    var modoSeleccionado by remember { mutableStateOf("mano") }   // "mano" | "foto"
    var isPremium        by remember { mutableStateOf(false) }

    // ── Estados del formulario manual ─────────────────────────────────────────
    var categorias        by remember { mutableStateOf<List<Category>>(emptyList()) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var cantidad          by remember { mutableStateOf("") }
    var descripcion       by remember { mutableStateOf("") }
    var isSubmitting      by remember { mutableStateOf(false) }

    // ── Estado de análisis IA ─────────────────────────────────────────────────
    var isAnalizando by remember { mutableStateOf(false) }

    // ── Carga inicial ─────────────────────────────────────────────────────────
    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.apiService.getCategories(tipo = "gasto")
            if (response.isSuccessful) {
                categorias = response.body() ?: emptyList()
                if (categorias.isNotEmpty()) selectedCategoryId = categorias.first().id
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error cargando categorías", Toast.LENGTH_SHORT).show()
        }

        try {
            val responseSettings = RetrofitClient.apiService.getUserSettings(userId)
            if (responseSettings.isSuccessful) {
                isPremium = responseSettings.body()?.premium == true
            }
        } catch (_: Exception) { /* Si falla, isPremium permanece false */ }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UI
    // ─────────────────────────────────────────────────────────────────────────
    Scaffold(
        containerColor = BrandBackground,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BrandSurface)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment    = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick   = onBack,
                        modifier  = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(BrandInputBackground)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = BrandPrimaryText
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        "Añadir Gasto",
                        fontSize   = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color      = BrandPrimaryText
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .border(1.dp, BrandBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = "Perfil", tint = BrandSecondaryText)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // ── Selector de modo ──────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(BrandBorder)
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Botón "Ingreso Manual"
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (modoSeleccionado == "mano") BrandSurface else Color.Transparent)
                        .clickable { modoSeleccionado = "mano" }
                        .padding(vertical = 12.dp)
                        .shadow(
                            if (modoSeleccionado == "mano") 2.dp else 0.dp,
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Ingreso Manual",
                        color      = if (modoSeleccionado == "mano") BrandPrimaryText else BrandSecondaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 14.sp
                    )
                }

                // Botón "Escanear Ticket"
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (modoSeleccionado == "foto") BrandSurface else Color.Transparent)
                        .clickable { modoSeleccionado = "foto" }
                        .padding(vertical = 12.dp)
                        .shadow(
                            if (modoSeleccionado == "foto") 2.dp else 0.dp,
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.PhotoCamera,
                            contentDescription = null,
                            tint     = if (modoSeleccionado == "foto") BrandPrimaryText else BrandSecondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Escanear Ticket",
                            color      = if (modoSeleccionado == "foto") BrandPrimaryText else BrandSecondaryText,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Contenido dinámico ────────────────────────────────────────────
            if (modoSeleccionado == "mano") {
                // ════════════════════════════════════════════════════════════
                // MODO MANUAL
                // ════════════════════════════════════════════════════════════
                Card(
                    modifier  = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BrandBorder, RoundedCornerShape(24.dp)),
                    shape     = RoundedCornerShape(24.dp),
                    colors    = CardDefaults.cardColors(containerColor = BrandSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {

                        // Categorías (chips)
                        Text(
                            "CATEGORÍA",
                            fontSize    = 12.sp,
                            fontWeight  = FontWeight.Bold,
                            color       = BrandSecondaryText,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (categorias.isEmpty()) {
                                Text("Cargando...", color = BrandSecondaryText, fontSize = 14.sp)
                            } else {
                                categorias.forEach { cat ->
                                    val isSelected = selectedCategoryId == cat.id
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (isSelected) BrandPrimaryContainer else BrandInputBackground)
                                            .clickable { selectedCategoryId = cat.id }
                                            .padding(horizontal = 16.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text       = cat.nombre,
                                            color      = if (isSelected) Color.White else BrandSecondaryText,
                                            fontSize   = 14.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Cantidad
                        Text(
                            "CANTIDAD",
                            fontSize    = 12.sp,
                            fontWeight  = FontWeight.Bold,
                            color       = BrandSecondaryText,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value          = cantidad,
                            onValueChange  = { cantidad = it },
                            placeholder    = {
                                Text(
                                    "0.00",
                                    color    = Color.Gray.copy(alpha = 0.5f),
                                    fontSize = 24.sp
                                )
                            },
                            leadingIcon    = {
                                Text(
                                    "€",
                                    color      = BrandPrimaryText,
                                    fontSize   = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier   = Modifier.padding(start = 8.dp)
                                )
                            },
                            modifier       = Modifier.fillMaxWidth().height(72.dp),
                            shape          = RoundedCornerShape(16.dp),
                            colors         = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor   = BrandPrimaryText,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor   = BrandInputBackground,
                                unfocusedContainerColor = BrandInputBackground
                            ),
                            singleLine      = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            textStyle       = LocalTextStyle.current.copy(
                                fontSize   = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color      = BrandOnSurface
                            )
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Descripción
                        Text(
                            "DESCRIPCIÓN",
                            fontSize    = 12.sp,
                            fontWeight  = FontWeight.Bold,
                            color       = BrandSecondaryText,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value         = descripcion,
                            onValueChange = { descripcion = it },
                            placeholder   = {
                                Text(
                                    "Ej. Compra Mercadona",
                                    color = Color.Gray.copy(alpha = 0.5f)
                                )
                            },
                            modifier  = Modifier.fillMaxWidth().height(56.dp),
                            shape     = RoundedCornerShape(12.dp),
                            colors    = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor      = BrandPrimaryText,
                                unfocusedBorderColor    = Color.Transparent,
                                focusedContainerColor   = BrandInputBackground,
                                unfocusedContainerColor = BrandInputBackground
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Botón Guardar (manual)
                        Button(
                            onClick = {
                                if (cantidad.isEmpty() || selectedCategoryId == null) {
                                    Toast.makeText(
                                        context,
                                        "Rellena cantidad y categoría",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@Button
                                }
                                isSubmitting = true
                                scope.launch {
                                    try {
                                        val cuantia = cantidad.toDoubleOrNull() ?: 0.0
                                        val request = TransactionRequest(
                                            user_id     = userId,
                                            tipo        = "gasto",
                                            category_id = selectedCategoryId!!,
                                            cuantia     = cuantia,
                                            descripcion = descripcion,
                                            recurrente  = false
                                        )
                                        val response = RetrofitClient.apiService.createTransaction(request)
                                        if (response.isSuccessful) {
                                            Toast.makeText(
                                                context,
                                                "Gasto guardado con éxito",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            onBack()
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Error al guardar",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(
                                            context,
                                            "Error de red",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } finally {
                                        isSubmitting = false
                                    }
                                }
                            },
                            modifier  = Modifier.fillMaxWidth().height(56.dp),
                            shape     = RoundedCornerShape(9999.dp),
                            colors    = ButtonDefaults.buttonColors(containerColor = BrandPrimaryContainer),
                            enabled   = !isSubmitting
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    color       = Color.White,
                                    modifier    = Modifier.size(24.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.Save, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Guardar Gasto",
                                    fontSize   = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = Color.White
                                )
                            }
                        }
                    }
                }

            } else {
                // ════════════════════════════════════════════════════════════
                // MODO ESCANEAR TICKET
                // ════════════════════════════════════════════════════════════
                if (isPremium) {

                    // Overlay de "Analizando…" encima del contenido de IA
                    Box(modifier = Modifier.fillMaxWidth()) {

                        Column(modifier = Modifier.fillMaxWidth()) {

                            // Cámara integrada
                            CamaraIntegrada(
                                enabled      = !isAnalizando,
                                onFotoTomada = { bitmap ->
                                    scope.launch {
                                        procesarTicketConGemini(
                                            bitmap      = bitmap,
                                            userId      = userId,
                                            context     = context,
                                            onAnalizando = { isAnalizando = it },
                                            onExito      = { onBack() }
                                        )
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Texto de ayuda debajo de la cámara
                            Text(
                                text      = "Apunta la cámara al ticket y pulsa el botón para escanearlo con IA.",
                                color     = BrandSecondaryText,
                                fontSize  = 13.sp,
                                textAlign = TextAlign.Center,
                                modifier  = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                            )
                        }

                        // Indicador de progreso superpuesto mientras Gemini trabaja
                        if (isAnalizando) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(24.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(
                                        color       = BrandPremium,
                                        modifier    = Modifier.size(52.dp),
                                        strokeWidth = 4.dp
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        "Analizando ticket con IA…",
                                        color      = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize   = 15.sp
                                    )
                                }
                            }
                        }
                    }

                } else {
                    // ── Vista Upsell para usuarios gratuitos ──────────────────
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BrandPremium.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                        shape  = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = BrandPremium.copy(alpha = 0.1f))
                    ) {
                        Column(
                            modifier             = Modifier.padding(32.dp).fillMaxWidth(),
                            horizontalAlignment  = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = "Premium",
                                tint     = BrandPremium,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Función Exclusiva Premium",
                                fontSize   = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color      = BrandOnSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Ahorra tiempo escaneando tus tickets con la Inteligencia Artificial de Gemini. Pásate a Premium para desbloquearlo.",
                                textAlign = TextAlign.Center,
                                color     = BrandSecondaryText,
                                fontSize  = 14.sp
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick  = { /* Navegar a pantalla Premium */ },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape    = RoundedCornerShape(9999.dp),
                                colors   = ButtonDefaults.buttonColors(containerColor = BrandPremium)
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Mejorar a Premium",
                                    fontWeight = FontWeight.Bold,
                                    color      = Color.White
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}


// ─────────────────────────────────────────────────────────────────────────────
// COMPONENTE DE CÁMARA
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun CamaraIntegrada(
    enabled: Boolean = true,
    onFotoTomada: (Bitmap) -> Unit
) {
    val context        = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var tienePermiso by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted -> tienePermiso = isGranted }

    LaunchedEffect(Unit) {
        if (!tienePermiso) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    if (tienePermiso) {
        val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
        var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(450.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.Black)
        ) {
            // Visor de la cámara
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory  = { ctx ->
                    val previewView = PreviewView(ctx)
                    val executor    = ContextCompat.getMainExecutor(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        imageCapture = ImageCapture.Builder().build()
                        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                imageCapture
                            )
                        } catch (e: Exception) {
                            Toast.makeText(ctx, "Error al iniciar cámara", Toast.LENGTH_SHORT).show()
                        }
                    }, executor)
                    previewView
                }
            )

            // Botón de captura (deshabilitado mientras la IA trabaja)
            IconButton(
                onClick  = {
                    if (!enabled) return@IconButton
                    imageCapture?.takePicture(
                        ContextCompat.getMainExecutor(context),
                        object : ImageCapture.OnImageCapturedCallback() {
                            override fun onCaptureSuccess(image: ImageProxy) {
                                val bitmap = image.toBitmap()
                                image.close()          // Liberar memoria antes de la llamada asíncrona
                                onFotoTomada(bitmap)
                            }
                            override fun onError(exception: ImageCaptureException) {
                                Toast.makeText(
                                    context,
                                    "Fallo al hacer foto",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
                    .size(72.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(if (enabled) BrandPrimaryContainer else Color.Gray)
                    .border(4.dp, Color.White, CircleShape)
            ) {
                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription = "Capturar Ticket",
                    tint     = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(BrandInputBackground, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Necesitas dar permiso de cámara para escanear tickets.",
                color     = BrandSecondaryText,
                textAlign = TextAlign.Center,
                modifier  = Modifier.padding(24.dp)
            )
        }
    }
}