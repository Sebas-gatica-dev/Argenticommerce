package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.StorePage;
import com.argenticommerce.platform.dto.LayoutUpdateRequest;
import com.argenticommerce.platform.dto.StoreLayoutResponse;
import com.argenticommerce.platform.exception.BadRequestException;
import com.argenticommerce.platform.exception.ForbiddenException;
import com.argenticommerce.platform.exception.NotFoundException;
import com.argenticommerce.platform.repository.StorePageRepository;
import com.argenticommerce.platform.tenant.TenantGuard;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LayoutService {

    private static final Set<String> ALLOWED_TEMPLATES = Set.of("TEMPLATE_A", "TEMPLATE_B", "TEMPLATE_C");
    private static final Set<String> ALLOWED_SECTION_TYPES = Set.of(
        "announcement",
        "hero",
        "heroSlider",
        "categoryBanners",
        "popularProducts",
        "latestProducts",
        "productGrid",
        "brandStrip",
        "promoBanner",
        "blogHighlights",
        "newsletter",
        "faq"
    );
    private static final int MAX_SECTIONS = 12;
    private static final int MAX_LAYOUT_CHARS = 20000;

    private final StorePageRepository storePageRepository;
    private final TenantService tenantService;
    private final TenantGuard tenantGuard;
    private final ObjectMapper objectMapper;
    private final SubscriptionService subscriptionService;

    public LayoutService(
        StorePageRepository storePageRepository,
        TenantService tenantService,
        TenantGuard tenantGuard,
        ObjectMapper objectMapper,
        SubscriptionService subscriptionService
    ) {
        this.storePageRepository = storePageRepository;
        this.tenantService = tenantService;
        this.tenantGuard = tenantGuard;
        this.objectMapper = objectMapper;
        this.subscriptionService = subscriptionService;
    }

    @PreAuthorize("hasAuthority('TENANT:DESIGN:EDIT')")
    public StoreLayoutResponse tenantHomeLayout() {
        UUID tenantId = tenantGuard.requireTenantId();
        assertPanelAccess(tenantId);

        var tenant = tenantService.getById(tenantId);
        String templateCode = normalizeTemplateCode(tenant.getSelectedTemplate());
        StorePage page = findOrCreateHome(tenantId, templateCode);
        return map(page, tenant.getSlug());
    }

    public StoreLayoutResponse publicHomeLayout(String tenantSlug) {
        var tenant = tenantService.getBySlug(tenantSlug);
        String templateCode = normalizeTemplateCode(tenant.getSelectedTemplate());
        StorePage page = findOrCreateHome(tenant.getId(), templateCode);
        return map(page, tenantSlug);
    }

    @PreAuthorize("hasAuthority('TENANT:DESIGN:EDIT')")
    @Transactional
    public StoreLayoutResponse updateTenantHome(LayoutUpdateRequest request) {
        UUID tenantId = tenantGuard.requireTenantId();
        assertPanelAccess(tenantId);

        String templateCode = normalizeTemplateCode(request.templateCode());
        JsonNode sanitizedLayout = sanitizeLayout(request.layout());
        if (sanitizedLayout.toString().length() > MAX_LAYOUT_CHARS) {
            throw new BadRequestException("Layout payload is too large");
        }

        StorePage page = storePageRepository.findByTenantIdAndSlug(tenantId, "home").orElseGet(() -> {
            StorePage fresh = new StorePage();
            fresh.setTenantId(tenantId);
            fresh.setSlug("home");
            return fresh;
        });

        page.setTemplateCode(templateCode);
        page.setLayoutJson(sanitizedLayout.toString());
        page = storePageRepository.save(page);
        tenantService.updateSelectedTemplate(tenantId, templateCode);
        return map(page, tenantService.getById(tenantId).getSlug());
    }

    private StorePage findOrCreateHome(UUID tenantId, String templateCode) {
        return storePageRepository.findByTenantIdAndSlug(tenantId, "home").orElseGet(() -> {
            StorePage page = new StorePage();
            page.setTenantId(tenantId);
            page.setSlug("home");
            page.setTemplateCode(templateCode);
            page.setLayoutJson(defaultLayout(templateCode).toString());
            return storePageRepository.save(page);
        });
    }

    private StoreLayoutResponse map(StorePage page, String tenantSlug) {
        try {
            JsonNode layout = objectMapper.readTree(page.getLayoutJson());
            return new StoreLayoutResponse(tenantSlug, page.getSlug(), page.getTemplateCode(), layout);
        } catch (Exception ex) {
            throw new NotFoundException("Layout is invalid");
        }
    }

    private JsonNode sanitizeLayout(JsonNode rawLayout) {
        if (rawLayout == null || !rawLayout.isObject()) {
            throw new BadRequestException("Layout must be a JSON object");
        }

        JsonNode rawSections = rawLayout.get("sections");
        if (rawSections == null || !rawSections.isArray()) {
            throw new BadRequestException("Layout must include a sections array");
        }
        if (rawSections.size() == 0) {
            throw new BadRequestException("At least one section is required");
        }
        if (rawSections.size() > MAX_SECTIONS) {
            throw new BadRequestException("Too many sections in layout");
        }

        List<JsonNode> sortedSections = java.util.stream.StreamSupport.stream(rawSections.spliterator(), false)
            .sorted(Comparator.comparingInt(section -> section.path("order").asInt(Integer.MAX_VALUE)))
            .toList();

        ArrayNode sanitizedSections = objectMapper.createArrayNode();
        for (int index = 0; index < sortedSections.size(); index++) {
            JsonNode section = sortedSections.get(index);
            if (!section.isObject()) {
                throw new BadRequestException("Every section must be an object");
            }

            String type = section.path("type").asText("");
            if (!ALLOWED_SECTION_TYPES.contains(type)) {
                throw new BadRequestException("Unsupported section type: " + type);
            }

            JsonNode config = section.get("config");
            if (config == null || !config.isObject()) {
                config = objectMapper.createObjectNode();
            }

            ObjectNode sanitized = objectMapper.createObjectNode();
            sanitized.put("type", type);
            sanitized.put("order", Math.max(1, section.path("order").asInt(index + 1)));
            sanitized.set("config", config.deepCopy());
            sanitizedSections.add(sanitized);
        }

        ObjectNode finalLayout = objectMapper.createObjectNode();
        finalLayout.set("sections", sanitizedSections);
        return finalLayout;
    }

    private JsonNode defaultLayout(String templateCode) {
        String json = switch (templateCode) {
            case "TEMPLATE_B" -> """
                {"sections":[
                    {"type":"announcement","order":1,"config":{"text":"Envios a todo el pais y retiro en el dia"}},
                    {"type":"hero","order":2,"config":{"title":"Coleccion lanzamiento","subtitle":"Estilo Tailstore adaptado a tu marca","cta":"Comprar ahora"}},
                    {"type":"latestProducts","order":3,"config":{"title":"Ultimos ingresos","limit":8}},
                    {"type":"promoBanner","order":4,"config":{"title":"Semana ArgentiCommerce","subtitle":"Hasta 25% OFF en seleccionados","primaryCta":"Ver promos","secondaryCta":"Nuevos productos"}},
                    {"type":"newsletter","order":5,"config":{"title":"Suscribite y recibi ofertas"}}
                ]}
                """;
            case "TEMPLATE_C" -> """
                {"sections":[
                    {"type":"hero","order":1,"config":{"title":"Tienda visual minimal","subtitle":"Catalogo dinamico multi-tenant","cta":"Explorar catalogo"}},
                    {"type":"productGrid","order":2,"config":{"title":"Destacados","limit":10}},
                    {"type":"blogHighlights","order":3,"config":{"title":"Ideas para vender mejor"}},
                    {"type":"faq","order":4,"config":{"title":"Preguntas frecuentes"}},
                    {"type":"newsletter","order":5,"config":{"title":"Recibi novedades de tu tienda"}}
                ]}
                """;
            default -> """
                {"sections":[
                    {"type":"heroSlider","order":1,"config":{"title":"Template Tailstore ArgentiCommerce","subtitle":"Hero visual para ecommerce","cta":"Ver productos"}},
                    {"type":"categoryBanners","order":2,"config":{"title":"Categorias top"}},
                    {"type":"popularProducts","order":3,"config":{"title":"Mas vendidos","limit":8}},
                    {"type":"brandStrip","order":4,"config":{"title":"Marcas destacadas"}},
                    {"type":"newsletter","order":5,"config":{"title":"Sumate y recibi descuentos"}}
                ]}
                """;
        };

        try {
            return objectMapper.readTree(json);
        } catch (Exception ex) {
            throw new IllegalStateException("Could not build default layout", ex);
        }
    }

    private String normalizeTemplateCode(String templateCode) {
        if (templateCode == null) {
            return "TEMPLATE_A";
        }
        String normalized = templateCode.trim().toUpperCase();
        if (!ALLOWED_TEMPLATES.contains(normalized)) {
            throw new BadRequestException("Template must be TEMPLATE_A, TEMPLATE_B or TEMPLATE_C");
        }
        return normalized;
    }

    private void assertPanelAccess(UUID tenantId) {
        if (!subscriptionService.hasPanelAccess(tenantId)) {
            throw new ForbiddenException("Tenant subscription is not active");
        }
    }
}
