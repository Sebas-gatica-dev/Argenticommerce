import type { Product, StoreLayout } from "@/lib/types";

type Props = {
  layout: StoreLayout;
  products: Product[];
};

const DEFAULT_BLOG_POSTS = [
  {
    tag: "Ventas",
    title: "Como aumentar conversiones con fichas de producto claras",
    body: "Mejora titulos, fotos y precios para que el cliente tome decisiones mas rapido.",
  },
  {
    tag: "Marketing",
    title: "Promociones semanales sin romper el margen",
    body: "Combina bundles, topes de descuento y categorias ancla para vender mas sin perder rentabilidad.",
  },
  {
    tag: "Operaciones",
    title: "Checklist para despachos en menos de 24 horas",
    body: "Organiza inventario, etiquetas y notificaciones para una experiencia post-compra superior.",
  },
];

function pickString(config: Record<string, unknown>, key: string, fallback: string) {
  const value = config[key];
  return typeof value === "string" && value.trim().length > 0 ? value : fallback;
}

function pickNumber(config: Record<string, unknown>, key: string, fallback: number) {
  const value = Number(config[key]);
  if (!Number.isFinite(value)) return fallback;
  return Math.max(1, Math.floor(value));
}

export function StorefrontSections({ layout, products }: Props) {
  const sections = [...(layout.layout.sections ?? [])].sort((a, b) => a.order - b.order);
  const visibleProducts = products.filter((product) => product.visible !== false);
  const categories = [...new Set(visibleProducts.map((product) => product.category))];

  return (
    <main className={`storefront template-${layout.templateCode.toLowerCase()}`}>
      {sections.map((section, index) => {
        const config = section.config ?? {};
        const safeConfig = typeof config === "object" && config !== null ? (config as Record<string, unknown>) : {};
        const key = `${section.type}-${index}`;

        if (section.type === "announcement") {
          return (
            <section className="card ribbon" key={key}>
              <p>{pickString(safeConfig, "text", "Envios a todo el pais")}</p>
            </section>
          );
        }

        if (section.type === "hero") {
          return (
            <section className="card hero" key={key}>
              <h1>{pickString(safeConfig, "title", "Tu tienda digital")}</h1>
              <p>{pickString(safeConfig, "subtitle", "Configura secciones y vende con estilo propio.")}</p>
              <a href="#catalog">{pickString(safeConfig, "cta", "Comprar")}</a>
            </section>
          );
        }

        if (section.type === "heroSlider") {
          const previewProducts = visibleProducts.slice(0, 3);
          return (
            <section className="card hero-slider" key={key}>
              <header>
                <h2>{pickString(safeConfig, "title", "Coleccion destacada")}</h2>
                <p>{pickString(safeConfig, "subtitle", "Inspirado en Tailstore, adaptado al branding ArgentiCommerce.")}</p>
              </header>
              <div className="slider-track">
                {previewProducts.map((product) => (
                  <article key={product.id} className="slider-card">
                    <div className="thumb" style={{ backgroundImage: `url(${product.imageUrls[0] ?? "https://picsum.photos/seed/default/800/600"})` }} />
                    <h3>{product.name}</h3>
                    <strong>${product.currentPrice.toLocaleString("es-AR")}</strong>
                  </article>
                ))}
              </div>
            </section>
          );
        }

        if (section.type === "categoryBanners") {
          return (
            <section className="card category-banners" key={key}>
              <h2>{pickString(safeConfig, "title", "Categorias destacadas")}</h2>
              <div className="banner-grid">
                {categories.slice(0, 3).map((category) => (
                  <article key={category} className="banner-card">
                    <h3>{category}</h3>
                    <p>{visibleProducts.filter((product) => product.category === category).length} productos</p>
                  </article>
                ))}
              </div>
            </section>
          );
        }

        if (section.type === "popularProducts") {
          const limit = pickNumber(safeConfig, "limit", 8);
          return (
            <section className="card catalog" key={key} id="catalog">
              <h2>{pickString(safeConfig, "title", "Productos populares")}</h2>
              <div className="product-grid">
                {visibleProducts.slice(0, limit).map((product) => (
                  <article key={product.id}>
                    <div className="thumb" style={{ backgroundImage: `url(${product.imageUrls[0] ?? "https://picsum.photos/seed/default/800/600"})` }} />
                    <h3>{product.name}</h3>
                    <p>{product.description}</p>
                    <strong>${product.currentPrice.toLocaleString("es-AR")}</strong>
                  </article>
                ))}
              </div>
            </section>
          );
        }

        if (section.type === "latestProducts") {
          const limit = pickNumber(safeConfig, "limit", 8);
          const latest = [...visibleProducts].reverse().slice(0, limit);
          return (
            <section className="card catalog" key={key} id="catalog">
              <h2>{pickString(safeConfig, "title", "Ultimos ingresos")}</h2>
              <div className="product-grid">
                {latest.map((product) => (
                  <article key={product.id}>
                    <div className="thumb" style={{ backgroundImage: `url(${product.imageUrls[0] ?? "https://picsum.photos/seed/default/800/600"})` }} />
                    <h3>{product.name}</h3>
                    <p>{product.description}</p>
                    <strong>${product.currentPrice.toLocaleString("es-AR")}</strong>
                  </article>
                ))}
              </div>
            </section>
          );
        }

        if (section.type === "brandStrip") {
          const rawBrands = safeConfig.brands;
          const brands =
            Array.isArray(rawBrands) && rawBrands.length > 0
              ? rawBrands.map((value) => String(value))
              : ["Argenti One", "Mate Labs", "Pampa Studio", "Sur Gear", "Rio Digital"];
          return (
            <section className="card brand-strip" key={key}>
              <h2>{pickString(safeConfig, "title", "Marcas destacadas")}</h2>
              <div className="chips">
                {brands.map((brand) => (
                  <span key={brand}>{brand}</span>
                ))}
              </div>
            </section>
          );
        }

        if (section.type === "promoBanner") {
          return (
            <section className="card promo-banner" key={key}>
              <h2>{pickString(safeConfig, "title", "Promociones de temporada")}</h2>
              <p>{pickString(safeConfig, "subtitle", "Potencia tus ventas con campañas listas para activar.")}</p>
              <div className="actions">
                <a href="#catalog">{pickString(safeConfig, "primaryCta", "Ver promos")}</a>
                <a href="#catalog">{pickString(safeConfig, "secondaryCta", "Novedades")}</a>
              </div>
            </section>
          );
        }

        if (section.type === "blogHighlights") {
          return (
            <section className="card blog-grid" key={key}>
              <h2>{pickString(safeConfig, "title", "Recursos para crecer")}</h2>
              <div className="blog-items">
                {DEFAULT_BLOG_POSTS.map((post) => (
                  <article key={post.title}>
                    <small>{post.tag}</small>
                    <h3>{post.title}</h3>
                    <p>{post.body}</p>
                  </article>
                ))}
              </div>
            </section>
          );
        }

        if (section.type === "newsletter") {
          return (
            <section className="card newsletter" key={key}>
              <h2>{pickString(safeConfig, "title", "Recibi novedades y descuentos")}</h2>
              <form>
                <input type="email" placeholder="email@tienda.com" />
                <button type="button">Suscribirme</button>
              </form>
            </section>
          );
        }

        if (section.type === "faq") {
          return (
            <section className="card faq" key={key}>
              <h2>{pickString(safeConfig, "title", "Preguntas frecuentes")}</h2>
              <details>
                <summary>Como pago mi compra?</summary>
                <p>El checkout redirige a Mercado Pago y vuelve a tu storefront cuando finaliza.</p>
              </details>
              <details>
                <summary>Cuando se confirma?</summary>
                <p>La confirmacion final se consolida por webhook idempotente del proveedor.</p>
              </details>
            </section>
          );
        }

        const limit = pickNumber(safeConfig, "limit", 8);
        return (
          <section className="card catalog" key={key} id="catalog">
            <h2>{pickString(safeConfig, "title", "Productos")}</h2>
            <div className="product-grid">
              {visibleProducts.slice(0, limit).map((product) => (
                <article key={product.id}>
                  <div className="thumb" style={{ backgroundImage: `url(${product.imageUrls[0] ?? "https://picsum.photos/seed/default/800/600"})` }} />
                  <h3>{product.name}</h3>
                  <p>{product.description}</p>
                  <strong>${product.currentPrice.toLocaleString("es-AR")}</strong>
                </article>
              ))}
            </div>
          </section>
        );
      })}
    </main>
  );
}
