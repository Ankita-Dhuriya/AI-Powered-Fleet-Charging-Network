import { Navigate, Route, Routes } from "react-router-dom";

function Dashboard() {
  return (
    <main>
      <h1>Fleet Charging Network</h1>
      <p>Operations dashboard</p>
    </main>
  );
}

function NotFound() {
  return (
    <main>
      <h1>Page not found</h1>
      <p>The requested dashboard route does not exist.</p>
    </main>
  );
}

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<Dashboard />} />
      <Route path="*" element={<NotFound />} />
      <Route
        path="/dashboard"
        element={<Navigate to="/" replace />}
      />
    </Routes>
  );
}