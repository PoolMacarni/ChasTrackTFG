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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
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
import com.example.cashtrack.AhorroMensual
import com.example.cashtrack.CategorySummary
import com.example.cashtrack.RetrofitClient
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// --- COLORES CORPORATIVOS ---

private val BrandTertiary = Color(0xFF006A61)

@OptIn(ExperimentalMaterial3Api::class) // Necesario para usar los FilterChips
@Composable
fun PantallaPrincipal(
    token: String,
    onLogOutClick: () -> Unit,
    onNavigateToAnadirGasto: () -> Unit,
    onNavigateToAnadirIngreso: () -> Unit,
    onNavigateToPerfil: () -> Unit,
    onNavigateToConfig: () -> Unit,
    onNavigateToPremium: () -> Unit,
    onNavigateToChatbot: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val sharedPref = remember { context.getSharedPreferences("CashTrackPrefs", Context.MODE_PRIVATE) }
    val userId = sharedPref.getString("user_id", "") ?: ""

    // Estados de la API
    var balanceTotal by remember { mutableStateOf(0.0) }
    var totalIngresos by remember { mutableStateOf(0.0) }
    var totalGastos by remember { mutableStateOf(0.0) }
    var gastosPorCategoria by remember { mutableStateOf<List<CategorySummary>>(emptyList()) }
    var ingresosPorCategoria by remember { mutableStateOf<List<CategorySummary>>(emptyList()) }
    var ahorroMensual by remember { mutableStateOf<List<AhorroMensual>>(emptyList()) }

    var objetivoAhorro by remember { mutableStateOf(0.0) }
    var fechaObjetivoString by remember { mutableStateOf<String?>(null) }

    var isLoading by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableStateOf(0) }

    // --- ESTADO DEL FILTRO GLOBAL ---
    var filtroSeleccionado by remember { mutableStateOf("total") }

    // --- RECARGA AUTOMÁTICA AL CAMBIAR EL FILTRO ---
    LaunchedEffect(userId, filtroSeleccionado) {
        if (userId.isNotEmpty()) {
            isLoading = true
            try {
                // AQUÍ PASAMOS EL FILTRO A LA API
                val response = RetrofitClient.apiService.getDashboard(userId, filtroSeleccionado)
                if (response.isSuccessful) {
                    val dashboardData = response.body()
                    if (dashboardData != null) {
                        ahorroMensual = dashboardData.ahorro_mensual
                        balanceTotal = dashboardData.balance_total
                        totalIngresos = dashboardData.total_ingresos
                        totalGastos = dashboardData.total_gastos
                        gastosPorCategoria = dashboardData.gastos_por_categoria
                        ingresosPorCategoria = dashboardData.ingresos_por_categoria
                        objetivoAhorro = dashboardData.objetivo_ahorro
                        fechaObjetivoString = dashboardData.fecha_objetivo
                    }
                }
            } catch (e: Exception) {
                // Error de red
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        containerColor = BrandBackground,
        bottomBar = {
            BottomNavigationBar(
                onProfileClick = onNavigateToPerfil,
                onConfigClick = onNavigateToConfig,
                onPremiumClick = onNavigateToPremium,
                onAddClick = {
                    if (selectedTab == 0) onNavigateToAnadirGasto() else onNavigateToAnadirIngreso()
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding) // Asegura que no se superponga con el BottomBar
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- Header ---
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(BrandBorder).clickable { onNavigateToPerfil() }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, contentDescription = "Perfil", tint = BrandSecondaryText)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("CashTrack", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = BrandPrimaryText)
                }

                IconButton(onClick = onNavigateToChatbot) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "Asistente AI", tint = BrandPrimaryText)
                }
            }

            // --- FILTRO GLOBAL ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filtroSeleccionado == "total",
                    onClick = { filtroSeleccionado = "total" },
                    label = { Text("Total", fontSize = 12.sp) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = filtroSeleccionado == "mes_actual",
                    onClick = { filtroSeleccionado = "mes_actual" },
                    label = { Text("Este mes", fontSize = 12.sp) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = filtroSeleccionado == "mes_anterior",
                    onClick = { filtroSeleccionado = "mes_anterior" },
                    label = { Text("Mes anterior", fontSize = 12.sp) },
                    modifier = Modifier.weight(1f)
                )
            }

            if (isLoading) {
                Box(modifier = Modifier.height(200.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BrandPrimaryContainer)
                }
                return@Column
            }

            // --- SECCIÓN: BALANCE (DINÁMICO SEGÚN FILTRO) ---
            Card(
                modifier = Modifier.fillMaxWidth().border(1.dp, BrandBorder, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BrandSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val tituloBalance = when(filtroSeleccionado) {
                        "mes_actual" -> "Ahorro de Este Mes"
                        "mes_anterior" -> "Ahorro del Mes Anterior"
                        else -> "Balance Total"
                    }

                    Text(tituloBalance, fontSize = 14.sp, color = BrandSecondaryText)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "$${String.format("%.2f", balanceTotal)}",
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (filtroSeleccionado != "total" && balanceTotal < 0) BrandPrimaryContainer else BrandOnSurface,
                        letterSpacing = (-1).sp
                    )

                    if (objetivoAhorro > 0 && filtroSeleccionado == "total") {
                        Spacer(modifier = Modifier.height(12.dp))
                        val dineroRestante = objetivoAhorro - balanceTotal
                        val diasRestantes = calcularDiasRestantes(fechaObjetivoString)

                        if (dineroRestante <= 0) {
                            Text(
                                text = "¡Felicidades! Has superado tu objetivo de $${String.format("%.2f", objetivoAhorro)}",
                                fontSize = 13.sp,
                                color = BrandTertiary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            val fraseMeta = buildAnnotatedString {
                                append("Quedan ")
                                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                    append("$diasRestantes días")
                                }
                                append(" para llegar a tu objetivo y necesitas ")
                                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                    append("$${String.format("%.2f", dineroRestante)}")
                                }
                                append(" más para lograrlo")
                            }
                            Text(text = fraseMeta, fontSize = 13.sp, color = BrandSecondaryText.copy(alpha = 0.7f), textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- SECCIÓN: GRÁFICO DE AHORRO (SIEMPRE MUESTRA HISTÓRICO) ---
            GraficoAhorroMensual(data = ahorroMensual, objetivo = objetivoAhorro)

            Spacer(modifier = Modifier.height(24.dp))

            // --- SECCIÓN: GASTOS E INGRESOS (DONUTS FILTRADOS) ---
            Card(
                modifier = Modifier.fillMaxWidth().border(1.dp, BrandBorder, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BrandSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                        TabItem("Gastos", selectedTab == 0, Modifier.weight(1f)) { selectedTab = 0 }
                        TabItem("Ingresos", selectedTab == 1, Modifier.weight(1f)) { selectedTab = 1 }
                    }

                    if (selectedTab == 0) {
                        DonutContent(
                            title = "Total Gastos",
                            total = totalGastos,
                            data = gastosPorCategoria,
                            btnColor = BrandPrimaryContainer,
                            btnText = "Añadir Nuevo Gasto",
                            onAnadirClick = onNavigateToAnadirGasto
                        )
                    } else {
                        DonutContent(
                            title = "Total Ingresos",
                            total = totalIngresos,
                            data = ingresosPorCategoria,
                            btnColor = BrandTertiary,
                            btnText = "Añadir Nuevo Ingreso",
                            onAnadirClick = onNavigateToAnadirIngreso
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

fun calcularDiasRestantes(fechaIso: String?): Long {
    if (fechaIso.isNullOrEmpty()) return 0
    return try {
        val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val fechaMeta = format.parse(fechaIso)
        val hoy = Date()
        if (fechaMeta != null && fechaMeta.after(hoy)) {
            val diferenciaMillis = fechaMeta.time - hoy.time
            diferenciaMillis / (1000 * 60 * 60 * 24)
        } else { 0 }
    } catch (e: Exception) { 0 }
}

@Composable
fun DonutContent(
    title: String,
    total: Double,
    data: List<CategorySummary>,
    btnColor: Color,
    btnText: String,
    onAnadirClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$title: $${String.format("%.2f", total)}",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = BrandOnSurface,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        RealDonutChart(data = data)

        if (data.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                data.forEach { item ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(item.color.hexToComposeColor()))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = buildAnnotatedString {
                                append(item.nombre.lowercase())
                                append(": ")
                                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) { append("${String.format("%.2f", item.total)}€") }
                            },
                            fontSize = 14.sp, color = BrandOnSurface
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onAnadirClick, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = btnColor)) {
            Icon(Icons.Default.Add, null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text(btnText, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun RealDonutChart(data: List<CategorySummary>) {
    val totalSum = data.sumOf { it.total }.toFloat()
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(160.dp)) {
        Canvas(modifier = Modifier.size(140.dp)) {
            drawArc(color = BrandBorder, startAngle = 0f, sweepAngle = 360f, useCenter = false, style = Stroke(width = 30f, cap = StrokeCap.Round))
            if (totalSum > 0) {
                var currentAngle = -90f
                data.forEach { item ->
                    val sweepAngle = (item.total.toFloat() / totalSum) * 360f
                    if (sweepAngle > 0) {
                        drawArc(color = item.color.hexToComposeColor(), startAngle = currentAngle, sweepAngle = sweepAngle, useCenter = false, style = Stroke(width = 30f, cap = StrokeCap.Round))
                        currentAngle += sweepAngle
                    }
                }
            }
        }
    }
}

fun String.hexToComposeColor(): Color {
    return try { Color(android.graphics.Color.parseColor(this)) } catch (e: Exception) { Color.Gray }
}

@Composable
fun TabItem(text: String, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier = modifier.clickable { onClick() }, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = text, fontSize = 16.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, color = if (isSelected) BrandPrimaryText else BrandSecondaryText, modifier = Modifier.padding(bottom = 8.dp))
        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(if (isSelected) BrandPrimaryText else BrandBorder))
    }
}

@Composable
fun BottomNavigationBar(
    onProfileClick: () -> Unit,
    onConfigClick: () -> Unit,
    onPremiumClick: () -> Unit,
    onAddClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth().height(90.dp), contentAlignment = Alignment.BottomCenter) {
        Surface(modifier = Modifier.fillMaxWidth().height(70.dp).shadow(20.dp, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)), color = BrandSurface, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                BottomNavItem(Icons.Default.Home, "Home", true) { }
                BottomNavItem(Icons.Default.Star, "Premium", false, onClick = onPremiumClick)
                Spacer(Modifier.width(60.dp))
                BottomNavItem(Icons.Default.Person, "Profile", false, onClick = onProfileClick)
                BottomNavItem(Icons.Default.Settings, "Settings", false, onClick = onConfigClick)
            }
        }
        Box(modifier = Modifier.offset(y = (-30).dp).size(60.dp).shadow(12.dp, CircleShape).clip(CircleShape).background(BrandPrimaryContainer).clickable { onAddClick() }, contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
fun BottomNavItem(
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

@Composable
fun GraficoAhorroMensual(data: List<AhorroMensual>, objetivo: Double) {
    if (data.isEmpty()) return

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BrandBorder, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = BrandSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Evolución del Ahorro", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BrandOnSurface)
                if (objetivo > 0) {
                    Text("Objetivo: ${objetivo.toInt()}€", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandTertiary)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            val maxData = data.maxOfOrNull { it.ahorro } ?: 0.0
            val maxY = maxOf(objetivo, maxData, 1.0)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .drawBehind {
                        if (objetivo > 0) {
                            val yObjetivo = size.height - (size.height * (objetivo / maxY).toFloat())
                            drawLine(
                                color = BrandTertiary.copy(alpha = 0.5f),
                                start = Offset(0f, yObjetivo),
                                end = Offset(size.width, yObjetivo),
                                strokeWidth = 4f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                            )
                        }
                    },
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                data.forEach { item ->
                    val heightFraction = (item.ahorro / maxY).toFloat().coerceIn(0f, 1f)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (item.ahorro > 0) {
                            Text(
                                text = "${item.ahorro.toInt()}€",
                                fontSize = 10.sp,
                                color = if (item.ahorro >= objetivo && objetivo > 0) BrandTertiary else BrandOnSurface,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        } else {
                            Text("0€", fontSize = 10.sp, color = BrandSecondaryText.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 4.dp))
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .fillMaxHeight(heightFraction)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(if (item.ahorro >= objetivo && objetivo > 0) BrandTertiary else BrandPrimaryContainer.copy(alpha = 0.7f))
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = item.mes, fontSize = 12.sp, color = BrandSecondaryText, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}