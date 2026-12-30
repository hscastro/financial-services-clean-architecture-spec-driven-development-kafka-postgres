# Constitution — customer-service

## 1. Regra de Dependência (Clean Architecture)
- Camadas permitidas: `entities` <- `usecases` <- `adapters` <- `frameworks`.
- `entities` e `usecases` não podem importar Spring, JPA, Hibernate, Jackson, Kafka ou clientes HTTP.
- Toda saída externa (banco, mensageria, serviços terceiros) ocorre via interfaces/portas definidas em `usecases` ou `adapters`.

## 2. Identidade Legal e Qualidade de Dados
- `documento` é único por base e normalizado (apenas dígitos); validação estrita de dígito verificador para `CPF` (PF) e `CNPJ` (PJ).
- `PF` exige `data_nascimento`; `PJ` exige `data_constituicao` (e `razao_social`/`nome_fantasia`).

## 3. Privacidade (LGPD) e Segurança
- Logs estruturados devem mascarar `documento`, e-mail, telefone e logradouro.
- Eventos publicados nunca contêm CPF/CNPJ completo ou endereço integral.

## 4. Gates de Qualidade
- Cobertura: `>= 90%` em `entities` e `usecases`; `>= 80%` em `adapters`.
- Proibido *join* ou acesso direto ao banco do `customer-service` por outros serviços.