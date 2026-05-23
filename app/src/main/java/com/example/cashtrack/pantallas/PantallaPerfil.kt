package com.example.cashtrack.pantallas

import android.content.Context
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cashtrack.RetrofitClient

// --- COLOR ROJO PRINCIPAL ---
private val BrandRedMain = Color(0xFFE53935)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPerfil(
    onLogOutClick: () -> Unit,
    // Añadimos las rutas de navegación para que la barra inferior funcione
    onNavigateToHome: () -> Unit,
    onNavigateToConfig: () -> Unit,
    onNavigateToPremium: () -> Unit,
    onNavigateToAnadir: () -> Unit
) {
    val context = LocalContext.current
    val sharedPref = remember { context.getSharedPreferences("CashTrackPrefs", Context.MODE_PRIVATE) }
    val userId = sharedPref.getString("user_id", "") ?: ""

    // Estados de información del usuario
    var fullName by remember { mutableStateOf("Cargando...") }
    var email by remember { mutableStateOf("...") }
    var isLoading by remember { mutableStateOf(true) }

    // Consultar información básica del usuario
    LaunchedEffect(Unit) {
        if (userId.isNotEmpty()) {
            try {
                val response = RetrofitClient.apiService.getSettings(userId)
                if (response.isSuccessful) {
                    email = sharedPref.getString("email", "usuario@cashtrack.com") ?: "usuario@cashtrack.com"
                    fullName = sharedPref.getString("full_name", "Usuario CashTrack") ?: "Usuario CashTrack"
                }
            } catch (e: Exception) {
                // Fallo silencioso de red
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        containerColor = BrandBackground,
        bottomBar = {
            PerfilBottomNavigationBar(
                onHomeClick = onNavigateToHome,
                onPremiumClick = onNavigateToPremium,
                onConfigClick = onNavigateToConfig,
                onAddClick = onNavigateToAnadir
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                // Gestión inteligente del padding (igual que en Home)
                .padding(top = innerPadding.calculateTopPadding())
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Contenedor interno con márgenes laterales
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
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
                            text = "Perfil",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimaryText
                        )
                    }
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notificaciones", tint = BrandPrimaryText)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- CABECERA DE PERFIL CON AVATAR ---
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        // Contenedor del Avatar
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .shadow(4.dp, CircleShape)
                                .clip(CircleShape)
                                .background(BrandSurface)
                                .border(4.dp, BrandSurface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Avatar de usuario",
                                tint = BrandSecondaryText.copy(alpha = 0.4f),
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        // Botón Editar Flotante (Ahora en Rojo)
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .shadow(2.dp, CircleShape)
                                .clip(CircleShape)
                                .background(BrandRedMain)
                                .border(2.dp, BrandSurface, CircleShape)
                                .clickable { /* Editar foto */ },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = fullName,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandOnSurface,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = email,
                        fontSize = 14.sp,
                        color = BrandSecondaryText,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // --- BOTÓN LLAMATIVO: UPGRADE A PREMIUM ---
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { /* Lanzar pasarela Premium */ },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(BrandRedMain.copy(alpha = 0.1f)), // Fondo suave rojizo
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Diamond, contentDescription = null, tint = BrandRedMain, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Upgrade a Premium", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = BrandPrimaryText)
                                Text("Desbloquea funciones avanzadas", fontSize = 13.sp, color = BrandSecondaryText)
                            }
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = BrandPrimaryText)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- BLOQUE LIST TILE BENTO ---
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BrandBorder, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column {
                        MenuTileItem(icon = Icons.Default.Gavel, title = "Términos de Privacidad", showDivider = true) { }
                        MenuTileItem(icon = Icons.Default.AutoStories, title = "Manual de la App", showDivider = true) { }
                        MenuTileItem(icon = Icons.Default.BugReport, title = "Reportar un Error", showDivider = false) { }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // --- BOTÓN DE CIERRE DE SESIÓN ---
                TextButton(
                    onClick = onLogOutClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = BrandRedMain // Texto en rojo para denotar cierre/alerta
                    )
                ) {
                    Text(
                        text = "Cerrar sesión",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Espaciador inteligente para el final de la lista
            Spacer(modifier = Modifier.height(innerPadding.calculateBottomPadding() + 32.dp))
        }
    }
}

// --- SUBCOMPONENTES AUXILIARES ---

@Composable
fun MenuTileItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    showDivider: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(BrandBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = BrandSecondaryText, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = BrandOnSurface)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = BrandSecondaryText.copy(alpha = 0.5f))
        }
        if (showDivider) {
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = BrandBorder)
        }
    }
}

// --- BARRA INFERIOR DE NAVEGACIÓN REFACTORIZADA (ÁREA TÁCTIL CORREGIDA) ---
@Composable
fun PerfilBottomNavigationBar(
    onHomeClick: () -> Unit,
    onPremiumClick: () -> Unit,
    onConfigClick: () -> Unit,
    onAddClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.BottomCenter) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(75.dp)
                .shadow(16.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
            color = BrandSurface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PerfilBottomNavItem(Icons.Default.Home, "Inicio", false, modifier = Modifier.weight(1f), onClick = onHomeClick)
                PerfilBottomNavItem(Icons.Default.Star, "Premium", false, modifier = Modifier.weight(1f), onClick = onPremiumClick)

                // Hueco invisible perfecto
                Box(modifier = Modifier.weight(1f))

                PerfilBottomNavItem(Icons.Default.Person, "Perfil", true, modifier = Modifier.weight(1f)) { /* Ya estás aquí */ }
                PerfilBottomNavItem(Icons.Default.Settings, "Ajustes", false, modifier = Modifier.weight(1f), onClick = onConfigClick)
            }
        }

        // Botón flotante central en Rojo
        Box(
            modifier = Modifier
                .offset(y = (-30).dp)
                .size(64.dp)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(BrandRedMain)
                .clickable { onAddClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(36.dp))
        }
    }
}

@Composable
fun PerfilBottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxHeight()
            .clickable { onClick() }
            .padding(vertical = 8.dp)
    ) {
        Icon(icon, null, tint = if (isSelected) BrandRedMain else BrandSecondaryText, modifier = Modifier.size(26.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(text, fontSize = 11.sp, color = if (isSelected) BrandRedMain else BrandSecondaryText, fontWeight = if(isSelected) FontWeight.Bold else FontWeight.Medium)
    }
}