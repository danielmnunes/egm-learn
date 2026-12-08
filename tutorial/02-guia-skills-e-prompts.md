# 02 — [Referência] Guia Completo das 8 Skills e Prompts (`agy` CLI)

> **Verificado contra:** EGM `v0.2.0` (`main @91dd99f`) · `agy` CLI `1.5.25` · Java `25` · Spring Boot `4.2.0` · Gradle `9.9.3`

> **[Guia de Referência]** Use este documento para consultar o comportamento de cada skill e exemplos de prompts sob demanda. Se estiver começando agora, siga a trilha principal: [01 — Conceitos](01-conceitos-e-agy-cli.md) → [04 — Laboratório](04-laboratorio-java-gradle.md).

[← 01 — Conceitos](01-conceitos-e-agy-cli.md) · [Índice (README)](../README.md) · [03 — Agents →](03-guia-agents-goldfish.md) · [04 — Laboratório →](04-laboratorio-java-gradle.md)

---

Este guia detalha o fluxo interno e exemplos em linguagem natural das **8 skills** instaladas pelo plugin EGM `v0.2.0` no `agy` CLI para o projeto `egm-orders-lab` (Java 25 + Spring Boot 4.2.0 + Gradle Kotlin DSL + JPA + H2 + JUnit 6).

---

## Visão Geral das 8 Skills

| Skill | Comando no `agy` | Quando usar | Quando NÃO usar |
| :--- | :--- | :--- | :--- |
| **Brainstorm** | `/egm:egm-brainstorm` | Ideia nova ou problema aberto com trade-offs reais. | Bugfix óbvio ou tarefa já decidida. |
| **Draft** | `/egm:egm-draft` | Transformar `concepts_brief.md` ou notas em design doc formal. | Mudanças triviais de 1 arquivo. |
| **Review** | `/egm:egm-review` | Auditar design doc em até 5 estágios (Estágios 5–9) com Goldfishes. | Antes de existir um documento Markdown. |
| **Resolve** | `/egm:egm-resolve` | Avaliar achados de um review (`PROPOSE FIX`, `CONTEST`, `ESCALATE`, `DECLINE`). | Quando não há relatório/lista de achados. |
| **Lite** | `/egm:egm-lite` | Iterações rápidas, refactors, bugs, filtros novos na API. | Features multi-componente complexas. |
| **Review Loop** | `/egm:egm-review-loop` | Revisão customizada escolhendo perspectivas e critérios de qualidade manualmente. | Quando o pipeline padrão de 5 estágios do `egm-review` já serve. |
| **Bootstrap** | `/egm:egm-bootstrap` | Gerar contratos `README.md` / `EGM.md` por pacote (*Peanuts & Hay*). | Em diretórios sem código ou que você não quer documentar. |
| **Drift Report** | `/egm:egm-drift-report` | Comparar `docs/designs/` ou contratos `EGM.md` com o código Java real. | Quando ainda não há código nem docs de design. |

> [!TIP]
> **Por que escrever em linguagem natural (e não como flags de CLI)?**
> No `agy`, você só precisa começar a mensagem com o slash command (`/egm:<skill>`) para ativar a skill. Tudo o que vem depois é interpretado diretamente pelo LLM — não existe parser rígido de flags (`Key=Value`), e você também não precisa listar nomes de classes Java ou entregar a solução arquitetural pronta no prompt.
>
> O valor real de conversar com um LLM aparece quando você descreve **o problema, o objetivo e as restrições reais** (como falaria com um colega sênior): o agente lê o repositório por conta própria, descobre os arquivos envolvidos, levanta dúvidas que poderiam passar batidas e propõe alternativas fundamentadas no código atual.

---

## 1. `/egm:egm-brainstorm` — Ideação Multi-Lente e Stress-Test

### Fluxo interno
1. **Perguntas abertas em vários turnos:** o Elephant faz perguntas diretas no chat (sem múltipla escolha precipitada) para mapear problema, SLAs, restrições e bordas.
2. **Gate de prontidão:** após alinhar a hipótese em 2–3 frases, ele pergunta se você quer enviar para os Goldfishes (`Review with Goldfishes`) ou continuar refinando no chat.
3. **Swarm Goldfish de Brainstorm (7 lentes):** avalia sua ideia sob as 7 lentes da skill:
   - *Contrarian / YAGNI*
   - *Cost, Quota & Token Economics*
   - *UX & Developer Ergonomics*
   - *Migration & Backward Compatibility*
   - *Observability & SRE Debuggability*
   - *Long-Term Tech Debt & Maintenance*
   - *Inventive Catalyst* (eliminação de contradições / TRIZ)
