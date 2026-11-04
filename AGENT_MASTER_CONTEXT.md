# 🤖 AGENT_MASTER_CONTEXT.md — Mandatory AI Agent Briefing
> **ATTENTION ANY AI AGENT / ASSISTANT:**  
> Read this entire document before answering questions, making changes, or writing code for Skillora. This document contains the exhaustive history, system architecture, verified fixes, team facts, database schema, and pending roadmap.

---

## 🧭 1. Mission & Philosophy
**Skillora** is an academic peer-to-peer skill barter and knowledge exchange platform built exclusively for students of **Dr. SPM IIIT Naya Raipur (DSPM IIIT-NR)**.
- **Core Philosophy**: 100% free peer learning. No money, no paid tutoring.
- **Barter Principle**: 1 hour taught = 1 reciprocal skill learned (or peer mentorship credit).
- **Institution**: Only `@iiitnr.edu.in` email holders can register and participate.

---

## 👥 2. The 5-Member Team (Immutable Facts)
All 5 members are in **B.Tech 1st Year (Batch 2026), Department of Data Science & Artificial Intelligence (DSAI)** at **IIIT Naya Raipur**:

| Teammate | Exact Official Roll | Department | Role & Technical Ownership | Hostel |
|---|---|---|---|---|
| **Apoorv (Lead)** | `261020416` | **DSAI** | System Integration, WebSockets & Network Architecture | Ramanujan |
| **Sufal Singh Thakur** | `261020489` | **DSAI** | Backend Architecture, Node.js Runtime & Express REST APIs | Bhabha |
| **Parth Sharma** | `261020470` | **DSAI** | Database Architecture, SQLite Persistence & Barter Matching | Ramanujan |
| **Ayanna Jain** | `261020450` | **DSAI** | Frontend UI/UX, CSS Design System, Liquid Glass & Theming | Shabri |
| **Chesta Kamle** | `261020460` | **DSAI** | Frontend Engineering, React 18 SPA Architecture & State Management | Shabri |

*Note: In previous development sprints, Sufal had a placeholder roll/CSE branch. This has been permanently corrected across `server.js`, `seed.js`, and `Footer.jsx` to **DSAI 1st Year** and roll **`261020489`**.*

---

## 🌐 3. Production Deployments & Networking
- **Live Frontend (Vercel)**: `https://logiclabs-skillora.vercel.app`
- **Live Backend API (Render)**: `https://skillora-backend-gtoy.onrender.com`
- **GitHub Repository**: `https://github.com/iam-apoorvsingh/Skillora` (`main` branch)
- **Edge Reverse Proxy Setup**: `client/vercel.json` intercepts all `/api/(.*)` requests and forwards them to `https://skillora-backend-gtoy.onrender.com/api/$1`. The client never makes direct cross-origin calls to Render, which prevents CORS issues and mixed-content SSL blocks.

---

## 🏛️ 4. Technical Architecture (Three-Tier Pattern)

### 4.1 Frontend Layer (`client/`)
- **Framework**: React 18 with Vite.
- **Routing**: `react-router-dom` v6 with protected routes (`ProtectedRoute.jsx`).
- **Styling**: Pure modern CSS with CSS variables (`globals.css`). Supports dual themes:
  - *Liquid Glass* (glassmorphism with frosted blur `backdrop-filter: blur(12px)`)
  - *Midnight Glow* (dark mode)
- **State & Communication**:
  - `AuthContext`: Stores user profile, JWT access token, and login state in localStorage.
  - `SocketContext`: Manages persistent WebSocket connection to backend and listens for `swap:updated`, `swap:created`.

### 4.2 Application Backend Layer (`server/`)
- **Runtime**: Node.js **20.18.0 LTS** (Strict constraint: do NOT upgrade to Node 22+ or 26).
- **Server Framework**: Express.js with `http.createServer(app)`.
- **Real-Time Engine**: `Socket.IO`. Upon authentication, each user automatically joins room `user:${userId}`. Real-time events push directly to target rooms.
- **Security Middleware**: `helmet`, `cors`, `verifyDomain` (`@iiitnr.edu.in`), `rateLimiter`, `errorHandler`.
- **Auto-Seeder on Boot**: `ensureTeamSeeds()` in `server/src/server.js` automatically verifies and populates all 5 teammates with their skills into SQLite every time the server boots up. This is vital because Render free-tier containers have ephemeral disks that reset upon deployment.

### 4.3 Database Persistence Layer (`database/`)
- **Engine**: SQLite 3 using `better-sqlite3`.
- **Mode**: Write-Ahead Logging (`PRAGMA journal_mode = WAL`) and `PRAGMA foreign_keys = ON`.
- **Files**:
  - `database/skillora.db` (Active SQLite database file)
  - `database/schema.sql` (Idempotent DDL definitions)
  - `database/seeds/seed.js` (Deterministic seed dataset for 27 students, 61 skills, demo swaps, ratings, and awards)

---

## 🧮 5. Key Mathematical Models & Algorithms

### 5.1 Barter Match Engine (`server/src/utils/matchEngine.js`)
Identifies direct reciprocal trades:
$$\text{Match}(A, B) \iff \text{Teaches}(A) \cap \text{Wants}(B) \neq \emptyset \quad \land \quad \text{Teaches}(B) \cap \text{Wants}(A) \neq \emptyset$$
Displays matching cards on `/discover` under the **"Barter Matches"** tab.

### 5.2 Bayesian Star Rating Formula (`server/src/utils/bayesianRating.js`)
Prevents a student with one 5-star review from outranking seasoned mentors on the Leaderboard:
$$S = \frac{v \cdot R + m \cdot C}{v + m}$$
- $v$ = Total reviews received by the student.
- $R$ = Arithmetic average of reviews for that student.
- $m$ = Minimum threshold weight ($m = 3$).
- $C$ = Campus prior average rating ($C = 4.0$).

