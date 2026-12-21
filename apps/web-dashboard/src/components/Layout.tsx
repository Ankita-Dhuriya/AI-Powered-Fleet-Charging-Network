import type { ReactNode } from "react";
import { Header } from "./Header";
import { Sidebar } from "./Sidebar";

interface LayoutProps {
  children: ReactNode;
  title?: string;
  subtitle?: string;
  tenantName?: string;
}

export function Layout({
  children,
  title,
  subtitle,
  tenantName,
}: LayoutProps) {
  return (
    <div className="dashboard-layout">
      <Sidebar />

      <div className="dashboard-layout__main">
        <Header
          title={title}
          subtitle={subtitle}
          tenantName={tenantName}
        />

        <main className="dashboard-layout__content">
          {children}
        </main>
      </div>
    </div>
  );
}