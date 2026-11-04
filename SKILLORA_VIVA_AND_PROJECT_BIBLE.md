# 🎓 Skillora — Complete Master Project & Viva Reference Guide
> **The A to Z Guide for DSPM IIIT Naya Raipur Academic Project Presentation & Viva**

---

## 📌 1. Project Identity & Team Overview

### 1.1 What is Skillora?
**Skillora** is a decentralized, peer-to-peer campus skill barter and collaborative learning platform developed specifically for students of **Dr. SPM IIIT Naya Raipur**. 
- **The Core Problem**: Traditional campus peer learning happens informally over fragmented WhatsApp/Telegram groups. Students who need help with specific academic concepts (DSA, ML, Web Dev) or creative skills (Guitar, Design, Video Editing) have no structured way to discover peers willing to teach, no accountability mechanism, and no scheduling conflict prevention.
- **The Skillora Solution**: A zero-cost reciprocal barter marketplace. If Student A teaches Student B for an hour, they arrange a mutual swap where Student B teaches Student A a skill they need, or mentors them—completely free of money.

### 1.2 The 5-Member Team (All B.Tech 1st Year · DSAI · Batch 2026)
| Team Member | Official Roll No | Department | Project Role & Technical Ownership | Hostel |
|---|---|---|---|---|
| **Apoorv (Lead)** | `261020416` | **DSAI** | **System Integration, WebSockets & Network Architecture** | Ramanujan |
| **Sufal Singh Thakur** | `261020489` | **DSAI** | **Backend Architecture, Node.js Runtime & Express REST APIs** | Bhabha |
| **Parth Sharma** | `261020470` | **DSAI** | **Database Architecture, SQLite Persistence, Security & Barter Algorithms** | Ramanujan |
| **Ayanna Jain** | `261020450` | **DSAI** | **Frontend UI/UX, CSS Design System, Liquid Glass & Theming** | Shabri |
| **Chesta Kamle** | `261020460` | **DSAI** | **Frontend Engineering, React 18 SPA Architecture & State Management** | Shabri |

---

## 🌐 2. Live Infrastructure & Deployment Architecture

```
                  ┌───────────────────────────────────────────────┐
                  │                 Client Browser                │
                  └───────────────────────┬───────────────────────┘
                                          │
                   HTTPS Request to /     │ HTTPS Request to /api/*
                                          ▼
                ┌───────────────────────────────────────────────────┐
                │             Vercel Edge Network (CDN)             │
                │        https://logiclabs-skillora.vercel.app       │
                │                                                   │
                │  - Serves React 18 + Vite SPA                     │
                │  - Rewrites /api/* to Render (vercel.json)        │
                └─────────────────────────┬─────────────────────────┘
                                          │ (Reverse Proxy)
                                          ▼
                ┌───────────────────────────────────────────────────┐
                │                Render Cloud Backend               │
                │      https://skillora-backend-gtoy.onrender.com   │
                │                                                   │
                │  - Node.js 20.18.0 LTS + Express.js API           │
                │  - Socket.IO Server (Real-Time Swap Events)       │
                │  - Auto-seeder (`ensureTeamSeeds()`) on Boot      │
                └─────────────────────────┬─────────────────────────┘
                                          │
                                          ▼
                ┌───────────────────────────────────────────────────┐
                │            SQLite Database (better-sqlite3)       │
                │                     skillora.db                   │
                │                                                   │
                │  - WAL Journal Mode (Concurrent reads)            │
                │  - Foreign Keys Enabled                           │
                │  - Atomic Transactions                            │
                └───────────────────────────────────────────────────┘
```

- **Live Frontend**: `https://logiclabs-skillora.vercel.app/`
- **Live Backend API**: `https://skillora-backend-gtoy.onrender.com`
- **GitHub Repository**: `https://github.com/iam-apoorvsingh/Skillora` (`main` branch)

---

## 🏛️ 3. Three-Tier Architectural Pattern

Skillora strictly follows the classic **Three-Tier Architecture**:

### Tier 1: Presentation Tier (`client/`)
- **Technology**: React 18, Vite build tool, React Router v6.
- **Design System**: Hand-crafted CSS design system (`Liquid Glass` glassmorphism and `Midnight Glow` dark modes) without bloated UI libraries. Uses standard CSS custom variables (`var(--space-*)`, `var(--color-*)`).
- **State Management**: React Context (`AuthContext`, `SocketContext`) + custom service layer (`services/services.js`).
- **Proxy Configuration**: `client/vercel.json` proxies all frontend `/api/(.*)` requests to the Render backend, completely eliminating Cross-Origin (CORS) and mixed-content issues.

