# SCRUM-106 — Cooking Mode regression, 22 December 2026

*Performed and edited by Codex at Lê Quốc Hưng’s request. Review by Nguyễn Đức Duy pending.*

The frontend in [e4014df1](https://github.com/ThanhDu14/WikiCook/commit/e4014df16cfe96b18e9399238aeaf10ab064148f) was tested against the unchanged backend from [main 84f1c173](https://github.com/ThanhDu14/WikiCook/commit/84f1c173daece94b07fe89c92b7185463cec93a6). These are pre-RC checks for six findings in [§6.3](test-cases.md#63-spec-vs-implementation-gaps). The case numbers identify affected steps. Chung’s 15 manual results in §6.5 remain unchanged.

| Gap | TC-UC-050-01 suffix | Verification and result |
| --- | --- | --- |
| G-050-02 | 13 | **Pass.** Exit returns to recipe detail. Finish shows the completion banner once. Chromium guest saw no prompt. A signed-in member dismissed the prompt, refreshed without a repeat, then finished again and opened the review form. Component tests cover authors and editing a prior review on a later page. |
| G-050-03 | 01, 08 | **Pass.** Clicking **Bắt đầu nấu** created an AudioContext and Chromium entered native fullscreen. ArrowRight advanced to step 2. The manual fullscreen control remains available when the browser declines the request. Direct URL entry has no launch click. |
| G-050-04 | 08, 12 | **Pass.** An expired 15-second timer showed **Đã quá hạn 0 phút (00:00)**. The drawer keeps elapsed seconds alongside whole minutes. Vitest covers elapsed time past the first minute. |
| G-050-05 | 10 | **Pass with simulation.** Chromium received a simulated SpeechRecognition `not-allowed` error. The mic became disabled with Vietnamese settings guidance. Vitest also covers synchronous denial, missing support, offline recovery and manual navigation. |
| G-050-06 | 11 | **Pass.** Started 55 s and 50 s timers in A and kept them running. Used SPA history to open B, kept its 15 s timer and selected **Quay lại chế độ nấu**. B opened with the same window marker and no reload. The router test also verifies A remains in the background. |
| G-050-07 | 15 | **Pass.** Opening the published fixture with zero steps displayed the AF 1.4 message and created no session in local storage. Vitest separately verifies the network error text. |

The browser run used Playwright Chromium on Linux, a 1280 × 850 guest window and a 360 × 800 member viewport. The production web build used an isolated Compose stack, synthetic recipes from [§6.1](test-cases.md#61-build-and-test-data), a temporary verified member, Mailpit and mock AI. No live provider was used. The temporary stack and its volumes were removed.

Run from `src/frontend` with Node.js 22 and dependencies from the lockfile.

```sh
npx vitest run CookingRoute.test RecipeDetailPage.test TimerDrawer.test TimerControls.test ReviewSection.test speechAdapter.lifecycle.test --maxWorkers=3
npm test -- --maxWorkers=3
npm run lint
npm run build
```

The first six-file run with the new assertions on the baseline had 20 failures and 55 passes. The same 75 tests passed after the fixes. With additional edge cases the final focused run passed 78/78. The complete frontend run passed 1,353/1,353 across 165 files, including the focused tests. ESLint reported zero errors and four React Refresh warnings. The build succeeded with a chunk size warning.

**Remaining verification.** Repeat the affected steps on the agreed RC SHA. Physical Android and iPhone behavior, audible output, real microphone recognition at ≤60 dB (SC-003) and 60-minute timer drift (NFR-003) remain unmeasured here. Per-step ingredient mapping (G-050-01) is outside this change.
