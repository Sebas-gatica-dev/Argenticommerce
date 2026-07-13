package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.Product;
import com.argenticommerce.platform.domain.Tenant;
import com.argenticommerce.platform.repository.ProductRepository;
import com.argenticommerce.platform.repository.TenantRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

class CatalogSeederTest {

    @Test
    void shouldNotTouchRepositoriesWhenDisabled() {
        TenantRepository tenantRepository = Mockito.mock(TenantRepository.class);
        ProductRepository productRepository = Mockito.mock(ProductRepository.class);

        CatalogSeeder seeder = new CatalogSeeder(tenantRepository, productRepository, false, "mateando", 120);
        seeder.run(null);

        Mockito.verifyNoInteractions(tenantRepository, productRepository);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void shouldCompleteTenantCatalogUntilTargetProductCount() {
        TenantRepository tenantRepository = Mockito.mock(TenantRepository.class);
        ProductRepository productRepository = Mockito.mock(ProductRepository.class);
        Tenant tenant = new Tenant();
        tenant.setId(UUID.randomUUID());
        tenant.setSlug("mateando");
        tenant.setName("Mateando Store");
        tenant.setSelectedTemplate("TEMPLATE_A");
        tenant.setSubscriptionStatus("TRIAL");
        tenant.setActive(true);

        Mockito.when(tenantRepository.findBySlug("mateando")).thenReturn(Optional.of(tenant));
        Mockito.when(productRepository.countByTenantId(tenant.getId())).thenReturn(3L);
        Mockito.when(productRepository.existsByTenantIdAndName(Mockito.eq(tenant.getId()), Mockito.anyString())).thenReturn(false);

        CatalogSeeder seeder = new CatalogSeeder(tenantRepository, productRepository, true, "mateando", 10);
        seeder.run(null);

        ArgumentCaptor<Iterable<Product>> productsCaptor = (ArgumentCaptor) ArgumentCaptor.forClass(Iterable.class);
        Mockito.verify(productRepository).saveAll(productsCaptor.capture());

        int savedProducts = 0;
        for (Product product : productsCaptor.getValue()) {
            savedProducts++;
            Assertions.assertEquals(tenant.getId(), product.getTenantId());
            Assertions.assertTrue(product.getTagsCsv().contains("seed"));
            Assertions.assertTrue(product.isVisible());
        }
        Assertions.assertEquals(7, savedProducts);
    }
}
