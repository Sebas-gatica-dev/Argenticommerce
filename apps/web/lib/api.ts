import { API_URL } from "@/lib/config";
import type {
  AuthResponse,
  Collaborator,
  FeatureFlag,
  PermissionOption,
  Product,
  StoreLayout,
  TenantSubscription,
  TenantSummary,
  UserProfile,
} from "@/lib/types";

type FetchOptions = RequestInit & { token?: string };

async function apiFetch<T>(path: string, options?: FetchOptions): Promise<T> {
  const headers = new Headers(options?.headers);
  headers.set("Content-Type", "application/json");

  if (options?.token) {
    headers.set("Authorization", `Bearer ${options.token}`);
  }

  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers,
    cache: "no-store",
  });

  if (!response.ok) {
    const text = await response.text();
    throw new Error(text || `Request failed with status ${response.status}`);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return (await response.json()) as T;
}

export function login(email: string, password: string): Promise<AuthResponse> {
  return apiFetch<AuthResponse>("/api/auth/login", {
    method: "POST",
    body: JSON.stringify({ email, password }),
  });
}

export function registerSeller(payload: {
  tenantName: string;
  tenantSlug: string;
  ownerEmail: string;
  ownerPassword: string;
  ownerDisplayName: string;
}) {
  return apiFetch("/api/public/register-seller", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

export function me(token: string): Promise<UserProfile> {
  return apiFetch<UserProfile>("/api/auth/me", { token });
}

export function tenantProducts(token: string): Promise<Product[]> {
  return apiFetch<Product[]>("/api/tenant/products", { token });
}

export function createTenantProduct(
  token: string,
  payload: {
    name: string;
    description: string;
    basePrice: number;
    currentPrice: number;
    stock: number;
    category: string;
    tags: string[];
    imageUrls: string[];
    visible: boolean;
  }
): Promise<Product> {
  return apiFetch<Product>("/api/tenant/products", {
    method: "POST",
    token,
    body: JSON.stringify(payload),
  });
}

export function bulkAdjustPrice(token: string, payload: { percentage: number; category?: string; tag?: string }) {
  return apiFetch<{ updated: number }>("/api/tenant/products/bulk/price-adjust", {
    method: "POST",
    token,
    body: JSON.stringify(payload),
  });
}

export function tenantHomeLayout(token: string): Promise<StoreLayout> {
  return apiFetch<StoreLayout>("/api/tenant/layout/home", { token });
}

export function updateTenantHomeLayout(token: string, payload: { templateCode: string; layout: Record<string, unknown> }) {
  return apiFetch<StoreLayout>("/api/tenant/layout/home", {
    method: "PUT",
    token,
    body: JSON.stringify(payload),
  });
}

export function tenantFlags(token: string): Promise<FeatureFlag[]> {
  return apiFetch<FeatureFlag[]>("/api/tenant/feature-flags", { token });
}

export function upsertFlag(token: string, payload: { key: string; enabled: boolean }): Promise<FeatureFlag> {
  return apiFetch<FeatureFlag>("/api/tenant/feature-flags", {
    method: "PUT",
    token,
    body: JSON.stringify(payload),
  });
}

export function currentSubscription(token: string): Promise<TenantSubscription> {
  return apiFetch<TenantSubscription>("/api/tenant/subscription", { token });
}

export function platformTenants(token: string): Promise<TenantSummary[]> {
  return apiFetch<TenantSummary[]>("/api/platform/tenants", { token });
}

export function createPlatformCollaborator(
  token: string,
  payload: { email: string; password: string; displayName: string; permissions: string[] }
): Promise<UserProfile> {
  return apiFetch<UserProfile>("/api/platform/collaborators", {
    method: "POST",
    token,
    body: JSON.stringify(payload),
  });
}

export function updatePlatformCollaboratorPermissions(token: string, collaboratorId: string, permissions: string[]): Promise<UserProfile> {
  return apiFetch<UserProfile>(`/api/platform/collaborators/${collaboratorId}/permissions`, {
    method: "PUT",
    token,
    body: JSON.stringify({ permissions }),
  });
}

export function tenantCollaborators(token: string): Promise<Collaborator[]> {
  return apiFetch<Collaborator[]>("/api/tenant/collaborators", { token });
}

export function tenantCollaboratorPermissions(token: string): Promise<PermissionOption[]> {
  return apiFetch<PermissionOption[]>("/api/tenant/collaborators/permissions", { token });
}

export function createTenantCollaborator(
  token: string,
  payload: { email: string; password: string; displayName: string; permissions: string[] }
): Promise<Collaborator> {
  return apiFetch<Collaborator>("/api/tenant/collaborators", {
    method: "POST",
    token,
    body: JSON.stringify(payload),
  });
}

export function updateTenantCollaboratorPermissions(
  token: string,
  collaboratorId: string,
  permissions: string[]
): Promise<Collaborator> {
  return apiFetch<Collaborator>(`/api/tenant/collaborators/${collaboratorId}/permissions`, {
    method: "PUT",
    token,
    body: JSON.stringify({ permissions }),
  });
}

export function publicStoreLayout(tenantSlug: string): Promise<StoreLayout> {
  return apiFetch<StoreLayout>(`/api/public/t/${tenantSlug}/home`);
}

export function publicProducts(tenantSlug: string): Promise<Product[]> {
  return apiFetch<Product[]>(`/api/public/t/${tenantSlug}/products`);
}

export function createCheckout(
  tenantSlug: string,
  payload: {
    buyerEmail: string;
    items: { productId: string; quantity: number }[];
    successUrl: string;
    failureUrl: string;
    pendingUrl: string;
  }
): Promise<{ initPoint: string; externalReference: string }> {
  return apiFetch(`/api/public/t/${tenantSlug}/checkout`, {
    method: "POST",
    body: JSON.stringify(payload),
  });
}
