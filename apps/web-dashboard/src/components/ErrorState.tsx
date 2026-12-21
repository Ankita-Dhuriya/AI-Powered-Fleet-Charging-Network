import type { ReactNode } from "react";

interface ErrorStateProps {
  title?: string;
  message?: string;
  onRetry?: () => void;
  retryLabel?: string;
  children?: ReactNode;
}

export function ErrorState({
  title = "Unable to load data",
  message = "Something went wrong while loading this section.",
  onRetry,
  retryLabel = "Retry",
  children,
}: ErrorStateProps) {
  return (
    <section
      role="alert"
      aria-live="assertive"
      className="error-state"
    >
      <div className="error-state__content">
        <h2>{title}</h2>
        <p>{message}</p>

        {children}

        {onRetry && (
          <button
            type="button"
            className="error-state__retry"
            onClick={onRetry}
          >
            {retryLabel}
          </button>
        )}
      </div>
    </section>
  );
}