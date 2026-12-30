# Anti-Patterns — Implementation

- **Big-bang horizontal:** criar todos os controllers e entidades de 3 features de uma vez antes de fechar uma fatia testável.
- **Vazamento de DTO/Entidade JPA:** retornar entidade `@Entity` do banco diretamente no controller ou no `UseCase`.
- **Cache como fonte de verdade:** ler catálogo apenas do Redis sem fallback/reconciliação com PostgreSQL.
- **Mutação destrutiva em financeiro:** fazer `DELETE` ou `UPDATE` sobre pagamento liquidado para representar estorno/chargeback.