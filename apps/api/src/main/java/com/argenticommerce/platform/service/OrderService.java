package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.OrderEntity;
import com.argenticommerce.platform.domain.OrderStatus;
import com.argenticommerce.platform.domain.Product;
import com.argenticommerce.platform.domain.Tenant;
import com.argenticommerce.platform.dto.CreateOrderRequest;
import com.argenticommerce.platform.dto.CreateOrderResponse;
import com.argenticommerce.platform.exception.BadRequestException;
import com.argenticommerce.platform.exception.NotFoundException;
import com.argenticommerce.platform.repository.OrderRepository;
import com.argenticommerce.platform.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final TenantService tenantService;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final MercadoPagoClient mercadoPagoClient;

    public OrderService(
        TenantService tenantService,
        ProductRepository productRepository,
        OrderRepository orderRepository,
        MercadoPagoClient mercadoPagoClient
    ) {
        this.tenantService = tenantService;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.mercadoPagoClient = mercadoPagoClient;
    }

    @Transactional
    public CreateOrderResponse createCheckout(String tenantSlug, CreateOrderRequest request) {
        Tenant tenant = tenantService.getBySlug(tenantSlug);

        BigDecimal total = BigDecimal.ZERO;
        List<MercadoPagoClient.CheckoutItem> checkoutItems = new ArrayList<>();

        for (CreateOrderRequest.OrderItemRequest item : request.items()) {
            if (item.quantity() <= 0) {
                throw new BadRequestException("Quantity must be positive");
            }
            Product product = productRepository.findByIdAndTenantId(item.productId(), tenant.getId())
                .orElseThrow(() -> new NotFoundException("Product not found in tenant"));

            BigDecimal line = product.getCurrentPrice().multiply(BigDecimal.valueOf(item.quantity()));
            total = total.add(line);
            checkoutItems.add(new MercadoPagoClient.CheckoutItem(product.getName(), item.quantity(), product.getCurrentPrice()));
        }

        OrderEntity order = new OrderEntity();
        order.setTenantId(tenant.getId());
        order.setBuyerEmail(request.buyerEmail());
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(total);
        order.setExternalReference("ord_" + UUID.randomUUID());
        order = orderRepository.save(order);

        MercadoPagoClient.CheckoutPreference preference = mercadoPagoClient.createCheckoutPreference(
            order,
            checkoutItems,
            request.successUrl(),
            request.failureUrl(),
            request.pendingUrl()
        );

        order.setPreferenceId(preference.preferenceId());
        orderRepository.save(order);

        return new CreateOrderResponse(order.getId(), order.getExternalReference(), order.getTotalAmount(), preference.initPoint(), order.getStatus().name());
    }

    @Transactional
    public void updateOrderStatus(String externalReference, OrderStatus status) {
        orderRepository.findByExternalReference(externalReference).ifPresent(order -> {
            order.setStatus(status);
            orderRepository.save(order);
        });
    }
}