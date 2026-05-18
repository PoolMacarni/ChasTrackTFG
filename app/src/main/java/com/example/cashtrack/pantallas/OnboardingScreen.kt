package com.example.cashtrack.pantallas

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cashtrack.RetrofitClient
import com.example.cashtrack.SettingsOnboardingRequest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*


private val BrandInputBackground = Color(0xFFF3F3F3)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(onSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Recuperar user_id de SharedPreferences de forma segura
    val sharedPref = remember { context.getSharedPreferences("CashTrackPrefs", Context.MODE_PRIVATE) }
    val userId = sharedPref.getString("user_id", "") ?: ""

    // Estados del formulario vinculados a la API
    var moneda by remember { mutableStateOf("EUR") }
    var expandedMoneda by remember { mutableStateOf(false) }
    val monedasDisponibles = listOf("EUR", "USD", "MXN", "COP")

    var balanceInicial by remember { mutableStateOf("") }
    var limiteGasto by remember { mutableStateOf("") }
    var objetivoAhorro by remember { mutableStateOf("") }
    var gastosFijos by remember { mutableStateOf("") }
    var ingresosFijos by remember { mutableStateOf("") }

    // Estados del Calendario
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    var fechaSeleccionadaTexto by remember { mutableStateOf("Seleccionar fecha...") }
    var fechaIso8601 by remember { mutableStateOf("") }

    var estaProcesando by remember { mutableStateOf(false) }

    // --- DIÁLOGO DEL CALENDARIO NATIVO ---
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Date(millis)
                        val formatter = SimpleDateFormat("dd 'de' MMMM, yyyy", Locale("es", "ES"))
                        fechaSeleccionadaTexto = formatter.format(date)

                        val isoFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
                        isoFormatter.timeZone = TimeZone.getTimeZone("UTC")
                        fechaIso8601 = isoFormatter.format(date)
                    }
                    showDatePicker = false
                }) { Text("OK", color = BrandPrimaryText) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar", color = BrandSecondaryText) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Estructura limpia sin Scaffold tradicional para imitar el flujo web enfocado
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandBackground)
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // --- TOP HEADER: LOGO SIMPLIFICADO ---
            Text(
                text = "CashTrack",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = BrandPrimaryText,
                modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
            )

            // --- INDICADOR DE PROGRESO DE PASOS ---
            Row(
                modifier = Modifier.padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.size(width = 48.dp, height = 4.dp).background(BrandPrimaryContainer, RoundedCornerShape(2.dp)))
                Box(modifier = Modifier.size(width = 48.dp, height = 4.dp).background(BrandBorder, RoundedCornerShape(2.dp)))
                Box(modifier = Modifier.size(width = 48.dp, height = 4.dp).background(BrandBorder, RoundedCornerShape(2.dp)))
            }

            // --- SECCIÓN INTRODUCTORIA ---
            Text(
                text = "Personaliza tu experiencia",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = BrandOnSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Configura tus parámetros financieros básicos para comenzar a rastrear tus metas con precisión quirúrgica.",
                fontSize = 15.sp,
                color = BrandSecondaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // --- CONTENEDOR CENTRAL: FORMULARIO BENTO ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BrandBorder, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BrandSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {

                    // 1. Selector de Moneda (Dropdown Estilo Web)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("MONEDA", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText, letterSpacing = 1.sp)
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = moneda,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                trailingIcon = {
                                    IconButton(onClick = { expandedMoneda = true }) {
                                        Icon(Icons.Default.ExpandMore, contentDescription = null, tint = BrandSecondaryText)
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF8F6F6F),
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedContainerColor = BrandInputBackground,
                                    unfocusedContainerColor = BrandInputBackground
                                ),
                            )
                            // Zona invisible clicable encima para desplegar el menú
                            Box(modifier = Modifier.fillMaxWidth().height(56.dp).clickable { expandedMoneda = true })

                            DropdownMenu(
                                expanded = expandedMoneda,
                                onDismissRequest = { expandedMoneda = false },
                                modifier = Modifier.background(BrandSurface)
                            ) {
                                monedasDisponibles.forEach { opcion ->
                                    DropdownMenuItem(
                                        text = { Text(opcion, color = BrandOnSurface) },
                                        onClick = {
                                            moneda = opcion
                                            expandedMoneda = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 2. Input: Balance Inicial
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("BALANCE INICIAL", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText, letterSpacing = 1.sp)
                        OutlinedTextField(
                            value = balanceInicial,
                            onValueChange = { balanceInicial = it },
                            placeholder = { Text("0.00", color = Color.Gray.copy(alpha = 0.5f)) },
                            trailingIcon = { Text("SALDO ACTUAL", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = BrandSecondaryText, modifier = Modifier.padding(end = 12.dp)) },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF8F6F6F),
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = BrandInputBackground,
                                unfocusedContainerColor = BrandInputBackground
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }

                    // 3. Cuadrícula Bento: Ingresos Fijos y Gastos Fijos en una Fila
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("INGRESOS FIJOS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText, letterSpacing = 1.sp)
                            OutlinedTextField(
                                value = ingresosFijos,
                                onValueChange = { ingresosFijos = it },
                                placeholder = { Text("Mensual", color = Color.Gray.copy(alpha = 0.5f)) },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF8F6F6F),
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedContainerColor = BrandInputBackground,
                                    unfocusedContainerColor = BrandInputBackground
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("GASTOS FIJOS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText, letterSpacing = 1.sp)
                            OutlinedTextField(
                                value = gastosFijos,
                                onValueChange = { gastosFijos = it },
                                placeholder = { Text("Mensual", color = Color.Gray.copy(alpha = 0.5f)) },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF8F6F6F),
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedContainerColor = BrandInputBackground,
                                    unfocusedContainerColor = BrandInputBackground
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }
                    }

                    // 4. Input: Objetivo Ahorro Total (Mapeado a tu constructor)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("OBJETIVO DE AHORRO TOTAL", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText, letterSpacing = 1.sp)
                        OutlinedTextField(
                            value = objetivoAhorro,
                            onValueChange = { objetivoAhorro = it },
                            placeholder = { Text("0.00", color = Color.Gray.copy(alpha = 0.5f)) },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF8F6F6F),
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = BrandInputBackground,
                                unfocusedContainerColor = BrandInputBackground
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }

                    // 5. Input: Límite de Gasto Mensual
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("LÍMITE DE GASTO MENSUAL", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText, letterSpacing = 1.sp)
                        OutlinedTextField(
                            value = limiteGasto,
                            onValueChange = { limiteGasto = it },
                            placeholder = { Text("0.00", color = Color.Gray.copy(alpha = 0.5f)) },
                            trailingIcon = { Text("MENSUAL", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = BrandSecondaryText, modifier = Modifier.padding(end = 12.dp)) },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF8F6F6F),
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = BrandInputBackground,
                                unfocusedContainerColor = BrandInputBackground
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }

                    // 6. Selector de Fecha Objetivo (Estilo Input Web)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("FECHA OBJETIVO DE AHORRO", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText, letterSpacing = 1.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .background(BrandInputBackground, RoundedCornerShape(12.dp))
                                .clickable { showDatePicker = true }
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = BrandSecondaryText)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = fechaSeleccionadaTexto,
                                fontSize = 15.sp,
                                color = if (fechaIso8601.isEmpty()) BrandSecondaryText.copy(alpha = 0.7f) else BrandOnSurface,
                                fontWeight = if (fechaIso8601.isEmpty()) FontWeight.Normal else FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "Define cuándo quieres alcanzar tu meta financiera principal.",
                            fontSize = 11.sp,
                            fontStyle = FontStyle.Italic,
                            color = BrandSecondaryText.copy(alpha = 0.8f),
                            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- ACCIÓN PRINCIPAL: BOTÓN ROJO OVALADO ---
            Button(
                onClick = {
                    estaProcesando = true
                    scope.launch {
                        try {
                            val request = SettingsOnboardingRequest(
                                id_usuario = userId,
                                moneda = moneda,
                                balance_inicial = balanceInicial.toDoubleOrNull() ?: 0.0,
                                limite_gasto_mensual = limiteGasto.toDoubleOrNull() ?: 0.0,
                                objetivo_ahorro = objetivoAhorro.toDoubleOrNull() ?: 0.0,
                                fecha_objetivo = fechaIso8601,
                                gastos_mensuales_fijos = gastosFijos.toDoubleOrNull() ?: 0.0,
                                ingresos_mensuales_fijos = ingresosFijos.toDoubleOrNull() ?: 0.0
                            )

                            val response = RetrofitClient.apiService.setupOnboarding(request)
                            if (response.isSuccessful) {
                                onSuccess() // Redirección al Dashboard
                            }
                        } catch (e: Exception) {
                            // Manejo de error de red
                        } finally {
                            estaProcesando = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth(0.9f) // Da el aspecto contenido de la versión de escritorio de Tailwind
                    .height(56.dp)
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(9999.dp), // Botón completamente ovalado (Pill shape) como el prototipo
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryContainer),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                enabled = !estaProcesando
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (estaProcesando) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = "COMENZAR MI VIAJE",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}