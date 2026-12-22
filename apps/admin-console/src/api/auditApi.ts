// TODO: Generate the complete implementation for this source file.
const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL ?? "/api/v1";

export interface AuditRecord {
  id: string;
  tenantId: string;
  actorId: string;
  action: string;
  resourceType: string;
  resourceId: string;
  occurredAt: string;
  outcome: "SUCCESS" | "FAILURE";
  metadata?: Record<string, unknown>;
}

export async function fetchAuditLogs(
  params: {
    tenantId?: string;
    action?: string;
    limit?: number;
  } = {},
): Promise<AuditRecord[]> {
  const query = new URLSearchParams();

  if (params.tenantId) query.set("tenantId", params.tenantId);
  if (params.action) query.set("action", params.action);
  query.set("limit", String(Math.min(params.limit ?? 100, 500)));

  const response = await fetch(
    `${API_BASE_URL}/admin/audit-logs?${query}`,
    {
      credentials: "include",
      headers: {
        Accept: "application/json",
      },
    },
  );

  if (!response.ok) {
    throw new Error(`Unable to load audit logs: ${response.status}`);
  }

  return response.json();
}