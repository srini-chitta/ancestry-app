## Security Review — Project 5613612e-727e-46d0-b09e-43fa09f4e812

### A01 Broken Access Control
**Status**: PASS

Findings: `SecurityFilter` (OncePerRequestFilter) intercepts every request and enforces `X-API-Key` validation before reaching any controller. The sole bypass is `/health`, which is appropriate. No wildcard CORS configuration is present in the generated code. No sensitive data exposed in URL path parameters.

### A03 Injection
**Status**: PASS

Findings: All database access uses Spring Data JPA repositories and named JPQL `@Query` with `@Param` bindings — no native SQL string concatenation present. `PersonRepository.searchByName` uses `LOWER(CONCAT(..., :name, ...))` — fully parameterized. No shell commands or AI prompt construction from user input.

### A07 Authentication Failures
**Status**: PASS

Findings: API key is validated on every protected request inside `SecurityFilter`. Failed attempts log the path only (`log.warn("Unauthorized request to {} ...", path)`) — the provided key value is never logged. Default key `dev-secret-key-change-in-production` in `application.yml` is overridden at runtime via `${API_KEY}` env var; however, the fallback value is a weak, guessable default.

### Critical Findings (must fix before deploy)
| OWASP | Issue | Required Fix |
|-------|-------|-------------|
| — | None | — |

### High Findings (fix within 1 sprint)
| OWASP | Issue | Recommendation |
|-------|-------|---------------|
| A07 | Weak fallback API key (`dev-secret-key-change-in-production`) ships in source | Remove the default value; require `API_KEY` env var to be explicitly set or fail startup |
| A01 | `ddl-auto: create-drop` in `application.yml` risks data loss if used in prod | Set to `validate` or `none` for production profile |

## Gate Decision
**PASS** — no critical findings.