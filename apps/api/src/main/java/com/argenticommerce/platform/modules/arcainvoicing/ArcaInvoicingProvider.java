package com.argenticommerce.platform.modules.arcainvoicing;

import com.argenticommerce.platform.dto.ArcaInvoicePreviewRequest;
import com.argenticommerce.platform.dto.ArcaInvoiceResponse;
import java.util.UUID;

public interface ArcaInvoicingProvider {
    ArcaInvoiceResponse issueInvoice(UUID tenantId, ArcaInvoicePreviewRequest request);
}