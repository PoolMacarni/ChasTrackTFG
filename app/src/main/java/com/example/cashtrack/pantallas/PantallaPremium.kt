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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cashtrack.PremiumRequest
import com.example.cashtrack.RetrofitClient
import kotlinx.coroutines.launch



@Composable
fun PantallaPremium(
    onNavigateToHome: () -> Unit,
    onNavigateToPerfil: () -> Unit,
    onNavigateToConfig: () -> Unit,
    onNavigateToAnadirGasto: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val sharedPref = remember { context.getSharedPreferences("CashTrackPrefs", Context.MODE_PRIVATE) }
    val userId = sharedPref.getString("user_id", "") ?: ""

    // Estado para saber qué plan está seleccionado (0 = Mensual, 1 = Anual)
    var selectedPlan by remember { mutableStateOf(1) }

    // Estado para la petición de red
    var isUpgrading by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BrandBackground,
        bottomBar = {
            PremiumBottomNavigationBar(
                onHomeClick = onNavigateToHome,
                onProfileClick = onNavigateToPerfil,
                onConfigClick = onNavigateToConfig,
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
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BrandBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = BrandSecondaryText)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "CashTrack",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandPrimaryText
                    )
                }
                IconButton(onClick = { }) {
                    Icon(Icons.Default.Notifications, contentDescription = "Notificaciones", tint = BrandSecondaryText)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- HERO SECTION (Tarjeta Gradient) ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.White, Color(0xFFFDF2F2))
                        )
                    )
                    .border(1.dp, Color.White, RoundedCornerShape(24.dp))
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Píldora "PREMIUM"
                    Row(
                        modifier = Modifier
                            .background(BrandPrimaryContainer, RoundedCornerShape(50))
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Diamond, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PREMIUM", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = 1.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Eleva tus Finanzas", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = BrandOnSurface)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Toma el control absoluto con herramientas diseñadas para el éxito financiero.",
                        fontSize = 14.sp,
                        color = BrandSecondaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- LISTA DE BENEFICIOS ---
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                BeneficioRow(icon = Icons.Default.Analytics, title = "Gráficos avanzados y análisis", desc = "Visualiza tus gastos con precisión milimétrica y proyecciones IA.")
                BeneficioRow(icon = Icons.Default.Description, title = "Exportación en PDF y Excel", desc = "Lleva tus reportes a donde quieras con formatos profesionales.")
                BeneficioRow(icon = Icons.Default.SupportAgent, title = "Soporte prioritario 24/7", desc = "Nuestro equipo experto está siempre listo para ayudarte.")
                BeneficioRow(icon = Icons.Default.VerifiedUser, title = "Sin anuncios y personalización", desc = "Una experiencia limpia, rápida y adaptada a tu estilo.")
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- SELECTOR DE PLANES ---
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Plan Mensual
                PlanCard(
                    modifier = Modifier.weight(1f),
                    title = "Mensual",
                    price = "$9.99",
                    desc = "Facturado mes a mes",
                    isSelected = selectedPlan == 0,
                    badgeText = null,
                    onClick = { selectedPlan = 0 }
                )
                // Plan Anual
                PlanCard(
                    modifier = Modifier.weight(1f),
                    title = "Anual",
                    price = "$79.99",
                    desc = "Ahorra un 33%",
                    isSelected = selectedPlan == 1,
                    badgeText = "MEJOR VALOR",
                    onClick = { selectedPlan = 1 }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- BOTÓN CONTRATAR ---
            Button(
                onClick = {
                    if (userId.isEmpty()) {
                        Toast.makeText(context, "Error: Usuario no identificado", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    isUpgrading = true
                    scope.launch {
                        try {
                            val request = PremiumRequest(
                                user_id = userId,
                                premium_status = true // <--- Cambia el estado a true
                            )
                            val response = RetrofitClient.apiService.updatePremiumStatus(request)

                            if (response.isSuccessful) {
                                Toast.makeText(context, "¡Felicidades! Ya eres Premium 🎉", Toast.LENGTH_LONG).show()
                                // Opcional: onNavigateToHome() para volver al dashboard tras la compra
                            } else {
                                Toast.makeText(context, "Error al procesar el pago", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error de conexión", Toast.LENGTH_SHORT).show()
                        } finally {
                            isUpgrading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(8.dp, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryText),
                enabled = !isUpgrading
            ) {
                if (isUpgrading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("Contratar Premium", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            TextButton(onClick = { /* Restaurar compras */ }, modifier = Modifier.padding(top = 8.dp)) {
                Text("Restaurar compra", color = BrandSecondaryText, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "La suscripción se renovará automáticamente a menos que se cancele al menos 24 horas antes del final del periodo actual. Sujeto a Términos y Condiciones.",
                fontSize = 11.sp,
                color = BrandSecondaryText.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            // CORRECCIÓN SCROLL BOTTOM BAR
            Spacer(modifier = Modifier.height(innerPadding.calculateBottomPadding() + 40.dp))
        }
    }
}

// --- SUBCOMPONENTES ---

@Composable
fun BeneficioRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { }
            .padding(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(BrandPrimaryContainer.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = BrandPrimaryText)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandOnSurface)
            Text(desc, fontSize = 13.sp, color = BrandSecondaryText)
        }
    }
}

@Composable
fun PlanCard(
    modifier: Modifier = Modifier,
    title: String,
    price: String,
    desc: String,
    isSelected: Boolean,
    badgeText: String?,
    onClick: () -> Unit
) {
    Box(modifier = modifier) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 2.dp,
                    color = if (isSelected) BrandPrimaryText else Color.Transparent,
                    shape = RoundedCornerShape(24.dp)
                )
                .clickable { onClick() },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BrandSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(title, fontSize = 14.sp, color = BrandSecondaryText)
                Spacer(modifier = Modifier.height(8.dp))
                Text(price, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BrandOnSurface)
                Spacer(modifier = Modifier.height(4.dp))
                Text(desc, fontSize = 12.sp, color = BrandSecondaryText)
            }
        }

        // Etiqueta flotante para el plan Anual
        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-10).dp)
                    .background(BrandPrimaryText, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 2.dp)
            ) {
                Text(badgeText, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun PremiumBottomNavigationBar(
    onHomeClick: () -> Unit,
    onProfileClick: () -> Unit,
    onConfigClick: () -> Unit,
    onAddClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth().height(90.dp), contentAlignment = Alignment.BottomCenter) {
        Surface(modifier = Modifier.fillMaxWidth().height(70.dp).shadow(20.dp, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)), color = BrandSurface, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                // CAMBIAMOS EL NOMBRE AQUÍ A PremiumBottomNavItem
                PremiumBottomNavItem(Icons.Default.Home, "Home", false, onClick = onHomeClick)
                PremiumBottomNavItem(Icons.Default.Star, "Premium", true) { } // Activo
                Spacer(Modifier.width(60.dp))
                PremiumBottomNavItem(Icons.Default.Person, "Profile", false, onClick = onProfileClick)
                PremiumBottomNavItem(Icons.Default.Settings, "Settings", false, onClick = onConfigClick)
            }
        }
        Box(modifier = Modifier.offset(y = (-30).dp).size(60.dp).shadow(12.dp, CircleShape).clip(CircleShape).background(BrandPrimaryContainer).clickable { onAddClick() }, contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
fun PremiumBottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit = {}
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Icon(icon, null, tint = if (isSelected) BrandPrimaryText else BrandSecondaryText, modifier = Modifier.size(26.dp))
        Text(text, fontSize = 10.sp, color = if (isSelected) BrandPrimaryText else BrandSecondaryText)
    }
}