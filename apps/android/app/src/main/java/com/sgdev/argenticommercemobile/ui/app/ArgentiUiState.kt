package com.sgdev.argenticommercemobile.ui.app

import com.sgdev.argenticommercemobile.data.model.Collaborator
import com.sgdev.argenticommercemobile.data.model.FeatureFlag
import com.sgdev.argenticommercemobile.data.model.PermissionOption
import com.sgdev.argenticommercemobile.data.model.Product
import com.sgdev.argenticommercemobile.data.model.StoreLayout
import com.sgdev.argenticommercemobile.data.model.TenantSubscription
import com.sgdev.argenticommercemobile.data.model.TenantSummary
import com.sgdev.argenticommercemobile.data.model.UserProfile

enum class MainDestination(val label: String) {
    HOME("Inicio"),
    PRICING("Pricing"),
    REGISTER("Registro"),
    LOGIN("Login"),
    PANEL("Panel"),
    STOREFRONT("Tienda"),
}

data class CapabilityFlags(
    val productRead: Boolean = false,
    val productWrite: Boolean = false,
    val design: Boolean = false,
    val pricing: Boolean = false,
    val flags: Boolean = false,
    val tenantCollaboratorManage: Boolean = false,
    val platformTenantRead: Boolean = false,
    val platformCollaboratorWrite: Boolean = false,
)

data class ModuleVisibility(
    val id: String,
    val title: String,
    val visible: Boolean,
)

data class StorefrontUiState(
    val tenantSlug: String = "mateando",
    val loading: Boolean = false,
    val error: String? = null,
    val layout: StoreLayout? = null,
    val products: List<Product> = emptyList(),
    val checkoutLoading: Boolean = false,
    val checkoutError: String? = null,
)

data class ArgentiUiState(
    val bootstrapping: Boolean = true,
    val panelLoading: Boolean = false,
    val actionLoading: Boolean = false,
    val token: String? = null,
    val profile: UserProfile? = null,
    val products: List<Product> = emptyList(),
    val layout: StoreLayout? = null,
    val layoutEditor: String = "",
    val selectedTemplateCode: String = "TEMPLATE_A",
    val flags: List<FeatureFlag> = emptyList(),
    val subscription: TenantSubscription? = null,
    val tenants: List<TenantSummary> = emptyList(),
    val tenantPermissionOptions: List<PermissionOption> = emptyList(),
    val tenantCollaborators: List<Collaborator> = emptyList(),
    val collaboratorPermissionDrafts: Map<String, Set<String>> = emptyMap(),
    val newTenantPermissions: Set<String> = mandatoryTenantPermissions,
    val newPlatformPermissions: Set<String> = mandatoryPlatformPermissions,
    val error: String? = null,
    val message: String? = null,
    val storefront: StorefrontUiState = StorefrontUiState(),
    val destination: MainDestination = MainDestination.HOME,
)
