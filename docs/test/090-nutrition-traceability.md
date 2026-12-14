# 090 Nutrition & Allergen: traceability matrix (T079, SC-008)

*Performed by: Nguyễn Thành Dự (ThanhDu14) | Reviewed by: pending | Edited by: Nguyễn Thành Dự (ThanhDu14)*

Each acceptance scenario and edge case of [spec 090](../../specs/090-nutrition-analysis/spec.md) is mapped to the automated tests that check it. The state is as of 2026-12-13, branch `feature/SCRUM-97-nutrition-analysis`.

Paths are shortened:
- **BE** = `src/backend/wikicook-app/src/test/java/com/wikicook/`
- **AI** = `src/backend/wikicook-ai/src/test/java/com/wikicook/ai/`
- **FE** = `src/frontend/src/`

`Class#method` names a JUnit test. `File › "name"` names a Vitest case.

**Status values:**
- **Auto**: an automated test checks the scenario.
- **Partial**: a test checks part of the scenario, and the rest is checked by hand.
- **Manual**: there is no automated test. The scenario is checked by the quickstart run (T078) or the a11y/usability runs (T075, T080).

## 1. Acceptance scenarios

| Scenario | What it checks | Tests | Status |
|---|---|---|---|
| US1-1 | Guest or member sees kcal, protein, carbs, fat per serving | BE `nutrition/controller/RecipeNutritionControllerIT#guestReadsTheEstimatePerServing`, `nutrition/service/NutritionReadServiceTest`; FE `features/nutrition/__tests__/NutritionBlock.test.tsx › "shows the four numbers per serving…"`, `features/recipe-detail/pages/RecipeDetailPage.test.tsx › "shows allergens from the catalogue, the AI estimate per serving…"` | Auto |
| US1-2 | Disclaimer shown in every state | FE `NutritionBlock.test.tsx` (every state case), `RecipeDetailPage.test.tsx` (090 block), `CalorieValue.test.tsx › "shows the calories with the full AI disclaimer"` | Auto |
| US1-3 | "Đang tính" while the estimate is queued; polling | BE `RecipeNutritionControllerIT#calculatingHasNoNumbers`; FE `NutritionBlock.test.tsx › "asks again every 15 s…"`, `"stops asking after 5 minutes"` | Auto |
| US1-4 | Failed, hidden or missing estimate → "Chưa có số liệu dinh dưỡng", no reason | BE `RecipeNutritionControllerIT#noRowYetIsNoData`, `#aFailedEstimateNeverShowsWhy`, `#aHiddenEstimateIsNoDataWithoutLabelsOrReason`; FE `NutritionBlock.test.tsx › "says \"no data\"…"`, `RecipeDetailPage.test.tsx › "says \"Chưa có số liệu dinh dưỡng\"…"` | Auto |
| US1-5 | Low confidence names the to-taste ingredients | BE `NutritionReadServiceTest#lowConfidenceNamesTheToTasteIngredients`; FE `NutritionBlock.test.tsx › "marks a low-confidence estimate…"` | Auto |
| US1-6 | Changing servings on the page does not change values per serving | FE `NutritionBlock.test.tsx › "takes no servings prop…"` | Auto |
| US2-1 | Approval queues exactly one estimate after commit | BE `nutrition/service/NutritionTriggerListenerIT#publishCommittedStartsOneApprovalEstimate`, `#approvingAPendingRecipeThroughModerationStartsAnEstimate`, `#rolledBackPublishStartsNothing`; `EstimationFlowIT#publishedRecipeGetsItsEstimateWithOneLoggedCall` | Auto |
| US2-2 | Valid AI result is stored and shown | BE `EstimationServiceTest#successStoresValuesLabelsAndExclusions`, `EstimationFlowIT#publishedRecipeGetsItsEstimateWithOneLoggedCall` | Auto |
| US2-3 | Reads, search and planner never call the AI | BE `nutrition/NoAiCallOnReadIT#readsNeverCallTheAi` | Auto |
| US2-4 | AI error, timeout or rejection → FAILED, never retried by itself | BE `EstimationServiceTest#providerErrorFailsWithAiError`, `#noAnswerWithinTheTimeoutFailsWithTimeout`, `#rejectedReplyFailsWithTheValidatorReason`; `EstimationFlowIT#slowProviderTimesOut`; `NutritionQueueTest#processesTasksOneByOneAndNeverRequeuesAFailure` | Auto |
| US2-5 | AI unavailable all day: browsing, search and planner keep working | BE `EstimationFlowIT#providerDownFailsTheEstimateAndPublishStaysFast`, `NoAiCallOnReadIT` (both tests) | Partial: the planner week in `mode=offline` is checked in T078 (N-steps) |
| US3-1 | Malformed reply or a missing value is rejected | BE `nutrition/service/NutritionValidatorTest` (structure cases), `LlmResponseFixturesTest` (`malformed.txt`, `missing-fat.json`) | Auto |
| US3-2 | Negative value, > 3,000 kcal or > 300 g is rejected (checked per serving) | BE `NutritionValidatorTest#anyNegativeValueIsRejected`, `#fiftyServingsAreCheckedPerServing`; fixtures `negative.json`, `over-3000.json` | Auto |
| US3-3 | Calories off ±20 % from 4P + 4C + 9F are rejected | BE `NutritionValidatorTest` (macro cases, `#tinyValuesAreNotCompared`); fixture `macro-off-25pct.json` | Auto |
| US3-4 | Unknown diet label is dropped | BE `NutritionValidatorTest#unknownLabelsAreDroppedAndTheRestKept`; fixture `unknown-label.json` | Auto |
| US3-5 | Label contradicting the catalogue (Dairy-Free with milk) is dropped | BE `NutritionValidatorTest#dairyFreeDroppedWithMilkOrDairy` (and the gluten, nut, vegetarian and vegan cases); fixture `dairy-free-with-milk.json` | Auto |
| US3-6 | Rejected attempt → FAILED with reason, logged | BE `EstimationServiceTest#rejectedReplyFailsWithTheValidatorReason`, `NutritionAuditIT` | Auto |
| US4-1 | Every allergen of the catalogue listed once | BE `nutrition/controller/RecipeAllergensControllerIT#everyAllergenOnceFromEveryIngredientIncludingOptionalOnes`; FE `AllergenArea.test.tsx › "lists every allergen name once"` | Auto |
| US4-2 | No allergen → careful wording, never "allergen-free" | BE `RecipeAllergensControllerIT#noAllergenIsAnEmptyList`; FE `AllergenArea.test.tsx › "words an empty list carefully…"` | Auto |
| US4-3 | AI labels apart from the allergen warnings, marked as AI | FE `AiDietLabels.test.tsx › "looks different from the allergen warnings"`, `AllergenArea.test.tsx › "is its own region…"`, `RecipeDetailPage.test.tsx` (090 block) | Auto |
| US4-4 | Allergen of my profile highlighted with an icon and words | BE `RecipeAllergensControllerIT#aSignedInUserSeesTheirOwnAllergensMarked`; FE `AllergenArea.test.tsx › "marks an allergen of my profile…"` | Auto |
| US4-5 | Catalogue change shows at once, without an AI call | BE `RecipeAllergensControllerIT#aCatalogueChangeShowsAtOnceWithoutAnyAiCall` | Auto |
| US4-6 | Search and planner never filter on AI labels | BE `nutrition/api/CalorieFilterSqlIT#neitherClauseLooksAtDietLabels`, `NutritionVisibilitySqlIT#neverUsesDietLabels` | Auto |
| US5-1 | Revision changing ingredients or servings → new estimate | BE `FingerprintTriggerIT#revisionChangingQuantitiesResetsTheEstimateAndQueuesOneRevisionTask`, `RecipeNutritionRepositoryIT#upsertClearsOldValuesButKeepsHidden` | Auto |
| US5-2 | Text-only revision keeps the estimate | BE `FingerprintTriggerIT#revisionWithoutIngredientOrServingChangeKeepsTheEstimate`, `#revisionFlaggedButWithTheSameFingerprintKeepsTheEstimate` | Auto |
| US5-3 | Pending revision: readers keep the published estimate | No dedicated test. The listener only reacts to `RecipeRevisionApprovedEvent` (`NutritionTriggerListenerIT`), so a pending revision triggers nothing | Partial: quickstart T078 |
| US5-4 | Restoring an unchanged archived recipe does not ask again | BE `FingerprintTriggerIT#republishingTheSameInputReusesTheEstimateEvenWhenItFailed` | Auto |
| US6-1 | Search calorie band uses kcal per serving | BE `search/repository/RecipeSearchQueryRepositoryIT#calorieRangeUsesTheShownEstimatePerServingAndDropsRecipesWithout`, `CalorieFilterSqlIT#rangeIncludesBothBoundsAndOnlyDisplayableEstimates`, `search/service/SearchCriteriaParserTest#calorieBandIsParsedAndAnUnknownOneIsDropped`; FE `features/search/components/FilterPanel.test.tsx › "offers the calorie bands of 090…"`, `features/search/lib/searchState.test.ts › "calorie band"`, `shared/ui/RecipeCard.test.tsx › "shows the AI calorie estimate…"` | Auto |
| US6-2 | With a band, recipes without a shown estimate are left out; without one they stay | BE `RecipeSearchQueryRepositoryIT#calorieRangeUsesTheShownEstimatePerServingAndDropsRecipesWithout`, `#cardsCarryTheShownKcalOnly` | Auto |
| US6-3 | Planner day total per person | BE `nutrition/service/NutritionDayTotalsIT#sumsTheDishesWithDataAndCountsTheOthers`; FE `features/meal-planner` `DayNutritionBadge.test.tsx` | Auto |
| US6-4 | Total says how many dishes have no data | BE `NutritionDayTotalsIT#sumsTheDishesWithDataAndCountsTheOthers`; FE `DayNutritionBadge.test.tsx` | Auto |
| US6-5 | No dish with data → no total | BE `NutritionDayTotalsIT#aDayWithoutAnyFigureIsLeftOut` | Auto |
| US7-1 | Admin list by status with the last attempt | BE `nutrition/controller/NutritionAdminControllerIT#listsDerivedStatusesAndFiltersByStatusAndUnaccentedName`; FE `NutritionAdminPage.test.tsx › "lists name, status, last attempt…"`, `"filters by status…"`, `"shows the attempt history…"` | Auto |
| US7-2 | Recalculate queues one ADMIN_RECALC; old figures stay; queued only after commit | BE `nutrition/service/AdminRecalculateFlowIT#oldFiguresStayUntilTheNewResultReplacesThem`, `#theWorkIsQueuedOnlyAfterTheRecalculationCommitted`, `#aRolledBackRecalculationQueuesNothing`, `NutritionAdminServiceTest`; FE `NutritionAdminPage.test.tsx › "recalculates and shows the row as queued"` | Auto |
| US7-3 | Failed recalculation keeps the old figures | BE `AdminRecalculateFlowIT#aBadResultKeepsTheOldFigures` | Auto |
| US7-4 | Hide → "no data" everywhere; unhide restores | BE `RecipeNutritionControllerIT#aHiddenEstimateIsNoDataWithoutLabelsOrReason`, `NutritionDayTotalsIT#aDishTwiceInADayCountsTwiceAndHiddenOrMissingRowsAreMissing`, `RecipeSearchQueryRepositoryIT#cardsCarryTheShownKcalOnly`, `AdminRecalculateFlowIT#aHiddenEstimateStaysHiddenAfterARecalculation`; FE `NutritionAdminPage.test.tsx › "asks for a reason…"`, `"unhides…"` | Auto |
| US7-5 | Non-administrators refused | BE `NutritionAdminControllerIT#onlyAdministratorsMayCall`; FE `NutritionAdminPage.test.tsx › "says the page is for administrators on 403"` | Auto |
| US7-6 | Every action writes an audit row | BE `NutritionAdminControllerIT#recalculateHideAndUnhideEachWriteOneAuditRow`, `NutritionAuditIT` | Auto |

