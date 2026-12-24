# 12 · Revisão geral do planejamento da Livraria Tunoda V2

[Índice](README.md) · [Roadmap](10-ROADMAP.md) · [Controle de progresso](11-CONTROLE-DE-PROGRESSO.md) · Etapa 00.12 · 24/12/2026

**Planejamento concluído com ressalvas.** As 13 entregas continuam planejadas. A primeira ação prevista é a triagem privada de SEG-01 em E01. A abertura do painel com dados de compras depende da proteção dos pedidos existentes e da comprovação de titularidade. Nenhuma entrega foi implementada, testada ou liberada nesta revisão.

## Resultado da conferência

| Conjunto | Resultado documental |
| --- | --- |
| [Escopo](02-ESCOPO-V2.md) e [requisitos funcionais](03-REQUISITOS-FUNCIONAIS.md) | 32 decisões aprovadas. 31 aparecem na origem dos requisitos. DEC-003 orienta a evolução incremental e aparece em RNF-MAN-001 e no planejamento técnico. Os 33 requisitos têm dois critérios de aceite cada. |
| [Regras](04-REGRAS-DE-NEGOCIO.md) e [qualidade](05-REQUISITOS-NAO-FUNCIONAIS.md) | Das 48 regras, 17 estão aprovadas, 16 são propostas e 15 descrevem a V1. Dos 41 requisitos não funcionais, 29 são verificáveis e 12 dependem de parâmetros. Cada requisito funcional tem referência nas regras e nos critérios de qualidade. |
| [Catálogo](06-DEBITOS-TECNICOS.md) e [melhorias](07-PLANO-DE-MELHORIAS.md) | Cada um dos 74 registros está associado a uma das 16 frentes. São 26 problemas confirmados por inspeção, 32 riscos, 8 informações pendentes, 6 oportunidades e 2 decisões arquiteturais. A prioridade crítica é SEG-01. |
| [Propostas técnicas](08-DECISOES-ARQUITETURAIS.md) e [roadmap](10-ROADMAP.md) | As 15 propostas e as 16 frentes aparecem nas entregas. As dependências de integração não têm ciclos. O diagrama e o texto levam aos mesmos pré-requisitos, inclusive indiretos. Nenhuma proposta foi aprovada por esta revisão. |
| [Testes](09-PLANO-DE-TESTES.md) e [controle](11-CONTROLE-DE-PROGRESSO.md#verificações) | 6 comparações com a V1, 66 critérios funcionais, 35 cenários técnicos e 4 jornadas integradas aguardam execução. Os vínculos das entregas com requisitos funcionais, cenários técnicos e propostas coincidem nos dois registros de planejamento e controle. |

Os 41 requisitos de qualidade têm referência no plano de testes. Cada registro do catálogo e seu critério principal aparecem juntos na respectiva frente e em pelo menos um cenário técnico. O vínculo permite localizar a verificação. A suficiência do teste depende das variantes executadas e da evidência obtida.

## Ajustes desta revisão

| Ponto revisto | Evidência e consequência |
| --- | --- |
| Subtotal e consulta de frete | Corrigidos os destinos dos links nas [regras do carrinho](04-REGRAS-DE-NEGOCIO.md#L87) e na [consulta de cotação](04-REGRAS-DE-NEGOCIO.md#L107). [CartItem.getSubtotal](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/vo/CartItem.java#L77) multiplica preço por quantidade. [GetShippingQuoteUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetShippingQuoteUseCase.java#L33) exige o estado [CALCULATED](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuote.java#L123), distinto de [SELECTED](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuote.java#L87). [T19](09-PLANO-DE-TESTES.md#L212) agora distingue seleção, nova consulta e retomada. A política de validade continua em Q08. |
| Sessões | [LoginUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/LoginUseCase.java#L75) revoga as renovações anteriores. [T05](09-PLANO-DE-TESTES.md#L193) separa a caracterização da V1 do teste de duas sessões renováveis, condicionado à decisão sobre [V2-ADR-04](08-DECISOES-ARQUITETURAIS.md#L75). O bloqueio coletivo continua aprovado. |
| Metadados do livro | [SEG-11](06-DEBITOS-TECNICOS.md#L148) estava associado a um requisito sobre segredos operacionais. RNF-MAN-003 cobre a correspondência entre a resposta e a tela. [T14](09-PLANO-DE-TESTES.md#L207) explicita a verificação adicional do JSON-LD e da estrutura HTML. O risco permanece pendente de reprodução. |
| Associação entre registros e testes | Explicitados os vínculos de titularidade e consulta antiga em T09, saldo em T16, transportadora em T19, contrato em T20, aprovação tardia em T24, modelos empacotados em T27, carga em T31, equivalência em T32 e navegador em T35. A primeira jornada usa endereços do cliente recém-criado e frete simulado de R$ 12 para o destino final. Duas unidades de R$ 30 e uma de R$ 15 resultam em R$ 87 com frete. |
| Reutilização de decisões | O [controle](11-CONTROLE-DE-PROGRESSO.md#negócio-e-qualidade) passa a incluir as entregas que repetem verificações de Q01, Q04, P02, P03, P04 e P07. A coleta antecipada de dados em E07 e E08 não fixa metas. |

## O que continua em aberto

As [11 questões de negócio e os 9 parâmetros](11-CONTROLE-DE-PROGRESSO.md#negócio-e-qualidade) permanecem abertos. Resolver cada variante antes do aceite que depende dela, seguindo os [momentos de decisão](10-ROADMAP.md#decisões-a-resolver-no-momento-certo).

| Entregas | Limite entre escopo aprovado e decisão pendente |
| --- | --- |
| E03 e E04 | Manter login e painel antes da confirmação. Exigir e-mail confirmado para criar pedido. Definir links antigos, retorno sem sessão, validade, reenvio e visibilidade dos dados. Verificar no Mailpit confirmação, recuperação de senha e aviso de alteração de senha em HTML. |
| E05 e E09 | Cadastro simplificado, CPF único na compra, múltiplos endereços e opção de usar o cadastral na entrega. Definir correção de CPF e tratamento do principal. Exibir pedidos antigos vinculados. Atribuir automaticamente um pedido sem titular por coincidência de e-mail fica fora da regra aprovada. Q04 continua pendente. |
| E06 a E10 | Resolver autores, estoque zero, mudança de preço, moeda e cotação. Alinhar o compromisso de estoque entre E08 e E09. Repetir a mesma aprovação difere de aprovar duas compras da última unidade. Q09 e Q10 condicionam o tratamento da falta de saldo e da retomada financeira. |
| E11 e E12 | O upload em bucket no PGSTY SILO local está aprovado. Formatos, limites e transição das capas antigas ainda exigem validação. Para os PDFs, identificar a revisão dos modelos efetivamente empacotados. Para indicadores, definir estados e datas em Q11. |
| E13 | Repetir [as quatro jornadas](11-CONTROLE-DE-PROGRESSO.md#jornadas-integradas-de-e13), comparar medições com metas aprovadas e verificar recuperação antes de decidir sobre publicação. |

## Passagem para E01

**Aviso de transição.** A próxima etapa inicia o desenvolvimento. O primeiro recorte de [E01](10-ROADMAP.md#L60) é a triagem privada, antes de qualquer alteração operacional.

1. **SEG-01** — o índice do Git ainda inclui `backend/.env`. Identificar em privado os responsáveis, consumidores, ambientes, artefatos e referências de [CI e implantação](../../.github/workflows/deploy.yml). Registrar só a situação e uma referência restrita. A vigência e o alcance da exposição permanecem desconhecidos.
2. **SEG-08** — revisar [MelhorEnvioRestTemplateConfig](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/melhorenvio/config/MelhorEnvioRestTemplateConfig.java#L32) e [MelhorEnvioLoggingInterceptor](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/melhorenvio/config/MelhorEnvioLoggingInterceptor.java#L43). Planejar a validação de cabeçalhos e corpos em depuração, respostas e falhas com marcadores sintéticos em ambiente isolado.
3. **Impactos e evidência** — a revogação pode interromper integrações que ainda usam a configuração anterior. Coordenar troca, atualização dos consumidores e validação. Separar qualquer intervenção no histórico Git. [T01](09-PLANO-DE-TESTES.md#L184) exige evidência de contenção, de acesso válido dos consumidores e de ausência dos marcadores protegidos nos artefatos e logs. Retirar o arquivo do rastreamento por si só não comprova revogação.

O passo seguinte é [E02](10-ROADMAP.md#L71), para reproduzir o fluxo afetado em ambiente isolado, com PostgreSQL 17 e dados sintéticos. A análise do acesso público em [E03](10-ROADMAP.md#L82) tem prioridade desde o início. Para mudar esse fluxo, usar a referência correspondente de E02. A preparação completa das demais suítes pode prosseguir por entrega.

## Limites e referência da revisão

- O [diagnóstico](01-DIAGNOSTICO-V1.md) retrata `b23afd4`. As [diferenças em frete, CI, autenticação e testes](06-DEBITOS-TECNICOS.md#o-que-mudou-desde-o-diagnóstico) foram registradas para `46e1ae4`. Até `88f4282`, a diferença entre essas duas últimas revisões se limita ao índice da V2.
- Há alterações locais anteriores nos arquivos `pedido.jrxml`, `pedido.jasper`, `sub/itens_pedido.jrxml` e `sub/itens_pedido.jasper`. A correspondência entre os fontes e o PDF gerado continua pendente de T27.
- Foram conferidos identificadores, destinos de links locais, dependências e trechos de implementação ligados aos ajustes. O [índice de decisões da V1](../../backend/docs/decisions/README.md) cita os registros 003 e 004, ausentes nesse diretório. Esses links não comprovam decisões anteriores sobre JWT ou limites do domínio. As referências externas dos documentos anteriores não foram revalidadas nesta revisão.
- A inspeção identificou 19 arquivos Java de teste e 184 ocorrências de `@Test`. Nenhum build, suíte, serviço, migration, consulta ao banco ou operação sobre credenciais foi executado. A revisão não mede cobertura, desempenho ou prontidão para produção.
