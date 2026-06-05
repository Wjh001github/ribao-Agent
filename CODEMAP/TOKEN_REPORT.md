# CODEMAP Token Measurement Report

Generated: 2026-06-05T10:04:51.497Z
Project: `D:\Java\ribao`
Estimation: token ≈ ceil(bytes / 4)

## Summary

| Check | Threshold | Result |
|-------|-----------|--------|
| savings_vs_bad | >= 60% | PASS |
| savings_vs_good | >= -15% | FAIL |
| codemap navigation | 100% | PASS |
| **Overall** | all pass | **FAIL** |

## Per-scenario results

### S1_controller_lookup: leave_approval

| Path | Bytes | ~Tokens |
|------|-------|---------|
| path_bad_all_controllers | 88223 | 22056 |
| path_good_grep | 3904 | 976 |
| path_codemap | 6520 | 1630 |

- savings_vs_bad: **92.6%**
- savings_vs_good: **-67.0%** (CODEMAP costlier)
- codemap grep hits: 1
- navigation success: yes

### S2_service_lookup: Where is BusinessTripService business logic / service?

| Path | Bytes | ~Tokens |
|------|-------|---------|
| path_bad_all_services | 160664 | 40166 |
| path_good_grep | 1063 | 266 |
| path_codemap | 2965 | 742 |

- savings_vs_bad: **98.2%**
- savings_vs_good: **-178.9%** (CODEMAP costlier)
- codemap grep hits: 2
- navigation success: yes

### S3_config_auth: Where is auth / security / config?

| Path | Bytes | ~Tokens |
|------|-------|---------|
| path_bad_broad_sample | 34003 | 8501 |
| path_good_architecture | 9046 | 2262 |
| path_codemap | 12949 | 3238 |

- savings_vs_bad: **61.9%**
- savings_vs_good: **-43.1%** (CODEMAP costlier)
- codemap grep hits: 26
- navigation success: yes

## Multi-round session (5 rounds × 3 scenarios)

Simulates repeated location tasks in one long session. CODEMAP reads INDEX once.

| Path | Cumulative bytes | ~Tokens |
|------|------------------|---------|
| good (grep + arch each time) | 70065 | 17517 |
| codemap (INDEX once + per-task) | 78534 | 19634 |

Cumulative savings vs good path: **-12.1%**

## Review conclusions

### Does CODEMAP reduce tokens?

**Partially.** CODEMAP beats bad paths but may not beat an already-efficient Grep workflow on every scenario.

### When it helps most

- Agent reads entire packages (controller/service) instead of pinpointing files
- Long sessions with multiple location queries (INDEX amortized)
- Files not documented in ARCHITECTURE.md

### When benefit is marginal

- User already @-mentions target files
- Single precise Grep finds the answer
- INDEX + shard overhead vs tiny ARCHITECTURE.md

### Priority improvements

1. Tune `CODEMAP/benchmark-queries.json` for your domain navigation cases
2. Add `CODEMAP/query-expansions.json` for synonyms / 中文别名
3. Track CODEMAP in git + run `validate-index.mjs` in CI
