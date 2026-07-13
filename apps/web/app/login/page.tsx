"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { z } from "zod";
import { login } from "@/lib/api";
import { saveToken } from "@/lib/auth";

const schema = z.object({
  email: z.string().email(),
  password: z.string().min(1),
});

export default function LoginPage() {
  const router = useRouter();
  const [error, setError] = useState<string | null>(null);

  async function onSubmit(formData: FormData) {
    setError(null);

    const parsed = schema.safeParse({
      email: formData.get("email"),
      password: formData.get("password"),
    });

    if (!parsed.success) {
      setError("Credenciales invalidas");
      return;
    }

    try {
      const response = await login(parsed.data.email, parsed.data.password);
      saveToken(response.accessToken);
      router.push("/seller");
      router.refresh();
    } catch {
      setError("No se pudo iniciar sesion");
    }
  }

  return (
    <main className="form-page">
      <section className="container">
        <h1>Login del panel</h1>
        <p className="lead">Demo seed: admin@argenti.local, collab@argenti.local, seller@mateando.local / password</p>
        <form action={onSubmit}>
          <input type="email" name="email" placeholder="Email" required />
          <input type="password" name="password" placeholder="Password" required />
          <button type="submit">Entrar</button>
          {error ? <p className="error">{error}</p> : null}
        </form>
        <p className="lead">
          Si no tenes cuenta, <Link href="/register">crea una tienda</Link>.
        </p>
      </section>
    </main>
  );
}
