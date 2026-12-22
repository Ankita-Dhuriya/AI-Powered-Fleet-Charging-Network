// TODO: Generate the complete implementation for this source file.
import { useEffect, useState } from "react";
import { fetchTenants, type Tenant } from "../api/tenantApi";
import { DataTable } from "../components/DataTable";

export default function Tenants() {
  const [tenants, setTenants] = useState<Tenant[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchTenants()
      .then(setTenants)
      .catch((cause) =>
        setError(
          cause instanceof Error
            ? cause.message
            : "Unable to load tenants.",
        ),
      );
  }, []);

  return (
    <section>
      <h2>Tenants</h2>

      {error && <p role="alert">{error}</p>}

      <DataTable
        rows={tenants}
        columns={[
          {
            key: "name",
            header: "Name",
            render: (tenant) => tenant.name,
          },
          {
            key: "status",
            header: "Status",
            render: (tenant) => tenant.status,
          },
          {
            key: "created",
            header: "Created",
            render: (tenant) =>
              new Date(tenant.createdAt).toLocaleDateString(),
          },
        ]}
      />
    </section>
  );
}