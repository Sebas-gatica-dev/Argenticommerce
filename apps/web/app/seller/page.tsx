"use client";

import Link from "next/link";
import { useEffect, useMemo, useState } from "react";
import { z } from "zod";
import {
  bulkAdjustPrice,
  createPlatformCollaborator,
  createTenantCollaborator,
  createTenantProduct,
  currentSubscription,
  me,
  platformTenants,
  tenantCollaboratorPermissions,
  tenantCollaborators,
  tenantFlags,
  tenantHomeLayout,
  tenantProducts,
  updateTenantCollaboratorPermissions,
  updateTenantHomeLayout,
  upsertFlag,
} from "@/lib/api";
import { clearToken, readToken } from "@/lib/auth";
import type {
  Collaborator,
  FeatureFlag,
  LayoutSection,
  PermissionOption,
  Product,
  StoreLayout,
  TenantSubscription,
  TenantSummary,
  UserProfile,
} from "@/lib/types";

const productSchema = z.object({
  name: z.string().min(2),
  description: z.string().min(2),
  basePrice: z.coerce.number().nonnegative(),
  currentPrice: z.coerce.number().nonnegative(),
  stock: z.coerce.number().int().nonnegative(),
  category: z.string().min(2),
  tags: z.string().optional(),
  imageUrl: z.string().url(),
});

const inflationSchema = z.object({
  percentage: z.coerce.number().min(-99).max(500),
  category: z.string().optional(),
  tag: z.string().optional(),
});

const collaboratorSchema = z.object({
  email: z.string().email(),
  password: z.string().min(8),
  displayName: z.string().min(2),
});

const ROLE_LABELS: Record<string, string> = {
  ROLE_PLATFORM_ADMIN: "Admin Principal",
  ROLE_PLATFORM_COLLABORATOR: "Colaborador Plataforma",
  ROLE_TENANT_SELLER: "Vendedor",
  ROLE_TENANT_COLLABORATOR: "Colaborador Tienda",
  ROLE_TENANT_BUYER: "Comprador",
};

const PLATFORM_PERMISSION_OPTIONS: PermissionOption[] = [
  { code: "PLATFORM:TENANT:READ", label: "Ver tenants" },
  { code: "PLATFORM:TENANT:WRITE", label: "Editar tenants" },
  { code: "PLATFORM:COLLABORATOR:WRITE", label: "Gestionar colaboradores" },
  { code: "PLATFORM:BREAK_GLASS:USE", label: "Break-glass" },
  { code: "PLATFORM:IMPERSONATE", label: "Impersonar usuarios" },
  { code: "PLATFORM:SUBSCRIPTION:WRITE", label: "Gestionar suscripciones" },
];

const MANDATORY_PLATFORM_PERMISSIONS = ["PLATFORM:TENANT:READ", "PLATFORM:SUBSCRIPTION:WRITE"];
const MANDATORY_TENANT_PERMISSIONS = ["TENANT:PRODUCT:READ"];

const TEMPLATE_PRESETS: Record<StoreLayout["templateCode"], { sections: LayoutSection[] }> = {
  TEMPLATE_A: {
    sections: [
      { type: "heroSlider", order: 1, config: { title: "Coleccion principal", subtitle: "Variante Tailstore A", cta: "Comprar" } },
      { type: "categoryBanners", order: 2, config: { title: "Categorias top" } },
      { type: "popularProducts", order: 3, config: { title: "Mas vendidos", limit: 8 } },
      { type: "brandStrip", order: 4, config: { title: "Marcas destacadas" } },
      { type: "newsletter", order: 5, config: { title: "Recibi ofertas de la semana" } },
    ],
  },
  TEMPLATE_B: {
    sections: [
      { type: "announcement", order: 1, config: { text: "Envios express y cuotas sin interes" } },
      { type: "hero", order: 2, config: { title: "Temporada premium", subtitle: "Variante Tailstore B", cta: "Ver catalogo" } },
      { type: "latestProducts", order: 3, config: { title: "Nuevos ingresos", limit: 8 } },
      { type: "promoBanner", order: 4, config: { title: "Hot Week", subtitle: "Hasta 25% OFF", primaryCta: "Ver promos", secondaryCta: "Ver novedades" } },
      { type: "newsletter", order: 5, config: { title: "Suscribite para mas descuentos" } },
    ],
  },
  TEMPLATE_C: {
    sections: [
      { type: "hero", order: 1, config: { title: "Template minimal", subtitle: "Variante Tailstore C", cta: "Explorar productos" } },
      { type: "productGrid", order: 2, config: { title: "Destacados", limit: 10 } },
      { type: "blogHighlights", order: 3, config: { title: "Ideas para crecer" } },
      { type: "faq", order: 4, config: { title: "Preguntas frecuentes" } },
      { type: "newsletter", order: 5, config: { title: "Novedades semanales" } },
    ],
  },
};

