// TODO: Generate the complete implementation for this source file.
import { useEffect, useState } from "react";
import { fetchUsers, type AdminUser } from "../api/userApi";
import { DataTable } from "../components/DataTable";

export default function Users() {
  const [users, setUsers] = useState<AdminUser[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchUsers()
      .then(setUsers)
      .catch((cause) =>
        setError(
          cause instanceof Error
            ? cause.message
            : "Unable to load users.",
        ),
      );
  }, []);

  return (
    <section>
      <h2>Users</h2>

      {error && <p role="alert">{error}</p>}

      <DataTable
        rows={users}
        columns={[
          {
            key: "email",
            header: "Email",
            render: (user) => user.email,
          },
          {
            key: "displayName",
            header: "Name",
            render: (user) => user.displayName,
          },
          {
            key: "roles",
            header: "Roles",
            render: (user) => user.roles.join(", "),
          },
          {
            key: "status",
            header: "Status",
            render: (user) => user.status,
          },
        ]}
      />
    </section>
  );
}