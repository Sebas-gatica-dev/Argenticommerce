package com.sgdev.argenticommercemobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sgdev.argenticommercemobile.data.model.Collaborator
import com.sgdev.argenticommercemobile.data.model.PermissionOption
import com.sgdev.argenticommercemobile.data.model.Product
import com.sgdev.argenticommercemobile.ui.app.ArgentiViewModel
import com.sgdev.argenticommercemobile.ui.app.roleLabels
import com.sgdev.argenticommercemobile.ui.app.templatePresetsJson
import com.sgdev.argenticommercemobile.ui.components.ArgentiCard
import com.sgdev.argenticommercemobile.ui.components.Pill
import com.sgdev.argenticommercemobile.ui.components.SectionSubtitle
import com.sgdev.argenticommercemobile.ui.components.StatusLine
import com.sgdev.argenticommercemobile.ui.theme.ArgentiBrand3
import com.sgdev.argenticommercemobile.ui.theme.ArgentiLine
import com.sgdev.argenticommercemobile.ui.theme.ArgentiMuted
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PanelScreen(
    viewModel: ArgentiViewModel,
    onGoStorefront: () -> Unit,
) {
    val uiState = viewModel.uiState

    if (uiState.panelLoading) {
        Column(modifier = Modifier.padding(16.dp)) {
            ArgentiCard { Text("Cargando panel...") }
        }
        return
    }

    if (uiState.token == null || uiState.profile == null) {
        Column(modifier = Modifier.padding(16.dp)) {
            ArgentiCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Panel ArgentiCommerce", style = MaterialTheme.typography.headlineLarge)
                    SectionSubtitle(text = "Necesitas iniciar sesion para continuar")
                }
            }
        }
        return
    }

    val can = viewModel.capabilities()
    val modules = viewModel.moduleVisibility()
    val subscriptionBlocked = viewModel.subscriptionBlocked()

    var productName by rememberSaveable { mutableStateOf("") }
    var productDescription by rememberSaveable { mutableStateOf("") }
    var productBasePrice by rememberSaveable { mutableStateOf("") }
    var productCurrentPrice by rememberSaveable { mutableStateOf("") }
    var productStock by rememberSaveable { mutableStateOf("") }
    var productCategory by rememberSaveable { mutableStateOf("") }
    var productTags by rememberSaveable { mutableStateOf("") }
    var productImageUrl by rememberSaveable { mutableStateOf("https://picsum.photos/seed/mobile/800/600") }

    var inflationPercent by rememberSaveable { mutableStateOf("") }
    var inflationCategory by rememberSaveable { mutableStateOf("") }
    var inflationTag by rememberSaveable { mutableStateOf("") }

    var newTenantCollaboratorName by rememberSaveable { mutableStateOf("") }
    var newTenantCollaboratorEmail by rememberSaveable { mutableStateOf("") }
    var newTenantCollaboratorPassword by rememberSaveable { mutableStateOf("") }

    var newPlatformCollaboratorName by rememberSaveable { mutableStateOf("") }
    var newPlatformCollaboratorEmail by rememberSaveable { mutableStateOf("") }
    var newPlatformCollaboratorPassword by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ArgentiCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Panel de ${uiState.profile.displayName}", style = MaterialTheme.typography.headlineLarge)
                SectionSubtitle(
                    text = "Scope: ${uiState.profile.scope} | Tenant: ${uiState.profile.tenantId ?: "N/A"} | Suscripcion: ${uiState.subscription?.status ?: "N/A"}",
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.profile.roles.forEach { role ->
                        Pill(text = roleLabels[role] ?: role.removePrefix("ROLE_"))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onGoStorefront, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3CE8C3), contentColor = ArgentiBrand3)) {
                        Text("Ver storefront")
                    }
                    Button(onClick = { viewModel.hydrate() }) {
                        Text("Refrescar")
                    }
                    Button(onClick = { viewModel.logout() }) {
                        Text("Cerrar sesion")
                    }
                }
                if (subscriptionBlocked) {
                    Text(text = "Suscripcion inactiva: se bloquean operaciones de escritura en tenant.", color = MaterialTheme.colorScheme.error)
                }
                StatusLine(error = uiState.error, message = uiState.message)
            }
        }

        ArgentiCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Matriz de acceso por rol", style = MaterialTheme.typography.titleLarge)

                // Este bloque refleja visualmente que modulos estan habilitados por permisos atomicos.
                modules.forEach { module ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = ArgentiLine,
                                shape = RoundedCornerShape(12.dp),
                            )
                            .background(
                                color = if (module.visible) Color(0xFFECFBF6) else Color(0xFFFFF7F8),
                                shape = RoundedCornerShape(12.dp),
                            )
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(module.title, fontWeight = FontWeight.SemiBold)
                        Text(if (module.visible) "Visible" else "Oculto", color = ArgentiMuted)
                    }
                }
            }
        }

        if (can.productRead || can.productWrite) {
            ArgentiCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Catalogo", style = MaterialTheme.typography.titleLarge)
                    if (uiState.products.isEmpty()) {
                        SectionSubtitle(text = "No hay productos todavia")
                    }
                    uiState.products.forEach { product ->
                        ProductRow(product)
                    }
                }
            }
        }

        if (can.productWrite) {
            ArgentiCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Nuevo producto", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(value = productName, onValueChange = { productName = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = productDescription, onValueChange = { productDescription = it }, label = { Text("Descripcion") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = productBasePrice,
                            onValueChange = { productBasePrice = it },
                            label = { Text("Precio base") },
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = productCurrentPrice,
                            onValueChange = { productCurrentPrice = it },
                            label = { Text("Precio actual") },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = productStock, onValueChange = { productStock = it }, label = { Text("Stock") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = productCategory, onValueChange = { productCategory = it }, label = { Text("Categoria") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = productTags, onValueChange = { productTags = it }, label = { Text("tags,separados,por,coma") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = productImageUrl, onValueChange = { productImageUrl = it }, label = { Text("Image URL") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            viewModel.createProduct(
                                name = productName,
                                description = productDescription,
                                basePrice = productBasePrice,
                                currentPrice = productCurrentPrice,
                                stock = productStock,
                                category = productCategory,
                                tags = productTags,
                                imageUrl = productImageUrl,
                            )
                        },
                        enabled = !uiState.actionLoading && !subscriptionBlocked,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ArgentiBrand3),
                    ) {
                        Text(if (uiState.actionLoading) "Guardando..." else "Guardar producto")
                    }
                }
            }
        }

        if (can.pricing) {
            ArgentiCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Ajuste por inflacion", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(value = inflationPercent, onValueChange = { inflationPercent = it }, label = { Text("% (+10 / -5)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = inflationCategory, onValueChange = { inflationCategory = it }, label = { Text("Categoria (opcional)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = inflationTag, onValueChange = { inflationTag = it }, label = { Text("Tag (opcional)") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = { viewModel.bulkAdjust(inflationPercent, inflationCategory, inflationTag) },
                        enabled = !uiState.actionLoading && !subscriptionBlocked,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (uiState.actionLoading) "Aplicando..." else "Aplicar ajuste masivo")
                    }
                }
            }
        }

        if (can.design) {
            ArgentiCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Plantillas ecommerce", style = MaterialTheme.typography.titleLarge)
                    SectionSubtitle(text = "Selecciona variante A/B/C y ajusta secciones en JSON.")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        templatePresetsJson.keys.forEach { templateCode ->
                            Button(
                                onClick = { viewModel.applyTemplatePreset(templateCode) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (uiState.selectedTemplateCode == templateCode) ArgentiBrand3 else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (uiState.selectedTemplateCode == templateCode) Color.White else MaterialTheme.colorScheme.onSurface,
                                ),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(templateCode)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = uiState.layoutEditor,
                        onValueChange = { viewModel.updateLayoutEditor(it) },
                        label = { Text("Layout JSON") },
                        minLines = 10,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = { viewModel.saveLayout() },
                        enabled = !uiState.actionLoading && !subscriptionBlocked,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (uiState.actionLoading) "Guardando..." else "Guardar plantilla y secciones")
                    }
                }
            }
        }

        if (can.flags) {
            ArgentiCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Feature flags del tenant", style = MaterialTheme.typography.titleLarge)
                    uiState.flags.forEach { flag ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ArgentiLine, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = flag.key, fontWeight = FontWeight.SemiBold)
                                Text(text = if (flag.enabled) "ACTIVO" else "INACTIVO", color = ArgentiMuted)
                            }
                            Button(
                                onClick = { viewModel.toggleFlag(flag.key, !flag.enabled) },
                                enabled = !uiState.actionLoading && !subscriptionBlocked,
                            ) {
                                Text("Toggle")
                            }
                        }
                    }
                }
            }
        }

        if (can.tenantCollaboratorManage) {
            TenantCollaboratorsCard(
                options = uiState.tenantPermissionOptions,
                collaborators = uiState.tenantCollaborators,
                selectedForNew = uiState.newTenantPermissions,
                drafts = uiState.collaboratorPermissionDrafts,
                blocked = subscriptionBlocked,
                loading = uiState.actionLoading,
                newName = newTenantCollaboratorName,
                onNewNameChange = { newTenantCollaboratorName = it },
                newEmail = newTenantCollaboratorEmail,
                onNewEmailChange = { newTenantCollaboratorEmail = it },
                newPassword = newTenantCollaboratorPassword,
                onNewPasswordChange = { newTenantCollaboratorPassword = it },
                onToggleNew = viewModel::toggleNewTenantPermission,
                onCreate = {
                    viewModel.createTenantCollaborator(
                        displayName = newTenantCollaboratorName,
                        email = newTenantCollaboratorEmail,
                        password = newTenantCollaboratorPassword,
                    )
                },
                onToggleDraft = viewModel::toggleCollaboratorPermission,
                onSaveDraft = viewModel::saveTenantCollaboratorPermissions,
            )
        }

        if (can.platformTenantRead) {
            ArgentiCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Tenants de plataforma", style = MaterialTheme.typography.titleLarge)
                    uiState.tenants.forEach { tenant ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ArgentiLine, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                        ) {
                            Text(text = tenant.name, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${tenant.slug}.argenticommerce | ${tenant.selectedTemplate} | ${tenant.subscriptionStatus}",
                                color = ArgentiMuted,
                            )
                        }
                    }
                }
            }
        }

        if (can.platformCollaboratorWrite) {
            ArgentiCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Crear colaborador de plataforma", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(value = newPlatformCollaboratorName, onValueChange = { newPlatformCollaboratorName = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newPlatformCollaboratorEmail, onValueChange = { newPlatformCollaboratorEmail = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newPlatformCollaboratorPassword, onValueChange = { newPlatformCollaboratorPassword = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth())

                    PermissionCheckboxes(
                        options = com.sgdev.argenticommercemobile.ui.app.platformPermissionOptions,
                        selected = uiState.newPlatformPermissions,
                        onToggle = viewModel::toggleNewPlatformPermission,
                    )

                    Button(
                        onClick = {
                            viewModel.createPlatformCollaborator(
                                displayName = newPlatformCollaboratorName,
                                email = newPlatformCollaboratorEmail,
                                password = newPlatformCollaboratorPassword,
                            )
                        },
                        enabled = !uiState.actionLoading,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (uiState.actionLoading) "Creando..." else "Crear colaborador plataforma")
                    }
                }
            }
        }

        StatusLine(error = uiState.error, message = uiState.message)
    }
}

