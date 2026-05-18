package com.example.cashtrack

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.cashtrack.pantallas.LoginScreen
import com.example.cashtrack.pantallas.OnboardingScreen
import com.example.cashtrack.pantallas.PantallaGastos
import com.example.cashtrack.pantallas.PantallaIngresos
import com.example.cashtrack.pantallas.PantallaPrincipal
import com.example.cashtrack.pantallas.RegisterScreen

enum class Destino {
    LOGIN, REGISTRO, ONBOARDING, PRINCIPAL, AÑADIR_GASTO, AÑADIR_INGRESO
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CashTrackApp()
        }
    }
}

@Composable
fun CashTrackApp() {
    var pantallaActual by remember { mutableStateOf(Destino.LOGIN) }
    var userToken by remember { mutableStateOf<String?>(null) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        when (pantallaActual) {
            Destino.LOGIN -> {
                LoginScreen(
                    onLoginSuccess = { token, needsOnboarding ->
                        userToken = token
                        pantallaActual = if (needsOnboarding) Destino.ONBOARDING else Destino.PRINCIPAL
                    },
                    onRegisterNavigate = { pantallaActual = Destino.REGISTRO }
                )
            }
            Destino.REGISTRO -> {
                RegisterScreen(onBackToLogin = { pantallaActual = Destino.LOGIN })
            }
            Destino.ONBOARDING -> {
                OnboardingScreen(onSuccess = { pantallaActual = Destino.PRINCIPAL })
            }
            Destino.PRINCIPAL -> {
                PantallaPrincipal(
                    token = userToken ?: "",
                    onLogOutClick = {
                        userToken = null
                        pantallaActual = Destino.LOGIN
                    },
                    // 2. Pasamos las acciones para navegar a las pantallas correspondientes
                    onNavigateToAnadirGasto = { pantallaActual = Destino.AÑADIR_GASTO },
                    onNavigateToAnadirIngreso = { pantallaActual = Destino.AÑADIR_INGRESO }
                )
            }
            Destino.AÑADIR_GASTO -> {
                // TODO: Crea o pega aquí tu componente de pantalla para registrar un gasto
                PantallaGastos(onBack = { pantallaActual = Destino.PRINCIPAL })
            }
            Destino.AÑADIR_INGRESO -> {
                // TODO: Crea o pega aquí tu componente de pantalla para registrar un ingreso
                PantallaIngresos(onBack = { pantallaActual = Destino.PRINCIPAL })
            }
        }
    }
}

