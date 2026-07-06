# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.1.0] - 2026-07-06

### Added

- Initial release of the official Java SDK for the Invoance compliance API.
- `ComplianceEvent` reflects the real `GET /v1/events/:id` shape: `accessTier` may be null and an `expiresAt` field is included.
- Synchronous `InvoanceClient` (JDK `HttpClient` transport, Jackson JSON).
- Resources: `events`, `documents`, `attestations`, `traces`, and `audit`
  (with `events`, `orgs`, `streams`, `portalSessions`, `exports` sub-resources).
- Client-side helpers: SHA-256 hex validation, the `invoance.audit/1` canonical
  serializer, offline Ed25519 audit-event and attestation signature verification,
  and content-stable idempotency keys.
- Full exception hierarchy rooted at `InvoanceException` with status-to-type
  mapping, `Retry-After` parsing, and network/timeout classification.
