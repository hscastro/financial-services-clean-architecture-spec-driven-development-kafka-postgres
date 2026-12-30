---
name: sdd-implementation
description: Execução de features em fatias verticais sob SDD e Clean Architecture.
---

# Propósito
Implementar uma única feature de `tasks.md` de dentro para fora (`domain` -> `application` -> `adapters` -> `infrastructure` -> testes), preservando isolamento, rastreabilidade e reversibilidade.

# Regra de Execução
- Ler `constitution.md`, `specs.md`, `plan.md`, `tasks.md` e a `SKILL.md` do serviço antes de editar código.
- Propagar `correlation_id` em toda entrada HTTP, gateway síncrono e envelope de evento.
- Manter estornos/alterações de catálogo como registros históricos/snapshots, nunca destrutivos.