4. **Saída:** grava `concepts_brief.md` na raiz do workspace.

### Exemplos de Prompts

**Exemplo A — Notificações assíncronas para parceiros (webhooks):**
```text
/egm:egm-brainstorm Quando um pedido for confirmado ou cancelado, sistemas parceiros precisam ser avisados quase em tempo real por webhook. Hoje a gente só grava o pedido no banco e não dispara nada — não podemos perder avisos se a aplicação reiniciar no meio do caminho, mas também não queremos subir Kafka ou RabbitMQ agora. Como podemos desenhar isso de forma simples e confiável?
```

**Exemplo B — Evolução arquitetural com restrição real de simplicidade:**
```text
/egm:egm-brainstorm No futuro próximo vamos precisar suportar mais de um gateway de pagamento no fluxo de pedidos, mas por enquanto queremos manter a stack enxuta, sem adicionar mensageria externa nem infraestrutura nova. Que nível mínimo de abstração faz sentido desenhar agora sem cair em over-engineering?
```

> **O que esperar após enviar:** o Elephant lê o repositório e responde primeiro com perguntas abertas para fechar lacunas. Responda com números e restrições reais (ex.: *"Máximo de 50 eventos/seg, não podemos perder eventos se a aplicação reiniciar durante o commit no banco, timeout HTTP de 3s"*).

---

## 2. `/egm:egm-draft` — Construção do Design Doc Seção por Seção

### Fluxo interno
- Lê automaticamente `concepts_brief.md` (ou `discussion_summary.md`, ou o arquivo citado no seu pedido).
- Redige `design_draft.md` **seção por seção**, parando após cada seção para você aprovar ou pedir ajustes.
- Quando há mais de uma decisão arquitetural defensável (ex.: tabela de outbox com agendamento periódico vs. abordagem baseada em eventos internos), o Elephant apresenta até 3 opções com mecanismos e falhas, e **exige que você escolha** (ele não escolhe por você).
- Inclui ao final o cabeçalho `## Detailed Implementation Plan`. Quando o documento é enviado ao `/egm:egm-review`, essa linha define automaticamente duas faixas:
  - **`FeatureRange`**: todas as seções anteriores a `## Detailed Implementation Plan` (escopo de negócio, arquitetura e alternativas).
  - **`DetailedRange`**: de `## Detailed Implementation Plan` até o final do arquivo (plano passo a passo executável).

### Exemplos de Prompts

**Exemplo A — Partindo do `concepts_brief.md` gerado no brainstorm:**
```text
/egm:egm-draft
```

**Exemplo B — Partindo do `concepts_brief.md` com direcionamentos adicionais:**
```text
/egm:egm-draft Vamos transformar o concepts_brief.md em um design doc completo. Mantenha a solução dentro da stack atual do projeto, sem introduzir mensageria externa, e já detalhe uma estratégia prática de testes no plano de implementação.
```

**Exemplo C — Reestruturando um design existente:**
```text
/egm:egm-draft Quero atualizar docs/designs/orders-api.md para incluir paginação na listagem de pedidos e deixar o plano de implementação detalhado o suficiente para execução direta.
```

---

## 3. `/egm:egm-review` — Revisão Goldfish em 5 Estágios

### Fluxo interno
Os **Estágios 1–4** do modelo EGM ocorrem na ideação e redação (`brainstorm` e `draft`); o `/egm:egm-review` executa os **5 estágios de auditoria** (numerados de **5 a 9**):

