## Auth: users and tokens

Owns identity for the Juno platform: accounts, passwords, and the JWTs the gateway checks. It has its own PostgreSQL database, separate from the core ledger, and publishes an event when a user registers.

**Implemented in:** 

- Java 21
- Spring Boot 4
- PostgreSQL + Flyway
- Redis
- Kafka
- JJWT (RS256)
- BCrypt

### Endpoints
All under `/api/v1/auth`, public at the gateway and rate-limited per client address.

| Method | Path        | Body                    | Result                                                                     |
|--------|-------------|-------------------------|----------------------------------------------------------------------------|
| POST   | `/register` | `{username, password}`  | `201` with `{id, username}`. Opens the user's wallet asynchronously.       |
| POST   | `/login`    | `{username, password}`  | `200` with `{accessToken, refreshToken}`. `401` for any bad credentials.   |
| POST   | `/refresh`  | `{refreshToken}`        | `200` with a new pair. The old refresh token stops working.                |
| POST   | `/logout`   | `{refreshToken}`        | `204`. Revokes that refresh token. Always succeeds.                        |

Responses use the same `ApiResponse` envelope as core. Username: 3-30 letters, digits or `_` (stored lowercase). Password: 8-72 characters (72 is BCrypt's limit).

### Tokens
| Token   | Lifetime | Notes                                                                                     |
|---------|----------|-------------------------------------------------------------------------------------------|
| Access  | 15 min   | `sub` = user id, `roles`, `token_type=ACCESS`. Sent as `Authorization: Bearer`.           |
| Refresh | 7 days   | `token_type=REFRESH` with a `jti`. Only valid while the `jti` is in Redis, and single-use. |

Tokens are signed with **RS256**. This service alone holds the private key (`JWT_PRIVATE_KEY`); the gateway verifies with the public key (`JWT_PUBLIC_KEY`) and cannot mint tokens. Generate the pair with `scripts/gen-jwt-keys.sh`.

### Registration flow
1. `register` saves the user in the auth database.
2. After the commit, Auth publishes `UserRegistered` (`userId`, `username`, `occurredAt`) to the `user.registered` topic.
3. Core consumes it and creates a `PERSONAL` / `PHP` wallet whose `owner_id` is the user id. A redelivered event is ignored.

### Known limits
- **Not an outbox.** If Kafka is down when a user registers, the event is logged and lost, and that user has no wallet.
- **Refresh reuse is not detected.** A replayed refresh token is rejected, but the live token family is not revoked.
- **No account lockout or email verification.** Only the gateway's per-address rate limit slows password guessing.
- No password change or reset yet.

### Dev users
With `SPRING_PROFILES_ACTIVE=dev`, migrations from `db/seed` also run, creating `alice` and `bob` (password `juno-dev-pass`) with the ids that own core's seeded wallets. Never enable that profile outside local development.
