package com.example.cashtrack.pantallas

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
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
import androidx.compose.foundation.BorderStroke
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
import com.example.cashtrack.ApiKeys
import com.example.cashtrack.Category
import com.example.cashtrack.RetrofitClient
import com.example.cashtrack.TransactionRequest
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

// --- PALETA DE COLORES CORPORATIVA ---
private val BrandTertiary = Color(0xFF006A61)
private val BrandPremium = Color(0xFFFFB300)


// PON TU API KEY AQUÍ
private const val GEMINI_API_KEY = ApiKeys.GEMINI_API_KEY

/**
 * Función para procesar un solo documento (foto).
 */
private suspend fun procesarDocumentoConGemini(
    bitmap: Bitmap,
    userId: String,
    context: Context,
    categorias: List<Category>,
    onAnalizando: (Boolean) -> Unit,
    onExito: () -> Unit
) {
    onAnalizando(true)
    try {
        val model = GenerativeModel(modelName = "gemini-2.5-flash", apiKey = GEMINI_API_KEY)
        val categoriasTexto = categorias.joinToString("\n") { "ID: ${it.id} - Nombre: ${it.nombre}" }

        val prompt = """
            Analiza este documento (nómina, factura, transferencia, bizum, etc.). Devuelve ÚNICAMENTE un objeto JSON válido, sin explicaciones ni markdown.
            Extrae estos campos: "cuantia" (Double), "descripcion" (String), "category_id" (String).
            LISTA DE CATEGORÍAS DISPONIBLES:
            $categoriasTexto
            REGLA: Asigna el ID que mejor encaje. Nunca inventes un ID que no esté en la lista.
            Formato: {"cuantia": 0.0, "descripcion": "", "category_id": ""}
        """.trimIndent()

        val response = model.generateContent(content { image(bitmap); text(prompt) })
        val rawText = response.text ?: throw IllegalStateException("Respuesta vacía")

        val json = JSONObject(rawText.replace("```json", "").replace("```", "").trim())
        val request = TransactionRequest(
            user_id = userId,
            tipo = "ingreso",
            category_id = json.optString("category_id", categorias.firstOrNull()?.id ?: ""),
            cuantia = json.optDouble("cuantia", 0.0),
            descripcion = json.optString("descripcion", "Ingreso escaneado"),
            recurrente = false
        )

        val apiResponse = RetrofitClient.apiService.createTransaction(request)
        if (apiResponse.isSuccessful) {
            Toast.makeText(context, "✅ Ingreso guardado", Toast.LENGTH_SHORT).show()
            onExito()
        } else {
            Toast.makeText(context, "Error servidor (${apiResponse.code()})", Toast.LENGTH_SHORT).show()
        }
    } catch (e: Exception) {
        Toast.makeText(context, "Error IA: ${e.message}", Toast.LENGTH_SHORT).show()
    } finally {
        onAnalizando(false)
    }
}

/**
 * NUEVA FUNCIÓN: Procesa el contenido de un archivo (Excel/CSV/PDF) masivamente con IA.
 */
/**
 * NUEVA FUNCIÓN CORREGIDA: Procesa archivos CSV extrayendo el texto plano.
 */