1. **Estágio 5 — Initial Zoom Out Review:** `egm-zoom-out` + `egm-inventive-catalyst` (arquitetura macro, YAGNI, eliminação de contradições) → `zoom_out_report.md`
2. **Estágio 6 — Comprehension Test:** `egm-comprehension` lê **somente** o documento (sem código nem arquivos extras!) e parafraseia o que entendeu → `comprehension_report.md`
3. **Estágio 7 — Critic Review:** `egm-design` + `egm-structural` + `egm-style` sobre `FeatureRange` → `critic_report.md`
4. **Estágio 8 — Intermediate Zoom Out:** `egm-zoom-out` audita se as edições dos Estágios 6 e 7 adicionaram complexidade desnecessária → `intermediate_zoom_out_report.md`
5. **Estágio 9 — Implementation Readiness Test:** `egm-implementation-readiness` + `egm-codebase-details` + `egm-style` sobre `DetailedRange` (`## Detailed Implementation Plan`) → `implementation_readiness_report.md`

### Os 4 presets do menu interativo no chat
- `"Interactive review with all review rubrics (step-by-step, check in after each review)"`: pausa após cada estágio e roda `egm-review-loop` + `egm-resolve` nos Estágios 7 e 9.
- `"Consolidated report with all review rubrics (runs full flow without stopping)"`: roda Estágios 5–9 sem pausas (gerando os 5 relatórios individuais + `consolidated_review_report.md`).
- `"Feature spec only (evaluate design without considering implementation)"`: roda só Estágios 5–8 (ideal antes de escrever o plano detalhado).
- `"Implementation plan only (evaluate design for implementation readiness)"`: pula direto para o Estágio 9.

### O que você pode dizer no pedido
- **Documento alvo:** cite o caminho do design (ex.: `docs/designs/orders-api.md`). Se não informar, o agente pergunta no chat.
- **Modo ou estágio:** se não especificar, abre o menu com os 4 presets acima; se preferir ir direto, basta pedir no texto (ex.: *"gere o relatório consolidado sem pausas"* ou *"rode só o estágio 9"*).
- **Referências adicionais:** links internos já presentes no documento entram automaticamente no contexto dos revisores (exceto no Estágio 6). Se quiser que eles olhem algo fora desses links, basta mencionar naturalmente no pedido.

### Exemplos de Prompts

**Exemplo A — Revisão completa deixando o menu guiar o modo:**
```text
/egm:egm-review Quero revisar o design em docs/designs/orders-api.md.
```

**Exemplo B — Relatório consolidado sem pausas, comparando com o código atual:**
```text
/egm:egm-review Rode a revisão completa em modo consolidado (sem pausas) em docs/designs/orders-api.md e peça aos revisores para conferir o texto contra o código atual da API de pedidos e a configuração do build.
```

**Exemplo C — Validar apenas se o plano está pronto para implementar (Estágio 9):**
```text
/egm:egm-review Rode apenas o estágio 9 em docs/designs/orders-api.md para verificar se o plano de implementação está claro e pronto para ser codificado sem ambiguidades, considerando o setup atual do projeto.
```

---

## 4. `/egm:egm-resolve` — Resolução de Achados com Memória de Elephant

### Fluxo interno
Você roda o `/egm:egm-resolve` **na mesma sessão que escreveu o design** (para manter a memória do Elephant). Ele lê os achados dos Goldfishes e classifica cada item em 4 categorias rigorosas:

- **`PROPOSE FIX`**: o Goldfish tem razão; o Elephant escreve a correção exata.
- **`CONTEST`**: o Goldfish errou ou ignorou algo explícito no código/doc; o Elephant **precisa citar arquivo e símbolo verificável**.
- **`ESCALATE`**: a decisão depende de convenção externa do time ou contexto ausente no repo; sobe para você decidir.
- **`DECLINE`**: apenas um *Nit* cosmético que não vale o custo de editar.

Ao final, grava `goldfish_review_report.md` e pergunta como proceder (`auto accept`, `continue`, `interactive breakdown`, comentar no arquivo ou instrução customizada).

### O que você pode dizer no pedido
Basta indicar qual design deseja atualizar e, se houver algum relatório específico ou convenção do time que o Elephant deva levar em conta, mencionar direto na frase.

### Exemplos de Prompts

**Exemplo A — Resolver os achados do último review:**
```text
/egm:egm-resolve Vamos avaliar os achados da última revisão sobre docs/designs/orders-api.md e decidir o que corrigir e o que contestar.
```

