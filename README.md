# spring-security-reference

Spring Security 6 reference implementation: stateless JWT authentication, BCrypt password hashing, role-based access control with `@PreAuthorize`, and security filter chain configuration.

## Features

- **JWT auth** — HMAC-SHA256 signed tokens with configurable secret and TTL
- **BCrypt** — password hashing at registration; constant-time comparison at login
- **RBAC** — `@PreAuthorize("hasRole('ADMIN')")` method security
- **Stateless** — `SessionCreationPolicy.STATELESS`; no server-side session
- **`JwtAuthFilter`** — `OncePerRequestFilter` extracts bearer token, validates and populates `SecurityContext`

## Endpoints

| Method | Path | Auth |
|--------|------|------|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| GET | `/api/auth/me` | Authenticated |
| GET | `/api/auth/admin` | `ADMIN` role only |

## Tech Stack

- Java 21 / Spring Boot 3.3.5
- Spring Security 6
- JJWT 0.12.6
- H2 (in-memory for demo)
