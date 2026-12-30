---
name: sdd-testing
description: Estratégia de testes em camadas (unitários, integração com Testcontainers, contratos e cobertura) para o sistema financeiro.
---

# Propósito
Provar matematicamente e empiricamente que invariantes, concorrência, idempotência, segurança de webhook e eventos Kafka funcionam sob falha real.

# Pirâmide e Gates
- **Unitários:** regras puras (`CPF`/`CNPJ`, arredondamento de parcelas, máquina de estados, redaction LGPD).
- **Integração (Testcontainers):** PostgreSQL, Redis e Kafka reais (Outbox, `processed_events`, `Idempotency-Key`, TTL/invalidação).
- **Contrato/Segurança:** validação de schemas `v1` (`BACKWARD`), assinatura HMAC de webhook (`401`) e ausência de PII/PAN/CVV.