package com.example.cashtrack.pantallas

import android.content.Context
import android.widget.Toast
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cashtrack.Category
import com.example.cashtrack.RetrofitClient
import com.example.cashtrack.TransactionRequest
import kotlinx.coroutines.launch

// --- PALETA DE COLORES CORPORATIVA ---

private val BrandTertiary = Color(0xFF006A61) // Color principal de ingresos (Verde)
private val BrandPremium = Color(0xFFFFB300) // Color dorado para premium

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaIngresos(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 1. Recuperar el user_id de las SharedPreferences locales
    val sharedPref = remember { context.getSharedPreferences("CashTrackPrefs", Context.MODE_PRIVATE) }
    val userId = sharedPref.getString("user_id", "") ?: ""

    // --- ESTADOS DEL MENÚ Y PREMIUM ---
    var modoSeleccionado by remember { mutableStateOf("mano") } // "mano" o "foto"
    var isPremium by remember { mutableStateOf(false) }

    // --- ESTADOS DEL FORMULARIO MANUAL ---
    var categorias by remember { mutableStateOf<List<Category>>(emptyList()) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var cantidad by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    // 3. Cargar dinámicamente las categorías filtradas y el estado Premium
    LaunchedEffect(Unit) {
        // Cargar Categorías de Ingreso
        try {
            val response = RetrofitClient.apiService.getCategories(tipo = "ingreso")
            if (response.isSuccessful) {
                categorias = response.body() ?: emptyList()
                if (categorias.isNotEmpty()) {
                    selectedCategoryId = categorias.first().id
                }
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error cargando categorías de ingresos", Toast.LENGTH_SHORT).show()
        }

        // Cargar Estado Premium
        try {
            val responseSettings = RetrofitClient.apiService.getUserSettings(userId)
            if (responseSettings.isSuccessful) {
                isPremium = responseSettings.body()?.premium == true
            }
        } catch (e: Exception) {
            // Si falla, asumimos false por defecto
        }
    }

    Scaffold(
        containerColor = BrandBackground,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BrandSurface)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(BrandInputBackground)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = BrandTertiary)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Añadir Ingreso", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = BrandTertiary)
                }
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).border(1.dp, BrandBorder, CircleShape),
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

            // --- MENÚ SUPERIOR DE SELECCIÓN ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(BrandBorder)
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (modoSeleccionado == "mano") BrandSurface else Color.Transparent)
                        .clickable { modoSeleccionado = "mano" }
                        .padding(vertical = 12.dp)
                        .shadow(if (modoSeleccionado == "mano") 2.dp else 0.dp, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Ingreso Manual", color = if (modoSeleccionado == "mano") BrandTertiary else BrandSecondaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (modoSeleccionado == "foto") BrandSurface else Color.Transparent)
                        .clickable { modoSeleccionado = "foto" }
                        .padding(vertical = 12.dp)
                        .shadow(if (modoSeleccionado == "foto") 2.dp else 0.dp, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = if (modoSeleccionado == "foto") BrandTertiary else BrandSecondaryText, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Escanear Doc.", color = if (modoSeleccionado == "foto") BrandTertiary else BrandSecondaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- CONTENIDO DINÁMICO SEGÚN SELECCIÓN ---
            if (modoSeleccionado == "mano") {
                // ==========================================
                // VISTA: INGRESO MANUAL
                // ==========================================
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BrandBorder, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {

                        // CHIPS DE SELECCIÓN DE CATEGORÍA
                        Text("CATEGORÍA", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText, letterSpacing = 1.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (categorias.isEmpty()) {
                                Text("Cargando categorías...", color = BrandSecondaryText, fontSize = 14.sp)
                            } else {
                                categorias.forEach { cat ->
                                    val isSelected = selectedCategoryId == cat.id
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (isSelected) BrandTertiary else BrandInputBackground)
                                            .clickable { selectedCategoryId = cat.id }
                                            .padding(horizontal = 16.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = cat.nombre,
                                            color = if (isSelected) Color.White else BrandSecondaryText,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // INPUT DESTACADO: CANTIDAD
                        Text("CANTIDAD", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText, letterSpacing = 1.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = cantidad,
                            onValueChange = { cantidad = it },
                            placeholder = { Text("0.00", color = Color.Gray.copy(alpha = 0.5f), fontSize = 24.sp) },
                            leadingIcon = { Text("€", color = BrandTertiary, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp)) },
                            modifier = Modifier.fillMaxWidth().height(72.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandTertiary,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = BrandInputBackground,
                                unfocusedContainerColor = BrandInputBackground
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            textStyle = LocalTextStyle.current.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BrandOnSurface)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // INPUT: DESCRIPCIÓN
                        Text("DESCRIPCIÓN", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText, letterSpacing = 1.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = descripcion,
                            onValueChange = { descripcion = it },
                            placeholder = { Text("Ej. Pago proyecto freelance", color = Color.Gray.copy(alpha = 0.5f)) },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandTertiary,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = BrandInputBackground,
                                unfocusedContainerColor = BrandInputBackground
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // BOTÓN DE ACCIÓN PRINCIPAL (VERDE ESMERALDA)
                        Button(
                            onClick = {
                                if (cantidad.isEmpty() || selectedCategoryId == null) {
                                    Toast.makeText(context, "Por favor, introduce la cantidad y categoría", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }

                                isSubmitting = true
                                scope.launch {
                                    try {
                                        val cuantia = cantidad.toDoubleOrNull() ?: 0.0
                                        val request = TransactionRequest(
                                            user_id = userId,
                                            tipo = "ingreso",
                                            category_id = selectedCategoryId!!,
                                            cuantia = cuantia,
                                            descripcion = descripcion,
                                            recurrente = false
                                        )
                                        val response = RetrofitClient.apiService.createTransaction(request)
                                        if (response.isSuccessful) {
                                            Toast.makeText(context, "Ingreso registrado con éxito", Toast.LENGTH_SHORT).show()
                                            onBack()
                                        } else {
                                            Toast.makeText(context, "Error al registrar el ingreso", Toast.LENGTH_SHORT).show()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Error de red", Toast.LENGTH_SHORT).show()
                                    } finally {
                                        isSubmitting = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(9999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandTertiary),
                            enabled = !isSubmitting
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.Save, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Guardar Ingreso", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            } else {
                // ==========================================
                // VISTA: ESCANEAR DOCUMENTO CON IA
                // ==========================================
                if (isPremium) {
                    // Vista para usuarios Premium
                    Card(
                        modifier = Modifier.fillMaxWidth().border(1.dp, BrandBorder, RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = BrandSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "IA", tint = BrandTertiary, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Asistente de IA Activado", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = BrandOnSurface)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Sube una foto de tu nómina o factura y Gemini extraerá la cantidad y descripción automáticamente.", textAlign = TextAlign.Center, color = BrandSecondaryText, fontSize = 14.sp)

                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = { /* TODO: Lógica de la cámara de la IA aquí */ },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(9999.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandTertiary)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Abrir Cámara", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                } else {
                    // Vista para usuarios Gratuitos (Upsell)
                    Card(
                        modifier = Modifier.fillMaxWidth().border(1.dp, BrandPremium.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = BrandPremium.copy(alpha = 0.1f))
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = "Premium", tint = BrandPremium, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Función Exclusiva Premium", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = BrandOnSurface)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Ahorra tiempo escaneando tus facturas o nóminas con la Inteligencia Artificial de Gemini. Pásate a Premium para desbloquearlo.", textAlign = TextAlign.Center, color = BrandSecondaryText, fontSize = 14.sp)

                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = { /* Navegar a pantalla Premium si lo deseas */ },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(9999.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPremium)
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Mejorar a Premium", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}