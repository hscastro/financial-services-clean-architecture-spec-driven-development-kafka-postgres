# Plan — customer-service

## Estrutura de Camadas
- `domain/entities`: `Cliente`, Value Objects (`Documento`, `Endereco`, `StatusCliente`).
- `application/usecases`: `CadastrarCliente`, `ConsultarCliente`, `AvaliarElegibilidade`, `AlterarStatusCliente`.
- `interfaces/adapters`: `ClienteController`, `ClientePresenter`, `ClienteRepositoryGateway`, `OutboxGateway`.
- `infrastructure`: entidades JPA/SQL, mapeadores, configuração de segurança e relay de Outbox.

## Dados e Integração
- PostgreSQL dedicado: `clientes` (unique index em `documento`), `outbox_events`, `processed_events`.
- Comunicação: REST síncrono para `contract-service`; Kafka tópico `financeiro.clientes.status-alterado.v1`.