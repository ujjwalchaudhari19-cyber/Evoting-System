# E-Voting System

A full-stack electronic voting system for a college mini project, built with Java 17, Spring Boot 3.x, MySQL, and React (Vite).

This is an educational prototype. Identity and biometric checks are mocked; it is not intended for real elections.

## Tech Stack

**Backend:**
- Java 17, Maven 3.8+
- Spring Boot 3.2.5 (Web, Security, Data JPA, Validation, Flyway)
- Spring Security + JWT (stateless), BCrypt password hashing (strength 12)
- MySQL 8+ with Flyway migrations
- OpenPDF for PDF export, plain Java for CSV
- JUnit 5, Spring Boot Test, Testcontainers (MySQL)

**Frontend:**
- React 18 with Vite
- React Router 6, Axios, Recharts, react-webcam

## Features Implemented

1. **Registration & Login** - Roles: `ROLE_VOTER`, `ROLE_ADMIN`. JWT access tokens. Admin approves voter registrations.
2. **RBAC** - `/api/v1/admin/**` requires `ROLE_ADMIN`. Unauthenticated/voter access returns 403 JSON.
3. **Mock Government ID Check** - Regex validation (`GOV\d{9}`) + lookup against preloaded `mock_gov_ids` table.
4. **Mock Face/Biometric Check** - React captures webcam snapshot, sends base64 to backend, marks `face_check_done=true`.
5. **Admin Dashboard** - Manage voters (approve/reject), create elections, add candidates, change election state.
6. **Election State Machine** - `DRAFT → LIVE → PAUSED ↔ LIVE → CLOSED`. Valid transitions enforced. Voting only in `LIVE`.
7. **Cast Vote** - Single `@Transactional` method with pessimistic locking. Double-vote prevention (409).
8. **SHA-256 Receipt** - `SHA-256(nonce || election_id || candidate_id)`. Nonce shown once. Public lookup at `/receipt` verifies ballot exists without revealing candidate.
9. **Live Results Dashboard** - Recharts bar/pie charts. Turnout live, tallies hidden until `CLOSED`.
10. **Export Results** - Admin only, `CLOSED` elections only. PDF (OpenPDF) and CSV.
11. **Append-only Audit Log** - Admin actions, state changes, vote events (no candidate info). DB-level `REVOKE UPDATE, DELETE`.

## Privacy Fixes (Mandatory)

- **Timing Correlation Prevention**: `voter_status.voted_at` truncated to DAY, `ballot_box.timestamp` truncated to HOUR.
- **Receipt Security**: Random 256-bit nonce (`SecureRandom`). Receipt = `SHA-256(nonce || election_id || candidate_id)`. Only hash stored in `ballot_box.encrypted_vote_hash`. Nonce shown to voter once.
- **Ballot Box Order**: UUID primary keys (random), not sequential IDs.

## Project Structure

```
├── backend/
│   ├── src/main/java/com/evoting/
│   │   ├── config/           # DataInitializer
│   │   ├── controller/       # Auth, Admin, Election, Vote, Results, Export, Audit
│   │   ├── dto/              # Request/Response DTOs
│   │   ├── entity/           # JPA Entities (User, Election, Candidate, etc.)
│   │   ├── exception/        # Custom exceptions (ApiException, DoubleVoteException, etc.)
│   │   ├── repository/       # Spring Data JPA Repositories
│   │   ├── security/         # JWT, SecurityConfig, CustomUserDetailsService
│   │   └── service/          # Business logic (Auth, Admin, Election, Vote, Export, Audit)
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── db/migration/V1__init_schema.sql
│   ├── src/test/             # Integration tests with Testcontainers
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── api/client.js     # Axios instance with JWT interceptor
│   │   ├── components/Layout.jsx
│   │   ├── context/AuthContext.jsx
│   │   └── pages/            # All page components
│   ├── index.html, package.json, vite.config.js
├── docker-compose.yml         # MySQL only
└── README.md
```

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- Node.js 18+ and npm
- MySQL 8+ or Docker & Docker Compose

### 1. Start MySQL
```bash
docker-compose up -d
```
MySQL runs on `localhost:3306` (db: `evoting`, user: `evoting_user`, pass: `evoting_pass`)

If MySQL is installed locally instead of Docker, create the database and application user
as an administrator before starting the backend:

```sql
CREATE DATABASE evoting;
CREATE USER 'evoting_user'@'localhost' IDENTIFIED BY 'evoting_pass';
GRANT ALL PRIVILEGES ON evoting.* TO 'evoting_user'@'localhost';
FLUSH PRIVILEGES;
```

Enable Flyway as shown below to create the tables and insert sample government IDs on a fresh database. Flyway is disabled by default in the application configuration.

### 2. Run Backend
```powershell
cd backend
$env:DB_PASSWORD="evoting_pass"
$env:JWT_SECRET="replace-with-a-random-32-byte-minimum-secret"
$env:ADMIN_PASSWORD="choose-a-local-admin-password"
$env:SPRING_FLYWAY_ENABLED="true"
mvn spring-boot:run
```
Backend runs on `http://localhost:8080/api/v1`

### 3. Run Frontend
```bash
cd frontend
npm install
npm run dev
```
Frontend runs on `http://localhost:5173` (proxies `/api` to backend)

