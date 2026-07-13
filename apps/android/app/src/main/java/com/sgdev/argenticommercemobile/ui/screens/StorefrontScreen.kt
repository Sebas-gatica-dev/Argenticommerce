package com.sgdev.argenticommercemobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.sgdev.argenticommercemobile.data.model.LayoutSection
import com.sgdev.argenticommercemobile.data.model.Product
import com.sgdev.argenticommercemobile.ui.app.ArgentiViewModel
import com.sgdev.argenticommercemobile.ui.components.ArgentiCard
import com.sgdev.argenticommercemobile.ui.components.SectionSubtitle
import com.sgdev.argenticommercemobile.ui.theme.ArgentiBrand
import com.sgdev.argenticommercemobile.ui.theme.ArgentiBrand2
import com.sgdev.argenticommercemobile.ui.theme.ArgentiBrand3
import com.sgdev.argenticommercemobile.ui.theme.ArgentiLine
import com.sgdev.argenticommercemobile.ui.theme.ArgentiMuted
import java.text.NumberFormat
import java.util.Locale

private val defaultBlogPosts = listOf(
    Triple("Ventas", "Como aumentar conversiones con fichas de producto claras", "Mejora titulos, fotos y precios para que el cliente decida mas rapido."),
    Triple("Marketing", "Promociones semanales sin romper el margen", "Combina bundles y categorias ancla para vender mas sin perder rentabilidad."),
    Triple("Operaciones", "Checklist para despachos en menos de 24 horas", "Organiza inventario y notificaciones para mejorar post-compra."),
)

@Composable
fun StorefrontScreen(
    viewModel: ArgentiViewModel,
    onOpenUrl: (String) -> Unit,
) {
    val storefront = viewModel.uiState.storefront

    var checkoutEmail by rememberSaveable { mutableStateOf("") }
    var selectedProductId by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("1") }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ArgentiCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Storefront multi-tenant", style = MaterialTheme.typography.headlineLarge)
                SectionSubtitle(text = "Renderiza secciones dinamicas persistidas por tenant, igual que el frontend web.")

                OutlinedTextField(
                    value = storefront.tenantSlug,
                    onValueChange = viewModel::updateStorefrontTenantSlug,
                    label = { Text("tenantSlug") },
                    modifier = Modifier.fillMaxWidth(),
                )

                Button(
                    onClick = {
                        viewModel.loadStorefront()
                        if (selectedProductId.isBlank()) {
                            selectedProductId = storefront.products.firstOrNull()?.id.orEmpty()
                        }
                    },
                    enabled = !storefront.loading,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ArgentiBrand3),
                ) {
                    Text(if (storefront.loading) "Cargando..." else "Cargar storefront")
                }

                if (storefront.error != null) {
                    Text(text = storefront.error, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        if (storefront.layout != null) {
            ArgentiCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "${storefront.layout.tenantSlug}.argenticommerce", style = MaterialTheme.typography.titleLarge)
                    Text(text = "Template ${storefront.layout.templateCode}", color = ArgentiMuted)
                }
            }

            // Bloque dinamico: replica la logica de secciones del frontend web con fallback seguro.
            val sections = storefront.layout.layout.sections.sortedBy { it.order }
            val visibleProducts = storefront.products.filter { it.visible }
            sections.forEach { section ->
                SectionRenderer(section = section, products = visibleProducts)
            }

            CheckoutCard(
                products = storefront.products,
                checkoutEmail = checkoutEmail,
                onEmailChange = { checkoutEmail = it },
                selectedProductId = selectedProductId,
                onProductSelected = { selectedProductId = it },
                quantity = quantity,
                onQuantityChange = { quantity = it },
                loading = storefront.checkoutLoading,
                error = storefront.checkoutError,
                onCheckout = {
                    viewModel.createCheckout(
                        buyerEmail = checkoutEmail,
                        selectedProductId = selectedProductId,
                        quantityText = quantity,
                        onLaunchCheckout = onOpenUrl,
                    )
                },
            )
        }
    }
}

