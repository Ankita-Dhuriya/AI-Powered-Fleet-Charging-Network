# AI Fleet Charging Network — Admin Console

The Admin Console is the privileged operational interface for platform administrators and tenant administrators.

## Responsibilities

- Tenant administration
- User administration
- Role and permission management
- Policy configuration
- Grid-limit management
- Pricing configuration
- Audit-log inspection

## Security

The application assumes authentication is provided by the platform gateway.

The browser must never receive:

- service credentials
- database credentials
- signing keys
- infrastructure secrets

Authorization remains server-side. UI-level permission checks are only a usability mechanism and are not a security boundary.

## Development

```bash
npm install
npm run dev