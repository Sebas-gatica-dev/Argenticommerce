package com.sgdev.argenticommercemobile.data.network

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
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ArgentiApiService {
    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("/api/public/register-seller")
    suspend fun registerSeller(@Body request: RegisterSellerRequest): RegisterSellerResponse

    @GET("/api/auth/me")
    suspend fun me(@Header("Authorization") authorization: String): UserProfile

    @GET("/api/tenant/products")
    suspend fun tenantProducts(@Header("Authorization") authorization: String): List<Product>

    @POST("/api/tenant/products")
    suspend fun createTenantProduct(
        @Header("Authorization") authorization: String,
        @Body request: ProductUpsertRequest,
    ): Product

    @POST("/api/tenant/products/bulk/price-adjust")
    suspend fun bulkAdjustPrice(
        @Header("Authorization") authorization: String,
        @Body request: BulkPriceAdjustmentRequest,
    ): BulkPriceAdjustmentResponse

    @GET("/api/tenant/layout/home")
    suspend fun tenantHomeLayout(@Header("Authorization") authorization: String): StoreLayout

    @PUT("/api/tenant/layout/home")
    suspend fun updateTenantHomeLayout(
        @Header("Authorization") authorization: String,
        @Body request: LayoutUpdateRequest,
    ): StoreLayout

    @GET("/api/tenant/feature-flags")
    suspend fun tenantFlags(@Header("Authorization") authorization: String): List<FeatureFlag>

    @PUT("/api/tenant/feature-flags")
    suspend fun upsertFlag(
        @Header("Authorization") authorization: String,
        @Body request: FeatureFlagUpdateRequest,
    ): FeatureFlag

    @GET("/api/tenant/subscription")
    suspend fun currentSubscription(@Header("Authorization") authorization: String): TenantSubscription

    @GET("/api/platform/tenants")
    suspend fun platformTenants(@Header("Authorization") authorization: String): List<TenantSummary>

    @POST("/api/platform/collaborators")
    suspend fun createPlatformCollaborator(
        @Header("Authorization") authorization: String,
        @Body request: CreateCollaboratorRequest,
    ): UserProfile

    @GET("/api/tenant/collaborators")
    suspend fun tenantCollaborators(@Header("Authorization") authorization: String): List<Collaborator>

    @GET("/api/tenant/collaborators/permissions")
    suspend fun tenantCollaboratorPermissions(@Header("Authorization") authorization: String): List<PermissionOption>

    @POST("/api/tenant/collaborators")
    suspend fun createTenantCollaborator(
        @Header("Authorization") authorization: String,
        @Body request: CreateCollaboratorRequest,
    ): Collaborator

    @PUT("/api/tenant/collaborators/{collaboratorId}/permissions")
    suspend fun updateTenantCollaboratorPermissions(
        @Header("Authorization") authorization: String,
        @Path("collaboratorId") collaboratorId: String,
        @Body request: UpdateCollaboratorPermissionsRequest,
    ): Collaborator

    @GET("/api/public/t/{tenantSlug}/home")
    suspend fun publicStoreLayout(@Path("tenantSlug") tenantSlug: String): StoreLayout

    @GET("/api/public/t/{tenantSlug}/products")
    suspend fun publicProducts(@Path("tenantSlug") tenantSlug: String): List<Product>

    @POST("/api/public/t/{tenantSlug}/checkout")
    suspend fun createCheckout(
        @Path("tenantSlug") tenantSlug: String,
        @Body request: CheckoutRequest,
    ): CheckoutResponse
}