@Composable
private fun SectionRenderer(section: LayoutSection, products: List<Product>) {
    val config = section.config
    val money = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-AR"))

    when (section.type) {
        "announcement" -> {
            ArgentiCard {
                Text(text = pickString(config, "text", "Envios a todo el pais"), style = MaterialTheme.typography.titleMedium)
            }
        }

        "hero" -> {
            ArgentiCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(listOf(ArgentiBrand3, ArgentiBrand, Color(0xFF4CCFCB))),
                            shape = RoundedCornerShape(14.dp),
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(text = pickString(config, "title", "Tu tienda digital"), color = Color.White, style = MaterialTheme.typography.headlineLarge)
                    Text(text = pickString(config, "subtitle", "Configura secciones y vende con estilo propio."), color = Color.White)
                    Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ArgentiBrand3)) {
                        Text(pickString(config, "cta", "Comprar"))
                    }
                }
            }
        }

        "heroSlider" -> {
            ArgentiCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = pickString(config, "title", "Coleccion destacada"), style = MaterialTheme.typography.titleLarge)
                    Text(text = pickString(config, "subtitle", "Inspirado en Tailstore"), color = ArgentiMuted)
                    products.take(3).forEach { product ->
                        ProductCard(product = product)
                    }
                }
            }
        }

        "categoryBanners" -> {
            val categories = products.map { it.category }.distinct().take(3)
            ArgentiCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = pickString(config, "title", "Categorias destacadas"), style = MaterialTheme.typography.titleLarge)
                    categories.forEach { category ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    brush = Brush.linearGradient(listOf(ArgentiBrand, Color(0xFF4CCFCB))),
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(category, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("${products.count { it.category == category }} productos", color = Color.White)
                        }
                    }
                }
            }
        }

        "popularProducts", "latestProducts", "productGrid" -> {
            val limit = pickNumber(config, "limit", 8)
            val list = if (section.type == "latestProducts") products.reversed().take(limit) else products.take(limit)
            ArgentiCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val fallbackTitle = when (section.type) {
                        "latestProducts" -> "Ultimos ingresos"
                        "popularProducts" -> "Productos populares"
                        else -> "Productos"
                    }
                    Text(text = pickString(config, "title", fallbackTitle), style = MaterialTheme.typography.titleLarge)
                    list.forEach { product -> ProductCard(product = product) }
                }
            }
        }

        "brandStrip" -> {
            val brandsRaw = config["brands"] as? List<*>
            val brands = brandsRaw?.map { it.toString() }?.takeIf { it.isNotEmpty() }
                ?: listOf("Argenti One", "Mate Labs", "Pampa Studio", "Sur Gear", "Rio Digital")
            ArgentiCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = pickString(config, "title", "Marcas destacadas"), style = MaterialTheme.typography.titleLarge)
                    brands.forEach { brand ->
                        Text(
                            text = brand,
                            modifier = Modifier
                                .border(1.dp, Color(0xFFB9D9F4), RoundedCornerShape(999.dp))
                                .background(Color(0xFFEDF6FF), RoundedCornerShape(999.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            color = Color(0xFF1D5A95),
                        )
                    }
                }
            }
        }

        "promoBanner" -> {
            ArgentiCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(brush = Brush.linearGradient(listOf(ArgentiBrand3, ArgentiBrand, ArgentiBrand2)), shape = RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(text = pickString(config, "title", "Promociones de temporada"), color = Color.White, style = MaterialTheme.typography.titleLarge)
                    Text(text = pickString(config, "subtitle", "Potencia tus ventas con campanas listas para activar."), color = Color.White)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.25f), contentColor = Color.White)) {
                            Text(pickString(config, "primaryCta", "Ver promos"))
                        }
                        Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White)) {
                            Text(pickString(config, "secondaryCta", "Novedades"))
                        }
                    }
                }
            }
        }

        "blogHighlights" -> {
            ArgentiCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = pickString(config, "title", "Recursos para crecer"), style = MaterialTheme.typography.titleLarge)
                    defaultBlogPosts.forEach { (tag, title, body) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFCCE1F6), RoundedCornerShape(12.dp))
                                .padding(10.dp),
                        ) {
                            Text(text = tag.uppercase(), color = ArgentiBrand, style = MaterialTheme.typography.labelLarge)
                            Text(text = title, fontWeight = FontWeight.SemiBold)
                            Text(text = body, color = ArgentiMuted)
                        }
                    }
                }
            }
        }

        "newsletter" -> {
            ArgentiCard {
                var email by rememberSaveable { mutableStateOf("") }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = pickString(config, "title", "Recibi novedades y descuentos"), style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("email@tienda.com") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                        Text("Suscribirme")
                    }
                }
            }
        }

        "faq" -> {
            ArgentiCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = pickString(config, "title", "Preguntas frecuentes"), style = MaterialTheme.typography.titleLarge)
                    Text(text = "Como pago mi compra?", fontWeight = FontWeight.SemiBold)
                    Text(text = "El checkout redirige a Mercado Pago y vuelve a tu storefront cuando finaliza.", color = ArgentiMuted)
                    Text(text = "Cuando se confirma?", fontWeight = FontWeight.SemiBold)
                    Text(text = "La confirmacion final se consolida por webhook idempotente del proveedor.", color = ArgentiMuted)
                }
            }
        }

        else -> {
            val limit = pickNumber(config, "limit", 8)
            ArgentiCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = pickString(config, "title", "Productos"), style = MaterialTheme.typography.titleLarge)
                    products.take(limit).forEach { product ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ArgentiLine, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(product.name)
                            Text(money.format(product.currentPrice), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductCard(product: Product) {
    val money = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-AR"))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ArgentiLine, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AsyncImage(
            model = product.imageUrls.firstOrNull() ?: "https://picsum.photos/seed/default/800/600",
            contentDescription = product.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(Color(0xFFF4F8FF), RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop,
        )
        Text(text = product.name, style = MaterialTheme.typography.titleMedium)
        if (!product.description.isNullOrBlank()) {
            Text(text = product.description, style = MaterialTheme.typography.bodyMedium, color = ArgentiMuted)
        }
        Text(text = money.format(product.currentPrice), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun CheckoutCard(
    products: List<Product>,
    checkoutEmail: String,
    onEmailChange: (String) -> Unit,
    selectedProductId: String,
    onProductSelected: (String) -> Unit,
    quantity: String,
    onQuantityChange: (String) -> Unit,
    loading: Boolean,
    error: String?,
    onCheckout: () -> Unit,
) {
    if (products.isEmpty()) {
        return
    }

    val money = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-AR"))

    ArgentiCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Checkout Pro", style = MaterialTheme.typography.titleLarge)
            SectionSubtitle(text = "Pago redirigido y seguro en Mercado Pago.")
            OutlinedTextField(
                value = checkoutEmail,
                onValueChange = onEmailChange,
                label = { Text("tu-email@dominio.com") },
                modifier = Modifier.fillMaxWidth(),
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                products.take(8).forEach { product ->
                    FilterChip(
                        selected = selectedProductId == product.id,
                        onClick = { onProductSelected(product.id) },
                        label = { Text("${product.name} â€¢ ${money.format(product.currentPrice)}") },
                    )
                }
            }

            OutlinedTextField(
                value = quantity,
                onValueChange = onQuantityChange,
                label = { Text("Cantidad") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = onCheckout,
                enabled = !loading,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ArgentiBrand3),
            ) {
                Text(if (loading) "Redirigiendo..." else "Pagar ahora")
            }

            if (error != null) {
                Text(text = error, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

private fun pickString(config: Map<String, Any?>, key: String, fallback: String): String {
    val value = config[key]
    return if (value is String && value.isNotBlank()) value else fallback
}

private fun pickNumber(config: Map<String, Any?>, key: String, fallback: Int): Int {
    val number = (config[key] as? Number)?.toInt() ?: return fallback
    return number.coerceAtLeast(1)
}
