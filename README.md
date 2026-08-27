# Placement Week Scheduler

> **Assessment (Assignment A)**

Real-time Placement Week Scheduling & Dynamic Re-planning Engine built with Java 17, Spring Boot, H2 Database, and a web-based Coordinator Dashboard.

---

## Overview

Automates placement week scheduling across 35+ companies, 800+ students, 4 days, and 20 interview rooms while handling live disruptions with a minimal-churn replanning strategy.

---

## Key Features

1. **Dataset Generator**: Produces realistic companies (Priority Tiers Day 1-4, CGPA cutoffs, panels, duration), students (roll numbers, branches, shortlists), and rooms.
2. **Feasible Constraint Scheduler**:
   - No student double-booking (at most 1 interview per student per slot).
   - No room capacity overflow.
   - No panel double-booking.
   - Priority tier scheduling (Day 1 recruiters scheduled first).
   - Explicit diagnostics for unscheduled candidates.
3. **Dynamic Re-planning Engine (Minimal Churn)**:
   - **Company Delay**: Shifts delayed company slots while keeping unaffected companies fixed.
   - **Panel Dropout**: Redistributes interviews to active panels before cancelling.
   - **Student Withdraw**: Cancels candidate interviews and frees slots.
   - **Room Unavailable**: Reassigns affected interviews to alternative rooms at the same time slot first.
   - **Diff Summary**: Outputs exact changes (`Moved`, `Cancelled`, `Unchanged`) for coordinator notifications.
4. **Coordinator Dashboard**: Real-time metrics (Schedule Completion %, Room Utilization %, Replan Churn Count), dynamic target entity dropdowns, and schedule monitoring.

---

## Tech Stack

- **Backend**: Java 17, Spring Boot 3.2.x, Spring Data JPA, H2 Database
- **Frontend**: HTML5, Vanilla JavaScript, CSS3
- **Build Tool**: Maven (`mvnw.cmd`)

---

## Quick Start

1. **Compile**:
   ```bash
   .\mvnw.cmd clean compile
   ```
2. **Run**:
   ```bash
   .\mvnw.cmd spring-boot:run
   ```
3. **Access Dashboard**: Open `http://localhost:8080` in your browser.

---

## REST API Reference

| Endpoint | Method | Description |
| :--- | :--- | :--- |
| `/api/generate` | `POST` | Generates dataset (`{"students": 50, "companies": 10, "rooms": 5}`). |
| `/api/schedule` | `POST` | Generates clash-free interview schedule. |
| `/api/interviews` | `GET` | Retrieves all scheduled/moved/cancelled interviews. |
| `/api/replan` | `POST` | Triggers disruption replan (`{"type": "delay\|panel_dropout\|student_withdraw\|room_unavailable", "entityId": 1}`). |
| `/api/entities` | `GET` | Returns companies, students, and rooms for UI dropdowns. |
| `/api/metrics` | `GET` | Returns completion rate, room utilization, and metrics. |

---

## Constraints & Trade-offs

- **Hard Constraints**: No student clash, no panel double-booking, no room capacity breach.
- **Soft Constraints**: Time slot preferences & room stickiness.
- **Goal**: Maximize schedule completion % while minimizing replan churn during disruptions.