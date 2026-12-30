# Checklist — Code Review

- [ ] Escopo restrito à feature declarada em `tasks.md` (sem alterações não autorizadas em `constitution.md`/`specs.md`/`plan.md`).
- [ ] Regra de dependência respeitada: `entities` <- `usecases` <- `adapters` <- `frameworks`.
- [ ] Valores monetários em centavos inteiros (`BIGINT`/`long`) + moeda (`BRL`); taxas em decimal exato.
- [ ] Mutação com evento usa **Outbox Pattern** na mesma transação ACID (`partition_key = id_contrato` em contratos/pagamentos).
- [ ] Idempotência HTTP (`Idempotency-Key`) e Kafka (`processed_events`) presentes e testadas.
- [ ] Redaction LGPD/PCI aplicada em logs, presenters e payloads de eventos.
- [ ] Cobertura e testes verdes conforme a skill do serviço (`customer`, `product-catalog`, `contract`, `payment`, `notification-audit`).