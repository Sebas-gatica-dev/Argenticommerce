package com.sgdev.argenticommercemobile.data.model

import com.google.gson.JsonObject

data class LoginRequest(
    val email: String,
    val password: String,
)

data class UserProfile(
    val id: String,
    val email: String,
    val displayName: String,
    val scope: String,
    val tenantId: String?,
    val roles: List<String> = emptyList(),
    val authorities: List<String> = emptyList(),
)

data class AuthResponse(
    val accessToken: String,
    val expiresAtEpochSeconds: Long,
    val profile: UserProfile,
)

data class RegisterSellerRequest(
    val tenantName: String,
    val tenantSlug: String,
    val ownerEmail: String,
    val ownerPassword: String,
    val ownerDisplayName: String,
)

data class RegisterSellerResponse(
    val slug: String? = null,
)

data class Product(
    val id: String,
    val name: String,
    val description: String? = null,
    val basePrice: Double,
    val currentPrice: Double,
    val stock: Int,
    val visible: Boolean,
    val category: String,
    val tags: List<String> = emptyList(),
    val imageUrls: List<String> = emptyList(),
)

data class ProductUpsertRequest(
    val name: String,
    val description: String,
    val basePrice: Double,
    val currentPrice: Double,
    val stock: Int,
    val category: String,
    val tags: List<String>,
    val imageUrls: List<String>,
    val visible: Boolean,
)

data class BulkPriceAdjustmentRequest(
    val percentage: Double,
    val category: String? = null,
    val tag: String? = null,
)

data class BulkPriceAdjustmentResponse(
    val updated: Int,
)

data class LayoutSection(
    val type: String,
    val order: Int,
    val config: Map<String, Any?> = emptyMap(),
)

data class LayoutBody(
    val sections: List<LayoutSection> = emptyList(),
)

data class StoreLayout(
    val tenantSlug: String,
    val pageSlug: String,
    val templateCode: String,
    val layout: LayoutBody,
)

data class LayoutUpdateRequest(
    val templateCode: String,
    val layout: JsonObject,
)

data class FeatureFlag(
    val key: String,
    val enabled: Boolean,
)

data class FeatureFlagUpdateRequest(
    val key: String,
    val enabled: Boolean,
)

data class TenantSubscription(
    val tenantId: String,
    val planCode: String,
    val status: String,
    val currentPeriodEnd: String? = null,
)

data class TenantSummary(
    val id: String,
    val slug: String,
    val name: String,
    val selectedTemplate: String,
    val subscriptionStatus: String,
    val active: Boolean,
)

data class PermissionOption(
    val code: String,
    val label: String,
)

data class Collaborator(
    val id: String,
    val email: String,
    val displayName: String,
    val enabled: Boolean,
    val roles: List<String> = emptyList(),
    val authorities: List<String> = emptyList(),
)

data class CreateCollaboratorRequest(
    val email: String,
    val password: String,
    val displayName: String,
    val permissions: List<String>,
)

data class UpdateCollaboratorPermissionsRequest(
    val permissions: List<String>,
)

data class CheckoutItemRequest(
    val productId: String,
    val quantity: Int,
)

data class CheckoutRequest(
    val buyerEmail: String,
    val items: List<CheckoutItemRequest>,
    val successUrl: String,
    val failureUrl: String,
    val pendingUrl: String,
)

data class CheckoutResponse(
    val initPoint: String,
    val externalReference: String,
)
