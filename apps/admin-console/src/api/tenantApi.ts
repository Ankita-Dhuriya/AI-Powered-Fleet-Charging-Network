// TODO: Generate the complete implementation for this source file.
const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL ?? "/api/v1";

export interface Tenant {
  id: string;
  name: string;
  status: "ACTIVE" | "SUSPENDED" | "DISABLED";
  createdAt: string;
  updatedAt: string;
}

export async function fetchTenants(): Promise<Tenant[]> {
  const response = await fetch(`${API_BASE_URL}/admin/tenants`, {
    credentials: "include",
    headers: {
      Accept: "application/json",
    },
  });

  if (!response.ok) {
    throw new Error(`Unable to load tenants: ${response.status}`);
  }

  return response.json();
}