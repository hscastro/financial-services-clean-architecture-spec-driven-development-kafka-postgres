# Examples — Testing

## Cenário Crítico — `payment-service` + `contract-service`
- **Webhook inválido:** `POST /v1/webhooks/pagamentos/psp` com HMAC adulterado -> `401 Unauthorized`, zero linhas em `outbox_events`.
- **Replay de `PagamentoLiquidado`:** mesmo `event_id` entregue 2x -> `processed_events` bloqueia o 2º processamento; saldo da parcela e status `PAID` permanecem íntegros.
- **Estorno pós-quitação:** `PagamentoEstornado` reabre a parcela e reverte `Contrato` de `PAID` para `ACTIVE`/`OVERDUE`.