### 4. Access Application
- **Voter**: Register at `/register`, complete face check, vote in live elections
- **Admin**: Login with the `ADMIN_EMAIL` / `ADMIN_PASSWORD` values, manage at `/admin`
- **Public Receipt Lookup**: Visit `/receipt` and enter a receipt hash

## API Endpoints

### Auth (Public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/register` | Register voter |
| POST | `/api/v1/auth/login` | Login (returns JWT) |
| POST | `/api/v1/auth/face-check` | Submit webcam snapshot (mock) |
| GET | `/api/v1/auth/me` | Get current user |

### Voter (Requires ROLE_VOTER, approved, face_check_done)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/elections` | List LIVE elections |
| GET | `/api/v1/elections/{id}` | Election details with candidates |
| POST | `/api/v1/votes` | Cast vote `{electionId, candidateId}` |
| GET | `/api/v1/votes/receipt?hash=` | Verify receipt (public) |

### Admin (Requires ROLE_ADMIN)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/admin/voters/pending` | List pending voters |
| GET | `/api/v1/admin/voters` | List all voters |
| POST | `/api/v1/admin/voters/{id}/approve` | Approve voter |
| DELETE | `/api/v1/admin/voters/{id}/reject` | Reject & delete voter |
| POST | `/api/v1/admin/elections` | Create election (DRAFT) |
| GET | `/api/v1/admin/elections` | List all elections |
| GET | `/api/v1/admin/elections/{id}` | Election details |
| PATCH | `/api/v1/admin/elections/{id}/state?state=` | Change state |
| POST | `/api/v1/admin/elections/{id}/candidates` | Add candidate (DRAFT only) |
| GET | `/api/v1/admin/elections/{id}/candidates` | List candidates |
| DELETE | `/api/v1/admin/elections/{id}/candidates/{cid}` | Delete candidate (DRAFT only) |
| GET | `/api/v1/admin/audit` | Audit log (paginated) |
| GET | `/api/v1/admin/export/{id}/pdf` | Export results PDF (CLOSED only) |
| GET | `/api/v1/admin/export/{id}/csv` | Export results CSV (CLOSED only) |

### Results (Public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/results/{id}` | Election results (tallies hidden if not CLOSED) |

## Database Schema

```sql
-- Key tables (Flyway migration in backend/src/main/resources/db/migration/V1__init_schema.sql)
users(id, name, email, password_hash, gov_id, role, approved, face_check_done, created_at)
mock_gov_ids(id, id_number)  -- Preloaded with 10 test IDs
elections(id, title, state, created_at)
candidates(id, election_id, name)
voter_status(id, user_id, election_id, has_voted, voted_at)  -- UNIQUE(user_id, election_id)
ballot_box(id, election_id, candidate_id, encrypted_vote_hash, timestamp)  -- NO user_id
audit_log(id, actor, action, ip, timestamp)  -- Append-only (REVOKE UPDATE, DELETE)
```

## Testing

### Run All Tests (requires Docker for MySQL Testcontainers)
```bash
cd backend
mvn test
```

### Test Categories
- **SecurityConfigTest** - RBAC: admin routes return 403 for voter/no token
- **VoteServiceTest** - Double vote (409), concurrent 50 requests (exactly 1 succeeds)
- **ReceiptLookupTest** - Valid receipt returns `exists=true` without candidate info; invalid returns `false`
- **ElectionStateMachineTest** - Valid/invalid state transitions

## Receipt Verification Flow

1. Voter casts vote → receives **receipt hash** (64-char SHA-256) and **nonce** (64-char hex, shown ONCE)
2. Anyone visits `/receipt` page, enters receipt hash
3. System returns: `{ exists: true, electionTitle: "..." }` — **no candidate info revealed**
4. Voter can also verify by providing nonce + election_id + candidate_id (not implemented in UI, but backend supports)

## Key Implementation Details

### Vote Flow (Single Transaction)
```java
@Transactional
public VoteResponse castVote(VoteRequest request, User voter, HttpServletRequest httpRequest) {
    // 1. Validate voter eligibility (approved, face_check_done, ROLE_VOTER)
    // 2. Validate election is LIVE, candidate belongs to election
    // 3. SELECT voter_status FOR UPDATE (PESSIMISTIC_WRITE)
    // 4. If has_voted -> throw DoubleVoteException (409)
    // 5. Set has_voted=true, voted_at=DAY (truncated)
    // 6. Generate nonce (SecureRandom, 256-bit)
    // 7. receiptHash = SHA-256(nonce || election_id || candidate_id)
    // 8. INSERT ballot_box (no user_id, UUID PK, timestamp=HOUR truncated)
    // 9. Audit log (no candidate info)
    // 10. Return receiptHash + nonce
}
```

### State Machine
```
DRAFT → LIVE
LIVE → PAUSED | CLOSED
PAUSED → LIVE | CLOSED
CLOSED → (no transitions)
```

## Admin Account
The initial admin email defaults to `admin@evoting.local` and can be changed with `ADMIN_EMAIL`. Set `ADMIN_PASSWORD` before the first startup. Changing it later does not update an existing admin account.

## Mock Government IDs (for testing)
Preloaded in migration:
```
GOV123456789, GOV987654321, GOV111222333, GOV444555666,
GOV777888999, GOV000111222, GOV333444555, GOV666777888,
GOV999000111, GOV222333444
```

## License
College mini project - educational use only.
