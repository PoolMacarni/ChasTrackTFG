package com.example.cashtrack

data class LoginResponse(
    val access_token: String,
    val token_type: String,
    val user_id: String? = null,
    val needs_onboarding: Boolean = false // Campo para saber si es nuevo o no tiene ajustes
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val email: String,
    val password: String,
    val full_name: String
)

data class RegisterResponse(
    val message: String,
    val id: String
)

// --- MODELOS PARA ONBOARDING ---

data class SettingsOnboardingRequest(
    val id_usuario: String,
    val moneda: String,
    val balance_inicial: Double,
    val limite_gasto_mensual: Double,
    val objetivo_ahorro: Double,
    val fecha_objetivo: String, // Formato ISO 8601: 2026-12-31T23:59:59Z
    val gastos_mensuales_fijos: Double,
    val ingresos_mensuales_fijos: Double
)

data class OnboardingResponse(
    val status: String,
    val message: String
)

// --- OTROS MODELOS ---

data class TransactionRequest(
    val user_id: String,
    val tipo: String,
    val category_id: String,
    val cuantia: Double,
    val descripcion: String,
    val recurrente: Boolean = false
)

data class TransactionResponse(
    val message: String,
    val id: String
)

data class DashboardResponse(
    val balance_total: Double,
    val total_ingresos: Double,
    val total_gastos: Double,
    val movimientos_count: Int
)

data class Category(
    val id: String,
    val nombre: String,
    val icono: String,
    val color: String,
    val tipo: String
)

data class SettingsResponse(
    val id: String,
    val id_usuario: String,
    val moneda: String,
    val limite_gasto_mensual: Double,
    val objetivo_ahorro: Double,
    val fecha_objetivo: String?, // Ponemos "?" por si la fecha viene vacía (null)
    val premium: Boolean,
    val gastos_mensuales_fijos: Double,
    val ingresos_mensuales_fijos: Double,
    val balance_inicial: Double
)
