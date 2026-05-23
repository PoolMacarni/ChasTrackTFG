package com.example.cashtrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.cashtrack.pantallas.LoginScreen
import com.example.cashtrack.pantallas.OnboardingScreen
import com.example.cashtrack.pantallas.PantallaChatbot
import com.example.cashtrack.pantallas.PantallaGastos
import com.example.cashtrack.pantallas.PantallaIngresos
import com.example.cashtrack.pantallas.PantallaPrincipal
import com.example.cashtrack.pantallas.RegisterScreen
import com.example.cashtrack.pantallas.PantallaPerfil
import com.example.cashtrack.pantallas.PantallaConfig
import com.example.cashtrack.pantallas.PantallaPremium // <-- Asegúrate de importar la pantalla Premium

enum class Destino {
    LOGIN, REGISTRO, ONBOARDING, PRINCIPAL, AÑADIR_GASTO, AÑADIR_INGRESO, PERFIL, CONFIGURACION, PREMIUM, CHATBOT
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
            Destino.CHATBOT -> {
                PantallaChatbot(onBack = { pantallaActual = Destino.PRINCIPAL })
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
                    onNavigateToAnadirGasto = { pantallaActual = Destino.AÑADIR_GASTO },
                    onNavigateToAnadirIngreso = { pantallaActual = Destino.AÑADIR_INGRESO },
                    onNavigateToPerfil = { pantallaActual = Destino.PERFIL },
                    onNavigateToConfig = { pantallaActual = Destino.CONFIGURACION },
                    onNavigateToPremium = { pantallaActual = Destino.PREMIUM },
                    onNavigateToChatbot = { pantallaActual = Destino.CHATBOT } // <-- NAVEGA A LA IA AQUÍ
                )
            }
            Destino.AÑADIR_GASTO -> {
                PantallaGastos(onBack = { pantallaActual = Destino.PRINCIPAL })
            }
            Destino.AÑADIR_INGRESO -> {
                PantallaIngresos(onBack = { pantallaActual = Destino.PRINCIPAL })
            }
            Destino.PERFIL -> {
                PantallaPerfil(
                    onLogOutClick = {
                        userToken = null
                        pantallaActual = Destino.LOGIN
                    },
                    onNavigateToHome = {
                        pantallaActual = Destino.PRINCIPAL
                    },
                    onNavigateToConfig = {
                        pantallaActual = Destino.CONFIGURACION // O como se llame tu destino de ajustes
                    },
                    onNavigateToPremium = {
                        pantallaActual = Destino.PREMIUM
                    },
                    onNavigateToAnadir = {
                        pantallaActual = Destino.PRINCIPAL // O puedes mandarlo a Destino.GASTOS si lo prefieres
                    }
                )
            }
            Destino.CONFIGURACION -> {
                PantallaConfig(
                    onNavigateToHome = { pantallaActual = Destino.PRINCIPAL },
                    onNavigateToPerfil = { pantallaActual = Destino.PERFIL },
                    onNavigateToPremium = { pantallaActual = Destino.PREMIUM },
                    onNavigateToAnadirGasto = { pantallaActual = Destino.AÑADIR_GASTO }
                )
            }
            Destino.PREMIUM -> { // <-- ADAPTADO
                PantallaPremium(
                    onNavigateToHome = { pantallaActual = Destino.PRINCIPAL },
                    onNavigateToPerfil = { pantallaActual = Destino.PERFIL },
                    onNavigateToConfig = { pantallaActual = Destino.CONFIGURACION },
                    onNavigateToAnadirGasto = { pantallaActual = Destino.AÑADIR_GASTO }
                )
            }
        }
    }
}