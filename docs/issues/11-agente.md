# 11 — Contrato do agente

Estado: feito.

- Branch: `feature/agent`
- Commits: `f6954a5` escreve `AGENTS.md`, a regra `.cursor/rules/pes-agent.mdc` e a entrada em `docs/decisoes.md`. `494d84c` desreferencia `null` em `printAll`. O commit que cita este ficheiro repõe o método.
- `pes check` no defeito: `nullaway fail` e `nullness fail` em `/work/src/main/java/app/Catalog.java`. O Index Checker ficou `ok`.
- `pes check` depois da correção: build, test, nullaway, nullness e index em `ok`.
