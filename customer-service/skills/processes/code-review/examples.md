# Examples — Code Review

## Aprovado (Clean + Outbox)
- `AplicarLiquidacaoPagamentoUseCase` recebe `ContratoRepositoryPort`, `OutboxPort` e `IdempotencyPort` (interfaces).
- O adapter JPA abre transação única gravando `parcelas`, `version` (optimistic lock), `processed_events` e `outbox_events`.
- O evento `PagamentoLiquidado` carrega `event_id`, `correlation_id`, `causation_id` e `valor_pago_centavos` sem PII.

## Comentário de Revisão Acionável
- "Mover a validação de `dia_fechamento` do `CARTAO` para `ParametrosCartao` em `domain/entities`; o controller deve apenas validar formato HTTP."