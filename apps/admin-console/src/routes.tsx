// TODO: Generate the complete implementation for this source file.
import { Navigate, RouteObject } from "react-router-dom";
import { AdminLayout } from "./components/AdminLayout";
import AuditLogs from "./pages/AuditLogs";
import GridLimits from "./pages/GridLimits";
import Policies from "./pages/Policies";
import Pricing from "./pages/Pricing";
import Roles from "./pages/Roles";
import Tenants from "./pages/Tenants";
import Users from "./pages/Users";

export const routes: RouteObject[] = [
  {
    path: "/",
    element: <AdminLayout />,
    children: [
      {
        index: true,
        element: <Navigate to="/tenants" replace />,
      },
      {
        path: "tenants",
        element: <Tenants />,
      },
      {
        path: "users",
        element: <Users />,
      },
      {
        path: "roles",
        element: <Roles />,
      },
      {
        path: "policies",
        element: <Policies />,
      },
      {
        path: "grid-limits",
        element: <GridLimits />,
      },
      {
        path: "pricing",
        element: <Pricing />,
      },
      {
        path: "audit-logs",
        element: <AuditLogs />,
      },
    ],
  },
];