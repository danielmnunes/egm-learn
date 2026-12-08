# EGM Orders Lab — Tutorial Prático de egm.dev com agy CLI, Java 25 e Gradle

> **Verificado contra:** EGM `v0.2.0` (`main @91dd99f`) · `agy` CLI `1.5.25` · Java `25` · Spring Boot `4.2.0` · Gradle `9.9.3`

Este repositório é um **laboratório prático em Português** para aprender e aplicar o **[Elephant-Goldfish Model (EGM)](https://egm.dev)** no **Antigravity CLI (`agy`)** usando um projeto **Java 25 + Spring Boot 4.2.0 + Gradle (Kotlin DSL) + Spring Data JPA + H2 + JUnit 6**.

Este tutorial baseia-se na documentação oficial da `egm.dev` (`google/elephant-goldfish-model`) e nas definições das **8 skills** e **10 agents** do plugin EGM `v0.2.0`.

---

## O que você encontra aqui

### 1. Trilha do Tutorial (Leitura Recomendada vs. Referência)

Siga a **Trilha Principal** (`01` → `04`) para entender os conceitos e executar as missões práticas. Consulte os guias `[Referência]` (`02` e `03`) sob demanda sempre que quiser ver o fluxo interno ou exemplos de prompts em linguagem natural.

| Guia | Papel na trilha | Conteúdo |
| :--- | :--- | :--- |
| [01 — Conceitos do EGM e Como Usar no Antigravity CLI (`agy`)](tutorial/01-conceitos-e-agy-cli.md) | **Trilha Principal** | Filosofia Elephant/Goldfish, Estágios 1–4 vs. 5–9, skills locais, prefixo `/egm:`, comportamento no `agy`, artefatos e custo/tempo. |
| [04 — Laboratório Prático End-to-End (Java 25 + Spring Boot 4.2.0 + Gradle)](tutorial/04-laboratorio-java-gradle.md) | **Trilha Principal** | 4 missões passo a passo isoladas em branches: detectar drift, gerar contratos *Peanuts & Hay*, projetar Webhook Delivery e evoluir a API com `/egm:egm-lite`. |
| [02 — [Referência] Guia Completo das 8 Skills e Prompts (`agy` CLI)](tutorial/02-guia-skills-e-prompts.md) | **Referência** | Regras internas e exemplos de prompts em linguagem natural para todas as 8 skills (`/egm:egm-brainstorm`, `draft`, `review`, `resolve`, `lite`, `review-loop`, `bootstrap`, `drift-report`). |
| [03 — [Referência] Guia Completo dos 10 Agents (Goldfish Personas & Orchestrators)](tutorial/03-guia-agents-goldfish.md) | **Referência** | Papel dos 10 agents instalados pelo plugin em `~/.gemini/config/plugins/egm/agents/*.md` (`%USERPROFILE%\.gemini\config\plugins\egm\agents\*.md` no Windows), os 5 Document Standards e prompts diretos. |

### 2. Projeto Java 25 + Spring Boot 4.2.0 + Gradle (Kotlin DSL)

Uma API REST funcional de gerenciamento de pedidos (`Order`):

- Build e toolchain Java 25: [build.gradle.kts](build.gradle.kts), [settings.gradle.kts](settings.gradle.kts), [gradle.properties](gradle.properties)
- Configuração H2 / JPA (`open-in-view: false`): [application.yml](src/main/resources/application.yml)
- Domínio e invariantes (`@Entity`, `@Version`): [Order.java](src/main/java/dev/egm/orders/domain/Order.java), [OrderStatus.java](src/main/java/dev/egm/orders/domain/OrderStatus.java)
- Repositório Spring Data JPA: [OrderRepository.java](src/main/java/dev/egm/orders/repository/OrderRepository.java)
- Camada de serviço transacional: [OrderService.java](src/main/java/dev/egm/orders/service/OrderService.java), [OrderNotFoundException.java](src/main/java/dev/egm/orders/service/OrderNotFoundException.java), [InvalidOrderStateException.java](src/main/java/dev/egm/orders/service/InvalidOrderStateException.java)
- Controllers REST e `ProblemDetail`: [OrderController.java](src/main/java/dev/egm/orders/web/OrderController.java), [CreateOrderRequest.java](src/main/java/dev/egm/orders/web/CreateOrderRequest.java), [OrderResponse.java](src/main/java/dev/egm/orders/web/OrderResponse.java), [ApiExceptionHandler.java](src/main/java/dev/egm/orders/web/ApiExceptionHandler.java)
- Testes JUnit 6 (`@DataJpaTest` e `@WebMvcTest` modularizados do Spring Boot 4.2.0): [OrderTest.java](src/test/java/dev/egm/orders/domain/OrderTest.java), [OrderRepositoryTest.java](src/test/java/dev/egm/orders/repository/OrderRepositoryTest.java), [OrderControllerTest.java](src/test/java/dev/egm/orders/web/OrderControllerTest.java)

### 3. Artefatos EGM pré-configurados no laboratório

- Skill local de contexto do projeto: [.agents/skills/orders-elephant/SKILL.md](.agents/skills/orders-elephant/SKILL.md)
- Índice de designs: [docs/designs/SITEMAP.md](docs/designs/SITEMAP.md)
- Design doc base com **drift intencional** para testar o `/egm:egm-drift-report`: [docs/designs/orders-api.md](docs/designs/orders-api.md)

---

## Quickstart (15 min)

### 1. Pré-requisitos

- **Antigravity CLI (`agy`)** instalado e autenticado (`agy --version` deve responder).
- **JDK 25** instalado (exigido pela `JavaLanguageVersion.of(25)` em [build.gradle.kts](build.gradle.kts)).
- **Não precisa instalar Gradle globalmente:** o wrapper Gradle `9.9.3` (`./gradlew` e `.\gradlew.bat`) já está incluído no repositório.

### 2. Instale e verifique o plugin EGM (`v0.2.0`)

Instale diretamente pela URL do GitHub para garantir a versão mais recente (com as **8 skills**, incluindo `/egm:egm-lite`):

```sh
agy plugin install https://github.com/google/elephant-goldfish-model
agy plugin list
```

Confirme na saída que aparece:
- `egm (enabled, 0.2.0)`
- `Components: 8 skills, 10 agents`

> [!WARNING]
> Se você instalou anteriormente pelo marketplace (`antigravity-plugins-official`), o `agy plugin list` pode mostrar a versão `0.1.1` com **7 skills** (sem `egm-lite`). Como o `agy plugin` não tem subcomando `update`, remova e reinstale via GitHub:
> ```sh
> agy plugin uninstall egm
> agy plugin install https://github.com/google/elephant-goldfish-model
> ```
> **Nota no Windows:** se o Antigravity App/IDE estiver aberto, ele pode manter arquivos travados em `%USERPROFILE%\.gemini\config\plugins\egm\` e retornar `Acesso negado`. Feche o Antigravity antes de rodar os comandos acima em um terminal comum.

### 3. Valide o projeto base na raiz do repositório

Clone ou acesse a raiz do repositório e rode a suíte de testes:

- **Linux / macOS:**
  ```sh
  ./gradlew test
  ```
- **Windows (PowerShell / CMD):**
  ```powershell
  .\gradlew.bat test
  ```

Aguarde a saída `BUILD SUCCESSFUL`.

### 4. Execute sua primeira verificação com o EGM (Missão 1)

Na raiz do repositório, inicie o `agy`:

```sh
agy
```

No chat do `agy`, peça para o detector de drift conferir os designs em `docs/designs/`:

```text
/egm:egm-drift-report Verifique se os documentos de design em docs/designs/ ainda batem com o código atual do projeto.
```

Ao terminar, abra o arquivo `YYYY-MM-DD_DRIFT_REPORT.md` gerado na raiz do projeto e compare as divergências encontradas com o código em `src/main/java/dev/egm/orders/`.

---

## Mapa Rápido: qual comando usar agora?

| Situação | Exemplo no chat do `agy` CLI |
| :--- | :--- |
| Tenho uma ideia grande (ex.: avisar parceiros via webhook) e quero explorar trade-offs | `/egm:egm-brainstorm <descreva o problema e suas restrições>` |
| Já alinhamos a ideia (`concepts_brief.md`) e quero redigir a spec seção por seção | `/egm:egm-draft` |
| Quero auditar um design doc em até 5 estágios com Goldfishes sem viés | `/egm:egm-review Revise o design em docs/designs/orders-api.md` |
| Já tenho um relatório de review e quero avaliar/aplicar os achados | `/egm:egm-resolve Vamos tratar os achados da última revisão` |
| Quero fazer uma mudança pequena/rápida (bugfix, filtro, refactor) com checklist + Goldfish | `/egm:egm-lite <descreva o problema ou melhoria desejada>` |
| Quero revisar qualquer Markdown (README, ADR, `orders-api.md`) escolhendo o foco da revisão | `/egm:egm-review-loop Revise docs/designs/orders-api.md verificando aderência ao código e estrutura` |
| Quero gerar contratos `EGM.md` por pacote Java (*Peanuts & Hay*) sem mexer nos READMEs | `/egm:egm-bootstrap Documente os pacotes Java da aplicação salvando o resultado como EGM.md em cada pasta` |
| Quero checar o que no código divergiu dos docs em `docs/designs/` | `/egm:egm-drift-report Veja o que no código divergiu dos designs em docs/designs/` |

---

## Por onde seguir?

- Para entender os conceitos e o modelo mental do EGM: **[01 — Conceitos do EGM e Como Usar no Antigravity CLI (`agy`)](tutorial/01-conceitos-e-agy-cli.md)**
- Se já completou o Quickstart e quer ir direto às missões práticas: **[04 — Laboratório Prático End-to-End (Java 25 + Spring Boot 4.2.0 + Gradle)](tutorial/04-laboratorio-java-gradle.md)**
