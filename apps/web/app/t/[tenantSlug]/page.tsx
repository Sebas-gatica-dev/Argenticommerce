import { notFound } from "next/navigation";
import { CheckoutWidget } from "@/components/CheckoutWidget";
import { StorefrontSections } from "@/components/StorefrontSections";
import { publicProducts, publicStoreLayout } from "@/lib/api";

type Props = {
  params: Promise<{ tenantSlug: string }>;
};

export default async function TenantStorePage({ params }: Props) {
  const { tenantSlug } = await params;
  const data = await Promise.all([publicStoreLayout(tenantSlug), publicProducts(tenantSlug)]).catch(() => null);
  if (!data) {
    notFound();
  }

  const [layout, products] = data;

  return (
    <main className="store-page">
      <section className="container">
        <h1>{tenantSlug}.argenticommerce</h1>
        <p className="lead">Storefront multi-tenant estilo Tailstore renderizado dinamicamente desde secciones persistidas.</p>
        <StorefrontSections layout={layout} products={products} />
        <CheckoutWidget tenantSlug={tenantSlug} products={products} />
      </section>
    </main>
  );
}
