# LLM responses (090 T020)

Replies the LLM could send for one recipe, used with `FakeLlmClient.thenReply(...)`. The LLM is asked for the
**total of the whole recipe** (research R7); the server divides by the servings and validates per serving (R8).

| File | Servings | Per serving | Expected |
|---|---|---|---|
| `valid.json` | 4 (recipe A) | 520 kcal, 30 P, 60 C, 15 F (E = 495, 5% off) | accepted; `Dairy-Free` → `DAIRY_FREE` |
| `malformed.txt` | – | not JSON | `MALFORMED` |
| `missing-fat.json` | 4 | no `fat_g` | `MALFORMED` |
| `negative.json` | 4 | protein < 0 | `NEGATIVE` |
| `over-3000.json` | 4 | 3001 kcal | `OUT_OF_RANGE` |
| `macro-off-25pct.json` | 4 | 520 kcal, 26 P, 52 C, 12 F (E = 420, 24% off) | `MACRO_MISMATCH` |
| `unknown-label.json` | 4 | as `valid` | accepted, `Keto` dropped; `VEGAN` dropped too when the catalogue contradicts it |
| `dairy-free-with-milk.json` | 2 (recipe C) | 520 kcal, 30 P, 60 C, 15 F | accepted, `DAIRY_FREE` and `NUT_FREE` dropped (milk, peanut) |
| `html-label.json` | 4 | as `valid` | accepted, the HTML label dropped (NFR-005) |