### 5.3 Anti-Gaming Pair-Review Log (`pair_review_log`)
- Tracks reviews between each user pair $(A, B)$.
- Requires an accepted session with at least 20 minutes duration before review forms unlock.
- Blocks consecutive reviews between the same two students within 24 hours.

### 5.4 Time-Conflict Engine
Before approving status `SCHEDULED`:
$$\text{ScheduledStart}_1 < \text{ScheduledEnd}_2 \quad \land \quad \text{ScheduledStart}_2 < \text{ScheduledEnd}_1$$
If any overlap exists for either participant, the system returns HTTP 409 Conflict.

---

## 📍 6. Campus Specifics (DSPM IIIT Naya Raipur)
- **Hostels**: `Raman`, `Shabri`, `Bose`, `Bhabha`, `Ramanujan`, and `Day Scholar`.
- **Meetup Locations**:
  - Central Library
  - New Amphi Theatre
  - Canteen
  - SAC (Student Activity Centre)
  - Computer Centre / Labs
  - Raman Common Room
  - Shabri Common Room
  - Bose Common Room
  - Bhabha Common Room
  - Ramanujan Common Room
  - Online (Google Meet / Discord)

---

## ⚠️ 7. Critical Technical Gotchas (DO NOT BREAK THESE!)

1. **Node.js 20 LTS Requirement**:
   - `better-sqlite3` native C++ bindings fail to compile on Node 26 because V8 removed `GetPrototype`. Node runtime must stay locked to `20.x`.
2. **SQL String Quotation Rules**:
   - In SQLite, double quotes `"now"` represent column identifiers. Always use single quotes `'now'` or parameterized queries for string literals: `datetime('now')`.
3. **Template Literals in Prepared Statements**:
   - Never write `db.prepare('... datetime('now') ...')` because nested unescaped single quotes crash Node at startup. Always wrap SQL queries in backticks (`` `...` ``).
4. **Discover Page Search Behavior**:
   - `/discover` queries the `skills` table joined with `users`. If a user has created an account but has added 0 skills, they will not appear in `/discover`. They must add skills in `/profile`.
5. **Portable Batch Files (`%~dp0`)**:
   - `START_SKILLORA.bat`, `OPEN_WEBSITE.bat`, `PUSH_TO_GITHUB.bat`, and `SHARE_TO_FRIENDS.bat` must always use `%~dp0` (the script's current directory). Never hardcode drive letters like `E:\`.

---

## ✅ 8. What Has Been Done (Feature Status)

- [x] **Auth & Verification**: Student login & register with `@iiitnr.edu.in` validation, bcrypt hashing, JWT access + refresh tokens.
- [x] **Skill Marketplace (`/discover`)**: Browse all skills, filter by Category (Academic/Creative), Type (Teaching/Learning), Branch (CSE/DSAI/ECE/IT), and real-time Search.
- [x] **Reciprocal Barter Matcher**: Auto-detects 2-way swaps and mentorship opportunities.
- [x] **Swap Proposal Lifecycle**: Propose swap modal (auto-prefills skill name), status updates (Pending -> Accepted -> Scheduled -> Completed), with conflict detection.
- [x] **WebSocket Notifications**: Live instant notifications for incoming swap requests and status updates.
- [x] **Bayesian Leaderboard & Podium (`/leaderboard`)**: Top mentors podium, annual honors, and weighted star rankings.
- [x] **Student Profile (`/profile`)**: Manage teaching/learning skills, view received peer reviews, and inspect Bayesian score breakdowns.
- [x] **Cloud CI/CD & Deployments**: Automated Git deployments on Vercel (frontend) and Render (backend).
- [x] **Portable Batch Launchers**: One-click local development runners for Windows.

---

## 🚀 9. What Needs To Be Done / Future Roadmap

When continuing development with the user, prioritize these next-step enhancements:

### High Priority (Viva & Presentation Polish):
1. **Interactive Demo Prep / Test Runner**:
   - Provide quick commands to switch between test users (e.g. `apoorv26102@iiitnr.edu.in`, `sufal@iiitnr.edu.in`, `arjun.sharma@iiitnr.edu.in` with password `Password@123`) to demonstrate live barter proposals across two browser tabs.
2. **In-App Swap Chat (Live Messaging)**:
   - Currently, Socket.IO pushes swap lifecycle events (`swap:updated`). A dedicated real-time chat tab inside each active swap would allow students to discuss session details directly inside Skillora.
3. **Calendar Export (`.ics` / Google Calendar Link)**:
   - When a session transitions to `SCHEDULED`, generate an "Add to Google Calendar" button with the proposed time and meetup location / Meet link.

### Medium Priority (Feature Depth):
4. **Skill Tags & Autocomplete**:
   - Standardize skill names (e.g., "Data Structures", "DSA", "Algorithms") using an autocomplete tag picker to maximize barter match detection.
5. **Session Completion Verification**:
   - A dual-confirmation mechanism where *both* students click "Mark Completed" before unlocking the rating form.
6. **Email Notifications (Nodemailer)**:
   - Send institutional email reminders for upcoming scheduled sessions.

---

## 🛠️ 10. How to Run & Test on Any Machine

```bash
# 1. Install all dependencies
npm run install:all

# 2. Run both servers simultaneously
START_SKILLORA.bat

# Manual terminal commands:
# Terminal 1 (Backend on port 5000):
cd server && npm run dev

# Terminal 2 (Frontend on port 5173):
cd client && npm run dev
```

*Always push updates to `origin main` to trigger automatic production deploys on Vercel and Render.*
