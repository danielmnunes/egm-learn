# 03 — [Referência] Guia Completo dos 10 Agents (Goldfish Personas & Orchestrators)

> **Verificado contra:** EGM `v0.2.0` (`main @91dd99f`) · `agy` CLI `1.5.25` · Java `25` · Spring Boot `4.2.0` · Gradle `9.9.3`

> **[Guia de Referência]** Consulte este catálogo quando quiser combinar perspectivas no `/egm:egm-review-loop` ou pedir uma revisão focada com uma persona específica no chat. Se estiver seguindo a trilha prática, vá para [04 — Laboratório](04-laboratorio-java-gradle.md).

[← 02 — Skills](02-guia-skills-e-prompts.md) · [Índice (README)](../README.md) · [04 — Laboratório →](04-laboratorio-java-gradle.md)

---

O plugin EGM `v0.2.0` instala **10 agents** em `~/.gemini/config/plugins/egm/agents/*.md` (`%USERPROFILE%\.gemini\config\plugins\egm\agents\*.md` no Windows). No Antigravity CLI (`agy`), eles ficam disponíveis como subagentes com os nomes abaixo.

Normalmente você **não precisa acioná-los manualmente** — as skills `/egm:egm-brainstorm`, `/egm:egm-review`, `/egm:egm-review-loop` e `/egm:egm-bootstrap` os disparam automaticamente. Porém, conhecer o papel de cada um permite:
1. Escolher exatamente quais olhares críticos você quer combinar em um `/egm:egm-review-loop`.
2. Pedir no chat uma revisão pontual com olhos frescos usando uma dessas personas específicas sobre um documento ou ideia, sem precisar rodar o pipeline completo de 5 estágios.

---

## Mapa Geral dos 10 Agents

| Nome no `agy` | Arquivo no plugin | Categoria | Papel resumido | Onde entra no fluxo padrão |
| :--- | :--- | :--- | :--- | :--- |
| `egm-zoom-out` | `zoom_out.md` | Goldfish (read-only) | Arquiteto cético focado em simplicidade, YAGNI e reuso. | `egm-brainstorm` e `egm-review` Estágios 5 e 8 |
| `egm-inventive-catalyst` | `inventive_catalyst.md` | Goldfish (read-only) | Resolvedor inventivo (TRIZ) que elimina contradições sem concessões. | `egm-brainstorm` e `egm-review` Estágio 5 |
| `egm-comprehension` | `comprehension.md` | Goldfish (read-only) | Leitor ingênuo sem contexto externo; testa se o doc se explica sozinho. | `egm-brainstorm` e `egm-review` Estágio 6 (sem código) |
| `egm-design` | `design_critic.md` | Goldfish (read-only) | Crítico hostil de arquitetura, escala, custo e riscos operacionais. | `egm-brainstorm` e `egm-review` Estágio 7 |
| `egm-structural` | `structural.md` | Goldfish (read-only) | Validador de estrutura, hierarquia de títulos e aderência ao padrão/template. | `egm-brainstorm` e `egm-review` Estágio 7 |
| `egm-style` | `style.md` | Goldfish (read-only) | Editor técnico focado em clareza, precisão, concisão e remoção de fluff. | `egm-review` Estágios 7 e 9 |
| `egm-implementation-readiness` | `implementation_readiness.md` | Goldfish (read-only) | Tech Lead pragmático; aplica a regra *Zero-Decision* no plano. | `egm-brainstorm` e `egm-review` Estágio 9 |
| `egm-codebase-details` | `codebase_details.md` | Goldfish (read-only) | Auditor rigoroso de aderência ao código real. | `egm-brainstorm` e `egm-review` Estágio 9 |
| `egm-synthesizer` | `synthesizer.md` | Orchestrator | Consolida e deduplica achados de múltiplos Goldfishes em um relatório. | Hosts com aninhamento *(ver Seção 9)* |
| `egm-bootstrap-orchestrator` | `bootstrap_orchestrator.md` | Orchestrator | Percorre subárvore delegada e coordena scouts no `egm-bootstrap`. | Hosts com aninhamento *(ver Seção 10)* |

