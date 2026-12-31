# Tasks — customer-service

## FEAT-01 — Onboarding e Identidade Cadastral (PF/PJ)
- [x] CS-01.1: Criar `Cliente` e Value Objects (`Documento` com validação de dígito verificador para CPF/CNPJ, `Endereco`, `TipoPessoa`, `StatusCliente`).
- [x] CS-01.2: Implementar `CadastrarClienteUseCase` e `ConsultarClienteUseCase` com mascaramento LGPD no presenter.
- [x] CS-01.3: Expor `POST /v1/clientes` e `GET /v1/clientes/{id}` com índice único em `documento` e testes unitários/integração.

## FEAT-02 — Elegibilidade e Governança de Status
- [ ] CS-02.1: Implementar `AvaliarElegibilidadeUseCase` e `GET /v1/clientes/{id}/elegibilidade`.
- [ ] CS-02.2: Implementar `AlterarStatusClienteUseCase` com gravação atômica em `outbox_events` (`ClienteStatusAlterado`).
- [ ] CS-02.3: Expor `PATCH /v1/clientes/{id}/status`, relay Outbox e testes de integração (elegibilidade + Outbox).
