"use client";

import { useState } from "react";
import { createCheckout } from "@/lib/api";
import { withBasePath } from "@/lib/config";
import type { Product } from "@/lib/types";

type Props = {
  tenantSlug: string;
  products: Product[];
};

export function CheckoutWidget({ tenantSlug, products }: Props) {
  const [email, setEmail] = useState("");
  const [productId, setProductId] = useState(products[0]?.id ?? "");
  const [quantity, setQuantity] = useState(1);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleCheckout() {
    setError(null);
    setLoading(true);
    try {
      const base = window.location.origin;
      const checkout = await createCheckout(tenantSlug, {
        buyerEmail: email,
        items: [{ productId, quantity }],
        successUrl: `${base}${withBasePath(`/t/${tenantSlug}`)}?payment=success`,
        failureUrl: `${base}${withBasePath(`/t/${tenantSlug}`)}?payment=failure`,
        pendingUrl: `${base}${withBasePath(`/t/${tenantSlug}`)}?payment=pending`,
      });
      window.location.href = checkout.initPoint;
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo crear el checkout");
      setLoading(false);
    }
  }

  if (products.length === 0) {
    return null;
  }

  return (
    <section className="card checkout-widget">
      <h2>Checkout Pro</h2>
      <p>Pago redirigido y seguro en Mercado Pago.</p>
      <div className="checkout-grid">
        <input
          type="email"
          value={email}
          placeholder="tu-email@dominio.com"
          onChange={(event) => setEmail(event.target.value)}
        />
        <select value={productId} onChange={(event) => setProductId(event.target.value)}>
          {products.map((product) => (
            <option key={product.id} value={product.id}>
              {product.name} - ${product.currentPrice.toLocaleString("es-AR")}
            </option>
          ))}
        </select>
        <input
          type="number"
          min={1}
          value={quantity}
          onChange={(event) => setQuantity(Math.max(1, Number(event.target.value) || 1))}
        />
        <button onClick={handleCheckout} disabled={loading || !email || !productId}>
          {loading ? "Redirigiendo..." : "Pagar ahora"}
        </button>
      </div>
      {error ? <p className="error">{error}</p> : null}
    </section>
  );
}
