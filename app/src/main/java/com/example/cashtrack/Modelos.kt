package com.example.cashtrack

data class LoginResponse(
    val access_token: String,
    val token_type: String,
    val user_id: String? = null,
    val needs_onboarding: Boolean = false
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
    val fecha_objetivo: String,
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

data class CategorySummary(
    val nombre: String,
    val color: String, // Hexadecimal ej: "#FF0000"
    val total: Double
)



// ACTUALIZA TU DASHBOARDRESPONSE EXISTENTE PARA QUE QUEDE ASÍ:
data class DashboardResponse(
    val balance_total: Double,
    val total_ingresos: Double,
    val total_gastos: Double,
    val movimientos_count: Int,
    val gastos_por_categoria: List<CategorySummary>,
    val ingresos_por_categoria: List<CategorySummary>,
    val objetivo_ahorro: Double,       // Nuevo
    val fecha_objetivo: String?,    // Nuevo (Llega como String formateado ISO)
    val ahorro_mensual: List<AhorroMensual>
    )

data class Category(
    val id: String,
    val nombre: String,
    val icono: String,
    val color: String,
    val tipo: String
)

data class AhorroMensual(
    val mes: String,
    val ahorro: Double
)

data class SettingsResponse(
    val id: String,
    val id_usuario: String,
    val moneda: String,
    val balance_inicial: Double,
    val limite_gasto_mensual: Double,
    val objetivo_ahorro: Double,
    val fecha_objetivo: String?,
    val premium: Boolean,
    val gastos_mensuales_fijos: Double,
    val ingresos_mensuales_fijos: Double,
    val email: String
)

data class PremiumRequest(
    val user_id: String,
    val premium_status: Boolean
)