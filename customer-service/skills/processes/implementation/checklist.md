# Checklist — Implementation

- [ ] Entidades e Value Objects criados sem anotações de ORM, JSON ou mensageria.
- [ ] Portas (`in`/`out`) definidas para dependências externas (`customer`, `product`, PSP/CIP, Redis, Outbox).
- [ ] Caso de uso implementa invariantes, transições de estado e propagação de `correlation_id`/`causation_id`.
- [ ] Adaptadores tratam erros de borda (`400`, `401` em webhook inválido, `404`, `409`, `422`).
- [ ] Migração/DDL e índices (ex.: `UNIQUE` em `documento`, `outbox_events`, `processed_events`) adicionados.
- [ ] `tasks.md` atualizado apenas para as sub-tarefas concluídas nesta feature.