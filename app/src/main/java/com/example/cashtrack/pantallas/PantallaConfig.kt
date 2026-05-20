package com.example.cashtrack.pantallas

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cashtrack.RetrofitClient
import com.example.cashtrack.SettingsOnboardingRequest
import kotlinx.coroutines.launch

// --- PALETA DE COLORES GLOBAL CONFIGURADA ---


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaConfig(
    onNavigateToHome: () -> Unit,
    onNavigateToPerfil: () -> Unit,
    onNavigateToPremium: () -> Unit,
    onNavigateToAnadirGasto: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sharedPref = remember { context.getSharedPreferences("CashTrackPrefs", Context.MODE_PRIVATE) }
    val userId = sharedPref.getString("user_id", "") ?: ""

    // Estados de configuración de Cuenta (API)
    var moneda by remember { mutableStateOf("EUR") }
    var expandedMoneda by remember { mutableStateOf(false) }
    val monedasDisponibles = listOf("EUR", "USD", "MXN", "COP")

    var balanceInicial by remember { mutableStateOf("") }
    var limiteGasto by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Campos fijos necesarios para no sobreescribir la DB a cero al guardar
    var objetivoAhorro by remember { mutableStateOf(0.0) }
    var fechaObjetivo by remember { mutableStateOf<String?>(null) }
    var gastosFijos by remember { mutableStateOf(0.0) }
    var ingresosFijos by remember { mutableStateOf(0.0) }

    // Estados de Preferencias Locales (UI)
    var notificacionesDiarias by remember { mutableStateOf(true) }
    var modoOscuro by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    // Cargar los ajustes actuales del usuario
    LaunchedEffect(Unit) {
        if (userId.isNotEmpty()) {
            try {
                val response = RetrofitClient.apiService.getSettings(userId)
                if (response.isSuccessful) {
                    val settings = response.body()
                    if (settings != null) {
                        moneda = settings.moneda
                        balanceInicial = settings.balance_inicial.toString()
                        limiteGasto = settings.limite_gasto_mensual.toString()
                        objetivoAhorro = settings.objetivo_ahorro
                        fechaObjetivo = settings.fecha_objetivo
                        gastosFijos = settings.gastos_mensuales_fijos
                        ingresosFijos = settings.ingresos_mensuales_fijos

                        // AHORA EL EMAIL VIENE REALMENTE DE LA BASE DE DATOS
                        email = settings.email
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error al sincronizar ajustes", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        containerColor = BrandBackground,
        bottomBar = {
            ConfigBottomNavigationBar(
                onHomeClick = onNavigateToHome,
                onProfileClick = onNavigateToPerfil,
                onPremiumClick = onNavigateToPremium,
                onAddClick = onNavigateToAnadirGasto
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // --- TOP APP BAR ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onNavigateToHome,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BrandBorder)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = BrandPrimaryText)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Ajustes", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = BrandPrimaryText)
                }
                Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(BrandBorder).clickable { onNavigateToPerfil() }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = BrandSecondaryText)
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize().padding(top = 100.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BrandPrimaryContainer)
                }
                return@Column
            }

            // --- BLOQUE 1: CONFIGURACIÓN DE CUENTA ---
            Text(
                text = "CONFIGURACIÓN DE CUENTA",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = BrandSecondaryText,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 12.dp),
                letterSpacing = 1.sp
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BrandBorder, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BrandSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("MONEDA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText)
                            Box(modifier = Modifier.fillMaxWidth().clickable { expandedMoneda = true }.padding(vertical = 8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(moneda, fontSize = 16.sp, color = BrandOnSurface, fontWeight = FontWeight.Medium)
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = BrandSecondaryText)
                                }
                                DropdownMenu(expanded = expandedMoneda, onDismissRequest = { expandedMoneda = false }) {
                                    monedasDisponibles.forEach { op ->
                                        DropdownMenuItem(text = { Text(op) }, onClick = { moneda = op; expandedMoneda = false })
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text("BALANCE INICIAL", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText)
                            BasicTextField(
                                value = balanceInicial,
                                onValueChange = { balanceInicial = it },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                textStyle = LocalTextStyle.current.copy(fontSize = 16.sp, color = BrandOnSurface)
                            )
                        }
                    }

                    HorizontalDivider(color = BrandBorder)

                    Column {
                        Text("LÍMITE DE GASTO MENSUAL", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                            Text("$ ", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = BrandPrimaryText)
                            BasicTextField(
                                value = limiteGasto,
                                onValueChange = { limiteGasto = it },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = LocalTextStyle.current.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = BrandOnSurface)
                            )
                        }
                    }

                    HorizontalDivider(color = BrandBorder)

                    // EMAIL (Precargado desde la tabla users)
                    Column {
                        Text("EMAIL / USUARIO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText)
                        BasicTextField(
                            value = email,
                            onValueChange = { email = it },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            textStyle = LocalTextStyle.current.copy(fontSize = 15.sp, color = BrandOnSurface)
                        )
                    }

                    HorizontalDivider(color = BrandBorder)

                    // CONTRASEÑA (Protegida, vacía por defecto)
                    Column {
                        Text("CONTRASEÑA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandSecondaryText)
                        BasicTextField(
                            value = password,
                            onValueChange = { password = it },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            textStyle = LocalTextStyle.current.copy(fontSize = 15.sp, color = BrandOnSurface),
                            decorationBox = { innerTextField ->
                                if (password.isEmpty()) Text("••••••••", color = BrandSecondaryText.copy(alpha = 0.5f), fontSize = 15.sp)
                                innerTextField()
                            }
                        )
                    }
                }
            }

            // --- BLOQUE 2: PREFERENCIAS ---
            Text(
                text = "PREFERENCIAS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = BrandSecondaryText,
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 12.dp),
                letterSpacing = 1.sp
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BrandBorder, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BrandSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Notificaciones
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(BrandBackground), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Notifications, contentDescription = null, tint = BrandPrimaryText, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Notificaciones Diarias", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = BrandOnSurface)
                                Text("Recordatorios de gastos", fontSize = 13.sp, color = BrandSecondaryText)
                            }
                        }
                        Switch(
                            checked = notificacionesDiarias,
                            onCheckedChange = { notificacionesDiarias = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = BrandPrimaryContainer)
                        )
                    }

                    HorizontalDivider(color = BrandBorder, modifier = Modifier.padding(horizontal = 12.dp))

                    // Modo Oscuro
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(BrandBackground), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.DarkMode, contentDescription = null, tint = BrandPrimaryText, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Modo Oscuro", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = BrandOnSurface)
                                Text("Apariencia visual", fontSize = 13.sp, color = BrandSecondaryText)
                            }
                        }
                        Switch(
                            checked = modoOscuro,
                            onCheckedChange = { modoOscuro = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = BrandPrimaryContainer)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- BOTÓN PRINCIPAL ROJO ---
            Button(
                onClick = {
                    isSaving = true
                    scope.launch {
                        try {
                            val request = SettingsOnboardingRequest(
                                id_usuario = userId,
                                moneda = moneda,
                                balance_inicial = balanceInicial.toDoubleOrNull() ?: 0.0,
                                limite_gasto_mensual = limiteGasto.toDoubleOrNull() ?: 0.0,
                                objetivo_ahorro = objetivoAhorro,
                                fecha_objetivo = fechaObjetivo ?: "",
                                gastos_mensuales_fijos = gastosFijos,
                                ingresos_mensuales_fijos = ingresosFijos
                            )
                            val response = RetrofitClient.apiService.setupOnboarding(request)
                            if (response.isSuccessful) {
                                Toast.makeText(context, "Ajustes guardados con éxito", Toast.LENGTH_SHORT).show()
                                onNavigateToHome()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Fallo al conectar con la API", Toast.LENGTH_SHORT).show()
                        } finally {
                            isSaving = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryContainer),
                enabled = !isSaving
            ) {
                if (isSaving) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("GUARDAR CAMBIOS", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = 1.sp)
                }
            }

            Spacer(modifier = Modifier.height(innerPadding.calculateBottomPadding() + 40.dp))
        }
    }
}

