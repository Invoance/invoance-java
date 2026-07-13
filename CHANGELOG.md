# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.2.0] - 2026-07-14

### Added

- `client.me()` — `GET /v1/me` API-key introspection, returning the raw decoded
  JSON (`organization`, `tenant`, `api_key` with `scopes`, `limits`) as a
  `Map<String, Object>`. Requires no scopes; throws the mapped
  `InvoanceException` subclass on failure.
- Audit org lifecycle methods on `client.audit().orgs()`:
  - `update(organizationId, UpdateAuditOrgParams)` — `PATCH /audit/orgs/:id` rename;
    `UpdateAuditOrgParams.builder().clearName()` sends `"name": null` to clear the name.
  - `archive(organizationId)` / `unarchive(organizationId)` — idempotent
    `POST /audit/orgs/:id/archive` and `/unarchive`; archived orgs freeze new
    activity (`409 org_archived`) while history stays verifiable.
  - `delete(organizationId)` — `DELETE /audit/orgs/:id`, allowed only when nothing
    signed would be destroyed (`409 org_not_deletable` otherwise).
  - `list(ListAuditOrgsParams)` overload with `includeArchived(true)` — archived
    orgs are excluded from listings by default; org objects now carry `archived_at`.
- `PATCH` support in the HTTP transport (`Http.patch` / `Http.patchMap`),
  mirroring `PUT`.

### Changed

- `validate()` now probes `GET /v1/me` instead of `GET /v1/events?limit=1`.
  `/v1/me` requires no scopes, so keys limited to e.g. `audit:*` now validate
  cleanly instead of tripping the old probe's scope 403. The
  `ValidationResult` contract is unchanged (401 ⇒ invalid; 403/429 ⇒ valid
  with a reason), but the 403 reason text now reflects the new endpoint's
  semantics: "blocked by an IP access rule" rather than the old
  events-probe-specific "lacks permission to list events".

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
