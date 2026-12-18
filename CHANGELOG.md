# TransactX change log

## Adaptation from FinCore Banking Platform

### Added
- Payload- and principal-bound idempotency validation.
- PostgreSQL transaction-scoped advisory lock for concurrent submissions.
- Explicit creation/replay result (201 Created vs 200 OK); conflicting key reuse
  returns HTTP 409 without disclosing the original payment.
- Admin-only stalled-payment review endpoint, with an indexed read-only query,
  bounded age/limit, oldest-first stable ordering, truncation indicator and
  Flyway V4 migration.
- Dependency-free regression check and additional Maven test cases.
- Operations review runbook.

### Updated
- Project name, POM artifact ID, Java package paths, Kafka topic prefix,
  Avro namespace, Keycloak realm, Compose/Kubernetes names and email branding.
- Payment-account history responses restricted to caller-initiated payments or
  administrators; corrected realm-role extraction.
- Schema Registry host port moved from 8081 to 8085 to avoid conflict with the
  account service; local container port bindings restricted to loopback.
- Aligned copied producer/consumer schemas and adjusted Docker build contexts,
  demo configuration and CI metadata.

### Validation scope
- Standalone domain regression: 14 checks passed using Java 21 compiler module.
- Archive, syntax/structure checks of JSON, Avro JSON, YAML, and POM XML.
- Full Maven compilation, Testcontainers integration tests, Docker deployment
  and actual payment-flow behavior are not verified in this environment
  (Java 25 tooling, Maven and Docker were unavailable).