## 2. Edge cases

| Edge case | Tests | Status |
|---|---|---|
| "To taste" ingredients left out, low confidence | BE `EstimationInputBuilderIT#toTasteAndOptionalIngredientsAreLeftOut`, `#aMissingQuantityIsToTasteEvenWithAMeasuredUnit`, `NutritionPromptBuilderTest#leavesOutToTasteAndOptionalIngredients` | Auto |
| Optional ingredient left out and listed | BE same as above; FE `NutritionBlock.test.tsx › "says optional ingredients were left out"` | Auto |
| Every ingredient to taste or optional → no AI call | BE `EstimationServiceTest#nothingIncludedNeverCallsTheLlm`, `EstimationFlowIT#onlyToTasteIngredientsNeverCallTheLlm` | Auto |
| Count units sent as written | BE `NutritionPromptBuilderTest#listsServingsAndEveryIncludedIngredient` (every line is sent with its unit); the "typical size" rule is in the prompt text | Partial |
| Very large servings number | BE `NutritionValidatorTest#fiftyServingsAreCheckedPerServing` | Auto |
| Recipe archived while calculating | BE `DuplicateTriggerIT#recipeArchivedWhileCalculatingStoresTheResultButShowsNothing` | Auto |
| Two triggers at once → one AI call | BE `DuplicateTriggerIT#sameRecipeAndInputQueuedTwiceCallsTheLlmOnce` | Auto |
| Recipes published before this feature | BE `RecipeNutritionControllerIT#noRowYetIsNoData`; admin recalculation as in US7-2 | Auto |
| Bulk seed import beyond the daily cap | BE `EstimationFlowIT#importBeyondTheDailyCapFailsTheRestWithUsageCap`, `NutritionTriggerListenerIT#importStartsOneImportEstimatePerRecipe` | Auto |
| Revision approved while the older estimate runs | BE `StaleResultIT#lateResultOfAnOlderVersionIsDroppedAndTheNewerOneIsStored`, `EstimationServiceTest#aResultForAnOlderVersionIsDropped` | Auto |
| AI slower than the timeout | BE `EstimationServiceTest#noAnswerWithinTheTimeoutFailsWithTimeout`, `EstimationFlowIT#slowProviderTimesOut` | Auto |
| Usage cap reached | BE `EstimationServiceTest#usedUpCapNeverCallsTheLlm`, AI `quota/AiQuotaServiceIT#reserveForRecipeSharesTheNutritionCap` | Auto |
| Vietnamese names with or without diacritics | Names are sent as stored (`NutritionPromptBuilderTest#listsServingsAndEveryIncludedIngredient`); the admin search ignores accents (`NutritionAdminControllerIT#listsDerivedStatusesAndFiltersByStatusAndUnaccentedName`) | Partial |
| Proposed ingredient on a published recipe | Cannot happen (060 blocks publication); no test | n/a |
| Page opened offline or from cache | FE `NutritionBlock.test.tsx › "keeps the loaded numbers when the network drops…"` | Auto |
| Restart while calculating | BE `InterruptedEstimatesCleanerIT#calculatingRowsBecomeInterruptedWithoutAnyAiCall` | Auto |

