package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.Product;
import com.argenticommerce.platform.domain.Tenant;
import com.argenticommerce.platform.repository.ProductRepository;
import com.argenticommerce.platform.repository.TenantRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CatalogSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CatalogSeeder.class);

    private static final CategorySpec[] CATALOG = {
        new CategorySpec("Indumentaria", "moda", "Remera", "Buzo", "Campera", "Jean", "Zapatillas", "Mochila"),
        new CategorySpec("Tecnologia", "tech", "Auriculares", "Teclado", "Mouse", "Monitor", "Webcam", "Cargador"),
        new CategorySpec("Hogar", "casa", "Lampara", "Organizador", "Almohadon", "Cortina", "Perchero", "Set de cocina"),
        new CategorySpec("Belleza", "cuidado", "Crema facial", "Shampoo", "Perfume", "Kit cuidado", "Serum", "Espejo"),
        new CategorySpec("Deportes", "fitness", "Botella deportiva", "Mat yoga", "Mancuerna", "Banda elastica", "Bolso deportivo", "Guantes fitness"),
        new CategorySpec("Libreria", "papeleria", "Cuaderno", "Agenda", "Marcadores", "Lapicera", "Carpeta", "Planner"),
        new CategorySpec("Alimentos", "gourmet", "Cafe", "Te", "Granola", "Aceite oliva", "Mix frutos secos", "Salsa gourmet"),
        new CategorySpec("Ferreteria", "herramientas", "Taladro", "Destornillador", "Cinta metrica", "Caja herramientas", "Linterna", "Set tornillos"),
        new CategorySpec("Automotor", "auto", "Cubre asiento", "Aspiradora auto", "Cargador 12v", "Kit limpieza", "Compresor portatil", "Organizador baul"),
        new CategorySpec("Oficina", "trabajo", "Silla ergonomica", "Escritorio", "Soporte notebook", "Pizarra", "Mousepad", "Lampara escritorio")
    };

    private static final String[] VARIANTS = {
        "Classic", "Pro", "Urban", "Compact", "Premium", "Eco", "Plus", "Studio", "Travel", "Lite"
    };

    private final TenantRepository tenantRepository;
    private final ProductRepository productRepository;
    private final boolean enabled;
    private final String tenantSlugs;
    private final int productsPerTenant;

    public CatalogSeeder(
        TenantRepository tenantRepository,
        ProductRepository productRepository,
        @Value("${app.seed.catalog.enabled:false}") boolean enabled,
        @Value("${app.seed.catalog.tenant-slugs:mateando}") String tenantSlugs,
        @Value("${app.seed.catalog.products-per-tenant:120}") int productsPerTenant
    ) {
        this.tenantRepository = tenantRepository;
        this.productRepository = productRepository;
        this.enabled = enabled;
        this.tenantSlugs = tenantSlugs;
        this.productsPerTenant = productsPerTenant;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled) {
            return;
        }

        int target = Math.max(0, productsPerTenant);
        if (target == 0) {
            log.info("Catalog seed enabled but products-per-tenant is 0");
            return;
        }

        for (String slug : parseSlugs(tenantSlugs)) {
            seedTenant(slug, target);
        }
    }

    private void seedTenant(String slug, int target) {
        Tenant tenant = tenantRepository.findBySlug(slug).orElseGet(() -> createTenant(slug));
        long existingCount = productRepository.countByTenantId(tenant.getId());
        if (existingCount >= target) {
            log.info("Catalog seed skipped for tenant {}: {} products already present", slug, existingCount);
            return;
        }

        List<Product> products = new ArrayList<>();
        for (int index = 0; existingCount + products.size() < target; index++) {
            ProductSpec spec = productSpec(slug, index);
            if (productRepository.existsByTenantIdAndName(tenant.getId(), spec.name())) {
                continue;
            }
            products.add(toProduct(tenant.getId(), spec));
        }

        productRepository.saveAll(products);
        log.info("Catalog seed added {} products for tenant {}", products.size(), slug);
    }

    private Tenant createTenant(String slug) {
        Tenant tenant = new Tenant();
        tenant.setSlug(slug);
        tenant.setName("Store de prueba " + slug);
        tenant.setSelectedTemplate("TEMPLATE_A");
        tenant.setSubscriptionStatus("TRIAL");
        tenant.setActive(true);
        return tenantRepository.save(tenant);
    }

    private Product toProduct(UUID tenantId, ProductSpec spec) {
        Product product = new Product();
        product.setTenantId(tenantId);
        product.setName(spec.name());
        product.setDescription(spec.description());
        product.setBasePrice(spec.basePrice());
        product.setCurrentPrice(spec.currentPrice());
        product.setStock(spec.stock());
        product.setVisible(true);
        product.setCategory(spec.category());
        product.setTagsCsv(spec.tagsCsv());
        product.setImageUrlsCsv(spec.imageUrl());
        return product;
    }

    private ProductSpec productSpec(String tenantSlug, int index) {
        CategorySpec category = CATALOG[index % CATALOG.length];
        String productType = category.names()[(index / CATALOG.length) % category.names().length];
        String variant = VARIANTS[(index * 7) % VARIANTS.length];
        String name = productType + " " + variant + " " + String.format("%03d", index + 1);

        BigDecimal basePrice = BigDecimal.valueOf(1800L + ((long) index * 1379L % 180000L));
        BigDecimal currentPrice = index % 5 == 0
            ? basePrice.multiply(BigDecimal.valueOf(0.88)).setScale(2, RoundingMode.HALF_UP)
            : basePrice;

        String description = "Producto de prueba para validar catalogos, categorias, stock, precios y checkout. Categoria "
            + category.category() + ", variante " + variant + ".";
        String tags = String.join(",", "seed", "test", normalize(category.category()), category.tag(), normalize(productType), variant.toLowerCase(Locale.ROOT));
        String image = "https://picsum.photos/seed/argenticommerce-" + normalize(tenantSlug) + "-" + (index + 1) + "/800/600";
        int stock = 5 + ((index * 11) % 240);

        return new ProductSpec(name, description, basePrice, currentPrice, stock, category.category(), tags, image);
    }

    private static Set<String> parseSlugs(String rawSlugs) {
        LinkedHashSet<String> slugs = new LinkedHashSet<>();
        Arrays.stream(rawSlugs.split(","))
            .map(String::trim)
            .filter(value -> !value.isBlank())
            .forEach(slugs::add);
        if (slugs.isEmpty()) {
            slugs.add("mateando");
        }
        return slugs;
    }

    private static String normalize(String value) {
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return normalized.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    private record CategorySpec(String category, String tag, String... names) {
    }

    private record ProductSpec(
        String name,
        String description,
        BigDecimal basePrice,
        BigDecimal currentPrice,
        int stock,
        String category,
        String tagsCsv,
        String imageUrl
    ) {
    }
}
