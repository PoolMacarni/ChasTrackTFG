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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cashtrack.Category
import com.example.cashtrack.RetrofitClient
import com.example.cashtrack.TransactionRequest
import kotlinx.coroutines.launch

// --- PALETA DE COLORES CORPORATIVA ---

private val BrandTertiary = Color(0xFF006A61) // Color principal de ingresos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaIngresos(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 1. Recuperar el user_id de las SharedPreferences locales
    val sharedPref = remember { context.getSharedPreferences("CashTrackPrefs", Context.MODE_PRIVATE) }
    val userId = sharedPref.getString("user_id", "") ?: ""

    // 2. Estados del formulario reactivo
    var categorias by remember { mutableStateOf<List<Category>>(emptyList()) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var cantidad by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    // 3. Cargar dinámicamente las categorías filtradas por tipo "ingreso"
    LaunchedEffect(Unit) {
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
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = BrandPrimaryText)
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
            Spacer(modifier = Modifier.height(16.dp))

            // --- SECCIÓN CENTRAL: TARJETA BENTO ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BrandBorder, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BrandSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Registrar Nuevo Ingreso", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = BrandOnSurface)
                    Spacer(modifier = Modifier.height(24.dp))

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
                        leadingIcon = { Text("$", color = BrandTertiary, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp)) },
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
                            focusedBorderColor = Color(0xFF8F6F6F),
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
                                        tipo = "ingreso", // Especificamos tipo ingreso obligatoriamente
                                        category_id = selectedCategoryId!!,
                                        cuantia = cuantia,
                                        descripcion = descripcion,
                                        recurrente = false
                                    )
                                    val response = RetrofitClient.apiService.createTransaction(request)
                                    if (response.isSuccessful) {
                                        Toast.makeText(context, "Ingreso registrado con éxito", Toast.LENGTH_SHORT).show()
                                        onBack() // Regresa al Dashboard recalculando el balance total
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

            Spacer(modifier = Modifier.height(24.dp))

            // --- SECCIÓN INFERIOR: INGRESOS RECIENTES (UI Estática Bento) ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BrandBorder, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BrandSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("INGRESOS RECIENTES", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText, letterSpacing = 1.sp)
                        Icon(Icons.Default.FilterList, contentDescription = "Filtro", tint = BrandSecondaryText)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    FilaIngresoReciente(titulo = "Salario", subtitulo = "Nómina Mensual CashTrack", cantidad = "+$3,500.00", icono = Icons.Default.Payments)
                    FilaIngresoReciente(titulo = "Freelance", subtitulo = "Diseño de Interfaz UI/UX", cantidad = "+$850.00", icono = Icons.Default.LaptopMac)
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun FilaIngresoReciente(titulo: String, subtitulo: String, cantidad: String, icono: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(BrandInputBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, contentDescription = null, tint = BrandSecondaryText)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(titulo, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = BrandOnSurface)
                Text(subtitulo, fontSize = 14.sp, color = BrandSecondaryText)
            }
        }
        Text(cantidad, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandTertiary)
    }
}