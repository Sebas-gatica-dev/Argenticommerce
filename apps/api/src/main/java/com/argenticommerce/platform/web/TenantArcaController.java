package com.argenticommerce.platform.web;

import com.argenticommerce.platform.dto.ArcaInvoicePreviewRequest;
import com.argenticommerce.platform.dto.ArcaInvoiceResponse;
import com.argenticommerce.platform.service.ArcaInvoicingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenant/arca")
public class TenantArcaController {

    private final ArcaInvoicingService arcaInvoicingService;

    public TenantArcaController(ArcaInvoicingService arcaInvoicingService) {
        this.arcaInvoicingService = arcaInvoicingService;
    }

    @PostMapping("/invoices/mock")
    public ArcaInvoiceResponse issueInvoice(@Valid @RequestBody ArcaInvoicePreviewRequest request) {
        return arcaInvoicingService.issueMockInvoice(request);
    }
}