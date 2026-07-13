package com.argenticommerce.platform.web;

import com.argenticommerce.platform.dto.AuthResponse;
import com.argenticommerce.platform.dto.BreakGlassTokenResponse;
import com.argenticommerce.platform.dto.ConsumeBreakGlassTokenRequest;
import com.argenticommerce.platform.dto.CreateBreakGlassTokenRequest;
import com.argenticommerce.platform.dto.ImpersonationRequest;
import com.argenticommerce.platform.service.BreakGlassService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class BreakGlassController {

    private final BreakGlassService breakGlassService;

    public BreakGlassController(BreakGlassService breakGlassService) {
        this.breakGlassService = breakGlassService;
    }

    @PostMapping("/platform/break-glass/token")
    @PreAuthorize("hasAuthority('PLATFORM:BREAK_GLASS:USE')")
    public BreakGlassTokenResponse create(@Valid @RequestBody CreateBreakGlassTokenRequest request, HttpServletRequest httpServletRequest) {
        return breakGlassService.createToken(request, httpServletRequest.getRemoteAddr());
    }

    @PostMapping("/break-glass/consume")
    public AuthResponse consume(@Valid @RequestBody ConsumeBreakGlassTokenRequest request, HttpServletRequest httpServletRequest) {
        return breakGlassService.consume(request, httpServletRequest.getRemoteAddr());
    }

    @PostMapping("/platform/impersonate")
    @PreAuthorize("hasAuthority('PLATFORM:IMPERSONATE')")
    public AuthResponse impersonate(@Valid @RequestBody ImpersonationRequest request, HttpServletRequest httpServletRequest) {
        return breakGlassService.impersonate(request, httpServletRequest.getRemoteAddr());
    }
}