export type UserProfile = {
  id: string;
  email: string;
  displayName: string;
  scope: "PLATFORM" | "TENANT";
  tenantId: string | null;
  roles: string[];
  authorities: string[];
};

export type AuthResponse = {
  accessToken: string;
  expiresAtEpochSeconds: number;
  profile: UserProfile;
};

export type Product = {
  id: string;
  name: string;
  description?: string;
  basePrice: number;
  currentPrice: number;
  stock: number;
  visible: boolean;
  category: string;
  tags: string[];
  imageUrls: string[];
};

export type LayoutSection = {
  type: string;
  order: number;
  config: Record<string, unknown>;
};

export type StoreLayout = {
  tenantSlug: string;
  pageSlug: string;
  templateCode: "TEMPLATE_A" | "TEMPLATE_B" | "TEMPLATE_C";
  layout: {
    sections: LayoutSection[];
  };
};

export type FeatureFlag = {
  key: string;
  enabled: boolean;
};

export type TenantSummary = {
  id: string;
  slug: string;
  name: string;
  selectedTemplate: "TEMPLATE_A" | "TEMPLATE_B" | "TEMPLATE_C";
  subscriptionStatus: string;
  active: boolean;
};

export type Collaborator = {
  id: string;
  email: string;
  displayName: string;
  enabled: boolean;
  roles: string[];
  authorities: string[];
};

export type PermissionOption = {
  code: string;
  label: string;
};

export type TenantSubscription = {
  tenantId: string;
  planCode: string;
  status: string;
  currentPeriodEnd: string | null;
};