### Tier 2: Application / Business Logic Tier (`server/`)
- **Technology**: Node.js 20.18.0 LTS + Express.js.
- **Real-Time Communication**: `Socket.IO` attached to Node `http.Server`. Every user joins a dedicated room `user:${userId}` on connection, enabling instant push notifications when swap requests are sent, accepted, or rescheduled.
- **Security & Middleware Stack**:
  1. `helmet`: Sets HTTP security headers (XSS, HSTS, Sniffing protection).
  2. `cors`: Restricts allowed origins.
  3. `rateLimiter`: Rate limits authentication attempts (`authLimiter`) and swap creation (`swapLimiter`) via `express-rate-limit`.
  4. `verifyDomain`: Strictly enforces institutional emails (`@iiitnr.edu.in`).
  5. `authenticate`: Verifies JSON Web Tokens (JWT) using `crypto`-safe HS256 secret.
  6. `errorHandler`: Centralized error middleware returning clean structured JSON responses.

### Tier 3: Data Persistence Tier (`database/`)
- **Technology**: SQLite 3 using `better-sqlite3`.
- **Why `better-sqlite3`?**: It executes synchronously without Promise overhead, making queries atomic, predictable, and simple to trace.
- **Optimizations**:
  - `PRAGMA journal_mode = WAL`: Write-Ahead Logging allows simultaneous read operations while a write is occurring.
  - `PRAGMA foreign_keys = ON`: Ensures strict relational referential integrity.
  - Schema definition in `database/schema.sql` is completely idempotent (`CREATE TABLE IF NOT EXISTS`).

---

## 🧮 4. Key Algorithms & Mathematical Formulas (Crucial for Viva)

### 4.1 The Barter Match Engine (`server/src/utils/matchEngine.js`)
The match engine computes perfect 2-way swaps:
$$\text{Match}(U_1, U_2) \iff \Big( \text{Teaches}(U_1) \cap \text{Wants}(U_2) \neq \emptyset \Big) \land \Big( \text{Teaches}(U_2) \cap \text{Wants}(U_1) \neq \emptyset \Big)$$

If User A teaches **Data Structures** and wants to learn **ROS**, and User B teaches **ROS** and wants **Data Structures**, the engine highlights a **🔄 Barter Match** badge on the Discover page.

### 4.2 The Bayesian Star Rating Formula (`server/src/utils/bayesianRating.js`)
To prevent the "1-Review Fallacy" (where a student with a single 5-star rating ranks higher than a mentor with forty 4.8-star reviews), Skillora uses **Bayesian Weighted Average Rating**:

$$S = \frac{v \cdot R + m \cdot C}{v + m}$$

Where:
- $S$ = Calculated Bayesian score (used for sorting the Leaderboard)
- $v$ = Number of reviews received by this specific user
- $R$ = Arithmetic average rating of this user
- $m$ = Minimum threshold of reviews needed for confidence weight (default: $m = 3$)
- $C$ = Prior mean / Global platform average rating (default: $C = 4.0$)

**Viva Takeaway**: When $v$ is small, the score shrinks toward the campus average ($C$). As $v$ grows, the user's actual rating ($R$) dominates.

### 4.3 Anti-Gaming Pair-Review Log (`pair_review_log`)
To stop two colluding students from repeatedly swapping and inflating each other's ratings:
- Every swap session between pair $(A, B)$ records a timestamp in `pair_review_log`.
- Only completed sessions lasting at least 20 minutes (`MIN_SESSION_DURATION_MINUTES`) unlock the rating form.
- Multiple reviews between the same two students within 24 hours are blocked.

### 4.4 Session Time-Conflict Algorithm
Before a session can be scheduled:
- The system queries `sessions` table for both participants.
- It verifies:
  $$\text{ScheduledStart}_1 < \text{ScheduledEnd}_2 \quad \text{AND} \quad \text{ScheduledStart}_2 < \text{ScheduledEnd}_1$$
- If an overlap exists for *either* student, the API rejects the request with HTTP 409 Conflict.

---

## 🗄️ 5. Database Schema & Tables Overview

1. **`users`**: Student identity, `@iiitnr.edu.in` email, bcrypt-hashed passwords, roll number, department (DSAI/CSE/ECE), academic year, hostel, bio, verification status.
2. **`skills`**: Individual skills with `skill_name`, `category` (Academic/Core or Creative/Campus Life), `proficiency` (Beginner, Intermediate, Advanced, Expert), and boolean flags `is_teaching` / `is_learning`.
3. **`swaps`**: Swap proposals tracking lifecycle:
   $$\text{PENDING} \longrightarrow \text{ACCEPTED} \longrightarrow \text{SCHEDULED} \longrightarrow \text{COMPLETED} \quad (\text{or DECLINED / CANCELLED})$$
