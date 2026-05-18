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

// --- PALETA DE COLORES GLOBAL CONFIGURADA ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPerfil(
    onLogOutClick: () -> Unit
) {
    val context = LocalContext.current
    val sharedPref = remember { context.getSharedPreferences("CashTrackPrefs", Context.MODE_PRIVATE) }
    val userId = sharedPref.getString("user_id", "") ?: ""

    // Estados de información del usuario
    var fullName by remember { mutableStateOf("Cargando...") }
    var email by remember { mutableStateOf("...") }
    var isLoading by remember { mutableStateOf(true) }

    // Consultar información básica del usuario para el perfil
    LaunchedEffect(Unit) {
        if (userId.isNotEmpty()) {
            try {
                // Aprovechamos los datos que ya devuelve la llamada a settings o tu backend
                val response = RetrofitClient.apiService.getSettings(userId)
                if (response.isSuccessful) {
                    // Nota: Si necesitas el nombre real de user y no está en settings,
                    // puedes consumirlo de SharedPreferences o tu tabla 'users'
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
        bottomBar = { PerfilBottomNavigationBar() }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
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
                            .background(Color.White)
                            .border(4.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Avatar de usuario",
                            tint = BrandSecondaryText.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    // Botón Editar Flotante
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .shadow(2.dp, CircleShape)
                            .clip(CircleShape)
                            .background(BrandPrimaryContainer)
                            .border(2.dp, Color.White, CircleShape)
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
                                .background(BrandPrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Diamond, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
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

            // --- BLOQUE LIST TILE BENTO (Términos, Manual, Errores) ---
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
                    contentColor = BrandPrimaryContainer // Hace que el texto sea rojo
                )
            ) {
                Text(
                    text = "Cerrar sesión",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(100.dp))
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

@Composable
fun PerfilBottomNavigationBar() {
    Box(modifier = Modifier.fillMaxWidth().height(90.dp), contentAlignment = Alignment.BottomCenter) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .shadow(20.dp, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
            color = BrandSurface,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PerfilBottomNavItem(Icons.Default.Home, "Home", false)
                PerfilBottomNavItem(Icons.Default.Star, "Premium", false)
                Spacer(Modifier.width(60.dp))
                PerfilBottomNavItem(Icons.Default.Person, "Profile", true) // Marcado Activo
                PerfilBottomNavItem(Icons.Default.Settings, "Settings", false)
            }
        }
        Box(
            modifier = Modifier
                .offset(y = (-30).dp)
                .size(60.dp)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(BrandPrimaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
fun PerfilBottomNavItem(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, isSelected: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { }) {
        Icon(icon, null, tint = if (isSelected) BrandPrimaryText else BrandSecondaryText, modifier = Modifier.size(26.dp))
        Text(text, fontSize = 10.sp, color = if (isSelected) BrandPrimaryText else BrandSecondaryText)
    }
}