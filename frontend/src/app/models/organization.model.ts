export type OrganizationRole = 'ADMIN' | 'AGENT' | 'CUSTOMER';

export type DepartmentCategory = 'TECHNICAL' | 'OPERATIONS' | 'TRANSACTIONS' | 'OTHER';

export interface DepartmentRequest {
  name: string;
  description: string;
  departmentCategory: DepartmentCategory;
}

export interface OrganizationRequest {
  name: string;
  organizationIdentifier: string;
  description: string;
  contactEmail: string;
  contactPhone: string;
  websiteUrl: string;
  logoUrl: string;
  address: string;
  departments: DepartmentRequest[];
}

export interface OrganizationResponse {
  name: string;
  organizationIdentifier: string;
  description: string;
  contactEmail: string;
  contactPhone: string;
  websiteUrl: string;
  logoUrl: string;
  address: string;
  creatorEmail: string;
  admin: string;
  role: OrganizationRole;
}
