# Pull Request Template

# Pull Request

## Summary

<!-- Describe what this change does and why it is required. -->

## Change Type

- [ ] Feature
- [ ] Bug fix
- [ ] Refactoring
- [ ] Performance
- [ ] Security
- [ ] Infrastructure
- [ ] Documentation
- [ ] Database migration
- [ ] API/event contract change

## Related Requirement

<!-- Link the requirement, issue, ADR, or design document. -->

## Technical Changes

- 
- 
- 

## API / Event Contract Impact

- [ ] No contract change
- [ ] Backward-compatible contract change
- [ ] Breaking contract change

If applicable, describe compatibility considerations:

## Database Impact

- [ ] No database changes
- [ ] Backward-compatible migration
- [ ] Data backfill required
- [ ] Rollback migration required

## Reliability Impact

Describe changes to:

- Timeouts
- Retries
- Idempotency
- Concurrency
- Failure handling
- Backpressure

## Security Review

- [ ] Authentication/authorization unchanged
- [ ] Security-sensitive change reviewed
- [ ] Secrets are not committed
- [ ] Input validation added/verified
- [ ] Sensitive data handling reviewed

## Testing

- [ ] Unit tests
- [ ] Integration tests
- [ ] Contract tests
- [ ] E2E tests
- [ ] Performance tests
- [ ] Security tests

## Observability

- [ ] Logs
- [ ] Metrics
- [ ] Traces
- [ ] Alerts
- [ ] No observability change required

## Deployment / Rollback

Deployment considerations:

Rollback procedure:

## Checklist

- [ ] Code follows repository conventions
- [ ] Tests pass locally
- [ ] CI checks pass
- [ ] Documentation updated where required
- [ ] No unnecessary dependencies introduced
- [ ] No secrets or credentials committed
- [ ] Migration compatibility verified
- [ ] Backward compatibility verified