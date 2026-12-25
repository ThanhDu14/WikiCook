# VISION DOCUMENT: WIKICOOK

**Course:** CS300 - CSC13002 - Introduction to Software Engineering  
**Project Name:** WikiCook — Intelligent Culinary & Meal Planning Ecosystem  
**Team:** Group 05  
**Template:** Adapted from the RUP Vision template for small projects (`rup_vision_sp.docx`)  
**Document Version:** 3.2.1 (Final Edition, Project Assignment 5, `SCRUM-109`). Current untagged RC candidate on SCRUM-101 is [`f9ed936c`](https://wikicook.atlassian.net/browse/SCRUM-101?focusedCommentId=10176).<br>
**Date:** December 25, 2026 (`v3.1`: December 16, 2026; `v3.0`: December 8, 2026; Second Edition: November 6, 2026)  

---

## DOCUMENT METADATA & RESPONSIBILITY MATRIX
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Section | Section Title | Performed by (Author) | Reviewed by | Edited by | Jira Task |
| :---: | :--- | :---: | :---: | :---: | :---: |
| **Section 1** | Introduction | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Lê Quốc Hưng (LqHung06)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-32` |
| **Section 2** | Positioning (Problem & Product Position Statements) | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Lê Quốc Hưng (LqHung06)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-32` |
| **Section 3** | Stakeholder & User Descriptions | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Trần Nguyễn Công Chung (itzchugnn)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-33` |
| **Section 4** | Product Overview | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Trần Nguyễn Công Chung (itzchugnn)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-33` |
| **Section 5** | Product Features (10 Core Features) | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Mai Văn Hiển (MaiHien3507)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-34` |
| **Section 6** | User Workflow Diagrams | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Mai Văn Hiển (MaiHien3507)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-35` |
| **Section 7** | Non-Functional Requirements | **Mai Văn Hiển (MaiHien3507)** | **Nguyễn Thành Dự (ThanhDu14)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-36` |
| **Section 8** | Traceability to the Use-Case Model | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Trần Nguyễn Công Chung (itzchugnn)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-60` |
| **Second Edition** | Revisions to Sections 1, 3, 5 and 6 (see Revision History `v2.0`) | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Trần Nguyễn Công Chung (itzchugnn)** | **Lê Quốc Hưng (LqHung06)** | `SCRUM-60` |
| **Final Edition** | Final-product status in Sections 1.2, 3.3, 4.1, 5, 6, 7.7 and 8 (see Revision History `v3.0`) | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Trần Nguyễn Công Chung (itzchugnn)**, pending | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | `SCRUM-109` |
| **Final sync** *(v3.1)* | Status re-checked in Sections 1.2, 3.3, 4.1, 5, 6, 7.7, 7.10 and 8 (see Revision History `v3.1`) | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Trần Nguyễn Công Chung (itzchugnn)** and **Mai Văn Hiển (MaiHien3507)**, pending | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | `SCRUM-109` |
| **Release-candidate sync** *(v3.2)* | Status re-checked in Sections 1.2, 4.1, 5, 6.2 and 8.3; new Section 5.13 (trace of the ten features) and Section 7.12 (measurement status of the NFRs) | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Trần Nguyễn Công Chung (itzchugnn)**, pending | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | `SCRUM-109` |
| **Sections 5.13 and 7.12** *(v3.2.1)* | Test evidence by build and current candidate on SCRUM-101 | Nguyễn Đức Duy (DucDuyNguyen15-IT) | [Review record for #226](https://github.com/ThanhDu14/WikiCook/pull/226) | Nguyễn Đức Duy and Codex for Lê Quốc Hưng | `SCRUM-109` |

### Revision History
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Date | Version | Description | Author |
| :---: | :---: | :--- | :--- |
| **08/10/2026** | `v0.1` | PA1 draft: positioning, personas, high-level use cases and scope boundary (merged in PR #12). | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **17/10/2026** | `v0.6` | Restructured to the RUP Vision template; authored Sections 1–2 (`SCRUM-32`); Section 7 reserved for `SCRUM-36`. | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **17/10/2026** | `v0.7` | Authored Sections 3–4: stakeholders, users, competition and product overview (`SCRUM-33`). | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **17/10/2026** | `v0.8` | Authored Section 5: 10 core product features and traceability (`SCRUM-34`). | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **17/10/2026** | `v0.9` | Authored Section 6: 2 Mermaid user workflow diagrams (`SCRUM-35`). | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **19/10/2026** | `v0.10` | Authored Section 7: quantifiable non-functional requirements grouped by ISO/IEC 25010, with applicable standards and verification approach (`SCRUM-36`). | Mai Văn Hiển (`MaiHien3507`) |
| **22/10/2026** | `v1.0` | Sprint 02 Final Baseline: Completed cross-peer review, synchronized traceability across all 10 features & NFRs, and finalized documentation for submission. | Nguyễn Đức Duy & Lê Quốc Hưng |
| **24/10/2026** | `v1.1` | PA2 submission fixes: corrected group number to Group 05 and updated the document header. | Nguyễn Thành Dự (`ThanhDu14`) |
| **29/10/2026** | `v2.0-draft` | Second Edition draft (`SCRUM-60`): aligned with the Use-Case Model (`SCRUM-49`) and Use-Case Specifications (`SCRUM-50` – `54`); added Section 8 with bidirectional traceability between user needs, features and the 64 use cases; marked pantry matching as a planned increment (§1.2, §3.4, §3.5.4, §5.2, §6.2); corrected specification names in §5.11 and removed the non-existent `101-admin-analytics`; completed the references and definitions (§1.3, §1.4); added the development and deployment environment (§3.3). | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **06/11/2026** | `v2.0` | Second Edition final (`SCRUM-60`): aligned NFR-REL-10 and the `Build v0.5` row of §7.11 with the revised Project Plan (`SCRUM-59`): `db`, `app` and `web` containers healthy with no Redis, and `Build v0.5` on 05/11/2026 (Moodle deadline 00:00, 08/11/2026). No TA feedback on PA2 was received as of 06/11/2026 (`SCRUM-47`), so every change in this edition comes from an internal consistency audit against the Use-Case Model, the Use-Case Specifications and the revised Project Plan; see `Changes.md`, Section B. | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **08/12/2026** | `v3.0` | Final Edition (`SCRUM-109`): aligned with the final product on `main` at `d580fbb` (08/12/2026). Added Section 5.12 (release status of each feature) and a *Final release* note under the features and workflows that the product delivers only in part; §1.2 states what the final release contains; §3.3, §4.1 and NFR-COM-06 drop Redis, which the product does not use, and name Google Gemini and the local media volume; §5.11, §8.1 – §8.3 now list the 68 use cases of Use-Case Model `v3.0` (adds `UC-010-05`, `UC-011-06`, `UC-070-07`, `UC-070-08`; closes model issue 7). Features `080` (PR #134) and `090` (PR #143) are recorded as in progress, not delivered. No feature added or removed. | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **16/12/2026** | `v3.1` | Final sync (`SCRUM-109`) with `main` at `9153e21`, after PR #119 (Recipe Detail page, meal-plan import into the shopping list, S3 media), #134 (`080`), #143 (`090` with its administrator page), #150 (Cooking Mode reads the recipe API), #187 (Cooksnaps kept on account deletion) and #188 (verified e-mail on reviews and reports). A *Final release (v3.1)* note is added where the delivery changed; §5.12 is updated: features 5.1, 5.3, 5.5, 5.8, 5.9 and 5.10 are delivered, 5.2, 5.4, 5.6 and 5.7 in part (5.7 without the post-cooking prompt, `UC-070-06` deferred; PO decision on PR #194), with 59 of 68 use cases implemented, 4 partial and 5 deferred. §3.3 and §4.1 name the optional S3 + CloudFront media store and point to the C4 views of the Software Architecture Document; NFR-PRV-06 now lists Cooksnaps among the data kept anonymously (spec `011` FR-035). The `v3.0` row was approved and merged on GitHub by Nguyễn Thành Dự on 09/12/2026 (PR #151); no review by Trần Nguyễn Công Chung is recorded there. No feature added or removed. | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **18/12/2026** | `v3.1.1` | Re-checked on `main` at `775b976` after Hiển's review of PR #194: the shopping list has two views since PR #189, by dish and by aisle (§5.4, §6.1). | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **25/12/2026** | `v3.2` | Release-candidate sync (`SCRUM-109`) with the RC candidate `89d5e8e` (no tag yet), after the pull requests #196 – #214. Feature 5.7 is delivered: the review prompt after cooking (`UC-070-06`) is on `main` since PR #209, which was the only missing part named in the decision on PR #194 (confirmed by the Product Owner on 25/12/2026), so 60 of 68 use cases are implemented, 4 partial and 4 deferred. **Added:** Section 5.13 traces every feature from use case to FR, pull request, test and status; Section 7.12 states for each of the 88 NFRs whether it was measured, with its evidence. No feature or NFR threshold changed. **Product Owner decisions (25/12/2026):** NFR-REL-01, NFR-AI-02 and NFR-AI-12 are reworded to the backup draft that spec `031` already requires (FR-014, FR-023, FR-027); the search limit of NFR-SEC-15 and the purge of NFR-PRV-07 are deferred as known limitations. An attribution line is added under the sub-section headers that had none. | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **25/12/2026** | `v3.2.1` | Test results of 25/12/2026 (`SCRUM-109`) from PR #221, #222 and #223 added to Sections 5.13 and 7.12: 26 of 88 NFRs measured, 35 partly, 27 not measured. NFR-PERF-01 is recorded as not met on the QA host. No feature, status or NFR threshold changed. | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |

---

## 1. INTRODUCTION
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06) | Edited by: Lê Quốc Hưng (LqHung06)*

### 1.1. Purpose
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06) | Edited by: Lê Quốc Hưng (LqHung06)*

The purpose of this Vision Document is to collect, analyze and define the high-level needs and features of **WikiCook**. It focuses on the capabilities that stakeholders and target users need and on **why** those needs exist; the detailed behavior that satisfies each need is specified separately in the feature specifications under `specs/` (Spec Kit). The document serves three audiences:

- **Course Instructors and Teaching Assistants** use it to evaluate whether the product idea, target users and feature scope are well founded and consistent with the PA1 market survey.
- **The Product Owner** uses it as the reference for prioritizing the product backlog and for accepting or rejecting proposed feature changes.
- **The development team** uses it to understand the problem, the users and the boundaries of the system before writing specifications, designs and code.

### 1.2. Scope
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06) | Edited by: Lê Quốc Hưng (LqHung06)*

This document covers **WikiCook**, a responsive web application (Single-Page Application, usable from a 360 px mobile screen up to a desktop monitor) that helps home cooks decide what to cook, plan their week, shop for groceries, cook step by step and share recipes with a community. The product is developed by Group 05 over five Scrum Sprints (PA1–PA5) of the Fall 2026–2027 semester.

- **In scope:** the ten core features described in Section 5 — user authentication and dietary profile, smart recipe discovery, AI weekly meal planner, smart shopping list, hands-free cooking mode, community recipe contribution, Cooksnaps and reviews, custom collections, nutrition and allergen analysis, and admin content moderation. Pantry matching (Section 5.2) is part of the product vision but is scheduled as a later increment; it is not part of the current release of specification `020`.
- **Final release *(v3.0)*:** the product on `main` at the end of Sprint 05 delivers features 5.1, 5.3 and 5.10 completely, and 5.2, 5.4, 5.5, 5.6 and 5.7 in part; features 5.8 (custom collections) and 5.9 (nutrition and allergens) are in open pull requests and are not part of the delivered product. Section 5.12 lists what each feature delivers and what is left.
- **Final release *(v3.1, 16/12/2026)*:** re-checked on `main` at `9153e21`. Features 5.1, 5.3, 5.5, 5.8, 5.9 and 5.10 are delivered completely; 5.7 (no review prompt at the end of cooking, `UC-070-06` deferred), 5.2 (no pantry matching), 5.4 (no offline mode, no clearing of bought items, no aisle change) and 5.6 (no editing of published recipes, archiving or deleting) are delivered in part. No feature is waiting in an open pull request. Section 5.12 has the details.
- **Final release *(v3.2, 25/12/2026)*:** re-checked on the RC candidate `89d5e8e`. Feature 5.7 is now delivered completely (review prompt after cooking, PR #209); 5.2, 5.4 and 5.6 are still delivered in part, as listed above.
- **Out of scope:** native iOS/Android store applications, online grocery ordering and payment, smart-kitchen (IoT) device integration, AI-generated recipes (the AI only plans with recipes that already exist in WikiCook), and medical or clinical dietary advice.

### 1.3. Definitions, Acronyms and Abbreviations
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06) | Edited by: Lê Quốc Hưng (LqHung06)*

| Term | Definition |
| :--- | :--- |
| **Cooksnap** | A photo of a dish that a user actually cooked from a WikiCook recipe, posted on that recipe as proof and feedback. |
| **Dietary profile** | The per-user record of allergens, excluded ingredients, diet type, preferred cuisines, maximum cooking time and household size. |
| **Hands-free Cooking Mode** | A full-screen, large-text, step-by-step view of a recipe designed for use while cooking, with parallel countdown timers. |
| **Pantry matching** | Searching recipes by the ingredients a user already has at home, ranked by how many recipe ingredients are covered. |
| **LLM** | Large Language Model — a cloud AI model used for meal planning and nutrition estimation. |
| **RAG** | Retrieval-Augmented Generation — retrieving real WikiCook recipes from a vector index first, then letting the LLM work only with those recipes. |
| **pgvector** | PostgreSQL extension that stores recipe embeddings and performs similarity search for RAG. |
| **Guest / Member / Contributor / Moderator / Administrator** | The access roles defined in spec `010-user-authentication-roles`. |
| **PA1–PA5** | Project Assignments 1–5 of course CS300, each corresponding to one Scrum Sprint. |
| **RUP** | Rational Unified Process — the source of the Vision template used by this document. |
| **Use case (UC)** | A goal that an actor achieves with WikiCook, identified as `UC-<spec>-<NN>` (e.g., `UC-020-01`) in the Use-Case Model and specified in the Use-Case Specifications. |
| **Planned increment** | A capability that belongs to the product vision but is not specified for the current release; it is kept in the Use-Case Model at the Brief level. |

### 1.4. References
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06) | Edited by: Lê Quốc Hưng (LqHung06)*