> **Nota sobre scouts e lentes internas:** Além dos 10 agents acima em `agents/*.md`, o `/egm:egm-bootstrap` usa o scout interno `goldfish-explorer` para ler pacotes folha em chunks, e o `/egm:egm-brainstorm` organiza os 7 Goldfishes participantes em 7 lentes temáticas (listadas no [Guia 02](02-guia-skills-e-prompts.md#1-egmegm-brainstorm--ideação-multi-lente-e-stress-test)).

---

## Os 5 Document Standards (`resources/document_standards/*.md`)

No `/egm:egm-review-loop`, você pode dizer em linguagem natural qual critério de qualidade deseja aplicar (por exemplo, *"avalie como especificação de feature"* ou *"use o padrão de reimplementação"*). Já no `/egm:egm-review`, o mapeamento é automático: `egm-zoom-out`, `egm-design`, `egm-structural`, `egm-implementation-readiness` e `egm-codebase-details` recebem os padrões abaixo, enquanto **`egm-comprehension` (Estágio 6) e `egm-style` (Estágios 7 e 9) rodam sem documento de padrão** e **`egm-inventive-catalyst` (Estágio 5) usa seu catálogo TRIZ interno**.

| Standard | Princípio central | Quando aplicar |
| :--- | :--- | :--- |
| `zoom-out-standard` | Resolve o problema raiz do jeito mais simples possível, aproveitando o que já existe sem otimização prematura. | `egm-review` Estágios 5 e 8 (`egm-zoom-out`). |
| `feature-spec-standard` | Um engenheiro novo entende a motivação, o design, os trade-offs, riscos e alternativas sem precisar ler a cabeça do autor. | `egm-review` Estágio 7 (`egm-design`, `egm-structural`). |
| `implementation-readiness-standard` | **Zero-Decision Rule:** um engenheiro novo executa o plano de primeira sem adivinhar assinaturas, tipos, pacotes ou estratégias de teste. | `egm-review` Estágio 9 (`egm-implementation-readiness`, `egm-codebase-details`). |
| `re-implementation-standard` | **Zero-Assumption Rule:** descreve o código existente com tanta fidelidade que seria possível reimplementá-lo do zero usando só o doc. | Auditoria de docs de código existente / contratos via `egm-review-loop`. |
| `heilmeier-standard` | Responde sem ambiguidade às perguntas do Catecismo de Heilmeier (objetivo, estado da arte, diferencial, riscos, custo, métricas, impacto e prazo). | Propostas de projeto / RFCs executivos via `egm-review-loop`. |

> **Escala de severidade do EGM:** os Goldfishes classificam achados em **Blocker** (impede implementação segura ou quebra requisito crítico), **Major** (lacuna significativa de design, precisão ou verificabilidade) e **Nit** (melhoria menor de redação/clareza).

---

## Detalhamento e Prompts Diretos por Agent

> **Como usar estes prompts:** envie-os como mensagens normais no chat do `agy` (não são slash commands `/egm:*`). Basta descrever o que você quer avaliar e citar a persona desejada — o próprio agente cuida de acioná-la em contexto isolado (somente leitura) com o critério de revisão apropriado.

### 1. `egm-zoom-out` (Skeptical Architect)
- **Foco:** Cortar complexidade acidental, evitar *over-engineering* (YAGNI) e detectar quando o plano está reinventando algo que a stack ou o projeto já oferece.
- **Prompt prático:**
  ```text
  Peça para o egm-zoom-out avaliar com olhos frescos o design em docs/designs/orders-api.md frente ao código atual do projeto. Quero saber se estamos complicando demais a solução ou introduzindo abstrações desnecessárias para o tamanho que temos hoje.
  ```

### 2. `egm-inventive-catalyst` (TRIZ / Contradiction Eliminator)
- **Foco:** Identificar a contradição técnica central que o design aceitou como inevitável e propor transformações inventivas (TRIZ) para resolver sem concessões ruins — tanto em ideias iniciais quanto em design docs já escritos.
- **Prompt prático:**
  ```text
  Peça para o egm-inventive-catalyst revisar docs/designs/orders-api.md comparando com o código atual de pedidos. Que conflito técnico esse design acabou aceitando como inevitável — por exemplo entre consistência no banco e evolução futura dos estados — e como poderíamos resolver sem complicar a arquitetura?
  ```
  *(Após concluir a Missão 3 do Laboratório, experimente também trocar o alvo para `docs/designs/webhook-delivery.md`, analisando o conflito entre garantir o commit no banco e disparar chamadas HTTP externas.)*

### 3. `egm-comprehension` (Naive Reader)
- **Foco:** Testa **auto-contenção** do documento. Lê apenas o design (sem código nem arquivos extras), parafraseia o que entendeu com as próprias palavras e aponta siglas, termos implícitos e saltos lógicos.
- **Prompt prático:**
  ```text
  Quero testar se o design em docs/designs/orders-api.md se explica sozinho: peça para o egm-comprehension ler apenas o documento, sem olhar o código do projeto, parafrasear como a API funciona e apontar tudo o que um dev novo no time não conseguiria entender só por essa leitura.
  ```

### 4. `egm-design` (Hostile Design Critic)
- **Foco:** Arquitetura, escalabilidade, concorrência, modos de falha, custo de banco/CPU e segurança. Procura exatamente onde a solução quebra sob carga, concorrência ou falha parcial em produção.
- **Prompt prático:**
  ```text
  Peça para o egm-design fazer uma crítica pesada de arquitetura em docs/designs/orders-api.md olhando o código e a configuração atuais do projeto. Quero descobrir onde essa API pode quebrar sob concorrência, transações demoradas, limites do banco em memória ou falhas parciais.
  ```

### 5. `egm-structural` (Structural Layout Validator)
- **Foco:** Ordem lógica das seções, links quebrados, simetria e aderência ao padrão de especificação. Também verifica se objetivos, *Critical User Journeys* (`CUJs`), plano técnico e plano de implementação estão bem conectados.
- **Prompt prático:**
  ```text
  Peça para o egm-structural revisar a estrutura de docs/designs/orders-api.md como uma especificação de feature. Quero saber se a ordem das seções faz sentido, se há links quebrados e se os objetivos, jornadas do usuário e plano técnico estão consistentes e sem lacunas.
  ```

### 6. `egm-style` (Technical Copy Editor)
- **Foco:** Clareza, precisão técnica, remoção de ambiguidades e eliminação de adjetivos ou expressões vazias (como *"robust"*, *"seamless"*, *"effortlessly"*, *"flawless execution"*, *"leverage the framework"* e equivalentes em Português).
- **Prompt prático:**
  ```text
  Peça para o egm-style revisar o texto de docs/designs/orders-api.md e da skill do projeto em .agents/skills/orders-elephant/SKILL.md. Aponte frases vagas, buzzwords sem mecanismo concreto e qualquer trecho que dê margem para dupla interpretação.
  ```

### 7. `egm-implementation-readiness` (Pragmatic Tech Lead)
- **Foco:** Aplica a **Zero-Decision Rule** no `## Detailed Implementation Plan`. Se o plano diz *"adicione validações no controller"* sem deixar claros o comportamento esperado, status HTTP e estratégia de testes, reprova como Blocker/Major.
- **Prompt prático:**
  ```text
  Peça para o egm-implementation-readiness avaliar o plano de implementação de docs/designs/orders-api.md considerando o setup atual do projeto. Um dev que acabou de entrar no time conseguiria executar esse plano de primeira sem precisar adivinhar detalhes de contrato, tratamento de erro ou testes?
  ```

### 8. `egm-codebase-details` (Pedantic Technical Quality Auditor)
- **Foco:** Cruza **cada símbolo, assinatura, caminho de arquivo, dependência e configuração** citado no documento contra o código real do repositório, e identifica componentes existentes que deveriam ser reutilizados.
- **Prompt prático:**
  ```text
  Peça para o egm-codebase-details cruzar docs/designs/orders-api.md com o código real e as configurações do repositório. Quero uma lista exata de tudo o que o documento descreve diferente do que existe implementado hoje — rotas, campos, estados, métodos ou dependências.
  ```

### 9. `egm-synthesizer` (Orchestrator)
- **Papel original:** orquestrador intermediário que inicia Goldfishes em paralelo, remove achados duplicados e grava relatórios consolidados em *harnesses* com suporte a aninhamento de subagentes com escrita.
- **Uso no `agy` CLI:** não acione manualmente no `agy` esperando gravação de arquivos — veja a explicação em [01 — Conceitos, Seção 2.B](01-conceitos-e-agy-cli.md#b-particularidades-do-agy-cli-com-subagentes).

### 10. `egm-bootstrap-orchestrator` (Orchestrator)
- **Papel original:** no `/egm:egm-bootstrap`, o agente raiz (*Root Orchestrator*) particiona a árvore no Step 3 e delega subárvores ao worker `egm-bootstrap-orchestrator`, que coordena os subagentes exploradores read-only (`goldfish-explorer`) e grava `README.md` / `EGM.md`.
- **Uso no `agy` CLI:** não acione manualmente no `agy` esperando gravação de arquivos — no `agy`, o próprio agente raiz executa os passos sequencialmente conforme explicado em [01 — Conceitos, Seção 2.B](01-conceitos-e-agy-cli.md#b-particularidades-do-agy-cli-com-subagentes).

---

[← 02 — Skills](02-guia-skills-e-prompts.md) · [Índice (README)](../README.md) · [04 — Laboratório →](04-laboratorio-java-gradle.md)