4. **`sessions`**: The scheduled meetup details, start time, end time, meetup location, Google Meet link, `is_completed`, and `rating_unlocked`.
5. **`ratings`**: Peer feedback containing 1-5 stars, punctuality score, clarity score, helpfulness score, and written testimonial.
6. **`pair_review_log`**: Anti-fraud audit log preventing rating manipulation.
7. **`annual_awards`**: Campus honors (`Campus Fellow`, `Distinguished Mentor`, `Rising Tutor`) based on percentile rankings.

---

## 📍 6. Campus Locations & Hostels Configured

### Hostels Supported:
- **Raman**, **Shabri**, **Bose**, **Bhabha**, **Ramanujan**, and **Day Scholar**.

### Campus Meetup Spots Supported:
- **Central Library**
- **New Amphi Theatre**
- **Canteen**
- **SAC (Student Activity Centre)**
- **Computer Centre / Labs**
- **Raman Common Room**
- **Shabri Common Room**
- **Bose Common Room**
- **Bhabha Common Room**
- **Ramanujan Common Room**
- **Online (Google Meet / Discord)**

---

## 🛠️ 7. Crucial Real-World Challenges Solved (Great for Viva "Bugs Encountered")

1. **Node 26 Native C++ Build Failure on Render**:
   - *Problem*: Render initially defaulted to experimental Node `26.13.0`. `better-sqlite3` native C++ compilation crashed because V8 removed `v8::Object::GetPrototype` in Node 26.
   - *Solution*: Locked runtime to stable Node `20.18.0` LTS via `.node-version` and `package.json` `engines`.
2. **Render Startup Crash at `swap.routes.js:16:5`**:
   - *Problem*: In `swapController.js`, `db.prepare('UPDATE ... datetime('now')...')` had nested unescaped single quotes, causing a JavaScript `SyntaxError`. Express couldn't compile the router.
   - *Solution*: Wrapped the SQL query in template literals (backticks).
3. **SQLite Double-Quote vs Single-Quote Behavior**:
   - *Problem*: SQLite interpreted `datetime("now")` with double quotes as a column name lookup rather than a string literal.
   - *Solution*: Replaced double quotes with standard SQL string literals `datetime('now')`.
4. **Render Free-Tier Ephemeral Disk Persistence**:
   - *Problem*: Free instances on Render spin down and reset the local disk on restarts/redeployments.
   - *Solution*: Implemented `ensureTeamSeeds()` in `server.js` which automatically checks and re-seeds all 5 teammates, their DSAI department, roll numbers, and skills every time the server boots.

---

## 🎯 8. Top 10 Viva Questions & Winning Answers

### Q1: Why did you choose SQLite over MongoDB or PostgreSQL for an academic project?
**Answer**: SQLite with `better-sqlite3` runs synchronously in-process with zero network overhead and no background daemon requirement. It offers ACID compliance and Write-Ahead Logging (WAL) for high-performance concurrent reads. It makes the entire database self-contained in a single `skillora.db` file, which is easy to inspect, back up, and demonstrate live in an evaluation without external database server dependencies.

### Q2: What prevents students from creating fake accounts or spamming ratings?
**Answer**: Three layers:
1. **Institutional Domain Enforcement**: Only `@iiitnr.edu.in` emails are permitted.
2. **Anti-Collusion Audit (`pair_review_log`)**: Ratings cannot be submitted without an accepted, scheduled session that has run for at least 20 minutes, and consecutive reviews between the same pair within 24 hours are blocked.
3. **Bayesian Score Smoothing**: A student cannot shoot to the top of the leaderboard with 1 fake 5-star review because their score is weighted against the global campus mean ($C = 4.0$).

### Q3: How does your frontend communicate with the backend on Vercel and Render?
**Answer**: We configured Vercel Edge rewrites in `client/vercel.json`. The React app simply calls `/api/swaps` or `/api/auth`. Vercel's edge network securely reverse-proxies these requests to the Render backend at `https://skillora-backend-gtoy.onrender.com`. This completely eliminates CORS issues, hides backend internal ports, and enables single-origin cookies and tokens.

### Q4: How are real-time notifications handled when a swap is requested?
**Answer**: Using `Socket.IO`. When a student logs in, the React frontend connects to the WebSocket server and emits a `join` event with their `userId`. The backend places them in a dedicated room `user:${userId}`. When another student sends or updates a swap request, the backend emits an event directly to that room (`req.io.to('user:' + targetId).emit('swap:updated', ...)`), updating the UI instantly without needing to refresh.

### Q5: How do you prevent double-booking of students for peer sessions?
**Answer**: In `swapController.js`, before setting a swap status to `SCHEDULED`, our conflict checker queries existing sessions for *both* participants. If the proposed time window overlaps with any already confirmed session for either student, the API rejects the request with HTTP 409 Conflict.

---
*Created for the Skillora Team (Apoorv, Sufal, Parth, Ayanna, Chesta) · DSPM IIIT Naya Raipur*
