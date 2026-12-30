# Examples — Implementation

## Fatia Vertical em `contract-service` (`FEAT-01`)
1. `domain/entities`: `Contrato`, `Parcela`, `SnapshotProduto`, distribuidor de centavos com resíduo na última parcela.
2. `application/usecases`: `EmitirContratoUseCase` orquestrando `ClienteElegibilidadePort`, `ProdutoSnapshotPort`, `IdempotencyPort` e `OutboxPort`.
3. `interfaces/adapters` + `infrastructure`: `ContratoController`, gateways HTTP com timeout/circuit breaker e repositório transacional com `version`.
4. `tests`: unitários do domínio/caso de uso + Testcontainers de emissão e duplicidade por `Idempotency-Key`.