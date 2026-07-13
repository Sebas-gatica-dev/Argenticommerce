package com.sgdev.argenticommercemobile.ui.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sgdev.argenticommercemobile.data.AuthTokenStore
import com.sgdev.argenticommercemobile.data.model.BulkPriceAdjustmentRequest
import com.sgdev.argenticommercemobile.data.model.CheckoutItemRequest
import com.sgdev.argenticommercemobile.data.model.CheckoutRequest
import com.sgdev.argenticommercemobile.data.model.Collaborator
import com.sgdev.argenticommercemobile.data.model.CreateCollaboratorRequest
import com.sgdev.argenticommercemobile.data.model.FeatureFlag
import com.sgdev.argenticommercemobile.data.model.LayoutUpdateRequest
import com.sgdev.argenticommercemobile.data.model.PermissionOption
import com.sgdev.argenticommercemobile.data.model.Product
import com.sgdev.argenticommercemobile.data.model.ProductUpsertRequest
import com.sgdev.argenticommercemobile.data.model.RegisterSellerRequest
import com.sgdev.argenticommercemobile.data.model.StoreLayout
import com.sgdev.argenticommercemobile.data.model.TenantSubscription
import com.sgdev.argenticommercemobile.data.model.TenantSummary
import com.sgdev.argenticommercemobile.data.model.UserProfile
import com.sgdev.argenticommercemobile.data.network.toUserMessage
import com.sgdev.argenticommercemobile.data.repository.ArgentiRepository
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

