import Link from "next/link";
import { BrandLogo } from "@/components/BrandLogo";

export default function HomePage() {
  return (
    <main className="hero-wrap">
      <section className="container hero-grid">
        <article className="hero-card">
          <BrandLogo size="lg" />
          <h1>Ecommerce multi-tenant listo para vender</h1>
          <p className="lead">
            ArgentiCommerce te da storefront, panel de gestion, Checkout Pro y webhooks idempotentes para lanzar tiendas de
            multiples vendedores sobre una misma plataforma.
          </p>
          <div className="actions">
            <Link href="/register" className="btn primary">
              Crear tienda
            </Link>
            <Link href="/pricing" className="btn secondary">
              Ver planes
            </Link>
            <Link href="/t/mateando" className="btn">
              Ver demo storefront
            </Link>
          </div>
        </article>
        <aside className="hero-card kpi-grid">
          <article>
            <h3>3 variantes Tailstore</h3>
            <p className="lead">Template A/B/C con modo edicion liviano y secciones persistidas por tenant.</p>
          </article>
          <article>
            <h3>RBAC granular</h3>
            <p className="lead">Roles Admin, Colaborador, Vendedor y Comprador con permisos atomicos.</p>
          </article>
          <article>
            <h3>Pagos confiables</h3>
            <p className="lead">Checkout Pro + confirmacion por webhook + idempotencia.</p>
          </article>
        </aside>
      </section>
    </main>
  );
}
