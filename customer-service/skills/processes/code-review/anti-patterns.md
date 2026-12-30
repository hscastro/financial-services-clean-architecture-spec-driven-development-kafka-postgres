# Anti-Patterns — Code Review

- **Controller com regra de negócio:** calcular resíduo de parcelas ou decidir elegibilidade (`ACTIVE` vs `BLOCKED`) dentro de REST controllers.
- **Dual-write no caso de uso:** chamar `kafkaTemplate.send(...)` diretamente dentro de `UseCase` em vez de gravar em `outbox_events`.
- **Engolir exceção de concorrência:** capturar `OptimisticLockException` e retornar `200 OK` ou ignorar rollback.
- **Review cosmético sem invariante:** aprovar PR apenas por estilo sem verificar `version`, `Idempotency-Key` ou `processed_events`.