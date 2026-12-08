# 01 — Conceitos do EGM e Como Usar no Antigravity CLI (`agy`)

> **Verificado contra:** EGM `v0.2.0` (`main @91dd99f`) · `agy` CLI `1.5.25` · Java `25` · Spring Boot `4.2.0` · Gradle `9.9.3`

[← Índice (README)](../README.md) · [Laboratório (04) →](04-laboratorio-java-gradle.md)

---

## 1. O que é o Elephant-Goldfish Model (EGM)?

O **EGM** (*Elephant-Goldfish Model*) é um plugin de código aberto para **Spec-Driven Development (SDD)** criado com base no ensaio de Dave Rensin (*Elephants, Goldfish, and the New Golden Age of Software Engineering*).

O problema que o EGM resolve é clássico em engenharia assistida por IA: **quando a mesma sessão de chat que discutiu uma ideia também a revisa e implementa, ela sofre de viés de confirmação**. Premissas implícitas ficam na conversa, nunca vão para o documento, e acabam virando bugs ou retrabalho na implementação.

O EGM separa a responsabilidade em **três papéis**:

| Papel | Memória / Contexto | Responsabilidade |
| :--- | :--- | :--- |
| **Elephant** | Contexto amplo: código do projeto, histórico da conversa, restrições e decisões anteriores. | Explorar o problema (`/egm:egm-brainstorm`), redigir a especificação (`/egm:egm-draft`) e negociar/corrigir achados (`/egm:egm-resolve`). |
| **Goldfish** | **Contexto zerado (sessão isolada):** lê apenas o documento-alvo, sua persona/padrão e os arquivos de referência explícitos (`GoldfishContext`: lista de arquivos ou URLs aprovadas passados ao subagente). **Nunca vê o chat anterior.** | Auditar de forma independente e adversarial para expor premissas não ditas, lacunas de compreensão, riscos de escala e falhas no plano. |
| **Você (Humano)** | Objetivos de negócio, prioridades e restrições reais do time. | Decidir trade-offs de arquitetura, filtrar o que faz sentido nos relatórios de review e aprovar antes da implementação. |

> **Regra de ouro do EGM:** não force o fluxo completo (`brainstorm → draft → review`) para um bugfix trivial. Use a ferramenta certa para o tamanho da mudança: para tarefas pequenas, use `/egm:egm-lite`; para features novas ou mudanças arquiteturais, use o fluxo completo.

### Ciclo Completo: Estágios 1–4 vs. Estágios 5–9

Na especificação interna do EGM, o fluxo de design completo é dividido em **9 estágios**:

| Fase | Estágios | Onde acontece | Objetivo |
| :--- | :---: | :--- | :--- |
| **Ideação e Redação** | **1–4** | `/egm:egm-brainstorm` e `/egm:egm-draft` | Clarificar o problema, validar a hipótese com 7 lentes, decidir trade-offs arquiteturais e redigir o design doc seção por seção. |
| **Revisão Independente** | **5–9** | `/egm:egm-review` | Auditar o documento pronto com subagentes Goldfish em contexto isolado (Zoom Out, Compreensão, Crítica, Zoom Out Intermediário e Prontidão para Implementação). |

Além disso, o `/egm:egm-review` divide o documento na fronteira `## Detailed Implementation Plan` em duas faixas:
- **`FeatureRange`**: do início do arquivo até a linha imediatamente anterior a `## Detailed Implementation Plan` (motivação, objetivos, *Critical User Journeys*, arquitetura e alternativas).
- **`DetailedRange`**: de `## Detailed Implementation Plan` até o fim do documento (plano passo a passo executável).

### Skills Locais de Projeto

Além das **8 skills** instaladas globalmente pelo plugin EGM, você pode criar skills locais ao repositório em `.agents/skills/` para carregar convenções arquiteturais rapidamente no início de uma sessão do Elephant. Neste laboratório, [.agents/skills/orders-elephant/SKILL.md](../.agents/skills/orders-elephant/SKILL.md) injeta a stack Java 25 / Spring Boot 4.2.0, os caminhos de código e as invariantes de domínio de `Order` sem que você precise explicá-las em todo novo chat.

---

## 2. Como o EGM funciona no `agy` CLI

