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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cashtrack.LoginRequest
import com.example.cashtrack.RetrofitClient
import kotlinx.coroutines.launch

// Paleta de Colores
val BrandBackground = Color(0xFFF9F9F9)
val BrandPrimaryContainer = Color(0xFFDC3545)
val BrandPrimaryText = Color(0xFFB9172F)
val BrandOnSurface = Color(0xFF1A1C1C)
val BrandSecondaryText = Color(0xFF5F5E5E)
val BrandBorder = Color(0xFFEEEEEE)
val BrandSurface = Color(0xFFFFFFFF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onLoginSuccess: (String, Boolean) -> Unit, onRegisterNavigate: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var loginResult by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // --- HEADER ---
            Card(
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandPrimaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Wallet, "Logo", tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Bienvenido a CashTrack", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = BrandOnSurface)
            Text("Gestiona tus finanzas con precisión.", fontSize = 14.sp, color = BrandSecondaryText)

            Spacer(modifier = Modifier.height(32.dp))

            // --- FORMULARIO ---
            Card(
                modifier = Modifier.fillMaxWidth().border(1.dp, BrandBorder, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BrandSurface)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Correo Electrónico", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = BrandSecondaryText) },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Contraseña", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = BrandSecondaryText) },
                        trailingIcon = {
                            Text(
                                if (isPasswordVisible) "Ocultar" else "Ver",
                                modifier = Modifier.padding(end = 8.dp).clickable { isPasswordVisible = !isPasswordVisible },
                                color = BrandSecondaryText
                            )
                        },
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    if (loginResult.isNotEmpty()) {
                        Text(loginResult, color = Color(0xFFBA1A1A), modifier = Modifier.padding(top = 12.dp))
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                try {
                                    val response = RetrofitClient.apiService.loginUser(LoginRequest(email, password))
                                    if (response.isSuccessful) {
                                        val body = response.body()
                                        val token = body?.access_token
                                        val userId = body?.user_id

                                        if (token != null && userId != null) {
                                            context.getSharedPreferences("CashTrackPrefs", Context.MODE_PRIVATE).edit()
                                                .putString("user_id", userId)
                                                .putString("token", token)
                                                .apply()

                                            val settingsResp = RetrofitClient.apiService.getSettings(userId)
                                            onLoginSuccess(token, settingsResp.code() == 404)
                                        }
                                    } else { loginResult = "Credenciales incorrectas" }
                                } catch (e: Exception) { loginResult = "Error de conexión" }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryContainer)
                    ) {
                        Text("Entrar", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Row {
                Text("¿No tienes cuenta? ", color = BrandSecondaryText)
                Text("Regístrate aquí", color = BrandPrimaryText, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onRegisterNavigate() })
            }
        }
    }
}