private suspend fun procesarArchivoConGemini(
    uri: Uri,
    userId: String,
    context: Context,
    categorias: List<Category>,
    onAnalizando: (Boolean) -> Unit,
    onExito: () -> Unit
) {
    onAnalizando(true)
    try {
        // 1. Leer el archivo como TEXTO PLANO (Ideal para CSV)
        val inputStream = context.contentResolver.openInputStream(uri)
        val fileText = inputStream?.bufferedReader()?.use { it.readText() } ?: ""

        if (fileText.isEmpty()) {
            Toast.makeText(context, "El archivo está vacío o no se puede leer", Toast.LENGTH_SHORT).show()
            return
        }

        // 2. Configurar Gemini
        val model = GenerativeModel(modelName = "gemini-1.5-flash", apiKey = GEMINI_API_KEY)
        val categoriasTexto = categorias.joinToString("\n") { "ID: ${it.id} - Nombre: ${it.nombre}" }

        // 3. Prompt inyectando el contenido del archivo directamente como texto
        val prompt = """
            Analiza este registro de transacciones bancarias. Devuelve ÚNICAMENTE un ARRAY JSON válido, sin markdown ni explicaciones.
            
            Para cada transacción extrae:
            - "tipo": Clasifícala como "ingreso" o "gasto" (String).
            - "cuantia": El importe en positivo absoluto (Double).
            - "descripcion": El concepto o emisor (String).
            - "category_id": El ID que mejor encaje según esta lista:
            $categoriasTexto
            
            DATOS DEL ARCHIVO:
            $fileText
            
            Formato requerido:
            [
              {"tipo": "gasto", "cuantia": 15.50, "descripcion": "Mercadona", "category_id": "cat_1"},
              {"tipo": "ingreso", "cuantia": 1200.0, "descripcion": "Nómina", "category_id": "cat_4"}
            ]
        """.trimIndent()

        // 4. Enviar solo texto a Gemini (¡Adiós problemas de binarios!)
        val response = model.generateContent(prompt)

        val rawText = response.text ?: throw IllegalStateException("Respuesta vacía de Gemini")

        // 5. Parsear el Array JSON
        val jsonText = rawText.replace("```json", "").replace("```", "").trim()
        val jsonArray = JSONArray(jsonText)

        var successCount = 0
        var errorCount = 0

        // 6. Enviar cada transacción al servidor
        for (i in 0 until jsonArray.length()) {
            val item = jsonArray.getJSONObject(i)
            val request = TransactionRequest(
                user_id = userId,
                tipo = item.optString("tipo", "ingreso"),
                category_id = item.optString("category_id", categorias.firstOrNull()?.id ?: ""),
                cuantia = item.optDouble("cuantia", 0.0),
                descripcion = item.optString("descripcion", "Importación IA"),
                recurrente = false
            )

            val apiRes = RetrofitClient.apiService.createTransaction(request)
            if (apiRes.isSuccessful) successCount++ else errorCount++
        }

        Toast.makeText(context, "Importación IA: $successCount guardados, $errorCount errores.", Toast.LENGTH_LONG).show()
        if (successCount > 0) onExito()

    } catch (e: Exception) {
        Toast.makeText(context, "Error procesando archivo: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
    } finally {
        onAnalizando(false)
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaIngresos(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sharedPref = remember { context.getSharedPreferences("CashTrackPrefs", Context.MODE_PRIVATE) }
    val userId = sharedPref.getString("user_id", "") ?: ""

    // --- ESTADOS ---
    // Modos: "mano", "foto", "archivo"
    var modoSeleccionado by remember { mutableStateOf("mano") }
    var isPremium by remember { mutableStateOf(false) }
    var categorias by remember { mutableStateOf<List<Category>>(emptyList()) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var cantidad by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var isAnalizando by remember { mutableStateOf(false) }

    // --- LANZADOR DE ARCHIVOS (Para CSV/Excel/PDF) ---
    val filePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                procesarArchivoConGemini(
                    uri = uri,
                    userId = userId,
                    context = context,
                    categorias = categorias,
                    onAnalizando = { isAnalizando = it },
                    onExito = { onBack() }
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.apiService.getCategories(tipo = "ingreso")
            if (response.isSuccessful) {
                categorias = response.body() ?: emptyList()
                if (categorias.isNotEmpty()) selectedCategoryId = categorias.first().id
            }
        } catch (e: Exception) {}

        try {
            val responseSettings = RetrofitClient.apiService.getUserSettings(userId)
            if (responseSettings.isSuccessful) isPremium = responseSettings.body()?.premium == true
        } catch (e: Exception) {}
    }

    Scaffold(
        containerColor = BrandBackground,
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().background(BrandSurface).padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(40.dp).clip(CircleShape).background(BrandInputBackground)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = BrandTertiary)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Añadir Ingreso", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = BrandTertiary)
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 24.dp).verticalScroll(rememberScrollState())) {
            Spacer(modifier = Modifier.height(24.dp))

            // --- MENÚ SUPERIOR DE 3 OPCIONES ---
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(BrandBorder).padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Manual
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (modoSeleccionado == "mano") BrandSurface else Color.Transparent).clickable { modoSeleccionado = "mano" }.padding(vertical = 12.dp).shadow(if (modoSeleccionado == "mano") 2.dp else 0.dp, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) { Text("Manual", color = if (modoSeleccionado == "mano") BrandTertiary else BrandSecondaryText, fontWeight = FontWeight.Bold, fontSize = 13.sp) }

                // 2. Foto IA
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (modoSeleccionado == "foto") BrandSurface else Color.Transparent).clickable { modoSeleccionado = "foto" }.padding(vertical = 12.dp).shadow(if (modoSeleccionado == "foto") 2.dp else 0.dp, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PhotoCamera, null, tint = if (modoSeleccionado == "foto") BrandTertiary else BrandSecondaryText, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Doc (IA)", color = if (modoSeleccionado == "foto") BrandTertiary else BrandSecondaryText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                // 3. Archivo IA
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (modoSeleccionado == "archivo") BrandSurface else Color.Transparent).clickable { modoSeleccionado = "archivo" }.padding(vertical = 12.dp).shadow(if (modoSeleccionado == "archivo") 2.dp else 0.dp, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.UploadFile, null, tint = if (modoSeleccionado == "archivo") BrandTertiary else BrandSecondaryText, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Archivo", color = if (modoSeleccionado == "archivo") BrandTertiary else BrandSecondaryText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- RENDERIZADO CONDICIONAL DE VISTAS ---
            when (modoSeleccionado) {
                "mano" -> {
                    Card(modifier = Modifier.fillMaxWidth().border(1.dp, BrandBorder, RoundedCornerShape(24.dp)), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = BrandSurface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Text("CATEGORÍA", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText, letterSpacing = 1.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (categorias.isEmpty()) Text("Cargando...", color = BrandSecondaryText, fontSize = 14.sp)
                                else categorias.forEach { cat ->
                                    val isSelected = selectedCategoryId == cat.id
                                    Box(modifier = Modifier.clip(RoundedCornerShape(50)).background(if (isSelected) BrandTertiary else BrandInputBackground).clickable { selectedCategoryId = cat.id }.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                        Text(cat.nombre, color = if (isSelected) Color.White else BrandSecondaryText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Text("CANTIDAD", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText, letterSpacing = 1.sp)
                            OutlinedTextField(value = cantidad, onValueChange = { cantidad = it }, placeholder = { Text("0.00", color = Color.Gray.copy(0.5f)) }, leadingIcon = { Text("€", color = BrandTertiary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start=8.dp)) }, modifier = Modifier.fillMaxWidth().height(72.dp), shape = RoundedCornerShape(16.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandTertiary, unfocusedContainerColor = BrandInputBackground, focusedContainerColor = BrandInputBackground, unfocusedBorderColor = Color.Transparent), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                            Spacer(modifier = Modifier.height(20.dp))
                            Text("DESCRIPCIÓN", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText, letterSpacing = 1.sp)
                            OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, placeholder = { Text("Ej. Pago proyecto", color = Color.Gray.copy(0.5f)) }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandTertiary, unfocusedContainerColor = BrandInputBackground, focusedContainerColor = BrandInputBackground, unfocusedBorderColor = Color.Transparent), singleLine = true)
                            Spacer(modifier = Modifier.height(32.dp))
                            Button(onClick = {
                                if (cantidad.isEmpty() || selectedCategoryId == null) return@Button
                                isSubmitting = true
                                scope.launch {
                                    val req = TransactionRequest(userId, "ingreso", selectedCategoryId!!, cantidad.toDoubleOrNull() ?: 0.0, descripcion, false)
                                    if (RetrofitClient.apiService.createTransaction(req).isSuccessful) onBack()
                                    isSubmitting = false
                                }
                            }, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = BrandTertiary)) {
                                if (isSubmitting) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                                else { Icon(Icons.Default.Save, null, tint = Color.White); Spacer(modifier = Modifier.width(8.dp)); Text("Guardar", color = Color.White) }
                            }
                        }
                    }
                }

                "foto" -> {
                    if (isPremium) {
                        Box {
                            Column {
                                CamaraIntegradaIngresos(enabled = !isAnalizando, onFotoTomada = { scope.launch { procesarDocumentoConGemini(it, userId, context, categorias, { isAnalizando = it }, { onBack() }) } })
                                Spacer(Modifier.height(16.dp))
                                Text("Apunta a la nómina/recibo para procesarlo.", color = BrandSecondaryText, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            }
                            if (isAnalizando) Box(Modifier.matchParentSize().background(Color.Black.copy(0.55f), RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = BrandTertiary) }
                        }
                    } else {
                        Card(colors = CardDefaults.cardColors(containerColor = BrandPremium.copy(0.1f)), border = BorderStroke(1.dp, BrandPremium)) {
                            Column(Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Lock, null, tint = BrandPremium, modifier = Modifier.size(48.dp))
                                Text("Función Premium", fontWeight = FontWeight.Bold)
                                Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = BrandPremium)) { Text("Mejorar") }
                            }
                        }
                    }
                }

                "archivo" -> {
                    if (isPremium) {
                        Card(
                            modifier = Modifier.fillMaxWidth().border(1.dp, BrandBorder, RoundedCornerShape(24.dp)),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = BrandSurface)
                        ) {
                            Column(
                                modifier = Modifier.padding(32.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (isAnalizando) {
                                    CircularProgressIndicator(color = BrandTertiary)
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text("IA leyendo archivo y clasificando...", fontWeight = FontWeight.Bold, color = BrandTertiary)
                                } else {
                                    Icon(Icons.Default.UploadFile, null, tint = BrandTertiary, modifier = Modifier.size(64.dp))
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text("Sube un Excel, CSV o PDF", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("La IA detectará automáticamente todos tus ingresos y gastos y los categorizará.", textAlign = TextAlign.Center, color = BrandSecondaryText, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(24.dp))
                                    Button(
                                        // AHORA PERMITE ELEGIR CUALQUIER ARCHIVO (*/*)
                                        onClick = { filePickerLauncher.launch("*/*") },
                                        modifier = Modifier.fillMaxWidth().height(56.dp),
                                        shape = RoundedCornerShape(9999.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandTertiary)
                                    ) {
                                        Icon(Icons.Default.Upload, null, tint = Color.White)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Seleccionar Archivo", fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        }
                    } else {
                        Card(colors = CardDefaults.cardColors(containerColor = BrandPremium.copy(0.1f)), border = BorderStroke(1.dp, BrandPremium)) {
                            Column(Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Lock, null, tint = BrandPremium, modifier = Modifier.size(48.dp))
                                Text("Importación Masiva Premium", fontWeight = FontWeight.Bold)
                                Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = BrandPremium)) { Text("Mejorar") }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun CamaraIntegradaIngresos(
    enabled: Boolean = true,
    onFotoTomada: (Bitmap) -> Unit
) {
    val context = LocalContext.current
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
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val executor = ContextCompat.getMainExecutor(ctx)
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

            IconButton(
                onClick = {
                    if (!enabled) return@IconButton
                    imageCapture?.takePicture(
                        ContextCompat.getMainExecutor(context),
                        object : ImageCapture.OnImageCapturedCallback() {
                            override fun onCaptureSuccess(image: ImageProxy) {
                                val bitmap = image.toBitmap()
                                image.close()
                                onFotoTomada(bitmap)
                            }
                            override fun onError(exception: ImageCaptureException) {
                                Toast.makeText(context, "Fallo al hacer foto", Toast.LENGTH_SHORT).show()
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
                    .background(if (enabled) BrandTertiary else Color.Gray)
                    .border(4.dp, Color.White, CircleShape)
            ) {
                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription = "Capturar Documento",
                    tint = Color.White,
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
                "Necesitas dar permiso de cámara para escanear documentos.",
                color = BrandSecondaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(24.dp)
            )
        }
    }
}