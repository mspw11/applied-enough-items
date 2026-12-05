# Development notes

Working notes written while porting Applied Enough Items from 1.20.1 Forge to
1.21.1 NeoForge: the original project brief, the porting plan, and the handoff
document from the planning phase.

They are **kept for the decision record only**. Several details are outdated by
design — they describe the plan, not the result. In particular:

- the lookup-history sort stage was dropped (JEI 19 no longer has one),
- the mod id is `applied_enough_items` (plural),
- the sort order lives in `config/applied_enough_items-client.json`, not in the
  mod config screen.

For how the mod actually behaves, see the top-level `README.md`.
