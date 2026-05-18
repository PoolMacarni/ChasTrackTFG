package com.example.cashtrack.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cashtrack.RegisterRequest
import com.example.cashtrack.RetrofitClient
import kotlinx.coroutines.launch

// Reutilizamos la paleta exacta extraída del CSS corporativo


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(onBackToLogin: () -> Unit) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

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
            verticalArrangement = Arrangement.SpaceBetween // Distribuye contenido y footer estirando la UX
        ) {

            // --- TOP ANCHOR: BRAND HEADER ---
            Text(
                text = "CashTrack",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = BrandPrimaryText,
                modifier = Modifier.padding(top = 16.dp)
            )

            // --- BLOQUE CENTRAL DE FORMULARIO ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Título e Introducción
                Text(
                    text = "Bienvenido a CashTrack",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandOnSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Comienza a gestionar tu futuro financiero con precisión.",
                    fontSize = 16.sp,
                    color = BrandSecondaryText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // --- CONTENEDOR DE INPUTS (SIGUE EL ESTILO INVISIBLE WEB CON ESPACIADO GENEROSO) ---
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    // Input: Nombre Completo
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Nombre Completo",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = BrandSecondaryText,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            placeholder = { Text("John Doe", color = Color.Gray.copy(alpha = 0.6f)) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = BrandSecondaryText) },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF8F6F6F),
                                unfocusedBorderColor = Color.Transparent, // Sin borde visible al estar inactivo
                                focusedContainerColor = BrandSurface,

                            ),
                            singleLine = true
                        )
                    }

                    // Input: Email
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Email",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = BrandSecondaryText,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            placeholder = { Text("nombre@ejemplo.com", color = Color.Gray.copy(alpha = 0.6f)) },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = BrandSecondaryText) },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF8F6F6F),
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = BrandSurface,

                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )
                    }

                    // Input: Contraseña
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Contraseña",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = BrandSecondaryText,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            placeholder = { Text("••••••••", color = Color.Gray.copy(alpha = 0.6f)) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = BrandSecondaryText) },
                            trailingIcon = {
                                Text(
                                    text = if (isPasswordVisible) "Ocultar" else "Ver",
                                    color = BrandSecondaryText,
                                    fontSize = 14.sp,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .clickable { isPasswordVisible = !isPasswordVisible }
                                )
                            },
                            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF8F6F6F),
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = BrandSurface,

                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                    }
                }

                // MENSAJE DE NOTIFICACIÓN/ERROR DINÁMICO
                if (message.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = message,
                        color = if (message.contains("exitoso")) BrandPrimaryText else Color(0xFFBA1A1A),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // --- BOTÓN PRINCIPAL: CREAR CUENTA ---
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                val request = RegisterRequest(email, password, fullName)
                                val response = RetrofitClient.apiService.registerUser(request)

                                if (response.isSuccessful) {
                                    message = "Registro exitoso. Ya puedes iniciar sesión."
                                } else {
                                    message = "Error: El usuario ya existe o datos inválidos"
                                }
                            } catch (e: Exception) {
                                message = "Error de conexión: ${e.message}"
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryContainer),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Text("Crear Cuenta", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            // --- FOOTER: VOLVER AL LOGIN ---
            Row(
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .clickable { onBackToLogin() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = BrandSecondaryText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Volver al Login",
                    color = BrandSecondaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}