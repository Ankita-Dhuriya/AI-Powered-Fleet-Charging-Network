// TODO: Generate the complete implementation for this source file.
import { useEffect, useState } from "react";

interface Role {
  id: string;
  name: string;
  permissions: string[];
}

export default function Roles() {
  const [roles, setRoles] = useState<Role[]>([]);

  useEffect(() => {
    fetch("/api/v1/admin/roles", {
      credentials: "include",
    })
      .then((response) => {
        if (!response.ok) {
          throw new Error("Unable to load roles.");
        }

        return response.json();
      })
      .then(setRoles)
      .catch(() => setRoles([]));
  }, []);

  return (
    <section>
      <h2>Roles</h2>

      <table>
        <thead>
          <tr>
            <th>Role</th>
            <th>Permissions</th>
          </tr>
        </thead>

        <tbody>
          {roles.map((role) => (
            <tr key={role.id}>
              <td>{role.name}</td>
              <td>{role.permissions.join(", ")}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}