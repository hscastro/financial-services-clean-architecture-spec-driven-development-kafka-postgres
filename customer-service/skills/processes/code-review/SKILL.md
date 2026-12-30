---
name: sdd-code-review
description: Revisão determinística de PR/feature em Clean Architecture para os 5 serviços financeiros.
---

# Propósito
Validar se a fatia vertical entregue respeita `constitution.md`, `specs.md`, `plan.md`, a regra de dependência da Clean Architecture e os invariantes financeiros (precisão em centavos, Outbox, idempotência, LGPD/PCI).

# Critério de Bloqueio (Merge Gate)
- Qualquer vazamento de framework/ORM/Kafka/HTTP em `domain/entities` ou `application/usecases` reprova o PR.
- Ausência de `Idempotency-Key` em comandos de escrita ou `processed_events` em consumers reprova o PR.
- Uso de `float`/`double` para dinheiro ou exposição de CPF/CNPJ/PAN/CVV em logs/eventos reprova o PR.