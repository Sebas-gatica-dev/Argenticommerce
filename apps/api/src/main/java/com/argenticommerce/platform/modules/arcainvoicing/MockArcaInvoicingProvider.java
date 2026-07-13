package com.argenticommerce.platform.modules.arcainvoicing;

import com.argenticommerce.platform.dto.ArcaInvoicePreviewRequest;
import com.argenticommerce.platform.dto.ArcaInvoiceResponse;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class MockArcaInvoicingProvider implements ArcaInvoicingProvider {

    @Override
    public ArcaInvoiceResponse issueInvoice(UUID tenantId, ArcaInvoicePreviewRequest request) {
        return new ArcaInvoiceResponse(
            "APPROVED",
            "MOCK-CAE-" + request.orderId().toString().substring(0, 8),
            true,
            "Mock provider: integrar WSAA + WSFEv1 para produccion"
        );
    }
}