# Checklist — Testing

- [ ] Cobertura atinge os pisos do serviço (`>= 92%` em `contract-service`, `>= 90%` em `customer`/`product`/`payment`, `>= 85%` em `notification-audit`).
- [ ] Cenários de borda testados: resíduo de divisão (`100000 / 3`), valor zero/negativo, transições proibidas.
- [ ] Duplicidade testada: reenvio de `Idempotency-Key` (mesmo payload vs payload divergente) e replay de `event_id`.
- [ ] Concorrência testada: dois pagamentos/baixas simultâneos respeitando `version` (optimistic lock).
- [ ] Falhas externas testadas: timeout/circuit breaker em dependências síncronas, Redis indisponível e envio para `.dlq`.