**Exemplo B — Resolver um relatório específico lembrando uma convenção do time:**
```text
/egm:egm-resolve Analise os apontamentos de critic_report.md sobre a parte de arquitetura de docs/designs/orders-api.md e monte a triagem. Lembre que no nosso projeto valores monetários ficam sempre em centavos inteiros.
```

---

## 5. `/egm:egm-lite` — Protocolo Rápido de 5 Passos (Bugs, Refactors e Ajustes)

### Fluxo interno
É uma **máquina de estados interativa em uma única sessão**, guiada por comandos curtos para mudanças que não exigem um design doc formal:

1. **Critique Pause (você envia `/egm:egm-lite <problema ou melhoria>`):** o Elephant lê o código real e questiona premissas/riscos antes de escrever qualquer linha. Se houver abordagens concorrentes, cria `egm_lite_alternatives.md`.
2. **`checklist`:** gera `egm_lite_checklist.md` com arquivos, alterações previstas e plano de testes.
3. **`goldfish` (ou `review`):** recomendado automaticamente quando a mudança envolve **>= 2 arquivos de produção**, **lógica assíncrona/concorrência**, **alteração de API pública** ou itens marcados com `[⚠️ UNVERIFIED]` / `[⏳ ACK]`. Um Goldfish audita o `egm_lite_checklist.md`. Se houver achados, o Elephant apresenta a triagem no chat para você decidir antes de seguir.
4. **`exec`:** aplica as alterações no código e executa os testes do projeto (`./gradlew test` ou `.\gradlew.bat test`), reportando o resultado.
5. **`goldfish` (ou `review`):** um Goldfish revisa o diff final no workspace. Se apontar problemas, você decide no chat entre corrigir ou aceitar antes de encerrar.

### Exemplos de Prompts

**Exemplo A — Paginação e filtro na listagem de pedidos:**
```text
/egm:egm-lite A listagem de pedidos está crescendo demais: quero paginar a resposta (trazendo os mais recentes primeiro, 20 por página) e permitir filtrar por status. Veja se mudar o formato da resposta quebra quem já consome a API hoje e garanta cobertura de testes.
```

**Exemplo B — Erro de concorrência ao confirmar o mesmo pedido:**
```text
/egm:egm-lite Quando duas requisições tentam confirmar o mesmo pedido ao mesmo tempo, hoje o erro de concorrência não volta de forma amigável para o cliente. Quero responder com HTTP 409 no padrão de erro da API e cobrir esse cenário nos testes.
```

**Sequência de comandos curtos nos turnos seguintes (gatilhos da máquina de estados do `egm-lite`):**
```text
checklist
```
*(revise `egm_lite_checklist.md`)*
```text
goldfish
```
*(trate eventuais achados do checklist antes de codar)*
```text
exec
```
*(aplica o código e valida com `./gradlew test` / `.\gradlew.bat test`)*
```text
goldfish
```

---

## 6. `/egm:egm-review-loop` — Loop Customizado de Revisão

### Fluxo interno
Permite montar **seu próprio painel de Goldfishes** e escolher qual critério de qualidade aplicar a qualquer arquivo Markdown (README, ADR, guia ou spec). Ele itera até conseguir **2 rodadas limpas seguidas** (sem Blockers ou Majors), parando na **5ª rodada** para perguntar se deseja continuar ou encerrar.

