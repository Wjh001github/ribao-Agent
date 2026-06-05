# CODEMAP Index

> Auto-generated file-level index. Workflow: **KEYWORDS.md** → search / shard Grep → Read 2–5 files.
> Regenerate: `node build-index.mjs --root D:\Java\ribao`

## Stats

- **Files indexed**: 289
- **Shards**: 7
- **Generated**: 2026-06-05T10:04:10.143Z
- **Git**: not a repo (no commit tracking)


## Quick route

1. Read [KEYWORDS.md](KEYWORDS.md) for hot terms
2. Run `node search-codemap.mjs --root . --q "<term>"`
3. Or Grep `CODEMAP/shards/<shard>.md`

## Shards

| Shard | Files |
|-------|-------|
| [controller](shards/controller.md) | 22 |
| [dao](shards/dao.md) | 22 |
| [entity](shards/entity.md) | 37 |
| [frontend-misc](shards/frontend-misc.md) | 132 |
| [frontend-views](shards/frontend-views.md) | 22 |
| [mapper](shards/mapper.md) | 5 |
| [service](shards/service.md) | 49 |

## Agent rules

- Do **not** SemanticSearch entire repo when CODEMAP exists
- Prefer index rows (routes/symbols) before reading full source files
