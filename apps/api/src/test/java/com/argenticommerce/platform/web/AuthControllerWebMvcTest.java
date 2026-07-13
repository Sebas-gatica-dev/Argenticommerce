package com.argenticommerce.platform.web;

import com.argenticommerce.platform.dto.AuthResponse;
import com.argenticommerce.platform.dto.LoginRequest;
import com.argenticommerce.platform.dto.UserProfile;
import com.argenticommerce.platform.service.AuthService;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class AuthControllerWebMvcTest {

    @Test
    void shouldDelegateLoginToService() {
        AuthService authService = Mockito.mock(AuthService.class);
        AuthController controller = new AuthController(authService);

        AuthResponse expected = new AuthResponse(
            "jwt-token",
            123456L,
            new UserProfile(
                UUID.randomUUID(),
                "seller@test.local",
                "Seller",
                "TENANT",
                UUID.randomUUID(),
                Set.of("ROLE_TENANT_SELLER"),
                Set.of("TENANT:PRODUCT:READ")
            )
        );

        LoginRequest request = new LoginRequest("seller@test.local", "password");
        Mockito.when(authService.login(request)).thenReturn(expected);

        AuthResponse response = controller.login(request);

        Assertions.assertEquals("jwt-token", response.accessToken());
        Mockito.verify(authService).login(request);
    }
}
