package com.sgdev.argenticommercemobile.data.repository

import com.sgdev.argenticommercemobile.BuildConfig
import com.sgdev.argenticommercemobile.data.model.AuthResponse
import com.sgdev.argenticommercemobile.data.model.BulkPriceAdjustmentRequest
import com.sgdev.argenticommercemobile.data.model.BulkPriceAdjustmentResponse
import com.sgdev.argenticommercemobile.data.model.CheckoutRequest
import com.sgdev.argenticommercemobile.data.model.CheckoutResponse
import com.sgdev.argenticommercemobile.data.model.Collaborator
import com.sgdev.argenticommercemobile.data.model.CreateCollaboratorRequest
import com.sgdev.argenticommercemobile.data.model.FeatureFlag
import com.sgdev.argenticommercemobile.data.model.FeatureFlagUpdateRequest
import com.sgdev.argenticommercemobile.data.model.LayoutUpdateRequest
import com.sgdev.argenticommercemobile.data.model.LoginRequest
import com.sgdev.argenticommercemobile.data.model.PermissionOption
import com.sgdev.argenticommercemobile.data.model.Product
import com.sgdev.argenticommercemobile.data.model.ProductUpsertRequest
import com.sgdev.argenticommercemobile.data.model.RegisterSellerRequest
import com.sgdev.argenticommercemobile.data.model.RegisterSellerResponse
import com.sgdev.argenticommercemobile.data.model.StoreLayout
import com.sgdev.argenticommercemobile.data.model.TenantSubscription
import com.sgdev.argenticommercemobile.data.model.TenantSummary
import com.sgdev.argenticommercemobile.data.model.UpdateCollaboratorPermissionsRequest
import com.sgdev.argenticommercemobile.data.model.UserProfile
import com.sgdev.argenticommercemobile.data.network.ArgentiApiService

class ArgentiRepository(
    private val api: ArgentiApiService,
) {
    val webBaseUrl: String = BuildConfig.WEB_BASE_URL

    suspend fun login(email: String, password: String): AuthResponse {
        return api.login(LoginRequest(email = email, password = password))
    }

    suspend fun registerSeller(request: RegisterSellerRequest): RegisterSellerResponse {
        return api.registerSeller(request)
    }

    suspend fun me(token: String): UserProfile {
        return api.me(token.bearer())
    }

    suspend fun tenantProducts(token: String): List<Product> {
        return api.tenantProducts(token.bearer())
    }

    suspend fun createTenantProduct(token: String, request: ProductUpsertRequest): Product {
        return api.createTenantProduct(token.bearer(), request)
    }

    suspend fun bulkAdjustPrice(token: String, request: BulkPriceAdjustmentRequest): BulkPriceAdjustmentResponse {
        return api.bulkAdjustPrice(token.bearer(), request)
    }

    suspend fun tenantHomeLayout(token: String): StoreLayout {
        return api.tenantHomeLayout(token.bearer())
    }

    suspend fun updateTenantHomeLayout(token: String, request: LayoutUpdateRequest): StoreLayout {
        return api.updateTenantHomeLayout(token.bearer(), request)
    }

    suspend fun tenantFlags(token: String): List<FeatureFlag> {
        return api.tenantFlags(token.bearer())
    }

    suspend fun upsertFlag(token: String, key: String, enabled: Boolean): FeatureFlag {
        return api.upsertFlag(token.bearer(), FeatureFlagUpdateRequest(key, enabled))
    }

    suspend fun currentSubscription(token: String): TenantSubscription {
        return api.currentSubscription(token.bearer())
    }

    suspend fun platformTenants(token: String): List<TenantSummary> {
        return api.platformTenants(token.bearer())
    }

    suspend fun createPlatformCollaborator(token: String, request: CreateCollaboratorRequest): UserProfile {
        return api.createPlatformCollaborator(token.bearer(), request)
    }

    suspend fun tenantCollaborators(token: String): List<Collaborator> {
        return api.tenantCollaborators(token.bearer())
    }

    suspend fun tenantCollaboratorPermissions(token: String): List<PermissionOption> {
        return api.tenantCollaboratorPermissions(token.bearer())
    }

    suspend fun createTenantCollaborator(token: String, request: CreateCollaboratorRequest): Collaborator {
        return api.createTenantCollaborator(token.bearer(), request)
    }

    suspend fun updateTenantCollaboratorPermissions(token: String, collaboratorId: String, permissions: List<String>): Collaborator {
        return api.updateTenantCollaboratorPermissions(
            authorization = token.bearer(),
            collaboratorId = collaboratorId,
            request = UpdateCollaboratorPermissionsRequest(permissions),
        )
    }

    suspend fun publicStoreLayout(tenantSlug: String): StoreLayout {
        return api.publicStoreLayout(tenantSlug)
    }

    suspend fun publicProducts(tenantSlug: String): List<Product> {
        return api.publicProducts(tenantSlug)
    }

    suspend fun createCheckout(tenantSlug: String, request: CheckoutRequest): CheckoutResponse {
        return api.createCheckout(tenantSlug, request)
    }

    private fun String.bearer(): String = "Bearer $this"
}