## 3. Non-functional requirements with tests

| Requirement | Tests |
|---|---|
| NFR-002 publish never waits (also FR-002) | BE `NoAiCallOnReadIT#publishingDoesNotWaitForTheAi`, `NutritionTriggerListenerIT#aListenerErrorNeverReachesThePublisher`, `#fullQueueFailsTheEstimateButNotThePublish` |
| NFR-003 API key never logged | BE `nutrition/NutritionPrivacyIT#theApiKeyNeverReachesTheLog` |
| NFR-004 / FR-004 nothing personal in the prompt | BE `NutritionPrivacyIT#thePromptCarriesNoPersonalDataTitleOrId`, `NutritionPromptBuilderTest#carriesNothingPersonal`, `EstimationInputBuilderIT#noTitleAuthorOrUserInTheInput` |
| NFR-005 no HTML from the AI | BE `NutritionPrivacyIT#aLabelWithHtmlIsNeverStored`, `NutritionValidatorTest#htmlAndNonStringsAreDropped`; FE `AiDietLabels.test.tsx › "ignores a label it has no Vietnamese name for…"` |
| NFR-008 not only colour, screen reader state | FE `AllergenArea.test.tsx › "marks an allergen of my profile…"`, `NutritionBlock.test.tsx › "announces its state politely…"`; manual run T075 |
| NFR-009 attempts kept ≥ 30 days | AI `quota/AiRequestRetentionJobIT` |
| FR-003 the browser never calls the provider | FE `NutritionBlock.test.tsx › "only calls our own backend…"`; manual bundle check T074 |
| Contract | BE `nutrition/controller/NutritionContractIT` (T076) |

## 4. Gaps

- **US5-3:** no dedicated automated test. It is covered by design, because only an *approved* revision event starts an estimate. Check it in the quickstart run (T078).
- **US2-5:** the planner week in `mode=offline` is checked by hand (T078). The automated part is the no-AI-on-read test and the provider-down test.
- **SC-006 accuracy (T072):** needs the live provider and the reference values. See `ReferenceAccuracyEvaluation`.
- **SC-007 usability (T080):** session with at least 5 people. Not automated.