class ArgentiViewModel(
    private val repository: ArgentiRepository,
    private val tokenStore: AuthTokenStore,
) : ViewModel() {

    private val gsonPretty = GsonBuilder().setPrettyPrinting().create()

    var uiState by mutableStateOf(ArgentiUiState())
        private set

    init {
        bootstrap()
    }

    fun selectDestination(destination: MainDestination) {
        uiState = uiState.copy(destination = destination)
    }

    fun clearFlashMessages() {
        uiState = uiState.copy(error = null, message = null)
    }

    fun updateLayoutEditor(content: String) {
        uiState = uiState.copy(layoutEditor = content)
    }

    fun updateStorefrontTenantSlug(slug: String) {
        uiState = uiState.copy(storefront = uiState.storefront.copy(tenantSlug = slug))
    }

    fun bootstrap() {
        val token = tokenStore.readToken()
        uiState = uiState.copy(token = token, bootstrapping = false)
        if (token != null) {
            hydrate(token)
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            uiState = uiState.copy(error = "Completa email y password", message = null)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, error = null, message = null)

            runCatching {
                repository.login(email.trim(), password)
            }.onSuccess { response ->
                tokenStore.saveToken(response.accessToken)
                uiState = uiState.copy(
                    token = response.accessToken,
                    actionLoading = false,
                    destination = MainDestination.PANEL,
                    message = "Sesion iniciada",
                )
                hydrate(response.accessToken)
            }.onFailure { throwable ->
                uiState = uiState.copy(actionLoading = false, error = throwable.toUserMessage())
            }
        }
    }

    fun registerSeller(
        tenantName: String,
        tenantSlug: String,
        ownerDisplayName: String,
        ownerEmail: String,
        ownerPassword: String,
    ) {
        val normalizedSlug = tenantSlug.trim().lowercase()
        val slugRegex = Regex("^[a-z0-9-]+$")

        if (tenantName.trim().length < 2) {
            uiState = uiState.copy(error = "Nombre de tienda invalido", message = null)
            return
        }
        if (!slugRegex.matches(normalizedSlug) || normalizedSlug.length < 3) {
            uiState = uiState.copy(error = "Slug invalido: usa minusculas, numeros o guiones", message = null)
            return
        }
        if (!ownerEmail.contains("@")) {
            uiState = uiState.copy(error = "Email owner invalido", message = null)
            return
        }
        if (ownerPassword.length < 8) {
            uiState = uiState.copy(error = "Password minimo 8 caracteres", message = null)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, error = null, message = null)
            runCatching {
                repository.registerSeller(
                    RegisterSellerRequest(
                        tenantName = tenantName.trim(),
                        tenantSlug = normalizedSlug,
                        ownerDisplayName = ownerDisplayName.trim(),
                        ownerEmail = ownerEmail.trim(),
                        ownerPassword = ownerPassword,
                    ),
                )
            }.onSuccess { response ->
                val slug = response.slug ?: normalizedSlug
                uiState = uiState.copy(
                    actionLoading = false,
                    message = "Tienda creada: $slug",
                    destination = MainDestination.LOGIN,
                )
            }.onFailure { throwable ->
                uiState = uiState.copy(actionLoading = false, error = throwable.toUserMessage())
            }
        }
    }

    fun logout() {
        tokenStore.clearToken()
        uiState = ArgentiUiState(
            bootstrapping = false,
            destination = MainDestination.LOGIN,
            storefront = uiState.storefront,
        )
    }

    fun hydrate() {
        val token = uiState.token ?: return
        hydrate(token)
    }

    private fun hydrate(token: String) {
        viewModelScope.launch {
            uiState = uiState.copy(panelLoading = true, error = null, message = null)

            runCatching {
                hydrateData(token)
            }.onSuccess { hydrated ->
                uiState = uiState.copy(
                    panelLoading = false,
                    token = token,
                    profile = hydrated.profile,
                    products = hydrated.products,
                    layout = hydrated.layout,
                    layoutEditor = hydrated.layoutEditor,
                    selectedTemplateCode = hydrated.selectedTemplateCode,
                    flags = hydrated.flags,
                    subscription = hydrated.subscription,
                    tenants = hydrated.tenants,
                    tenantPermissionOptions = hydrated.tenantPermissionOptions,
                    tenantCollaborators = hydrated.tenantCollaborators,
                    collaboratorPermissionDrafts = hydrated.collaboratorPermissionDrafts,
                    newTenantPermissions = withMandatory(hydrated.newTenantPermissions, mandatoryTenantPermissions),
                )
            }.onFailure { throwable ->
                uiState = uiState.copy(panelLoading = false, error = throwable.toUserMessage())
            }
        }
    }

    fun createProduct(
        name: String,
        description: String,
        basePrice: String,
        currentPrice: String,
        stock: String,
        category: String,
        tags: String,
        imageUrl: String,
    ) {
        val token = uiState.token ?: return
        if (isTenantWriteBlocked()) {
            uiState = uiState.copy(error = "Suscripcion inactiva: operacion bloqueada", message = null)
            return
        }

        val parsedBasePrice = basePrice.toDoubleOrNull()
        val parsedCurrentPrice = currentPrice.toDoubleOrNull()
        val parsedStock = stock.toIntOrNull()

        if (name.trim().length < 2 || description.trim().length < 2 || category.trim().length < 2) {
            uiState = uiState.copy(error = "Completa nombre, descripcion y categoria", message = null)
            return
        }
        if (parsedBasePrice == null || parsedCurrentPrice == null || parsedStock == null || parsedBasePrice < 0 || parsedCurrentPrice < 0 || parsedStock < 0) {
            uiState = uiState.copy(error = "Precios/stock invalidos", message = null)
            return
        }
        if (!imageUrl.startsWith("http")) {
            uiState = uiState.copy(error = "Image URL invalida", message = null)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, error = null, message = null)
            runCatching {
                repository.createTenantProduct(
                    token = token,
                    request = ProductUpsertRequest(
                        name = name.trim(),
                        description = description.trim(),
                        basePrice = parsedBasePrice,
                        currentPrice = parsedCurrentPrice,
                        stock = parsedStock,
                        category = category.trim(),
                        tags = tags.split(',').map { it.trim() }.filter { it.isNotBlank() },
                        imageUrls = listOf(imageUrl.trim()),
                        visible = true,
                    ),
                )
                repository.tenantProducts(token)
            }.onSuccess { products ->
                uiState = uiState.copy(actionLoading = false, products = products, message = "Producto creado")
            }.onFailure { throwable ->
                uiState = uiState.copy(actionLoading = false, error = throwable.toUserMessage())
            }
        }
    }

    fun bulkAdjust(percentage: String, category: String, tag: String) {
        val token = uiState.token ?: return
        if (isTenantWriteBlocked()) {
            uiState = uiState.copy(error = "Suscripcion inactiva: operacion bloqueada", message = null)
            return
        }

        val parsed = percentage.toDoubleOrNull()
        if (parsed == null || parsed < -99 || parsed > 500) {
            uiState = uiState.copy(error = "Porcentaje invalido: rango permitido -99 a 500", message = null)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, error = null, message = null)
            runCatching {
                val response = repository.bulkAdjustPrice(
                    token = token,
                    request = BulkPriceAdjustmentRequest(
                        percentage = parsed,
                        category = category.takeIf { it.isNotBlank() },
                        tag = tag.takeIf { it.isNotBlank() },
                    ),
                )
                val products = repository.tenantProducts(token)
                response.updated to products
            }.onSuccess { (updated, products) ->
                uiState = uiState.copy(
                    actionLoading = false,
                    products = products,
                    message = "Ajuste aplicado en $updated productos",
                )
            }.onFailure { throwable ->
                uiState = uiState.copy(actionLoading = false, error = throwable.toUserMessage())
            }
        }
    }

    fun applyTemplatePreset(templateCode: String) {
        val preset = templatePresetsJson[templateCode] ?: return
        uiState = uiState.copy(selectedTemplateCode = templateCode, layoutEditor = preset)
    }

    fun saveLayout() {
        val token = uiState.token ?: return
        if (isTenantWriteBlocked()) {
            uiState = uiState.copy(error = "Suscripcion inactiva: operacion bloqueada", message = null)
            return
        }

        val parsed = runCatching {
            JsonParser.parseString(uiState.layoutEditor).asJsonObject
        }.getOrElse {
            uiState = uiState.copy(error = "JSON de layout invalido", message = null)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, error = null, message = null)
            runCatching {
                repository.updateTenantHomeLayout(
                    token = token,
                    request = LayoutUpdateRequest(
                        templateCode = uiState.selectedTemplateCode,
                        layout = parsed,
                    ),
                )
            }.onSuccess { layout ->
                uiState = uiState.copy(
                    actionLoading = false,
                    layout = layout,
                    layoutEditor = gsonPretty.toJson(layout.layout),
                    message = "Plantilla ${layout.templateCode} guardada",
                )
            }.onFailure { throwable ->
                uiState = uiState.copy(actionLoading = false, error = throwable.toUserMessage())
            }
        }
    }

    fun toggleFlag(key: String, enabled: Boolean) {
        val token = uiState.token ?: return
        if (isTenantWriteBlocked()) {
            uiState = uiState.copy(error = "Suscripcion inactiva: operacion bloqueada", message = null)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, error = null, message = null)
            runCatching {
                repository.upsertFlag(token = token, key = key, enabled = enabled)
            }.onSuccess { updated ->
                val nextFlags = uiState.flags.map {
                    if (it.key == updated.key) updated else it
                }
                uiState = uiState.copy(
                    actionLoading = false,
                    flags = nextFlags,
                    message = "Feature flag ${updated.key} = ${updated.enabled}",
                )
            }.onFailure { throwable ->
                uiState = uiState.copy(actionLoading = false, error = throwable.toUserMessage())
            }
        }
    }

    fun toggleNewTenantPermission(code: String) {
        val current = uiState.newTenantPermissions
        val next = if (current.contains(code)) current - code else current + code
        uiState = uiState.copy(newTenantPermissions = withMandatory(next, mandatoryTenantPermissions))
    }

    fun toggleCollaboratorPermission(collaboratorId: String, code: String) {
        val currentDraft = uiState.collaboratorPermissionDrafts[collaboratorId].orEmpty()
        val nextDraft = if (currentDraft.contains(code)) currentDraft - code else currentDraft + code

        uiState = uiState.copy(
            collaboratorPermissionDrafts = uiState.collaboratorPermissionDrafts + (
                collaboratorId to withMandatory(nextDraft, mandatoryTenantPermissions)
                ),
        )
    }

    fun createTenantCollaborator(displayName: String, email: String, password: String) {
        val token = uiState.token ?: return
        if (isTenantWriteBlocked()) {
            uiState = uiState.copy(error = "Suscripcion inactiva: operacion bloqueada", message = null)
            return
        }

        if (displayName.trim().length < 2 || !email.contains("@") || password.length < 8) {
            uiState = uiState.copy(error = "Datos invalidos para colaborador tenant", message = null)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, error = null, message = null)
            runCatching {
                repository.createTenantCollaborator(
                    token = token,
                    request = CreateCollaboratorRequest(
                        email = email.trim(),
                        password = password,
                        displayName = displayName.trim(),
                        permissions = withMandatory(uiState.newTenantPermissions, mandatoryTenantPermissions).toList(),
                    ),
                )
                repository.tenantCollaborators(token)
            }.onSuccess { collaborators ->
                uiState = uiState.copy(
                    actionLoading = false,
                    tenantCollaborators = collaborators,
                    message = "Colaborador tenant creado",
                )
            }.onFailure { throwable ->
                uiState = uiState.copy(actionLoading = false, error = throwable.toUserMessage())
            }
        }
    }

    fun saveTenantCollaboratorPermissions(collaboratorId: String) {
        val token = uiState.token ?: return
        if (isTenantWriteBlocked()) {
            uiState = uiState.copy(error = "Suscripcion inactiva: operacion bloqueada", message = null)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, error = null, message = null)
            val selectedPermissions = withMandatory(
                uiState.collaboratorPermissionDrafts[collaboratorId].orEmpty(),
                mandatoryTenantPermissions,
            )
            runCatching {
                repository.updateTenantCollaboratorPermissions(
                    token = token,
                    collaboratorId = collaboratorId,
                    permissions = selectedPermissions.toList(),
                )
            }.onSuccess { updated ->
                val nextList = uiState.tenantCollaborators.map {
                    if (it.id == updated.id) updated else it
                }
                uiState = uiState.copy(
                    actionLoading = false,
                    tenantCollaborators = nextList,
                    message = "Permisos actualizados para ${updated.displayName}",
                )
            }.onFailure { throwable ->
                uiState = uiState.copy(actionLoading = false, error = throwable.toUserMessage())
            }
        }
    }

    fun toggleNewPlatformPermission(code: String) {
        val current = uiState.newPlatformPermissions
        val next = if (current.contains(code)) current - code else current + code
        uiState = uiState.copy(newPlatformPermissions = withMandatory(next, mandatoryPlatformPermissions))
    }

    fun createPlatformCollaborator(displayName: String, email: String, password: String) {
        val token = uiState.token ?: return

        if (displayName.trim().length < 2 || !email.contains("@") || password.length < 8) {
            uiState = uiState.copy(error = "Datos invalidos para colaborador plataforma", message = null)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, error = null, message = null)
            runCatching {
                repository.createPlatformCollaborator(
                    token = token,
                    request = CreateCollaboratorRequest(
                        email = email.trim(),
                        password = password,
                        displayName = displayName.trim(),
                        permissions = withMandatory(uiState.newPlatformPermissions, mandatoryPlatformPermissions).toList(),
                    ),
                )
            }.onSuccess {
                uiState = uiState.copy(actionLoading = false, message = "Colaborador plataforma creado")
            }.onFailure { throwable ->
                uiState = uiState.copy(actionLoading = false, error = throwable.toUserMessage())
            }
        }
    }

    fun loadStorefront() {
        val tenantSlug = uiState.storefront.tenantSlug.trim().lowercase()
        if (tenantSlug.length < 2) {
            uiState = uiState.copy(storefront = uiState.storefront.copy(error = "Tenant slug invalido"))
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(storefront = uiState.storefront.copy(loading = true, error = null))
            runCatching {
                coroutineScope {
                    val layoutDeferred = async { repository.publicStoreLayout(tenantSlug) }
                    val productsDeferred = async { repository.publicProducts(tenantSlug) }
                    layoutDeferred.await() to productsDeferred.await()
                }
            }.onSuccess { (layout, products) ->
                uiState = uiState.copy(
                    storefront = uiState.storefront.copy(
                        tenantSlug = tenantSlug,
                        loading = false,
                        layout = layout,
                        products = products,
                        error = null,
                    ),
                )
            }.onFailure { throwable ->
                uiState = uiState.copy(
                    storefront = uiState.storefront.copy(
                        loading = false,
                        error = throwable.toUserMessage(),
                        layout = null,
                        products = emptyList(),
                    ),
                )
            }
        }
    }

    fun createCheckout(
        buyerEmail: String,
        selectedProductId: String,
        quantityText: String,
        onLaunchCheckout: (String) -> Unit,
    ) {
        val quantity = quantityText.toIntOrNull()?.coerceAtLeast(1) ?: 1
        val tenantSlug = uiState.storefront.tenantSlug.trim().lowercase()

        if (!buyerEmail.contains('@') || selectedProductId.isBlank()) {
            uiState = uiState.copy(
                storefront = uiState.storefront.copy(checkoutError = "Completa email y producto para checkout"),
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                storefront = uiState.storefront.copy(checkoutLoading = true, checkoutError = null),
            )
            runCatching {
                repository.createCheckout(
                    tenantSlug = tenantSlug,
                    request = CheckoutRequest(
                        buyerEmail = buyerEmail.trim(),
                        items = listOf(CheckoutItemRequest(productId = selectedProductId, quantity = quantity)),
                        successUrl = "${repository.webBaseUrl}/t/$tenantSlug?payment=success",
                        failureUrl = "${repository.webBaseUrl}/t/$tenantSlug?payment=failure",
                        pendingUrl = "${repository.webBaseUrl}/t/$tenantSlug?payment=pending",
                    ),
                )
            }.onSuccess { checkout ->
                uiState = uiState.copy(storefront = uiState.storefront.copy(checkoutLoading = false))
                onLaunchCheckout(checkout.initPoint)
            }.onFailure { throwable ->
                uiState = uiState.copy(
                    storefront = uiState.storefront.copy(
                        checkoutLoading = false,
                        checkoutError = throwable.toUserMessage(),
                    ),
                )
            }
        }
    }

    fun capabilities(): CapabilityFlags {
        val authorities = uiState.profile?.authorities?.toSet().orEmpty()
        return CapabilityFlags(
            productRead = authorities.contains("TENANT:PRODUCT:READ"),
            productWrite = authorities.contains("TENANT:PRODUCT:WRITE"),
            design = authorities.contains("TENANT:DESIGN:EDIT"),
            pricing = authorities.contains("TENANT:PRICING:BULK"),
            flags = authorities.contains("TENANT:FEATURE_FLAGS:WRITE"),
            tenantCollaboratorManage = authorities.contains("TENANT:COLLABORATOR:MANAGE"),
            platformTenantRead = authorities.contains("PLATFORM:TENANT:READ"),
            platformCollaboratorWrite = authorities.contains("PLATFORM:COLLABORATOR:WRITE"),
        )
    }

    fun moduleVisibility(): List<ModuleVisibility> {
        val can = capabilities()
        return listOf(
            ModuleVisibility(id = "overview", title = "Resumen", visible = true),
            ModuleVisibility(id = "catalog", title = "Catalogo", visible = can.productRead || can.productWrite),
            ModuleVisibility(id = "product-create", title = "Alta de productos", visible = can.productWrite),
            ModuleVisibility(id = "pricing", title = "Ajuste inflacion", visible = can.pricing),
            ModuleVisibility(id = "templates", title = "Plantillas y secciones", visible = can.design),
            ModuleVisibility(id = "flags", title = "Feature flags", visible = can.flags),
            ModuleVisibility(id = "tenant-collaborators", title = "Colaboradores tenant", visible = can.tenantCollaboratorManage),
            ModuleVisibility(id = "platform-tenants", title = "Tenants plataforma", visible = can.platformTenantRead),
            ModuleVisibility(id = "platform-collaborators", title = "Colaboradores plataforma", visible = can.platformCollaboratorWrite),
        )
    }

    fun subscriptionBlocked(): Boolean {
        val profile = uiState.profile ?: return false
        val subscription = uiState.subscription ?: return false
        return profile.scope == "TENANT" && subscription.status !in setOf("ACTIVE", "TRIAL")
    }

    private fun isTenantWriteBlocked(): Boolean {
        return subscriptionBlocked()
    }

    private suspend fun hydrateData(token: String): HydratedState = coroutineScope {
        val profile = repository.me(token)
        val authorities = profile.authorities.toSet()

        val productsDeferred = if (authorities.contains("TENANT:PRODUCT:READ") || authorities.contains("TENANT:PRODUCT:WRITE")) {
            async { repository.tenantProducts(token) }
        } else {
            null
        }

        val layoutDeferred = if (authorities.contains("TENANT:DESIGN:EDIT")) {
            async { repository.tenantHomeLayout(token) }
        } else {
            null
        }

        val flagsDeferred = if (authorities.contains("TENANT:FEATURE_FLAGS:WRITE")) {
            async { repository.tenantFlags(token) }
        } else {
            null
        }

        val subscriptionDeferred = if (profile.scope == "TENANT") {
            async { repository.currentSubscription(token) }
        } else {
            null
        }

        val tenantsDeferred = if (authorities.contains("PLATFORM:TENANT:READ")) {
            async { repository.platformTenants(token) }
        } else {
            null
        }

        val collaboratorsDeferred = if (authorities.contains("TENANT:COLLABORATOR:MANAGE")) {
            async {
                val collaborators = repository.tenantCollaborators(token)
                val permissionOptions = repository.tenantCollaboratorPermissions(token)
                collaborators to permissionOptions
            }
        } else {
            null
        }

        val layout = layoutDeferred?.await()
        val collaboratorBundle = collaboratorsDeferred?.await()
        val collaboratorDrafts = collaboratorBundle?.let { (collaborators, options) ->
            buildPermissionDrafts(collaborators, options)
        }.orEmpty()

        HydratedState(
            profile = profile,
            products = productsDeferred?.await().orEmpty(),
            layout = layout,
            layoutEditor = if (layout != null) gsonPretty.toJson(layout.layout) else "",
            selectedTemplateCode = layout?.templateCode ?: uiState.selectedTemplateCode,
            flags = flagsDeferred?.await().orEmpty(),
            subscription = subscriptionDeferred?.await(),
            tenants = tenantsDeferred?.await().orEmpty(),
            tenantPermissionOptions = collaboratorBundle?.second.orEmpty(),
            tenantCollaborators = collaboratorBundle?.first.orEmpty(),
            collaboratorPermissionDrafts = collaboratorDrafts,
            newTenantPermissions = withMandatory(uiState.newTenantPermissions, mandatoryTenantPermissions),
        )
    }

    private fun buildPermissionDrafts(
        collaborators: List<Collaborator>,
        options: List<PermissionOption>,
    ): Map<String, Set<String>> {
        return collaborators.associate { collaborator ->
            val scoped = options
                .map { option -> option.code }
                .filter { code -> collaborator.authorities.contains(code) }
                .toSet()
            collaborator.id to withMandatory(scoped, mandatoryTenantPermissions)
        }
    }

    private fun withMandatory(values: Set<String>, mandatory: Set<String>): Set<String> {
        return (values + mandatory).toSet()
    }

    private data class HydratedState(
        val profile: UserProfile,
        val products: List<Product>,
        val layout: StoreLayout?,
        val layoutEditor: String,
        val selectedTemplateCode: String,
        val flags: List<FeatureFlag>,
        val subscription: TenantSubscription?,
        val tenants: List<TenantSummary>,
        val tenantPermissionOptions: List<PermissionOption>,
        val tenantCollaborators: List<Collaborator>,
        val collaboratorPermissionDrafts: Map<String, Set<String>>,
        val newTenantPermissions: Set<String>,
    )

    class Factory(
        private val repository: ArgentiRepository,
        private val tokenStore: AuthTokenStore,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ArgentiViewModel(repository, tokenStore) as T
        }
    }
}