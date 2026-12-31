---
name: customer-service-clean-arch
description: Regras de domínio, Clean Architecture e LGPD para o customer-service (PF/PJ e elegibilidade).
---

# Contexto do Serviço
Responsável pela identidade cadastral (`id_cliente`, `tipo_pessoa`, `documento`, `nome`, `data_nascimento`/`data_constituicao`, `endereco`, `status`) e avaliação de elegibilidade para contratação.

# Regras Obrigatórias
- Camadas: `domain/entities` <- `application/usecases` <- `interfaces/adapters` <- `infrastructure`.
- `documento` normalizado (somente dígitos) com índice `UNIQUE` no PostgreSQL.
- `PF` exige `data_nascimento`; `PJ` exige `data_constituicao`.
- Status permitidos: `PENDING_KYC`, `ACTIVE`, `BLOCKED`. Apenas `ACTIVE` retorna `elegivel: true`.
- Eventos publicados (`financeiro.clientes.status-alterado.v1`) não carregam CPF/CNPJ ou endereço completo.

# Gates de Verificação
- Cobertura: `>= 90%` em `domain`/`application` e `>= 80%` em `adapters`.
- Testes obrigatórios: CPF/CNPJ inválidos, conflito `409`, mascaramento LGPD e atomicidade com Outbox.