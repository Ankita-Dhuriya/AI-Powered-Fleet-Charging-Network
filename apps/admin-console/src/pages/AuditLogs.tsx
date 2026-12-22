// TODO: Generate the complete implementation for this source file.
import { useEffect, useState } from "react";
import { fetchAuditLogs, type AuditRecord } from "../api/auditApi";
import { AuditViewer } from "../components/AuditViewer";

export default function AuditLogs() {
  const [records, setRecords] = useState<AuditRecord[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchAuditLogs()
      .then(setRecords)
      .catch((cause) =>
        setError(
          cause instanceof Error
            ? cause.message
            : "Unable to load audit logs.",
        ),
      );
  }, []);

  return (
    <section>
      <h2>Audit Logs</h2>

      {error && <p role="alert">{error}</p>}

      <AuditViewer records={records} />
    </section>
  );
}