@Composable
private fun ProductRow(product: Product) {
    val money = rememberCurrency()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ArgentiLine, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(text = product.name, style = MaterialTheme.typography.titleMedium)
        Text(text = product.category, color = ArgentiMuted)
        Text(text = money.format(product.currentPrice), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TenantCollaboratorsCard(
    options: List<PermissionOption>,
    collaborators: List<Collaborator>,
    selectedForNew: Set<String>,
    drafts: Map<String, Set<String>>,
    blocked: Boolean,
    loading: Boolean,
    newName: String,
    onNewNameChange: (String) -> Unit,
    newEmail: String,
    onNewEmailChange: (String) -> Unit,
    newPassword: String,
    onNewPasswordChange: (String) -> Unit,
    onToggleNew: (String) -> Unit,
    onCreate: () -> Unit,
    onToggleDraft: (String, String) -> Unit,
    onSaveDraft: (String) -> Unit,
) {
    ArgentiCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Colaboradores del tenant", style = MaterialTheme.typography.titleLarge)
            SectionSubtitle(text = "Define exactamente que secciones ve cada colaborador.")

            OutlinedTextField(value = newName, onValueChange = onNewNameChange, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = newEmail, onValueChange = onNewEmailChange, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = newPassword, onValueChange = onNewPasswordChange, label = { Text("Password") }, modifier = Modifier.fillMaxWidth())

            PermissionCheckboxes(options = options, selected = selectedForNew, onToggle = onToggleNew)

            Button(onClick = onCreate, enabled = !blocked && !loading, modifier = Modifier.fillMaxWidth()) {
                Text(if (loading) "Creando..." else "Crear colaborador tenant")
            }

            collaborators.forEach { collaborator ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ArgentiLine, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(text = collaborator.displayName, style = MaterialTheme.typography.titleMedium)
                    Text(text = collaborator.email, color = ArgentiMuted)
                    PermissionCheckboxes(
                        options = options,
                        selected = drafts[collaborator.id].orEmpty(),
                        onToggle = { code -> onToggleDraft(collaborator.id, code) },
                    )
                    Button(onClick = { onSaveDraft(collaborator.id) }, enabled = !blocked && !loading) {
                        Text("Guardar permisos")
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionCheckboxes(
    options: List<PermissionOption>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ArgentiLine, RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Checkbox(checked = selected.contains(option.code), onCheckedChange = { onToggle(option.code) })
                Text(text = option.label, modifier = Modifier.weight(1f))
                Text(text = option.code, style = MaterialTheme.typography.bodySmall, color = ArgentiMuted, modifier = Modifier.width(120.dp))
            }
        }
    }
}

@Composable
private fun rememberCurrency(): NumberFormat {
    return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-AR"))
}
