package com.sgdev.argenticommercemobile.ui.app

import com.sgdev.argenticommercemobile.data.model.PermissionOption

val roleLabels: Map<String, String> = mapOf(
    "ROLE_PLATFORM_ADMIN" to "Admin Principal",
    "ROLE_PLATFORM_COLLABORATOR" to "Colaborador Plataforma",
    "ROLE_TENANT_SELLER" to "Vendedor",
    "ROLE_TENANT_COLLABORATOR" to "Colaborador Tienda",
    "ROLE_TENANT_BUYER" to "Comprador",
)

val platformPermissionOptions: List<PermissionOption> = listOf(
    PermissionOption(code = "PLATFORM:TENANT:READ", label = "Ver tenants"),
    PermissionOption(code = "PLATFORM:TENANT:WRITE", label = "Editar tenants"),
    PermissionOption(code = "PLATFORM:COLLABORATOR:WRITE", label = "Gestionar colaboradores"),
    PermissionOption(code = "PLATFORM:BREAK_GLASS:USE", label = "Break-glass"),
    PermissionOption(code = "PLATFORM:IMPERSONATE", label = "Impersonar usuarios"),
    PermissionOption(code = "PLATFORM:SUBSCRIPTION:WRITE", label = "Gestionar suscripciones"),
)

val mandatoryPlatformPermissions: Set<String> = setOf(
    "PLATFORM:TENANT:READ",
    "PLATFORM:SUBSCRIPTION:WRITE",
)

val mandatoryTenantPermissions: Set<String> = setOf("TENANT:PRODUCT:READ")

val templatePresetsJson: Map<String, String> = mapOf(
    "TEMPLATE_A" to
        """
        {
          "sections": [
            {"type": "heroSlider", "order": 1, "config": {"title": "Coleccion principal", "subtitle": "Variante Tailstore A", "cta": "Comprar"}},
            {"type": "categoryBanners", "order": 2, "config": {"title": "Categorias top"}},
            {"type": "popularProducts", "order": 3, "config": {"title": "Mas vendidos", "limit": 8}},
            {"type": "brandStrip", "order": 4, "config": {"title": "Marcas destacadas"}},
            {"type": "newsletter", "order": 5, "config": {"title": "Recibi ofertas de la semana"}}
          ]
        }
        """.trimIndent(),
    "TEMPLATE_B" to
        """
        {
          "sections": [
            {"type": "announcement", "order": 1, "config": {"text": "Envios express y cuotas sin interes"}},
            {"type": "hero", "order": 2, "config": {"title": "Temporada premium", "subtitle": "Variante Tailstore B", "cta": "Ver catalogo"}},
            {"type": "latestProducts", "order": 3, "config": {"title": "Nuevos ingresos", "limit": 8}},
            {"type": "promoBanner", "order": 4, "config": {"title": "Hot Week", "subtitle": "Hasta 25% OFF", "primaryCta": "Ver promos", "secondaryCta": "Ver novedades"}},
            {"type": "newsletter", "order": 5, "config": {"title": "Suscribite para mas descuentos"}}
          ]
        }
        """.trimIndent(),
    "TEMPLATE_C" to
        """
        {
          "sections": [
            {"type": "hero", "order": 1, "config": {"title": "Template minimal", "subtitle": "Variante Tailstore C", "cta": "Explorar productos"}},
            {"type": "productGrid", "order": 2, "config": {"title": "Destacados", "limit": 10}},
            {"type": "blogHighlights", "order": 3, "config": {"title": "Ideas para crecer"}},
            {"type": "faq", "order": 4, "config": {"title": "Preguntas frecuentes"}},
            {"type": "newsletter", "order": 5, "config": {"title": "Novedades semanales"}}
          ]
        }
        """.trimIndent(),
)
