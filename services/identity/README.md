# Readme

# Identity Service

The Identity Service owns authentication, users, roles, permissions, and
JWT issuance for the AI Fleet Charging Network.

## Responsibilities

- User authentication
- Password verification
- JWT issuance and validation support
- User lifecycle management
- Role management
- Permission management
- Tenant-aware identity records

## Security

Passwords are stored only as one-way password hashes.

JWT signing secrets are supplied through environment-backed configuration.
Production secrets must come from a secret-management system.

## Runtime

Default port:

```text
8081