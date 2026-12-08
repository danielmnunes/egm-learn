# 04 — Laboratório Prático End-to-End (Java 25 + Spring Boot 4.2.0 + Gradle)

> **Verificado contra:** EGM `v0.2.0` (`main @91dd99f`) · `agy` CLI `1.5.25` · Java `25` · Spring Boot `4.2.0` · Gradle `9.9.3`

[← 01 — Conceitos](01-conceitos-e-agy-cli.md) · [Índice (README)](../README.md) · **Referências:** [02 Skills](02-guia-skills-e-prompts.md) · [03 Agents](03-guia-agents-goldfish.md)

---

Este roteiro traz **4 missões práticas** autocontidas para você executar **na raiz do repositório clonado** usando o `agy` CLI.

## Pré-flight Obrigatório (antes das missões)

1. **Valide o plugin e o ambiente** seguindo o [Quickstart do README](../README.md#quickstart-15-min) (`agy plugin list` deve mostrar `0.2.0` e `8 skills`).
2. **Valide a suíte base de testes** na raiz do repositório (o wrapper Gradle `9.9.3` já está incluído no projeto):
   - **Linux / macOS:**
     ```sh
     ./gradlew test
     ```
   - **Windows (PowerShell / CMD):**
     ```powershell
     .\gradlew.bat test
     ```
   Confirme que o comando termina com `BUILD SUCCESSFUL`.
3. **Como trabalhar com sessões e gates no `agy`:**
   - Para iniciar o `agy` na raiz do repositório, execute `agy`. Quando uma missão pedir uma **nova sessão**, encerre a sessão atual (Ctrl+C ou comando de saída do CLI) e abra `agy` novamente.
   - Durante skills como `/egm:egm-brainstorm`, `/egm:egm-draft`, `/egm:egm-review` e `/egm:egm-resolve`, o agente pausa em **gates interativos** apresentando opções numeradas ou botões de escolha no chat — selecione a opção indicada no passo ou responda em texto quando solicitado.

---

## Visão Geral das Missões

| Missão | Objetivo | Skills / Agents praticados | Sessão recomendada | Tempo e custo estimado |
| :--- | :--- | :--- | :--- | :--- |
| **1. Drift Report e Auditoria** | Detectar divergências intencionais em `docs/designs/orders-api.md` | `/egm:egm-drift-report`, `/egm:egm-review-loop` (`egm-codebase-details`, `egm-structural`) | Nova sessão | ~3–5 min · ~15k–35k tokens |
| **2. Documentação *Peanuts & Hay*** | Gerar contratos `EGM.md` por pacote Java sem tocar no `README.md` raiz | `/egm:egm-bootstrap`, `/egm:egm-drift-report` | Nova sessão | ~3–6 min · ~20k–40k tokens |
| **3. Fluxo Completo (Webhooks)** | Especificar, revisar com Goldfishes, resolver e implementar Webhook Delivery | `/egm:egm-brainstorm`, `draft`, `review`, `resolve` | Mesma sessão do início ao fim | ~20–30 min · ~300k+ tokens |
| **4. Iteração Rápida** | Adicionar paginação e filtro por status na listagem de pedidos | `/egm:egm-lite` | Nova sessão | ~5–8 min · ~30k–60k tokens |

---

## Resetar o Laboratório

As Missões 2, 3 e 4 criam ou alteram arquivos em `src/` e `docs/`. Para que você possa repetir qualquer missão do estado limpo sem afetar as demais, execute **cada missão em um branch separado** criado a partir da tag `lab-start`:

```sh
# Antes de começar a missão N (ex.: missao-1, missao-2, missao-3, missao-4)
git switch -c missao-1 lab-start
```

Para descartar alterações de uma missão e voltar ao estado inicial:

```sh
git switch -f lab-start
git branch -D missao-1
git clean -fd
```

> [!WARNING]
> `git clean -fd` apaga todos os arquivos não rastreados do diretório de trabalho — inclusive artefatos temporários ignorados no `.gitignore` (`concepts_brief.md`, `*_DRIFT_REPORT.md`, relatórios de review) e eventuais páginas salvas localmente de URLs externas usadas durante revisões.

---

## Missão 1 — Detectar o Drift Intencional em `docs/designs/orders-api.md`

### Pré-requisitos e Sessão
- Crie um branch limpo a partir da tag inicial e abra uma sessão do `agy` na raiz do repositório:
  ```sh
  git switch -c missao-1 lab-start
  agy
  ```
- O arquivo [docs/designs/orders-api.md](../docs/designs/orders-api.md) contém divergências propositais em relação ao código Java em `src/main/java/dev/egm/orders/`.
- **Referência:** [/egm:egm-drift-report](02-guia-skills-e-prompts.md#8-egmegm-drift-report--detecção-de-drift-entre-spec-e-código) · [/egm:egm-review-loop](02-guia-skills-e-prompts.md#6-egmegm-review-loop--loop-customizado-de-revisão) · [egm-codebase-details](03-guia-agents-goldfish.md#8-egm-codebase-details-pedantic-technical-quality-auditor)

### Tempo e Custo Estimado
- **Tempo:** ~3–5 min · **Subagentes:** 2 Goldfishes no Passo 2 (`egm-codebase-details` + `egm-structural`).

### Execução

**Passo 1 — Peça ao detector de drift para conferir os designs:**
```text
/egm:egm-drift-report Confira se os documentos em docs/designs/ ainda batem com o código atual do projeto e liste tudo o que divergiu.
```

**Passo 2 — Audite o documento por aderência ao código e estrutura com `/egm:egm-review-loop`:**
```text
/egm:egm-review-loop Revise docs/designs/orders-api.md inteiro sob dois olhares: fidelidade ao código real do projeto (como plano pronto para implementação) e organização estrutural (como especificação de feature). Compare o texto com o código Java e a configuração do build para apontar divergências e lacunas.
```

### Resultado Esperado (Checkpoint)
- O Passo 1 gera `YYYY-MM-DD_DRIFT_REPORT.md` na raiz do workspace listando divergências objetivas entre `docs/designs/orders-api.md` e `src/`.
- O Passo 2 grava `goldfish_review_report.md` com os achados de `egm-codebase-details` e `egm-structural`.

<details>
<summary>Ver gabarito esperado (contém spoilers — abra só depois de ler o seu YYYY-MM-DD_DRIFT_REPORT.md)</summary>

1. **4 drifts intencionais principais:**
   - **Rota base:** o doc cita `/api/orders`, mas [OrderController.java](../src/main/java/dev/egm/orders/web/OrderController.java#L20) expõe `/api/v1/orders`.
   - **Status ausente (e CUJ 2 completo):** o doc lista `REFUNDED` em `OrderStatus` e um fluxo de reembolso (`CUJ 2`), mas [OrderStatus.java](../src/main/java/dev/egm/orders/domain/OrderStatus.java#L3-L7) tem apenas `PENDING`, `CONFIRMED` e `CANCELLED`, sem fluxo de reembolso em `Order` ou `OrderService`.
   - **Tipo monetário:** o doc usa `BigDecimal amount`, mas [Order.java](../src/main/java/dev/egm/orders/domain/Order.java#L31), [CreateOrderRequest.java](../src/main/java/dev/egm/orders/web/CreateOrderRequest.java#L14) e [OrderResponse.java](../src/main/java/dev/egm/orders/web/OrderResponse.java#L12) usam `long amountCents`.
   - **Campo `notes` ausente:** o doc especifica `notes` opcional (até 255 caracteres), inexistente na entidade e nos DTOs.

2. **Drifts secundários e lacunas de cobertura no código atual que o relatório também pode apontar:**
   - **Endpoints e operações omitidos no doc:** `GET /api/v1/orders/{id}`, `GET /api/v1/orders?customerId=...` e `POST /api/v1/orders/{id}/cancel` ([OrderController.java](../src/main/java/dev/egm/orders/web/OrderController.java#L43-L63)), além de `Order.cancel()` ([Order.java](../src/main/java/dev/egm/orders/domain/Order.java#L88-L93)).
   - **Classes de borda e erro omitidas:** [OrderResponse.java](../src/main/java/dev/egm/orders/web/OrderResponse.java), [ApiExceptionHandler.java](../src/main/java/dev/egm/orders/web/ApiExceptionHandler.java), [OrderNotFoundException.java](../src/main/java/dev/egm/orders/service/OrderNotFoundException.java), [InvalidOrderStateException.java](../src/main/java/dev/egm/orders/service/InvalidOrderStateException.java) e [OrdersApplication.java](../src/main/java/dev/egm/orders/OrdersApplication.java).
   - **Método de repositório não utilizado:** `OrderRepository.findByStatusOrderByCreatedAtDesc` ([OrderRepository.java](../src/main/java/dev/egm/orders/repository/OrderRepository.java#L14)) não é chamado por `OrderService` nem testado.
   - **Testes sem link explícito no plano:** [OrderTest.java](../src/test/java/dev/egm/orders/domain/OrderTest.java), [OrderRepositoryTest.java](../src/test/java/dev/egm/orders/repository/OrderRepositoryTest.java) e [OrderControllerTest.java](../src/test/java/dev/egm/orders/web/OrderControllerTest.java) (além da ausência de `OrderServiceTest`).

</details>

> **Decisão humana:** no EGM, **você** decide se atualiza `orders-api.md` para refletir o código ou abre uma tarefa para implementar `REFUNDED` e `notes`. Como esta missão roda no branch `missao-1`, você pode experimentar editar o doc à vontade sem impactar as Missões 2–4.

### Resetar esta Missão
Veja [Resetar o Laboratório](#resetar-o-laboratório) (trocando `missao-1` conforme o branch criado).

---

## Missão 2 — Documentar os Pacotes Java com `/egm:egm-bootstrap`

### Pré-requisitos e Sessão
- Crie um branch limpo e inicie uma **nova sessão** do `agy` na raiz do repositório:
  ```sh
  git switch -c missao-2 lab-start
  agy
  ```
- **Referência:** [/egm:egm-bootstrap](02-guia-skills-e-prompts.md#7-egmegm-bootstrap--documentação-automática-peanuts--hay)

### Tempo e Custo Estimado
- **Tempo:** ~3–6 min · **Subagentes:** scouts read-only `goldfish-explorer` por pacote Java (+ Goldfish opcional no drift check final).

### Execução

Peça para o bootstrap gerar os contratos (*Peanuts*: `Interface`, `Invariants`, `Side Effects`) salvando como `EGM.md` em cada pasta, sem tocar em nenhum `README.md`:

```text
/egm:egm-bootstrap Documente os pacotes Java da aplicação em src/main/java/dev/egm/orders salvando os contratos como EGM.md em cada pasta para não mexer nos READMEs do projeto.
```

Ao final, quando a skill perguntar se você deseja validar os contratos gerados com `/egm:egm-drift-report`, **aceite** a opção.

### Resultado Esperado (Checkpoint)
1. Foram criados arquivos `EGM.md` nos pacotes folha (`domain/EGM.md`, `repository/EGM.md`, `service/EGM.md`, `web/EGM.md`) citando símbolos reais (como `[Order.java:confirm]`, `[OrderService.java:confirmOrder]`).
2. Em `src/main/java/dev/egm/orders/EGM.md` (nível *Hay*), o `/egm:egm-bootstrap` resumiu os subpacotes com links relativos e documentou `OrdersApplication.java`.
3. O `/egm:egm-drift-report` opcional sobre os contratos gerados foi concluído sem apontar símbolos alucinados.

### Resetar esta Missão
Veja [Resetar o Laboratório](#resetar-o-laboratório) usando `missao-2`.

---

## Missão 3 — Fluxo Completo EGM: Feature de Webhook Delivery (Java + JPA + H2)

### Pré-requisitos e Sessão
- Crie um branch limpo e inicie uma **nova sessão** do `agy` na raiz do repositório:
  ```sh
  git switch -c missao-3 lab-start
  agy
  ```
- **Importante:** mantenha **esta mesma sessão** do Elephant da Etapa 3.1 até a Etapa 3.5 para preservar o histórico de decisões quando o `/egm:egm-resolve` rodar. (Os revisores Goldfish do `/egm:egm-review` já são isolados automaticamente.)
- **Referência:** [Brainstorm](02-guia-skills-e-prompts.md#1-egmegm-brainstorm--ideação-multi-lente-e-stress-test) · [Draft](02-guia-skills-e-prompts.md#2-egmegm-draft--construção-do-design-doc-seção-por-seção) · [Review](02-guia-skills-e-prompts.md#3-egmegm-review--revisão-goldfish-em-5-estágios) · [Resolve](02-guia-skills-e-prompts.md#4-egmegm-resolve--resolução-de-achados-com-memória-de-elephant)

### Tempo e Custo Estimado
- **Tempo:** ~20–30 min no ciclo completo · **Custo:** ~300k+ tokens (no mínimo 10 Goldfishes no review completo + 7 no brainstorm).
- *(Para economizar tokens na primeira execução, escolha `Feature spec only` no `/egm:egm-review` antes de escrever o plano detalhado.)*

### Execução

#### Etapa 3.1 — Brainstorm do problema e restrições
> **Contexto automático do projeto:** a skill local `orders-elephant` em [.agents/skills/orders-elephant/SKILL.md](../.agents/skills/orders-elephant/SKILL.md) é descoberta automaticamente pelo `agy`, então você não precisa de um turno manual para carregá-la — comece direto descrevendo o problema.

```text
/egm:egm-brainstorm Quando um pedido for confirmado ou cancelado, sistemas parceiros precisam ser avisados quase em tempo real por webhook HTTP. Hoje a gente só grava o pedido no banco e não dispara nada — não podemos perder avisos se a aplicação cair no meio do caminho, precisamos evitar processamento duplicado nos parceiros e garantir que eles consigam validar a autenticidade da chamada, tudo isso sem subir Kafka ou outro broker externo agora. Como podemos desenhar isso de forma simples e confiável?
```

- O Elephant vai ler o código atual e responder com perguntas abertas (latência aceitável, política de reenvio, armazenamento das pendências no banco, etc.) — responda com números e restrições reais.
- Quando aparecer o gate de prontidão, escolha **`Review with Goldfishes`**.
- Leia `concepts_brief.md` na raiz do workspace e verifique se as objeções levantadas pelas 7 lentes Goldfish (YAGNI, observabilidade, concorrência entre workers, etc.) foram endereçadas.

#### Etapa 3.2 — Draft seção por seção
Na **mesma sessão**, execute:

```text
/egm:egm-draft
```

- Aprove ou peça revisão de cada seção gerada em `design_draft.md`.
- Quando surgir um ponto de decisão arquitetural apresentado pelo agente (ex.: polling periódico vs. execução assíncrona com Virtual Threads do Java 25), escolha a opção que melhor atende ao seu objetivo.
- Ao concluir o rascunho, peça ao agente para salvar a versão aprovada em **`docs/designs/webhook-delivery.md`** e atualizar [docs/designs/SITEMAP.md](../docs/designs/SITEMAP.md) (ou faça a cópia manualmente).

#### Etapa 3.3 — Revisão Goldfish em 5 estágios
Ainda na **mesma sessão do Elephant** (os revisores Goldfish já rodam em contexto isolado, enquanto manter o Elephant vivo preserva sua memória de decisão para o `/egm:egm-resolve`), execute:

```text
/egm:egm-review Quero fazer a revisão completa do design em docs/designs/webhook-delivery.md.
```

- No menu interativo, escolha:
  - **`"Interactive review with all review rubrics (step-by-step, check in after each review)"`** para acompanhar Estágios 5 → 6 → 7 → 8 → 9 passo a passo, **ou**
  - **`"Consolidated report with all review rubrics (runs full flow without stopping)"`** para gerar os 5 relatórios e o `consolidated_review_report.md` sem pausas.

#### Etapa 3.4 — Resolução dos achados
- **Se escolheu o modo Interativo:** nos Estágios 7 e 9, selecione **`"Resolve findings with agent (evaluate findings, propose fixes, and apply approved edits)"`**.
- **Se escolheu o modo Consolidado:** leia `consolidated_review_report.md` na raiz do workspace e execute:
  ```text
  /egm:egm-resolve Vamos avaliar os achados do relatório consolidado sobre docs/designs/webhook-delivery.md e decidir o que corrigir e o que contestar.
  ```
- Em ambos os casos, abra `goldfish_review_report.md`, inspecione as classificações (`PROPOSE FIX`, `CONTEST`, `ESCALATE`, `DECLINE`) e use `interactive breakdown` na primeira vez (ou `auto accept` para aplicar os `PROPOSE FIX`).

#### Etapa 3.5 — Implementação em Java 25 + Spring Boot 4.2.0 + JUnit 6
Só avance quando todos os achados **Blocker** e **Major** estiverem resolvidos e você atualizar o status do documento em `docs/designs/webhook-delivery.md` para `Approved`. Na sessão atual (ou em uma nova sessão), envie:

```text
O design em docs/designs/webhook-delivery.md foi aprovado. Implemente o plano passo a passo seguindo as convenções do projeto, crie os testes adequados e valide rodando a suíte de testes do Gradle.
```

### Resultado Esperado (Checkpoint)
1. `docs/designs/webhook-delivery.md` salvo com status `Approved` e indexado em `docs/designs/SITEMAP.md`.
2. Código implementado em `src/main/java/dev/egm/orders/` com testes novos em `src/test/java/dev/egm/orders/`.
3. `./gradlew test` (Linux/macOS) ou `.\gradlew.bat test` (Windows) finalizando com `BUILD SUCCESSFUL`.

### Resetar esta Missão
Veja [Resetar o Laboratório](#resetar-o-laboratório) usando `missao-3`.

---

## Missão 4 — Iteração Rápida com `/egm:egm-lite`

### Pré-requisitos e Sessão
- Crie um branch limpo e inicie uma **nova sessão** do `agy` na raiz do repositório:
  ```sh
  git switch -c missao-4 lab-start
  agy
  ```
- **Referência:** [/egm:egm-lite](02-guia-skills-e-prompts.md#5-egmegm-lite--protocolo-rápido-de-5-passos-bugs-refactors-e-ajustes)

### Tempo e Custo Estimado
- **Tempo:** ~5–8 min · **Subagentes:** 2 Goldfishes (auditoria do checklist + auditoria do diff final).

### Execução

> **Contexto automático do projeto:** assim como na Missão 3, a skill local `orders-elephant` é descoberta automaticamente pelo `agy` — vá direto ao pedido.

**Inicie o *Critique Pause* com `/egm:egm-lite`:**
```text
/egm:egm-lite A listagem de pedidos está crescendo demais: quero paginar a resposta (trazendo os mais recentes primeiro, 20 por página) e permitir filtrar opcionalmente por status. Veja se mudar o formato da resposta pode quebrar quem já consome a API hoje e garanta cobertura de testes.
```
*(O Elephant vai ler o código atual e apontar o risco de quebrar o contrato JSON de `GET /api/v1/orders` — que hoje retorna uma lista simples — antes de montar o plano.)*

**Turnos seguintes — avance usando os comandos curtos da máquina de estados do `egm-lite`:**
1. Gere o checklist (`egm_lite_checklist.md`):
   ```text
   checklist
   ```
2. Audite o checklist com um Goldfish antes de alterar código (se houver achados, decida no chat como ajustá-los):
   ```text
   goldfish
   ```
3. Execute a implementação e rode os testes (`./gradlew test` ou `.\gradlew.bat test`):
   ```text
   exec
   ```
4. Audite o diff final com um Goldfish (se apontar ajustes, resolva no chat antes de finalizar):
   ```text
   goldfish
   ```

### Resultado Esperado (Checkpoint)
1. `egm_lite_checklist.md` gerado e auditado.
2. `OrderController`, `OrderService`, `OrderRepository` e `OrderControllerTest` atualizados com paginação e filtro por `OrderStatus`.
3. `./gradlew test` (Linux/macOS) ou `.\gradlew.bat test` (Windows) finalizando com `BUILD SUCCESSFUL` e diff aprovado no `goldfish` final.

### Resetar esta Missão
Veja [Resetar o Laboratório](#resetar-o-laboratório) usando `missao-4`.

---

## Como levar essa estrutura para o seu projeto Java/Gradle real

1. Instale e verifique o plugin EGM (`v0.2.0`) no `agy` conforme o [README](../README.md#2-instale-e-verifique-o-plugin-egm-v020).
2. Crie `.agents/skills/<seu-projeto>-elephant/SKILL.md` apontando para o seu `build.gradle.kts`, módulos, invariantes de domínio e comando `./gradlew test` / `.\gradlew.bat test` (use [.agents/skills/orders-elephant/SKILL.md](../.agents/skills/orders-elephant/SKILL.md) como modelo).
3. Crie `docs/designs/SITEMAP.md` para indexar especificações aprovadas.
4. Use `/egm:egm-lite` no dia a dia e reserve `/egm:egm-brainstorm` → `/egm:egm-draft` → `/egm:egm-review` para decisões com impacto arquitetural duradouro.
5. Execute `/egm:egm-drift-report` periodicamente sobre `docs/designs/` (por exemplo, semanalmente, via `/schedule` no `agy` ou em pipeline de CI) para impedir que código e documentação se separem.

---

[← 01 — Conceitos](01-conceitos-e-agy-cli.md) · [Índice (README)](../README.md) · **Referências:** [02 Skills](02-guia-skills-e-prompts.md) · [03 Agents](03-guia-agents-goldfish.md)
