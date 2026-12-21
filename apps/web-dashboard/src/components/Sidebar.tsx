import { NavLink } from "react-router-dom";

interface NavigationItem {
  label: string;
  path: string;
}

const navigationItems: NavigationItem[] = [
  { label: "Dashboard", path: "/" },
  { label: "Fleet Overview", path: "/fleet" },
  { label: "Vehicles", path: "/vehicles" },
  { label: "Stations", path: "/stations" },
  { label: "Charging Sessions", path: "/charging-sessions" },
  { label: "Charging Schedules", path: "/charging-schedules" },
  { label: "Optimization", path: "/optimization" },
  { label: "Analytics", path: "/analytics" },
  { label: "Forecasts", path: "/forecasts" },
  { label: "Alerts", path: "/alerts" },
];

export function Sidebar() {
  return (
    <aside className="dashboard-sidebar">
      <div className="dashboard-sidebar__brand">
        <span className="dashboard-sidebar__logo">
          AF
        </span>
        <span>AI Fleet</span>
      </div>

      <nav
        className="dashboard-sidebar__navigation"
        aria-label="Primary navigation"
      >
        {navigationItems.map((item) => (
          <NavLink
            key={item.path}
            to={item.path}
            end={item.path === "/"}
            className={({ isActive }) =>
              [
                "dashboard-sidebar__link",
                isActive
                  ? "dashboard-sidebar__link--active"
                  : "",
              ]
                .filter(Boolean)
                .join(" ")
            }
          >
            {item.label}
          </NavLink>
        ))}
      </nav>
    </aside>
  );
}