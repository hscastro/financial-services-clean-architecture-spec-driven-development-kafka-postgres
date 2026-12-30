# Tasks — customer-service

- [ ] CS-01: Implementar `Documento` (CPF/CNPJ validator), `Endereco` e `Cliente` com invariantes de transição de status.
- [ ] CS-02: Implementar `CadastrarClienteUseCase` e `AvaliarElegibilidadeUseCase` com testes unitários isolados.
- [ ] CS-03: Implementar `AlterarStatusClienteUseCase` com gravação atômica em `outbox_events`.
- [ ] CS-04: Implementar `ClienteRepositoryGateway`, `ClienteController` e `ClientePresenter` com redaction LGPD.
- [ ] CS-05: Testes de integração com Testcontainers (unicidade de documento, elegibilidade e Outbox).