@Composable
fun ConfigBottomNavigationBar(
    onHomeClick: () -> Unit,
    onProfileClick: () -> Unit,
    onPremiumClick: () -> Unit,
    onAddClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth().height(90.dp), contentAlignment = Alignment.BottomCenter) {
        Surface(modifier = Modifier.fillMaxWidth().height(70.dp).shadow(20.dp, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)), color = BrandSurface, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                ConfigBottomNavItem(Icons.Default.Home, "Home", false, onClick = onHomeClick)
                ConfigBottomNavItem(Icons.Default.Star, "Premium", false, onClick = onPremiumClick)
                Spacer(Modifier.width(60.dp))
                ConfigBottomNavItem(Icons.Default.Person, "Profile", false, onClick = onProfileClick)
                ConfigBottomNavItem(Icons.Default.Settings, "Settings", true) // Ajustes Activo
            }
        }
        Box(modifier = Modifier.offset(y = (-30).dp).size(60.dp).shadow(12.dp, CircleShape).clip(CircleShape).background(BrandPrimaryContainer).clickable { onAddClick() }, contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
fun ConfigBottomNavItem(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, isSelected: Boolean, onClick: () -> Unit = {}) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Icon(icon, null, tint = if (isSelected) BrandPrimaryText else BrandSecondaryText, modifier = Modifier.size(26.dp))
        Text(text, fontSize = 10.sp, color = if (isSelected) BrandPrimaryText else BrandSecondaryText)
    }
}