# SOFTWARE DEVELOPMENT PLAN (PROJECT PLAN): WIKICOOK

**Course:** CS300 - CSC13002 - Introduction to Software Engineering
**Project Name:** WikiCook — Intelligent Culinary & Meal Planning Ecosystem
**Team:** Group 05
**Process Model:** Agile Scrum (5 Sprints, replacing the classic RUP lifecycle phases of the `rup_sdpln_sp.dot` template)
**Document Version:** 2.6-draft (20/12 SCRUM-115 follow-up)
**Date:** December 20, 2026 (main `fce8a54`, pre-RC)

> **PA5 control note (05/12/2026, SCRUM-115):** Section 6 supersedes the old Sprint 4/5 estimates, release dates, role names and demo assumptions elsewhere in this historical plan. Sections 1–5 retain the decisions and estimates recorded for PA2/PA3. Section 6 is a progress draft, not a final release sign-off.

> **Historical reference (09/12/2026):** [Section 7](#7-pa5-current-status-and-outstanding-acceptance--09122026-scrum-115) updated the 05–07/12 progress snapshot in Section 6 (approved and merged via PR #165 at `fd05e02`).

> **Current as of 20 December 2026.** [Section 10](#10-release-checks-on-20-december-2026) records the latest checks. Earlier sections preserve the evidence and decisions available on those dates.

> **Previous reference (14/12/2026):** [Section 8](#8-pa5-pre-rc-closeout-status--14122026-scrum-115) updates the 09/12 snapshot in Section 7 to `main @ 4ff7481` after all ten functional groups merged. Earlier sections remain historical; review by Trần Nguyễn Công Chung (`itzchugnn`) is pending for this v2.3-draft.

---

## DOCUMENT METADATA & RESPONSIBILITY MATRIX
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed & Approved by: Lê Quốc Hưng (LqHung06) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

> **PA3 revision note (`SCRUM-59` draft → `SCRUM-67` final):** the matrix below records the original PA2 authorship. Subsections revised in PA3 (Revision History, 1.2, 2.2, 2.3, 3.2, 4.1, 4.3, 4.4, 5.4 and Appendix B) carry their own attribution line directly under the header. All changes against `v1.4` are listed in section A of the root-level `Changes.md`.

| Section | Section Title | Performed by (Author) | Reviewed by | Edited by | Jira Task |
| :---: | :--- | :---: | :---: | :---: | :---: |
| **Section 1** | Introduction (Purpose, Scope, Definitions, References) | **Lê Quốc Hưng (LqHung06)** | **Nguyễn Thành Dự (ThanhDu14)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-28` |
| **Section 2** | Project Overview (Objectives, Assumptions, Deliverables) | **Lê Quốc Hưng (LqHung06)** | **Nguyễn Thành Dự (ThanhDu14)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-28` |
| **Section 3.1** | Organizational Structure, Roles & RACI Matrix | **Lê Quốc Hưng (LqHung06)** | **Nguyễn Thành Dự (ThanhDu14)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-28` |
| **Section 3.2** | Risk Management Matrix & Mitigation Strategies | **Nguyễn Thành Dự (ThanhDu14)** | **Trần Nguyễn Công Chung (itzchugnn)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-30` |
| **Section 4.1 – 4.3** | 5-Sprint Scrum Roadmap & Sprint 02 Task Schedule | **Mai Văn Hiển (MaiHien3507)** | **Lê Quốc Hưng (LqHung06)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-29` |
| **Section 4.4** | Software Build & Release Plan (v0.1 → v1.0 RC) | **Mai Văn Hiển (MaiHien3507)** | **Lê Quốc Hưng (LqHung06)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-45` |
| **Section 5** | Project Monitoring, Control & Definition of Done | **Lê Quốc Hưng (LqHung06)** | **Nguyễn Thành Dự (ThanhDu14)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-28` |
| **Appendices** | Jira Board Verification & Revision History | **Mai Văn Hiển & Trần Nguyễn Công Chung** | **Lê Quốc Hưng (LqHung06)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-29`, `SCRUM-42` |
| **Section 6** | PA5 operating plan and closeout draft — 05/12/2026, refreshed 07/12/2026 | **Lê Quốc Hưng (LqHung06)** | **Trần Nguyễn Công Chung (itzchugnn), pending** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-115` |
| **Section 7** | PA5 current status and outstanding acceptance — 09/12/2026 | **Lê Quốc Hưng (LqHung06), with Codex assistance** | **Trần Nguyễn Công Chung (itzchugnn) & Nguyễn Thành Dự (ThanhDu14), approved (#165)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-115` |
| **Section 8** | PA5 pre-RC closeout status — 14/12/2026 | **Lê Quốc Hưng (LqHung06), with Antigravity assistance** | **Trần Nguyễn Công Chung (itzchugnn), pending** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-115`, `SCRUM-92` |

### Revision History
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed & Approved by: Lê Quốc Hưng (LqHung06) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Date | Version | Description | Author |
| :---: | :---: | :--- | :--- |
| **14/10/2026** | `v0.1` | Initialized Project Plan structure based on RUP template adapted for Scrum. | Lê Quốc Hưng (`LqHung06`) |
| **15/10/2026** | `v0.5` | Authored Sections 1, 2, 3.1, and 5 (`SCRUM-28`) for PA2 initial draft. | Lê Quốc Hưng (`LqHung06`) |
| **16/10/2026** | `v0.8` | Integrated 5-Sprint Scrum roadmap, Sprint 2 schedule, and preliminary Sprints 3–5 (`SCRUM-29`). | Mai Văn Hiển (`MaiHien3507`) |
| **16/10/2026** | `v1.0` | Unified full baseline: merged Risk Matrix (`SCRUM-30`) and 5-stage Build Plan (`SCRUM-45`); eliminated section duplication and synchronized with Jira Board. | Lê Quốc Hưng (`LqHung06` — Chief Editor) |
| **19/10/2026** | `v1.1` | Section 4.4 (`SCRUM-45`): replaced LLM 5 s timeout and SQL fallback with spec 031 / Vision §7 metrics; added branch coverage, 5xx scope and LCP method. | Mai Văn Hiển (`MaiHien3507`) |
| **19/10/2026** | `v1.2` | Aligned ASM-02, RSK-02, and Sec 4.3.3 with Spec 031 and Constitution: removed obsolete deterministic/SQL fallback and fallback caching references; reaffirmed explicit AI error reporting with independent manual planning resilience. | Lê Quốc Hưng (`LqHung06`) |
| **22/10/2026** | `v1.3` | Final Sprint 02 Audit & Close: Synchronized Appendix A task audit statuses and Table 2.2 deliverables to 100% Verified (DONE) across all 18 tasks matching the live Jira Board and Sprint 02 Report. | Trần Nguyễn Công Chung & Lê Quốc Hưng |
| **24/10/2026** | `v1.4` | Sprint 02 close-out: corrected group number to Group 05, synchronized deliverable statuses, Sprint 2 Gantt chart and Appendix A with the final Jira board (18/18 Done), and translated Jira task titles into English. | Nguyễn Thành Dự (`ThanhDu14`) |
| **04/11/2026** | `v2.0-draft` | PA3 draft revision (`SCRUM-59`): Sprint 3 schedule moved to the real milestones (all work done by 05/11/2026, Moodle deadline 00:00 on 08/11/2026, buffer 06–07/11) replacing the old 13/11 estimate; `Build v0.5` scope, date and gate aligned with the repository; new Sprint 03 risks `RSK-S3-01` to `RSK-S3-03`; per-subsection attribution lines. No TA feedback was available, so changes follow a consistency audit (see `Changes.md`, section A). | Mai Văn Hiển (`MaiHien3507`) — review by Lê Quốc Hưng pending |
| **06/11/2026** | `v2.0` | PA3 final revision (`SCRUM-67`): cross-checked with Vision `v2.0` (`SCRUM-60`), the Use-Case Model (`SCRUM-49`: 10 features, 64 use cases) and the Sprint 03 Report; `Build v0.5` statements re-checked against `main` (Flyway `V001`–`V303` and `V401`–`V403`, in-process Mock LLM, CI steps, JaCoCo rule, health endpoint); Sprint 3 timeline task IDs aligned with the Jira due dates; TA feedback status recorded (none received, `SCRUM-47`). Finalised on 06/11, one day after the `SCRUM-67` due date of 05/11, inside the buffer (see `Changes.md`, section A). | Mai Văn Hiển (`MaiHien3507`); editor Nguyễn Đức Duy; reviewer Lê Quốc Hưng — approved 06/11/2026 |
| **05/12/2026** | `v2.1-draft` | Added the operative PA5 schedule, ten-group evidence matrix, RC plan and current risks in Section 6; retained prior history and marked final retrospective/acceptance pending. | Lê Quốc Hưng (`LqHung06`); reviewer Trần Nguyễn Công Chung pending |
| **09/12/2026** | `v2.2-draft` | Added Section 7 with main 4fc9622, live Jira/PR read-back, merged fixes, separate pending-review retests and current risks. Preserved Sections 1–6 and meeting history; no 11/12 Review/Retrospective outcome or final RC/ZIP approval. | Lê Quốc Hưng (`LqHung06`), with Codex assistance; approved & merged via PR #165 (`fd05e02`) |
| **14/12/2026** | `v2.3-draft` | Added Section 8 on `main @ 4ff7481`: actual Sprint 5 ceremony schedule (including 11/12 Standup 02 + Review/Retrospective), all 10 functional groups merged, post-09/12 PR inventory, RC/CI/package readiness, 5-sprint residual risk matrix and remaining acceptance gates. Preserved Sections 1–7 verbatim. | Lê Quốc Hưng (`LqHung06`), with Antigravity assistance; reviewer Trần Nguyễn Công Chung pending |
| **16/12/2026** | `v2.4-draft` | Updated Section 8 with the SCRUM-125 decision, T030 merge, countdown fix and remaining acceptance checks. | Lê Quốc Hưng (`LqHung06`) with Codex, Trần Nguyễn Công Chung review pending |
| **18/12/2026** | `v2.5-draft` | Updated the release plan and ten functional groups after management approval and reconciliation. | Lê Quốc Hưng with Codex, Chung review pending |
| **20/12/2026** | `v2.6-draft` | Recorded bug closures, build checks and remaining release decisions. | Codex for Lê Quốc Hưng, Chung review pending |

---

## 1. INTRODUCTION
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Lê Quốc Hưng (LqHung06)*

### 1.1. Purpose
The purpose of this Software Development Plan (Project Plan) is to establish the managerial, organizational, and technical framework required to plan, execute, monitor, and control the development of the **WikiCook** web application across the Fall 2026–2027 semester. Adapted from the Rational Unified Process (RUP) Software Development Plan for Small Projects (`rup_sdpln_sp.dot`) and tailored to the **Agile Scrum** methodology mandated by **CS300 - CSC13002**, this document serves as the central operational reference for the entire engineering team:

- **The Project Manager & Scrum Master** uses this plan to allocate tasks across five iterative Sprints, monitor velocity on Jira Software Cloud, enforce quality gates, and mitigate schedule or technical risks.
- **Project Team Members** use this plan to understand their individual responsibilities, inter-task dependencies, branching conventions, build targets, and the Definition of Done (DoD) required at each milestone.
- **Course Instructors and Teaching Assistants (TAs)** use this plan to evaluate the realism of the team's schedule, workload fairness, and alignment with the live Jira Scrum board.

### 1.2. Scope
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed & Approved by: Lê Quốc Hưng (LqHung06) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

This Project Plan governs all software engineering activities for the **WikiCook** project from initial conception (**Sprint 1 / PA1**) through final product release and live feature demonstration (**Sprint 5 / PA5**). It defines the project objectives, assumptions, constraints, deliverable baselines, five-member organizational structure, RACI accountability matrix, risk management protocols, five-Sprint Scrum schedule, incremental build plan, and quality assurance standards.

In accordance with the **PA2-2026** specification, traditional RUP lifecycle phases (*Inception, Elaboration, Construction, Transition*) are omitted in favor of an iterative **5-Sprint Scrum process**, where each 2-to-3-week Sprint directly corresponds to one Project Assignment (`PA1` through `PA5`). Detailed task assignments are locked in for **Sprint 2 / PA2** (Section 4.2) and, in this PA3 revision, for **Sprint 3 / PA3** (Section 4.3.4), while high-level backlog items and build milestones for **Sprints 4 and 5** remain estimates and are refined at their Sprint Planning meetings. No Teaching Assistant feedback on PA2 was received (`SCRUM-47`), so the PA3 revision follows an internal consistency audit (`Changes.md`, section A).

### 1.3. Definitions, Acronyms, and Abbreviations

| Acronym / Term | Full Form / Definition |
| :--- | :--- |
| **AI / LLM** | Artificial Intelligence / Large Language Model (used for menu generation and nutritional analysis). |
| **BCrypt** | Adaptive cryptographic hash function used for secure password storage (cost factor 12). |
| **CI/CD** | Continuous Integration and Continuous Delivery automated via GitHub Actions and Docker. |
| **DoD** | Definition of Done — the mandatory checklist of quality criteria a task must pass before closing. |
| **DTO** | Data Transfer Object — immutable Java record used to isolate JPA entities from API boundaries. |
| **JWT** | JSON Web Token — stateless cryptographic token used for user authentication and session management. |
| **MoSCoW** | Prioritization framework categorizing features into *Must-have, Should-have, Could-have, Won't-have*. |
| **NFR** | Non-Functional Requirement — quantifiable system quality attributes (latency, throughput, security). |
| **PA1 – PA5** | Project Assignments 1 through 5 in course CS300 (corresponding to Sprints 1 through 5). |
| **PO / PM / SM** | Product Owner / Project Manager / Scrum Master. |
| **PWA / SPA** | Progressive Web Application / Single-Page Application built with React 18+ and Vite. |
| **RACI** | Responsibility Assignment Matrix (*Responsible, Accountable, Consulted, Informed*). |
| **RAG** | Retrieval-Augmented Generation — grounding LLM outputs via `pgvector` semantic similarity search. |
| **RBAC** | Role-Based Access Control (`Guest`, `Standard User`, `Culinary Creator`, `Platform Administrator`). |
| **SDD** | Spec-Driven Development — engineering workflow powered by GitHub Spec Kit (`.specify/` and `src/`). |

### 1.4. References
1. **Course Guidelines:** *CS300 - CSC13002 Project Assignment 1 (PA1-2026.pdf)*, *Project Assignment 2 (PA2-2026.pdf)*, *Weekly Reports Guide (Weekly Reports.pdf)*, and *AI Usage Guidelines (AI Usage Guidelines.pdf)*.
2. **Project Proposal & Market Survey (PA1 Baseline):** `docs/requirements/project-proposal.md` and `docs/requirements/existing-app-survey.md`.
3. **Vision Document (PA2 Companion Spec):** `docs/requirements/vision-document.md` (adapted from `rup_vision_sp.docx`).
4. **Team Charter & Governance:** `docs/management/team-contract.md` and `docs/management/group-registration.md`.
5. **Engineering Constitution & Architecture:** `docs/analysis-and-design/architecture.md` and GitHub Spec Kit `constitution.md` (`v1.0.0`).

### 1.5. Document Overview
The remainder of this document is structured into four primary chapters:
- **Section 2 (Project Overview):** Articulates the project purpose, functional scope, core objectives, technical/schedule assumptions, operational constraints, and the master schedule of deliverables across all five Sprints.
- **Section 3 (Project Organization & Risk Management):** Details the five-member cross-functional Scrum organization, role descriptions, RACI responsibility matrix, and the consolidated Risk Management Matrix.
- **Section 4 (Project Plan — Scrum Schedule & Build Plan):** Presents the 5-Sprint Scrum roadmap, the granular 18-task schedule for Sprint 2 (`SCRUM-27` to `SCRUM-45`), preliminary backlogs for Sprints 3–5, and the 5-stage incremental build plan culminating in the PA5 full-feature demo.
- **Section 5 (Project Monitoring, Control & Supporting Process Plans):** Defines requirements control via Spec Kit, Scrum reporting cadences, Git configuration management, and the team's Definition of Done (DoD).
- **Appendices:** Provides the Sprint 2 Jira task cross-check audit and document revision history.

---

## 2. PROJECT OVERVIEW
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Lê Quốc Hưng (LqHung06)*

### 2.1. Project Purpose, Scope, and Objectives

#### 2.1.1. Project Purpose
Urban professionals, independent university students, and busy homemakers lose an average of 15 to 30 minutes daily to meal decision fatigue (*"What should I cook today?"*), while existing culinary platforms suffer from intrusive advertisements, static serving sizes, fragmented grocery planning, and touch-heavy interfaces unsuitable for wet or messy hands in the kitchen. **WikiCook** is engineered to solve these challenges by delivering an intelligent, community-driven culinary web ecosystem that unifies pantry-based recipe discovery, AI-automated weekly meal planning, smart grocery aggregation, and hands-free cooking guidance.

#### 2.1.2. Project Scope
The functional and technical scope of **WikiCook** encompasses a responsive Single-Page Web Application (**React 18+ / Vite / Tailwind CSS**) backed by a stateless RESTful server (**Java 21 / Spring Boot 3.x / Spring Security 6**), relational and vector persistence (**PostgreSQL 16 + `pgvector` + Flyway**), in-memory rate-limiting and caching (**Redis 7.x**), and cloud LLM integration (**Retrieval-Augmented Generation**). Across the five Sprints, the system implements **10 core functional modules**:

1. **User Authentication, RBAC & Dietary Profile Management:** Secure registration/login (Email + BCrypt/JWT and Google OAuth 2.0), account lockout protection, and persistent dietary/allergen preferences.
2. **Smart Recipe Discovery & Multi-Criteria Filtering:** Full-text and pantry-ingredient matching filtered by prep time, cuisine, cooking method, difficulty, and caloric ceiling.
3. **AI Weekly Meal Planner (RAG Smart Chef):** Personalized 7-day menu generation grounded in verified PostgreSQL/`pgvector` recipes with single-click dish swapping.
4. **Automated Smart Shopping List:** Dynamic ingredient scaling and consolidation across selected meals, categorized by supermarket aisles with interactive check-offs.
5. **Distraction-Free Hands-Free Cooking Mode & Concurrent Timers:** High-contrast, full-screen step-by-step kitchen view with voice/keyboard navigation, Screen Wake Lock, and parallel countdown timers.
6. **Structured Community Recipe Authoring:** Rich creation studio for home chefs to publish structured ingredients, dynamic serving ratios, and step-by-step media.
7. **Social Cooksnaps & Verified Reviews:** Photo proof uploads (*Cooksnaps*), star ratings, and community feedback threads tied to verified recipe attempts.
8. **Custom Recipe Collections (Digital Cookbooks):** Personalized bookmarking and folder organization for favorite and seasonal dishes.
9. **AI Nutrition & Allergen Safety Analyzer:** Automated per-serving calorie/macronutrient estimation (`kcal`, protein, carbs, fat) and real-time allergen warning badges.
10. **Admin Content Moderation & Taxonomy Governance:** Dedicated back-office dashboard for reviewing user submissions, managing ingredient taxonomies, and handling abuse reports.

#### 2.1.3. Core Project Objectives
- **Objective 1 — Spec-Driven Engineering Rigor:** Maintain 100% alignment between requirements specifications (`.specify/`, `specs/`, Vision Document) and implementation artifacts before writing production code.
- **Objective 2 — High-Performance & Quantifiable Quality:** Achieve page load times `< 2.0s`, P95 REST API latency `< 500ms`, AI RAG generation: 90% of drafts `≤ 30s` (hard limit 60s; on failure an error is shown and manual planning keeps working), and automated unit/integration test coverage $\ge 70\%$ across business logic.
- **Objective 3 — Predictable Agile Delivery:** Complete 100% of committed Jira Sprint Backlog items at least 24–48 hours prior to every course PA deadline with zero critical formatting or build regressions.
- **Objective 4 — End-to-End Production Readiness by Sprint 5:** Deliver a fully containerized (`Docker Compose`), feature-complete release (`Build v1.0 RC`) ready for live demonstration during **PA5**.

### 2.2. Assumptions and Constraints
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed & Approved by: Lê Quốc Hưng (LqHung06) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Category | ID | Description & Operational Impact |
| :--- | :---: | :--- |
| **Schedule Constraint** | **CON-01** | The project must be completed within a strict **14-week academic semester** divided into 5 Sprints (`PA1`–`PA5`). Final submission dates on Moodle are hard deadlines. |
| **Team & Resource Constraint** | **CON-02** | The engineering team is fixed at **5 undergraduate students** who simultaneously manage coursework and midterm/final examinations in other university subjects. |
| **Budget & Infrastructure Constraint** | **CON-03** | Zero commercial budget ($0 USD). All infrastructure, hosting, databases, and AI APIs must operate within free-tier student/educational quotas (GitHub Education, Jira Free, Gemini/OpenAI Free Tier, local Docker containers). |
| **Process & Tooling Constraint** | **CON-04** | Every task must be tracked on **Jira Software Cloud** with a single assignee and explicit due date; all documents must be authored in **English Markdown (`.md`)** with **Mermaid** diagrams, 3-tier section metadata, and exported `.pdf` counterparts. |
| **AI Compliance Constraint** | **CON-05** | All AI tool interactions must be transparently logged with exact timestamps, prompts, AI outputs, human revisions, and chat history screenshots in accordance with `AI Usage Guidelines.pdf`. |
| **Technical Assumption** | **ASM-01** | All 5 team members possess working local development environments capable of running **JDK 21**, **Node.js 20+**, and **Docker Desktop** (for PostgreSQL 16 + `pgvector` and Redis 7). |
| **External API Assumption** | **ASM-02** | External LLM and embedding APIs remain accessible during development and demo windows. If an AI service error or timeout occurs, the system displays a clear error message while allowing users to continue using the manual weekly meal planner independently without data loss (per Spec 030 / Spec 031). |
| **Stakeholder Assumption** | **ASM-03** | Course Instructors and Teaching Assistants act as primary external stakeholders and provide timely feedback on **PA2** deliverables to guide revisions in **PA3**. *Status (06/11/2026): not met for PA2 — no TA feedback was received (`SCRUM-47`, Sprint 03 Report Sec 3.2); the PA3 revision follows an internal consistency audit instead.* |

### 2.3. Project Deliverables
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed & Approved by: Lê Quốc Hưng (LqHung06) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

The table below catalogues all major engineering and management deliverables produced across the five Sprints (`PA1` through `PA5`), their repository paths, target delivery dates, and primary owners:

| Sprint / Milestone | Deliverable Name | Repository Location / Format | Target Delivery Date | Lead Owner (Assignee) | Status |
| :---: | :--- | :--- | :---: | :--- | :---: |
| **Sprint 1 (PA1)** | Group Registration & Roster | `docs/management/group-registration.md` (`.md` & `.pdf`) | Oct 09, 2026 | Lê Quốc Hưng (`LqHung06`) | **Completed** |
| **Sprint 1 (PA1)** | Project Proposal (10 Modules & AI Flow) | `docs/requirements/project-proposal.md` (`.md` & `.pdf`) | Oct 09, 2026 | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) | **Completed** |
| **Sprint 1 (PA1)** | Existing Application Survey | `docs/requirements/existing-app-survey.md` (`.md` & `.pdf`) | Oct 09, 2026 | Trần Nguyễn Công Chung & Nguyễn Thành Dự | **Completed** |
| **Sprint 1 (PA1)** | Team Contract & Governance Charter | `docs/management/team-contract.md` (`.md` & `.pdf`) | Oct 09, 2026 | Lê Quốc Hưng & Mai Văn Hiển | **Completed** |
| **Sprint 1 (PA1)** | Sprint 01 Report & AI Account Proofs | `docs/management/reports/sprint-01/sprint-01-report.md` | Oct 09, 2026 | Lê Quốc Hưng (`LqHung06`) | **Completed** |
| **Sprint 2 (PA2)** | **Project Plan v1.0 (Scrum & Build Plan)** | `docs/management/project-plan.md` (`.md` & `.pdf`) | **Oct 22, 2026** *(Moodle: Oct 24)* | Lê Quốc Hưng, Mai Văn Hiển, Nguyễn Thành Dự | **Completed** |
| **Sprint 2 (PA2)** | **Vision Document v1.0 (Features & NFRs)** | `docs/requirements/vision-document.md` (`.md` & `.pdf`) | **Oct 22, 2026** *(Moodle: Oct 24)* | Nguyễn Đức Duy & Mai Văn Hiển | **Completed** |
| **Sprint 2 (PA2)** | **Spec Kit Artifacts & Training Log** | `src/` & `docs/management/spec-kit-training-log.md` | **Oct 22, 2026** *(Moodle: Oct 24)* | Trần Nguyễn Công Chung (`itzchugnn`) | **Completed** |
| **Sprint 2 (PA2)** | **Sprint 02 Report & AI Usage Notes** | `docs/management/reports/sprint-02/sprint-02-report.md` | **Oct 22, 2026** *(Moodle: Oct 24)* | Lê Quốc Hưng & Trần Nguyễn Công Chung | **Completed** |
| **Sprint 3 (PA3)** | Revised Project Plan v2.0, Vision v2.0 & `Changes.md` | `docs/management/project-plan.md`, `docs/requirements/vision-document.md`, `Changes.md` (repository root) | **Nov 05, 2026** *(Moodle: Nov 08, 00:00)* | Mai Văn Hiển (Plan), Nguyễn Đức Duy (Vision), Lê Quốc Hưng (`Changes.md`) | In Progress |
| **Sprint 3 (PA3)** | Use-Case Model (10 features, 64 use cases), Use-Case Specifications & Prototype Screenshots | `docs/requirements/use-case-model.md`, `docs/requirements/use-case-specification.md`, `docs/analysis-and-design/ui-ux/screens/` | **Nov 05, 2026** *(Moodle: Nov 08, 00:00)* | Nguyễn Đức Duy (model), all members (specs), Trần Nguyễn Công Chung (screenshots) | In Progress |
| **Sprint 3 (PA3)** | Walking Skeleton & Feature 040 Vertical Slice (US1 + US2) (`Build v0.5`) | `src/backend/`, `src/frontend/`, `docker-compose.yml` | **Nov 05, 2026** *(Moodle: Nov 08, 00:00)* | Nguyễn Thành Dự (skeleton), Lê Quốc Hưng & Nguyễn Đức Duy (feature 040 slice) | In Progress |
| **Sprint 3 (PA3)** | Sprint 03 Report (Weekly Scrum Report) & AI Usage Report | `docs/management/reports/sprint-03/sprint-03-report.md`, `docs/ai_log/` | **Nov 05, 2026** *(Moodle: Nov 08, 00:00)* | Lê Quốc Hưng (Weekly Report), Trần Nguyễn Công Chung (AI Usage Report) | In Progress |
| **Sprint 4 (PA4)** | Software Architecture, DB Schema & Test Plan | `docs/analysis-and-design/architecture.md`, `docs/test/` | Dec 04, 2026 *(Est.)* | Mai Văn Hiển & Trần Nguyễn Công Chung | Planned |
| **Sprint 4 (PA4)** | Core Feature Implementation (`Build v0.8 Beta`) | `src/` (Auth, Recipe Search, AI Planner, Shopping List) | Dec 04, 2026 *(Est.)* | All 5 Full-Stack Engineers | Planned |
| **Sprint 5 (PA5)** | Final Integrated System (`Build v1.0 RC`) & Live Demo | `src/`, Full Test Suite ($\ge 70\%$ coverage), Demo Deck | Dec 25, 2026 *(Est.)* | All 5 Full-Stack Engineers | Planned |

---

## 3. PROJECT ORGANIZATION & RISK MANAGEMENT
*Performed by: Lê Quốc Hưng (LqHung06), Nguyễn Thành Dự (ThanhDu14) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

### 3.1. Organizational Structure, Roles & RACI Matrix

#### 3.1.1. Cross-Functional Scrum Team Structure
In alignment with our ratified `team-contract.md` and course requirements, **all 5 members of Group 05 operate as Full-Stack Software Engineers** who participate in requirements specification, system design, coding, testing, and peer review. To eliminate coordination bottlenecks and establish clear accountability across the Scrum lifecycle, each member holds a primary leadership role:

```mermaid
flowchart TD
    subgraph GOV["Agile Governance & Product Direction"]
        SM["<b>Lê Quốc Hưng (LqHung06)</b><br/><b>Project Manager & Scrum Master</b><br/>• Sprint Planning, Standups & Retrospectives<br/>• Jira Backlog Governance & Final Editorial Sign-off"]
        PO["<b>Nguyễn Đức Duy (DucDuyNguyen15-IT)</b><br/><b>Product Owner & Requirements Lead</b><br/>• Product Vision, Positioning & Personas<br/>• 10 Core Feature Specs & User Workflows"]
    end

    subgraph ENG["Architecture, Quality Assurance & DevOps Squad"]
        TL["<b>Mai Văn Hiển (MaiHien3507)</b><br/><b>AI Architect & Technical Lead</b><br/>• Layered Architecture & Quantifiable NFRs<br/>• 5-Sprint Technical Roadmap, Build Plan & RAG Engine"]
        QA["<b>Trần Nguyễn Công Chung (itzchugnn)</b><br/><b>QA Lead & Market Researcher 1</b><br/>• Spec Kit Artifacts Sync & Team Training Audit<br/>• AI Compliance Logging, Test Plan & Markdown QA"]
        DO["<b>Nguyễn Thành Dự (ThanhDu14)</b><br/><b>DevOps Lead & Market Researcher 2</b><br/>• Risk Management Matrix & Mitigation Tracking<br/>• Git Branch Integration, CI/CD & PDF/ZIP Release"]
    end

    SM <-->|"Backlog Prioritization & Scope Sync"| PO
    SM -->|"Task Tracking, Schedule Control & Reviews"| TL
    SM -->|"QA Coordination"| QA
    SM -->|"Release Engineering"| DO
    PO -->|"Functional Specs & Acceptance Criteria"| TL
    TL <-->|"Quality Gates & NFR Verification"| QA
    QA <-->|"Pre-Release Audit & Packaging"| DO
```

#### 3.1.2. Detailed Member Roles and Responsibilities

| Student ID | Full Name & GitHub | Primary Scrum Role | Core Responsibilities in Sprint 2 (PA2) & Subsequent Sprints |
| :---: | :--- | :--- | :--- |
| **24120184** | **Lê Quốc Hưng** (`@LqHung06`) | **Project Manager & Scrum Master** | • Facilitates all 4 Scrum ceremonies per Sprint (Planning, Standup 1, Standup 2, Review/Retrospective) and records formal meeting minutes.<br>• Configures and maintains the Jira Scrum Board (`SCRUM-27` to `SCRUM-45`), ensuring strict 1-person task ownership and schedule compliance.<br>• Authors Project Plan Sections 1, 2, 3.1, and 5 (`SCRUM-28`) and Sprint 02 Report (`SCRUM-27`, `SCRUM-39`, `SCRUM-40`).<br>• Serves as Chief Editor across all repository deliverables and leads final Moodle submission verification. |
| **24120294** | **Nguyễn Đức Duy** (`@DucDuyNguyen15-IT`) | **Product Owner & Requirements Lead** | • Owns the **Vision Document** (`docs/requirements/vision-document.md`), authoring Problem/Positioning Statements (`SCRUM-32`), Stakeholders/Personas & Competitive Analysis (`SCRUM-33`).<br>• Specifies the 10 core product features in rigorous 3–5 sentence analytical paragraphs (`SCRUM-34`) and models end-to-end user workflow diagrams in Mermaid (`SCRUM-35`).<br>• Leads Use Case modeling in Sprint 3 and frontend/backend feature implementation in Sprints 4–5. |
| **24120308** | **Mai Văn Hiển** (`@MaiHien3507`) | **AI Architect & Technical Lead** | • Defines quantifiable Non-Functional Requirements (performance, security, reliability, AI latency thresholds) in Section 7 of the Vision Document (`SCRUM-36`).<br>• Designs the 5-Sprint Scrum execution roadmap, Sprint 2 task alignment (`SCRUM-29`), and the 5-stage Software Build & Release Plan (`SCRUM-45`).<br>• Architects the Spring Boot 3.x + React 18 + PostgreSQL/`pgvector` RAG pipeline and leads core AI/backend development. |
| **24120272** | **Trần Nguyễn Công Chung** (`@itzchugnn`) | **QA Lead & Market Researcher 1** | • Synchronizes ratified GitHub Spec Kit artifacts (`constitution.md` and spec templates) into `WikiCook/src/` (`SCRUM-37`) and compiles the 5-member Spec Kit training evidence log (`SCRUM-38`).<br>• Compiles the mandatory **AI Usage Notes** appendix (`SCRUM-41`) in strict compliance with course academic integrity rules.<br>• Executes repository-wide Quality Assurance audits on Markdown formatting, 3-tier metadata headers, internal links, and Mermaid syntax (`SCRUM-42`). |
| **24120288** | **Nguyễn Thành Dự** (`@ThanhDu14`) | **DevOps Lead & Market Researcher 2** | • Formulates the Project Risk Management Matrix and mitigation protocols in Section 3.2 of the Project Plan (`SCRUM-30`).<br>• Governs GitHub Flow branch protection (`main`), reviews/merges member Pull Requests, and exports verified Git commit logs (`SCRUM-43`).<br>• Executes Markdown-to-PDF compilation, visual layout inspection, and `PA2-Group05.zip` release packaging (`SCRUM-44`), plus Docker/CI setup in Sprints 3–5. |

#### 3.1.3. RACI Responsibility Assignment Matrix
To prevent ambiguity and ensure multi-tier peer verification across every artifact, the team enforces the following **RACI Matrix** (* **R** = Responsible [Performs the work], **A** = Accountable [Final sign-off/Editor], **C** = Consulted [Peer Reviewer], **I** = Informed *):

| Workstream / Deliverable Artifact | Lê Quốc Hưng (`PM / SM`) | Nguyễn Đức Duy (`PO Lead`) | Mai Văn Hiển (`Tech Lead`) | Trần Nguyễn Công Chung (`QA Lead`) | Nguyễn Thành Dự (`DevOps Lead`) |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **1. Sprint Planning, Jira Board & Ceremonies (`SCRUM-27`, `39`, `40`)** | **R / A** | **C** | **I** | **C** | **I** |
| **2. Project Plan: Overview, Org & Control (`SCRUM-28`)** | **R / A** | **I** | **I** | **I** | **C** |
| **3. Project Plan: Risk Management Matrix (`SCRUM-30`)** | **A** | **I** | **I** | **C** | **R** |
| **4. Project Plan: 5-Sprint Schedule & Build Plan (`SCRUM-29`, `45`)** | **A / C** | **I** | **R** | **I** | **I** |
| **5. Vision Doc: Positioning, Users & Competition (`SCRUM-32`, `33`)** | **A / C** | **R** | **I** | **C** | **I** |
| **6. Vision Doc: 10 Core Features & Workflows (`SCRUM-34`, `35`)** | **A** | **R** | **C** | **I** | **I** |
| **7. Vision Doc: Quantifiable NFRs (`SCRUM-36`)** | **A** | **I** | **R** | **I** | **C** |
| **8. Spec Kit `/src` Sync & 5-Member Training Log (`SCRUM-37`, `38`)** | **A / C** | **C** | **C** | **R** | **C** |
| **9. AI Usage Declaration & Repository QA Audit (`SCRUM-41`, `42`)** | **A / C** | **I** | **C** | **R** | **I** |
| **10. Git PR Merge, Commit Log, PDF Export & ZIP (`SCRUM-43`, `44`)** | **A / C** | **I** | **I** | **C** | **R** |

---

### 3.2. Risk Management Matrix & Mitigation Strategies
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed & Approved by: Lê Quốc Hưng (LqHung06) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

To ensure predictable project execution across the 14-week semester, the team identifies, analyzes, and formulates mitigation protocols for **project-wide risks** (`RSK-01` to `RSK-05`), **Sprint 2 operational risks** (`RSK-S2-01` to `RSK-S2-04`, closed with Sprint 2), and **active Sprint 3 operational risks** (`RSK-S3-01` to `RSK-S3-03`).

#### 3.2.1. Project-Wide Risk Matrix (`SCRUM-30`)

| Risk ID | Category | Risk Description | Likelihood | Impact | Severity | Early Warning Trigger | Mitigation & Contingency Strategy | Owner |
| :---: | :---: | :--- | :---: | :---: | :---: | :--- | :--- | :---: |
| **RSK-01** | **Operational / Team** | **Team Member Unavailability:** Members become unavailable due to university midterms/finals, illness, or overlapping course deadlines. | **Medium** | **High** | **High** | Member misses Standup or fails to update Jira task within 24h of due date. | **Pair-Engineering & Transparent Backlog:** Every task is granularly defined on Jira with explicit acceptance criteria. Designated peer reviewers (`C` in RACI) cross-audit work daily and can immediately step in to take over the branch. The team schedules a mandatory 48-hour buffer before all Moodle deadlines. | **Lê Quốc Hưng** |
| **RSK-02** | **Technical / AI** | **External AI API Rate-Limits & Latency Spikes:** Google Gemini or OpenAI free-tier APIs exceed rate quotas (RPM/TPM) or experience latency $> 30s$, causing RAG timeouts during development and live demo. | **Medium** | **High** | **High** | LLM API returns HTTP `429 Too Many Requests` or response time exceeds 25s in tests. | **Graceful AI Error Handling & Independent Manual Planner:** If the AI service fails or times out, the system displays a clear, informative error toast without crashing; manual weekly meal planning (Spec 030) remains 100% functional and independent (per Spec 031). A local mock LLM (`LLM_MODE=mock/offline`) is integrated for testing and demo resilience. | **Mai Văn Hiển** |
| **RSK-03** | **Scope / Schedule** | **Scope Creep & Feature Over-Expansion:** Ambition to build advanced features (voice synthesis, live video streaming, IoT smart pantry sensors) threatens completion of core functional modules before Sprint 5. | **Medium** | **High** | **High** | Development backlog velocity falls below 80% of committed Story Points during Sprint 3/4. | **Strict MoSCoW Prioritization:** Strictly freeze requirements under Spec Kit governance. Classify all 10 features into *Must-have* (Auth, Recipe Discovery, Meal Planner, Shopping List, Cooking Mode) and *Should/Could-have*. Only Must-have modules are required for the PA5 MVP demo. | **Nguyễn Đức Duy** |
| **RSK-04** | **Compliance / Academic** | **AI Usage Declaration Incompleteness:** A team member fails to log prompts, outputs, or screenshots of AI interactions, violating `AI Usage Guidelines.pdf` and risking a zero grade. | **Low** | **Critical** | **High** | Pull Request submitted without corresponding prompt logs or screenshots in `docs/assets/jira/ai_prompts/`. | **Pre-Commit Enforcement & QA Gate:** Enforce AI logging as a mandatory Definition of Done criterion. QA Lead (`itzchugnn`) audits all member submissions daily and compiles the consolidated Appendix before any sprint code is tagged. | **Trần Nguyễn Công Chung** |
| **RSK-05** | **Release / DevOps** | **Formatting Defects in Markdown-to-PDF Export:** Mermaid diagrams crop, tables overflow margins, or styling breaks during automated PDF generation prior to Moodle submission. | **Medium** | **Medium** | **Medium** | PDF build script generates visual warnings or clipped diagram blocks. | **Early Compilation & Visual Inspection:** DevOps Lead executes dry-run PDF conversions at least 48 hours before submission (`SCRUM-44`). All Mermaid blocks are validated for standard syntax and tested across Chrome Puppeteer and Pandoc PDF engines. | **Nguyễn Thành Dự** |

#### 3.2.2. Sprint 02 Specific Operational Risks

| ID | Operational Risk | Likelihood | Impact | Practical Mitigation Protocol |
| :---: | :--- | :---: | :---: | :--- |
| **RSK-S2-01** | **Editorial Review Bottleneck:** Chief Editor Lê Quốc Hưng reviews 7 tasks while authoring 4 tasks. | High | Medium | Distribute first-tier technical reviews to designated peer reviewers on Oct 19; Hưng performs only final integration sign-off. |
| **RSK-S2-02** | **Merge Conflicts on Core Markdown Files:** Multiple members simultaneously edit `project-plan.md` or `vision-document.md`. | Medium | Medium | Strict section-level modularity. Members edit only their designated sections on isolated branches; DevOps Lead orchestrates sequential merges into `main` via PRs (`SCRUM-43`). |
| **RSK-S2-03** | **Spec Kit Artifact Misplacement:** Placing Spec Kit files outside the required directory structure. | Low | High | QA Lead confirms `constitution.md` and spec templates reside directly inside `WikiCook/src/` per `PA2-2026.pdf` Sec C (`SCRUM-37`). |
| **RSK-S2-04** | **Missing 3–5 Sentence Paragraph Rule on Features:** Features formatted as simple bullet lists rather than complete analytical paragraphs. | Medium | High | Product Owner Nguyễn Đức Duy enforces the *What / Why / Who* 3–5 sentence paragraph structure in Section 5 of the Vision Document (`SCRUM-34`). |

#### 3.2.3. Sprint 03 Specific Operational Risks (28/10 – 05/11/2026)

| ID | Operational Risk | Likelihood | Impact | Practical Mitigation Protocol |
| :---: | :--- | :---: | :---: | :--- |
| **RSK-S3-01** | **No Code Skeleton at Sprint Start:** `src/` held only the constitution, templates and specs when Sprint 3 began, yet Part E (feature 040, US1 + US2) must be implemented test-first in the same 8-day window. Without a runnable backend/frontend, the slice cannot be built or demonstrated. *(Occurred at kickoff. Re-verified at `SCRUM-67` on 06/11/2026: the `SCRUM-48` and `SCRUM-66` skeleton commits are dated 29/10/2026, and `main` holds the Compose stack (`db`, `app`, `web`, plus the `migrate` tool job), the Maven modules `wikicook-db`, `wikicook-ai` and `wikicook-app`, the React 18 frontend and the `backend` / `frontend` CI workflows. Closed for Sprint 3.)* | High | High | Skeleton tasks `SCRUM-48` (backend: Spring Boot, PostgreSQL, Flyway) and `SCRUM-66` (frontend + Docker Compose), owned by Nguyễn Thành Dự, are front-loaded to 30/10. No Part E code starts before the 28/10 Sprint Planning (Constitution gate). The stack must run locally by Standup 1 (30/10, 22:00); until then the feature owners only write failing tests and specs against the port interfaces. Part E code freeze is 03/11 so that 04–05/11 are left for review, video and packaging. |
| **RSK-S3-02** | **Dependency on Seed Data for Part E:** Feature 040 import works through abstract ports (`RecipeDetailPort`, `MealPlanHandoffPort`) fed by seed data, because the real recipe editor (060) and meal planner (030) do not exist yet. Incomplete or inconsistent seed lookups (units, ingredients, recipes) would break aggregation, unit conversion (g↔kg, ml↔l) and provenance in the demo, and the demo could be mistaken for a real cross-feature integration. | Medium | High | Seed lookups are versioned as Flyway migrations (`V402`, `V403`) and exposed by `SeedRecipeDetailAdapter`; an integration test (`F2_SeededLookupsIT`) guards them. The seed recipes must contain overlapping ingredients and convertible units so merge and conversion are actually exercised. The report and the demo video must state explicitly that import uses seed data through ports, not the real 060/030 code; the real adapters are replaced in Sprint 4. |
| **RSK-S3-03** | **Evening-Only Working Hours (from 22:00):** Most members work on the project late in the evening, with ceremonies at 22:00. Review latency, merge-queue delays and missed hand-offs become likely when the team is close to the deadline. | High | Medium | Daily checkpoint is fixed at 22:00 and every task has a single assignee and a written due date. Every PR needs at least one approval, and in the last 48 hours before the deadline urgent/blocking messages and PR reviews are answered within 4 hours (08:00–23:00). Large merges are not started after 23:00. The internal completion milestone is 05/11, so 06–07/11 act only as a blocker-fix buffer (submission no later than 23:00 on 07/11). |

---

## 4. PROJECT PLAN (SCRUM SCHEDULE & BUILD PLAN)
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Lê Quốc Hưng (LqHung06) | Edited by: Lê Quốc Hưng (LqHung06)*

As mandated by **PA2-2026**, WikiCook does **not** follow the traditional RUP lifecycle phases (*Inception, Elaboration, Construction, Transition*). Instead, the project is executed through **5 iterative Scrum Sprints**, each lasting 2–3 weeks and directly mapped to one course Project Assignment (`PA1` through `PA5`).

### 4.1. Five-Sprint Scrum Roadmap (PA1 – PA5)
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed & Approved by: Lê Quốc Hưng (LqHung06) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

#### 4.1.1. Scrum Governance Framework

| Scrum Element | Implementation in WikiCook |
| :--- | :--- |
| **Product Owner** | **Nguyễn Đức Duy** — owns the Product Backlog, prioritizes user stories, and signs off on functional specifications. |
| **Scrum Master / PM** | **Lê Quốc Hưng** — facilitates Scrum events, unblocks team members, enforces Jira tracking, and acts as Chief Editor. |
| **Development Squad** | **Mai Văn Hiển** (Tech Lead), **Trần Nguyễn Công Chung** (QA Lead), **Nguyễn Thành Dự** (DevOps Lead), plus PO and SM as full-stack engineers. |
| **Sprint Planning** | Held on Day 1 of each Sprint; commits to Sprint Goal and generates granular Jira backlog with single-assignee ownership. |
| **Daily / Weekly Scrum** | Held twice per Sprint on Google Meet; members report: (1) What was done? (2) What is next? (3) Any impediments? |
| **Sprint Review & Retro** | Held on the penultimate day of each Sprint; inspects increment, captures 100% Jira Done evidence, and defines actionable lessons. |
| **Scrum Artifacts** | Product Backlog, Sprint Backlog (Jira project `SCRUM`), Sprint Increment (PR merged to `main`), Sprint Report (`docs/management/reports/`). |
| **Engineering Tooling** | Jira Software Cloud, GitHub (`feature/*` → PR → `main`), Google Meet, GitHub Spec Kit (`.specify/` and `src/`). |

#### 4.1.2. Five-Sprint Lifecycle Roadmap

| Sprint Cycle | Duration | Academic Mapping | Core Sprint Goal & Milestone Deliverables |
| :---: | :---: | :---: | :--- |
| **Sprint 1** | 28/09/2026 – 09/10/2026 | **PA1** | Project Proposal, Existing Application Survey, Team Governance Charter, Git Repository Initialization. |
| **Sprint 2** | 14/10/2026 – 22/10/2026 | **PA2** | Vision Document (Features & NFRs), Project Plan (Scrum & Build Plan), Spec Kit `/src` Sync & Team Training Dossier. |
| **Sprint 3** | 28/10/2026 – 05/11/2026 *(everything done)*; buffer 06–07/11 *(blocker fixes only)*; Moodle deadline **00:00, 08/11/2026** | **PA3** | Revised Project Plan & Vision with `Changes.md`, Use-Case Model covering the 10 features, Use-Case Specifications with prototype screenshots, and the walking skeleton plus feature 040 vertical slice (US1 + US2) (`Build v0.5`). |
| **Sprint 4** | 16/11/2026 – 04/12/2026 *(Est.)* | **PA4** | Layered Software Architecture, PostgreSQL/`pgvector` Schema, Core Backend/Frontend Coding & Unit Tests (`Build v0.8 Beta`). |
| **Sprint 5** | 07/12/2026 – 25/12/2026 *(Est.)* | **PA5** | System Integration, Hands-Free Kitchen Mode, Social Cooksnaps, Test Suite ($\ge 70\%$), Final Demo Release (`Build v1.0 RC`). |

```mermaid
gantt
    title WikiCook - Master 5-Sprint Scrum Roadmap
    dateFormat YYYY-MM-DD
    axisFormat %d/%m
    section Sprints
    Sprint 1 (PA1 Proposal & Survey)              :done,   s1, 2026-09-28, 2026-10-09
    Sprint 2 (PA2 Vision, Plan & Spec Kit)        :done,   s2, 2026-10-14, 2026-10-22
    Sprint 3 (PA3 Plan, Vision, Use Cases & Build v0.5) :active, s3, 2026-10-28, 2026-11-05
    Sprint 3 buffer (blocker fixes only, until midnight 07-08/11) :      s3b, 2026-11-06, 2026-11-08
    Sprint 4 (PA4 Architecture, DB & Core Coding) :        s4, 2026-11-16, 2026-12-04
    Sprint 5 (PA5 Testing, Polish & Final Demo)   :        s5, 2026-12-07, 2026-12-25
```

#### 4.1.3. Master Milestones

| Milestone ID | Milestone Description | Target Date | Verification & Completion Criteria |
| :---: | :--- | :---: | :--- |
| **M1** | PA1 Submission (Sprint 1 Close) | 09/10/2026 | Proposal, Market Survey, Team Contract, and Sprint 1 Report submitted to Moodle; Git & Jira initialized. |
| **M2** | Sprint 2 Planning & Backlog Lock | 14/10/2026 | 18 Jira tasks created (`SCRUM-27` to `SCRUM-45`) with single assignees, reviewers, and start/due dates. |
| **M3** | Sprint 2 Draft Freeze | 18/10/2026 | 100% drafts of Vision Doc, Project Plan (Sec 4.1–4.4), NFRs, Spec Kit training log completed across branches. |
| **M4** | Sprint 2 Review & Retrospective | 21/10/2026 | Deliverables inspected against DoD; 100% Jira Done status captured; PRs merged into `main` (`SCRUM-40`, `43`). |
| **M5** | PA2 Early Submission | 22/10/2026, 14:00 | `PA2-Group05.zip` uploaded to Moodle (48 hours ahead of hard deadline Oct 24) (`SCRUM-44`). |
| **M6** | PA3 Submission (Sprint 3 Close) | 05/11/2026 *(all work done and checked)*; Moodle deadline 08/11/2026, 00:00 *(latest team submission 07/11, 23:00)* | All Sprint 3 Jira tasks Done and PRs merged by 05/11; revised Project Plan and Vision with `Changes.md`, Use-Case Model and Specifications with prototype screenshots, feature 040 US1 + US2 slice with demo video, AI Usage Report and Weekly Report approved; `Build v0.5` tagged; `PA3-Group05.zip` ready. 06–07/11 are used only to fix blockers found by the final audit. |
| **M7** | PA4 Submission (Sprint 4 Close) | 04/12/2026 *(Est.)* | Software Architecture Document, PostgreSQL schema, working core features merged, unit tests passing (`Build v0.8 Beta`). |
| **M8** | PA5 Live Demo & Release (Sprint 5 Close) | 25/12/2026 *(Est.)* | Full live feature demo presented; test coverage $\ge 70\%$; final release candidate tagged (`Build v1.0 RC`). |

---

### 4.2. Detailed Sprint 02 Plan & Jira Task Breakdown (`SCRUM-27` to `SCRUM-45`)

#### 4.2.1. Sprint 02 Goal & Scope

| Sprint Parameter | Specification Detail |
| :--- | :--- |
| **Jira Sprint Name** | `WikiCook - Complete Sprint2 PA2` |
| **Sprint Duration** | October 14, 2026 – October 22, 2026 (Internal target: 14:00 Oct 22 — 48h buffer before Oct 24 deadline) |
| **Sprint Goal** | Deliver 100% of the Vision Document, Project Plan (5-Sprint Scrum roadmap & Build Plan), Spec Kit `/src` sync, 5-member Spec Kit training evidence log, and Sprint 2 Report with AI Usage Notes meeting all course regulations. |
| **Total Jira Tasks** | **18 Tasks** (`SCRUM-27` through `SCRUM-45`; note that `SCRUM-31` is skipped/omitted on the live Jira Board). |

#### 4.2.2. Sprint 02 Granular Task Breakdown by Workstream

**A. Scrum Ceremonies & Agile Governance**

| Key | Task Summary | Assignee | Reviewer | Start | Due | Target Deliverable / Location |
| :---: | :--- | :---: | :---: | :---: | :---: | :--- |
| `SCRUM-27` | `[Ceremony] Organize Sprint 2 Planning & Establish Jira Backlog` | Lê Quốc Hưng | Nguyễn Đức Duy | 14/10 | **15/10** | `docs/management/reports/sprint-02/sprint-02-report.md` (Sec 1 & 2.1) |
| `SCRUM-39` | `[Ceremony] Conduct & Document 2 Weekly Scrum Meetings (Standups 1 & 2)` | Lê Quốc Hưng | Nguyễn Đức Duy | 17/10 | **20/10** | `docs/management/reports/sprint-02/sprint-02-report.md` (Sec 2.2 & 2.3) |
| `SCRUM-40` | `[Ceremony] Conduct Sprint 2 Review & Retrospective Meeting` | Lê Quốc Hưng | Trần Nguyễn Công Chung | 21/10 | **21/10** | `docs/management/reports/sprint-02/sprint-02-report.md` (Sec 2.4 & 5) |

**B. Project Plan Development**

| Key | Task Summary | Assignee | Reviewer | Start | Due | Target Deliverable / Location |
| :---: | :--- | :---: | :---: | :---: | :---: | :--- |
| `SCRUM-28` | `[Project-Plan] Draft Project Overview, Scope & Org Structure (Sec 1-3.1)` | Lê Quốc Hưng | Nguyễn Thành Dự | 15/10 | **16/10** | `docs/management/project-plan.md` (Sec 1, 2, 3.1, 5) |
| `SCRUM-29` | `[Project-Plan] Develop 5-Sprint Scrum Roadmap & Sprint 2 Schedule (Sec 4.1 - 4.3)` | Mai Văn Hiển | Lê Quốc Hưng | 16/10 | **18/10** | `docs/management/project-plan.md` (Sec 4.1–4.3) |
| `SCRUM-30` | `[Project-Plan] Identify Risks & Formulate Risk Management Matrix (Sec 3.2)` | Nguyễn Thành Dự | Trần Nguyễn Công Chung | 16/10 | **17/10** | `docs/management/project-plan.md` (Sec 3.2) |
| `SCRUM-45` | `[Project-Plan] Design Software Packaging & Release Build Plan (Sec 4.4)` | Mai Văn Hiển | Lê Quốc Hưng | 16/10 | **18/10** | `docs/management/project-plan.md` (Sec 4.4) |

**C. Vision Document Specification**

| Key | Task Summary | Assignee | Reviewer | Start | Due | Target Deliverable / Location |
| :---: | :--- | :---: | :---: | :---: | :---: | :--- |
| `SCRUM-32` | `[Vision] Finalize Problem Statement & Product Position Statement (Sec 1-2)` | Nguyễn Đức Duy | Lê Quốc Hưng | 15/10 | **16/10** | `docs/requirements/vision-document.md` (Sec 1–2) |
| `SCRUM-33` | `[Vision] Detail Stakeholders, User Personas & Competitors (Sec 3-4)` | Nguyễn Đức Duy | Trần Nguyễn Công Chung | 16/10 | **17/10** | `docs/requirements/vision-document.md` (Sec 3–4) |
| `SCRUM-34` | `[Vision] Author 10 Core Product Features in 3-5 Sentence Paragraphs (Sec 5)` | Nguyễn Đức Duy | Mai Văn Hiển | 17/10 | **18/10** | `docs/requirements/vision-document.md` (Sec 5) |
| `SCRUM-35` | `[Vision] Design 2 Mermaid User Workflow Diagrams (Sec 6)` | Nguyễn Đức Duy | Mai Văn Hiển | 17/10 | **18/10** | `docs/requirements/vision-document.md` (Sec 6) |
| `SCRUM-36` | `[Vision] Formulate Quantifiable Non-Functional Requirements Table (Sec 7)` | Mai Văn Hiển | Nguyễn Thành Dự | 17/10 | **18/10** | `docs/requirements/vision-document.md` (Sec 7) |

**D. Spec Kit Initialization & Training**

| Key | Task Summary | Assignee | Reviewer | Start | Due | Target Deliverable / Location |
| :---: | :--- | :---: | :---: | :---: | :---: | :--- |
| `SCRUM-37` | `[Spec-Kit] Synchronize Spec Kit Artifacts into WikiCook/src/` | Trần Nguyễn Công Chung | Nguyễn Thành Dự | 15/10 | **16/10** | `src/constitution.md`, `src/README.md` |
| `SCRUM-38` | `[Spec-Kit] Complete Spec Kit Training & Compile 5-Member Evidence Log` | Trần Nguyễn Công Chung | Lê Quốc Hưng | 16/10 | **18/10** | `docs/management/spec-kit-training-log.md` & `docs/assets/spec-kit/` |

**E. Compliance & Quality Assurance**

| Key | Task Summary | Assignee | Reviewer | Start | Due | Target Deliverable / Location |
| :---: | :--- | :---: | :---: | :---: | :---: | :--- |
| `SCRUM-41` | `[Compliance] Compile AI Usage Declaration Appendix (AI Usage Notes)` | Trần Nguyễn Công Chung | Lê Quốc Hưng | 19/10 | **20/10** | `docs/management/reports/sprint-02/sprint-02-report.md` (Sec 4) |
| `SCRUM-42` | `[QA] Cross-Audit Documentation Quality, 3-Tier Metadata & Markdown` | Trần Nguyễn Công Chung | Mai Văn Hiển | 19/10 | **20/10** | Repository-wide QA across `docs/` and `src/` |

**F. DevOps, Packaging & Submission**

| Key | Task Summary | Assignee | Reviewer | Start | Due | Target Deliverable / Location |
| :---: | :--- | :---: | :---: | :---: | :---: | :--- |
| `SCRUM-43` | `[DevOps] Manage GitHub Flow, Merge PRs to main & Export Commit Log` | Nguyễn Thành Dự | Lê Quốc Hưng | 20/10 | **21/10** | `docs/management/git-log.txt` |
| `SCRUM-44` | `[DevOps] Convert Markdown to PDF, Package PA2-Group05.zip & Submit` | Nguyễn Thành Dự | Lê Quốc Hưng | 21/10 | **22/10** | Final submission archive `PA2-Group05.zip` on Moodle |

#### 4.2.3. Workload Balance Summary

| Team Member | Primary Scrum Role | Authored Tasks | Task Keys | Assigned Peer Reviews |
| :--- | :--- | :---: | :--- | :---: |
| **Lê Quốc Hưng** | PM & Scrum Master | **4** | `SCRUM-27`, `SCRUM-28`, `SCRUM-39`, `SCRUM-40` | **7** |
| **Nguyễn Đức Duy** | PO & Requirements Lead | **4** | `SCRUM-32`, `SCRUM-33`, `SCRUM-34`, `SCRUM-35` | **2** |
| **Mai Văn Hiển** | Tech Lead & AI Architect | **3** | `SCRUM-29`, `SCRUM-36`, `SCRUM-45` | **3** |
| **Trần Nguyễn Công Chung** | QA Lead & Market Researcher 1 | **4** | `SCRUM-37`, `SCRUM-38`, `SCRUM-41`, `SCRUM-42` | **3** |
| **Nguyễn Thành Dự** | DevOps Lead & Market Researcher 2 | **3** | `SCRUM-30`, `SCRUM-43`, `SCRUM-44` | **3** |
| **Total Group 05** | | **18** | *(100% mapped to live Jira Board)* | **18** |

---

### 4.3. Sprint 02 Schedule, Dependencies & Preliminary Plan for Sprints 03–05
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed & Approved by: Lê Quốc Hưng (LqHung06) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

#### 4.3.1. Sprint 02 Day-by-Day Execution Timeline

| Date | Day | Scheduled Activities & Output Targets | Precondition | Jira Tasks |
| :---: | :---: | :--- | :--- | :---: |
| **14/10** | **Wed** | **Meeting 1: Sprint 2 Planning (20:00)**; 18 tasks published on Jira Backlog. | Sprint 2 kickoff. | `SCRUM-27` |
| **15/10** | **Thu** | Project Plan skeleton established; Spec Kit artifacts synced into `src/`; Vision Sec 1–2 drafted. | Tasks assigned on Jira. | `SCRUM-28`, `SCRUM-32`, `SCRUM-37` |
| **16/10** | **Fri** | Problem Statement & Position Statement complete; Project Plan Sec 1–3.1 complete; `src/README.md` created. | PA1 Proposal available. | `SCRUM-28`, `SCRUM-32`, `SCRUM-37` |
| **17/10** | **Sat** | Personas/Stakeholders complete; Risk Matrix complete; **Meeting 2: Weekly Standup 1 (20:30)**. | 3-day progress sync. | `SCRUM-30`, `SCRUM-33`, `SCRUM-39` |
| **18/10** | **Sun** | **100% Draft Freeze:** 10 Features (3–5 sentences), 2 Mermaid workflows, NFRs, 5-Sprint Roadmap, Build Plan, 5-member Spec Kit training log. | Full draft submission. | `SCRUM-29`, `SCRUM-34`, `SCRUM-35`, `SCRUM-36`, `SCRUM-38`, `SCRUM-45` |
| **19/10** | **Mon** | **Cross Peer-Review:** Peer reviews executed across branches; AI Usage Notes compilation and QA audit initiated. | Drafts complete. | `SCRUM-41`, `SCRUM-42` |
| **20/10** | **Tue** | **Meeting 3: Weekly Standup 2 (20:30)**; QA audit on links, metadata, and Mermaid; AI Usage Notes completed. | Peer review feedback applied. | `SCRUM-39`, `SCRUM-41`, `SCRUM-42` |
| **21/10** | **Wed** | **Meeting 4: Sprint Review & Retro (20:00)**; PRs merged into `main`; Git commit log exported; PDF compilation tested. | QA audit signed off. | `SCRUM-40`, `SCRUM-43`, `SCRUM-44` |
| **22/10** | **Thu** | **Submission (14:00):** Final `PA2-Group05.zip` uploaded to Moodle by PM (48 hours ahead of Oct 24 deadline). | ZIP package verified. | `SCRUM-44` |
| **23–24/10** | **Fri–Sat** | **Contingency Buffer:** 48-hour safety window absorbing potential network congestion or Moodle portal issues. | Submission completed. | Risk mitigation buffer. |

```mermaid
gantt
    title Sprint 2 Execution Gantt Chart (14/10 – 22/10/2026)
    dateFormat YYYY-MM-DD
    axisFormat %d/%m
    section Ceremonies
    SCRUM-27 Sprint Planning                     :done,    t27, 2026-10-14, 2026-10-15
    SCRUM-39 Weekly Standups 1 & 2               :done,    t39, 2026-10-17, 2026-10-20
    SCRUM-40 Review & Retrospective              :done,    t40, 2026-10-21, 2026-10-21
    section Project Plan
    SCRUM-28 Overview, Scope & Org               :done,    t28, 2026-10-15, 2026-10-16
    SCRUM-30 Risk Management Matrix              :done,    t30, 2026-10-16, 2026-10-17
    SCRUM-29 5-Sprint Roadmap & Schedule         :done,    t29, 2026-10-16, 2026-10-18
    SCRUM-45 Software Build Plan                 :done,    t45, 2026-10-16, 2026-10-18
    section Vision Document
    SCRUM-32 Problem & Position Statement        :done,    t32, 2026-10-15, 2026-10-16
    SCRUM-33 Stakeholders, Personas & Competitors:done,    t33, 2026-10-16, 2026-10-17
    SCRUM-34 10 Features (3-5 Sentences)        :done,    t34, 2026-10-17, 2026-10-18
    SCRUM-35 2 Mermaid Workflows                 :done,    t35, 2026-10-17, 2026-10-18
    SCRUM-36 Quantifiable NFRs Table             :done,    t36, 2026-10-17, 2026-10-18
    section Spec Kit & QA
    SCRUM-37 Spec Kit into src/                  :done,    t37, 2026-10-15, 2026-10-16
    SCRUM-38 Spec Kit 5-Member Training Log      :done,    t38, 2026-10-16, 2026-10-18
    SCRUM-41 AI Usage Notes Appendix             :done,    t41, 2026-10-19, 2026-10-20
    SCRUM-42 Repository QA Audit                 :done,    t42, 2026-10-19, 2026-10-20
    section DevOps & Release
    SCRUM-43 PR Merge & Git Log Export           :done,    t43, 2026-10-20, 2026-10-21
    SCRUM-44 PDF Conversion, ZIP & Submission    :done,    t44, 2026-10-21, 2026-10-22
```

#### 4.3.2. Task Dependency Network & Critical Path Analysis

```mermaid
flowchart LR
    T27["SCRUM-27<br/>Planning"] --> T28["SCRUM-28<br/>Plan Sec 1-3.1"]
    T27 --> T32["SCRUM-32<br/>Vision Sec 1-2"]
    T27 --> T37["SCRUM-37<br/>Spec Kit to src/"]
    T27 --> T36["SCRUM-36<br/>NFRs"]
    T28 --> T29["SCRUM-29<br/>Roadmap & S2"]
    T28 --> T30["SCRUM-30<br/>Risk Matrix"]
    T29 --> T45["SCRUM-45<br/>Build Plan"]
    T32 --> T33["SCRUM-33<br/>Personas & Competitors"]
    T33 --> T34["SCRUM-34<br/>10 Features"]
    T33 --> T35["SCRUM-35<br/>Workflows"]
    T37 --> T38["SCRUM-38<br/>Training Log"]
    T29 & T30 & T45 & T34 & T35 & T36 & T38 --> T42["SCRUM-42<br/>QA Audit"]
    T29 & T30 & T45 & T34 & T35 & T36 & T38 --> T41["SCRUM-41<br/>AI Usage Notes"]
    T27 --> T39["SCRUM-39<br/>Standups 1 & 2"]
    T42 --> T43["SCRUM-43<br/>Merge & Git Log"]
    T39 & T42 --> T40["SCRUM-40<br/>Review & Retro"]
    T40 & T41 & T43 --> T44["SCRUM-44<br/>PDF, ZIP & Submit"]
```

**Critical Path:** `SCRUM-27` $\to$ `SCRUM-32` $\to$ `SCRUM-33` $\to$ `SCRUM-34` $\to$ `SCRUM-42` $\to$ `SCRUM-43` $\to$ `SCRUM-44`.
Any delay in authoring the 10 core features or the technical roadmap propagates directly into the QA audit and packaging steps. Therefore, progress on these items is reviewed daily and reported during Standup 1.

#### 4.3.3. Preliminary Backlog & Engineering Plan for Sprints 03, 04, and 05
*Note: This roadmap provides the forward engineering baseline for upcoming assignments and will be formally refined during the respective Sprint Planning ceremonies.*

**Sprint 3 — Revised Plan & Vision, Use-Case Model & Specifications, and Build v0.5 (PA3)** *(Actual: 28/10 – 05/11/2026; Moodle deadline 00:00, 08/11/2026)*
- **Scope note:** the candidate user stories below (`US-01`–`US-07`) are the PA2 planning subset and are superseded by the **10-feature scope** of the Use-Case Model: the 10 Vision §5 features (`F-01`–`F-10`) are specified in 12 specifications (`010`/`011`, `020`/`060`, `030`/`031`/`090`, `040`/`050`, `070`/`100`, `080`) and modelled as 64 use cases. They are kept for traceability only. The Part E code slice is limited to **feature 040, US1 + US2** (specification `040`, Vision §5.4 / `F-04`; use cases `UC-040-01` and `UC-040-02`); US3–US5 (`UC-040-03`–`UC-040-05`) are deferred to Sprint 4.
- **Candidate User Stories (PA2 subset):**
  - `US-01`: User registration and authentication with dietary preference initialization.
  - `US-02`: Multi-criteria pantry search matching ingredients on hand.
  - `US-03`: AI weekly meal plan generation based on dietary caloric ceiling.
  - `US-04`: Dynamic ingredient scaling and consolidated supermarket shopping list.
  - `US-05`: Community recipe submission with structured steps and ingredient quantities.
  - `US-06`: Distraction-free hands-free cooking view with concurrent countdown timers.
  - `US-07`: Admin moderation portal for recipe approval and taxonomy curation.
- **Engineering Deliverables:** Mermaid Use-Case Model (`use-case-model.md`), Use-Case Specifications with prototype screenshots beside each flow (`use-case-specification.md`), revised Project Plan and Vision Document with `Changes.md`, and `Build v0.5`: walking skeleton (Spring Boot backend, React SPA, PostgreSQL 16 with Flyway, Docker Compose, first code CI) carrying the feature 040 US1 + US2 vertical slice, built test-first with a narrated demo video.

**Sprint 4 — Layered Architecture, Database Schema & Core Feature Coding (PA4)** *(Proposed: 16/11 – 04/12/2026)*
- **Candidate Engineering Tasks:**
  - Layered Architecture Document (Presentation, Application, Domain, Infrastructure).
  - PostgreSQL 16 Relational Schema & `pgvector` index configuration managed via Flyway.
  - RESTful API implementation in Spring Boot 3.x (Auth, Recipes, Meal Plans, Shopping Lists).
  - Frontend SPA implementation in React 18+ / Vite / Tailwind CSS.
  - External LLM integration service with graceful error reporting (manual planning remains fully functional if AI service fails, per Spec 030 / Spec 031).
  - Automated unit and integration testing achieving $\ge 70\%$ code coverage.
- **Deliverables:** Architecture Specification, Database ERD & DDL, `Build v0.8 Beta` running locally in Docker Compose.

**Sprint 5 — System Integration, Security Hardening & Final Live Demo (PA5)** *(Proposed: 07/12 – 25/12/2026)*
- **Candidate Engineering Tasks:**
  - Hands-Free cooking mode voice/keyboard navigation integration.
  - Social Cooksnap image upload and verified star rating system.
  - End-to-end integration and automated regression test execution.
  - Performance profiling against quantifiable NFR thresholds (P95 latency $< 500$ms, load time $< 2.0$s).
  - Production containerization (`docker-compose.yml`) and live demonstration preparation.
- **Deliverables:** Final Release Package (`Build v1.0 RC`), Test Execution Report, User Guide, and **Live Demonstration of 100% project features** during course evaluation.

#### 4.3.4. Sprint 03 Day-by-Day Timeline (28/10 – 08/11/2026)

The team finishes **all** Sprint 3 work by the end of **05/11/2026** and treats 06–07/11 only as a blocker-fix buffer. The official Moodle deadline is **00:00 on 08/11/2026**. Daily checkpoints are held at 22:00; the Sprint Review & Retrospective on 04/11 starts at 20:00. The Jira tasks below follow the start and due dates of the Sprint 03 Report (Sec 1.2).

| Date | Milestone | Scheduled Activities & Output Targets | Jira Tasks |
| :---: | :--- | :--- | :---: |
| **28/10** | Sprint Planning (22:00) | 22 Jira tasks created and assigned. No Part E code before this meeting. | `SCRUM-46` |
| **29/10** | TA feedback answer; skeleton | Report whether TA feedback exists; backend/frontend skeleton work starts; `Changes.md` scaffold; first failing tests for feature 040 US1. | `SCRUM-47`, `SCRUM-48`, `SCRUM-66`, `SCRUM-61` |
| **30/10** | Standup 1 (22:00) | Draft Use-Case Model presentable; skeleton runs locally. | `SCRUM-49`, `SCRUM-48`, `SCRUM-66`, `SCRUM-64` |
| **31/10 – 01/11** | Specification & implementation | Use-Case Specifications and Part E code; missing prototype screens listed on 31/10. | `SCRUM-50`–`SCRUM-56`, `SCRUM-58` |
| **02/11** | **Draft Freeze** | Use-Case Model, draft Project Plan (this document) and draft Vision submitted; no new use cases or scope afterwards, only review fixes. The final Plan revision opens. | `SCRUM-49`, `SCRUM-59`, `SCRUM-60`, `SCRUM-67` |
| **03/11** | Standup 2 (22:00); Part E code freeze | Use-Case Specifications, Part E code (US1 + US2) and prototype screenshots due; technical review and QA audit cycle 1 start. | `SCRUM-50`–`SCRUM-56`, `SCRUM-58`, `SCRUM-57`, `SCRUM-62`, `SCRUM-64` |
| **04/11** | Sprint Review & Retro (20:00); packaging dry run | Technical review done, PRs merged, demo video, PDF dry run, QA audit cycle 2; final Plan and Vision sign-off. | `SCRUM-57`, `SCRUM-60`, `SCRUM-67`, `SCRUM-64`, `SCRUM-65` |
| **05/11** | **All work done** | Final QA audit, final Project Plan and Vision, `Changes.md`, AI Usage Report and Weekly Report, `PA3-Group05.zip` built; `v0.5.0` tagged after the gate passes. | `SCRUM-60`–`SCRUM-65`, `SCRUM-67` |
| **06/11** | Buffer | Fix only blockers found by the 05/11 audit. | — |
| **07/11** | Latest submission | Upload to Moodle no later than 23:00. | `SCRUM-65` |
| **08/11, 00:00** | **Official deadline** | Moodle closes. | — |

---

### 4.4. Software Build and Release Plan
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed & Approved by: Lê Quốc Hưng (LqHung06) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

In strict accordance with the **PA2-2026** instructions (*"specify how many builds you will produce for testing and when... note that the final sprint includes a demo of all project features"*), the team commits to **5 planned builds**, one per Sprint milestone: **2 documentation baselines** (`v0.1`, `v0.2`) and **3 executable software builds for testing** (`v0.5`, `v0.8 Beta`, `v1.0 RC`). Additional patch or release-candidate builds (e.g., `v0.8.0-beta.2`, `v1.0.0-rc.2`) are produced **only** to fix defects found while testing a planned build; they never add new scope.

#### 4.4.1. Versioning, Git Tagging & Release Notes Conventions

| Convention | Rule Applied in WikiCook |
| :--- | :--- |
| **Version Format** | Semantic Versioning `vMAJOR.MINOR.PATCH[-PRERELEASE]`. `MAJOR = 0` until the PA5 demo build is accepted; `PRERELEASE` is `beta.N` for Sprint 4 and `rc.N` for Sprint 5. |
| **Meaning of MINOR (why `v0.2` jumps to `v0.5`)** | The MINOR number marks **product maturity**, not a build counter: `0.1–0.2` = documentation baselines with no runnable code; `0.5` = the halfway point where the full stack runs end-to-end for the first time; `0.8` = Must-have core features working (Beta); `1.0` = feature-complete. Versions `0.3` and `0.4` are skipped on purpose because Sprint 3 delivers no intermediate code increment worth a separate release. |
| **Git Tags** | Annotated tags on the `main` commit that was submitted or demonstrated: `v0.1.0`, `v0.2.0`, `v0.5.0`, `v0.8.0-beta.1`, `v1.0.0-rc.1`. After the PA5 demo is accepted, the demonstrated RC commit is re-tagged `v1.0.0`. Tags are created only by the Release Owner (Sec 4.4.3) after the Acceptance Gate passes. |
| **Docker Image Tags** | From `v0.5` onward, every released image is tagged with the same version as the Git tag (e.g., `wikicook-app:0.8.0-beta.1`, `wikicook-web:0.8.0-beta.1`); local Compose builds use the `:local` tag. Tagged images are never overwritten, so any earlier build can be redeployed. |
| **Release Notes** | Each tag gets a GitHub Release and an entry in the root `CHANGELOG.md` (*Keep a Changelog* format) containing: (1) build ID & date; (2) features (`F-xx`) and Jira keys included; (3) Flyway migration versions; (4) test summary (pass/fail counts, coverage %, k6 P95 latency); (5) known issues with severity; (6) rollback target (the previous stable tag). For `v0.1`/`v0.2`, the release notes are the Sprint Report and the Moodle ZIP. |
| **Defect Severity Scale** | **S1 Critical:** crash, data loss, security breach, or blocks a demo scenario. **S2 Major:** feature behaves incorrectly but a workaround exists. **S3 Minor:** cosmetic or low-impact issue. Acceptance gates below are stated in terms of this scale. |

#### 4.4.2. Five-Stage Incremental Build Schedule

| Build Version | Sprint Target | Target Release Date | Build Artifacts & Core Scope | Target Environment | Primary Verification & Test Objectives | Acceptance Gate Criteria (Measurable) |
| :---: | :---: | :---: | :--- | :--- | :--- | :--- |
| **`Build v0.1`** | **Sprint 1** | **09/10/2026** | Repository skeleton, `.gitignore`, PA1 documents (proposal, survey, team charter). **No application code.** | GitHub Repository / Markdown | Validate repository structure, `main` branch protection, and Markdown rendering. Documentation checks (`markdownlint`, relative-link check) are run by hand by the QA Lead; there is no automated code CI in Sprint 1. | All PA1 documents peer-reviewed and merged into `main`; `markdownlint` reports 0 errors; 0 broken relative links; PA1 ZIP submitted on time. |
| **`Build v0.2`** | **Sprint 2** | **22/10/2026** | Spec Kit framework in `WikiCook/src/` (`constitution.md`), Vision Document v1.0, Project Plan v1.0. **No application code.** | GitHub Repository / `src/` | Verify Spec Kit placement, 3-tier metadata, Mermaid rendering, and PDF conversion integrity. | 100% of PA2 deliverables pass the `SCRUM-42` QA checklist; 0 `markdownlint` errors; 0 broken links; every Mermaid diagram renders in both GitHub and PDF with 0 clipped blocks. |
| **`Build v0.5`** | **Sprint 3** | **05/11/2026** *(tag `v0.5.0`; 06–07/11 only for blocker fixes; Moodle deadline 00:00, 08/11/2026)* | Walking skeleton: Spring Boot 3.x multi-module backend (`wikicook-db`, `wikicook-ai`, `wikicook-app`; layered packages, health endpoint), React 18 SPA skeleton (routing, API client), PostgreSQL 16 (`pgvector/pgvector:pg16` image) with the shared Flyway migrations `V001`–`V303` (extensions including `vector`, shared lookups, users, ingredients, recipes, dietary profiles, meal plans, AI requests and recipe embeddings, nutrition) and the feature 040 migrations `V401`–`V403` (shopping-list tables and seeded lookups); the `V5xx` migrations (community, collections, admin) are not yet present. **Feature 040 vertical slice (US1 + US2)**: shopping-list management and import from a seed recipe (servings scaling, duplicate merge, g↔kg / ml↔l conversion, provenance) behind abstract ports, built test-first, plus a narrated demo video. The `wikicook-ai` module runs only its in-process Mock client (`WIKICOOK_AI_MODE=mock`, the Compose default). First automated code CI (GitHub Actions: `backend` runs `mvn verify`; `frontend` runs lint, tests and build). **Redis is not part of `v0.5`** (first needed for rate limiting in `v0.8 Beta`, Sec 4.4.4). | Local Docker Compose | Verify multi-tier connectivity (Frontend $\to$ Backend $\to$ PostgreSQL); verify the 040 US1 + US2 acceptance scenarios with seed data; CI builds and tests backend and frontend on every PR. | From a clean clone, `docker compose up` brings the `db`, `app` and `web` containers to `healthy` in $\le 5$ min (the `app` applies the Flyway migrations on startup) and the Flyway `migrate` job (Compose profile `tools`, `docker compose run --rm migrate`) exits with code 0; `GET /actuator/health` returns `UP`, with the `db` health indicator part of that status (component details are not exposed in `v0.5`); SPA is served on the `web` container; failing tests exist before the code and pass afterwards; JaCoCo instruction coverage $\ge 70\%$ for `com.wikicook.shoppinglist.service`, enforced by the `check` goal in `mvn verify`; CI pipeline green on `main`; no secrets committed. |
| **`Build v0.8 Beta`** | **Sprint 4** | **04/12/2026** | Core services: **F-01** Auth (JWT/BCrypt) **with RBAC** for the 4 roles (`Guest`, `Standard User`, `Culinary Creator`, `Platform Administrator`); **F-02** Recipe Search; **F-03** AI Meal Planner with **RAG vector service** (embedding generation for seeded/new recipes into `recipe_embeddings`, whose `VECTOR(768)` column and HNSW index already exist in `V302`, top-k retrieval, prompt assembly, LLM call with a 60 s hard limit; on AI failure the user sees an error and manual planning keeps working, with no SQL fallback); **F-04** Shopping List; **F-05** basic step-by-step view; **F-06** basic recipe authoring. **Relational schema** for these services (already in Flyway `V001`–`V303` and `V401`–`V403`; new migrations only where a service needs them) and 50+ seeded recipes. | Docker Compose Local Staging (Mock LLM + real LLM) | Service-level unit tests, REST API integration tests (Testcontainers), RBAC permission matrix tests, RAG retrieval tests, and a test with the LLM disconnected (`LLM_MODE=offline`) followed by manual planner operations. | All in-scope user stories accepted by the PO; line and branch coverage each $\ge 70\%$ (JaCoCo) **for the `service` package of the modules implemented so far**; P95 $< 500$ ms for non-AI endpoints at 20 virtual users for 5 min (k6); AI weekly draft shown in $\le 30$ s for P90 of successful generations (hard limit 60 s); slot suggestions shown in $\le 3$ s for 90% of picker openings; RAG retrieval + prompt assembly (LLM call excluded) P95 $\le 5$ s; with the LLM disabled, an error is shown and 100% of manual planner actions still succeed; RBAC matrix 100% pass; 0 open S1 defects. |
| **`Build v1.0 RC`** | **Sprint 5** | **18/12/2026** *(RC tag)* → **25/12/2026** *(demo)* | Feature-complete release candidate: all **10 features** (adds **F-05** full hands-free mode with voice/keyboard and concurrent timers, **F-06** media & moderation flow, **F-07** Cooksnaps, **F-08** Collections, **F-09** AI Nutrition Analyzer, **F-10** Admin Dashboard); offline demo mode; demo seed snapshot. | Dockerized Demo Release (Sec 4.4.6) | Full regression suite, E2E smoke tests of demo scenarios D1–D10 (Playwright), load test at 100 concurrent users, and two demo dry runs (Sec 4.4.7). | All 10 features pass demo scenarios D1–D10 in **2 consecutive dry runs**; line and branch coverage each $\ge 70\%$ **across all backend business logic** (`service` package); at 100 concurrent users for 10 min: P95 $< 500$ ms (non-AI), error rate $< 1\%$ (HTTP 5xx, AI endpoints excluded); the AI thresholds of `v0.8` still hold (P90 draft $\le 30$ s, retrieval + prompt P95 $\le 5$ s); 95% of page loads reach LCP $\le 2.0$ s on the demo machine (Lighthouse, mobile profile, simulated 4G); 0 open S1/S2 defects; offline mode verified. |

#### 4.4.3. Build Ownership: Release, Testing & Acceptance Sign-off

| Build | Release Owner *(tags, packages, release notes)* | Integration Owner *(merges the stack)* | Test Owner *(plans & runs tests)* | Acceptance Sign-off |
| :---: | :--- | :--- | :--- | :--- |
| **`v0.1`** | Nguyễn Thành Dự (`ThanhDu14`) | — | Trần Nguyễn Công Chung (`itzchugnn`) | Lê Quốc Hưng (`LqHung06`) — PM |
| **`v0.2`** | Nguyễn Thành Dự (`SCRUM-44`) | — | Trần Nguyễn Công Chung (`SCRUM-42`) | Lê Quốc Hưng — PM |
| **`v0.5`** | Nguyễn Thành Dự | Mai Văn Hiển (`MaiHien3507`) — Tech Lead | Trần Nguyễn Công Chung | Mai Văn Hiển (technical) → Lê Quốc Hưng (final) |
| **`v0.8 Beta`** | Nguyễn Thành Dự | Mai Văn Hiển | Trần Nguyễn Công Chung | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) — PO (functional) → Lê Quốc Hưng (final) |
| **`v1.0 RC`** | Nguyễn Thành Dự | Mai Văn Hiển | Trần Nguyễn Công Chung | Nguyễn Đức Duy — PO (all 10 features) → Lê Quốc Hưng (final, Go/No-Go for demo) |

*Rule:* a build is tagged only after the Test Owner publishes its test summary and both sign-off owners approve it in the Jira release ticket. Every feature author (all 5 members) fixes S1/S2 defects in their own module before the gate.

#### 4.4.4. Integration Roadmap per Build

`v0.1` and `v0.2` contain no runnable code, so integration starts at `v0.5`.

| Layer / Integration Point | `Build v0.5` (Sprint 3) | `Build v0.8 Beta` (Sprint 4) | `Build v1.0 RC` (Sprint 5) |
| :--- | :--- | :--- | :--- |
| **Frontend (React 18 SPA)** $\leftrightarrow$ **Backend** | Routing shell + API client calling `/actuator/health`. | Pages for F-01–F-06 wired to real REST APIs with JWT handling. | All 10 feature UIs; Screen Wake Lock, voice/keyboard navigation (F-05). |
| **Backend (Spring Boot 3.x)** | Layered package skeleton, health endpoint, OpenAPI stub, feature 040 US1 + US2 REST API. | JWT/BCrypt + RBAC (Spring Security method-level rules for 4 roles); REST APIs for F-01–F-06. | All endpoints; input validation, account lockout, rate limiting; admin APIs (F-10). |
| **Backend** $\leftrightarrow$ **PostgreSQL 16 / `pgvector`** | Flyway `V001`–`V303` (shared schema; `vector` extension and `recipe_embeddings` with an HNSW index created but not yet filled) plus feature 040 shopping-list tables and seeded lookups (`V401`–`V403`); the application reads and writes only the shopping-list tables and the lookups they use. | Services of F-01–F-06 use the existing schema (new migrations only where needed); embeddings written to `recipe_embeddings` and queried by similarity; 50+ seeded recipes. | Migrations for Cooksnaps, Collections, moderation; frozen demo seed snapshot. |
| **Backend** $\leftrightarrow$ **Redis 7** | Not included (no Redis container in `v0.5`). | Rate limit on AI generation (5 counted generations per user in any rolling 60-minute window, spec 031 FR-025). | Rate limit on login/auth. |
| **Backend** $\leftrightarrow$ **LLM / Embedding API** | Not integrated: `wikicook-ai` runs its in-process Mock client (`WIKICOOK_AI_MODE=mock`); no LLM container, no live LLM call. | Embedding pipeline + RAG retrieval and prompt assembly for F-03; 60 s hard limit on generation; AI error reported while manual planning keeps working (no SQL fallback); Mock LLM in CI. | F-09 nutrition analysis via LLM; `LLM_MODE=live/mock/offline` switch for the demo. |
| **CI (GitHub Actions)** | `backend`: `mvn verify` (build, unit tests, `*IT` integration tests on Testcontainers, JaCoCo check for the 040 service package); `frontend`: lint, Vitest, build. Docker images are built locally by Compose, not in CI. | + JaCoCo line and branch gates for every implemented module, integration tests for the new modules. | + E2E smoke (Playwright) on demo scenarios, k6 load test before RC tag. |

```mermaid
flowchart LR
    B05["<b>v0.5</b><br/>FE ↔ BE ↔ PostgreSQL<br/>Feature 040 slice (US1 + US2)<br/>Code CI starts"] --> B08["<b>v0.8 Beta</b><br/>Full schema + pgvector<br/>RBAC · RAG planner<br/>AI-error isolation · F-01–F-06"]
    B08 --> B10["<b>v1.0 RC</b><br/>All 10 features<br/>Offline demo mode<br/>E2E + load tests"]
```

#### 4.4.5. Feature-to-Build Traceability & PA5 Demo Scenarios

Feature IDs follow the numbering of the 10 core modules in Section 2.1.2. MoSCoW priorities for F-06–F-10 are provisional: they were not confirmed in PA3 (Vision `v2.0` assigns no MoSCoW priority) and are confirmed by the Product Owner no later than Sprint 4 Planning.

| Feature ID | Feature | Priority | First Working In | Completed In | PA5 Demo Scenario |
| :---: | :--- | :---: | :---: | :---: | :--- |
| **F-01** | Authentication, RBAC & Dietary Profile | Must | `v0.8` | `v1.0` | **D1:** Register by email, set a "no peanuts, $\le 600$ kcal" profile; show a `Guest` denied recipe creation (HTTP `403`) and account lockout after repeated failed logins. |
| **F-02** | Smart Recipe Discovery & Filtering | Must | `v0.8` | `v1.0` | **D2:** Pantry search "egg, tomato" filtered by $\le 30$ min and *Easy*; results respect the dietary profile. |
| **F-03** | AI Weekly Meal Planner (RAG) | Must | `v0.8` | `v1.0` | **D3:** Generate a 7-day plan, swap one dish; switch `LLM_MODE=offline`, show the AI error message and that the manual calendar still works. |
| **F-04** | Smart Shopping List | Must | `v0.8` | `v1.0` | **D4:** Build a consolidated list from the plan, scale servings 2 $\to$ 4, check items off by aisle. |
| **F-05** | Hands-Free Cooking Mode & Timers | Must | `v0.8` *(basic step view)* | `v1.0` | **D5:** Cook a recipe in full-screen mode, navigate steps by voice/keyboard, run 2 timers in parallel. |
| **F-06** | Community Recipe Authoring | Should | `v0.8` *(basic form)* | `v1.0` | **D6:** A `Culinary Creator` publishes a structured recipe with photos; it enters the moderation queue. |
| **F-07** | Social Cooksnaps & Verified Reviews | Should | `v1.0` | `v1.0` | **D7:** Upload a Cooksnap photo and a star rating for a cooked recipe. |
| **F-08** | Recipe Collections (Digital Cookbooks) | Could | `v1.0` | `v1.0` | **D8:** Save recipes into a "Weeknight Dinners" collection and reopen it. |
| **F-09** | AI Nutrition & Allergen Analyzer | Should | `v1.0` | `v1.0` | **D9:** Show per-serving kcal/macros and a peanut allergen warning badge matching the D1 profile. |
| **F-10** | Admin Moderation & Taxonomy | Should | `v1.0` | `v1.0` | **D10:** An administrator approves the D6 recipe and resolves an abuse report. |

**Demo commitment:** `Build v1.0 RC` commits to demonstrating **all 10 features** (D1–D10) in one continuous storyline. The Must-have features **F-01–F-05** are the **minimum condition for a Go decision**: if a Should/Could feature still has an open S1 defect at code freeze, the demo proceeds, that feature is shown at its last stable state, and the defect is listed as a known issue in the release notes.

#### 4.4.6. Build Environments & Deployment Strategy

```mermaid
flowchart LR
    DEV["<b>1. Local Dev Environment</b><br/>• JDK 21 & Node.js 20+<br/>• Hot-reload (Vite + Spring DevTools)<br/>• Local test execution"] --> STG["<b>2. Containerized Staging</b><br/>• Multi-container Docker Compose<br/>• PostgreSQL 16 + pgvector<br/>• Redis 7 Cache (from v0.8) & Mock LLM mode"]
    STG --> PROD["<b>3. Demo Release Environment</b><br/>• Tagged production images<br/>• Seeded demo dataset (50+ recipes)<br/>• Live PA5 Feature Demonstration"]
```

1. **Development Environment:** All developers run localized Spring Boot and Vite servers with hot-reload enabled. Developers execute unit tests locally prior to raising Pull Requests.
2. **Containerized Staging Environment (`docker-compose.yml`, from `v0.5`):** Replicates production dependencies locally via Docker Compose, including PostgreSQL 16 with the `pgvector` extension and, from `v0.8 Beta`, Redis 7. The AI module runs against an in-process Mock LLM (`WIKICOOK_AI_MODE=mock`, the Compose default), so integration testing consumes no external cloud API quota. Builds `v0.5` and `v0.8 Beta` are tested here.
3. **Demo Release Environment (`Build v1.0 RC`):** A pre-configured, self-contained container stack running the tagged images with pre-seeded recipe data (50+ Vietnamese and international dishes), ensuring the live demonstration during **PA5** remains resilient against internet dropouts or third-party API throttling.

#### 4.4.7. Code Freeze, Demo Dry-Run & Contingency Plan

| Date | Checkpoint | Rule / Activity | Owner |
| :---: | :--- | :--- | :--- |
| **03/11/2026** | `v0.5` code freeze | Part E code freeze; only `fix:` PRs allowed afterwards. Tag `v0.5.0` on 05/11 after the gate passes; 06–07/11 are for blocker fixes only. | Nguyễn Thành Dự |
| **30/11/2026** | `v0.8` feature freeze | No new user stories enter Sprint 4. | Lê Quốc Hưng |
| **02/12/2026** | `v0.8` code freeze | Tag `v0.8.0-beta.1`; Test Owner runs the full Beta test suite until 04/12. | Nguyễn Thành Dự & Trần Nguyễn Công Chung |
| **16/12/2026** | `v1.0` feature freeze | All 10 features merged into `main`; only S1/S2 fixes after this date. | Lê Quốc Hưng |
| **18/12/2026** | `v1.0` code freeze | Tag `v1.0.0-rc.1`; regression, E2E, and load tests run. | Nguyễn Thành Dự & Trần Nguyễn Công Chung |
| **20/12/2026** | Demo dry run #1 | Full D1–D10 run on staging, timed; defects logged in Jira. | All 5 members |
| **22/12/2026** | RC fix build (if needed) | Tag `v1.0.0-rc.2` with S1/S2 fixes only, approved by Tech Lead and QA Lead. | Mai Văn Hiển & Nguyễn Thành Dự |
| **23/12/2026** | Demo dry run #2 | Full D1–D10 run on the **primary and backup demo machines**, including one run in offline mode. | All 5 members |
| **24/12/2026** | Go/No-Go decision | PO and PM sign off the demonstrated RC; images exported for offline use. | Nguyễn Đức Duy & Lê Quốc Hưng |
| **25/12/2026** *(Est.)* | **PA5 Live Demo** | Demo of all 10 features; RC commit re-tagged `v1.0.0` after acceptance. | All 5 members |

**Contingency measures for the PA5 demo:**
1. **Last stable build:** The previous accepted tag (`v1.0.0-rc.N-1`, or `v0.8.0-beta.N` in the worst case) and its Docker images are kept ready; rollback means switching the image tags in `docker-compose.yml` and restarting the stack (target $\le 10$ min).
2. **Backup machine:** A second team laptop holds the same stack, loaded from images exported with `docker save` and the demo database snapshot, and is verified in dry run #2.
3. **If the LLM fails during the demo:** the demo runs on the **real LLM** (`LLM_MODE=live`). If the LLM fails mid-demo, the presenter (a) shows the AI error message and that the manual calendar is still usable (spec 031), then (b) switches to `LLM_MODE=mock` to present the rest of the flow, stating explicitly to the graders that the Mock LLM is in use. Nutrition data for demo recipes is pre-computed and stored in the database.
4. **Last resort:** A screen recording of dry run #2 covering D1–D10 is prepared in case both machines fail.

#### 4.4.8. Consistency Notes with Other Sections

| Topic | Other Section | How Section 4.4 Aligns |
| :--- | :--- | :--- |
| **CI timing** | Sec 3.1.2 places Docker/CI setup in Sprints 3–5. | Sprint 1–2 builds use documentation checks only (`markdownlint`, link check). Automated code CI starts with `Build v0.5`. |
| **Database schema** | Sec 4.3.3 places the full PostgreSQL schema and `pgvector` index in Sprint 4. | `Build v0.5` already contains the shared migrations `V001`–`V303` (including the `vector` extension and the `recipe_embeddings` HNSW index) and the feature 040 migrations `V401`–`V403`; `Build v0.8 Beta` fills and queries the embeddings, and the `V5xx` migrations (community, collections, admin) arrive with the features that need them. |
| **AI mode switch** | Sec 3.2.1 (`RSK-02`), 4.4.2, 4.4.4, 4.4.5 and 4.4.7 call it `LLM_MODE`. | The repository implements the same switch as `WIKICOOK_AI_MODE` (property `wikicook.ai.mode`, values `live` / `mock` / `offline`); `LLM_MODE` in this plan refers to that variable. |
| **Sprint 3 dates** | Sec 2.3, 4.1.2, 4.1.3 (M6) and 4.3.4. | `Build v0.5` is tagged on 05/11/2026, the same day all Sprint 3 work is done; the Moodle deadline is 00:00 on 08/11/2026 and 06–07/11 is blocker-fix buffer only. |
| **Coverage target** | Sec 2.3 and milestone M8 set $\ge 70\%$ coverage in Sprint 5. | `v0.8 Beta`: line and branch $\ge 70\%$ for implemented modules only; `v1.0 RC`: line and branch $\ge 70\%$ across all backend business logic, matching M8 and Vision NFR-MNT-01/02. |
| **Demo scope** | `RSK-03` requires only Must-have modules for the PA5 demo. | `v1.0 RC` commits to demonstrating all 10 features; Must-have F-01–F-05 is the minimum Go condition (Sec 4.4.5), so `RSK-03` remains the fallback, not the target. |

---

## 5. PROJECT MONITORING, CONTROL & SUPPORTING PROCESS PLANS
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Lê Quốc Hưng (LqHung06)*

### 5.1. Requirements Management & Spec-Driven Workflow
Requirements for **WikiCook** are governed through a dual baseline consisting of the **Vision Document** (`docs/requirements/vision-document.md`) and **GitHub Spec Kit** artifacts (`src/constitution.md` and feature specifications under `specs/`):

1. **Spec-First Mandate:** In accordance with Principle I of the WikiCook Constitution (`v1.0.0`), no feature implementation or database migration may begin until its functional specification, user stories, edge cases, and acceptance criteria are formally documented and peer-reviewed.
2. **Traceability & Change Control:** Every functional module (`F-01` through `F-10`) and Non-Functional Requirement (`NFR`) is mapped directly to Jira Backlog items (`SCRUM-*`). Any proposed change to baseline requirements during Sprints 3–5 must be raised during a Scrum Standup or Sprint Planning session, evaluated for scope impact using the **MoSCoW** method, approved by at least 3 of 5 members, and committed via a documented Pull Request.

### 5.2. Reporting, Measurement & Scrum Ceremonies
To maintain continuous visibility into project health and individual velocity, the team executes a structured cadence of **four formal Scrum ceremonies** per Sprint and tracks quantitative Agile metrics:

| Scrum Ceremony / Report | Frequency & Timing | Purpose & Tracked Metrics | Output Artifact |
| :--- | :--- | :--- | :--- |
| **1. Sprint Planning** | Day 1 of Sprint (e.g., Oct 14, 2026 — 20:00) | Define Sprint Goal, decompose deliverables into granular single-assignee Jira tasks, estimate effort, and set due dates. | Jira Active Sprint Board & Meeting 1 Minutes |
| **2. Daily/Weekly Scrum (Standup 1)** | Mid-Sprint Early Check (e.g., Oct 17, 2026 — 20:30) | Synchronize initial draft progress across all 5 members using the standard 3 Scrum questions (*Done? To do? Blockers?*). | Meeting 2 Minutes in Sprint Report |
| **3. Daily/Weekly Scrum (Standup 2)** | Pre-Release Check (e.g., Oct 20, 2026 — 20:30) | Verify 100% draft completion, review peer-audit findings, and resolve formatting or integration bottlenecks. | Meeting 3 Minutes in Sprint Report |
| **4. Sprint Review & Retrospective** | Sprint Close (e.g., Oct 21, 2026 — 20:00) | Inspect completed deliverables against Acceptance Criteria, capture Jira 100% `DONE` evidence, and define action items for the next Sprint. | Meeting 4 Minutes & Retrospective Analysis |

**Key Project Metrics Collected Weekly:**
- **Task Completion Velocity:** Ratio of `Done` vs. `In Progress` and `To Do` tasks on the Jira board against target due dates.
- **Git Contribution Balance:** Commit frequency, lines authored/reviewed, and Pull Request turnaround time across all 5 member branches (`Hung`, `Duy`, `Hien`, `Chung`, `ThanhDu14`).
- **Defect & Audit Resolution Rate:** Number of Markdown formatting defects, broken links, Mermaid syntax warnings, or code test failures identified and closed during QA (`SCRUM-42`).

### 5.3. Configuration Management & Release Baselines
All source code, Spec Kit templates, Markdown documentation, visual assets, and exported PDFs are version-controlled in the private GitHub repository (`ThanhDu14/WikiCook`) under strict configuration management rules:

1. **Branching & Pull Request Policy:** The `main` branch is protected and represents the verified release baseline. Each member develops on an isolated branch (`Hung`, `Duy`, `Hien`, `Chung`, `ThanhDu14` or `feature/scrum-*`) and submits Pull Requests that require peer review before merging.
2. **Commit Message Standard:** All commits strictly follow conventional prefixes (`feat:`, `fix:`, `docs:`, `style:`, `refactor:`) referencing the corresponding Jira issue key where applicable.
3. **Submission Baseline Packaging:** At the end of each Sprint (48 hours prior to the Moodle deadline), the DevOps Lead and Project Manager freeze the `main` branch, export the full commit graph (`docs/management/git-log.txt`), compile all Markdown files to `.pdf`, and archive both `.md` and `.pdf` versions alongside `src/` into `PA[X]-Group05.zip`.

### 5.4. Quality Assurance & Definition of Done (DoD)
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed & Approved by: Lê Quốc Hưng (LqHung06) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

No Jira task in Sprint 2 or subsequent sprints may be transitioned to the **DONE** column until it satisfies all applicable criteria in the team's **Definition of Done (DoD)**:

| DoD Gate | Verification Criteria | Responsible Verifier |
| :--- | :--- | :--- |
| **1. Content & Scope Completeness** | The deliverable fulfills 100% of the prompt guidelines in `PA2-2026.pdf` and its assigned Jira Acceptance Criteria with zero placeholder text (`TBD` or `Lorem Ipsum`). | Assigned Task Author |
| **2. Academic English & Clarity** | Written in clear, professional US English with consistent domain terminology and zero grammatical or typographical errors. | Designated Peer Reviewer |
| **3. Three-Tier Header Metadata** | Every section (`##`, and every `###` subsection revised in a later Sprint) immediately includes the standardized attribution line: `*Performed by: [Author] \| Reviewed by: [Reviewer] \| Edited by: [Editor]*`. The editor is the one named on the Jira task of the revision; Lê Quốc Hưng (LqHung06), as Chief Editor, is the default when the task names none. | QA Lead (`SCRUM-42`) |
| **4. Markdown & Mermaid Integrity** | All Markdown tables align cleanly, relative image paths resolve properly, and all Mermaid diagrams render without syntax errors or clipping in both GitHub and PDF outputs. | QA Lead & DevOps Lead |
| **5. AI Academic Integrity Compliance** | Any AI assistance used during drafting or diagramming is logged in the Sprint Report Appendix (`SCRUM-41`) with exact timestamps, prompts, revisions, and screenshot proofs. | All 5 Members & QA Lead |
| **6. Version Control & Jira Sync** | Changes are committed to the member's Git branch following conventional commit rules, merged into `main` via approved PR, and the corresponding Jira issue status is updated with accurate timestamps. | DevOps Lead & Scrum Master |

---

## APPENDICES
*Performed by: Mai Văn Hiển (MaiHien3507), Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Lê Quốc Hưng (LqHung06) | Edited by: Lê Quốc Hưng (LqHung06)*

### Appendix A. Sprint 02 Task Cross-Check Audit against Live Jira Board

| # | Jira Issue Key | Summary Title Matches Jira Board | Assigned Owner | Target Due Date | Document Section Reference | Audit Status |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| 1 | **`SCRUM-27`** | `[Ceremony] Organize Sprint 2 Planning & Establish Jira Backlog` | Lê Quốc Hưng | 15/10/2026 | Section 4.2.2 (A) & Sprint Report Sec 2.1 | **Verified (DONE)** |
| 2 | **`SCRUM-28`** | `[Project-Plan] Draft Project Overview, Scope & Org Structure (Sec 1-3.1)` | Lê Quốc Hưng | 16/10/2026 | Section 1, 2, 3.1 & Section 5 | **Verified (DONE)** |
| 3 | **`SCRUM-29`** | `[Project-Plan] Develop 5-Sprint Scrum Roadmap & Sprint 2 Schedule (Sec 4.1 - 4.3)` | Mai Văn Hiển | 18/10/2026 | Section 4.1, 4.2 & 4.3 | **Verified (DONE)** |
| 4 | **`SCRUM-30`** | `[Project-Plan] Identify Risks & Formulate Risk Management Matrix (Sec 3.2)` | Nguyễn Thành Dự | 17/10/2026 | Section 3.2 | **Verified (DONE)** |
| 5 | **`SCRUM-32`** | `[Vision] Finalize Problem Statement & Product Position Statement (Sec 1-2)` | Nguyễn Đức Duy | 16/10/2026 | Vision Doc Section 1–2 | **Verified (DONE)** |
| 6 | **`SCRUM-33`** | `[Vision] Detail Stakeholders, User Personas & Competitors (Sec 3-4)` | Nguyễn Đức Duy | 17/10/2026 | Vision Doc Section 3–4 | **Verified (DONE)** |
| 7 | **`SCRUM-34`** | `[Vision] Author 10 Core Product Features in 3-5 Sentence Paragraphs (Sec 5)` | Nguyễn Đức Duy | 18/10/2026 | Vision Doc Section 5 | **Verified (DONE)** |
| 8 | **`SCRUM-35`** | `[Vision] Design 2 Mermaid User Workflow Diagrams (Sec 6)` | Nguyễn Đức Duy | 18/10/2026 | Vision Doc Section 6 | **Verified (DONE)** |
| 9 | **`SCRUM-36`** | `[Vision] Formulate Quantifiable Non-Functional Requirements Table (Sec 7)` | Mai Văn Hiển | 18/10/2026 | Vision Doc Section 7 | **Verified (DONE)** |
| 10 | **`SCRUM-37`** | `[Spec-Kit] Synchronize Spec Kit Artifacts into WikiCook/src/` | Trần Nguyễn Công Chung | 16/10/2026 | `WikiCook/src/` & `src/README.md` | **Verified (DONE)** |
| 11 | **`SCRUM-38`** | `[Spec-Kit] Complete Spec Kit Training & Compile 5-Member Evidence Log` | Trần Nguyễn Công Chung | 18/10/2026 | `docs/management/spec-kit-training-log.md` | **Verified (DONE)** |
| 12 | **`SCRUM-39`** | `[Ceremony] Conduct & Document 2 Weekly Scrum Meetings (Standups 1 & 2)` | Lê Quốc Hưng | 20/10/2026 | Sprint Report Sec 2.2 & 2.3 | **Verified (DONE)** |
| 13 | **`SCRUM-40`** | `[Ceremony] Conduct Sprint 2 Review & Retrospective Meeting` | Lê Quốc Hưng | 21/10/2026 | Sprint Report Sec 2.4 & Sec 5 | **Verified (DONE)** |
| 14 | **`SCRUM-41`** | `[Compliance] Compile AI Usage Declaration Appendix (AI Usage Notes)` | Trần Nguyễn Công Chung | 20/10/2026 | Sprint Report Section 4 | **Verified (DONE)** |
| 15 | **`SCRUM-42`** | `[QA] Cross-Audit Documentation Quality, 3-Tier Metadata & Markdown` | Trần Nguyễn Công Chung | 20/10/2026 | Repository-wide across `docs/` | **Verified (DONE)** |
| 16 | **`SCRUM-43`** | `[DevOps] Manage GitHub Flow, Merge PRs to main & Export Commit Log` | Nguyễn Thành Dự | 21/10/2026 | `docs/management/git-log.txt` | **Verified (DONE)** |
| 17 | **`SCRUM-44`** | `[DevOps] Convert Markdown to PDF, Package PA2-Group05.zip & Submit` | Nguyễn Thành Dự | 22/10/2026 | Final `PA2-Group05.zip` on Moodle | **Verified (DONE)** |
| 18 | **`SCRUM-45`** | `[Project-Plan] Design Software Packaging & Release Build Plan (Sec 4.4)` | Mai Văn Hiển | 18/10/2026 | Section 4.4 | **Verified (DONE)** |

> *Audit Note:* Confirmed that `SCRUM-31` is not present on the Jira board; total active Sprint 02 scope consists of exactly 18 tasks matching the live board order.

### Appendix B. Master Document Revision History
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed & Approved by: Lê Quốc Hưng (LqHung06) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Revision | Date | Contributing Author(s) | Reviewer / Sign-off | Description of Modifications |
| :---: | :---: | :--- | :--- | :--- |
| **`v0.1`** | 14/10/2026 | Mai Văn Hiển & Lê Quốc Hưng | Lê Quốc Hưng | Initialized document skeleton and proposed 5-Sprint Scrum roadmap. |
| **`v0.5`** | 15/10/2026 | Lê Quốc Hưng (`LqHung06`) | Nguyễn Thành Dự | Completed Section 1 (Intro), Section 2 (Overview), Section 3.1 (Org & RACI), and Section 5 (DoD) under `SCRUM-28`. |
| **`v0.8`** | 16/10/2026 | Mai Văn Hiển (`MaiHien3507`) | Lê Quốc Hưng | Completed Section 4.1 (5-Sprint Roadmap), Section 4.2 (Sprint 2 Breakdown), and Section 4.3 (Schedule & Prelim Backlog) under `SCRUM-29`. |
| **`v1.0`** | 16/10/2026 | Nguyễn Thành Dự & Mai Văn Hiển | Lê Quốc Hưng (Chief Editor) | Integrated Section 3.2 Risk Management Matrix (`SCRUM-30`) and Section 4.4 Software Build Plan (`SCRUM-45`); resolved duplicate draft sections into a unified, publication-ready baseline. |
| **`v1.1`** | 19/10/2026 | Mai Văn Hiển (`MaiHien3507`) | Lê Quốc Hưng | Revised Section 4.4 (`SCRUM-45`) to match spec 031 and Vision §7: removed the LLM 5 s timeout and SQL fallback, added AI latency/RAG metrics and branch coverage, and rewrote the demo contingency for LLM failure. |
| **`v1.2`** | 19/10/2026 | Lê Quốc Hưng (`LqHung06`) | Nguyễn Thành Dự | Aligned ASM-02, RSK-02, and Sec 4.3.3 with Spec 031 and Constitution: removed obsolete deterministic/SQL fallback references; reaffirmed explicit AI error reporting with independent manual planning resilience. |
| **`v1.3`** | 22/10/2026 | Trần Nguyễn Công Chung & Lê Quốc Hưng | Lê Quốc Hưng | Final Sprint 02 Audit & Close: Synchronized Appendix A task audit statuses and Table 2.2 deliverables to 100% Verified (DONE) across all 18 tasks matching the live Jira Board and Sprint 02 Report. |
| **`v1.4`** | 24/10/2026 | Nguyễn Thành Dự (`ThanhDu14`) | Lê Quốc Hưng | Sprint 02 close-out: corrected group number to Group 05, synchronized statuses in Section 2.3, the Sprint 2 Gantt chart and Appendix A with the final Jira board, and translated Jira task titles into English. |
| **`v2.0-draft`** | 04/11/2026 | Mai Văn Hiển (`MaiHien3507`) | Lê Quốc Hưng — approved 06/11/2026 (editor: Nguyễn Đức Duy) | PA3 draft revision (`SCRUM-59`): Sprint 3 moved to the real milestones (done by 05/11/2026, Moodle deadline 00:00 on 08/11/2026, replacing 13/11); `Build v0.5` scope, date and gate aligned with the repository; risks `RSK-S3-01`–`RSK-S3-03`; new Sec 4.3.4; per-subsection attribution lines. Based on a consistency audit because no TA feedback was available; see `Changes.md`, section A. |
| **`v2.0`** | 06/11/2026 | Mai Văn Hiển (`MaiHien3507`) | Lê Quốc Hưng — approved 06/11/2026 (editor: Nguyễn Đức Duy) | PA3 final revision (`SCRUM-67`): cross-checked with Vision `v2.0`, the Use-Case Model (10 features, 64 use cases) and the Sprint 03 Report; `Build v0.5` scope, gate, integration roadmap and environments corrected against `main` (Flyway `V001`–`V303` and `V401`–`V403`, in-process Mock LLM, CI steps, JaCoCo rule, health endpoint); Sprint 3 timeline task IDs aligned with the Jira due dates; ASM-03 and Sec 1.2 record that no TA feedback was received; attribution lines added to every subsection revised in PA3. Finalised on 06/11, one day after the `SCRUM-67` due date; see `Changes.md`, section A. |
| **`v2.1-draft`** | 05/12/2026 | Lê Quốc Hưng (`LqHung06`) | Trần Nguyễn Công Chung (pending) | Added the PA5 schedule, ten-group evidence matrix, RC plan and risks in Section 6. Final retrospective and acceptance remain pending. |
| **`v2.2-draft`** | 09/12/2026 | Lê Quốc Hưng (`LqHung06`), with Codex assistance | Nguyễn Thành Dự & Trần Nguyễn Công Chung (PR #165, merged `fd05e02` on 13/12/2026) | Added the Section 7 snapshot at `4fc9622` covering Jira, PRs, merged fixes, pending retests and risks. Preserved Sections 1–6 and meeting history. No 11/12 Review or Retrospective outcome or final RC/ZIP approval was recorded. |
| **`v2.3-draft`** | 14/12/2026 | Lê Quốc Hưng (`LqHung06`), with Antigravity assistance | Trần Nguyễn Công Chung (pending) | Added Section 8 on `main @ 4ff7481` reflecting all ten merged feature groups, post-09/12 PRs (#119–#181), actual 11/12 Review/Retrospective record, RC/package/CI readiness, 5-sprint risk posture and remaining closeout gates. Preserved Sections 1–7 verbatim. |
| **`v2.4-draft`** | 16/12/2026 | Lê Quốc Hưng (`LqHung06`) with Codex | Trần Nguyễn Công Chung (pending) | Added a dated Section 8 follow-up on SCRUM-125 and pre-RC checks. |
| **`v2.5-draft`** | 18/12/2026 | Lê Quốc Hưng with Codex | Trần Nguyễn Công Chung (pending) | Section 9 and RC acceptance checklist. |
| **`v2.6-draft`** | 20/12/2026 | Codex for Lê Quốc Hưng | Trần Nguyễn Công Chung (pending) | Section 10, pre-RC verification. |


## 6. PA5 Operating Plan and Closeout Draft (SCRUM-115)
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06)*

Snapshot refreshed: 07/12/2026 (ICT), `main @ 209e376`; initial draft was prepared on 05/12. Sources: GitHub merge ancestry and open PRs, live Jira Sprint 38 plus SCRUM-92 children, and the confirmed [Sprint 05 minutes](reports/sprint-05/sprint-05-report.md). Jira statuses and merged code are separate evidence: SCRUM-91 and Hưng’s reconciliation child SCRUM-127 were closed after scoped DoD checks on 07/12; parent SCRUM-92 remains In Progress. SCRUM-93 remains To Do despite its merged PR. Owners must reconcile board status with full acceptance criteria. No final RC tag was found in the fetched tag inventory.

### 6.1. Current Schedule and Release Controls
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06)*

The team targets all ten functional groups. Jira dates are planning estimates; delay requires team agreement. Official Moodle deadline, demo date and the 130/160-point discrepancy remain awaiting TA confirmation. The internal target dates below do not assert an official course deadline. Jira Sprint 38's scheduled end remains 11/12, 15:11 ICT per Planning; PM must confirm or extend it before closeout work through 13/12.

| Checkpoint | Actual record or planned date (ICT) | Owner / acceptance evidence |
| --- | --- | --- |
| Planning | Held 01/12, 18:01–19:23; #124 merged 05/12 | Hưng; confirmed minutes |
| Contract agreement / Standup 01 | Held 03/12, 19:30–21:00; #133 merged 05/12 | All five; 060/080/090 principles and PENDING agreed; detailed handoffs remain open |
| Integration Day | Planned 06/12 | Duy/Chung/Dự; clean-data submission, moderation, search/detail and dependent flows; record SHA/results |
| Standup 02 / Code Freeze | Planned 08/12, 22:00 / 23:59 | Hưng and team; confirm actual readiness, bugs, test progress and any approved exceptions |
| rc.1 / Bug Bash | Planned 09/12; Bug Bash 20:00–22:00 | Dự tags the accepted main SHA; Chung coordinates cross-testing |
| Rehearsal 1 | Planned 10/12 | Duy; timed demo and ticketed defects |
| Review / Retrospective / package dry run | Planned 11/12; meeting 20:00 | Hưng/Chung/Dự; actual findings, Jira evidence and package QA |
| Rehearsal 2 / QA | Planned 12/12 | Duy/Chung; use the intended submission package |
| Internal packaging target | 12–13/12 | Dự; all Markdown/PDF, code, Spec Kit/mirror, logs, test/reflection evidence |
| Rehearsal 3 / official demo | Date awaiting course announcement | All five; actual demo machine and final accepted RC |

### 6.2. Ten-Group Delivery Evidence
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06)*

This is an evidence matrix, not a percentage of completed features. A merged slice does not certify a whole group. No unmerged PR is described as deployed on main.

| Group | On main at snapshot | Remaining delivery / acceptance | Responsible issues |
| --- | --- | --- | --- |
| 010/011 | PA4 auth/profile; CSP #137 and suspension expiry #138; password/deletion pieces also present via the branch history | Email-link delta/spec updates #135/#136 still need Q22 stub correction and review; Cooksnap cleanup owner handoff; collection-dependent deletion acceptance | SCRUM-100; Hiển, review Hưng |
| 020 | Search/home from PA4 | Search → real recipe detail and post-publication reindex smoke; no final RC result | SCRUM-101/105; Dự/Hiển |
| 030/031 | Manual/AI planning baseline plus #145 offline/cancel/suggestions; #127 reviewed cases/fixtures merged | Early execution: 11 Pass / 3 Blocked, evidence [#146](https://github.com/ThanhDu14/WikiCook/pull/146), review Dự; live configuration pending Hưng, date case and RC replay still required | SCRUM-103/108; Hưng/Chung |
| 040 | Shopping-list US1/US2 plus local checklist baseline | Real meal-plan import and remaining backend criteria; split #119 | SCRUM-101/108; Dự/Chung |
| 050 | Independent Cooking Mode implementation | Device/Wake Lock/timer/voice fallbacks and reviewed manual execution on RC | SCRUM-106; Chung, review Hưng |
| 060 | Backend #129 and frontend #128 merged | Main 209e376 real-API Chromium editor journey passed 1/1; evidence [#147](https://github.com/ThanhDu14/WikiCook/pull/147), review Duy; final RC, published-reader/revision/step-photo checks remain | SCRUM-93/94; Duy/Hưng |
| 070 | PA4 review/Cooksnap baseline and media fix | Cross-module moderation, account-deletion semantics confirmation, image persistence regression | SCRUM-95/100/107; Chung/Hiển/Dự |
| 080 | No collection implementation on main | #134 open, review Dự; integrate save/reopen/private collections and verify deletion cascade | SCRUM-99; Hiển |
| 090 | V303/spec baseline; no nutrition feature package on main | PR #143 revised US1–US7 needs changes: enqueue after commit and await allergen data in test; final integration/accuracy checks remain | SCRUM-97/98/105; Dự/Hiển |
| 100 | Admin moderation #123 merged 06/12 | #132 smoke script still needs changes; final clean/upgrade/RBAC and publish/search tests | SCRUM-95/96; Chung/Duy |

### 6.3. RC Build, Test and Packaging Plan
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06)*

`v1.0.0-rc.1` is a planned tag for 09/12, not an existing release. Dự creates annotated tags on accepted main SHAs and records matching image IDs/digests, database migrations, seed version, environment, AI mode and outstanding issues. Further RCs contain reviewed fixes after Code Freeze; do not silently add scope or overwrite a tag.

- Before tagging: merge the required reviewed slices, pass CI, start Compose with clean data, verify upgrade migrations and all demo handoffs. Use real current roles (Guest, Member, Contributor, Moderator, Administrator), with separate accounts per scenario.
- Part A: builder review before manual execution; at least five core use cases with ten cases each, plus AI correctness and 090 verification. Record date, SHA/tag, fixture, mode, actual result and Bug key for every failure. A test-case document merge alone is not execution evidence.
- The clean-data stack currently consists of backend app, PostgreSQL/pgvector and Mailpit with frontend nginx; there is no Redis service in the checked Compose files. Java 21 and Node 22+ follow current build configuration. Choose mock/live/offline AI explicitly; mark prepared fallback data as such during demos.
- Readiness requires the full ten-group acceptance scope, not only the old Must subset. Keep performance/accessibility/device requirements marked unmeasured until their tests run. Do not infer coverage or latency from selected tests.
- Dự packages code without node_modules/target/dist/venv or runtime uploads, canonical specs plus matching src/specs, Markdown and rendered PDFs, git log, test plan/cases/execution/bugs/summary, AI report/logs and reflection. Chung audits the exact ZIP and SHA. Review mixed PDF paper sizes/crowded C4 labels; #126 merged on 06/12; final exports and ZIP audit remain pending.

### 6.4. Current Risk Register and Ownership
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06)*

| Risk | Evidence / impact | Owner and next mitigation | Closure evidence |
| --- | --- | --- | --- |
| R5-01 Integration incomplete | 080/090 not merged; 100 merged but final cross-module acceptance absent; detail/import still #119 | Hiển/Dự/Chung/Duy: deliver reviewed slices, then verify complete handoffs | Main SHA + clean Compose results |
| R5-02 Board does not reflect merges | SCRUM-93/104 still To Do, reconciliation children partly To Do | Hưng coordinates owners; reconcile statuses without closing incomplete acceptance | Jira read-back + PR/test evidence |
| R5-03 Manual testing evidence incomplete | #127 approved/merged; early main execution 11 Pass / 3 Blocked in #146, pending review; live/date gates and final RC remain | Chung/Hưng/Dự: review cases, prepare controlled fixtures, run suitable builds and repeat on RC | Execution log, Bug/retest links |
| R5-04 False-green verification / stale submission artifacts | Q22 Python stub still flaky in #135/#136; #132 script finding pending. Prior mirror/upload issues are resolved on branches, not yet on main | Hiển/Duy: fix exit behavior and mirror/clean-source issues; assigned reviewers recheck | Negative-run proof, mirror equality, clean tree |
| R5-05 AI/provider availability and correctness | Live quota/provider and nutrition outcomes not accepted on RC | Dự/Hiển: synthetic data, quota check, constrained outputs and disclosed fallback | Redacted live evidence + timeout/quota tests |
| R5-06 Schedule/official dates unresolved | Sprint ends before planned closeout; TA answers outstanding | Hưng/Duy: confirm official dates; record team-approved delays and sprint extension if needed | Actual TA answer and dated team decision |
| R5-07 Final reports/PDF/ZIP not accepted | Reflection, test report, AI summary and final package not yet on main | All owners: staged evidence collection, rehearsal and package audit | Chung QA of exact ZIP/tag |

### 6.5. Finalization Gates
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06)*

- [ ] Recheck the ten-group matrix against the final RC and close or explicitly disposition each gap.
- [ ] Record actual Sprint Review/Retrospective on 11/12; collect team and project-level Glad/Sad/Mad inputs without inventing meeting outcomes.
- [ ] Preserve historical PA1–PA4 dates/approvals; add dated current-state notes only where needed (see [management audit](reports/sprint-05/scrum-115-management-audit.md)).
- [ ] Capture actual Jira evidence and reconcile status with owner/acceptance, rather than treating every merged PR as a Done task.
- [ ] Confirm official course dates, final execution/bug results, remaining NFR measurements and RC/package identity.
- [ ] Obtain Chung’s review before labeling this plan final.

## 7. PA5 Current Status and Outstanding Acceptance — 09/12/2026 (SCRUM-115)
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending this update | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

> **Status as of 09/12/2026.** The queue and file availability below reflect `main` at `4fc9622`. By the branch sync at `ea2470a`, #163, #134, #166, #161, #151, #149 (AI usage report), #153, #119, #164, #168 and #169 had merged. By `2497a01`, `main` also included #167 and #158. The original PR statuses and counts below are retained for that earlier date.

On 09/12/2026, **v2.2-draft** superseded Section 6 for progress reporting. Sections 1–6, the 05–07/12 snapshots, earlier approvals and planned dates remain historical records. This update is not a Sprint Review/Retrospective, a Code Freeze declaration or a final release approval. No meeting outcome for **11/12/2026** is recorded.

### 7.1. Snapshot, Sources and Evidence Boundaries
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

- Application baseline: [main `4fc9622464831208b423b7f9aecd594978723aa3`](https://github.com/ThanhDu14/WikiCook/commit/4fc9622464831208b423b7f9aecd594978723aa3), including [#157](https://github.com/ThanhDu14/WikiCook/pull/157). GitHub merges/open PRs, remote tags and Jira were read on 09/12; no new runtime test was run while editing these management documents.
- Jira read-back: `project = SCRUM AND key >= SCRUM-91 ORDER BY key ASC`, all **44** returned issues through SCRUM-134, no next page. The **27 original planned issues** SCRUM-91–117 are **2 Done / 8 In Progress / 7 In Review / 10 To Do**. Six retrospective issues, five reconciliation children and six Bugs are separate populations; these counts are not a feature-completion percentage.
- [#146](https://github.com/ThanhDu14/WikiCook/pull/146), head `7316a97`, and [#164](https://github.com/ThanhDu14/WikiCook/pull/164), head `d41b589`, are open with successful frontend CI, awaiting Dự and Duy respectively. Their evidence is reviewable off-main, not merged acceptance. Other current gaps are detailed in the [09/12 management audit](reports/sprint-05/scrum-115-management-audit.md#current-state-follow-up--09122026).
- Existing runtime evidence was produced in the cited runs by its recorded testers/Codex automation. This source review does not convert those results into Hưng's independent manual testing or a fresh execution on this branch.

### 7.2. Ten-Group Delivery and Acceptance Matrix
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

| Group | Verified delivery / evidence at this snapshot | Remaining work and owner |
| --- | --- | --- |
| 010/011 | [#135](https://github.com/ThanhDu14/WikiCook/pull/135) and [#136](https://github.com/ThanhDu14/WikiCook/pull/136) merged 08/12; Jira SCRUM-100 is Done. The old Q22/review/mirror merge blockers in Section 6 are historical. | SCRUM-130–134 remain To Do on Jira, with no new retest claimed here. [#163](https://github.com/ThanhDu14/WikiCook/pull/163) changes Cooksnap retention in spec 011 but is still Request changes; main still deletes those photos during account deletion. Hiển/Chung address the policy/code/test handoff, reviewed by Hưng. Collection-dependent/final RC checks remain separate. |
| 020 | Existing search/home plus the published recipe read API used by merged 060/050 integration. | Full public Recipe Detail and search → detail handoff are not established by an API read alone. [#119](https://github.com/ThanhDu14/WikiCook/pull/119) remains Draft/conflicting; [#161](https://github.com/ThanhDu14/WikiCook/pull/161) search/090 test evidence is open. Dự/Hiển, with assigned reviewers Duy/Dự. |
| 030/031 | Existing planners, merged #145 and reviewed cases #127. Historical 07/12 execution on `209e376` remains 11 Pass / 3 Blocked in #146. | Separate 09/12 case 04 on `4fc9622` + controlled clock passes with built-in mock/AUTO fallback; #146 awaits Dự. Cases 02/14 still need Hưng's authorized live configuration/quota; accepted-RC replay remains. Do not combine runs into a single-build total. |
| 040 | Existing backend shopping-list slice and frontend/manual/local checklist delivery. | Meal-plan import/detail work in #119 is not merged. Dự/Duy/Hưng/Chung verify their owned remaining criteria and integrated import on an accepted RC; documentary reconciliation does not close the entire feature. |
| 050 | [#150](https://github.com/ThanhDu14/WikiCook/pull/150) merged 08/12: Cooking Mode reads the 060 recipe API. The independent/static-reader-only statement in Section 6 is superseded for this delivery. | [#159](https://github.com/ThanhDu14/WikiCook/pull/159) test design remains Request changes/conflicting. Chung fixes reproducible setup/expected results/incomplete-recipe coverage; Hưng reviews. Physical-device, Wake Lock, speech/noise and reference-clock timer acceptance remain unmeasured here. |
| 060 | Backend #129, wizard #128 and acceptance #147 merged. [#154](https://github.com/ThanhDu14/WikiCook/pull/154) / [#156](https://github.com/ThanhDu14/WikiCook/pull/156) reconcile Spec Kit/coverage-rule evidence. #164 retests main `4fc9622`. | Duy reviews #164. Shared 060 tasks, additional recovery/auth branches, full public detail/reader reuse, published-recipe revision/step-photo criteria and final RC/upgrade acceptance remain open; six browser checks are not whole-feature sign-off. |
| 070 | Existing reviews/Cooksnap delivery and moderation integration; V501 has nullable authors with SET NULL. | [#144](https://github.com/ThanhDu14/WikiCook/pull/144) test evidence and [#160](https://github.com/ThanhDu14/WikiCook/pull/160) backend reconciliation are conflicting. SCRUM-130 concerns an unverified user posting a review with photos. Chung/Dự/Hiển settle account-deletion retention and verify actual photos/anonymous rendering without treating unmerged #163 as code. |
| 080 | [#134](https://github.com/ThanhDu14/WikiCook/pull/134) has successful CI and no merge conflict; SCRUM-99 is In Review. | Still unmerged, awaiting Dự. Hiển owns collections implementation/acceptance, real detail integration and deletion cascade; no 080 runtime delivery on main is claimed. |
| 090 | [#143](https://github.com/ThanhDu14/WikiCook/pull/143) remains unmerged, Request changes and conflicting. | Dự fixes the before-commit recalculation handoff and asynchronous allergen test, then requests re-review by Hưng/Chung as appropriate. Hiển's verification in #161 remains reviewable work; no live accuracy or nutrition delivery on main is claimed. |
| 100 | [#132](https://github.com/ThanhDu14/WikiCook/pull/132) merged 08/12; #157 merged 09/12 fixes the recipe-media prefix. #164 reports 39/39 smoke checks, including F04 HTTP 200. | Duy reviews new evidence; Chung owns SCRUM-129 disposition (still To Do). Earlier F04=401 evidence stays historical; final clean/upgrade/RBAC, remaining visual screens and complete search/detail handoffs are not certified by this scoped retest. |

### 7.3. Test Evidence, Jira and Release Gates
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

| Item | Current evidence | Required next acceptance |
| --- | --- | --- |
| SCRUM-94 retest | [#164 report at `d41b589`](https://github.com/ThanhDu14/WikiCook/blob/d41b5896f896187defc2a2ce1917a2f90a591ae1/docs/test/scrum-94-retest-2026-12-09.md): 6/6 browser journeys (four real API, two fake HTTP), 39/39 supporting Admin smoke checks, cover persistence across app restart. | Duy's review and remaining applicable DoD/RC criteria. Phone result is a 360 px Chromium viewport, not a physical-device test. SCRUM-94 stays In Review. |
| SCRUM-103 retest | [#146 case 04 at `7316a97`](https://github.com/ThanhDu14/WikiCook/blob/7316a97318084cc3797dd2f2fd322ccec36f5a77/docs/test/scrum-103-case04-2026-12-09.md): 11:00 ICT Wednesday fixed backend/browser clock; 14 eligible slots; two Wednesday lunch/dinner items; previous-week entry absent. | Dự's review. Actual output AUTO/AUTO_NO_AI from built-in mock is not live AI success. Preserve all 24 old artifacts and the old case 04 Blocked row; cases 02/14 and accepted RC remain pending. SCRUM-103 stays In Review. |
| Registration execution | [#152](https://github.com/ThanhDu14/WikiCook/pull/152) merged: dated run `d580fbb`, 18 Pass / 5 Fail / 1 Blocked in [test-cases.md §5](../test/test-cases.md). | Owners address SCRUM-130–134 and real prerequisites/retests. The ledger's label RC-1208 is not proof of an annotated remote RC tag or final package. This update reruns none of these cases. |
| Reconciliation | Parent SCRUM-92 In Progress; child SCRUM-127 Done; SCRUM-124/125/126/128 To Do despite merged slices and branch work. | Owner/reviewer checks of source/tasks/mirrors/AI logs before closure; no child is auto-closed from a PR merge. |
| Board/merge differences | SCRUM-93/96/104/111/113/117 remain To Do; related delivery/evidence exists in merged #129/#132/#152/#148/#155/#126, with broader DoD still separate. | Hưng coordinates an owner read-back; owners verify the complete task before transitions. SCRUM-129 remains To Do despite #157 and F04 retest; do not call the Jira Bug closed. No Jira field was edited in this document update. |
| Reports and package | Demo script [#148](https://github.com/ThanhDu14/WikiCook/pull/148) and Hưng's contribution draft [#142](https://github.com/ThanhDu14/WikiCook/pull/142) are merged. AI log normalization #155 is merged; final AI report #149, requirements #151 and architecture #162 are open. | Duy/Hiển/Chung finish their respective reports and reviewer checks. A merged draft is not a rehearsal, confirmed first-person handoff or final reflective report. |
| RC identity | Remote tag read-back found only `v0.8.0-beta.1`; no `v1.0.0-rc.*` tag was listed. PDF preparation #126 is merged. | Dự records the accepted main SHA, images, migrations, seed, AI mode and exact intended ZIP; Chung audits that ZIP. Final exports, clean/upgrade acceptance and measured NFRs remain pending. |

The [merged demo script](reports/sprint-05/scrum-111-demo-script.md) is at its actual path, not `docs/management/demo-script.md`. `docs/test/test-report.md`, `docs/ai_log/ai-usage-report.md` and `docs/management/reflective-report.md` were absent from this main tree. Open PRs/off-main work are not described as nonexistent.

### 7.4. Current Risks and Near-Term Actions
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

| Risk | 09/12 disposition and next action | Owner / closure evidence |
| --- | --- | --- |
| R5-01 Integration incomplete | 080/090 and full detail/import are still unmerged; API readers and core editor/Admin checks do not establish all ten groups. | Hiển/Dự/Duy/Chung: reviewed integration plus exact-RC execution. |
| R5-02 Board and source differ | SCRUM-100 is now Done; several task/Bug/child rows still lag merged slices or need wider acceptance. Preserve actual Jira states. | Hưng coordinates owner verification; assigned reviewer and full DoD before closure. |
| R5-03 Test evidence incomplete | Case 04 date setup is now exercised in open #146; live cases 02/14, final RC and #159/#144 case reviews remain. | Hưng/Chung/Dự: reviewed per-build results, real Bug/retest links and honest pending measurements. |
| R5-04 Verification/behavior gaps | Old Q22 merge blockers and old F04 failure are superseded by merged corrections and new scoped evidence, not erased. SCRUM-130–134 and #163's new policy/implementation split are current risks. | Hiển/Chung/Duy: fixes, owner retests and coordinated policy/tasks/UI coverage; no false closure from green CI. |
| R5-05 AI availability/correctness | Hưng has not yet supplied the authorized live provider/quota configuration; 090 remains unmerged. | Hưng/Dự/Hiển: authorized configuration and redacted live correctness/privacy evidence; mock and fallback explicitly identified. |
| R5-06 Dates and meeting evidence | Standup 02 and Code Freeze were planned for 08/12, but actual meeting/decision fields remain unconfirmed; no new official deadline/demo/TA answer was supplied. | Hưng/Duy obtain real records/answers and record their actual confirmation dates; no backdated decision or invented deadline. |
| R5-07 Final release not accepted | Reflection, final AI/test summaries, accepted RC and intended ZIP are not complete on main. | All owners; Chung reviews this update and final exact-package QA. |

Keep the existing internal targets: rc.1/Bug Bash **09/12** (Bug Bash planned 20:00–22:00), rehearsal 1 **10/12**, Review/Retrospective and package dry run **11/12** (meeting planned 20:00), QA/rehearsal 2 **12/12**, internal packaging **12–13/12**, rehearsal 3 before the official demo once announced. These are plans, not recorded events or newly agreed dates. Jira's older scheduled sprint end needs live confirmation before extension/closeout; no sprint date was changed here.

- [ ] Record the actual Standup 02 logistics, member updates and Code Freeze decision if confirmed; retain blank fields until supplied.
- [ ] Refresh Hưng's 3–5-sentence contribution with dated evidence, then obtain his confirmation for handoff before 10/12; do not invent a completed handoff.
- [ ] Coordinate the outstanding owner/reviewer task, Bug and reconciliation checks without changing others' acceptance claims.
- [ ] Obtain reviews for #146/#164 and the remaining delivery PRs; recheck conditions after any merge.
- [ ] Record the real **11/12 Review/Retrospective only after it happens**, including attendance, Glad/Sad/Mad, decisions and actions from actual records. No such results are added here.
- [ ] Recheck final RC/ZIP identity, test results, NFR measurements, official dates and Chung's review before finalizing SCRUM-115.

---

## 8. PA5 Pre-RC Closeout Status — 14/12/2026 (SCRUM-115)
*Performed by: Lê Quốc Hưng (LqHung06), with Antigravity assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06), with Antigravity assistance*

This section updates Section 7 using **`main @ 4ff7481`** (after PR #181 merged on 14/12/2026) and verified GitHub PR/CI/tag read-backs. Sections 1–7 retain their historical snapshots without alteration. Jira was not queried live in this CLI session; workflow states referenced below come from the latest verified handover snapshot and remain subject to owner/reviewer verification before any Jira transition.

> **16/12/2026 follow-up by Lê Quốc Hưng with Codex, main `9153e21`.** [Sprint 05 Report §3.10](reports/sprint-05/sprint-05-report.md#310-search-shopping-and-reviews-reconciliation) records Hiển’s confirmation of SCRUM-125. Four of five SCRUM-92 subtasks are Done. Duy’s review of SCRUM-124 remains open. [#183](https://github.com/ThanhDu14/WikiCook/pull/183) merged the T030 decision. [#185](https://github.com/ThanhDu14/WikiCook/pull/185) addressed the countdown failure and [passed CI](https://github.com/ThanhDu14/WikiCook/actions/runs/49230137033). The earlier PR and CI snapshots below retain their original dates.
>
> **Outstanding work.** Chung’s review of §2.4, the plan and this audit remains pending. The test plan is now v2.1. The remote still has no `v1.0.0-rc.N` tag and `docs/test/test-report.md` is absent from this main revision. Keep live 031 cases 02 and 14, RC checks, rehearsals, packaging and final QA open until evidence is available.

> **15/12 reconciliation update.** [SCRUM-126](https://wikicook.atlassian.net/browse/SCRUM-126) is Done. Three of the five SCRUM-92 subtasks are now Done. [Sprint 05 Report §3.10](reports/sprint-05/sprint-05-report.md#310-search-shopping-and-reviews-reconciliation) records the current SCRUM-125 corrections in PR #184 and separates them from the earlier counts on main.

> **15/12 update, main `1207a0d`.** [#186](https://github.com/ThanhDu14/WikiCook/pull/186) and [#187](https://github.com/ThanhDu14/WikiCook/pull/187) merged. The local retest confirms anonymous Cooksnap retention. [Sprint 05 Report v0.18-draft, §3.9](reports/sprint-05/sprint-05-report.md#39-reconciliation-after-the-cooksnap-fix) supersedes the retention gap and 010/011 counts below. Duy’s SCRUM-124 confirmation remains pending. The 14/12 snapshot is preserved for comparison.

> **14/12 follow-up.** [#160](https://github.com/ThanhDu14/WikiCook/pull/160) merged at `4d97787`. This supersedes the #160 conflict and merge actions in the `4ff7481` snapshot below. The 070 count is now 76/80. See [Sprint 05 Report v0.17-draft, §3.8](reports/sprint-05/sprint-05-report.md#38-dated-reconciliation-follow-up--14122026-scrum-92) for the remaining Cooksnap discrepancy under [SCRUM-124](https://wikicook.atlassian.net/browse/SCRUM-124?focusedCommentId=10080).

### 8.1. Actual Sprint 5 Schedule and Ceremony Record
*Performed by: Lê Quốc Hưng (LqHung06), with Antigravity assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06)*

| Checkpoint | Actual record or current status (ICT) | Evidence / owner |
| --- | --- | --- |
| Sprint 05 Planning (Meeting 1) | Held **01/12/2026, 18:01–19:23**, Google Meet, 5/5 present | Confirmed minutes in [Sprint 05 Report §2.1](reports/sprint-05/sprint-05-report.md#21-meeting-1--sprint-05-planning-scrum-91); PR #124 merged |
| Standup 01 (Meeting 2) | Held **03/12/2026, 19:30–21:00**, Google Meet, 5/5 present | Confirmed minutes in [§2.2](reports/sprint-05/sprint-05-report.md#22-meeting-2--standup-01-scrum-114--draft-minutes); PR #133 merged (`PENDING` and 060/080/090 principles recorded) |
| Standup 02 + Sprint 5 Review & Retrospective (Meetings 3 & 4) | Held in one shared call on **11/12/2026, 19:15–21:30**, Google Meet, 5/5 present; no fixed facilitator; each member took notes and Hưng consolidated | Recorded in [§2.3](reports/sprint-05/sprint-05-report.md#23-meeting-3--standup-02-scrum-114) and [§2.4](reports/sprint-05/sprint-05-report.md#24-meeting-4--sprint-5-review-and-retrospective-scrum-115) (PR #176 merged `2249b29`; Sprint 5 left open in Jira; Chung confirmation for §2.4 pending) |
| Clean-DB Compose smoke & media retest | Executed **13/12/2026** by Dự on `main @ 2249b29` (42/42 fresh, 39/39 post-reset; `WIKICOOK_AI_MODE=mock`) | [`docs/test/scrum-101-rc-compose-2026-12-13.md`](../test/scrum-101-rc-compose-2026-12-13.md) (PR #178) |
| PA5 Package & PDF Rehearsal | Executed **13/12/2026** by Dự on `main @ d23df10` (64/64 PDFs exported, `PA5-Group05.zip` = 33 MB, 3,282 files) | [`docs/management/reports/sprint-05/scrum-117-package-rehearsal.md`](reports/sprint-05/scrum-117-package-rehearsal.md) (PR #178) |
| Release Candidate tag (`v1.0.0-rc.N`) | **Not yet tagged** (remote tags list only `v0.8.0-beta.1`) | Dự (`SCRUM-101` / `SCRUM-117`) after open PA5 PRs merge and team agrees |
| Demo Rehearsals 1–3 | **Not yet executed**; demo script refreshed to integrated `main` on 13/12 | Duy (`SCRUM-111`), [`scrum-111-demo-script.md`](reports/sprint-05/scrum-111-demo-script.md) (PR #180 merged `cd83104`) |
| Final Test Report (`SCRUM-108`) & QA Audit (`SCRUM-116`) | **Pending** (`docs/test/test-report.md` absent from `main @ 4ff7481`) | Chung (`itzchugnn`) |
| Official course submission / demo date | Still subject to official course/TA announcement; internal Jira dates remain team planning estimates | Hưng / Duy |

### 8.2. Ten-Group Delivery and Acceptance Matrix (`main @ 4ff7481`)
*Performed by: Lê Quốc Hưng (LqHung06), with Antigravity assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06)*

All ten functional groups (`010`–`100`) are now merged on `main @ 4ff7481`, and all twelve `specs/` ↔ `src/specs/` feature trees have **0 mirror differences** on `main`. Merged source code does not replace final RC execution or peer acceptance.

| Group | Merged baseline on `main @ 4ff7481` | Mirror parity (`specs/` vs `src/specs/`) & Spec tasks | Remaining acceptance / closeout gate |
| --- | --- | --- | --- |
| `010` / `011` Auth & Profile | PA4 baseline + #135/#136/#137/#138/#139 (email-link re-auth, password/account closure, CSP, suspension expiry) + #163 (Cooksnap anonymisation policy) | 0 diff; `010`: 163/213, `011`: 123/157 | `SCRUM-100` Done; `SCRUM-124` (Hiển) needs current spec headers, explicit tracking of the 011 Cooksnap deletion mismatch (T098a/T098b) and Duy review; fix/verify flaky timer in `CheckEmailPage.test.tsx` observed on CI run `49097496010`; `SCRUM-104` / open auth Bugs (`SCRUM-131`–`134`) |
| `020` Search & Filter | PA4 baseline + #131 reconciliation + #143 calorie filter + #161 `UC-020-01` execution | 0 diff; `020`: 39/44 | `SCRUM-125` (Duy) Jira confirmation with Hiển; RC smoke on final tag |
| `030` / `031` Meal Planner & AI | PA4 baseline + #145 (US6/US7) + #127/#146 (`UC-031-01` 12/14 stub/clock passes) + #179 (`SCRUM-126` reconciliation) + #181 (`gemini-3.5-flash-lite` default + failure logging) | 0 diff; `030`: 117/120, `031`: 109/122 | `SCRUM-103` live cases `TC-UC-031-01-02` & `14` blocked pending authorized local `WIKICOOK_AI_API_KEY` + RC run; `SCRUM-126` awaiting Jira closure after Duy’s post-merge check |
| `040` Shopping List | PA4 baseline + #119 meal-plan import preview + #175 online checklist persistence fix + #125 (`SCRUM-127` Done) | 0 diff; `040`: 44/81 | RC re-verification of meal-plan import and checklist persistence |
| `050` Cooking Mode | PA4 frontend + #150 real API recipe reader + #159 (`SCRUM-106` 15 manual cases) + #125 (`SCRUM-127` Done) | 0 diff; `050`: 54/54 | RC manual execution and physical-device/Wake-Lock/voice boundary verification |
| `060` Recipe Editor & Detail | #129 BE + #128 FE + #119 Recipe Detail + #147/#164/#166/#168/#171–#175/#177 (T003/T004/T005/T021/T027/T030/T041) | 0 diff; `060`: 40/42 on `main` (**41/42** in open PR #183 for T030 Option A) | Merge PR #183 (Duy review); complete **T042** (Duy BE clean-DB quickstart §1–§3 + coverage on accepted RC) and RC browser verification before closing `SCRUM-94` |
| `070` Reviews & Cooksnap | PA4 baseline + #118/#120 + #119 unified media storage + #144 (`UC-070-01` cases) | 0 diff; `070`: 74/80 on `main` (76/80 in open PR #160) | Chung resolves 1-file conflict (`docs/ai_log/ai_log_chung.md`) in approved PR #160 (`SCRUM-128`); `SCRUM-130` Bug check |
| `080` Bookmarks & Collections | Merged in PR #134 (`SCRUM-99`) | 0 diff; `080`: 38/40 | RC end-to-end verification on final tag |
| `090` Nutrition & Allergens | Merged in PR #143 (`SCRUM-97`, after fixes for calorie filter clear and scraper import outbox `V506`) + #181 default LLM model `gemini-3.5-flash-lite` | 0 diff; `090`: 85/92 | Live Gemini nutrition estimation verification with authorized key; `SCRUM-97`/`98` RC acceptance |
| `100` Admin & Moderation | #123 + #132 (`SCRUM-96` UI integration) + #157 (`SCRUM-129` media URL prefix fix) + 42/42 Compose smoke (`2249b29`) | 0 diff; `100`: 85/85 | Final RC smoke & `SCRUM-129` QA verification by Chung |

### 8.3. Post-09/12 Merged PRs, Open PRs and RC Build Readiness
*Performed by: Lê Quốc Hưng (LqHung06), with Antigravity assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06)*

**Key PRs merged into `main` after the 09/12 snapshot (`4fc9622` → `4ff7481`):**
- Product & integration: **#119** (Recipe Detail & Shopping Import, unified media storage), **#134** (080 Bookmarks & Collections), **#143** (090 Nutrition & Allergens), **#150** (050 Cooking Mode API reader), **#166** (060 T021), **#168** (060 T030 recovery), **#171–#175** (060 T027/T003/T041/T004 + demo UI fixes & 040 shopping checklist persistence), **#177** (060 T005 Vietnamese strings), **#181** (Gemini default `gemini-3.5-flash-lite` + safe LLM failure logging).
- Testing, docs & governance: **#144** (070 manual test cases), **#146** (SCRUM-103 execution + case 04 clock), **#149** (AI Usage Report), **#151** (Requirements finalization), **#153** (Duy AI log), **#158** & **#170** (PA5 Test Plan v2.0 + review fixes), **#159** (SCRUM-106 Cooking Mode test cases), **#162** (Architecture, C4 & schema), **#164** (SCRUM-94 integration retest), **#165** (SCRUM-115 09/12 status), **#167** (Hưng contribution), **#169** (SCRUM-92 09/12 follow-up), **#176** (Standup 02 + Sprint 5 Review/Retrospective), **#178** (SCRUM-117 packaging script & SCRUM-101 Compose run), **#179** (SCRUM-126 030/031 reconciliation), **#180** (SCRUM-111 refreshed demo script + Duy contribution + AI log 36).

**Open PRs as of 14/12/2026:**
- **#160** (Chung, `SCRUM-128`): Approved by Duy, conflicting on `docs/ai_log/ai_log_chung.md` only.
- **#182** (Hiển, `SCRUM-112`): PA5 Reflective Report (`docs/management/reflective-report.md` + `ai_log_hien.md`), awaiting Duy review.
- **#183** (Hưng, `SCRUM-94/T030`): T030 Option A checkpoint policy & RC checklist (41/42), awaiting Duy review.
- This PR (Hưng, `SCRUM-115` / `SCRUM-92`): final management closeout & reconciliation update, awaiting Chung review.

**Build, CI and RC status:**
- Latest `main` backend CI (`4ff7481`, run `49227427266`): **SUCCESS**.
- Latest `main` frontend CI (`ae989e48`, run `49097496010`): **FAILURE** — `1325/1326` tests passed; 1 failure in `src/features/auth/__tests__/CheckEmailPage.test.tsx` (`Unable to find an element with the text: /Gửi lại được sau 01:00/`, likely countdown timer race under CI load). Local Node `v22.23.4` verification on `4ff7481` for Recipe Editor/Detail/Reviews passed `269/269` (25 files), ESLint 0 errors / 4 pre-existing warnings, `tsc -b && vite build` passed. Full frontend CI must be confirmed green on the accepted RC tag.
- **Remote RC tag:** none yet (`v0.8.0-beta.1` only). Final `PA5-Group05.zip` must be rebuilt from the accepted RC tag after open PRs merge.

### 8.4. Post-5-Sprint Risk Register and Residual Actions
*Performed by: Lê Quốc Hưng (LqHung06), with Antigravity assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06)*

| Risk ID | Current status (14/12/2026) | Impact | Owner | Mitigation / closure evidence |
| --- | --- | --- | --- | --- |
| R5-01 Integration incomplete | **Mitigated on code (`10/10` groups merged)**; RC end-to-end sign-off still pending | High | Dự / Duy / Chung | Cut accepted RC tag after #160/#182/#183/SCRUM-115 merge; re-run clean Compose + 3 demo flows |
| R5-02 Board & reconciliation lag | **Open** — 12/12 mirrors match on `main`, but `SCRUM-124` (010/011 stale status headers), `SCRUM-128` (#160 conflict) and child Jira transitions remain open | Medium | Hưng (coord), Hiển / Duy / Dự / Chung | Resolve #160 conflict, refresh 010/011 status headers, verify each child DoD before closing `SCRUM-92` |
| R5-03 Test & CI gaps | **Open** — `SCRUM-103` live cases 02/14 blocked (no local live key); `docs/test/test-report.md` (`SCRUM-108`) not yet on `main`; frontend CI run `49097496010` had 1 failure in `CheckEmailPage.test.tsx` | High | Hưng / Chung / Hiển / Dự | Run live 031/090 with authorized key, stabilize/re-verify `CheckEmailPage.test.tsx`, merge `test-report.md` with Bug/retest links |
| R5-04 Package size & doc drift | **Open** — `scrum-117-package-rehearsal.md` produced 33 MB zip (Moodle limit may be 20 MB); `architecture.md` lines 204 & 927 still name `gemini-3.5-flash` | Medium | Dự / Hiển / Hưng / Chung | Confirm upload limit and trim/compress if needed; update model name in `architecture.md`; Chung executes `SCRUM-116` QA audit on final ZIP |
| R5-05 Demo readiness | **Open** — `scrum-111-demo-script.md` is refreshed (#180), but Rehearsals 1–3 have not been run and official demo date is unconfirmed | High | Duy / All 5 | Schedule and run timed rehearsals on the accepted RC; prepare fallback saved week and verified nutrition recipe |

### 8.5. Remaining Finalization Gates (`SCRUM-115`)
*Performed by: Lê Quốc Hưng (LqHung06), with Antigravity assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06)*

- [x] Record actual Standup 02, Sprint 5 Review and Sprint 5 / Whole-Project Retrospectives (11/12/2026) in [Sprint 05 Report §§2.3–2.4](reports/sprint-05/sprint-05-report.md#23-meeting-3--standup-02-scrum-114) (PR #176 merged; Chung review of §2.4 pending).
- [x] Merge Hưng's confirmed individual contribution (PR #167) and Duy's contribution + refreshed demo script (PR #180).
- [x] Merge final Requirements (#151), Architecture/C4/Schema (#162), AI Usage Report (#149), Test Plan (#158/#170) and packaging rehearsal (#178).
- [x] Capture the [Sprint 5 board and backlog](reports/sprint-05/sprint-05-report.md#13-jira-snapshot-on-14-december-2026) with actual timestamps (14/12/2026, 14:00–14:01 ICT).
- [ ] Merge open PRs (#160, #182, #183, and this PR), resolve `test-report.md` (`SCRUM-108`) and `SCRUM-103` live cases 02/14, and tag the accepted RC.
- [ ] Complete Rehearsals 1–3 (`SCRUM-111`), rebuild `PA5-Group05.zip` from the RC tag (`SCRUM-117`) and pass `SCRUM-116` QA Audit.
- [ ] Obtain Trần Nguyễn Công Chung's explicit approval of `SCRUM-115` (including §2.4, Project Plan v2.3+ and management audit) before moving `SCRUM-115` to Done.

## 9. Release readiness on 18 December 2026
*Performed by: Codex at the request of Lê Quốc Hưng (LqHung06) | Reviewed by: Trần Nguyễn Công Chung (pending for this draft) | Edited by: Codex*

**Decision — keep the build in pre-RC testing.** The latest remote tag is `v0.8.0-beta.1`. No `v1.0.0-rc.N` exists. [Chung](https://github.com/ThanhDu14/WikiCook/pull/184#pullrequestreview-6408825796) and [Duy](https://github.com/ThanhDu14/WikiCook/pull/184#pullrequestreview-6408909480) approved the preceding draft in [#184](https://github.com/ThanhDu14/WikiCook/pull/184). Its merge at [0975879](https://github.com/ThanhDu14/WikiCook/commit/09758790f28fe2f2ca7580bcb8c7fe1938f54fee) closed the review of that revision. [Sprint 05 Report §3.11](reports/sprint-05/sprint-05-report.md#311-reconciliation-on-18-december-2026) records the Jira outcome and the new review queue.

**Release dependencies.** At [0211428](https://github.com/ThanhDu14/WikiCook/commit/021142876b5a60c560bfdd348a96f193257b9e25), the use-case update [#194](https://github.com/ThanhDu14/WikiCook/pull/194) has merged. Check the verification-link failure on [#200](https://github.com/ThanhDu14/WikiCook/pull/200) before including the registration fixes. SCRUM-140 and SCRUM-141 are In Review. Verify both on the selected commit and review the demo changes in [#199](https://github.com/ThanhDu14/WikiCook/pull/199) after [#196](https://github.com/ThanhDu14/WikiCook/pull/196). Dự should check [#201](https://github.com/ThanhDu14/WikiCook/pull/201) before exporting release PDFs.

**Update on 19 December 2026.** [#196](https://github.com/ThanhDu14/WikiCook/pull/196), [#197](https://github.com/ThanhDu14/WikiCook/pull/197), [#198](https://github.com/ThanhDu14/WikiCook/pull/198), [#201](https://github.com/ThanhDu14/WikiCook/pull/201), [#202](https://github.com/ThanhDu14/WikiCook/pull/202) and [#203](https://github.com/ThanhDu14/WikiCook/pull/203) are now merged into `main`, and [#193](https://github.com/ThanhDu14/WikiCook/pull/193) has also merged. [#182](https://github.com/ThanhDu14/WikiCook/pull/182) is still waiting for Dự's §5.5. The statuses recorded above on 18 December stay unchanged. RC verification still needs the published tag.

**Build plan.** Dự owns [SCRUM-101](https://wikicook.atlassian.net/browse/SCRUM-101). Confirm the release scope and freeze, identify the exact commit including accepted fixes, verify the root Compose stack on a fresh database and an isolated PA4 upgrade, then publish the agreed tag and SHA. Hưng records results against that tag in the [RC checklist](../test/scrum-94-103-rc-checklist.md). For a subsequent fix, record the next tag, preserve the first outcome and repeat affected tests. Chung consolidates test results and open defects under [SCRUM-108](https://wikicook.atlassian.net/browse/SCRUM-108). Dự and Chung use the verified build for packaging and QA under [SCRUM-117](https://wikicook.atlassian.net/browse/SCRUM-117) and [SCRUM-116](https://wikicook.atlassian.net/browse/SCRUM-116).

| Group | Evidence available on 18 December | What to verify on the candidate |
| --- | --- | --- |
| 010 / 011 | [SCRUM-124](https://wikicook.atlassian.net/browse/SCRUM-124) closed the reconciliation. [SCRUM-100](https://wikicook.atlassian.net/browse/SCRUM-100) is Done. | Verify registration, sign-in, profile defaults and account isolation with synthetic members. |
| 020 | [#189](https://github.com/ThanhDu14/WikiCook/pull/189) merged search changes. [SCRUM-105](https://wikicook.atlassian.net/browse/SCRUM-105) is Done. | Check search after publication, profile filters and responsive results. |
| 030 / 031 | [SCRUM-126](https://wikicook.atlassian.net/browse/SCRUM-126) is Done. 12 of 14 early cases passed. [#196](https://github.com/ThanhDu14/WikiCook/pull/196) proposes stricter ingredient filtering. | Dự and Hưng confirm diet filtering and live cases 02 and 14. |
| 040 | [#196](https://github.com/ThanhDu14/WikiCook/pull/196) fixes the serving label and decimal storage on its branch. | Import 4.5 and 6 servings from a plan for 3, reload and compare quantities and the unchanged plan. |
| 050 | [SCRUM-106](https://wikicook.atlassian.net/browse/SCRUM-106) remains In Progress. | Chung records physical device, timer and wake-lock results separately from desktop smoke checks. |
| 060 | [#183](https://github.com/ThanhDu14/WikiCook/pull/183) settled draft retention. [#197](https://github.com/ThanhDu14/WikiCook/pull/197) contains pre-RC evidence. | Verify the browser journeys and obtain the backend T042 quickstart results. |
| 070 | [#190](https://github.com/ThanhDu14/WikiCook/pull/190) merged review validation changes. [SCRUM-107](https://wikicook.atlassian.net/browse/SCRUM-107) remains In Progress. | Check rating, Cooksnap, access control and removal from public results after moderation. |
| 080 | [SCRUM-99](https://wikicook.atlassian.net/browse/SCRUM-99) is Done. [#198](https://github.com/ThanhDu14/WikiCook/pull/198) reports four passing smoke checks. | Check bookmark persistence and archived recipes on the tagged build. |
| 090 | [#191](https://github.com/ThanhDu14/WikiCook/pull/191) merged the allergen warning fix. | Check warnings after reload and distinguish missing nutrition data from an estimate. |
| 100 | [#198](https://github.com/ThanhDu14/WikiCook/pull/198) reports five passing smoke checks and two additional findings. | Retest moderator counts and narrow admin tables against [SCRUM-138](https://wikicook.atlassian.net/browse/SCRUM-138) and [SCRUM-139](https://wikicook.atlassian.net/browse/SCRUM-139). |

**Residual risks after five sprints**

| Risk | Likelihood / impact | Owner and response |
| --- | --- | --- |
| A feature branch differs from the tagged build | Medium / High | Dự records the tag and migration history. Hưng checks whether [#196](https://github.com/ThanhDu14/WikiCook/pull/196) and [#197](https://github.com/ThanhDu14/WikiCook/pull/197) are present before using their results. |
| Unclassified ingredients produce unsafe or insufficient suggestions | High / High | Dự and Hưng retest [SCRUM-140](https://wikicook.atlassian.net/browse/SCRUM-140) with negative controls and too few candidates. Reject unsuitable suggestions during the demo. |
| Live quota or redacted observations are unavailable | Medium / High | Hưng keeps the affected live checks Blocked and coordinates provider access with Dự. |
| Management documents describe an older build | High / Medium | Hưng reconciles Jira, the test ledger, rehearsal results and package SHA before seeking Chung’s final review. |

The risk ratings are planning estimates for this draft. The 11 December meeting record remains unchanged. Duy still coordinates three timed team rehearsals under [SCRUM-111](https://wikicook.atlassian.net/browse/SCRUM-111). The single-operator checks in [#196](https://github.com/ThanhDu14/WikiCook/pull/196) do not count toward them.

## 10. Release checks on 20 December 2026
*Performed and edited by Codex at Lê Quốc Hưng’s request. Review by Trần Nguyễn Công Chung is pending.*

**Pre-RC build [`fce8a54`](https://github.com/ThanhDu14/WikiCook/commit/fce8a54c2bce8a6ab182ed1c46e71324d7a18d1b).** Both CI workflows passed. All 13 Jira bugs are Done. [Sprint Report §3.12](reports/sprint-05/sprint-05-report.md#312-integration-and-retests-on-20-december-2026) lists the merged PRs and test evidence. After testing, [#204](https://github.com/ThanhDu14/WikiCook/pull/204) merged documentation at `effe12bf`. Jira now lists [29 of 46 issues Done](reports/sprint-05/sprint-05-report.md#15-sprint-counts-on-20-december-2026), including SCRUM-94, 95 and 96. No RC tag had been published at this check.

| Decision | Evidence and next action |
| --- | --- |
| Installation and upgrade | Codex ran the root Compose configuration with isolated networks, loopback ports and images built from the selected SHA. All four services were healthy on a clean install. Flyway reached V508 with zero failures. A separate upgrade from `v0.8.0-beta.1` V501 to V508 preserved the synthetic plan owner and week. |
| Release scope · Dự | Confirm the freeze, demo handoffs and outstanding performance evidence with the team. Record the selected SHA, tag, image IDs, fixture version and AI mode in [SCRUM-101](https://wikicook.atlassian.net/browse/SCRUM-101). |
| Acceptance · Hưng and Duy | Hưng will repeat the editor checks on the accepted RC. Duy will record backend T042 coverage separately. The planner passed 12 of 14 cases in pre-RC testing. Keep 02 and 14 Blocked until authorized live evidence exists. |
| Closeout · Hưng, Chung and Dự | Reconcile [bug retests](reports/sprint-05/scrum-115-management-audit.md#bug-closure-on-20-december-2026) with the test report. Record actual rehearsals separately, verify the release package and complete the SCRUM-115 review. |
