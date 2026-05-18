package com.example.cashtrack.pantallas

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.cashtrack.RetrofitClient
import com.example.cashtrack.SettingsOnboardingRequest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(onSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Recuperar user_id de SharedPreferences
    val sharedPref = remember { context.getSharedPreferences("CashTrackPrefs", Context.MODE_PRIVATE) }
    val userId = sharedPref.getString("user_id", "") ?: ""

    // Estados del formulario
    var moneda by remember { mutableStateOf("EUR") }
    var limiteGasto by remember { mutableStateOf("") }
    var objetivoAhorro by remember { mutableStateOf("") }
    var gastosFijos by remember { mutableStateOf("") }
    var ingresosFijos by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var balanceInicial by remember { mutableStateOf("") }
    
    val datePickerState = rememberDatePickerState()
    var fechaSeleccionadaTexto by remember { mutableStateOf("Seleccionar fecha") }
    var fechaIso8601 by remember { mutableStateOf("") }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Date(millis)
                        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        fechaSeleccionadaTexto = formatter.format(date)
                        
                        // Formato ISO 8601 para la API
                        val isoFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
                        isoFormatter.timeZone = TimeZone.getTimeZone("UTC")
                        fechaIso8601 = isoFormatter.format(date)
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Configuración Inicial") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "¡Bienvenido a CashTrack! Configura tus finanzas para empezar.",
                style = MaterialTheme.typography.bodyLarge
            )

            OutlinedTextField(
                value = moneda,
                onValueChange = { moneda = it },
                label = { Text("Moneda (ej: EUR, USD)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = limiteGasto,
                onValueChange = { limiteGasto = it },
                label = { Text("Límite de gasto mensual") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = objetivoAhorro,
                onValueChange = { objetivoAhorro = it },
                label = { Text("Objetivo de ahorro total") },
                modifier = Modifier.fillMaxWidth()
            )

            // Selector de Fecha
            OutlinedIconButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = MaterialTheme.shapes.small
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Fecha objetivo: $fechaSeleccionadaTexto")
                }
            }

            OutlinedTextField(
                value = gastosFijos,
                onValueChange = { gastosFijos = it },
                label = { Text("Gastos mensuales fijos") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = ingresosFijos,
                onValueChange = { ingresosFijos = it },
                label = { Text("Ingresos mensuales fijos") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    scope.launch {
                        try {
                            val request = SettingsOnboardingRequest(
                                id_usuario = userId,
                                moneda = moneda,
                                balance_inicial = balanceInicial.toDoubleOrNull() ?: 0.0, // <-- AÑADIDO AQUÍ (con su coma)
                                limite_gasto_mensual = limiteGasto.toDoubleOrNull() ?: 0.0,
                                objetivo_ahorro = objetivoAhorro.toDoubleOrNull() ?: 0.0,
                                fecha_objetivo = fechaIso8601,
                                gastos_mensuales_fijos = gastosFijos.toDoubleOrNull() ?: 0.0,
                                ingresos_mensuales_fijos = ingresosFijos.toDoubleOrNull() ?: 0.0 // <-- Coma opcional aquí al ser el último
                            )

                            val response = RetrofitClient.apiService.setupOnboarding(request)
                            if (response.isSuccessful) {
                                onSuccess() // Navegar al dashboard
                            }
                        } catch (e: Exception) {
                            // Manejar error de red
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Comenzar")
            }
        }
    }
}
