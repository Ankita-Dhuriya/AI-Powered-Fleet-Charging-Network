interface HeaderProps {
  title?: string;
  subtitle?: string;
  tenantName?: string;
  onMenuClick?: () => void;
}

export function Header({
  title = "Fleet Charging Network",
  subtitle,
  tenantName,
  onMenuClick,
}: HeaderProps) {
  return (
    <header className="dashboard-header">
      <div className="dashboard-header__left">
        {onMenuClick && (
          <button
            type="button"
            className="dashboard-header__menu"
            aria-label="Open navigation"
            onClick={onMenuClick}
          >
            ☰
          </button>
        )}

        <div>
          <h1>{title}</h1>
          {subtitle && <p>{subtitle}</p>}
        </div>
      </div>

      <div className="dashboard-header__right">
        {tenantName && (
          <span className="dashboard-header__tenant">
            {tenantName}
          </span>
        )}

        <div
          className="dashboard-header__avatar"
          aria-label="Current user"
        >
          U
        </div>
      </div>
    </header>
  );
}