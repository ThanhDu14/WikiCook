# 090 Nutrition: security checks (T074, quickstart section 5)

*Performed by: Nguyễn Thành Dự (ThanhDu14) | Reviewed by: pending | Edited by: Nguyễn Thành Dự (ThanhDu14)*

**Build:** branch `feature/SCRUM-97-nutrition-analysis` at `e5cab7f` (2026-12-13), `npm run build` and `WIKICOOK_AI_MODE=mock`.

| # | Check (quickstart 5) | How | Result |
|---|---|---|---|
| 1 | The browser never calls the AI provider (FR-003) | `src/frontend/dist` contains no provider host: `grep -rIoE 'generativelanguage\.googleapis\.com\|api\.openai\.com\|api\.anthropic\.com\|aiplatform\.googleapis\.com' dist` returns 0 hits. Vitest `NutritionBlock.test.tsx › "only calls our own backend, never an AI provider"` passes. | Pass (bundle and unit test). **DevTools → Network on a running stack: not run yet, to be done in the T078 session.** |
| 2 | No key in the bundle (NFR-003) | `grep -rI "WIKICOOK_AI_API_KEY\|AIza" src/frontend/dist` returns 0 hits | Pass |
| 3 | No key in the server log, even at DEBUG (NFR-003) | `NutritionPrivacyIT#theApiKeyNeverReachesTheLog`: it sets a known key, runs `logging.level.com.wikicook=DEBUG`, runs one estimate and searches the whole captured output | Pass |
| 4 | The prompt carries only ingredient names, quantities, units and servings (FR-004, NFR-004) | `NutritionPrivacyIT#thePromptCarriesNoPersonalDataTitleOrId`: the recipe has a distinctive title, the author's name and email, an email in the description and an id of 9 digits. None of them is in the system or user prompt | Pass |
| 5 | A label `"<img src=x onerror=alert(1)>"` is dropped and no HTML is rendered (NFR-005) | `NutritionPrivacyIT#aLabelWithHtmlIsNeverStored` (fixture `html-label.json`): `diet_labels` holds no `<`, `>` or `onerror`. `NutritionValidatorTest#htmlAndNonStringsAreDropped`. On the frontend, `AiDietLabels` only renders labels it has a Vietnamese name for | Pass |

**Open item:** the DevTools Network check (row 1) on the running RC.
