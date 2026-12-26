# 11 · Controle de progresso da Livraria Tunoda V2

[Índice](README.md) · [Roadmap](10-ROADMAP.md) · [Plano de testes](09-PLANO-DE-TESTES.md) · Etapa 00.11 · Registro inicial em 24/12/2026

**Fase atual — desenvolvimento.** A [revisão geral](12-REVISAO-GERAL.md) encerrou a etapa 00. O recorte autorizado de E01 foi executado em desenvolvimento. As demais entregas seguem planejadas.

| Indicador | Posição atual |
| --- | --- |
| Entregas | E01 executada em desenvolvimento com validação parcial. Outras 12 entregas planejadas. Nenhuma publicação da V2. |
| Decisões | 32 decisões de escopo aprovadas. 11 questões de negócio e 9 parâmetros em aberto. 15 propostas arquiteturais em avaliação. |
| Verificação | T01 executado localmente com simulações. As demais verificações da V2 seguem planejadas. |
| Referência | Planejamento em `be161d6`. Verificação de 26/12/2026 sobre `39d5a85` com as alterações locais de E01. |

**Passagem ao desenvolvimento** — o aviso acompanha a entrega de 00.12. O [escopo inicial de E01](12-REVISAO-GERAL.md#passagem-para-e01) identifica componentes, impactos e verificações. E01 foi iniciada em 24/12/2026.

**Acesso rápido** · [Entregas](#entregas) · [Decisões](#decisões) · [Verificações](#verificações) · [Evidências](#evidências-e-ocorrências) · [Publicações](#publicações-e-recuperação) · [Histórico](#histórico)

## Entregas

O link de cada entrega abre seu escopo, frentes, testes e critério de saída no roadmap. A coluna de dependências descreve a integração prevista. Um traço indica ausência de dependência entre entregas ou de registro até o momento.

| Entrega | Depende de | Execução | Validação | Próxima verificação ou parte pendente | Evidência |
| --- | --- | --- | --- | --- | --- |
| [E01](10-ROADMAP.md#L60) · Contenção de dados sensíveis | — | Executada | Parcial | Preservar o acesso atual apenas em desenvolvimento. Manter a distribuição suspensa. Antes de publicar, resolver a conta inicial e confirmar consumidores e configuração do destino. | [T01 em desenvolvimento](#t01-em-desenvolvimento) |
| [E02](10-ROADMAP.md#L71) · Referência verificável da V1 | — | Planejada | Não iniciada | Reproduzir o fluxo afetado da V1. Retomar migrações e navegadores a cada mudança aplicável. | — |
| [E03](10-ROADMAP.md#L82) · Sessão e proteção dos caminhos existentes | E02 | Planejada | Não iniciada | Separar atendimento e consulta pública. Repetir a matriz com clientes em E04 e pedidos próprios em E09. | — |
| [E04](10-ROADMAP.md#L93) · Cadastro, acesso e mensagens no Mailpit | E03 | Planejada | Não iniciada | Verificar cadastro, bloqueio em duas sessões e três mensagens de conta. Integrar o retorno ao carrinho em E09. | — |
| [E05](10-ROADMAP.md#L104) · Perfil, endereços e atendimento | E04 | Planejada | Não iniciada | Conferir CPF e principal sob concorrência. Repetir o histórico e o resumo com compras de E09 e E10. | — |
| [E06](10-ROADMAP.md#L115) · Catálogo e manutenção de livros | E02 | Planejada | Não iniciada | Separar o contrato de leitura das regras de autores e saldo. A leitura pode avançar para E09 e E11. | — |
| [E07](10-ROADMAP.md#L126) · Cotação e seleção do frete | E02 | Planejada | Não iniciada | Distinguir opção provisória e serviço calculado. Revalidar ao escolher outro endereço em E09. | — |
| [E08](10-ROADMAP.md#L137) · Conciliação, aprovação e estoque | E02 | Planejada | Não iniciada | Separar evento repetido, última unidade e baixa parcial. Conferir o aviso recebido em E10. | — |
| [E09](10-ROADMAP.md#L148) · Carrinho, checkout e pedido do titular | E03, E05, E06, E07 | Planejada | Não iniciada | Validar conversão única, CPF, confirmação, entrega e histórico próprio. Retomada financeira em E10. | — |
| [E10](10-ROADMAP.md#L159) · Pagamento recuperável e acompanhamento | E08, E09 | Planejada | Não iniciada | Conciliar a compra de R$ 87, falha de resposta, retomada e os dois avisos de pedido no Mailpit. | — |
| [E11](10-ROADMAP.md#L170) · Capas no PGSTY SILO | E06 | Planejada | Não iniciada | Validar a troca de capa, falha de gravação e persistência. Para publicar, conferir também as permissões de E03. | — |
| [E12](10-ROADMAP.md#L181) · PDFs, atendimento e indicadores | E03 | Planejada | Não iniciada | Conferir a revisão dos fontes e binários Jasper. Repetir os PDFs após E09. Apurar os indicadores separadamente. | — |
| [E13](10-ROADMAP.md#L192) · Validação integrada e decisão de publicação | E01 a E12 | Planejada | Não iniciada | Repetir as quatro jornadas críticas, conferir a transição API e web e testar a recuperação antes de decidir sobre publicação. | — |

### Como atualizar o quadro

1. **Ao iniciar**, registrar data, responsável, revisão e recorte no [histórico](#histórico). Alterar somente a execução correspondente de *Planejada* para *Em andamento*. Uma dependência futura, por si só, não indica bloqueio atual.
2. **Ao implementar**, registrar a mudança e o que continua pendente. Usar *Implementada* quando o escopo da entrega estiver disponível para verificação. Em E01 e E13, usar *Executada* para a conclusão do trabalho operacional ou de avaliação.
3. **Ao verificar**, manter a validação como *Não iniciada*, *Parcial*, *Reprovada* ou *Validada*, conforme os resultados aplicáveis. Vincular as evidências da revisão testada. Marcar *Validada* somente depois de conferir os critérios de saída e justificar as variantes não aplicáveis.
4. **Ao encontrar impedimento**, identificar o recorte afetado, a condição de retomada e o que permanece executável. Marcar a execução como *Bloqueada* apenas se a entrega inteira precisar parar. Uma nova alteração que invalide um resultado exige revisitar os testes afetados e preservar a execução anterior.
5. **Ao publicar**, registrar o ambiente e o resultado separadamente. Uma validação local não confirma a implantação. Atualizar a posição do quadro e o histórico a cada mudança.

**Dependências parciais** — E02 fornece a referência do fluxo a alterar. E06 pode fornecer a leitura de livros antes de resolver Q05 e Q07. E09 pode demonstrar conversão isolada, mas a compra integrada depende da conciliação de E08 e de E10. E11 pode preparar armazenamento em paralelo. A publicação de capas requer a autorização administrativa de E03.

## Decisões

O [escopo aprovado](02-ESCOPO-V2.md#2-registro-das-decisões-aprovadas) preserva DEC-001 a DEC-032. Os links abaixo levam às questões e parâmetros originais. Registrar a resposta acordada, a data, quem decidiu e a referência da decisão. Indicar quais verificações precisam ser revistas. Se a decisão for parcial, manter a parte restante visível.

### Negócio e qualidade

A coluna de entregas inclui tanto a decisão quanto as verificações que reutilizam a resposta. O [roadmap](10-ROADMAP.md#decisões-a-resolver-no-momento-certo) indica quando cada decisão é necessária. Uma medição preliminar pode ocorrer antes da aprovação da meta.

| ID | Tema | Entregas afetadas | Situação | Resposta, data e referência |
| --- | --- | --- | --- | --- |
| [Q01](04-REGRAS-DE-NEGOCIO.md#L167) | Conflito e correção do CPF após a primeira compra | E05, E09 | Em aberto | — |
| [Q02](04-REGRAS-DE-NEGOCIO.md#L168) | Troca de e-mail, confirmação, reenvio e retorno em outro dispositivo | E03, E04, E09 | Em aberto | — |
| [Q03](04-REGRAS-DE-NEGOCIO.md#L169) | Endereço cadastral, principal, exclusão e destino avulso | E05, E09 | Em aberto | — |
| [Q04](04-REGRAS-DE-NEGOCIO.md#L170) | Links antigos, retorno sem sessão e pedidos sem titular | E03, E04, E05, E09, E10, E12 | Em aberto | — |
| [Q05](04-REGRAS-DE-NEGOCIO.md#L171) | Inativação de autores e reativação com coautores | E06 | Em aberto | — |
| [Q06](04-REGRAS-DE-NEGOCIO.md#L172) | Preço alterado, moeda e nova confirmação do total | E07, E09 | Em aberto | — |
| [Q07](04-REGRAS-DE-NEGOCIO.md#L173) | Ajuste absoluto para zero e faixas de estoque baixo | E06 | Em aberto | — |
| [Q08](04-REGRAS-DE-NEGOCIO.md#L174) | Dispensa de cotação, vencimento e ausência de oferta | E07, E09 | Em aberto | — |
| [Q09](04-REGRAS-DE-NEGOCIO.md#L175) | Compromisso de estoque e aprovação sem saldo | E08, E09, E10 | Em aberto | — |
| [Q10](04-REGRAS-DE-NEGOCIO.md#L176) | Interrupção, nova tentativa e aprovação tardia | E08, E09, E10 | Em aberto | — |
| [Q11](04-REGRAS-DE-NEGOCIO.md#L177) | Estados, períodos e datas por indicador | E12 | Em aberto | — |
| [P01](05-REQUISITOS-NAO-FUNCIONAIS.md#L135) | Prazo e consumo dos links, reenvio e tentativas | E03, E04 | Em aberto | — |
| [P02](05-REQUISITOS-NAO-FUNCIONAIS.md#L136) | Visibilidade por papel, retenção e descarte | E03, E04, E05, E09, E10, E12 | Em aberto | — |
| [P03](05-REQUISITOS-NAO-FUNCIONAIS.md#L137) | Prazos, limites e repetição de chamadas por integração | E07, E08, E09, E10, E13 | Em aberto | — |
| [P04](05-REQUISITOS-NAO-FUNCIONAIS.md#L138) | Janela e meta de disponibilidade por jornada | E08, E13 | Em aberto | — |
| [P05](05-REQUISITOS-NAO-FUNCIONAIS.md#L139) | Perda tolerável e tempo de restauração de banco e objetos | E11, E13 | Em aberto | — |
| [P06](05-REQUISITOS-NAO-FUNCIONAIS.md#L140) | Formatos, bytes, dimensões e pixels das capas | E11 | Em aberto | — |
| [P07](05-REQUISITOS-NAO-FUNCIONAIS.md#L141) | Carga, tempos, erros, recursos e consultas | E02, E06, E07, E08, E12, E13 | Em aberto | — |
| [P08](05-REQUISITOS-NAO-FUNCIONAIS.md#L142) | Alertas, limiares, tempo de detecção e responsável | E08, E10, E13 | Em aberto | — |
| [P09](05-REQUISITOS-NAO-FUNCIONAIS.md#L143) | Navegadores, versões e dispositivos para aceite | E02, E13 | Em aberto | — |

### Propostas arquiteturais

Cada proposta mantém o estado do [documento de arquitetura](08-DECISOES-ARQUITETURAIS.md). Ao aceitar, rejeitar ou substituir uma opção, registrar o motivo e a referência. A aprovação do uso do Mailpit e do PGSTY SILO não resolve automaticamente as versões, a integração e a operação dos serviços.

| Registro e assunto | Entregas que o referenciam | Situação | Decisão, data e referência |
| --- | --- | --- | --- |
| [V2-ADR-01](08-DECISOES-ARQUITETURAIS.md#L25) · Preservar o backend único e delimitar mudanças por fluxo | E02, E06, E13 | Proposta | — |
| [V2-ADR-02](08-DECISOES-ARQUITETURAIS.md#L35) · Separar identidade, perfil do cliente e histórico | E04, E05 | Proposta | — |
| [V2-ADR-03](08-DECISOES-ARQUITETURAIS.md#L59) · Proteger invariantes no PostgreSQL e migrar de forma aditiva | E02, E05, E09, E13 | Proposta | — |
| [V2-ADR-04](08-DECISOES-ARQUITETURAIS.md#L75) · Manter JWT com controle de sessão no servidor | E03, E04 | Proposta | — |
| [V2-ADR-05](08-DECISOES-ARQUITETURAIS.md#L89) · Definir uma fonte de identidade para a interface | E03, E04 | Proposta | — |
| [V2-ADR-06](08-DECISOES-ARQUITETURAIS.md#L101) · Autorizar os recursos pelo titular e separar o atendimento | E03, E05, E09, E10, E12 | Proposta | — |
| [V2-ADR-07](08-DECISOES-ARQUITETURAIS.md#L123) · Separar carrinho público, perfil e cópia histórica | E05, E09 | Proposta | — |
| [V2-ADR-08](08-DECISOES-ARQUITETURAIS.md#L135) · Fazer a cotação corresponder à compra revisada | E07, E09 | Proposta | — |
| [V2-ADR-09](08-DECISOES-ARQUITETURAIS.md#L147) · Garantir uma conversão por carrinho | E08, E09 | Proposta | — |
| [V2-ADR-10](08-DECISOES-ARQUITETURAIS.md#L159) · Manter a identidade de cada tentativa de pagamento | E08, E10 | Proposta | — |
| [V2-ADR-11](08-DECISOES-ARQUITETURAIS.md#L171) · Conciliar aprovação e estoque com efeitos controlados | E08, E10 | Proposta | — |
| [V2-ADR-12](08-DECISOES-ARQUITETURAIS.md#L213) · Usar SMTP local e separar a gravação do envio | E04, E08, E10 | Proposta | — |
| [V2-ADR-13](08-DECISOES-ARQUITETURAIS.md#L235) · Armazenar capas no PGSTY SILO e manter URLs antigas durante a transição | E11 | Proposta | — |
| [V2-ADR-14](08-DECISOES-ARQUITETURAIS.md#L258) · Manter contratos pequenos e previsíveis entre API e telas | E06, E10, E11, E12 | Proposta | — |
| [V2-ADR-15](08-DECISOES-ARQUITETURAIS.md#L276) · Separar configurações, evidência operacional e recuperação | E01, E02, E13 | Proposta | — |

## Verificações

**NE** significa não executado. Para cada execução, usar uma das situações do plano de testes — aprovado, reprovado, bloqueado, pendente de decisão ou não aplicável com justificativa. O traço na evidência indica que ainda não há registro. Cada linha aponta para o cenário e seu resultado esperado.

Quando houver várias entregas na mesma linha, identificar a entrega ao lado de cada resultado e manter as demais como NE até a respectiva execução. Para variantes independentes, abrir linhas adicionais e informar a variante. O resultado de uma execução anterior fica preservado na [ficha de evidências](#ficha-por-execução).

### Caracterização da V1

Registrar o comportamento observado antes de alterar o fluxo. Distinguir uma regra a preservar de uma falha reproduzida. A caracterização inicial cabe a E02 e pode ser completada por fluxo.

| Caso | Comparação | Situação | Revisão e evidência |
| --- | --- | --- | --- |
| [V1-01](09-PLANO-DE-TESTES.md#L31) | Carrinho, soma de itens e limpeza | NE | — |
| [V1-02](09-PLANO-DE-TESTES.md#L32) | Seleção de frete antes do cálculo | NE | — |
| [V1-03](09-PLANO-DE-TESTES.md#L33) | Persistência após exceção | NE | — |
| [V1-04](09-PLANO-DE-TESTES.md#L34) | Login, papel e renovação | NE | — |
| [V1-05](09-PLANO-DE-TESTES.md#L35) | Acesso aos pedidos e interrupção da compra | NE | — |
| [V1-06](09-PLANO-DE-TESTES.md#L36) | Repetição de pagamento e aprovação | NE | — |

### Critérios funcionais

Os 33 requisitos possuem dois critérios independentes. Registrar um resultado por critério e identificá-lo na evidência pelo requisito completo, como `RF-CLI-001/CA-01`.

| Requisito e cenário | Entregas | CA-01 | CA-02 | Evidência |
| --- | --- | --- | --- | --- |
| [RF-CAT-001](09-PLANO-DE-TESTES.md#L87) · Consultar o catálogo e o detalhe de um livro | E06 | NE | NE | — |
| [RF-CAR-001](09-PLANO-DE-TESTES.md#L88) · Montar e revisar o carrinho | E09 | NE | NE | — |
| [RF-CAR-002](09-PLANO-DE-TESTES.md#L89) · Retomar o carrinho após identificação | E09 | NE | NE | — |
| [RF-CLI-001](09-PLANO-DE-TESTES.md#L95) · Criar uma conta simplificada | E04 | NE | NE | — |
| [RF-CLI-002](09-PLANO-DE-TESTES.md#L96) · Entrar na área do cliente | E04 | NE | NE | — |
| [RF-CLI-003](09-PLANO-DE-TESTES.md#L97) · Confirmar o e-mail da conta | E04 | NE | NE | — |
| [RF-CLI-004](09-PLANO-DE-TESTES.md#L98) · Consultar e completar os dados pessoais | E05 | NE | NE | — |
| [RF-CLI-005](09-PLANO-DE-TESTES.md#L99) · Recuperar uma senha esquecida | E04 | NE | NE | — |
| [RF-CLI-006](09-PLANO-DE-TESTES.md#L100) · Alterar a senha pelo painel | E04 | NE | NE | — |
| [RF-CLI-007](09-PLANO-DE-TESTES.md#L101) · Sair da conta | E04 | NE | NE | — |
| [RF-END-001](09-PLANO-DE-TESTES.md#L107) · Cadastrar e consultar endereços | E05 | NE | NE | — |
| [RF-END-002](09-PLANO-DE-TESTES.md#L108) · Editar e excluir endereços próprios | E05 | NE | NE | — |
| [RF-END-003](09-PLANO-DE-TESTES.md#L109) · Escolher o endereço principal | E05 | NE | NE | — |
| [RF-CHK-001](09-PLANO-DE-TESTES.md#L110) · Escolher o destino da compra | E09 | NE | NE | — |
| [RF-CHK-002](09-PLANO-DE-TESTES.md#L111) · Cotar e selecionar o frete | E07, E09 | NE | NE | — |
| [RF-CHK-003](09-PLANO-DE-TESTES.md#L112) · Verificar se a compra pode ser finalizada | E09 | NE | NE | — |
| [RF-CHK-004](09-PLANO-DE-TESTES.md#L113) · Criar o pedido do cliente | E09 | NE | NE | — |
| [RF-PAG-001](09-PLANO-DE-TESTES.md#L119) · Iniciar e acompanhar o pagamento | E10 | NE | NE | — |
| [RF-PAG-002](09-PLANO-DE-TESTES.md#L120) · Processar notificações sem duplicar a baixa | E08, E10 | NE | NE | — |
| [RF-PAI-001](09-PLANO-DE-TESTES.md#L121) · Consultar a visão geral da conta | E05, E10 | NE | NE | — |
| [RF-PAI-002](09-PLANO-DE-TESTES.md#L122) · Consultar o histórico de compras | E09 | NE | NE | — |
| [RF-PAI-003](09-PLANO-DE-TESTES.md#L123) · Acompanhar um pedido e seu pagamento | E10 | NE | NE | — |
| [RF-ADM-001](09-PLANO-DE-TESTES.md#L129) · Localizar um cliente e consultar seu histórico | E05, E09 | NE | NE | — |
| [RF-ADM-002](09-PLANO-DE-TESTES.md#L130) · Bloquear uma conta e encerrar suas sessões | E04 | NE | NE | — |
| [RF-ADM-003](09-PLANO-DE-TESTES.md#L131) · Desbloquear uma conta | E04 | NE | NE | — |
| [RF-ADM-004](09-PLANO-DE-TESTES.md#L132) · Manter autores, livros e estoque | E06 | NE | NE | — |
| [RF-ADM-005](09-PLANO-DE-TESTES.md#L133) · Consultar pedidos e obter documentos | E12 | NE | NE | — |
| [RF-ADM-006](09-PLANO-DE-TESTES.md#L134) · Consultar indicadores da loja | E12 | NE | NE | — |
| [RF-IMG-001](09-PLANO-DE-TESTES.md#L140) · Selecionar e enviar a capa de um livro | E11 | NE | NE | — |
| [RF-IMG-002](09-PLANO-DE-TESTES.md#L141) · Substituir ou remover uma capa | E11 | NE | NE | — |
| [RF-IMG-003](09-PLANO-DE-TESTES.md#L142) · Exibir capas em todas as consultas | E11 | NE | NE | — |
| [RF-MSG-001](09-PLANO-DE-TESTES.md#L143) · Receber mensagens da conta em HTML | E04 | NE | NE | — |
| [RF-MSG-002](09-PLANO-DE-TESTES.md#L144) · Preservar os avisos relacionados à compra | E10 | NE | NE | — |

### Cenários técnicos

Os links abrem as linhas de teste com os RNFs e os achados associados. As entregas indicadas seguem a seleção principal do roadmap. Em E13, conferir também as [quatro jornadas integradas](09-PLANO-DE-TESTES.md#ordem-de-execução-e-evidência) e repetir os cenários impactados pela versão candidata.

| Cenário e foco | Entregas | Situação | Variante e evidência |
| --- | --- | --- | --- |
| [T01](09-PLANO-DE-TESTES.md#L184) · Configurações e registros sem dados protegidos | E01, E13 | Parcial | [E01 em 26/12/2026](#t01-em-desenvolvimento) · E13 NE |
| [T02](09-PLANO-DE-TESTES.md#L185) · Build reproduzível e verificações do frontend | E02, E13 | NE | — |
| [T03](09-PLANO-DE-TESTES.md#L186) · Base vazia e atualização da V1 em PostgreSQL 17 | E02, E13 | NE | — |
| [T04](09-PLANO-DE-TESTES.md#L192) · Revogação após falha e renovação simultânea ao bloqueio | E03, E04 | NE | — |
| [T05](09-PLANO-DE-TESTES.md#L193) · Sessões legadas, identidade, saída e troca de conta | E03, E04 | NE | — |
| [T06](09-PLANO-DE-TESTES.md#L194) · Cookies, CSRF, origens e destino do login | E03, E04 | NE | — |
| [T07](09-PLANO-DE-TESTES.md#L195) · Permissões do Actuator por ambiente | E03, E04 | NE | — |
| [T08](09-PLANO-DE-TESTES.md#L196) · Validade das ações e limites de tentativas | E04 | NE | — |
| [T09](09-PLANO-DE-TESTES.md#L197) · Titularidade, links antigos e dados visíveis | E03, E05, E09, E10, E12 | NE | — |
| [T10](09-PLANO-DE-TESTES.md#L198) · Referências ausentes e datas dos pedidos | E03, E09, E10 | NE | — |
| [T11](09-PLANO-DE-TESTES.md#L199) · Avisos depois da gravação e falha de SMTP | E04, E10 | NE | — |
| [T12](09-PLANO-DE-TESTES.md#L200) · CPF e endereço principal em concorrência | E05, E09 | NE | — |
| [T13](09-PLANO-DE-TESTES.md#L206) · Paginação, disponibilidade, filtros e ordenação | E06 | NE | — |
| [T14](09-PLANO-DE-TESTES.md#L207) · Contratos, erros de campo e metadados do livro | E06 | NE | — |
| [T15](09-PLANO-DE-TESTES.md#L208) · Autores, ajustes de estoque e limites | E06 | NE | — |
| [T16](09-PLANO-DE-TESTES.md#L209) · Carrinho local, servidor e retomada | E09 | NE | — |
| [T17](09-PLANO-DE-TESTES.md#L210) · Preço, moeda, frete e total cobrado | E09 | NE | — |
| [T18](09-PLANO-DE-TESTES.md#L211) · Estado da cotação, serviço e unidade de peso | E07, E09 | NE | — |
| [T19](09-PLANO-DE-TESTES.md#L212) · Mudança de destino, ausência de oferta e falha remota | E07, E09 | NE | — |
| [T20](09-PLANO-DE-TESTES.md#L218) · Conversão simultânea e alteração do carrinho | E09, E10 | NE | — |
| [T21](09-PLANO-DE-TESTES.md#L219) · Origem, referência, valor e moeda da aprovação | E08, E10 | NE | — |
| [T22](09-PLANO-DE-TESTES.md#L220) · Evento repetido, última unidade e ajuste simultâneo | E08, E10 | NE | — |
| [T23](09-PLANO-DE-TESTES.md#L221) · Falha antes e após o registro e durante a baixa | E08, E10 | NE | — |
| [T24](09-PLANO-DE-TESTES.md#L222) · Pagamento interrompido e eventos fora de ordem | E10 | NE | — |
| [T25](09-PLANO-DE-TESTES.md#L223) · Consultas periódicas, falhas e respostas tardias | E10 | NE | — |
| [T26](09-PLANO-DE-TESTES.md#L229) · Teclado, foco, leitor de tela e largura reduzida | E04, E05, E09, E10, E11 | NE | — |
| [T27](09-PLANO-DE-TESTES.md#L230) · PDF, etiqueta, complemento e sub-relatório | E12 | NE | — |
| [T28](09-PLANO-DE-TESTES.md#L231) · Indicadores, período, ranking e custo SQL | E12 | NE | — |
| [T29](09-PLANO-DE-TESTES.md#L232) · Arquivos, acesso e autorização de escrita | E11 | NE | — |
| [T30](09-PLANO-DE-TESTES.md#L233) · Substituição de capa, concorrência e cache | E11 | NE | — |
| [T31](09-PLANO-DE-TESTES.md#L239) · Latência e tentativas das integrações | E07, E08, E13 | NE | — |
| [T32](09-PLANO-DE-TESTES.md#L240) · Carga, consultas e equivalência dos resultados | E12, E13 | NE | — |
| [T33](09-PLANO-DE-TESTES.md#L241) · Disponibilidade, correlação e alertas | E08, E13 | NE | — |
| [T34](09-PLANO-DE-TESTES.md#L242) · Restauração do PostgreSQL e do SILO | E11, E13 | NE | — |
| [T35](09-PLANO-DE-TESTES.md#L243) · Navegadores e dispositivos suportados | E02, E13 | NE | — |

### Jornadas integradas de E13

| Jornada da etapa 00.09 | Situação | Ambiente, revisão e evidência |
| --- | --- | --- |
| 1 · Cadastro, carrinho, confirmação, compra de R$ 87 e histórico | NE | — |
| 2 · Isolamento entre clientes, bloqueio, atendimento e PDFs | NE | — |
| 3 · Retomada de pagamento e disputa pela última unidade | NE | — |
| 4 · Capa nova, troca malsucedida, remoção e acervo antigo | NE | — |

## Evidências e ocorrências

### Ficha por execução

Usar o [formato da etapa 00.09](09-PLANO-DE-TESTES.md#registro-de-resultado-para-0011). A ficha abaixo é um modelo em branco. Copiar por execução ou apontar para registro equivalente com os mesmos campos. Para repetir um teste, criar nova entrada e preservar a anterior.

| Campo | Preencher na execução |
| --- | --- |
| Identificação | Data, responsável, entrega E, frente M, revisão ou artefato, ambiente e versões relevantes |
| Critério | ID de caracterização, RF com CA, ou T com variante. Relacionar RNF, achado e decisão aplicáveis |
| Preparação | Dados sintéticos, ator, estado inicial, parâmetros aprovados, simulações e dependências |
| Procedimento | Ação ou sequência reproduzível, inclusive ordem das operações concorrentes e ponto de interrupção |
| Resultado esperado | Resposta, estado persistido, efeitos permitidos e efeitos que devem permanecer ausentes |
| Resultado observado | Resultado de cada etapa, antes e depois, contagem de efeitos, persistência após falha e divergências |
| Evidência | Referência a relatório, captura ou medição sem informações privadas. Identificar o que foi simulado |
| Conclusão | Situação, falha ou impedimento, impacto, responsável pela retomada, próximo passo e execução anterior relacionada |

Quando o resultado depender da gravação, reler os dados em outra transação. No pagamento, distinguir resposta HTTP, estado no provedor simulado, saldo no banco e aviso no Mailpit. Para material sensível, registrar somente categoria, situação e referência restrita. Não anexar valores, corpos completos de mensagens, cabeçalhos privados ou dados pessoais.

### Pendências e impedimentos

As decisões em aberto ficam nas tabelas anteriores. Acompanhar aqui ocorrências que exigem ação ou nova verificação. Usar o ID do [catálogo](06-DEBITOS-TECNICOS.md) quando aplicável. Os pontos iniciais abaixo são observações de planejamento, sem resultado de execução.

| Entrega e origem | Ponto de atenção | Situação | Condição de encerramento ou retomada | Evidência |
| --- | --- | --- | --- | --- |
| E01 · SEG-01 | O responsável confirmou a troca e a revogação das credenciais de desenvolvimento nos provedores. Decidiu preservar por ora o acesso administrativo e a V13. O histórico Git permanece inalterado. | Risco residual aceito para desenvolvimento | Antes da distribuição, substituir a credencial inicial, conferir sessões e bases novas, validar consumidores e decidir o tratamento do histórico. | [Procedimento administrativo](../../backend/docs/security/ADMIN_CREDENTIALS.md) e [T01](#t01-em-desenvolvimento) |
| E03 e E04 · V1-04 | A política do segundo login afeta o ensaio de bloqueio simultâneo. | Decisão pendente | Confirmar V2-ADR-04 e demonstrar o estado inicial das duas sessões antes do bloqueio. | [Caracterização](09-PLANO-DE-TESTES.md#L34) |
| E12 · INT-04 | Havia alterações locais nos fontes e binários Jasper do pedido e do sub-relatório durante a preparação do controle. | Referência a conferir | Identificar a revisão dos quatro arquivos usados na geração dos PDFs e executar T27 com o artefato correspondente. | [Nota no roadmap](10-ROADMAP.md#L5) |

## Publicações e recuperação

Nenhuma publicação da V2 foi registrada. Usar uma entrada por ambiente e tentativa, inclusive para retorno à versão anterior. Conferir o [procedimento de publicação](10-ROADMAP.md#publicação-e-recuperação) antes de decidir a liberação.

| Data, responsável e destino | Entregas e versões de origem e destino | Evidências e riscos residuais | Decisão de liberação | Resultado e recuperação |
| --- | --- | --- | --- | --- |
| — | — | — | — | — |

Registrar as versões da API e da web, a situação do esquema e do armazenamento, a compatibilidade durante a transição e as verificações posteriores. Se houver reversão, conferir o banco, conciliar tentativas financeiras e verificar vínculos de capas antes de retomar.

## Histórico

| Data | Etapa ou entrega | Mudança registrada | Evidência e próximo passo |
| --- | --- | --- | --- |
| 24/12/2026 | 00.11 | Controle inicial criado com as 13 entregas planejadas e sem testes executados nesta etapa. | [Roadmap](10-ROADMAP.md) e [plano de testes](09-PLANO-DE-TESTES.md). Prosseguir para a revisão 00.12. |
| 24/12/2026 | 00.12 | Revisão documental concluída. Aviso de transição para o desenvolvimento na entrega da revisão. Todas as entregas seguem planejadas. | [Resultado, ressalvas e escopo inicial](12-REVISAO-GERAL.md). Nenhuma ação operacional executada. |
| 24/12/2026 | E01 | Início da contenção: `backend/.env` retirado do rastreamento do Git e mantido apenas local, ignorado por `backend/.gitignore`. Credenciais confirmadas como de desenvolvimento, sem ambiente em produção. Rotação, revisão do histórico e SEG-08 pendentes. | [SEG-01 e SEG-08](06-DEBITOS-TECNICOS.md). Próximo passo: corrigir o interceptor de frete (SEG-08) e executar T01. |
| 24/12/2026 | E01 | SEG-08 corrigido: interceptores de Melhor Envio e Mercado Pago registram apenas método, caminho, status e duração; removidos os dumps de requisição/resposta dos clients; buffering de requisição removido dos RestTemplates. Testes com marcadores sintéticos adicionados. | `MelhorEnvioLoggingInterceptorTest` e `MercadoPagoLoggingInterceptorTest`; `./mvnw test` com 190 testes aprovados. Próximo passo: decidir rotação/histórico e concluir T01, depois iniciar E02. |
| 26/12/2026 | E01 | T01 ampliado: logs, respostas de erro e health sem marcadores sensíveis em fluxos de sucesso, validação e falha; métricas e rastros revisados sem dados protegidos; `X-Request-ID` validado e paths com CEP/CPF mascarados em logs e respostas. Cobertura adicionada para autenticação/JWT, e-mail, pagamento/webhooks, Cnpja, frete, relatórios e handlers de segurança. `backend/.env` permanece fora do rastreamento. | `./mvnw verify` com 241 testes aprovados e zero marcadores sintéticos na saída; pendentes rotação das credenciais, decisão sobre histórico Git e credencial administrativa padrão/Postman, e validação ponta a ponta com DEBUG. Próximo passo: decisões e ações operacionais de SEG-01, depois iniciar E02. |
| 26/12/2026 | E01 | Recorte local executado. O responsável confirmou a rotação e a revogação nos provedores. A conta administrativa permanece inalterada por sua decisão. | [Verificação complementar de T01](#t01-em-desenvolvimento). O risco residual continua registrado em SEG-01. |

**Próximo registro previsto** — início de E02, sem liberação para distribuição.

### T01 em desenvolvimento

**26/12/2026 · E01 · M01 · SEG-01 e SEG-08 · RNF-SEG-007 e RNF-OBS-002.** Execução local pelo Codex, sobre `39d5a85` com as mudanças do diretório de trabalho. Esta execução complementa a anterior de 241 testes.

| Verificação | Procedimento e resultado |
| --- | --- |
| API e integrações | [SensitiveDataLoggingTest](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/config/logging/SensitiveDataLoggingTest.java) usa MockMvc com filtros, H2, Flyway desativado e os perfis `local` e `test`. Login inválido, login válido e renovação passaram. CEP ausente retornou 404 com caminho tratado. Frete e preferência usaram RestTemplate com respostas simuladas. A consulta de pagamento falhou três vezes com HTTP 500 antes de o webhook retornar 200, comportamento atual da V1. A revisão dessa resposta continua em E08. |
| Console | A aplicação e os interceptores emitiram mensagens de diagnóstico. O teste verificou ausência de marcadores protegidos e prefixos de tokens. Spring Web ficou em INFO. O diagnóstico dos clientes omite a URI. O filtro preserva identificadores em formato UUID e substitui os demais. |
| Backend | Java 25, Spring Boot 3.5.9, Mockito 5.17.0. No diretório `backend`, `./mvnw -o -B -DargLine="-javaagent:$HOME/.m2/repository/org/mockito/mockito-core/5.17.0/mockito-core-5.17.0.jar" -Dserver.address=127.0.0.1 verify`. O agente resolveu a falha de autoanexação da JVM. O teste de inicialização precisou de permissão de escuta local. Os 41 relatórios Surefire registraram 248 testes, zero falhas, erros ou ignorados. O JAR contém a configuração atual e a migration V13, sem arquivo `.env`. |
| Navegador | Next.js 16.3.6. Verificação de tipos e build em cópia isolada com URLs fictícias. 20 páginas estáticas geradas. A busca em 46 arquivos JavaScript não encontrou os padrões pesquisados de testes, nomes de segredos operacionais ou rótulos anteriores de estado. Ensaio isolado do logger Zustand confirmou ausência de valores sintéticos. ESLint nos arquivos alterados sem erros, com três alertas de dependências de hooks já presentes no CartContext. |
| Docker e entrega | Conferidos os contextos de [CI](../../.github/workflows/deploy.yml), os dois Dockerfiles e os sistemas de arquivos finais exportados localmente pelo Docker. Nenhum `.env` sob a pasta da aplicação. A busca pelos marcadores sintéticos nos arquivos selecionados não encontrou ocorrências. A saída da API inclui a V13. Não houve push nem deploy. |
| Ferramentas | As duas coleções Postman passaram por leitura de JSON, validação de sintaxe e simulação dos scripts de preparação com variáveis presentes e ausentes, sem tráfego HTTP. A geração local de BCrypt foi exercitada em terminal virtual com segredo sintético e confirmação igual ou divergente. A entrada permaneceu oculta. |

**Limites.** O responsável confirmou a revogação. Nenhuma credencial antiga foi usada para testá-la. A validação dos consumidores reais e do ambiente de destino permanece pendente. A varredura é limitada aos padrões pesquisados. A V13 contém material conhecido no código e no artefato. A decisão sobre o acesso administrativo vale para o desenvolvimento e impede considerar a versão pronta para distribuição.

**Reverificação em 26/12/2026.** A primeira execução bem-sucedida não detectou uma dependência de ordem. Com `StartupApplicationTests` antes de `SensitiveDataLoggingTest`, as três verificações de presença de logs falharam. O perfil `test` inicializava o Logback sem destino para o console e o [Spring Boot 3.5.9](https://github.com/spring-projects/spring-boot/blob/v3.5.9/spring-boot-project/spring-boot/src/main/java/org/springframework/boot/logging/logback/LogbackLoggingSystem.java#L175-L179) reutilizava a configuração. O [Logback](../../backend/src/main/resources/logback-spring.xml#L33) agora ativa o console também em `test`. A suíte completa passou com `-Dsurefire.runOrder=alphabetical` e `-Dsurefire.runOrder=reversealphabetical`, com 248 testes aprovados em cada execução. As três verificações de presença e as de ausência de dados protegidos foram preservadas.
