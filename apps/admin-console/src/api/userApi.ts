// TODO: Generate the complete implementation for this source file.
const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL ?? "/api/v1";

export interface AdminUser {
  id: string;
  tenantId: string;
  email: string;
  displayName: string;
  roles: string[];
  status: "ACTIVE" | "DISABLED";
  createdAt: string;
}

export async function fetchUsers(
  tenantId?: string,
): Promise<AdminUser[]> {
  const query = tenantId
    ? `?tenantId=${encodeURIComponent(tenantId)}`
    : "";

  const response = await fetch(
    `${API_BASE_URL}/admin/users${query}`,
    {
      credentials: "include",
      headers: {
        Accept: "application/json",
      },
    },
  );

  if (!response.ok) {
    throw new Error(`Unable to load users: ${response.status}`);
  }

  return response.json();
}