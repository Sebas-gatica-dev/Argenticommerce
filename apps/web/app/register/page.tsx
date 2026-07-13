"use client";

import { useState } from "react";
import { z } from "zod";
import { registerSeller } from "@/lib/api";

const schema = z.object({
  tenantName: z.string().min(2),
  tenantSlug: z.string().min(3).regex(/^[a-z0-9-]+$/),
  ownerDisplayName: z.string().min(2),
  ownerEmail: z.string().email(),
  ownerPassword: z.string().min(8),
});

export default function RegisterPage() {
  const [status, setStatus] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  async function onSubmit(formData: FormData) {
    setStatus(null);
    setError(null);

    const parsed = schema.safeParse({
      tenantName: formData.get("tenantName"),
      tenantSlug: formData.get("tenantSlug"),
      ownerDisplayName: formData.get("ownerDisplayName"),
      ownerEmail: formData.get("ownerEmail"),
      ownerPassword: formData.get("ownerPassword"),
    });

    if (!parsed.success) {
      setError(parsed.error.issues[0]?.message ?? "Formulario invalido");
      return;
    }

    try {
      const response = await registerSeller(parsed.data);
      setStatus(`Tienda creada: ${(response as { slug?: string }).slug ?? parsed.data.tenantSlug}`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo crear la tienda");
    }
  }

  return (
    <main className="form-page">
      <section className="container">
        <h1>Registro de vendedor</h1>
        <p className="lead">Crea tu tenant, usuario owner y onboarding inicial en un solo paso.</p>
        <form action={onSubmit}>
          <input name="tenantName" placeholder="Nombre de la tienda" required />
          <input name="tenantSlug" placeholder="slug (ej: mateando)" required />
          <input name="ownerDisplayName" placeholder="Nombre del owner" required />
          <input type="email" name="ownerEmail" placeholder="Email owner" required />
          <input type="password" name="ownerPassword" placeholder="Password minimo 8 caracteres" required />
          <button type="submit">Crear tienda</button>
          {error ? <p className="error">{error}</p> : null}
          {status ? <p className="success">{status}</p> : null}
        </form>
      </section>
    </main>
  );
}