function uniqueWithMandatory(values: string[], mandatory: string[]) {
  return [...new Set([...values, ...mandatory])];
}

function roleLabel(role: string) {
  return ROLE_LABELS[role] ?? role.replace("ROLE_", "").replaceAll("_", " ");
}

export default function SellerPanelPage() {
  const [token, setToken] = useState<string | null>(null);
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [products, setProducts] = useState<Product[]>([]);
  const [layout, setLayout] = useState<StoreLayout | null>(null);
  const [layoutEditor, setLayoutEditor] = useState("");
  const [selectedTemplateCode, setSelectedTemplateCode] = useState<StoreLayout["templateCode"]>("TEMPLATE_A");
  const [flags, setFlags] = useState<FeatureFlag[]>([]);
  const [subscription, setSubscription] = useState<TenantSubscription | null>(null);
  const [tenants, setTenants] = useState<TenantSummary[]>([]);
  const [tenantPermissionOptions, setTenantPermissionOptions] = useState<PermissionOption[]>([]);
  const [tenantCollaboratorList, setTenantCollaboratorList] = useState<Collaborator[]>([]);
  const [collaboratorPermissionDrafts, setCollaboratorPermissionDrafts] = useState<Record<string, string[]>>({});
  const [newTenantPermissions, setNewTenantPermissions] = useState<string[]>([...MANDATORY_TENANT_PERMISSIONS]);
  const [newPlatformPermissions, setNewPlatformPermissions] = useState<string[]>([...MANDATORY_PLATFORM_PERMISSIONS]);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const stored = readToken();
    setToken(stored);

    if (!stored) {
      setLoading(false);
      return;
    }

    void hydrate(stored);
  }, []);

  async function hydrate(authToken: string) {
    setLoading(true);
    setError(null);
    setMessage(null);

    try {
      const profileData = await me(authToken);
      setProfile(profileData);

      const authorities = new Set(profileData.authorities);
      const jobs: Array<Promise<void>> = [];

      if (authorities.has("TENANT:PRODUCT:READ") || authorities.has("TENANT:PRODUCT:WRITE")) {
        jobs.push(
          tenantProducts(authToken).then((data) => {
            setProducts(data);
          })
        );
      } else {
        setProducts([]);
      }

      if (authorities.has("TENANT:DESIGN:EDIT")) {
        jobs.push(
          tenantHomeLayout(authToken).then((data) => {
            setLayout(data);
            setSelectedTemplateCode(data.templateCode);
            setLayoutEditor(JSON.stringify(data.layout, null, 2));
          })
        );
      } else {
        setLayout(null);
        setLayoutEditor("");
      }

      if (authorities.has("TENANT:FEATURE_FLAGS:WRITE")) {
        jobs.push(
          tenantFlags(authToken).then((data) => {
            setFlags(data);
          })
        );
      } else {
        setFlags([]);
      }

      if (profileData.scope === "TENANT") {
        jobs.push(
          currentSubscription(authToken).then((data) => {
            setSubscription(data);
          })
        );
      } else {
        setSubscription(null);
      }

      if (authorities.has("PLATFORM:TENANT:READ")) {
        jobs.push(
          platformTenants(authToken).then((data) => {
            setTenants(data);
          })
        );
      } else {
        setTenants([]);
      }

      if (authorities.has("TENANT:COLLABORATOR:MANAGE")) {
        jobs.push(
          Promise.all([tenantCollaborators(authToken), tenantCollaboratorPermissions(authToken)]).then(([collaboratorsData, options]) => {
            setTenantCollaboratorList(collaboratorsData);
            setTenantPermissionOptions(options);
            setNewTenantPermissions((current) => uniqueWithMandatory(current, MANDATORY_TENANT_PERMISSIONS));

            const drafts: Record<string, string[]> = {};
            collaboratorsData.forEach((collaborator) => {
              drafts[collaborator.id] = uniqueWithMandatory(
                options.map((option) => option.code).filter((code) => collaborator.authorities.includes(code)),
                MANDATORY_TENANT_PERMISSIONS
              );
            });
            setCollaboratorPermissionDrafts(drafts);
          })
        );
      } else {
        setTenantPermissionOptions([]);
        setTenantCollaboratorList([]);
        setCollaboratorPermissionDrafts({});
      }

      await Promise.all(jobs);
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo cargar el panel");
    } finally {
      setLoading(false);
    }
  }

  const can = useMemo(() => {
    const authorities = new Set(profile?.authorities ?? []);
    return {
      productRead: authorities.has("TENANT:PRODUCT:READ"),
      productWrite: authorities.has("TENANT:PRODUCT:WRITE"),
      design: authorities.has("TENANT:DESIGN:EDIT"),
      pricing: authorities.has("TENANT:PRICING:BULK"),
      flags: authorities.has("TENANT:FEATURE_FLAGS:WRITE"),
      tenantCollaboratorManage: authorities.has("TENANT:COLLABORATOR:MANAGE"),
      platformTenantRead: authorities.has("PLATFORM:TENANT:READ"),
      platformCollaboratorWrite: authorities.has("PLATFORM:COLLABORATOR:WRITE"),
    };
  }, [profile]);

  const moduleVisibility = useMemo(
    () => [
      { id: "overview", title: "Resumen", visible: true },
      { id: "catalog", title: "Catalogo", visible: can.productRead || can.productWrite },
      { id: "product-create", title: "Alta de productos", visible: can.productWrite },
      { id: "pricing", title: "Ajuste inflacion", visible: can.pricing },
      { id: "templates", title: "Plantillas y secciones", visible: can.design },
      { id: "flags", title: "Feature flags", visible: can.flags },
      { id: "tenant-collaborators", title: "Colaboradores tenant", visible: can.tenantCollaboratorManage },
      { id: "platform-tenants", title: "Tenants plataforma", visible: can.platformTenantRead },
      { id: "platform-collaborators", title: "Colaboradores plataforma", visible: can.platformCollaboratorWrite },
    ],
    [can]
  );

  async function handleCreateProduct(formData: FormData) {
    if (!token) return;
    setError(null);
    setMessage(null);

    const parsed = productSchema.safeParse({
      name: formData.get("name"),
      description: formData.get("description"),
      basePrice: formData.get("basePrice"),
      currentPrice: formData.get("currentPrice"),
      stock: formData.get("stock"),
      category: formData.get("category"),
      tags: formData.get("tags"),
      imageUrl: formData.get("imageUrl"),
    });

    if (!parsed.success) {
      setError(parsed.error.issues[0]?.message ?? "Producto invalido");
      return;
    }

    try {
      await createTenantProduct(token, {
        name: parsed.data.name,
        description: parsed.data.description,
        basePrice: parsed.data.basePrice,
        currentPrice: parsed.data.currentPrice,
        stock: parsed.data.stock,
        category: parsed.data.category,
        tags: parsed.data.tags ? parsed.data.tags.split(",").map((value) => value.trim()).filter(Boolean) : [],
        imageUrls: [parsed.data.imageUrl],
        visible: true,
      });
      setProducts(await tenantProducts(token));
      setMessage("Producto creado");
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo crear el producto");
    }
  }

  async function handleBulkAdjust(formData: FormData) {
    if (!token) return;
    setError(null);
    setMessage(null);

    const parsed = inflationSchema.safeParse({
      percentage: formData.get("percentage"),
      category: formData.get("category"),
      tag: formData.get("tag"),
    });

    if (!parsed.success) {
      setError(parsed.error.issues[0]?.message ?? "Ajuste invalido");
      return;
    }

    try {
      const response = await bulkAdjustPrice(token, {
        percentage: parsed.data.percentage,
        category: parsed.data.category || undefined,
        tag: parsed.data.tag || undefined,
      });
      setProducts(await tenantProducts(token));
      setMessage(`Ajuste aplicado en ${response.updated} productos`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo aplicar ajuste");
    }
  }

  async function handleSaveLayout() {
    if (!token) return;
    setError(null);
    setMessage(null);

    try {
      const parsedLayout = JSON.parse(layoutEditor) as Record<string, unknown>;
      const updated = await updateTenantHomeLayout(token, {
        templateCode: selectedTemplateCode,
        layout: parsedLayout,
      });
      setLayout(updated);
      setLayoutEditor(JSON.stringify(updated.layout, null, 2));
      setMessage(`Plantilla ${updated.templateCode} guardada`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo guardar layout");
    }
  }

  function applyTemplatePreset(templateCode: StoreLayout["templateCode"]) {
    setSelectedTemplateCode(templateCode);
    setLayoutEditor(JSON.stringify(TEMPLATE_PRESETS[templateCode], null, 2));
  }

  async function toggleFlag(flag: FeatureFlag) {
    if (!token) return;
    setError(null);
    setMessage(null);

    try {
      const updated = await upsertFlag(token, { key: flag.key, enabled: !flag.enabled });
      setFlags((current) => current.map((entry) => (entry.key === updated.key ? updated : entry)));
      setMessage(`Feature flag ${updated.key} = ${updated.enabled}`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo actualizar flag");
    }
  }

  function toggleNewTenantPermission(code: string) {
    setNewTenantPermissions((current) => {
      if (current.includes(code)) {
        return uniqueWithMandatory(
          current.filter((item) => item !== code),
          MANDATORY_TENANT_PERMISSIONS
        );
      }
      return uniqueWithMandatory([...current, code], MANDATORY_TENANT_PERMISSIONS);
    });
  }

  function toggleCollaboratorPermission(collaboratorId: string, code: string) {
    setCollaboratorPermissionDrafts((current) => {
      const existing = current[collaboratorId] ?? [...MANDATORY_TENANT_PERMISSIONS];
      const next = existing.includes(code) ? existing.filter((item) => item !== code) : [...existing, code];
      return {
        ...current,
        [collaboratorId]: uniqueWithMandatory(next, MANDATORY_TENANT_PERMISSIONS),
      };
    });
  }

  async function handleCreateTenantCollaborator(formData: FormData) {
    if (!token) return;
    setError(null);
    setMessage(null);

    const parsed = collaboratorSchema.safeParse({
      email: formData.get("email"),
      password: formData.get("password"),
      displayName: formData.get("displayName"),
    });
    if (!parsed.success) {
      setError(parsed.error.issues[0]?.message ?? "Datos invalidos");
      return;
    }

    try {
      await createTenantCollaborator(token, {
        email: parsed.data.email,
        password: parsed.data.password,
        displayName: parsed.data.displayName,
        permissions: uniqueWithMandatory(newTenantPermissions, MANDATORY_TENANT_PERMISSIONS),
      });

      const refreshed = await tenantCollaborators(token);
      setTenantCollaboratorList(refreshed);
      setMessage("Colaborador tenant creado");
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo crear colaborador");
    }
  }

  async function handleSaveTenantCollaboratorPermissions(collaboratorId: string) {
    if (!token) return;
    setError(null);
    setMessage(null);

    try {
      const permissions = uniqueWithMandatory(
        collaboratorPermissionDrafts[collaboratorId] ?? [],
        MANDATORY_TENANT_PERMISSIONS
      );
      const updated = await updateTenantCollaboratorPermissions(token, collaboratorId, permissions);
      setTenantCollaboratorList((current) => current.map((collaborator) => (collaborator.id === updated.id ? updated : collaborator)));
      setMessage(`Permisos actualizados para ${updated.displayName}`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo actualizar permisos");
    }
  }

  function toggleNewPlatformPermission(code: string) {
    setNewPlatformPermissions((current) => {
      if (current.includes(code)) {
        return uniqueWithMandatory(
          current.filter((item) => item !== code),
          MANDATORY_PLATFORM_PERMISSIONS
        );
      }
      return uniqueWithMandatory([...current, code], MANDATORY_PLATFORM_PERMISSIONS);
    });
  }

  async function handleCreatePlatformCollaborator(formData: FormData) {
    if (!token) return;
    setError(null);
    setMessage(null);

    const parsed = collaboratorSchema.safeParse({
      email: formData.get("email"),
      password: formData.get("password"),
      displayName: formData.get("displayName"),
    });
    if (!parsed.success) {
      setError(parsed.error.issues[0]?.message ?? "Datos invalidos");
      return;
    }

    try {
      await createPlatformCollaborator(token, {
        email: parsed.data.email,
        password: parsed.data.password,
        displayName: parsed.data.displayName,
        permissions: uniqueWithMandatory(newPlatformPermissions, MANDATORY_PLATFORM_PERMISSIONS),
      });
      setMessage("Colaborador plataforma creado");
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo crear colaborador plataforma");
    }
  }

  function logout() {
    clearToken();
    setToken(null);
    setProfile(null);
  }

  if (loading) {
    return (
      <main className="panel-page">
        <section className="container card">
          <p className="lead">Cargando panel...</p>
        </section>
      </main>
    );
  }

  if (!token || !profile) {
    return (
      <main className="panel-page">
        <section className="container card">
          <h1>Panel ArgentiCommerce</h1>
          <p className="lead">Necesitas iniciar sesion para continuar.</p>
          <Link href="/login" className="btn primary">
            Ir a login
          </Link>
        </section>
      </main>
    );
  }

  const subscriptionBlocked =
    profile.scope === "TENANT" && subscription !== null && !["ACTIVE", "TRIAL"].includes(subscription.status);

  return (
    <main className="panel-page admin-shell">
      <section className="container admin-layout">
        <aside className="card admin-sidebar">
          <h2>ArgentiCommerce</h2>
          <p className="lead">Panel estilo TailAdmin para todos los roles.</p>
          <nav>
            {moduleVisibility
              .filter((module) => module.visible)
              .map((module) => (
                <a key={module.id} href={`#${module.id}`}>
                  {module.title}
                </a>
              ))}
          </nav>
          <button className="btn" onClick={logout}>
            Cerrar sesion
          </button>
        </aside>

        <section className="admin-content">
          <header className="card admin-header" id="overview">
            <h1>Panel de {profile.displayName}</h1>
            <p className="lead">
              Scope: {profile.scope} | Tenant: {profile.tenantId ?? "N/A"} | Suscripcion: {subscription?.status ?? "N/A"}
            </p>
            <div className="role-badges">
              {profile.roles.map((role) => (
                <span key={role}>{roleLabel(role)}</span>
              ))}
            </div>
            <div className="actions">
              <Link href={`/t/${layout?.tenantSlug ?? "mateando"}`} className="btn secondary">
                Ver storefront
              </Link>
            </div>
            {subscriptionBlocked ? (
              <p className="error">Suscripcion inactiva: se bloquean operaciones de escritura en tenant.</p>
            ) : null}
            {error ? <p className="error">{error}</p> : null}
            {message ? <p className="success">{message}</p> : null}
          </header>

          <section className="panel-grid">
            <article className="card full">
              <h2>Matriz de acceso por rol</h2>
              <div className="access-grid">
                {moduleVisibility.map((module) => (
                  <div key={module.id} className={module.visible ? "access-ok" : "access-no"}>
                    <strong>{module.title}</strong>
                    <p>{module.visible ? "Visible" : "Oculto por permisos"}</p>
                  </div>
                ))}
              </div>
            </article>

            {can.productRead || can.productWrite ? (
              <article className="card full" id="catalog">
                <h2>Catalogo</h2>
                <div className="product-grid">
                  {products.map((product) => (
                    <article key={product.id}>
                      <div className="thumb" style={{ backgroundImage: `url(${product.imageUrls[0] ?? "https://picsum.photos/seed/default/500/300"})` }} />
                      <h3>{product.name}</h3>
                      <p>{product.category}</p>
                      <strong>${product.currentPrice.toLocaleString("es-AR")}</strong>
                    </article>
                  ))}
                </div>
              </article>
            ) : null}

            {can.productWrite ? (
              <article className="card" id="product-create">
                <h2>Nuevo producto</h2>
                <form action={handleCreateProduct}>
                  <input name="name" placeholder="Nombre" required />
                  <input name="description" placeholder="Descripcion" required />
                  <input name="basePrice" type="number" min={0} step="0.01" placeholder="Precio base" required />
                  <input name="currentPrice" type="number" min={0} step="0.01" placeholder="Precio actual" required />
                  <input name="stock" type="number" min={0} placeholder="Stock" required />
                  <input name="category" placeholder="Categoria" required />
                  <input name="tags" placeholder="tags,separados,por,coma" />
                  <input name="imageUrl" type="url" placeholder="https://..." required />
                  <button type="submit" disabled={Boolean(subscriptionBlocked)}>
                    Guardar producto
                  </button>
                </form>
              </article>
            ) : null}

            {can.pricing ? (
              <article className="card" id="pricing">
                <h2>Ajuste por inflacion</h2>
                <form action={handleBulkAdjust}>
                  <input name="percentage" type="number" step="0.01" placeholder="% (+10 / -5)" required />
                  <input name="category" placeholder="Filtrar por categoria (opcional)" />
                  <input name="tag" placeholder="Filtrar por tag (opcional)" />
                  <button type="submit" disabled={Boolean(subscriptionBlocked)}>
                    Aplicar ajuste masivo
                  </button>
                </form>
              </article>
            ) : null}

            {can.design ? (
              <article className="card full" id="templates">
                <h2>Plantillas ecommerce (base Tailstore)</h2>
                <p className="lead">Selecciona variante A/B/C y ajusta secciones en modo edicion liviano.</p>
                <div className="template-switch">
                  {(["TEMPLATE_A", "TEMPLATE_B", "TEMPLATE_C"] as StoreLayout["templateCode"][]).map((templateCode) => (
                    <button
                      key={templateCode}
                      className={selectedTemplateCode === templateCode ? "btn primary" : "btn"}
                      type="button"
                      onClick={() => applyTemplatePreset(templateCode)}
                    >
                      {templateCode}
                    </button>
                  ))}
                </div>
                <textarea rows={14} value={layoutEditor} onChange={(event) => setLayoutEditor(event.target.value)} />
                <div className="actions">
                  <button type="button" onClick={handleSaveLayout} disabled={Boolean(subscriptionBlocked)}>
                    Guardar plantilla y secciones
                  </button>
                </div>
              </article>
            ) : null}

            {can.flags ? (
              <article className="card full" id="flags">
                <h2>Feature flags del tenant</h2>
                <div className="product-grid">
                  {flags.map((flag) => (
                    <article key={flag.key}>
                      <h3>{flag.key}</h3>
                      <p>{flag.enabled ? "ACTIVO" : "INACTIVO"}</p>
                      <button onClick={() => toggleFlag(flag)} disabled={Boolean(subscriptionBlocked)}>
                        Toggle
                      </button>
                    </article>
                  ))}
                </div>
              </article>
            ) : null}

            {can.tenantCollaboratorManage ? (
              <article className="card full" id="tenant-collaborators">
                <h2>Colaboradores del tenant</h2>
                <p className="lead">Define exactamente que secciones ve cada colaborador mediante permisos.</p>
                <form action={handleCreateTenantCollaborator} className="collab-form">
                  <input name="displayName" placeholder="Nombre colaborador" required />
                  <input name="email" type="email" placeholder="email@dominio.com" required />
                  <input name="password" type="password" placeholder="Password minimo 8" required />
                  <div className="permission-grid">
                    {tenantPermissionOptions.map((permission) => (
                      <label key={permission.code}>
                        <input
                          type="checkbox"
                          checked={newTenantPermissions.includes(permission.code)}
                          onChange={() => toggleNewTenantPermission(permission.code)}
                        />
                        <span>{permission.label}</span>
                      </label>
                    ))}
                  </div>
                  <button type="submit" disabled={Boolean(subscriptionBlocked)}>
                    Crear colaborador tenant
                  </button>
                </form>

                <div className="collab-list">
                  {tenantCollaboratorList.map((collaborator) => (
                    <article key={collaborator.id} className="collab-card">
                      <h3>{collaborator.displayName}</h3>
                      <p>{collaborator.email}</p>
                      <div className="permission-grid">
                        {tenantPermissionOptions.map((permission) => (
                          <label key={`${collaborator.id}-${permission.code}`}>
                            <input
                              type="checkbox"
                              checked={(collaboratorPermissionDrafts[collaborator.id] ?? []).includes(permission.code)}
                              onChange={() => toggleCollaboratorPermission(collaborator.id, permission.code)}
                            />
                            <span>{permission.label}</span>
                          </label>
                        ))}
                      </div>
                      <button
                        type="button"
                        onClick={() => handleSaveTenantCollaboratorPermissions(collaborator.id)}
                        disabled={Boolean(subscriptionBlocked)}
                      >
                        Guardar permisos
                      </button>
                    </article>
                  ))}
                </div>
              </article>
            ) : null}

            {can.platformTenantRead ? (
              <article className="card full" id="platform-tenants">
                <h2>Tenants de plataforma</h2>
                <div className="tenant-list">
                  {tenants.map((tenant) => (
                    <article key={tenant.id}>
                      <h3>{tenant.name}</h3>
                      <p>
                        {tenant.slug}.argenticommerce | {tenant.selectedTemplate} | {tenant.subscriptionStatus}
                      </p>
                    </article>
                  ))}
                </div>
              </article>
            ) : null}

            {can.platformCollaboratorWrite ? (
              <article className="card full" id="platform-collaborators">
                <h2>Crear colaborador de plataforma</h2>
                <form action={handleCreatePlatformCollaborator} className="collab-form">
                  <input name="displayName" placeholder="Nombre colaborador" required />
                  <input name="email" type="email" placeholder="email@dominio.com" required />
                  <input name="password" type="password" placeholder="Password minimo 8" required />
                  <div className="permission-grid">
                    {PLATFORM_PERMISSION_OPTIONS.map((permission) => (
                      <label key={permission.code}>
                        <input
                          type="checkbox"
                          checked={newPlatformPermissions.includes(permission.code)}
                          onChange={() => toggleNewPlatformPermission(permission.code)}
                        />
                        <span>{permission.label}</span>
                      </label>
                    ))}
                  </div>
                  <button type="submit">Crear colaborador plataforma</button>
                </form>
              </article>
            ) : null}
          </section>
        </section>
      </section>
    </main>
  );
}