### O que você pode combinar no pedido
- **Documento e escopo:** o arquivo inteiro ou só uma seção específica (ex.: *"olhe apenas a seção de arquitetura"*).
- **Perspectivas de revisão:** descreva os olhares desejados ou cite as personas do [Guia 03](03-guia-agents-goldfish.md) — simplicidade/YAGNI (`egm-zoom-out`), alternativas inventivas (`egm-inventive-catalyst`), leitor sem contexto (`egm-comprehension`), crítica de arquitetura (`egm-design`), organização estrutural (`egm-structural`), clareza e estilo (`egm-style`), prontidão para implementar (`egm-implementation-readiness`) ou fidelidade ao código (`egm-codebase-details`).
- **Critério de qualidade:** peça o padrão que faz sentido para o documento (especificação de feature, prontidão para implementação, fidelidade para reimplementação, simplificação/zoom out ou Catecismo de Heilmeier — veja os 5 padrões no [Guia 03](03-guia-agents-goldfish.md#os-5-document-standards-resourcesdocument_standardsmd)).
- **Referências extras:** mencione se quiser que os revisores comparem o texto com o código atual, o build ou outro documento.

### Exemplos de Prompts

**Exemplo A — Auditar `docs/designs/orders-api.md` contra o código real:**
```text
/egm:egm-review-loop Revise docs/designs/orders-api.md por completo sob três olhares: fidelidade ao código atual do projeto (usando o padrão de reimplementação), crítica de arquitetura (como especificação de feature) e clareza de texto. Compare com o código da API e o setup do build para apontar divergências ou ambiguidades.
```

**Exemplo B — Revisar o `README.md` pensando em quem acabou de chegar no projeto:**
```text
/egm:egm-review-loop Revise o README.md inteiro pensando em um dev novo chegando no repositório: avalie compreensão, organização estrutural e clareza de texto, conferindo se o que está descrito bate com a configuração atual do projeto.
```

---

## 7. `/egm:egm-bootstrap` — Documentação Automática *Peanuts & Hay*

### Fluxo interno
Varre uma árvore de código de baixo para cima (*post-order traversal*):
- **Peanuts (pacotes folha com código `.java`):** lê os arquivos em chunks usando o scout interno read-only `goldfish-explorer` (definido dentro da própria skill, distinto dos 10 agents em `agents/*.md`) e gera contratos com `Interface`, `Invariants` e `Side Effects` citando `[arquivo:símbolo]`.
- **Hay (diretórios pai):** resume os pacotes filhos em mapas de arquitetura navegáveis.

### O que você pode especificar no pedido
- **Onde documentar:** o repositório inteiro ou apenas a pasta da aplicação Java.
- **Nome dos arquivos gerados:** por padrão gera `README.md` em cada pasta; peça para salvar como `EGM.md` se quiser manter intactos os `README.md` escritos à mão.

### Exemplos de Prompts

**Exemplo A — Documentar apenas os pacotes Java da aplicação sem criar `README.md` nos pacotes (alinhado à Missão 2):**
```text
/egm:egm-bootstrap Documente os pacotes Java da aplicação em src/main/java/dev/egm/orders salvando os contratos como EGM.md em cada pasta para não misturar com READMEs escritos à mão.
```
*(Se não mencionar `EGM.md`, a skill gera `README.md` dentro de cada pacote Java em `dev/egm/orders/`, sem tocar no `README.md` da raiz do repositório.)*

**Exemplo B — Documentar o repositório inteiro preservando todos os `README.md` existentes:**
```text
/egm:egm-bootstrap Mapeie toda a estrutura de código do repositório gerando arquivos EGM.md em cada pasta para preservar os README.md atuais.
```

---

## 8. `/egm:egm-drift-report` — Detecção de Drift entre Spec e Código

### Fluxo interno
Lê todos os documentos Markdown de um diretório alvo (listagem direta dos arquivos da pasta), localiza os arquivos e símbolos Java citados no código real e grava `YYYY-MM-DD_DRIFT_REPORT.md` listando **apenas as divergências**:
- Funcionalidades planejadas no doc e ausentes no código
- Modelos/entidades faltando campos ou valores de `enum`
- Atalhos/hardcodes no código em desacordo com o plano
- Divergências arquiteturais (rotas, tipos, padrões)

### Exemplos de Prompts

**Exemplo A — Detectar drift nos designs do laboratório (funciona imediatamente neste repo):**
```text
/egm:egm-drift-report Confira se os documentos em docs/designs/ ainda refletem o código atual do projeto e liste tudo o que divergiu.
```

**Exemplo B — Verificar contratos `EGM.md` de um pacote específico após refatorações:**
```text
/egm:egm-drift-report Acabei de refatorar a camada de domínio — verifique se os contratos em src/main/java/dev/egm/orders/domain/ ainda batem com o código Java.
```
*(Dica: após rodar `/egm:egm-bootstrap`, a própria skill oferece rodar `/egm:egm-drift-report` automaticamente sobre todos os contratos `EGM.md` recém-gerados nos subpacotes.)*

---

[← 01 — Conceitos](01-conceitos-e-agy-cli.md) · [Índice (README)](../README.md) · [03 — Agents →](03-guia-agents-goldfish.md) · [04 — Laboratório →](04-laboratorio-java-gradle.md)
