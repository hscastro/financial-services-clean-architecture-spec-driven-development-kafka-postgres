# Specs — customer-service

## Requisitos Funcionais
- RF-01: Cadastrar cliente PF ou PJ com `id_cliente`, `tipo_pessoa`, `documento`, `nome`, data correspondente, `endereco` estruturado e `status` inicial (`PENDING_KYC` ou `ACTIVE`).
- RF-02: Consultar cliente por `id_cliente` com visão mascarada ou autorizada conforme escopo.
- RF-03: Consultar elegibilidade (`GET /v1/clientes/{id}/elegibilidade`) retornando `{ elegivel, motivo, status }`.
- RF-04: Alterar `status` (`ACTIVE`, `BLOCKED`, `PENDING_KYC`) gravando `outbox_events` (`ClienteStatusAlterado`).

## Regras de Negócio e Edge Cases
- RN-01: Documento duplicado deve retornar `409 Conflict`.
- RN-02: Cliente `BLOCKED` ou `PENDING_KYC` retorna `elegivel: false` para novos contratos.
- RN-03: Atualização de endereço não altera contratos históricos já firmados.

## Critérios de Aceite (BDD)
- Dado um CPF válido inexistente, quando `POST /v1/clientes` for executado, então retorna `201 Created` e persiste o cliente normalizado.
- Dado um cliente `BLOCKED`, quando `GET /v1/clientes/{id}/elegibilidade` for consultado, então retorna `elegivel: false`.