Siga os passos de instalação e verificação de versão (`0.2.0` / `8 skills`) no [README](../README.md#2-instale-e-verifique-o-plugin-egm-v020).

O `agy` baixa o pacote completo para `~/.gemini/config/plugins/egm/` (`%USERPROFILE%\.gemini\config\plugins\egm\` no Windows) contendo:

- **8 skills** (`skills/egm-*/SKILL.md`)
- **10 agents/personas** (`agents/*.md`)
- **5 padrões de documento** (`resources/document_standards/*.md`)

### A. Sempre use o prefixo `/egm:` no `agy`

Na documentação genérica da `egm.dev`, os comandos aparecem como `/egm-brainstorm` ou `/egm-review`. No **Antigravity CLI (`agy`)**, os comandos de plugin usam o namespace `/egm:` — por exemplo `/egm:egm-brainstorm` ou `/egm:egm-review` (veja o catálogo completo das 8 skills no [Guia 02 — Referência de Skills](02-guia-skills-e-prompts.md)).

*(Segundo o `README.md` oficial do EGM, o `agy` CLI 1.4.10 completa o nome sem prefixo para o comando prefixado, mas o 1.4.8 não completa; manter sempre `/egm:` garante compatibilidade e evita ambiguidades.)*

### B. Particularidades do `agy` CLI com Subagentes

A documentação de ambientes suportados (`docs/harnesses.md` no repositório oficial do EGM — onde *harnesses* são os clientes/CLIs que executam o plugin) registra pontos importantes para o `agy`:

1. **Goldfish exige `invoke_subagent`:** O `agy` CLI suporta subagentes com contexto limpo via `invoke_subagent`. Já a Antigravity IDE autônoma (*standalone*, distinta da extensão para VS Code e do `agy` CLI) não expõe `invoke_subagent`, por isso não é suportada pelo EGM.
2. **Despacho paralelo direto em vez de aninhamento:** No `agy` CLI, os subagentes empacotados em `agents/*.md` rodam por padrão com ferramentas somente leitura e sem `invoke_subagent` nem `write_file`. Por isso, os dois *orchestrators* do plugin — `egm-synthesizer` (consolidador de revisões) e `egm-bootstrap-orchestrator` (coordenador de documentação em árvore) — não conseguem iniciar subagentes filhos nem gravar relatórios diretamente (veja detalhes no [Guia 03 — Referência de Agents](03-guia-agents-goldfish.md#9-egm-synthesizer-orchestrator)). As skills do EGM tratam isso fazendo com que o **agente raiz (Elephant)** inicie os Goldfishes diretamente em paralelo e escreva os arquivos de saída.
3. **Links internos e externos no `GoldfishContext`:** Durante `/egm:egm-review`, links relativos a arquivos **existentes dentro do diretório de trabalho** entram automaticamente no `GoldfishContext` (exceto no Estágio 6, que avalia o documento isoladamente). Links fora do diretório de trabalho ou URLs externas pedem sua confirmação no chat; URLs aprovadas têm o conteúdo salvo como arquivo local antes de serem repassadas aos revisores.

---

## 3. Artefatos gerados pelo fluxo EGM

O EGM adota a política **Artifact-First**: em vez de imprimir especificações e relatórios extensos diretamente no chat, ele grava arquivos Markdown no disco e informa os caminhos.

| Artefato | Quem cria / atualiza | Onde é salvo | Para que serve |
| :--- | :--- | :--- | :--- |
| `concepts_brief.md` | `/egm:egm-brainstorm` | Raiz do workspace *(temporário no `.gitignore`)* | Resumo RFC com hipótese, restrições e desafios levantados pelos Goldfishes. |
| `design_draft.md` | `/egm:egm-draft` | Raiz do workspace *(temporário no `.gitignore`)* | Rascunho do design doc construído seção por seção com sua aprovação em cada etapa. |
| `docs/designs/<feature>.md` | Você / `/egm:egm-draft` | `docs/designs/` *(versionado no Git)* | Especificação oficial do repositório (contendo `## Detailed Implementation Plan`). |
| `zoom_out_report.md`, `comprehension_report.md`, `critic_report.md`, `intermediate_zoom_out_report.md`, `implementation_readiness_report.md` | `/egm:egm-review` | Raiz do workspace *(temporários no `.gitignore`)* | Relatórios individuais de cada estágio (Estágios 5 a 9). |
| `consolidated_review_report.md` | `/egm:egm-review` (modo `uninterrupted`) | Raiz do workspace *(temporário no `.gitignore`)* | Relatório único consolidado dos 5 estágios com matriz de rastreabilidade. |
| `goldfish_review_report.md` | `/egm:egm-resolve` / `/egm:egm-review-loop` | Raiz do workspace *(temporário no `.gitignore`)* | Achados classificados (`PROPOSE FIX`, `CONTEST`, `ESCALATE`, `DECLINE`) e edições propostas. |
| `egm_lite_checklist.md` e `egm_lite_alternatives.md` | `/egm:egm-lite` | Raiz do workspace *(temporários no `.gitignore`)* | Checklist leve de execução e alternativas para iterações rápidas. |
| `YYYY-MM-DD_DRIFT_REPORT.md` | `/egm:egm-drift-report` | Raiz do workspace *(temporário no `.gitignore`)* | Lista objetiva de divergências entre `docs/designs/` e o código Java atual. |
| `README.md` (ou `EGM.md`) por pacote | `/egm:egm-bootstrap` | Dentro de cada diretório percorrido | Contratos locais (*Peanuts*) e índices de arquitetura (*Hay*) com `Interface`, `Invariants` e `Side Effects`. |

> [!NOTE]
> Se você aprovar **URLs externas** no `GoldfishContext` durante `/egm:egm-review` ou `/egm:egm-review-loop`, a skill salva a página bruta em um novo arquivo no diretório de trabalho (ou diretório de artefatos do harness) com nome livre, fora do `.gitignore` padrão deste lab. Lembre-se de removê-los (ou rodar `git clean -fd` ao resetar o laboratório) antes de commitar.

---

## 4. Quanto tempo e quantos tokens custa um `/egm:egm-review`?

Com base nas regras dos estágios em `skills/egm-review/SKILL.md` e nos números registrados em `docs/faq.md` (`main`):

- **Modo consolidado (`uninterrupted`, 1 passagem por estágio):**
  - Design com plano de implementação (Estágios 5–9): **no mínimo 10 subagentes Goldfish** (`2 + 1 + 3 + 1 + 3`).
  - Design só de especificação (Estágios 5–8): **no mínimo 7 subagentes Goldfish** (`2 + 1 + 3 + 1`).
- **Modo interativo (`interactive`):** pode disparar bem mais subagentes, porque os Estágios 7 e 9 usam `egm-review-loop` (que encerra após **2 rodadas limpas seguidas** sem Blockers/Majors, ou para na **5ª rodada** perguntando se você deseja continuar ou encerrar).
- **Benchmark medido no Antigravity CLI (`docs/faq.md`):** uma execução completa em `agy` CLI 1.4.5 (`brainstorm` + `draft` + `review` em modo `uninterrupted`) levou **1.398,7 s (~23 min)** no total — sendo **17 min 56 s (~18 min)** nos 5 estágios de review — e reportou **309.915 tokens (~310 mil)**. Essa medição histórica rodou **9 revisores** porque foi feita antes da adição de `egm-inventive-catalyst` ao Estágio 5 (que elevou o mínimo atual para 10 revisores); tempo e tokens variam conforme o modelo e o tamanho do `GoldfishContext`.

> **Dica prática:** Para economizar tempo e tokens em revisões iniciais, rode primeiro o preset `Feature spec only` (Estágios 5–8) antes de escrever o plano detalhado, ou peça apenas um estágio específico em linguagem natural:
> ```text
> /egm:egm-review Faça apenas o estágio 5 (Zoom Out inicial) no design docs/designs/orders-api.md para avaliar se a abordagem não está complexa demais.
> ```

---

[← Índice (README)](../README.md) · **Próximo (Trilha Principal):** [04 — Laboratório Prático End-to-End →](04-laboratorio-java-gradle.md) · **Referências:** [02 Skills](02-guia-skills-e-prompts.md) · [03 Agents](03-guia-agents-goldfish.md)
