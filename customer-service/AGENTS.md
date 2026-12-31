# AGENTS.md — Governança SDD do `customer-service`

## 1. Escopo e Princípios Inegociáveis
Este arquivo governa o desenvolvimento assistido por IA **exclusivamente** dentro de `financial-services/customer-service/`.

- **Bounded Context:** identidade cadastral (`PF`/`PJ`), validação documental (`CPF`/`CNPJ`), endereço estruturado, governança de `status` (`PENDING_KYC`, `ACTIVE`, `BLOCKED`), avaliação de elegibilidade para novos contratos e publicação de `ClienteStatusAlterado` via **Outbox Pattern**.
- **Regra de Dependência (Clean Architecture):** `domain/entities` <- `application/usecases` <- `interfaces/adapters` <- `infrastructure`. Proibido importar frameworks web, ORM/JPA, drivers de banco, JSON/Jackson ou clientes Kafka/HTTP em `domain/entities` e `application/usecases`.
- **Separação estrita de papéis:** nenhum agente pode revisar o próprio código, alterar `constitution.md`/`specs.md` sem parecer prévio ou executar mais de uma feature por ciclo.
- **Fronteira entre serviços:** proibido acessar bancos de outros serviços ou embutir regras de catálogo, parcelamento ou pagamento neste serviço.

---

## 2. Fontes da Verdade e Artefatos do Serviço

| Artefato | Caminho | Finalidade |
| :--- | :--- | :--- |
| Constitution | `financial-services/customer-service/constitution.md` | Princípios imutáveis, LGPD e gates de qualidade |
| Specs | `financial-services/customer-service/specs.md` | Requisitos funcionais, invariantes PF/PJ e critérios BDD |
| Plan | `financial-services/customer-service/plan.md` | Arquitetura, portas, tabelas (`clientes`, `outbox_events`) e tópicos |
| Tasks | `financial-services/customer-service/tasks.md` | Backlog dividido em `FEAT-01` e `FEAT-02` |
| Skill do Serviço | `skills/customer-service/SKILL.md` | Regras de domínio, validações e pisos de cobertura |
| Processos | `skills/processes/{code-review,implementation,testing}/` | Checklists, exemplos e anti-patterns transversais |

---

## 3. Roles e Responsabilidades (`customer-service`)

| Role | Arquivo de Definição | Pode Alterar | Proibido |
| :--- | :--- | :--- | :--- |
| **Constitution & Spec Reviewer** | `docs/roles/customer-service/constitution-spec-reviewer.md` | Emite `PARECER_SPEC` | Escrever código, editar `tasks.md` ou aprovar PR |
| **Architect / Planner** | `docs/roles/customer-service/architect-planner.md` | `plan.md` (se aprovado), `tasks.md` e `PLAN_TASK_READY` | Implementar código ou emitir `APPROVE` de diff |
| **Implementer** | `docs/roles/customer-service/implementer.md` | Código/testes **de 1 feature por vez** e marcação em `tasks.md` (após review) | Mudar escopo, editar specs ou autoaprovar `git diff` |
| **Code Reviewer** | `docs/roles/customer-service/code-reviewer.md` | Emite `REVIEW_DECISION` (`APPROVE` / `REQUEST_CHANGES`) | Reescrever a feature inteira ou relaxar regras LGPD/Clean |

---

## 4. Protocolo de Handoff Obrigatório (Loop SDD)

Pular etapas é proibido. O ciclo é executado **uma feature por vez** (`FEAT-01` antes de `FEAT-02`):

```text
[1. Constitution & Spec Reviewer]
       │  handoff: PARECER_SPEC (APPROVED | BLOCKED)
       ▼
[2. Architect / Planner]
       │  handoff: PLAN_TASK_READY (feature alvo + não-escopo + contratos)
       ▼
[3. Implementer]
       │  handoff: DIFF_READY (arquivos + testes + cobertura)
       ▼
[4. Code Reviewer]
       ├─ REQUEST_CHANGES ──► retorna ao [3. Implementer]
       └─ APPROVE ──────────► marca tasks concluídas em tasks.md