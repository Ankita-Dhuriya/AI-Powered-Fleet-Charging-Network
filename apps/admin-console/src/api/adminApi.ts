// TODO: Generate the complete implementation for this source file.

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL ?? "/api/v1";

async function request<T>(
  path: string,
  options: RequestInit = {},
): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    credentials: "include",
    headers: {
      Accept: "application/json",
      "Content-Type": "application/json",
      ...options.headers,
    },
  });

  if (!response.ok) {
    throw new Error(`Admin API request failed: ${response.status}`);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return response.json() as Promise<T>;
}

export interface AdminPolicy {
  id: string;
  name: string;
  enabled: boolean;
  version: number;
  updatedAt: string;
}

export const adminApi = {
  getPolicies: () => request<AdminPolicy[]>("/admin/policies"),

  updatePolicy: (
    id: string,
    payload: Partial<AdminPolicy>,
  ) =>
    request<AdminPolicy>(`/admin/policies/${id}`, {
      method: "PATCH",
      body: JSON.stringify(payload),
    }),
};