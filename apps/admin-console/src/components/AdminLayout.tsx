// TODO: Generate the complete implementation for this source file.
import { NavLink, Outlet } from "react-router-dom";

const links = [
  ["Tenants", "/tenants"],
  ["Users", "/users"],
  ["Roles", "/roles"],
  ["Policies", "/policies"],
  ["Grid Limits", "/grid-limits"],
  ["Pricing", "/pricing"],
  ["Audit Logs", "/audit-logs"],
] as const;

export function AdminLayout() {
  return (
    <div>
      <header>
        <h1>Fleet Charging Administration</h1>

        <nav aria-label="Administration">
          {links.map(([label, path]) => (
            <NavLink
              key={path}
              to={path}
              style={({ isActive }) => ({
                fontWeight: isActive ? 700 : 400,
                marginRight: 16,
              })}
            >
              {label}
            </NavLink>
          ))}
        </nav>
      </header>

      <main>
        <Outlet />
      </main>
    </div>
  );
}