1. **IEEE Std 830-1998**, *IEEE Recommended Practice for Software Requirements Specifications* — guidance on writing complete, consistent and verifiable requirements (superseded by ISO/IEC/IEEE 29148, used here as the course reference).
2. **RUP Vision Template for Small Projects** (`rup_vision_sp.docx`) — section structure of this document.
3. **Course guidelines:** *CS300 Project Assignment 1* (`PA1-2026.pdf`), *Project Assignment 2* (`PA2-2026.pdf`) and *Project Assignment 3* (`PA3-2026.pdf`).
4. **PA1 Project Proposal:** [`docs/requirements/project-proposal.md`](project-proposal.md) — problem statement, personas, 10 functional modules and the AI Weekly Meal Planner design.
5. **PA1 Existing App Survey:** [`docs/requirements/existing-app-survey.md`](existing-app-survey.md) and [`docs/requirements/comparative-analysis.md`](comparative-analysis.md) — survey of *MyFridgeFood* and *Ăn Gì Ngon*.
6. **Project Plan:** [`docs/management/project-plan.md`](../management/project-plan.md) — Scrum roadmap, roles, constraints and assumptions.
7. **Software Architecture Document:** [`docs/analysis-and-design/architecture.md`](../analysis-and-design/architecture.md).
8. **Feature specifications (Spec Kit):** `specs/010-user-authentication-roles`, `specs/011-user-profile-dietary`, `specs/020-recipe-search-filter`, `specs/030-meal-planner`, `specs/031-ai-weekly-meal-planner`, `specs/040-shopping-list`, `specs/050-cooking-mode`, `specs/060-recipe-editor`, `specs/070-review-cooksnap`, `specs/080-bookmark-collection`, `specs/090-nutrition-analysis`, `specs/100-admin-moderation` and the project constitution `src/constitution.md`.
9. **Use-Case Model:** [`docs/requirements/use-case-model.md`](use-case-model.md) — actors, use-case diagrams of the ten features and the catalogue of use-case IDs (`SCRUM-49`).
10. **Use-Case Specifications:** [`docs/requirements/use-case-specification.md`](use-case-specification.md) — fully dressed specifications of the use cases (`SCRUM-50` – `SCRUM-54`).
11. **Sprint 03 Report:** [`docs/management/reports/sprint-03/sprint-03-report.md`](../management/reports/sprint-03/sprint-03-report.md) — PA3 plan, decisions and task assignment.

### 1.5. Overview
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06) | Edited by: Lê Quốc Hưng (LqHung06)*

Section 2 positions WikiCook through its business opportunity, problem statement and product position statement. Section 3 describes the stakeholders, the users, their working environment, their key needs and the alternatives they use today. Section 4 places the product in its technical context and lists the assumptions and dependencies it relies on. Section 5 describes the ten core features, and Section 6 illustrates two end-to-end user workflows. Section 7 defines the quantifiable non-functional requirements. Section 8 traces the user needs and features of this document to the use cases of the Use-Case Model in both directions.

---

## 2. POSITIONING
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06) | Edited by: Lê Quốc Hưng (LqHung06)*

### 2.1. Business Opportunity
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06) | Edited by: Lê Quốc Hưng (LqHung06)*

Home cooking involves a chain of separate tasks — deciding what to cook, planning the week, shopping, cooking and sharing the result — and today each task lives in a different place: recipe blogs, notebooks, messaging apps and supermarket aisles. The PA1 survey of two representative platforms showed that each covers only part of this chain: *MyFridgeFood* answers "what can I cook with what I have?" and accepts community recipes, but has no planning, shopping list, nutrition data or moderation; *Ăn Gì Ngon* offers a polished catalogue, a weekly planner and an AI menu generator, but is a one-way editorial blog with no community contribution or reviews. **Neither platform supports the cook while actually cooking, and neither stores a dietary or allergen profile.** WikiCook's opportunity is to connect the whole chain in one product, with AI planning grounded in a moderated community catalogue and personalised by each user's dietary profile.

### 2.2. Problem Statement
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06) | Edited by: Lê Quốc Hưng (LqHung06)*

| | |
| :--- | :--- |
| **The problem of** | deciding what to cook every day, turning recipes into a grocery plan, following recipes with wet or greasy hands, and verifying that recipes are safe for the user's allergies and diet |
| **affects** | busy home cooks (working professionals, independent students, working parents), people with food allergies or dietary restrictions, and home chefs who want to share their own recipes |
| **the impact of which is** | 15–30 minutes lost every day on meal decisions (PA1 proposal estimate), forgotten or duplicated grocery purchases and wasted food, smudged devices and burned dishes from scrolling static recipe pages while cooking, risk of accidental allergen exposure, and home chefs' recipes lost in unstructured social media posts |
| **a successful solution would be** | a single web platform that finds suitable recipes in seconds (including from on-hand ingredients), plans a full week with AI using only verified WikiCook recipes that respect the user's dietary profile, produces an aisle-grouped shopping list automatically, guides cooking hands-free with parallel timers, and grows a trustworthy, moderated community catalogue through contributions, reviews and Cooksnaps |

### 2.3. Product Position Statement
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06) | Edited by: Lê Quốc Hưng (LqHung06)*

| | |
| :--- | :--- |
| **For** | busy home cooks, dietary-restricted eaters and home recipe creators |
| **Who** | need to decide, plan, shop for and cook healthy home meals quickly and safely, and want to share their own dishes |
| **WikiCook** | is an intelligent, community-driven culinary web application |
| **That** | connects recipe discovery, AI weekly meal planning, automatic shopping lists, hands-free cooking and community sharing in one workflow, personalised by each user's dietary profile |
| **Unlike** | *MyFridgeFood*, which matches ingredients mechanically in a dated, ad-heavy interface with no planning or nutrition data, and *Ăn Gì Ngon*, a one-way editorial blog with no community contribution, reviews or cooking mode |
| **Our product** | grounds every AI-generated meal plan in real, moderated WikiCook recipes, enforces allergens and dietary rules as hard constraints, and supports the cook from the first idea to the Cooksnap of the finished dish |

---

## 3. STAKEHOLDER AND USER DESCRIPTIONS
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

### 3.1. Stakeholder Summary
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

Stakeholders are people or organisations who influence or are affected by the project but do not necessarily use the product.

| Name | Description | Responsibilities |
| :--- | :--- | :--- |
| **Course Instructors & Teaching Assistants (CS300)** | Academic sponsors and evaluators of the project. | Approve the project scope, grade each PA deliverable, and give feedback that the team turns into revisions in the next Sprint. |
| **Product Owner** — Nguyễn Đức Duy | Owner of the product vision and requirements. | Maintains this Vision Document, prioritises the backlog, accepts or rejects feature changes, and ensures every spec traces back to a user need in Section 3.4. |
| **Project Manager & Scrum Master** — Lê Quốc Hưng | Owner of the delivery process. | Plans Sprints, tracks progress on Jira, removes blockers and acts as chief editor of all deliverables. |
| **Development Team** — Mai Văn Hiển (Tech Lead), Trần Nguyễn Công Chung (QA Lead), Nguyễn Thành Dự (DevOps Lead) | Engineers who specify, build, test and release WikiCook. | Turn features into specs and working software; own architecture and AI pipeline, quality assurance, and build/release respectively. |
| **External Service Providers** | LLM and embedding API provider, Google (OAuth 2.0), email delivery service. | Provide services WikiCook depends on (Section 4.2); their free-tier quotas and availability constrain the AI features. |

### 3.2. User Summary
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

| Name | Description | Responsibilities | Stakeholder | System Role (spec 010) |
| :--- | :--- | :--- | :--- | :--- |
| **Busy Home Cook** *(primary)* | Working professionals, independent students and working parents aged 20–45 who cook at home several times a week. | Searches recipes, plans weekly meals, shops from the list, cooks in Cooking Mode, rates recipes and posts Cooksnaps. | Self (represented by the Product Owner) | Guest → Member |
| **Health-Conscious & Dietary-Restricted Cook** *(specialised)* | A sub-group of home cooks aged 18–60: people with food allergies, vegetarians/vegans, fitness enthusiasts and people managing diet-related conditions. | Maintains an accurate dietary profile and relies on allergen filtering, warning badges and nutrition estimates. | Self (represented by the Product Owner) | Member |
| **Recipe Creator** *(secondary)* | Home chefs and culinary hobbyists aged 22–55 who want to document and share their own or family recipes. | Authors structured recipes through the wizard, responds to moderator feedback, and engages with reviews and Cooksnaps. | Self (represented by the Product Owner) | Member → Contributor |
| **Platform Administrator / Moderator** *(system)* | WikiCook operations staff — in this project, members of the team acting as moderators. | Reviews submitted recipes, curates categories, ingredients and allergen links, handles reports and suspends abusive accounts. | Project team | Moderator / Administrator |

**Persona notes.**

- **Busy Home Cook:** wants a dinner decided in under 3 minutes and cookable in 20–45 minutes from what is already in the fridge; is exhausted after work and frustrated by long blog posts with buried ingredient lists.
- **Dietary-Restricted Cook:** needs zero tolerance for restricted ingredients and transparent calories and macros per serving; distrusts unlabelled online recipes and ambiguous ingredient names.
- **Recipe Creator:** wants clean authoring tools, proper attribution and real feedback; is discouraged by unstructured social media posts where recipes are quickly buried.
- **Platform Administrator:** needs an efficient review queue and taxonomy tools to keep a growing catalogue clean, safe and consistently tagged.

### 3.3. User Environment
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

