# Livraria Tunoda · Documentação da V2

A V2 mantém a operação da livraria e acrescenta contas de clientes, acompanhamento de compras, e-mails de conta e upload de capas. A evolução inclui as correções de segurança, integridade e contratos identificadas na V1.

**Última etapa concluída em 24/12/2026** — 00.06, [Catálogo de débitos técnicos](06-DEBITOS-TECNICOS.md).

**Próxima etapa** — 00.07, organizar o plano de melhorias por dependência, prioridade e critérios de saída.

A etapa 00 organiza o planejamento. O progresso abaixo mede a documentação produzida. O código da V2, as migrations e a infraestrutura continuam pendentes.

## Índice de trabalho

| Etapa | Entrega | Pergunta que o documento responde | Situação |
| --- | --- | --- | --- |
| 00.01 | [Diagnóstico da V1](01-DIAGNOSTICO-V1.md) | Como a loja opera e quais fluxos compartilham dependências? | Concluída por inspeção estática |
| 00.02 | [Escopo da V2](02-ESCOPO-V2.md) | O que muda, o que permanece e o que fica de fora? | Concluída |
| 00.03 | [Requisitos funcionais](03-REQUISITOS-FUNCIONAIS.md) | O que cada ator poderá fazer e como verificar a entrega? | Concluída |
| 00.04 | [Regras de negócio](04-REGRAS-DE-NEGOCIO.md) | Quais condições, permissões e transições controlam cada ação? | Documentada, com decisões em aberto |
| 00.05 | [Requisitos não funcionais](05-REQUISITOS-NAO-FUNCIONAIS.md) | Quais critérios de segurança, desempenho e operação serão verificáveis? | Documentada, com metas em aberto |
| 00.06 | [Catálogo de débitos técnicos](06-DEBITOS-TECNICOS.md) | Quais problemas têm evidência, impacto, prioridade e risco de regressão? | Documentada por inspeção estática em `46e1ae4` |
| 00.07 | `07-PLANO-DE-MELHORIAS.md` | Como corrigir os problemas respeitando as dependências? | Próxima |
| 00.08 | `08-DECISOES-ARQUITETURAIS.md` | Quais alternativas foram avaliadas e por que cada decisão foi tomada? | Pendente |
| 00.09 | `09-PLANO-DE-TESTES.md` | Quais cenários preservam a V1 e comprovam as mudanças da V2? | Pendente |
| 00.10 | `10-ROADMAP.md` | Em que ordem entregar e validar as mudanças? | Pendente |
| 00.11 | `11-CONTROLE-DE-PROGRESSO.md` | O que foi entregue, como foi validado e o que falta? | Pendente |
| 00.12 | Revisão do conjunto | Há contradições, lacunas ou decisões sem rastreabilidade? | Pendente |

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
