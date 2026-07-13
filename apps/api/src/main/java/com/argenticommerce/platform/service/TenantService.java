package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.Role;
import com.argenticommerce.platform.domain.Tenant;
import com.argenticommerce.platform.domain.TenantSubscription;
import com.argenticommerce.platform.domain.UserAccount;
import com.argenticommerce.platform.domain.UserScope;
import com.argenticommerce.platform.dto.RegisterSellerRequest;
import com.argenticommerce.platform.dto.TenantResponse;
import com.argenticommerce.platform.exception.BadRequestException;
import com.argenticommerce.platform.exception.NotFoundException;
import com.argenticommerce.platform.repository.RoleRepository;
import com.argenticommerce.platform.repository.SubscriptionPlanRepository;
import com.argenticommerce.platform.repository.TenantRepository;
import com.argenticommerce.platform.repository.TenantSubscriptionRepository;
import com.argenticommerce.platform.repository.UserAccountRepository;
import java.time.OffsetDateTime;
import com.argenticommerce.platform.security.Roles;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantService {

    private final TenantRepository tenantRepository;
    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final TenantSubscriptionRepository tenantSubscriptionRepository;
    private final PasswordEncoder passwordEncoder;

    public TenantService(
        TenantRepository tenantRepository,
        UserAccountRepository userAccountRepository,
        RoleRepository roleRepository,
        SubscriptionPlanRepository subscriptionPlanRepository,
        TenantSubscriptionRepository tenantSubscriptionRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.tenantRepository = tenantRepository;
        this.userAccountRepository = userAccountRepository;
        this.roleRepository = roleRepository;
        this.subscriptionPlanRepository = subscriptionPlanRepository;
        this.tenantSubscriptionRepository = tenantSubscriptionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Tenant getBySlug(String slug) {
        return tenantRepository.findBySlugAndActiveTrue(slug.toLowerCase(Locale.ROOT))
            .orElseThrow(() -> new NotFoundException("Tenant not found"));
    }

    public Tenant getById(UUID id) {
        return tenantRepository.findById(id).orElseThrow(() -> new NotFoundException("Tenant not found"));
    }

    public List<TenantResponse> listTenants() {
        return tenantRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public void updateSelectedTemplate(UUID tenantId, String templateCode) {
        Tenant tenant = tenantRepository.findById(tenantId).orElseThrow(() -> new NotFoundException("Tenant not found"));
        tenant.setSelectedTemplate(templateCode);
    }

    @Transactional
    public TenantResponse registerSeller(RegisterSellerRequest request) {
        String normalizedSlug = request.tenantSlug().trim().toLowerCase(Locale.ROOT);
        tenantRepository.findBySlugAndActiveTrue(normalizedSlug).ifPresent(t -> {
            throw new BadRequestException("Tenant slug already exists");
        });

        userAccountRepository.findByEmailIgnoreCase(request.ownerEmail()).ifPresent(existing -> {
            throw new BadRequestException("Email already in use");
        });

        Tenant tenant = new Tenant();
        tenant.setName(request.tenantName().trim());
        tenant.setSlug(normalizedSlug);
        tenant.setSelectedTemplate("TEMPLATE_A");
        tenant.setSubscriptionStatus("TRIAL");
        tenant.setActive(true);
        tenant = tenantRepository.save(tenant);

        Role sellerRole = roleRepository.findByCodeIn(List.of(Roles.TENANT_SELLER)).stream().findFirst()
            .orElseThrow(() -> new BadRequestException("Seller role missing in seed data"));

        UserAccount owner = new UserAccount();
        owner.setEmail(request.ownerEmail().toLowerCase(Locale.ROOT));
        owner.setDisplayName(request.ownerDisplayName());
        owner.setScope(UserScope.TENANT.name());
        owner.setTenantId(tenant.getId());
        owner.setPasswordHash(passwordEncoder.encode(request.ownerPassword()));
        owner.setRoles(Set.of(sellerRole));
        owner.setEnabled(true);
        userAccountRepository.save(owner);

        UUID tenantId = tenant.getId();
        subscriptionPlanRepository.findByCode("starter").ifPresent(plan -> {
            TenantSubscription subscription = new TenantSubscription();
            subscription.setTenantId(tenantId);
            subscription.setPlanId(plan.getId());
            subscription.setStatus("TRIAL");
            subscription.setMercadoPagoSubscriptionId("auto_trial_" + tenantId.toString().substring(0, 8));
            subscription.setCurrentPeriodEnd(OffsetDateTime.now().plusDays(30));
            tenantSubscriptionRepository.save(subscription);
        });

        return toResponse(tenant);
    }

    private TenantResponse toResponse(Tenant tenant) {
        return new TenantResponse(
            tenant.getId(),
            tenant.getSlug(),
            tenant.getName(),
            tenant.getSelectedTemplate(),
            tenant.getSubscriptionStatus(),
            tenant.isActive()
        );
    }
}
