package com.argenticommerce.platform.service;

import com.argenticommerce.platform.tenant.TenantGuard;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class MarketplaceOAuthService {

    private final TenantGuard tenantGuard;
    private final boolean enabled;
    private final RestClient restClient;

    public MarketplaceOAuthService(
        TenantGuard tenantGuard,
        RestClient.Builder restClientBuilder,
        @Value("${sgdev.mercadolibre.enabled:false}") boolean enabled,
        @Value("${sgdev.mercadolibre.base-url:}") String baseUrl,
        @Value("${sgdev.mercadolibre.service-token:}") String serviceToken
    ) {
        this.tenantGuard = tenantGuard;
        this.enabled = enabled && baseUrl != null && !baseUrl.isBlank();
        RestClient.Builder builder = restClientBuilder;
        if (baseUrl != null && !baseUrl.isBlank()) {
            builder = builder.baseUrl(baseUrl);
        }
        if (serviceToken != null && !serviceToken.isBlank()) {
            builder.defaultHeader("X-SGDEV-Service-Token", serviceToken);
        }
        this.restClient = builder.build();
    }

    public String buildConnectUrl() {
        String state = tenantGuard.requireTenantId().toString();
        if (!enabled) {
            return "mercadolibre-oauth-disabled?state=" + URLEncoder.encode(state, StandardCharsets.UTF_8);
        }

        OAuthUrlResponse response = restClient.get()
            .uri(uriBuilder -> uriBuilder.path("/v1/mercadolibre/oauth/authorize-url").queryParam("state", state).build())
            .retrieve()
            .body(OAuthUrlResponse.class);

        return response == null ? "" : response.url();
    }

    public String handleCallback(String code, String state) {
        if (!enabled) {
            return "OAuth callback recibido sin microservicio habilitado. code=" + code + " state=" + state;
        }

        OAuthExchangeResponse response = restClient.post()
            .uri("/v1/mercadolibre/oauth/exchange")
            .body(Map.of("code", code, "owner_key", state))
            .retrieve()
            .body(OAuthExchangeResponse.class);

        return "OAuth conectado para owner_key=" + (response == null ? state : response.ownerKey());
    }

    private record OAuthUrlResponse(String url, String state) {
    }

    private record OAuthExchangeResponse(
        @JsonProperty("owner_key") String ownerKey,
        @JsonProperty("user_id") String userId
    ) {
    }
}
