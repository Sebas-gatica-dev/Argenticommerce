package com.sgdev.argenticommercemobile.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sgdev.argenticommercemobile.ui.app.ArgentiUiState
import com.sgdev.argenticommercemobile.ui.components.ArgentiCard
import com.sgdev.argenticommercemobile.ui.components.BrandWordmark
import com.sgdev.argenticommercemobile.ui.components.SectionSubtitle
import com.sgdev.argenticommercemobile.ui.components.StatusLine
import com.sgdev.argenticommercemobile.ui.theme.ArgentiBrand
import com.sgdev.argenticommercemobile.ui.theme.ArgentiBrand2
import com.sgdev.argenticommercemobile.ui.theme.ArgentiBrand3

@Composable
fun HomeScreen(
    onGoRegister: () -> Unit,
    onGoPricing: () -> Unit,
    onGoStore: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ArgentiCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BrandWordmark(large = true)
                Text(
                    text = "Ecommerce multi-tenant listo para vender",
                    style = MaterialTheme.typography.headlineLarge,
                    color = ArgentiBrand3,
                )
                SectionSubtitle(
                    text = "ArgentiCommerce te da storefront, panel de gestion, Checkout Pro y webhooks idempotentes para lanzar tiendas multi-vendedor.",
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onGoRegister, colors = ButtonDefaults.buttonColors(containerColor = ArgentiBrand3)) {
                        Text("Crear tienda")
                    }
                    Button(onClick = onGoPricing, colors = ButtonDefaults.buttonColors(containerColor = ArgentiBrand2, contentColor = ArgentiBrand3)) {
                        Text("Ver planes")
                    }
                    Button(onClick = onGoStore) {
                        Text("Demo storefront")
                    }
                }
            }
        }

        ArgentiCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiItem(title = "3 variantes Tailstore", body = "Template A/B/C con modo edicion liviano y secciones persistidas por tenant.")
                KpiItem(title = "RBAC granular", body = "Roles Admin, Colaborador, Vendedor y Comprador con permisos atomicos.")
                KpiItem(title = "Pagos confiables", body = "Checkout Pro + confirmacion por webhook + idempotencia.")
            }
        }
    }
}

@Composable
private fun KpiItem(title: String, body: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        SectionSubtitle(text = body)
    }
}

@Composable
fun PricingScreen() {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PlanCard(
            name = "Starter",
            price = "$14.990 / mes",
            bullets = listOf("1 tienda activa", "Catalogo + Checkout Pro", "Plantillas A/B/C"),
        )

        PlanCard(
            name = "Growth",
            price = "$39.990 / mes",
            bullets = listOf("Hasta 5 tiendas", "Feature flags avanzados", "Marketplace OAuth skeleton"),
        )

        ArgentiCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Extras opcionales", style = MaterialTheme.typography.titleLarge)
                SectionSubtitle(text = "ARCA, inventario QR y modulos de crecimiento se activan por tenant con feature flags.")
            }
        }
    }
}

@Composable
private fun PlanCard(name: String, price: String, bullets: List<String>) {
    ArgentiCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = name, style = MaterialTheme.typography.titleLarge)
            Text(text = price, style = MaterialTheme.typography.titleMedium, color = ArgentiBrand)
            bullets.forEach { bullet ->
                Text(text = "- $bullet", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun RegisterScreen(
    uiState: ArgentiUiState,
    onRegister: (tenantName: String, tenantSlug: String, ownerName: String, ownerEmail: String, ownerPassword: String) -> Unit,
) {
    var tenantName by rememberSaveable { mutableStateOf("") }
    var tenantSlug by rememberSaveable { mutableStateOf("") }
    var ownerName by rememberSaveable { mutableStateOf("") }
    var ownerEmail by rememberSaveable { mutableStateOf("") }
    var ownerPassword by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ArgentiCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Registro de vendedor", style = MaterialTheme.typography.headlineLarge)
                SectionSubtitle(text = "Crea tu tenant y usuario owner en un solo paso.")

                OutlinedTextField(value = tenantName, onValueChange = { tenantName = it }, label = { Text("Nombre de la tienda") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = tenantSlug, onValueChange = { tenantSlug = it }, label = { Text("slug (ej: mateando)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text("Nombre owner") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = ownerEmail, onValueChange = { ownerEmail = it }, label = { Text("Email owner") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = ownerPassword, onValueChange = { ownerPassword = it }, label = { Text("Password minimo 8") }, modifier = Modifier.fillMaxWidth())

                Button(
                    onClick = { onRegister(tenantName, tenantSlug, ownerName, ownerEmail, ownerPassword) },
                    enabled = !uiState.actionLoading,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ArgentiBrand3),
                ) {
                    Text(if (uiState.actionLoading) "Creando..." else "Crear tienda")
                }

                StatusLine(error = uiState.error, message = uiState.message)
            }
        }
    }
}

@Composable
fun LoginScreen(
    uiState: ArgentiUiState,
    onLogin: (email: String, password: String) -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("seller@mateando.local") }
    var password by rememberSaveable { mutableStateOf("password") }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ArgentiCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Login del panel", style = MaterialTheme.typography.headlineLarge)
                SectionSubtitle(text = "Demo seed: admin@argenti.local, collab@argenti.local, seller@mateando.local / password")

                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth())

                Button(
                    onClick = { onLogin(email, password) },
                    enabled = !uiState.actionLoading,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ArgentiBrand3),
                ) {
                    Text(if (uiState.actionLoading) "Entrando..." else "Entrar")
                }

                StatusLine(error = uiState.error, message = uiState.message)
            }
        }

        ArgentiCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Tips", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "- Usa datos demo para validar permisos por rol.", style = MaterialTheme.typography.bodyMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "- Si no conecta, revisa API_BASE_URL en build.gradle.kts.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
