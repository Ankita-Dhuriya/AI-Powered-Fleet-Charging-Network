// TODO: Generate the complete implementation for this source file.
import type { AuditRecord } from "../api/auditApi";

interface AuditViewerProps {
  records: AuditRecord[];
}

export function AuditViewer({ records }: AuditViewerProps) {
  if (records.length === 0) {
    return <p>No audit events found.</p>;
  }

  return (
    <table>
      <thead>
        <tr>
          <th>Time</th>
          <th>Actor</th>
          <th>Action</th>
          <th>Resource</th>
          <th>Outcome</th>
        </tr>
      </thead>

      <tbody>
        {records.map((record) => (
          <tr key={record.id}>
            <td>{new Date(record.occurredAt).toLocaleString()}</td>
            <td>{record.actorId}</td>
            <td>{record.action}</td>
            <td>
              {record.resourceType}/{record.resourceId}
            </td>
            <td>{record.outcome}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}