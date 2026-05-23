package com.example.cashtrack.pantallas

import android.content.Context
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cashtrack.CategorySummary
import com.example.cashtrack.RetrofitClient
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// Colores de marca
private val BrandBackground = Color(0xFFF9F9F9)
private val BrandPrimaryContainer = Color(0xFFDC3545)
private val BrandPrimaryText = Color(0xFFB9172F)
private val BrandOnSurface = Color(0xFF1A1C1C)
private val BrandSecondaryText = Color(0xFF5F5E5E)
private val BrandBorder = Color(0xFFEEEEEE)
private val BrandSurface = Color(0xFFFFFFFF)
private val BrandTertiary = Color(0xFF006A61)

@Composable
fun PantallaPrincipal(
    token: String,
    onLogOutClick: () -> Unit,
    onNavigateToPerfil: () -> Unit,
    onNavigateToAnadirGasto: () -> Unit,
    onNavigateToAnadirIngreso: () -> Unit
) {
    val context = LocalContext.current
    val sharedPref = remember { context.getSharedPreferences("CashTrackPrefs", Context.MODE_PRIVATE) }
    val userId = sharedPref.getString("user_id", "") ?: ""

    var balanceTotal by remember { mutableStateOf(0.0) }
    var totalIngresos by remember { mutableStateOf(0.0) }
    var totalGastos by remember { mutableStateOf(0.0) }
    var gastosPorCategoria by remember { mutableStateOf<List<CategorySummary>>(emptyList()) }
    var ingresosPorCategoria by remember { mutableStateOf<List<CategorySummary>>(emptyList()) }
    
    // Datos de meta
    var objetivoAhorro by remember { mutableStateOf(0.0) }
    var fechaObjetivoString by remember { mutableStateOf<String?>(null) }

    var isLoading by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        if (userId.isNotEmpty()) {
            try {
                val response = RetrofitClient.apiService.getDashboard(userId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        balanceTotal = body.balance_total
                        totalIngresos = body.total_ingresos
                        totalGastos = body.total_gastos
                        gastosPorCategoria = body.gastos_por_categoria
                        ingresosPorCategoria = body.ingresos_por_categoria
                        objetivoAhorro = body.objetivo_ahorro
                        fechaObjetivoString = body.fecha_objetivo
                    }
                }
            } catch (e: Exception) { /* ... */ } finally { isLoading = false }
        }
    }

    Scaffold(
        containerColor = BrandBackground,
        bottomBar = { BottomNavigationBar(onProfileClick = onNavigateToPerfil) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onNavigateToPerfil() }) {
                    Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(BrandBorder), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, null, tint = BrandSecondaryText)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("CashTrack", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = BrandPrimaryText)
                }
                IconButton(onClick = { }) { Icon(Icons.Default.Notifications, null, tint = BrandSecondaryText) }
            }

            if (isLoading) {
                CircularProgressIndicator(color = BrandPrimaryContainer, modifier = Modifier.padding(top = 48.dp))
                return@Column
            }

            // --- BALANCE TOTAL ---
            Card(
                modifier = Modifier.fillMaxWidth().border(1.dp, BrandBorder, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BrandSurface)
            ) {
                Column(modifier = Modifier.padding(24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Balance Total", fontSize = 14.sp, color = BrandSecondaryText)
                    Text("$${String.format("%.2f", balanceTotal)}", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = BrandOnSurface)
                    
                    // --- TEXTO DE META (FLAQUITO) ---
                    if (objetivoAhorro > 0) {
                        val dineroFalta = objetivoAhorro - balanceTotal
                        val dias = calcularDias(fechaObjetivoString)
                        
                        Text(
                            text = "Quedan $dias días para llegar a tu objetivo de $${String.format("%.2f", objetivoAhorro)}",
                            fontSize = 12.sp,
                            color = BrandSecondaryText.copy(alpha = 0.6f), // Letra floja
                            modifier = Modifier.padding(top = 8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- GRÁFICOS ---
            Card(
                modifier = Modifier.fillMaxWidth().border(1.dp, BrandBorder, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BrandSurface)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                        TabItem("Gastos", selectedTab == 0, Modifier.weight(1f)) { selectedTab = 0 }
                        TabItem("Ingresos", selectedTab == 1, Modifier.weight(1f)) { selectedTab = 1 }
                    }

                    if (selectedTab == 0) {
                        DonutContent(totalGastos, gastosPorCategoria, BrandPrimaryContainer, "Añadir Gasto", onNavigateToAnadirGasto)
                    } else {
                        DonutContent(totalIngresos, ingresosPorCategoria, BrandTertiary, "Añadir Ingreso", onNavigateToAnadirIngreso)
                    }
                }
            }
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

private fun calcularDias(fecha: String?): Long {
    if (fecha.isNullOrEmpty()) return 0
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val meta = sdf.parse(fecha)
        val hoy = Date()
        if (meta != null && meta.after(hoy)) (meta.time - hoy.time) / (1000 * 60 * 60 * 24) else 0
    } catch (e: Exception) { 0 }
}

@Composable
fun DonutContent(total: Double, data: List<CategorySummary>, color: Color, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text("Total: $${String.format("%.2f", total)}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        RealDonutChart(data)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onClick, colors = ButtonDefaults.buttonColors(containerColor = color), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Text(label, color = Color.White)
        }
    }
}

@Composable
fun RealDonutChart(data: List<CategorySummary>) {
    val total = data.sumOf { it.total }.toFloat()
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(140.dp)) {
        Canvas(modifier = Modifier.size(120.dp)) {
            drawArc(BrandBorder, 0f, 360f, false, style = Stroke(30f, cap = StrokeCap.Round))
            if (total > 0) {
                var angle = -90f
                data.forEach { item ->
                    val sweep = (item.total.toFloat() / total) * 360f
                    drawArc(Color(android.graphics.Color.parseColor(item.color)), angle, sweep, false, style = Stroke(30f, cap = StrokeCap.Round))
                    angle += sweep
                }
            }
        }
    }
}

@Composable
fun TabItem(text: String, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier = modifier.clickable { onClick() }, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text, color = if (isSelected) BrandPrimaryText else BrandSecondaryText, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(if (isSelected) BrandPrimaryText else BrandBorder))
    }
}

@Composable
fun BottomNavigationBar(onProfileClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().height(90.dp), contentAlignment = Alignment.BottomCenter) {
        Surface(modifier = Modifier.fillMaxWidth().height(70.dp).shadow(20.dp, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)), color = BrandSurface, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                BottomNavItem(Icons.Default.Home, "Home", true)
                BottomNavItem(Icons.Default.Star, "Premium", false)
                Spacer(Modifier.width(60.dp))
                BottomNavItem(Icons.Default.Person, "Profile", false, onClick = onProfileClick)
                BottomNavItem(Icons.Default.Settings, "Settings", false)
            }
        }
        Box(modifier = Modifier.offset(y = (-30).dp).size(60.dp).shadow(12.dp, CircleShape).clip(CircleShape).background(BrandPrimaryContainer), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
fun BottomNavItem(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, isSelected: Boolean, onClick: () -> Unit = {}) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Icon(icon, null, tint = if (isSelected) BrandPrimaryText else BrandSecondaryText, modifier = Modifier.size(26.dp))
        Text(text, fontSize = 10.sp, color = if (isSelected) BrandPrimaryText else BrandSecondaryText)
    }
}
