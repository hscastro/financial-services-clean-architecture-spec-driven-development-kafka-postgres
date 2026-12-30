# Anti-Patterns — Testing

- **Mocks em tudo no teste de integração:** substituir PostgreSQL/Kafka por mocks em testes de Outbox ou `processed_events`.
- **Testes acoplados a relógio local:** usar `LocalDateTime.now()` sem clock injetável em cálculos de vencimento/expiração.
- **Cobertura de fachada:** escrever testes superficiais de getters/setters sem cobrir arredondamento, `409 Conflict` ou DLQ.
- **Ignorar flaky tests de mensageria:** usar `Thread.sleep(...)` fixo em vez de polling assíncrono determinístico (ex.: Awaitility).