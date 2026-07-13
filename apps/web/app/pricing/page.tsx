export default function PricingPage() {
  return (
    <main className="form-page">
      <section className="container panel-grid">
        <article className="card">
          <h2>Starter</h2>
          <p className="lead">$14.990 / mes</p>
          <ul>
            <li>1 tienda activa</li>
            <li>Catalogo + Checkout Pro</li>
            <li>Plantillas A/B/C</li>
          </ul>
        </article>
        <article className="card">
          <h2>Growth</h2>
          <p className="lead">$39.990 / mes</p>
          <ul>
            <li>Hasta 5 tiendas</li>
            <li>Feature flags avanzados</li>
            <li>Marketplace OAuth skeleton</li>
          </ul>
        </article>
        <article className="card full">
          <h2>Extras opcionales</h2>
          <p className="lead">ARCA, inventario QR y modulos de crecimiento se activan por tenant con feature flags.</p>
        </article>
      </section>
    </main>
  );
}