- **Kitchen (cooking):** one person cooks while the device — usually a smartphone or tablet — is propped on the counter 0.5–1 m away. Hands are frequently wet, greasy or covered in flour, the air is humid and steamy, and the range hood creates background noise. Mobile screens normally dim and lock after 30–60 seconds without touch, and a typical cooking session lasts 20–45 minutes with several overlapping stages. The interface therefore needs large text readable from a distance, oversized touch targets, a screen that stays awake, and alternatives to precise touch (keyboard and voice).
- **Planning (weekly):** planning is usually done once a week, often on a weekend evening, on a laptop or phone, and takes 10–20 minutes. The user plans for a household of typically 1–5 people, so serving counts and household size matter.
- **Supermarket (shopping):** the user holds a phone in one hand and a basket in the other, often in basements or large stores with weak mobile signal. The shopping list must work one-handed and keep checked items when the connection drops.
- **Authoring and moderation:** recipe creators and moderators mostly work on a desktop or laptop where long forms, photo uploads and review queues are comfortable, but authoring must remain usable on mobile.
- **Platforms:** modern browsers — Chrome/Edge 100+, Firefox 100+, Safari 15+ on Windows, macOS, Linux, Android and iOS — from 360 px wide screens up to 4K desktops. An internet connection is required for search, synchronisation and AI features.
- **Other applications:** users share shopping lists through messaging apps such as Zalo or Messenger, and recipe creators link cooking videos from YouTube or TikTok.
- **Development and deployment environment:** the team develops and demonstrates WikiCook on its own laptops (Windows, macOS, Linux) with no hosting budget. The whole stack runs locally from one Docker Compose file at the repository root: PostgreSQL 16 with `pgvector` (with Flyway migrations) is available from Sprint 3, the Spring Boot 3 / Java 21 backend and the React 18 + Vite frontend are added to the same Compose stack in Sprint 3 (`SCRUM-48`, `SCRUM-66`), and Redis 7 follows as described in the Software Architecture Document. *(v3.0: the final product runs without Redis; the Compose stack is `db` (PostgreSQL 16 + `pgvector`), `app`, `web`, a `media` volume for uploaded photos and Mailpit for e-mail in development.)* *(v3.1: uploaded avatars and Cooksnap photos can also be stored in a private Amazon S3 bucket served through CloudFront by setting `WIKICOOK_MEDIA_STORAGE=s3`; the local `media` volume stays the default for development, tests and the demo — `docs/analysis-and-design/media-storage-s3.md`, PR #119.)* Secrets such as database passwords and the LLM API key live in a git-ignored `.env` file; only `.env.example` is committed. The demo runs on a primary and a backup laptop with the Mock LLM available when the external AI service is unreachable (see Section 7.2 and the Project Plan).

### 3.4. Summary of Key Stakeholder or User Needs
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

| Need | Priority | Concerns | Current Solution | Proposed Solution |
| :--- | :---: | :--- | :--- | :--- |
| **N1.** Decide quickly what to cook | High | 15–30 minutes of daily decision fatigue; recipes that need ingredients the user does not have | Scroll recipe blogs; tick a long checkbox list on MyFridgeFood | Keyword search with combinable filters and one-tap presets; pantry matching as a planned increment (Feature 2) |
| **N2.** Plan the week and shop efficiently | High | Repetitive menus; forgotten or duplicate purchases; manual quantity arithmetic | Paper notes; Ăn Gì Ngon's planner with a basic, ungrouped list | AI Weekly Meal Planner (Feature 3) feeding an aisle-grouped Smart Shopping List (Feature 4) |
| **N3.** Follow a recipe with busy, messy hands | High | Smudged devices, lost place in the recipe, overcooked stages, screen locking | Scroll static recipe pages; separate phone timer app | Hands-free Cooking Mode with parallel timers (Feature 5) |
| **N4.** Stay safe from allergens and within a diet | High | Accidental allergen exposure; unknown calories and macros | Read every ingredient manually; neither surveyed app helps | Dietary profile enforced across search and planning (Feature 1), allergen badges and nutrition estimates (Feature 9) |
| **N5.** Share own recipes and receive feedback | Medium | No attribution; unstructured posts; no feedback loop | Facebook groups; MyFridgeFood's single long form | Structured recipe wizard with a clear review lifecycle (Feature 6) |
| **N6.** Trust a recipe before cooking it | Medium | Styled photos and single ratings can mislead | Star ratings only (MyFridgeFood) or nothing (Ăn Gì Ngon) | Reviews, tips and Cooksnaps with a minimum-ratings rule for ranking (Feature 7) |
| **N7.** Find favourite recipes again | Medium | A single flat bookmark list becomes unusable | Browser bookmarks; flat "Saved" lists | Named personal collections (Feature 8) |
| **N8.** Keep the catalogue clean and safe *(admin)* | High | Spam, plagiarism and unsafe content; inconsistent tags and allergen data | No moderation (MyFridgeFood); editorial only (Ăn Gì Ngon) | Moderation queue and taxonomy management (Feature 10) |

### 3.5. Alternatives and Competition
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

The PA1 survey ([`existing-app-survey.md`](existing-app-survey.md), Sections 1–9) analysed two platforms that represent the two dominant models on the market. The evidence below refers to the screenshots and feature matrices recorded in that survey.

#### 3.5.1. MyFridgeFood (myfridgefood.com) — reverse ingredient search model
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

- **Strengths:** delivers value immediately — the "What's in your fridge?" ingredient checklist is the homepage itself (survey Figure 1), with a short "Quick Kitchen" list before the full list; core search needs no account; community members submit recipes and rate them with five stars (Figures 5–6).
- **Weaknesses:** matching is purely mechanical checkbox matching over a wall of text checkboxes (Figure 2); the interface dates from around 2010 and is interrupted by advertising banners; there is no meal planner, shopping list, nutrition data, cooking mode or visible moderation (survey Section 2, rows 3–5, 9–10).
- **What WikiCook takes from it:** the "core tool first" homepage, quick presets before full lists, guest browsing and community contribution — rebuilt with chip-based inputs and backed by moderation.

#### 3.5.2. Ăn Gì Ngon (angingon.com) — editorial content and planning model
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

- **Strengths:** a modern, fast interface over a library of more than 19,000 recipes and tips; multi-dimensional sidebar filters (Figure 7); a weekly planner of days × breakfast/lunch/dinner with an "AI Menu Generator" and a "select dates to create shopping list" action (Figure 10); Google and email login (Figure 11).
- **Weaknesses:** a one-way editorial blog — users cannot contribute recipes, comment, rate or post photos; recipes are static pages that must be scrolled while cooking; no nutrition or allergen information; the shopping list is basic and not grouped by aisle (survey Section 6, rows 4–7, 9).
- **What WikiCook takes from it:** the homepage search entry point, sidebar filters (as a bottom sheet on mobile), recipe cards with time, difficulty and bookmark, and the days × meals planner grid — extended with dietary enforcement and an aisle-grouped list.

#### 3.5.3. Other alternatives
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

Users also rely on general recipe blogs and YouTube videos (rich content but ad-heavy, unstructured and impossible to follow hands-free), Facebook cooking groups (community feedback but no structure, search or attribution), and paper notes or note-taking apps for shopping (no consolidation and easily forgotten). These alternatives solve single steps of the chain and leave the user to connect them manually.

#### 3.5.4. Competitive Summary
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

| Capability | MyFridgeFood | Ăn Gì Ngon | WikiCook |
| :--- | :---: | :---: | :---: |
| Keyword search and multi-criteria filters | 🟡 | 🟢 | 🟢 |
| Search by on-hand ingredients | 🟢 | ❌ | 🟡 *(planned increment)* |
| Dietary profile and automatic allergen filtering | ❌ | ❌ | 🟢 |
| Weekly meal planner | ❌ | 🟢 | 🟢 |
| AI meal planning grounded in the platform's own recipes, with dietary enforcement | ❌ | 🟡 | 🟢 |
| Shopping list merged and grouped by supermarket aisle | ❌ | 🟡 | 🟢 |
| Hands-free cooking mode with parallel timers | ❌ | ❌ | 🟢 |
| Community recipe contribution | 🟢 | ❌ | 🟢 |
| Reviews and Cooksnaps | 🟡 | ❌ | 🟢 |
| Nutrition estimates and allergen badges | ❌ | ❌ | 🟢 |
| Content moderation | ❌ | ➖ (editorial) | 🟢 |

*Notation:* 🟢 supported · 🟡 partial (for WikiCook: planned increment, not in the current release) · ❌ not supported · ➖ not applicable. Ratings for MyFridgeFood and Ăn Gì Ngon come from the PA1 survey feature matrices.

**Conclusion.** Each competitor is strong in one model and absent in the other: MyFridgeFood has community and pantry search without planning; Ăn Gì Ngon has planning without community. WikiCook's differentiation is not a single feature but the **connected workflow** — discover → plan → shop → cook → share — combined with three capabilities neither competitor offers: dietary-profile enforcement, hands-free cooking and nutrition/allergen information.

---

## 4. PRODUCT OVERVIEW
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

### 4.1. Product Perspective
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

WikiCook is a new, self-contained product; it is not a component of a larger system. It is built as a layered client–server web application: a React single-page application in the browser, a stateless Spring Boot REST API, a PostgreSQL 16 database with the `pgvector` extension for recipe embeddings, and a local media volume for uploaded photos (see the Software Architecture Document). *(v3.0: the final product does not use Redis; rate limits are kept by the backend and the database.)* *(v3.1: the media store can be switched to Amazon S3 + CloudFront, see Section 3.3. The C4 context, container and component views of the final product are in the Software Architecture Document, `docs/analysis-and-design/architecture.md`, `SCRUM-110`; the database is created by the Flyway migrations `V001` – `V508`.)* The diagram below shows WikiCook's users and the external systems it interacts with.

```mermaid
flowchart LR
    Cook(["Home Cook / Dietary-Restricted Cook"])
    Creator(["Recipe Creator"])
    Admin(["Moderator / Administrator"])

    subgraph WC["WikiCook Platform"]
        SPA["Web Client<br/>React SPA, 360 px to 4K"]
        API["REST API<br/>Spring Boot 3.x"]
        DB[("PostgreSQL 16<br/>+ pgvector")]
        Media[("Media volume<br/>uploaded photos")]
        SPA <--> API
        API <--> DB
        API <--> Media
    end

    Cook --> SPA
    Creator --> SPA
    Admin --> SPA

    API -- "meal planning, nutrition estimates" --> LLM["LLM API<br/>(Google Gemini)"]
    API -- "recipe and query embeddings" --> EMB["Embedding API<br/>(Gemini embedding)"]
    API -- "sign-in with Google" --> OAUTH["Google OAuth 2.0"]
    API -- "verification, reset and re-authentication emails" --> MAIL["Email Delivery Service"]
    SPA -- "embedded cooking videos" --> VIDEO["YouTube / TikTok"]
    SPA -- "wake lock, speech recognition" --> BROWSER["Browser Platform APIs"]
```

### 4.2. Assumptions and Dependencies
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

| ID | Type | Statement | Impact if it does not hold |
| :---: | :--- | :--- | :--- |
| **ASM-01** | Assumption | Users have a modern browser and an internet connection for search, synchronisation and AI features; only Cooking Mode and the Shopping List must tolerate short disconnections. | Offline support would have to be extended to more features, increasing client complexity. |
| **ASM-02** | Assumption | Before the AI planner is demonstrated, the catalogue contains enough published recipes (seeded by the team) to fill a 21-slot week for typical dietary profiles. | The planner returns "not enough recipes" more often and its value cannot be shown. |
| **ASM-03** | Assumption | Moderators keep the ingredient–allergen links accurate; these links, not LLM output, are the source of truth for allergen filtering. | Allergen filtering and badges become unreliable, which is a safety risk for dietary-restricted users. |
| **ASM-04** | Assumption | Free-tier LLM and embedding quotas are sufficient when the AI planner is limited to 5 generations per user per hour and results are cached. | AI features must be throttled further or temporarily disabled, falling back to the manual planner. |
| **ASM-05** | Assumption | Screen Wake Lock and speech recognition are available in the main target browsers but may be missing on some devices. | Cooking Mode falls back to touch and keyboard navigation and shows a hint to keep the screen on. |
| **DEP-01** | Dependency | LLM API (Google Gemini in the final product) for meal-plan arrangement and nutrition estimation. | Without it, AI planning and nutrition estimates are unavailable; all non-AI features keep working. |
| **DEP-02** | Dependency | Embedding API and PostgreSQL `pgvector` for RAG retrieval of candidate recipes. | Without it, the AI planner cannot retrieve candidates and is disabled. |
| **DEP-03** | Dependency | Google OAuth 2.0 for "Sign in with Google". | Users sign in with email and password only. |
| **DEP-04** | Dependency | An email delivery service for verification, password-reset and account e-mails, including the one-time re-authentication link of Google-only accounts. | New accounts cannot be verified and therefore cannot publish recipes (spec 010 FR-006). |
| **DEP-05** | Dependency | Feature order: roles and dietary profile (specs 010/011) precede all personalised features; structured ingredients from the recipe wizard (spec 060) precede the shopping list, nutrition analysis and AI planner. | Downstream features cannot be built or tested on real data. |
| **DEP-06** | Dependency | Project constraints from the Project Plan: zero budget, five team members and a 14-week semester. | Scope must be re-prioritised; lower-priority features move to a later release. |

---

## 5. PRODUCT FEATURES
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

This section describes the ten core features of WikiCook at the level of capability and value. Each feature is written as one paragraph that explains **what** it does, **why** users need it and **who** benefits directly; detailed requirements live in the feature specification listed in Section 5.11.

### 5.1. User Authentication & Dietary Profile
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

WikiCook lets visitors register with an email and password or sign in with Google, verifies their email address, and assigns every account exactly one role — Member, Contributor, Moderator or Administrator — that determines what it may do on the platform. After signing in, each user can record a dietary profile listing allergens, excluded ingredients, diet type, preferred cuisines, maximum cooking time and household size. This profile is not a passive settings page: search hides recipes that conflict with it, the meal planner treats it as a hard constraint, and the household size becomes the default number of servings throughout the product. The feature is needed because the PA1 survey found that neither MyFridgeFood nor Ăn Gì Ngon stores any dietary or allergen information, so users must re-check every recipe by hand and remain exposed to accidental allergens. Every signed-in user benefits, but dietary-restricted cooks and families cooking for several people gain the most in safety and saved time.

*Final release (v3.0):* delivered completely (specs `010`, `011`): registration with e-mail verification, sign-in with e-mail or Google, password reset, sign-out, roles, public and dietary profiles, password change and set, account deletion and closure. A Google-only account confirms sensitive actions with a one-time e-mail link. Diet types are None, Vegetarian, Vegan and Pescatarian.

*Final release (v3.1, 16/12/2026):* unchanged, delivered completely. When an account is deleted, its published and archived recipes, reviews, ratings and Cooksnaps stay, shown as "Người dùng đã xóa"; the dietary profile, meal plans, shopping lists, collections and unpublished recipes are deleted (spec `011` FR-031 – FR-036, PR #187). Every account has one of four roles; a Moderator may also suspend accounts for at most 30 days, while roles, bans and lifting sanctions are Administrator-only.

### 5.2. Smart Recipe Discovery & Filters
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

Smart Recipe Discovery combines full-text keyword search, which ignores Vietnamese diacritics and letter case so that "pho bo" finds "Phở bò", with combinable filters for total time, cuisine, difficulty, cooking method, category and calories per serving. One-tap presets such as "Under 30 minutes" or "Vegetarian" sit on the homepage, and every query, filter and page number is kept in the URL so that results can be shared, reloaded or revisited with the Back button. A pantry-matching mode will extend the same engine in a later increment: the user selects the ingredients already in the fridge, and WikiCook ranks recipes by how many of their ingredients are covered and shows what is still missing. It is kept in the Use-Case Model as `UC-020-05` but is not part of the current release of specification `020`. The feature answers the daily question "What can I cook today?", which the PA1 proposal estimates costs 15 to 30 minutes, and replaces MyFridgeFood's cluttered checkbox wall with a fast, modern interface. Guests and busy home cooks use it as their entry point to the product, while dietary-restricted members also have conflicting recipes hidden automatically.

*Final release (v3.0):* keyword search, filters, hiding of conflicting recipes, sorting, paging, shareable URLs and the homepage presets and featured recipes are delivered (`UC-020-01` – `04`). The calories filter is not offered while `090` provides no estimates, the full Recipe Detail page is in the open PR #119 (on `main`, `/recipes/:id` shows the reviews only), and pantry matching is not built.

*Final release (v3.1, 16/12/2026):* the full Recipe Detail page is on `/recipes/:id` (PR #119) and the calories filter is offered now that `090` is merged. Only pantry matching (`UC-020-05`) is deferred.

### 5.3. AI Weekly Meal Planner
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

The AI Weekly Meal Planner fills the empty slots of a 7-day by 3-meal calendar with WikiCook recipes arranged by a large language model. It first retrieves candidate recipes from a vector index of published recipes (Retrieval-Augmented Generation), then asks the model to arrange them while treating allergens, excluded ingredients, diet type and maximum cooking time as hard rules and variety and ingredient reuse as soft goals. Every AI pick is validated against the database before the user sees the draft, so the model can never invent a dish or slip an allergen into the plan, and the user can swap, move or remove any dish before confirming. The feature exists because deciding up to 21 meals a week is the most tiring part of home cooking, and Ăn Gì Ngon's AI menu generator suggests dishes without enforcing dietary rules or connecting them to a structured shopping list. Busy home cooks and working parents are the primary beneficiaries, and the manual planner remains fully usable whenever the AI service is unavailable.

*Final release (v3.0):* delivered (specs `030`, `031`): manual planner, AI draft with validation of every pick, backup draft without AI, cancel, single-slot suggestions and embedding sync. Only allergens and excluded ingredients are always hard rules; diet type and maximum cooking time are preferences that the user may confirm as hard rules for one generation (spec `011` clarification). Dishes are moved with a "Move to" menu. Sending a week to the shopping list stops at the hand-off: the import page is in PR #119.

*Final release (v3.1, 16/12/2026):* "Thêm vào thực đơn" is on the Recipe Detail page and "Đi chợ" imports the week into the shopping list (PR #119); the planner also shows the calories of each day (`090` US6). All eleven use cases are delivered.

### 5.4. Smart Shopping List
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

The Smart Shopping List turns a confirmed meal plan, a single recipe or ad-hoc items into one consolidated grocery checklist. It scales every quantity to the chosen number of servings, merges duplicate ingredients across dishes, converts compatible units such as grams and kilograms, and lays the list out dish by dish, with ingredients shared by several dishes listed once at the top, so the cook sees at a glance what each planned dish still lacks; every item also keeps its supermarket aisle (Produce, Meat & Seafood, Dairy & Eggs, Pantry & Spices). In the store the list can be used with one hand and keeps working offline, so checked items are not lost in a basement supermarket with no signal, and it can be copied into a messaging app in one tap. This removes the manual copying, mental arithmetic and forgotten ingredients identified in the PA1 survey, where MyFridgeFood offers no list at all and Ăn Gì Ngon's list is not grouped by aisle. Home cooks doing the weekly grocery run benefit directly, as do the family members to whom they delegate the shopping.

*Final release (v3.0):* delivered in part (spec `040`): the active list with custom items, renaming, archive, history and restore, and ticking items. Import of one recipe with scaling, merging, unit conversion and provenance exists in the API but no page opens it yet; import from a meal plan is in PR #119. Aisle grouping, offline use and copy or print are not built.

*Final release (v3.1, 16/12/2026):* delivered in part. Added since `v3.0`: import of one recipe from the Recipe Detail page and of a planned week (PR #119), the list with two views, by dish and by aisle ("Đi chợ (gộp theo quầy)", PR #189), ticks saved on the server, and copying the list as text (grouped by dish) and printing it. Still not built: offline mode and background sync, clearing bought items with undo, moving an item to another aisle, and the two-column print layout.

*Final release (v3.2, 25/12/2026):* unchanged, delivered in part. The servings chosen when a recipe or a week is imported are now stored and shown again after a reload (PR #196).

### 5.5. Hands-free Cooking Mode & Timers
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

Hands-free Cooking Mode presents a recipe as a full-screen, high-contrast sequence of large step cards that can be read from across the kitchen counter. The cook moves between steps with oversized touch targets, the keyboard or optional Vietnamese voice commands, and the screen is kept awake for the whole session. Steps that mention a duration offer a one-tap timer, and several countdown timers can run in parallel with audible and visual alarms — for example, simmering a broth for 15 minutes while sautéing garlic for 2 minutes. The feature is needed because both surveyed competitors show recipes only as static pages that must be scrolled with wet or greasy hands, which leads to smudged devices, lost places in the recipe and burned food. Every cook at the stove benefits, especially beginners following an unfamiliar recipe and busy parents preparing several dishes at once.

*Final release (v3.0):* delivered as a frontend feature (spec `050`), open to Guests: step cards, concurrent timers, voice commands where the browser supports them, wake lock and session recovery. Recipes are read from a bundled seed of the catalogue instead of the recipe API, and the mode is opened from a meal-plan slot until the Recipe Detail page (PR #119) is merged.

*Final release (v3.1, 16/12/2026):* delivered completely: Cooking Mode reads the recipe from the recipe API and is started with "Bắt đầu nấu" on the Recipe Detail page (PR #150, PR #119).

*Final release (v3.2, 25/12/2026):* delivered completely. "Bắt đầu nấu" opens full screen where the browser allows it, overdue timers show how late they are, and leaving returns to the recipe page (PR #209).

### 5.6. Community Recipe Contribution
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

Community Recipe Contribution gives signed-in members with a verified email a six-step wizard to publish their own recipes: general information, structured ingredients with quantities and units, equipment, steps with optional photos and timers, an optional YouTube or TikTok link, and a final preview. Drafts are saved automatically so no input is lost, and each submission follows a clear lifecycle — Draft, Pending, Published, Rejected or Revision Requested, and Archived — that the author can track on a "My Recipes" page. Because every ingredient is stored as structured data rather than free text, contributed recipes can be scaled, merged into shopping lists, analysed for nutrition and used by the AI planner. The feature grows the catalogue through the community, the model MyFridgeFood proved effective, while avoiding Ăn Gì Ngon's one-way editorial approach that gives home chefs no voice. Recipe creators are the direct users, and every other user benefits from a larger and more diverse catalogue.

*Final release (v3.0):* delivered in part (spec `060`): the six-step wizard, automatic drafts with recovery on the device, submission (only with a verified e-mail; the recipe stays Pending until a moderator decides), withdrawal, resubmission after a revision request, ingredient proposals and the "My Recipes" page. Step photos, editing a published recipe, archiving, restoring, deleting and copying a rejected recipe are not built.

### 5.7. Social Cooksnaps & Reviews
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

Social Cooksnaps & Reviews let members rate a recipe from one to five stars, write a comment, share practical modifications such as an ingredient substitution, and upload a photo of the dish they actually cooked, called a Cooksnap. Ratings feed the recipe's average score, and a recipe needs at least three ratings before it can lead the "Top rated" ranking, so a single enthusiastic review cannot push it to the top. Cooksnaps give prospective cooks visual proof of how a recipe turns out in a real home kitchen rather than in a styled photograph. The PA1 survey showed that MyFridgeFood offers only stars and text comments and Ăn Gì Ngon has no community feedback at all, leaving users with no way to judge a recipe's reliability before cooking it. Home cooks gain trust and practical tips, while recipe creators receive the recognition and feedback that motivate them to keep publishing.

*Final release (v3.0):* delivered (spec `070`): ratings, reviews with substitution tips, up to three Cooksnaps, editing and deleting, sorting and filtering, "helpful" votes, reports with automatic hiding after 10 reports, and the rating summary. The review prompt at the end of Cooking Mode is not built.

*Final release (v3.1, 16/12/2026):* unchanged, delivered except the post-cooking prompt (`UC-070-06`, deferred). Writing, editing and reporting reviews and Cooksnaps needs a verified e-mail (PR #188).

*Final release (v3.2, 25/12/2026):* delivered completely. After cooking, a signed-in member who is not the author is invited once, on the Recipe Detail page, to write or update a review (`UC-070-06`, PR #209).

### 5.8. Custom Recipe Collections
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

Custom Recipe Collections let members save any published recipe with one tap and organise their saved recipes into named personal cookbooks such as "Quick 15-Minute Dinners" or "Tet Holiday Specials". A recipe can belong to several collections, and collections can be renamed, reordered or deleted without affecting the recipes themselves. Saved recipes stay connected to the rest of the product: a dish can be added to the meal plan or opened in Cooking Mode directly from a collection, and saved recipes act as preference signals for the AI planner. Both surveyed apps offer only a single flat bookmark list, which becomes unusable once a user has saved dozens of dishes. Regular home cooks who return to a familiar repertoire benefit most, as do dietary-restricted users who keep a vetted list of recipes they know are safe.

*Final release (v3.0):* **in progress** — the feature is in the open PR #134 and is not part of the delivered product.

*Final release (v3.1, 16/12/2026):* **delivered** — PR #134 was merged on 09/12/2026: one-tap save, the built-in list "Đã lưu", named collections and the "Đã lưu" pages `/saved` and `/saved/:id`.

### 5.9. Nutrition & Allergen Analyzer
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

The Nutrition & Allergen Analyzer estimates calories, protein, carbohydrates and fat per serving for every published recipe by sending its structured ingredient list to a large language model, and displays the result with a clear disclaimer that the figures are AI-generated estimates for reference only. It also shows allergen warning badges, but these badges are derived from the moderator-curated links between catalogue ingredients and allergens rather than from the model, so safety-critical information remains verifiable. The calorie estimates power the calorie filter in search and give users a basis for balancing their weekly plan. Neither MyFridgeFood nor Ăn Gì Ngon provides any nutritional or allergen information, which forces health-conscious users to calculate macros manually or rely on unverified sources. Fitness enthusiasts, people managing diet-related conditions and parents cooking for children with allergies are the main beneficiaries.

*Final release (v3.0):* **in progress** — estimation, validation, the nutrition block and allergen badges (US1 – US4) are in the open PR #143 and are not part of the delivered product; the administrator review of estimates is not built.

*Final release (v3.1, 16/12/2026):* **delivered** — PR #143 was merged on 13/12/2026: AI estimates with validation, the nutrition block, allergen warnings from the curated ingredient–allergen links, AI diet labels, the calories filter, day totals in the planner and the administrator page `/admin/nutrition` to review, recalculate and hide estimates.

### 5.10. Admin Content Moderation
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

Admin Content Moderation provides a back-office dashboard where moderators review every submitted recipe and approve it, reject it with a reason, or request revisions with notes before it reaches the public catalogue. Administrators also manage the shared taxonomies — categories, cuisines, tags, ingredients and their allergen links — handle reports about abusive reviews or Cooksnaps, and suspend or ban accounts that break community guidelines. A summary panel shows pending submissions, active users and popular recipes so that the team can see where attention is needed. The feature is necessary because open contribution without moderation, as observed on MyFridgeFood, lets spam, plagiarism and unsafe content reach users, and because the allergen data that protects users must be curated by people. Moderators and administrators use it directly, and every end user benefits from a clean, trustworthy catalogue.

*Final release (v3.0):* delivered (spec `100`): moderation queue with bulk actions and revisions, a separate queue for proposed ingredients (approve, merge, reject), reports about reviews and Cooksnaps (the API also takes reports about recipes and users), suspensions, bans and roles, taxonomies, featured recipes, dashboard and audit log. The nutrition page of the back office waits for `090`.

*Final release (v3.1, 16/12/2026):* unchanged, delivered; the nutrition page of the back office is now filled by `090`.

### 5.11. Feature Traceability
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

| # | Feature | User Needs (3.4) | PA1 Module | Specification(s) | Use Cases (Section 8) |
| :---: | :--- | :--- | :---: | :--- | :--- |
| 5.1 | User Authentication & Dietary Profile | N4 | 3.1 | `010-user-authentication-roles`, `011-user-profile-dietary` | `UC-010-01` – `05`, `UC-011-01` – `06` |
| 5.2 | Smart Recipe Discovery & Filters | N1, N4 | 3.2 | `020-recipe-search-filter` (pantry matching in a later increment) | `UC-020-01` – `06` |
| 5.3 | AI Weekly Meal Planner | N2, N4 | 3.3, Section 4 | `030-meal-planner`, `031-ai-weekly-meal-planner` | `UC-030-01` – `05`, `UC-031-01` – `06` |
| 5.4 | Smart Shopping List | N2 | 3.4 | `040-shopping-list` | `UC-040-01` – `05` |
| 5.5 | Hands-free Cooking Mode & Timers | N3 | 3.5 | `050-cooking-mode` | `UC-050-01` – `05` |
| 5.6 | Community Recipe Contribution | N5 | 3.6 | `060-recipe-editor` | `UC-060-01` – `07` |
| 5.7 | Social Cooksnaps & Reviews | N5, N6 | 3.7 | `070-review-cooksnap` | `UC-070-01` – `08` |
| 5.8 | Custom Recipe Collections | N7 | 3.8 | `080-bookmark-collection` | `UC-080-01` – `04` |
| 5.9 | Nutrition & Allergen Analyzer | N4 | 3.9 | `090-nutrition-analysis` | `UC-090-01` – `05` |
| 5.10 | Admin Content Moderation | N8 | 3.10 | `100-admin-moderation` (analytics and the audit trail are its User Story 6) | `UC-100-01` – `06` |

### 5.12. Final Release Status *(v3.2)*
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

The delivery assessment below was recorded on `89d5e8e` for version 3.2. Version 3.2.1 updates the evidence without changing that assessment. “Delivered” means the use cases run end to end. See Use-Case Model `v3.2`, Section 5 for individual statuses and Use-Case Specifications `v3.2.1`, Section 0 for screens, APIs and test evidence.

| # | Feature | Release status | Use cases implemented | Not delivered |
| :---: | :--- | :--- | :---: | :--- |
| 5.1 | User Authentication & Dietary Profile | Delivered | 11 of 11 | Deletion of accounts unverified after 7 days (NFR-PRV-07, deferred) |
| 5.2 | Smart Recipe Discovery & Filters | Delivered in part | 5 of 6 | Pantry matching (deferred); limit of 60 searches per minute (NFR-SEC-15, deferred) |
| 5.3 | AI Weekly Meal Planner | Delivered | 11 of 11 | — |
| 5.4 | Smart Shopping List | Delivered in part | 2 of 5 (+2 partial) | Offline mode and sync (deferred); clearing bought items, undo, aisle change; two-column print layout |
| 5.5 | Hands-free Cooking Mode & Timers | Delivered | 5 of 5 | — |
| 5.6 | Community Recipe Contribution | Delivered in part | 3 of 7 (+2 partial) | Step photos; edit published recipe; archive, restore, delete; copy a rejected recipe |
| 5.7 | Social Cooksnaps & Reviews | Delivered *(v3.2)* | 8 of 8 | — |
| 5.8 | Custom Recipe Collections | Delivered | 4 of 4 | — |
| 5.9 | Nutrition & Allergen Analyzer | Delivered | 5 of 5 | — |
| 5.10 | Admin Content Moderation | Delivered | 6 of 6 | Moderator presence notice (optional, deferred) |
| | **Total** | | **60 of 68 (+4 partial, 4 deferred)** | |

### 5.13. Trace from Feature to Test *(v3.2.1)*
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Each row links a feature to its use cases, requirements, pull requests and tests. `TC` refers to [test-cases.md](../test/test-cases.md). The team recorded 2,232 passing backend tests on `1479de9`. Build `89d5e8e` had the same application code. After #219 and #224, the current candidate [`f9ed936c`](https://wikicook.atlassian.net/browse/SCRUM-101?focusedCommentId=10176) passed 244 targeted frontend tests, the frontend build, fresh installation and PA4 upgrade. See Use-Case Specifications `v3.2.1`, Section 0 for the scope of each run.

| Feature | Use cases | User stories and FR | Main pull requests | Tests → last recorded result | Status on the RC |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 5.1 User Authentication & Dietary Profile | `UC-010-01` – `05`, `UC-011-01` – `06` | `010` US1 – US5, FR-001 – FR-026; `011` US1 – US5, FR-001 – FR-042 | #89, #95, #96, #97, #136, #139, #187, #200, #224 | `011-traceability.md` (40/40 scenarios); `RegistrationIT`, `EmailVerificationIT`, `PermissionMatrixIT`; `TC` §5.5.1 (`1479de9`, 25/12): 22 Pass, 1 Fail (fixed by PR #224, retest pending), 1 Blocked | Implemented 11/11; deletion of unverified accounts not built |
| 5.2 Smart Recipe Discovery & Filters | `UC-020-01` – `06` | `020` US1 – US4, FR-001 – FR-026 | #78, #82, #119, #196, #213, #214 | `RecipeSearchControllerIT`; `scrum-105-rc-retest-2026-12-23.md` on `d6d6230` (25/12): 12/12 Pass | Implemented 5/6; `UC-020-05` Deferred |
| 5.3 AI Weekly Meal Planner | `UC-030-01` – `05`, `UC-031-01` – `06` | `030` US1 – US7, FR-001 – FR-032; `031` US1 – US8, FR-001 – FR-041 | #62, #64, #79, #145, #196, #203 | `DraftSafetyIT`, `GenerationServiceFallbackTest`; `TC` §4.4.2 (`fce8a54`, 20/12, mock AI): 12 Pass, 2 Blocked (live AI) | Implemented 11/11 |
| 5.4 Smart Shopping List | `UC-040-01` – `05` | `040` US1 – US5, FR-001 – FR-025 | #63, #119, #175, #189, #196 | `MealPlanImportIT`, `F1_CrossRequestImportMergesIT`; `rc-mock-2026-12-18.md`, `pa5-integration-2026-12-18.md`: import Pass | Implemented 2/5; `UC-040-03`, `05` Partial; `UC-040-04` Deferred |
| 5.5 Hands-free Cooking Mode & Timers | `UC-050-01` – `05` | `050` US1 – US5, FR-001 – FR-019 | #86, #150, #209, #212 | `CookingShell.integration.test.tsx`, `timerEngine.test.ts`; `TC` §6.5 (`84f1c17`, 23/12): 9 Pass, 6 Fail; the six pass in the defect retest on `1479de9` (25/12) | Implemented 5/5 |
| 5.6 Community Recipe Contribution | `UC-060-01` – `07` | `060` US1 – US6, FR-001 – FR-033 | #128, #129, #157, #168 | `RecipeLifecycleServiceTest`, `RecipeDraftControllerIT`; `scrum-94-pre-rc-2026-12-18.md`, `rc-mock-2026-12-18.md`: Pass; `scrum-93-t042-2026-12-25.md` (`1479de9`): 12/12 API calls Pass | Implemented 3/7; `UC-060-03`, `04` Partial; `UC-060-05`, `06` Deferred |
| 5.7 Social Cooksnaps & Reviews | `UC-070-01` – `08` | `070` US1 – US6, FR-001 – FR-025 | #93, #98, #188, #190, #209, #219 | `ReviewControllerIT`, `ReviewReportControllerIT`; `TC` §8 (`cb7a041`, 06/12): 14 Pass, 4 Fail (fixed), 3 Not Run; focused retest §8.5.1 (`1479de9`, 25/12): 20 checks Pass; owner menu after a slow reload fixed by PR #219, retest pending | Implemented 8/8 |
| 5.8 Custom Recipe Collections | `UC-080-01` – `04` | `080` US1 – US5, FR-001 – FR-026 | #134 | `CollectionApiIT`, `SavedRecipeIT`; `test-report.md` SMK-080-01 – 04 (`9153e21`, 16/12): 4 Pass | Implemented 4/4 |
| 5.9 Nutrition & Allergen Analyzer | `UC-090-01` – `05` | `090` US1 – US7, FR-001 – FR-027 | #143, #189, #191 | `090-nutrition-traceability.md`; `090-nutrition-acceptance.md` (16/12): 18 Pass, 3 partial, 6 skipped or not run, 2 not runnable | Implemented 5/5 |
| 5.10 Admin Content Moderation | `UC-100-01` – `06` | `100` US1 – US6, FR-001 – FR-020 | #123, #132, #138, #205 | `AdminModerationControllerIT`, `AdminReportControllerIT`, `AuditLogIT`; `test-report.md` SMK-100-01 – 05 (`9153e21`, 16/12): 5 Pass | Implemented 6/6 |

**Deferred, not part of the release:** `UC-020-05` pantry matching, `UC-040-04` offline shopping list, `UC-060-05` editing a published recipe, `UC-060-06` archiving, restoring or deleting a recipe.

---

## 6. USER WORKFLOW DIAGRAMS
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

The two diagrams below show how the features in Section 5 combine into end-to-end user journeys. Node colours indicate who performs each step: **orange** — the user, **blue** — the WikiCook system, **purple** — the AI services (embedding and LLM), **yellow** — decisions.

### 6.1. Workflow 1 — AI Meal Planning & Grocery Shopping
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

```mermaid
flowchart TD
    S(["Member opens the Weekly Meal Planner<br/>and selects Generate with AI"])
    P1["1. Review the constraint dialog pre-filled<br/>from the dietary profile: servings,<br/>allergens, diet type, max cooking time"]
    D1{"2. Constraints valid?"}
    P2["3. Encode constraints as a query vector"]
    P3["4. RAG retrieval: similarity search<br/>over published recipes in pgvector"]
    P4["5. Hard-filter candidates: remove allergens,<br/>excluded ingredients, over-time recipes"]
    D2{"6. Enough candidates<br/>for the selected slots?"}
    R1["Suggest relaxing constraints"]
    P5["7. LLM arranges candidates into a<br/>7-day x 3-meal draft as structured JSON"]
    D3{"LLM responded<br/>in time?"}
    F1["Fallback: show error, manual<br/>planner stays fully usable"]
    P6["8. Validate every pick: recipe exists,<br/>is published, breaks no constraint"]
    P7["9. Show draft on the calendar with AI labels;<br/>invalid picks become empty slots to fill manually"]
    D4{"10. Satisfied<br/>with the draft?"}
    U1["Swap, move or remove a dish"]
    P8["11. Confirm: save the meal plan"]
    P9["12. Build shopping list: scale to servings,<br/>merge duplicates, convert units"]
    P10["13. Group items by supermarket aisle"]
    E(["Aisle-grouped checklist ready for the store"])

    S --> P1 --> D1
    D1 -- "No" --> P1
    D1 -- "Yes" --> P2 --> P3 --> P4 --> D2
    D2 -- "No" --> R1 --> P1
    D2 -- "Yes" --> P5 --> D3
    D3 -- "No, after retry" --> F1
    D3 -- "Yes" --> P6 --> P7 --> D4
    D4 -- "Edit" --> U1 --> P7
    D4 -- "Regenerate" --> P1
    D4 -- "Confirm" --> P8 --> P9 --> P10 --> E

    classDef user fill:#ffedd5,stroke:#ea580c,color:#7c2d12
    classDef system fill:#e0f2fe,stroke:#0284c7,color:#0c4a6e
    classDef ai fill:#ede9fe,stroke:#7c3aed,color:#4c1d95
    classDef decision fill:#fef3c7,stroke:#d97706,color:#78350f
    class S,P1,U1,P8,E user
    class P4,R1,F1,P6,P7,P9,P10 system
    class P2,P3,P5 ai
    class D1,D2,D3,D4 decision
```

| Step | Actor | Description | Feature | Use Case(s) |
| :---: | :--- | :--- | :---: | :--- |
| 1–2 | Member | Confirms or adjusts the constraints pre-filled from the dietary profile; invalid input (no day selected, servings out of range) is rejected before any AI call. | 5.1, 5.3 | `UC-031-01` |
| 3–4 | AI services | The constraints are embedded and used to retrieve semantically similar published recipes from the `pgvector` index (RAG), so the LLM only ever sees real WikiCook recipes. | 5.3 | `UC-031-01`, `UC-031-06` |
| 5–6 | System | Allergens, excluded ingredients and over-time recipes are removed as hard rules; if too few candidates remain, the user is asked to relax constraints instead of receiving a repetitive or unsafe plan. | 5.3 | `UC-011-05` (included by `UC-031-01`) |
| 7 | AI services | The LLM arranges the candidates into a draft for the selected days and meals, aiming for variety and ingredient reuse; on timeout or malformed output the call is retried once, then the manual planner is offered. | 5.3 | `UC-031-01`; fallback `UC-031-04`, `UC-030-01` |
| 8–9 | System | Every pick is checked against the database; invalid picks are never shown and their slots are flagged for manual selection. | 5.3 | `UC-031-03` |
| 10 | Member | Swaps, moves or removes dishes with the normal planner tools, regenerates, or confirms the draft. | 5.3 | `UC-031-02` |
| 11–13 | System | The confirmed plan is saved and its ingredients are scaled, merged and grouped by supermarket aisle into the Smart Shopping List. | 5.4 | `UC-030-05`, `UC-040-02`, `UC-040-03` |

*Final release (v3.0):* steps 1–11 run on the final product. Steps 12–13 do not: the planner hands the week over (`UC-030-05`, partial), but the meal-plan import into the shopping list is in PR #119 and aisle grouping is not built (Section 5.12).

*Final release (v3.1, 16/12/2026):* steps 11–13 now run: the confirmed week is sent to the shopping list, scaled and merged (PR #119). The list can be viewed dish by dish ("Theo món") or by supermarket aisle ("Đi chợ (gộp theo quầy)", PR #189).

### 6.2. Workflow 2 — Pantry Search & Hands-free Cooking
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

```mermaid
flowchart TD
    S(["Cook opens WikiCook in the kitchen"])
    U1["1. Select on-hand ingredients<br/>as chips with auto-suggest"]
    P1["2. Pantry matching: rank published recipes<br/>by ingredient coverage; hide recipes that<br/>conflict with the dietary profile"]
    D1{"3. Suitable<br/>recipe found?"}
    U2["Add ingredients or loosen filters"]
    U3["4. Open the recipe: missing ingredients,<br/>total time, nutrition and allergen badges"]
    P2["5. Start Hands-free Cooking Mode:<br/>full screen, large text, screen kept awake"]
    U4["6. Go to the next step by large button,<br/>keyboard or voice command"]
    D2{"7. Step has<br/>a duration?"}
    P3["8. Start a countdown timer;<br/>several timers run in parallel"]
    A1["Alarm sounds and flashes<br/>when a timer ends"]
    D3{"9. Last step<br/>completed?"}
    P4["10. Finish the cooking session"]
    D4{"11. Share<br/>the result?"}
    U5["12. Upload a Cooksnap photo<br/>with rating and tip"]
    P5["13. Cooksnap appears on the recipe;<br/>reports go to moderation"]
    E(["Done"])

    S --> U1 --> P1 --> D1
    D1 -- "No" --> U2 --> U1
    D1 -- "Yes" --> U3 --> P2 --> U4 --> D2
    D2 -- "Yes" --> P3 --> D3
    P3 -. "runs in background" .-> A1
    D2 -- "No" --> D3
    D3 -- "No" --> U4
    D3 -- "Yes" --> P4 --> D4
    D4 -- "Yes" --> U5 --> P5 --> E
    D4 -- "No" --> E

    classDef user fill:#ffedd5,stroke:#ea580c,color:#7c2d12
    classDef system fill:#e0f2fe,stroke:#0284c7,color:#0c4a6e
    classDef decision fill:#fef3c7,stroke:#d97706,color:#78350f
    class S,U1,U2,U3,U4,U5,E user
    class P1,P2,P3,A1,P4,P5 system
    class D1,D2,D3,D4 decision
```

| Step | Actor | Description | Feature | Use Case(s) |
| :---: | :--- | :--- | :---: | :--- |
| 1–3 | Cook | Picks the ingredients at hand; WikiCook ranks published recipes by coverage and, for signed-in users, hides recipes that conflict with the dietary profile. If nothing fits, the cook adds ingredients or loosens filters. | 5.1, 5.2 | `UC-020-05` *(planned increment)*, `UC-020-03`; in the current release `UC-020-01`, `UC-020-02` |
| 4 | Cook | Reviews the recipe, including any missing ingredients, total time, estimated nutrition and allergen badges. | 5.2, 5.9 | `UC-020-06`, `UC-090-01`, `UC-090-04` |
| 5–6 | System, Cook | Cooking Mode opens full screen and keeps the display awake; the cook advances with large buttons, the keyboard or a voice command, without precise touch. | 5.5 | `UC-050-01`, `UC-050-02`, `UC-050-04` |
| 7–8 | System | A step with a duration offers a timer; timers keep running in the background while the cook moves on, and each one raises an audible and visual alarm when it ends. | 5.5 | `UC-050-03` |
| 9–10 | Cook | The loop repeats until the last step is completed and the session ends. | 5.5 | `UC-050-02`, `UC-050-05` |
| 11–13 | Cook, System | The cook optionally posts a Cooksnap with a rating and tip (sign-in required); it appears on the recipe, and other users can report it to moderators. | 5.7, 5.10 | `UC-070-06`, `UC-070-01`, `UC-070-02`, `UC-070-05`, `UC-100-02` |

*Note (Second Edition):* steps 1–3 describe pantry matching, which is a planned increment (Section 5.2). Until it is specified, the same journey starts with a keyword search and filters (`UC-020-01`, `UC-020-02`), and the rest of the workflow is unchanged.

*Final release (v3.0):* on the final product, step 4 shows only the reviews of the recipe (full detail page in PR #119, nutrition and allergen badges in PR #143), Cooking Mode (steps 5–10) is opened from a meal-plan slot, and step 11 has no prompt at the end of cooking (`UC-070-06` not built); the cook posts a review with Cooksnaps from the recipe's review page instead (`UC-070-01`, `UC-070-02`).

*Final release (v3.1, 16/12/2026):* step 4 shows the full Recipe Detail page with nutrition and allergen warnings, and Cooking Mode (steps 5–10) is started from it. Step 11 still has no prompt at the end of cooking (`UC-070-06`, deferred); the cook reviews from the recipe page.

*Final release (v3.2, 25/12/2026):* at step 11 the recipe page now shows the review prompt after cooking (`UC-070-06`, PR #209).

---

## 7. NON-FUNCTIONAL REQUIREMENTS
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Lê Quốc Hưng (LqHung06)*

This section defines the quantifiable non-functional requirements (NFRs) of WikiCook. Every requirement has a numeric threshold, a stated measurement method and a traceable source, so that the Test Owner can decide pass or fail without interpretation. Requirements are grouped by the quality characteristics of ISO/IEC 25010. Detailed behavior of each feature remains in the specifications under `specs/`; this section consolidates and, where necessary, unifies their numeric thresholds.

### 7.1. Applicable Standards
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Lê Quốc Hưng (LqHung06)*

| Standard | Version / Level | How it is used in this section |
| :--- | :--- | :--- |
| **ISO/IEC 25010** | Product quality model | Classification framework for the requirement groups in Sections 7.3–7.10. |
| **WCAG** (W3C) | 2.1, Level AA | Target for accessibility (Section 7.6). Spec 050 additionally requires a contrast ratio of 7:1 (the WCAG 2.1 AAA level) in the cooking-mode high-contrast theme. |
| **OWASP Top 10** | 2021 | Reference list of web-application risks for injection, broken access control, authentication failures and security misconfiguration (Section 7.4). |
| **OpenAPI Specification** | 3.x | Format of the REST API documentation required by the constitution (Section 7.8). |
| **OAuth 2.0** | RFC 6749 | Protocol of "Sign in with Google" (spec 010 FR-018); its unavailability is covered in Section 7.5. |
| **ISO/IEC/IEEE 29148** | Requirements engineering | Course reference for writing complete, verifiable requirements (see Section 1.4). |

### 7.2. Conventions and Measurement Baseline
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Lê Quốc Hưng (LqHung06)*

- **Source column.** `Constitution` = `src/constitution.md`; `Spec nnn` = `specs/nnn-*/spec.md` with the FR, NFR or SC number; `Plan` = `docs/management/project-plan.md`; `Proposal` = `docs/requirements/project-proposal.md`; `Test plan` = `docs/test/test-plan.md`. **`Proposed (SCRUM-36)`** marks a threshold or condition that no earlier document states; the team approves or rejects it during review of this section.
- **Reference load.** All performance thresholds are measured with **100 concurrent users**, the load of the Release Candidate acceptance gate (Plan 4.4.2). Specs 010, 030 and 080 express their performance NFRs "up to 200 concurrent users"; for verification this section supersedes that figure with 100, and the specs are to be aligned in a later change.
- **Percentiles.** "95%" and "P95" mean that at least 95% of measured requests meet the threshold. "P90" means 90%.
- **Non-AI endpoint.** Any REST endpoint that does not call the LLM or embedding service.
- **Reference environment.** Docker Compose staging (Plan 4.4.6) with seeded data and the Mock LLM, unless a row states otherwise.

### 7.3. Performance Efficiency
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Lê Quốc Hưng (LqHung06)*

| ID | Requirement | Metric & Threshold | Measurement Method | Source |
| :--- | :--- | :--- | :--- | :--- |
| **NFR-PERF-01** | Pages load quickly on a mobile network. | 95% of page loads reach Largest Contentful Paint ≤ 2.0 s. | Lighthouse (mobile profile, simulated 4G, cold cache) on the home, search results, planner, shopping list and collections pages, run on the demo machine. | Plan 4.4.2 (RC gate: page load < 2.0 s); 4G condition: Proposed (SCRUM-36) |
| **NFR-PERF-02** | Non-AI API calls respond promptly. | P95 server response time < 500 ms for every non-AI endpoint, except those with their own threshold in NFR-PERF-03 and NFR-PERF-04 and in the rows for drafts, planner and collections below. | k6 script at 100 virtual users for 10 minutes (20 virtual users for 5 minutes at Build v0.8) against the reference environment. | Plan 4.4.2 (v0.8 and RC gates) |
| **NFR-PERF-03** | Recipe search returns results promptly. | P95 response time < 1.0 s with a catalogue of 10,000 published recipes. | k6 at 100 virtual users on a synthetic dataset of 10,000 published recipes, with keyword and filter combinations. | Constitution V; Spec 020 NFR-001, SC-001 |
| **NFR-PERF-04** | Sign-in completes promptly. | 95% of sign-in attempts complete in < 2.0 s. | k6 at 100 virtual users submitting valid credentials; time from request to response. | Spec 010 NFR-004 |
| **NFR-PERF-05** | The system sustains the reference load. | 100 concurrent users for 10 minutes with NFR-PERF-02 met throughout. | k6 load test before the RC tag. | Plan 4.4.2 (RC gate) |
| **NFR-PERF-06** | Server errors stay rare under load. | Error rate < 1% of requests (HTTP 5xx), excluding AI endpoints, at 100 concurrent users over 10 minutes. | k6 error-rate counter on the load test of NFR-PERF-05. | Plan 4.4.2 (RC gate) |
| **NFR-PERF-07** | The meal planner shows and saves quickly. | 95% of week views fully shown in ≤ 2.0 s; 95% of edits confirmed as saved in ≤ 1.0 s. | k6 against the week-view and plan-item endpoints at 100 virtual users, plus Lighthouse for the view. | Spec 030 NFR-001 |
| **NFR-PERF-08** | Saving recipes and opening collections is immediate. | Save icon changes state ≤ 100 ms after a tap; 95% of saves and dialog confirmations stored in ≤ 1.0 s; 95% of collection pages fully shown in ≤ 2.0 s, with lists at their limits (1,000 saved recipes). | Browser performance trace for the icon; k6 for saves and pages at 100 virtual users. | Spec 080 NFR-001, SC-001 |
| **NFR-PERF-09** | The profile page and dietary-profile save are quick. | 95% of profile page loads and dietary-profile saves complete in < 1.0 s. | k6 at 100 virtual users. | Spec 011 NFR-001 |
| **NFR-PERF-10** | Ingredient suggestions on the profile appear quickly. | 95% of suggestion responses ≤ 300 ms with a catalogue of 10,000 ingredients. | k6 on the suggestion endpoint with a synthetic catalogue of 10,000 ingredients. | Spec 011 NFR-001, SC-007 |
| **NFR-PERF-11** | Saving a recipe draft is quick. | 95% of draft saves complete in < 2.0 s (image uploads excluded). | k6 at 100 virtual users on the draft-save endpoint. | Spec 060 NFR-002 |
| **NFR-PERF-12** | Ingredient suggestions in the recipe wizard appear quickly. | Suggestions shown ≤ 500 ms after the user pauses typing. | Playwright timing from the last keystroke to the rendered list. | Spec 060 NFR-002 |
| **NFR-PERF-13** | Shopping-list check-off feels instant. | Checkbox state, strikethrough and progress bar update in < 50 ms. | Browser performance trace on a mid-tier mobile device. | Spec 040 FR-014, SC-002 |
| **NFR-PERF-14** | A weekly shopping list is aggregated quickly. | Aggregation, unit normalization and aisle sorting of a 21-meal plan (80–120 raw ingredients) in < 1.0 s. | Automated timing test on the aggregation function with a fixture of 100 raw ingredients. | Spec 040 SC-004 |
| **NFR-PERF-15** | Cooking-mode steps change instantly. | Step transition by touch, keyboard or voice in < 100 ms. | Browser performance trace on a mid-tier mobile device. | Spec 050 NFR-002 |
| **NFR-PERF-16** | Cooking timers stay accurate. | Cumulative drift < 1.0 s over any 60-minute interval; alarm starts ≤ 1.0 s after 00:00. | Automated test comparing timer end time with the system clock over 60 minutes. | Spec 050 NFR-003, SC-004 |

### 7.4. Security
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Lê Quốc Hưng (LqHung06)*

| ID | Requirement | Metric & Threshold | Measurement Method | Source |
| :--- | :--- | :--- | :--- | :--- |
| **NFR-SEC-01** | Passwords are stored only as adaptive hashes. | Hash cost factor = 12; 0 passwords stored or logged in readable form. | Unit test asserting the configured cost factor; inspection of database rows and application logs. | Constitution IV; Plan glossary (BCrypt cost 12); Spec 010 NFR-001 |
| **NFR-SEC-02** | Passwords and identifiers have bounded sizes. | Password 8–128 characters with at least 1 letter and 1 digit; email ≤ 254 characters; display name ≤ 50 characters; 100% of out-of-range values rejected. | Boundary-value unit and API tests. | Spec 010 FR-004, Edge Cases |
| **NFR-SEC-03** | Sessions expire on inactivity. | A session without "Remember me" ends after 24 hours of inactivity or when the browser closes; a session with "Remember me" lasts at most 30 days. | Integration test with a controllable clock; manual browser restart test. | Spec 010 FR-009 |
| **NFR-SEC-04** | Access changes take effect immediately. | A role change, suspension or ban applies from the affected user's next request (0 privileged requests accepted afterwards); after a password change or reset, 100% of the user's other sessions are rejected on their next request. | Integration test with two sessions of one account. | Spec 010 FR-016, FR-024; Spec 011 SC-005 |
| **NFR-SEC-05** | Repeated sign-in failures lock the account. | 5 consecutive failed sign-ins within 15 minutes lock the account for 15 minutes and send 1 notification email; lockout works in 100% of tests. | Integration test with 5 wrong passwords, then a correct one. | Spec 010 FR-012, SC-005 |
| **NFR-SEC-06** | Email requests are rate limited. | At most 3 verification or password-reset emails per 15 minutes per email address; the 4th request is refused. | Integration test with 4 consecutive requests. | Spec 010 FR-017 |
| **NFR-SEC-07** | One-time links expire. | Verification link valid 24 hours; password-reset link valid 30 minutes; each usable once; a newer reset link invalidates earlier ones. | Integration test with a controllable clock. | Spec 010 FR-005, FR-015 |
| **NFR-SEC-08** | All traffic is encrypted in transit. | 100% of authentication and API requests served over TLS. | Scan of the deployed configuration; request to the plain-HTTP port must redirect or be refused. | Spec 010 NFR-002; Architecture |
| **NFR-SEC-09** | Sign-in and reset do not reveal registered emails. | 0 differences in status code and response body between registered and unregistered emails; median response-time difference ≤ 100 ms. | Automated test comparing 100 request pairs. | Spec 010 NFR-003, SC-004; timing bound: Proposed (SCRUM-36) |
| **NFR-SEC-10** | Permissions are enforced on the server. | 100% of protected actions in the permission matrix refused for unauthorized roles; 100% of invalid recipe status transitions sent directly to the API refused. | RBAC matrix integration tests, one account per role. | Spec 010 FR-021, SC-004; Spec 060 FR-003, SC-005 |
| **NFR-SEC-11** | User input cannot alter queries or run as code. | 100% of user-input endpoints validated on the server; 0 queries built by string concatenation; 0 stored or reflected script payloads executed in a test set of 20 payloads; 0 High or Critical alerts in an automated scan. | Static search for concatenated queries; payload tests; OWASP ZAP baseline scan. | Constitution IV; Spec 020 NFR-004; Test plan (ZAP scan); scan threshold: Proposed (SCRUM-36) |
| **NFR-SEC-12** | Secrets stay out of the repository. | 0 secrets (database password, JWT secret, OAuth client secret, LLM API key) committed; only `.env.example` present. | Repository secret scan in CI. | Constitution IV |
| **NFR-SEC-13** | Errors do not disclose internals. | 0 stack traces or internal class names in client-visible error responses. | API tests that force exceptions and inspect responses. | Constitution IV |
| **NFR-SEC-14** | Uploaded images are verified. | 100% of files that are not JPEG, PNG or WebP, or are larger than 5 MB, refused; the real file type is verified on the server. | API tests with renamed and oversized files. | Spec 011 FR-004, SC-003; Spec 060 FR-014, SC-003 |
| **NFR-SEC-15** | Abusive request volumes are limited. | Search: 60 requests per minute per client; profile saves and avatar uploads: 20 per hour per user; recipe submissions: 10 per day and 20 open drafts per user. | Integration tests that exceed each limit by one request. | Spec 020 NFR-007; Spec 011 NFR-008; Spec 060 FR-030 |
| **NFR-SEC-16** | Security events are auditable. | Audit entries for sign-in successes and failures, lockouts, password resets, role changes, suspensions and bans retained ≥ 90 days and viewable by Administrators. | Integration test; retention check on seeded entries. | Spec 010 FR-025, NFR-008 |

### 7.5. Reliability & Availability
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Lê Quốc Hưng (LqHung06)*

WikiCook runs on free-tier and local infrastructure (Plan CON-03) and depends on external AI and sign-in providers whose uptime the team cannot control. This section therefore does not set a percentage uptime; it sets the behavior on failure, recovery time and stability evidence that the team can verify.

| ID | Requirement | Metric & Threshold | Measurement Method | Source |
| :--- | :--- | :--- | :--- | :--- |
| **NFR-REL-01** | An AI failure is reported, not hidden. | When the AI service fails or times out, the user gets a backup draft marked "Tạo tự động, không dùng AI", or an error message if no backup draft can be built *(v3.2)*; the AI attempt ends within 60 s; the attempt is not counted toward the generation limit; 100% of manual planner actions still succeed. | Integration test with the LLM disconnected (`LLM_MODE=offline`) followed by manual planner operations. | Spec 031 FR-023, FR-026, FR-027, US6 |
| **NFR-REL-02** | An AI outage does not affect other features. | 0 failures of non-AI endpoints attributable to the LLM or embedding service being unreachable; NFR-PERF-06 still met. | k6 load test of non-AI endpoints with `LLM_MODE=offline`. | Spec 031 NFR-006; Plan 4.4.4 |
| **NFR-REL-03** | Sign-in survives a Google outage. | 100% of email-and-password sign-ins succeed while the Google provider is unreachable. | Integration test with the OAuth provider stubbed as unreachable. | Spec 010 NFR-005 |
| **NFR-REL-04** | Multi-step changes are all-or-nothing. | 0 dishes lost or duplicated by failed moves and swaps; 0 half-deleted accounts after a forced mid-way failure; 0 recipes left half-added across "Đã lưu" and collections. | Fault-injection integration tests that abort each operation midway. | Spec 030 NFR-005, SC-005; Spec 011 NFR-007, SC-006; Spec 080 NFR-007 |
| **NFR-REL-05** | Typed recipe content is never lost. | 0 characters lost in tests that drop the network, close the tab or expire the session during editing. | Playwright scenarios with network and session interruption. | Spec 060 NFR-001, SC-002 |
| **NFR-REL-06** | The shopping list works without a connection. | 100% of offline check-offs, quantity edits and added items preserved locally and synchronized ≤ 3.0 s after the connection returns. | Playwright with the network switched off and on; timing of the synchronization request. | Spec 040 FR-021, SC-003 |
| **NFR-REL-07** | Cooking mode works without a connection and survives reloads. | 100% of step navigation and timer functions work offline once the recipe has loaded; 100% of step index and timer state restored when reopened within 4 hours. | Playwright offline test; page-reload test within and after the 4-hour window. | Spec 050 NFR-004, SC-005 |
| **NFR-REL-08** | Online-only pages recover automatically. | When the connection is lost, the planner and collection pages show the offline message instead of content and accept 0 edits; content returns ≤ 5 s after the connection returns. | Playwright with the network switched off and on. | Spec 030 SC-006; Spec 080 SC-009 |
| **NFR-REL-09** | A faulty release can be rolled back quickly. | Rollback to the previous tagged build in ≤ 10 minutes. | Timed rollback drill: switch the image tags and restart the stack. | Plan 4.4.7 (contingency measure 1) |
| **NFR-REL-10** | The stack starts from a clean clone. | `docker compose up` brings the `db`, `app` and `web` containers to `healthy` in ≤ 5 minutes (the `app` applies the Flyway migrations on startup), and the standalone Flyway `migrate` job (`docker compose run --rm migrate`, Compose profile `tools`) exits with code 0; `GET /actuator/health` reports `UP`, with the `db` health indicator part of that status (component details are not exposed in `Build v0.5`). Redis is not part of `Build v0.5`; it joins the stack in `Build v0.8 Beta`. | Timed run on a clean clone. | Plan 4.4.2 (Build v0.5 gate) |
| **NFR-REL-11** | The release is stable for the demo. | All 10 demo scenarios D1–D10 pass in 2 consecutive dry runs; 0 open S1 or S2 defects at the RC gate. | Dry runs on the primary and backup demo machines; Jira defect report. | Plan 4.4.2 (RC gate), 4.4.7 |

### 7.6. Usability & Accessibility
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Lê Quốc Hưng (LqHung06)*

| ID | Requirement | Metric & Threshold | Measurement Method | Source |
| :--- | :--- | :--- | :--- | :--- |
| **NFR-USA-01** | Pages conform to WCAG 2.1 Level AA. | 0 critical or serious violations on the sign-in, search, recipe detail, planner, shopping list, cooking mode, recipe wizard, collections and profile pages. | axe-core automated scan on each listed page, plus manual review of the keyboard and screen-reader checks below. | Proposed (SCRUM-36) |
| **NFR-USA-02** | Text is legible. | Contrast ratio ≥ 4.5:1 for normal text and ≥ 3:1 for large text; ≥ 7:1 for instruction text in the cooking-mode high-contrast theme. | Automated contrast check in axe-core; contrast analyzer on the high-contrast theme. | WCAG 2.1 SC 1.4.3 (Proposed, SCRUM-36); Spec 050 NFR-001 |
| **NFR-USA-03** | Cooking text is readable from a distance. | Instruction text readable from 1.5 m on a 6-inch mobile viewport. | Manual test with 5 participants at 1.5 m. | Spec 050 NFR-001 |
| **NFR-USA-04** | Every action works from the keyboard. | 100% of actions in the sign-in, sign-up, search, planner (including moving dishes), recipe wizard, collections and profile flows completed with the keyboard only; every field has a visible label; every error is announced next to its field. | Manual keyboard walkthrough plus a screen-reader check of each flow. | Spec 010 NFR-007; Spec 011 NFR-006; Spec 020 NFR-006; Spec 030 NFR-003; Spec 060 NFR-006; Spec 080 NFR-006 |
| **NFR-USA-05** | Touch targets fit wet or gloved hands. | Minimum target size 44 × 44 px for search, filter, profile and save controls; 48 × 48 px for shopping-list checkboxes; 64 × 64 px for cooking-mode navigation. | Automated bounding-box check in Playwright on a 360 px viewport. | Spec 011 NFR-002; Spec 020 NFR-002; Spec 080 NFR-004; Spec 040 FR-013; Spec 050 FR-007 |
| **NFR-USA-06** | The interface is in Vietnamese. | 100% of user-visible strings are Vietnamese and kept in one shared string store. | Static scan for string literals in components; manual review. | Constitution V; Spec 011 NFR-003 |
| **NFR-USA-07** | A loading state appears without delay. | A skeleton or progress state is shown ≤ 300 ms after a navigation or search starts. | Playwright timing with a throttled network. | Spec 011 FR-039; Spec 020 Edge Cases |
| **NFR-USA-08** | New users complete core tasks unaided. | ≥ 90% of test participants complete sign-up and sign-in on the first attempt; ≥ 90% find a recipe matching three criteria in < 30 s; ≥ 90% create and submit a recipe with 8 ingredients and 6 steps in < 10 minutes. | Usability test with at least 5 participants per task. | Spec 010 SC-003; Spec 020 SC-003; Spec 060 SC-001 |

### 7.7. Compatibility & Platform
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Lê Quốc Hưng (LqHung06)*

| ID | Requirement | Metric & Threshold | Measurement Method | Source |
| :--- | :--- | :--- | :--- | :--- |
| **NFR-COM-01** | The application runs on the supported browsers. | Chrome 100+, Edge 100+, Firefox 100+, Safari 15+, iOS Safari 15+ and Android Chrome 100+; 100% of demo scenarios D1–D10 pass on each. | Playwright on the current Chromium, Firefox and WebKit engines; manual smoke test of D1–D10 on the minimum versions available to the team. | Proposal 2.2; Vision 3.3 |
| **NFR-COM-02** | The application runs on the supported operating systems. | Windows, macOS, Linux, Android and iOS (5 families); D1–D10 pass on at least 1 device of each family available to the team. | Manual smoke test. | Proposal 2.2; Vision 3.3 |
| **NFR-COM-03** | The layout adapts to the screen. | Every screen usable with 0 horizontal page scroll and 0 overlapping controls from 360 px to 3840 px width. | Playwright screenshots at 360, 768, 1280 and 3840 px. | Constitution V; Proposal 2.2; Vision 3.3 |
| **NFR-COM-04** | Missing browser features degrade gracefully. | 0 crashes when Screen Wake Lock, vibration or speech recognition is unavailable; 100% of these cases show the fallback notice or visual alternative. | Tests with each API stubbed as absent. | Spec 050 FR-004, NFR-005 |
| **NFR-COM-05** | Offline features have enough local storage. | Offline shopping list needs ≥ 1.0 MB of IndexedDB; cooking-mode sessions need ≥ 50 KB of local storage; 0 data loss at these quotas. *(v3.1: the offline shopping list is deferred, so only the cooking-mode quota applies to the final product.)* | Tests with the browser storage quota limited to these values. | Spec 040 Assumptions; Spec 050 Assumptions |
| **NFR-COM-06** | The platform runs locally in containers. | PostgreSQL 16, backend and frontend start from one Docker Compose file on Windows, macOS and Linux. *(v3.0: Redis 7 removed; the product does not use it.)* | Run of the Compose file on each operating system. | Constitution (technical constraints); Plan 4.4.6 |

### 7.8. Maintainability
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Lê Quốc Hưng (LqHung06)*

| ID | Requirement | Metric & Threshold | Measurement Method | Source |
| :--- | :--- | :--- | :--- | :--- |
| **NFR-MNT-01** | Business logic is covered by tests (line). | Line coverage ≥ 70% of the `service` package; the build fails below this value. At Build v0.8 the value applies to the modules implemented so far; at Build v1.0 RC to all backend business logic. | JaCoCo report in the CI pipeline. | Constitution II; Plan 4.4.2 |
| **NFR-MNT-02** | Business logic is covered by tests (branch). | Branch coverage ≥ 70% of the `service` package. | JaCoCo report in the CI pipeline. | Test plan (mandatory coverage threshold) |
| **NFR-MNT-03** | Every acceptance scenario is tested. | 100% of acceptance scenarios in the specifications have ≥ 1 automated test. | Traceability matrix in `docs/test/`, reviewed at each build gate. | Constitution II; Specs SC "every acceptance scenario" |
| **NFR-MNT-04** | The layered architecture is respected. | 0 controllers accessing a repository directly; 0 JPA entities returned in API responses. | Architecture rules executed as automated tests in CI. | Constitution III |
| **NFR-MNT-05** | Changes pass quality gates before merge. | 100% of merged pull requests have a green CI run (backend `mvn verify`, frontend lint, tests and build) and ≥ 1 review by another member. | Branch-protection settings and GitHub pull-request history. | Constitution (quality gates) |
| **NFR-MNT-06** | The database schema is versioned. | 100% of schema changes delivered as migrations; 0 uses of automatic schema update in deployed configuration. | Review of the migrations folder and of the configuration files. | Constitution (technical constraints) |
| **NFR-MNT-07** | The API is documented. | 100% of public endpoints under `/api/v1` appear in the generated OpenAPI document. | Comparison of the OpenAPI document with the controller mappings. | Constitution (technical constraints) |
| **NFR-MNT-08** | Source code passes static checks. | 0 lint errors in the frontend and 0 failing static checks in the backend build. | ESLint and the backend build in CI. | Constitution (quality gates) |

### 7.9. AI-specific Constraints
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Lê Quốc Hưng (LqHung06)*

| ID | Requirement | Metric & Threshold | Measurement Method | Source |
| :--- | :--- | :--- | :--- | :--- |
| **NFR-AI-01** | A weekly plan draft appears promptly. | P90 of successful generations show a draft in ≤ 30 s. | Timing of 20 test generations against the live LLM, plus Mock LLM runs in CI. | Spec 031 NFR-001, SC-002 |
| **NFR-AI-02** | No generation waits indefinitely. | Hard limit 60 s; after 60 s the AI attempt ends and the user gets the backup draft *(v3.2)*. | Integration test with the LLM stubbed to respond after 61 s. | Spec 031 NFR-001, FR-023 |
| **NFR-AI-03** | Slot suggestions appear promptly or not at all. | Suggestions shown ≤ 3.0 s for 90% of picker openings; otherwise the list is hidden without an error. | Timing of 20 picker openings; test with the AI stubbed as slow. | Spec 031 FR-037, SC-008 |
| **NFR-AI-04** | Candidate retrieval is fast. | Retrieval of candidate recipes plus prompt assembly (LLM call excluded) P95 ≤ 5.0 s. | Server-side timing of the retrieval and prompt-building steps, 100 generations on the seeded catalogue. | Proposed (SCRUM-36) |
| **NFR-AI-05** | Drafts never contain unsafe or invented dishes. | 0 drafts containing a non-existent, unpublished or hard-rule-breaking recipe; 100% of injected bad AI picks removed. | Tests in which the AI stub returns an unknown recipe, an archived recipe and an allergen recipe. | Spec 031 NFR-004, SC-003; Spec 011 SC-002 |
| **NFR-AI-06** | Plans do not repeat dishes. | 0 drafts with the same recipe in two AI-filled slots. | Assertion over 20 test generations. | Spec 031 FR-011, SC-005 |
| **NFR-AI-07** | Drafts are filled when enough recipes exist. | ≥ 90% of requested slots filled, on average over 20 test generations with enough suitable recipes. | Test generations on the seeded catalogue (50+ recipes). | Spec 031 SC-004 |
| **NFR-AI-08** | AI usage is capped per user. | 5 counted generations per user in any rolling 60-minute window; the 6th is refused in 100% of tests; failures, timeouts and cancellations do not count. | Integration test with 6 successive generations and with injected failures. | Spec 031 FR-025, FR-026, SC-007 |
| **NFR-AI-09** | The AI recipe index stays current. | A published or edited recipe is available to the AI ≤ 24 hours later; an archived recipe appears in 0 drafts. | Test that publishes, edits and archives a recipe and then generates. | Spec 031 FR-029, FR-030 |
| **NFR-AI-10** | AI keys stay on the server. | 0 requests from the browser to the AI service; 0 AI keys in the frontend bundle. | Network inspection in Playwright; search of the built frontend bundle. | Constitution (technical constraints); Spec 031 NFR-002 |
| **NFR-AI-11** | AI output is labelled. | The AI disclaimer is shown on 100% of constraint dialogs, drafts and AI nutrition estimates. | Playwright assertion on each screen. | Constitution V; Proposal 3.9, 4.6; Spec 031 FR-028 |
| **NFR-AI-12** | Malformed AI output is handled. | A result with the wrong slot count or unreadable content is retried 1 time; after a second failure the user gets the backup draft *(v3.2)*. | Integration test with the AI stub returning malformed output twice. | Spec 031 FR-014 |
| **NFR-AI-13** | Uncertain voice commands do nothing. | 100% of speech inputs with recognition confidence < 70% are ignored; ≥ 85% of the 5 supported commands executed correctly in ambient noise ≤ 60 dB; a command executes ≤ 1.0 s after recognition. | Scripted voice test with a recorded command set and background noise at 60 dB. | Spec 050 FR-016, SC-003, US4 |

### 7.10. Privacy
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Lê Quốc Hưng (LqHung06)*

| ID | Requirement | Metric & Threshold | Measurement Method | Source |
| :--- | :--- | :--- | :--- | :--- |
| **NFR-PRV-01** | Dietary data is visible to its owner only. | 0 responses, pages, logs or admin screens exposing a user's dietary profile or household size to a guest, another member or an Administrator. | Tests with a second member, a guest and an Administrator account. | Spec 011 FR-006, NFR-005, SC-004 |
| **NFR-PRV-02** | Email addresses have restricted visibility. | 0 responses exposing an email to anyone other than the account owner and Administrators. | API tests with a guest and a member account. | Spec 010 NFR-009; Spec 011 SC-004 |
| **NFR-PRV-03** | Collections are private. | 0 requests by another user, including an Administrator, that reveal the existence, name or contents of a collection; the response equals the "not found" response of a missing collection. | API tests with a second member and an Administrator account. | Spec 080 FR-002, FR-003, NFR-002, SC-005 |
| **NFR-PRV-04** | Meal plans and unpublished recipes are private. | 0 cross-user reads of meal plans, drafts or non-published recipes, including by guessing their addresses. | API tests with a second member account. | Spec 030 FR-006, NFR-004; Spec 060 NFR-004 |
| **NFR-PRV-05** | The AI service receives no personal identifiers. | 0 requests to the AI service containing a name, email or other account detail; only planning constraints and recipe data sent. | Inspection of the outbound requests captured by the Mock LLM. | Spec 031 NFR-003; Spec 011 NFR-005 |
| **NFR-PRV-06** | Account deletion removes personal data completely. | Account removed immediately and atomically; 100% of listed data items (dietary profile, meal plans, shopping lists, collections, unpublished recipes) deleted; *(v3.1: Cooksnaps are no longer deleted: like published recipes, reviews and ratings they stay, shown as "Người dùng đã xóa", spec 011 FR-035 changed 09/12/2026, PR #187)*; a forced failure leaves the account fully intact. | Integration test on an account holding every data type, with one forced mid-way failure. | Spec 011 FR-031 to FR-036, SC-006 |
| **NFR-PRV-07** | Abandoned unverified accounts are purged. | An account still unverified 7 days after registration is deleted with all its data. | Integration test with a controllable clock. | Spec 010 FR-005 |
| **NFR-PRV-08** | Audit data is anonymized after deletion. | 0 emails or display names in audit entries of deleted accounts; entries kept ≥ 90 days. | Query of audit entries after an account deletion. | Spec 010 FR-025, NFR-008 |
| **NFR-PRV-09** | Credentials never leave the system in readable form. | 0 occurrences of a password in logs, API responses or audit entries. | Search of logs and responses produced by the security test suite. | Spec 010 NFR-001; Spec 011 NFR-004, FR-042 |
| **NFR-PRV-10** | Avatars carry no location data. | 100% of stored avatars contain 0 EXIF location fields. | Upload of a geotagged test image and inspection of the stored file. | Spec 011 Edge Cases |

### 7.11. Verification Approach
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Lê Quốc Hưng (LqHung06)*

Each requirement is verified at the build gate of the Sprint in which its feature first works, following the incremental Build Plan in Plan 4.4.2. A requirement is accepted when the measured value meets the threshold in the table; a failed measurement is logged in Jira as a defect with the severity scale of Plan 4.4.1.

| Sprint / Build | Date | NFR groups and rows verified |
| :--- | :--- | :--- |
| **Sprint 2 — Build v0.2** | 22/10/2026 | No runnable code. This section is reviewed by the Reviewer named in the metadata line; no NFR is measured. |
| **Sprint 3 — Build v0.5** | 05/11/2026 *(tag `v0.5.0`; Moodle deadline 00:00, 08/11/2026)* | NFR-REL-10 (healthy stack in ≤ 5 minutes); NFR-MNT-05, NFR-MNT-06, NFR-MNT-08 (first CI pipeline, migration baseline, lint); NFR-SEC-12 (secret scan). |
| **Sprint 4 — Build v0.8 Beta** | 04/12/2026 | NFR-PERF-02 at the reduced load of 20 virtual users for 5 minutes, NFR-PERF-03, NFR-PERF-04, NFR-PERF-07; NFR-SEC-01 to NFR-SEC-07, NFR-SEC-09 to NFR-SEC-11, NFR-SEC-13 to NFR-SEC-16; NFR-MNT-01 to NFR-MNT-04, NFR-MNT-07 for the modules implemented so far; NFR-REL-01, NFR-REL-02 with the Mock LLM and the LLM disconnected; NFR-REL-04; NFR-AI-01 to NFR-AI-12; NFR-PRV-01 to NFR-PRV-05, NFR-PRV-09. |
| **Sprint 5 — Build v1.0 RC** | RC tag 18/12/2026; demo 25/12/2026 | Full verification of all rows. Load rows NFR-PERF-01, NFR-PERF-02, NFR-PERF-05 and NFR-PERF-06 are measured at 100 concurrent users for 10 minutes. The remaining PERF rows, NFR-REL-03 and NFR-REL-05 to NFR-REL-11, NFR-USA-01 to NFR-USA-08, NFR-COM-01 to NFR-COM-06, NFR-AI-13, NFR-PRV-06 to NFR-PRV-08 and NFR-PRV-10 are verified with the Playwright suite and the two demo dry runs. NFR-MNT-01 applies to all backend business logic. |

The Plan 4.4.2 gate criteria currently list the performance, coverage, RBAC and stability checks above. The accessibility audit (NFR-USA-01), the browser matrix (NFR-COM-01) and the OWASP ZAP scan (NFR-SEC-11) are proposed additions to the RC gate under `SCRUM-36` and take effect once the team approves them.

### 7.12. Measurement Status on the Release Candidate *(v3.2.1)*
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

The table records measurements on the builds named in each row. The earlier baseline was `89d5e8e`. The current RC candidate is [`f9ed936c`](https://wikicook.atlassian.net/browse/SCRUM-101?focusedCommentId=10176). Results on earlier builds do not establish performance on this candidate. **Measured** means a test or run covers the metric. **Partly** indicates limited coverage or simulation. **Not measured** means there is no recorded result. `TC` refers to [test-cases.md](../test/test-cases.md).

**Totals:** 26 Measured, 35 Partly, 27 Not measured (88 NFRs). "Measured" and "Partly" say what was tested, not that the threshold is met: **NFR-PERF-01 failed** on the QA host. No physical-device test or live-AI run of the planner is recorded.

| NFR | Status | Evidence or gap |
| :--- | :--- | :--- |
| NFR-PERF-01 | Partly | **Not met.** Home page only, `1479de9`, QA host with other work running: 0 of 20 Lighthouse runs within 2.0 s, median 7.4 s (`test-report.md`). Repeat on the demo machine; the other four pages are not measured. |
| NFR-PERF-02 | Partly | k6 on `1479de9`, 100 users for 10 minutes: P95 86 ms on five public read requests, 33 recipes (`test-report.md`). Signed-in and write endpoints not measured. |
| NFR-PERF-03 | Not measured | No load test. One user on 6,220 recipes: about 20 – 45 ms per query (`scrum-105-rc-retest-2026-12-23.md`). |
| NFR-PERF-04 | Not measured | No k6 run. |
| NFR-PERF-05 | Partly | 100 users for 10 minutes on `1479de9`, public read requests only (NFR-PERF-02). |
| NFR-PERF-06 | Partly | 0 HTTP 5xx in 58,322 requests of the same run; public read requests only. |
| NFR-PERF-07 | Not measured | No k6 or Lighthouse run. |
| NFR-PERF-08 | Not measured | No trace or k6 run. |
| NFR-PERF-09 | Not measured | No k6 run. |
| NFR-PERF-10 | Not measured | No k6 run. |
| NFR-PERF-11 | Not measured | No k6 run. |
| NFR-PERF-12 | Not measured | No timing recorded. |
| NFR-PERF-13 | Not measured | No trace on a device. |
| NFR-PERF-14 | Not measured | No timing test. |
| NFR-PERF-15 | Partly | `CookingShell.integration.test.tsx` checks the state change below 100 ms; no trace on a mobile device. |
| NFR-PERF-16 | Partly | Simulated clock over 1 hour without drift; `TC` §6.5 case 07: below 1 s over 30 s. No real 60-minute run. |
| NFR-SEC-01 | Measured | `PrehashedBCryptPasswordEncoderTest` (cost 12); `TC` §5 case 23, database and log check. |
| NFR-SEC-02 | Measured | `RegistrationIT`; `TC` §5 cases 05, 09, 10. Case 09 passes on `1479de9`. Case 05: limits enforced, but the page did not name the 128-character maximum; fixed by PR #224. |
| NFR-SEC-03 | Partly | `SessionLifecycleIT`; no browser-restart test recorded. |
| NFR-SEC-04 | Measured | `SessionCheckIT`, `PasswordSessionRevocationIT`. |
| NFR-SEC-05 | Measured | `SignInThrottleIT`. |
| NFR-SEC-06 | Measured | `EmailRequestLimiterIT`; `TC` §5 case 14. |
| NFR-SEC-07 | Measured | `EmailVerificationIT`, `PasswordResetIT`. |
| NFR-SEC-08 | Not measured | The local Compose stack has no TLS; no scan of a deployed stack. |
| NFR-SEC-09 | Partly | `SignInTimingIT`, `ForgotPasswordTimingIT`: 50 samples, medians within 20 %; not the 100 pairs of this row. |
| NFR-SEC-10 | Measured | `PermissionMatrixIT`, `SecuredRoutesIT`, `RecipeDraftControllerIT`. |
| NFR-SEC-11 | Partly | `RecipeSearchControllerIT` and case 07 of the UC-020 retest; no ZAP scan and no set of 20 payloads. |
| NFR-SEC-12 | Not measured | No secret scan in CI. |
| NFR-SEC-13 | Partly | `GlobalExceptionHandlerTest`; no systematic run over the API. |
| NFR-SEC-14 | Measured | `CoverUploadIT`, `AvatarUploadIT`, `ImageProcessorServiceTest`. |
| NFR-SEC-15 | Partly | `ProfileWriteLimiterIT` (20 per hour), `RecipeLifecycleServiceTest` (10 submissions, 20 drafts). The search limit is **not built**: deferred as a known limitation (Product Owner, 25/12/2026). |
| NFR-SEC-16 | Measured | `AuditLogIT`, including an entry older than 90 days. |
| NFR-REL-01 | Partly | `GenerationServiceFallbackTest`; `TC` §4.4.2 cases 06 – 08: the product returns the backup draft. |
| NFR-REL-02 | Partly | `OfflineModeIT`; `090-nutrition-acceptance.md` N16. No load test. |
| NFR-REL-03 | Measured | `GoogleUnavailableIT`, `GoogleNotConfiguredIT`. |
| NFR-REL-04 | Measured | `ItemConcurrencyIT`, `AccountDeletionFailureIT`, `SavedRecipeIT`. |
| NFR-REL-05 | Partly | Draft recovery runs in `scrum-94-pre-rc-2026-12-18.md`: Pass on `775b976`. |
| NFR-REL-06 | Not measured | Not applicable to this release: the offline list (`UC-040-04`) is deferred. |
| NFR-REL-07 | Partly | `sessionPersistence.test.ts` (4-hour limit); `TC` §6.5 cases 10 and 12, steps and timers offline and after a reload. |
| NFR-REL-08 | Partly | Planner: `030-meal-planner-a11y.md`. Collections and the 5 s limit not tested. |
| NFR-REL-09 | Not measured | No rollback drill. |
| NFR-REL-10 | Partly | Fresh installation and upgrade passed on `a94c8c1`, [`1479de9` and `89d5e8e`](../test/scrum-101-rc1-2026-12-25.md), and [`f9ed936c`](https://wikicook.atlassian.net/browse/SCRUM-101?focusedCommentId=10176). The elapsed time from startup to healthy containers was not recorded. |
| NFR-REL-11 | Not measured | The two dry runs of D1 – D10 are not recorded. |
| NFR-USA-01 | Partly | axe on the planner only: 0 violations (`030-meal-planner-a11y.md`). |
| NFR-USA-02 | Partly | axe on the planner; `TC` §6.5 case 03 (high contrast ≥ 7:1). Other pages not checked. |
| NFR-USA-03 | Not measured | No test with participants. |
| NFR-USA-04 | Partly | Keyboard checks of planner, search, editor and recipe page; no screen reader. |
| NFR-USA-05 | Partly | `TC` §6.5 case 04 (64 px); planner and account pages (44 px) in Playwright. Shopping list not checked. |
| NFR-USA-06 | Not measured | No scan of string literals. |
| NFR-USA-07 | Not measured | No timing recorded. |
| NFR-USA-08 | Not measured | No usability test with participants. |
| NFR-COM-01 | Not measured | Runs used Chrome, Edge and Chromium only; no Firefox, Safari or minimum versions. |
| NFR-COM-02 | Not measured | No Android, iPhone or macOS device test recorded. |
| NFR-COM-03 | Partly | 360 px and desktop widths in Playwright; 3840 px not checked. |
| NFR-COM-04 | Partly | `TC` §6.5 case 02; missing or refused microphone simulated (`scrum-106-cooking-gaps-2026-12-22.md`). |
| NFR-COM-05 | Not measured | No test with a limited storage quota. |
| NFR-COM-06 | Partly | Compose runs on the team's machines; macOS not recorded. |
| NFR-MNT-01 | Measured | 94.79 % of lines in the `service` packages of all modules, `1479de9` (`test-report.md`). |
| NFR-MNT-02 | Measured | 83.28 % of branches in the same report. |
| NFR-MNT-03 | Partly | Matrices for `010`, `011` (40/40) and `090`; none for the other specifications. |
| NFR-MNT-04 | Not measured | No architecture test in CI. |
| NFR-MNT-05 | Partly | CI is green on `1479de9` (frontend, same code as the RC candidate) and on `fce8a54` (backend); the reviews of every pull request were not audited. |
| NFR-MNT-06 | Measured | Flyway `V001` – `V508`, `ddl-auto: validate`; upgrade tested on `a94c8c1`. |
| NFR-MNT-07 | Partly | `NutritionContractIT` for `090`; no comparison for the whole API. |
| NFR-MNT-08 | Measured | Frontend lint without errors on `1479de9`; backend build green on `fce8a54`. |
| NFR-AI-01 | Not measured | No authorised run with the live AI service. |
| NFR-AI-02 | Measured | `TC` §4.4.2 case 07: answer after 60.1 s. The user gets the backup draft. |
| NFR-AI-03 | Partly | `031-ai-planner-acceptance.md` A18: 11 calls, 0.10 – 0.82 s; not 20 picker openings. |
| NFR-AI-04 | Not measured | No server-side timing. |
| NFR-AI-05 | Measured | `DraftSafetyIT`, `DraftValidatorTest`; `TC` §4.4.2 cases 08, 09. |
| NFR-AI-06 | Partly | `DraftValidatorTest`; no repeat in A6, A7 and A17 of `031-ai-planner-acceptance.md`; not 20 generations. |
| NFR-AI-07 | Not measured | No series of 20 generations. |
| NFR-AI-08 | Measured | `RateLimitIT`, `CancelGenerationIT`; `TC` §4.4.2 case 11. |
| NFR-AI-09 | Measured | `EmbeddingReconcileJobIT`; `TC` §4.4.2 case 13. |
| NFR-AI-10 | Partly | Bundle searched for `090`; the network check (`TC` §4.4.2 case 14) is Blocked. |
| NFR-AI-11 | Partly | Component tests of the draft, suggestions and calories; not every screen in Playwright. |
| NFR-AI-12 | Measured | `GenerationServiceRetryTest`: one retry. After the second failure the user gets the backup draft. |
| NFR-AI-13 | Partly | `VoiceNavigation.test.tsx` ignores confidence below 70 %; accuracy at 60 dB not measured. |
| NFR-PRV-01 | Measured | `DataBoundaryIT`, `PrivateDataStructureIT`. |
| NFR-PRV-02 | Measured | `EmailVisibilityIT`. |
| NFR-PRV-03 | Partly | `SavedRecipeIT` with a second member; no test with an Administrator. |
| NFR-PRV-04 | Measured | `SecuredRoutesIT`, `RecipeDetailControllerIT`. |
| NFR-PRV-05 | Partly | `CandidateQueryIT`, `PromptBuilderTest`, `NutritionPrivacyIT`; live requests not inspected. |
| NFR-PRV-06 | Measured | `AccountDeletionIT`, `AccountDeletionFailureIT`, `ReviewCooksnapOnDeletionIT`. |
| NFR-PRV-07 | Not measured | **Not built:** no job deletes unverified accounts; `TC` §5 case 22 is Blocked. Deferred as a known limitation (Product Owner, 25/12/2026). |
| NFR-PRV-08 | Measured | `AuditLogIT`. |
| NFR-PRV-09 | Partly | `PasswordResetIT`; `TC` §5 case 23 for registration. Other flows not searched. |
| NFR-PRV-10 | Measured | `AvatarImageProcessorTest`, `AvatarUploadIT`. |

---

## 8. TRACEABILITY TO THE USE-CASE MODEL
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

This section links the user needs (Section 3.4) and features (Section 5) of this document to the use cases of the [Use-Case Model](use-case-model.md) (`SCRUM-49`), whose detailed behavior is written in the [Use-Case Specifications](use-case-specification.md). The trace works in both directions: **forward**, every need and every feature is realized by at least one use case; **backward**, every use case in the model serves at least one feature and one need. Use-case IDs follow the format `UC-<spec>-<NN>` of the model's catalogue (Use-Case Model Section 5).

### 8.1. Forward Trace — User Needs to Use Cases
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

| Need (3.4) | Feature(s) | Realizing Use Cases |
| :--- | :--- | :--- |
| **N1.** Decide quickly what to cook | 5.2 | `UC-020-01` Search Recipes by Keyword, `UC-020-02` Filter Search Results, `UC-020-04` Sort, Paginate & Share Results, `UC-020-06` View Recipe Details; `UC-020-05` Find Recipes by Pantry Ingredients *(planned increment)* |
| **N2.** Plan the week and shop efficiently | 5.3, 5.4 | `UC-030-01` – `UC-030-05` (manual planner), `UC-031-01` – `UC-031-06` (AI planner), `UC-040-01` – `UC-040-05` (shopping list) |
| **N3.** Follow a recipe with busy, messy hands | 5.5 | `UC-050-01` – `UC-050-05` |
| **N4.** Stay safe from allergens and within a diet | 5.1, 5.2, 5.3, 5.9 | `UC-011-01` Set Up Dietary Profile, `UC-011-05` Apply Dietary Hard Rules, `UC-020-03` Hide Recipes Conflicting with Dietary Profile, `UC-031-01` Generate AI Weekly Meal Plan, `UC-031-03` Validate AI Recipe Picks, `UC-090-01` – `UC-090-05` (nutrition and allergens) |
| **N5.** Share own recipes and receive feedback | 5.6, 5.7 | `UC-060-01` – `UC-060-07` (recipe contribution), `UC-070-01` Rate & Review Recipe, `UC-070-02` Upload Cooksnap Photos, `UC-070-04` Browse, Sort & Filter Reviews |
| **N6.** Trust a recipe before cooking it | 5.7 | `UC-070-01` – `UC-070-08` |
| **N7.** Find favourite recipes again | 5.8 | `UC-080-01` – `UC-080-04` |
| **N8.** Keep the catalogue clean and safe *(admin)* | 5.10 | `UC-100-01` – `UC-100-06`; supported by `UC-070-05` Report Review or Cooksnap and `UC-090-05` Review, Recalculate & Hide Estimates |

**Account enablers.** `UC-010-01` – `UC-010-05` (register, sign in, reset password, sign in with Google, sign out) and `UC-011-02` – `UC-011-04`, `UC-011-06` (public profile, password, account deletion, viewing a public profile) do not answer a single need on their own; they give every Member-level use case its actor and protect the personal data behind N2, N4, N5 and N7 (Section 7.10).

### 8.2. Feature Coverage
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

| Feature | Use Cases | Count | Primary Actors | Specification · UC Spec Owner (Jira) |
| :--- | :--- | :---: | :--- | :--- |
| 5.1 User Authentication & Dietary Profile | `UC-010-01` – `05`, `UC-011-01` – `06` | 11 | Guest, Member | `010`, `011` · Mai Văn Hiển (`SCRUM-50`); `UC-010-05`, `UC-011-06` Nguyễn Đức Duy (`SCRUM-71`) |
| 5.2 Smart Recipe Discovery & Filters | `UC-020-01` – `06` | 6 | Guest, Member | `020` · Nguyễn Đức Duy (`SCRUM-51`) |
| 5.3 AI Weekly Meal Planner | `UC-030-01` – `05`, `UC-031-01` – `06` | 11 | Member | `030`, `031` · Nguyễn Thành Dự (`SCRUM-52`) |
| 5.4 Smart Shopping List | `UC-040-01` – `05` | 5 | Member | `040` · Lê Quốc Hưng (`SCRUM-53`) |
| 5.5 Hands-free Cooking Mode & Timers | `UC-050-01` – `05` | 5 | Guest | `050` · Lê Quốc Hưng (`SCRUM-53`) |
| 5.6 Community Recipe Contribution | `UC-060-01` – `07` | 7 | Member | `060` · Nguyễn Đức Duy (`SCRUM-51`) |
| 5.7 Social Cooksnaps & Reviews | `UC-070-01` – `08` | 8 | Guest, Member | `070` · Trần Nguyễn Công Chung (`SCRUM-54`); `UC-070-07`, `UC-070-08` Nguyễn Đức Duy (`SCRUM-71`) |
| 5.8 Custom Recipe Collections | `UC-080-01` – `04` | 4 | Member | `080` · Mai Văn Hiển (`SCRUM-50`) |
| 5.9 Nutrition & Allergen Analyzer | `UC-090-01` – `05` | 5 | Guest, Administrator | `090` · Nguyễn Thành Dự (`SCRUM-52`) |
| 5.10 Admin Content Moderation | `UC-100-01` – `06` | 6 | Moderator, Administrator | `100` · Trần Nguyễn Công Chung (`SCRUM-54`) |
| **Total** | | **68** | | |

### 8.3. Backward Trace and Consistency Check
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

- **Every use case traces back.** All 68 use cases of the Use-Case Model catalogue belong to exactly one feature of Section 5 (table 8.2), and each feature serves at least one need (table 5.11). No use case exists without a feature, and no feature exists without a use case.
- **Every need is realized.** Needs N1–N8 each have at least one realizing use case (table 8.1).
- **Planned increments.** One use case, `UC-020-05` (pantry matching), is described in this document but not yet specified; it is written at the Brief level and shown as a planned increment in Sections 1.2, 3.4, 3.5.4, 5.2 and 6.2.
- **Workflows.** Every step of the two workflows in Section 6 names the use cases it exercises.
- **Final release (v3.0).** The four use cases added in Use-Case Model `v2.0` (`UC-010-05`, `UC-011-06`, `UC-070-07`, `UC-070-08`) are now traced in tables 5.11, 8.1 and 8.2. The trace is kept for all 68 use cases, including the 15 that the final product does not deliver yet (8 in open pull requests, 7 not built); their status is in Section 5.12 and in Use-Case Model `v3.0`, Section 5, so that a need is never shown as met by a use case that is not on `main`.
- **Final release (v3.1).** The trace is unchanged: all 68 use cases stay. On `main` at `9153e21`, 59 are implemented, 4 partial and 5 deferred (`UC-020-05`, `UC-040-04`, `UC-060-05`, `UC-060-06`, `UC-070-06`); none is in an open pull request any more.
- **Final release (v3.2).** The trace is unchanged. On the RC candidate `89d5e8e`, 60 use cases are implemented, 4 partial and 4 deferred (`UC-020-05`, `UC-040-04`, `UC-060-05`, `UC-060-06`); Section 5.13 adds the pull requests and tests of each feature.
- **Corrections made in the Second Edition.** The non-existent specification `101-admin-analytics` was removed from Section 5.11 because analytics and the audit trail are User Story 6 of `100-admin-moderation` (`UC-100-06`); the short specification names in Section 5.11 were replaced with the folder names under `specs/`.

### 8.4. Change Control
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) | Edited by: Lê Quốc Hưng (LqHung06)*

When a use case is added, removed or renamed in the Use-Case Model, the Product Owner updates tables 5.11, 8.1 and 8.2 in the same pull request, and the change is recorded in `Changes.md`. A new capability that has no feature in Section 5 is first discussed with the Product Owner and added here before it is modelled as a use case.
