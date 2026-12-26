# Livraria Tunoda · Documentação da V2

A V2 mantém a operação da livraria e acrescenta contas de clientes, acompanhamento de compras, e-mails de conta e upload de capas. A evolução inclui as correções de segurança, integridade e contratos identificadas na V1.

**Última etapa concluída em 24/12/2026** — 00.12, [revisão geral](12-REVISAO-GERAL.md). O planejamento está concluído com decisões pendentes por entrega.

**Etapa em andamento** — [E01 · Contenção de dados sensíveis](10-ROADMAP.md#L60), iniciada em 24/12/2026. `backend/.env` foi retirado do rastreamento do Git, o `SEG-08` foi corrigido e T01 avançou com testes de marcadores sintéticos em logs, respostas de erro e health, além de revisão de métricas e rastros (`./mvnw verify` com 241 testes aprovados). A rotação das credenciais de desenvolvimento, a revisão do histórico, a decisão sobre a credencial administrativa padrão e a validação ponta a ponta de T01 seguem pendentes.

A etapa 00 organiza o planejamento. O progresso abaixo mede a documentação produzida. O código da V2, as migrations e a infraestrutura continuam pendentes, exceto o recorte inicial de E01.

**Transição para o desenvolvimento** — consulte o [escopo inicial e os impactos de E01](12-REVISAO-GERAL.md#passagem-para-e01) e o [controle das 13 entregas](11-CONTROLE-DE-PROGRESSO.md#entregas). O aviso acompanha a conclusão de 00.12.

## Índice de trabalho

| Etapa | Entrega | Pergunta que o documento responde | Situação |
| --- | --- | --- | --- |
| 00.01 | [Diagnóstico da V1](01-DIAGNOSTICO-V1.md) | Como a loja opera e quais fluxos compartilham dependências? | Concluída por inspeção estática |
| 00.02 | [Escopo da V2](02-ESCOPO-V2.md) | O que muda, o que permanece e o que fica de fora? | Concluída |
| 00.03 | [Requisitos funcionais](03-REQUISITOS-FUNCIONAIS.md) | O que cada ator poderá fazer e como verificar a entrega? | Concluída |
| 00.04 | [Regras de negócio](04-REGRAS-DE-NEGOCIO.md) | Quais condições, permissões e transições controlam cada ação? | Documentada, com decisões em aberto |
| 00.05 | [Requisitos não funcionais](05-REQUISITOS-NAO-FUNCIONAIS.md) | Quais critérios de segurança, desempenho e operação serão verificáveis? | Documentada, com metas em aberto |
| 00.06 | [Catálogo de débitos técnicos](06-DEBITOS-TECNICOS.md) | Quais problemas têm evidência, impacto, prioridade e risco de regressão? | Documentada por inspeção estática em `46e1ae4` |
| 00.07 | [Plano de melhorias](07-PLANO-DE-MELHORIAS.md) | Como corrigir os problemas respeitando as dependências? | Documentada em 16 frentes propostas |
| 00.08 | [Decisões arquiteturais](08-DECISOES-ARQUITETURAIS.md) | Quais alternativas foram avaliadas e quais escolhas ainda precisam de validação? | 15 propostas documentadas |
| 00.09 | [Plano de testes](09-PLANO-DE-TESTES.md) | Quais cenários preservam a V1 e comprovam as mudanças da V2? | Documentada, sem execução |
| 00.10 | [Roadmap de entregas](10-ROADMAP.md) | Em que ordem entregar e validar as mudanças? | 13 entregas propostas |
| 00.11 | [Controle de progresso](11-CONTROLE-DE-PROGRESSO.md) | O que foi entregue, como foi validado e o que falta? | Controle inicial criado com 13 entregas planejadas |
| 00.12 | [Revisão geral](12-REVISAO-GERAL.md) | Há contradições, lacunas ou decisões sem rastreabilidade? | Concluída com ressalvas e sem execução da V2 |

## Como usar os registros

- Consulte o diagnóstico para entender a V1 no commit `b23afd4`. Confira o código vigente antes de alterar um fluxo.
- Diferencie comportamento observado, risco a validar, decisão aprovada e proposta. Um cenário de teste planejado só conta como executado quando houver resultado e contexto de execução.
- Para as decisões `DEC-001` a `DEC-032`, use a numeração do [registro consolidado no escopo](02-ESCOPO-V2.md). As primeiras listas provisórias usavam números diferentes.
- Preserve os identificadores dos achados originais, como `SEG-02` e `PAG-01`. Relacione a eles os requisitos, os testes e as entregas posteriores.
- Mantenha credenciais, tokens, dados pessoais e conteúdo de arquivos de ambiente fora dos documentos e das evidências de teste.

## Documentação da V1

- [Visão geral do repositório](../../README.md)
- [Índice do backend](../../backend/docs/INDEX.md) e [decisões anteriores](../../backend/docs/decisions/README.md)
- [Frontend](../../frontend/README.md), [chaves de consulta](../../frontend/docs/QUERY_KEYS.md) e [estado com Zustand](../../frontend/docs/ZUSTAND_STORES.md)

As referências da V1 registram decisões e intenções da época. O diagnóstico identifica divergências entre esses documentos e a implementação.
