# 09 · Plano de testes da Livraria Tunoda

[Índice da V2](README.md) · [Plano de melhorias](07-PLANO-DE-MELHORIAS.md) · [Propostas arquiteturais](08-DECISOES-ARQUITETURAIS.md) · Etapa 00.09 · 24/12/2026

**Estado — planejado, sem execução.** O primeiro objetivo é demonstrar que somente o titular acessa a compra, que cada carrinho gera no máximo um pedido e que uma aprovação válida produz uma única baixa. A jornada também precisa preservar o carrinho durante a identificação e permitir a recuperação de falhas entre compra e pagamento.

A [matriz funcional](#matriz-funcional) detalha os dois critérios de cada um dos 33 requisitos. A [matriz técnica](#matriz-técnica) reúne 35 cenários complementares que referenciam os 41 RNFs e os 74 registros do catálogo. Algumas linhas exigem mais de uma execução. Essas contagens medem rastreabilidade documental. Não há percentual de cobertura medido.

**Consulta rápida** — [Base da V1](#base-da-v1) · [Dados sintéticos](#dados-sintéticos) · [Acesso](#matriz-de-acesso) · [Concorrência e recuperação](#concorrência-e-recuperação) · [Ordem de execução](#ordem-de-execução-e-evidência)

## Base da V1

Fontes da revisão `46e1ae4`, sem alteração de código até `88f4282`. A contagem é de ocorrências de `@Test` nos [testes Java](../../backend/src/test/java), sem inferir descoberta ou aprovação pelo executor.

| Grupo | Arquivos | Anotações | O que já pode servir de referência |
| --- | ---: | ---: | --- |
| Modelos e objetos de valor | 8 | 130 | [`CartTest:45`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/domain/model/CartTest.java#L45), [`OrderTest:1`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/domain/model/OrderTest.java#L1), [`PaymentTest:1`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/domain/model/PaymentTest.java#L1), [`ShippingQuoteTest:122`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuoteTest.java#L122) e os testes de itens e opção de frete verificam regras locais. |
| Casos de uso com Mockito | 9 | 51 | Validação do carrinho, criação, cálculo, consulta e seleção de frete, criação e leitura de pagamentos, webhook e baixa de estoque. |
| Adaptador do Melhor Envio | 1 | 2 | [`MelhorEnvioShippingCalculatorTest:51`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/melhorenvio/MelhorEnvioShippingCalculatorTest.java#L51) usa cliente simulado e verifica o filtro de serviços e a ausência de ofertas permitidas. |
| Inicialização do contexto | 1 | 1 | [`StartupApplicationTests:7`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/StartupApplicationTests.java#L7) inicia o contexto com perfil de teste. O método não percorre uma compra por HTTP. |
| **Total** | **19** | **184** | Verificar futuramente o relatório do executor para distinguir testes executados, ignorados e com falha. |

O [`pom.xml:39`](../../backend/pom.xml#L39) declara o starter de testes e H2. A [`test/resources/application.yml:4`](../../backend/src/test/resources/application.yml#L4) usa H2 em modo PostgreSQL, `create-drop` e Flyway desligado. O [workflow](../../.github/workflows/deploy.yml#L35) prevê Maven verify e [checagem de tipos](../../.github/workflows/deploy.yml#L57). O [`package.json:5`](../../frontend/package.json#L5) não declara script de testes. Há [coleções Postman](../../backend/docs/api/postman) para conferir contratos. Não executar a coleção de homologação como preparação local. Não foi identificada uma suíte versionada de navegador para estas jornadas.

### Caracterização antes da mudança

Ao trabalhar em cada frente, primeiro registrar o resultado observado na V1 e depois comparar com o alvo da V2. Para funcionalidades novas, marcar a referência V1 como “não aplicável”. Não perpetuar um defeito transformando seu comportamento atual em critério de aceite.

| ID | Ponto de partida verificável | Comparação futura |
| --- | --- | --- |
| V1-01 | [`CartTest:45`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/domain/model/CartTest.java#L45) verifica a soma de unidades. [`CartContext.tsx:220`](../../frontend/src/contexts/CartContext.tsx#L220) pode preservar itens locais diante de resposta vazia. | Reproduzir adição, edição, limpeza e recarga. Preservar a soma e verificar o vazio confirmado em RF-CAR-001 e T16. |
| V1-02 | [`SelectShippingOptionUseCaseTest:54`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/SelectShippingOptionUseCaseTest.java#L54) pede PAC. O [caso de cotação não calculada](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/SelectShippingOptionUseCaseTest.java#L143) usa [`SelectShippingOptionUseCaseTest:196`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/SelectShippingOptionUseCaseTest.java#L196) com [apenas PENDING](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/SelectShippingOptionUseCaseTest.java#L240). [`ShippingQuote:77`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuote.java#L77) aceita CREATED e depois verifica a opção. | A busca por PAC pode lançar a exceção pela ausência do serviço. Separar três casos em T18, variando uma condição por vez. O teste de domínio [`ShippingQuoteTest:123`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuoteTest.java#L123) também parte de [`ShippingQuoteTest:302`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuoteTest.java#L302) com opção presente. Rever sua preparação ao mudar a regra. |
| V1-03 | [`CalculateShippingUseCaseTest:149`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CalculateShippingUseCaseTest.java#L149) verifica chamada a `save`. [`ProcessMercadoPagoWebhookUseCaseTest:315`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCaseTest.java#L315) confere expiração em memória. [`RefreshTokenUseCase:74`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/RefreshTokenUseCase.java#L74) revoga e depois lança exceção. | Medir o estado após a transação em T04, T19 e T23. Não presumir persistência de expiração, aprovação ou revogação pela chamada ao repositório. |
| V1-04 | [`LoginUseCase:75`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/LoginUseCase.java#L75) revoga as renovações anteriores. [`User:70`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/User.java#L70) atribui ADMIN na criação atual. [`authService.ts:64`](../../frontend/src/services/authService.ts#L64) preenche identidade local após falha de identificação. | Antes do teste de bloqueio, distinguir acesso ainda válido de renovação válida. O cadastro público deve produzir cliente. Erro de identificação não cria autorização. |
| V1-05 | [`orderService.ts:31`](../../frontend/src/services/orderService.ts#L31) é compartilhado. [`SecurityConfiguration:67`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/config/SecurityConfiguration.java#L67) libera pedidos e pagamentos. [`checkout:375`](../../frontend/src/app/checkout/page.tsx#L375) limpa o carrinho antes das chamadas financeiras. | Registrar com dados sintéticos a leitura por ator e os efeitos de interromper cada chamada. Na V2, exigir a matriz de acesso e a retomada do pedido original. |
| V1-06 | [`CreatePaymentUseCase:42`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CreatePaymentUseCase.java#L42) verifica pagamentos ativos. [`Order:235`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Order.java#L235) admite uma referência. [`ProcessMercadoPagoWebhookUseCaseTest:205`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCaseTest.java#L205) cobre aprovação anterior. | Comparar repetição em série e em paralelo, nova tentativa e aprovação tardia. Q10 ainda define o que a loja fará em cada caso. |

**Detalhe de T18** — com o mesmo carrinho e cotação vigente, comparar `CREATED` com PENDING presente e solicitado, `CALCULATED` com serviço ausente e `CALCULATED` com PAC presente e solicitado. Na V2, esperar recusa por falta de cálculo, recusa por serviço inexistente e sucesso, respectivamente. Conferir também o estado gravado. O contrato de [peso em kg][me] exige inspecionar o pedido enviado ao simulador.

## Preparação dos ambientes

| Código | Nível e fronteira | Evidência solicitada |
| --- | --- | --- |
| U | Unidade de domínio ou caso de uso. Reaproveitar [JUnit][junit] e Mockito onde o isolamento for útil. | Resultado e efeitos observáveis, incluindo ausência de chamadas em uma recusa. |
| API | Contrato com os filtros, validação, handlers e serialização reais. Usar [MockMvc do Spring 6.2.15][mvc] para o fluxo MVC e HTTP real quando depender de rede ou cookies. | Método, rota, ator, status, estrutura e ausência de campos indevidos. Usar a [referência de CSRF do Spring Security 6.5][sec] nos casos de alteração por cookie. |
| BD | Integração com PostgreSQL 17 descartável e Flyway do projeto. | Leitura após commit ou rollback, contagens, estados, vínculos e saldos. |
| WEB | Navegador com frontend e API locais. Priorizar jornada real de compra e administração. | Passos, tela final, transições, foco e chamadas observadas. A ferramenta de automação permanece a escolher. |
| EXT | Provedor HTTP simulado e determinístico, Mailpit e SILO locais ou gerador real de PDF, conforme o cenário. | Chamadas, conteúdo permitido, contagem e ordem de efeitos externos. Separar risco de integração real de resultado simulado. |
| MAN / REV | Avaliação manual de interface e documentos ou revisão de configuração, artefatos e evidências. | Registro reproduzível, com versão, responsável pela aferição e resultado sem dados privados. |

Usar somente contas, dados, arquivos e destinatários sintéticos em ambiente isolado. Impedir encaminhamento externo de e-mail e chamadas de cobrança. Simular CEP, Melhor Envio e Mercado Pago. Validar mensagens pela interface ou [API de inspeção do Mailpit][mail]. A prova do [SILO candidato][silo] requer armazenamento local e leitura após recriação. Confirmar as versões realmente usadas em cada execução. As alternativas de 00.08 continuam propostas.

## Dados sintéticos

| Referência | Preparação independente por cenário |
| --- | --- |
| A, B e P | A e B são clientes distintos, ativos, confirmados e com cadastro completo. P é ativo e aguarda confirmação. Criar variantes sem CPF, telefone ou endereço e contas novas para conflitos. Uma conta administrativa separada e um visitante completam a matriz. |
| X e Y | X é cadastral e inicialmente principal para A, com complemento. Y é outro destino, com CEP diferente e sem complemento. Para testes de edição, partir de pedidos que já tenham usado cada endereço. |
| L0, L1 e L2 | Livros ativos. L0 sem saldo, L1 a R$ 30 com três unidades e L2 a R$ 15 com saldo suficiente. Para concorrência, ajustar o saldo inicial conforme a linha do teste. |
| Carrinho C | Duas unidades de L1 e uma de L2. Subtotal de R$ 75, oferta de frete PAC simulada de R$ 12 com prazo de cinco dias. Total esperado de R$ 87. A oferta é um dado de teste. |
| Histórico | Pedido antigo e atual de A, pedido de B e compra legada sem titular com o mesmo e-mail sintético de A. Separar pedido ainda sem tentativa e compra aprovada. |
| Capas e mensagens | Duas imagens visualmente distintas e autorizadas, referência legada local e livro sem capa. Usar destinatário exclusivo por execução e comparar mensagens pelo evento e pedido, sem exportar links privados. |

## Matriz de acesso

Aplicar cada linha pela API e pelo consumidor correspondente. Sempre que uma operação for negada, verificar ausência de dados privados, gravação de negócio, cobrança e mensagem de sucesso. Usar os códigos HTTP do contrato aprovado. Uma mudança de tela sozinha não comprova a autorização [por requisição][owasp].

| Ator ou estado | Painel e dados privados | Revisão e fechamento da compra | Administração |
| --- | --- | --- | --- |
| Visitante ou sessão expirada | Exigir entrada antes de apresentar dados. | Pode montar o carrinho. Finalização exige entrada. | Negada. |
| P com e-mail pendente | Pode entrar e completar o perfil. | Não cria pedido, mesmo com os demais dados completos. | Negada. |
| A confirmado com dado faltante | Painel próprio disponível. | Omitir CPF, telefone e endereço em execuções distintas. Exigir o dado correspondente. | Negada. |
| A apto e B como controle | Cada um consulta apenas o próprio perfil, endereços, compras e pagamentos. | Com total, saldo e frete válidos, permitir a própria compra. Negar operação sobre pedido alheio. | Negada, inclusive PDFs. |
| A bloqueado | Negar login, renovação e próxima operação protegida nas sessões existentes. | Preservar navegação pública e impedir conclusão. | Atendimento por administrador permanece disponível. |
| Administrador | Consulta pelo caminho de atendimento. | Papel administrativo por si só não concede compra em nome de cliente. | Preservar consulta de pedidos, PDFs e gestão autorizada. |

Exercitar o detalhe, a criação de pagamento, a consulta e o processamento por ID, a atualização automática, os links de e-mail e a volta do provedor. Conferir os [contratos atuais](01-DIAGNOSTICO-V1.md#4-contratos-e-fluxos-principais) antes de fechar o mapa V2. A consulta por e-mail antiga não pode transferir o pedido. Em Q04 registrar a experiência de retorno escolhida.

## Matriz funcional

As colunas **CA-01** e **CA-02** são cenários independentes. O identificador de resultado combina requisito e critério, por exemplo `RF-CLI-001/CA-01`. Cada link leva ao [requisito de origem](03-REQUISITOS-FUNCIONAIS.md). M identifica a frente e os códigos de nível indicam onde verificar o efeito.

### Loja e carrinho

| Requisito e frente | Níveis | CA-01 · Ação e resultado | CA-02 · Ação e resultado |
| --- | --- | --- | --- |
| [RF-CAT-001](03-REQUISITOS-FUNCIONAIS.md#L44) · M07 | WEB · API | Filtrar um título com mais de 12 resultados, ordenar, avançar e voltar. Conferir a mesma ordem, página e total, sem omitir ou repetir livros. | Abrir L0 pelo catálogo e tentar incluí-lo pela tela e pela API. O detalhe é do livro escolhido e nenhuma inclusão indisponível é aceita. |
| [RF-CAR-001](03-REQUISITOS-FUNCIONAIS.md#L55) · M08 | U · WEB · API | Adicionar L1 duas vezes e depois substituir a quantidade por três. Esperar uma linha com três unidades e subtotal de R$ 90. | Manter outra aba com a cópia antiga, limpar o carrinho na primeira e recarregar ambas. Conferir zero itens no servidor e na tela. |
| [RF-CAR-002](03-REQUISITOS-FUNCIONAIS.md#L66) · M08, M05 | WEB | Com o carrinho C, repetir a jornada por login e por cadastro. Ao voltar na mesma navegação, comparar IDs dos livros e quantidades com C. | Abrir a confirmação no mesmo navegador e voltar. Preservar os itens uma vez e exigir revisão. Contar zero pedidos e pagamentos novos. |

### Conta e acesso

| Requisito e frente | Níveis | CA-01 · Ação e resultado | CA-02 · Ação e resultado |
| --- | --- | --- | --- |
| [RF-CLI-001](03-REQUISITOS-FUNCIONAIS.md#L81) · M05 | API · BD · WEB · EXT | Cadastrar com nome completo, e-mail, senha e confirmação. Esperar uma conta de cliente pendente de confirmação, sem CPF, telefone ou endereço, e acesso administrativo negado. | Enviar senhas diferentes. Conferir erro no campo, nenhuma conta e nenhuma mensagem de confirmação. |
| [RF-CLI-002](03-REQUISITOS-FUNCIONAIS.md#L92) · M03, M05 | API · WEB | Entrar como P com credenciais válidas. Abrir o painel e conferir a pendência de e-mail sem liberar a compra. | Repetir sem sessão anterior com credenciais inválidas e depois com conta bloqueada. Não retornar dados privados nem criar sessão autenticada ou pedido. |
| [RF-CLI-003](03-REQUISITOS-FUNCIONAIS.md#L103) · M05 | API · BD · EXT | Usar a confirmação válida de P. Consultar P e B em novas leituras. Mudar apenas a confirmação de P. | Repetir em conta sem CPF, com os demais dados preenchidos. Após confirmar, continuar exigindo CPF e recusar a criação do pedido. |
| [RF-CLI-004](03-REQUISITOS-FUNCIONAIS.md#L114) · M06 | WEB · API · BD | Completar CPF e telefone de uma conta sem esses dados. Voltar à compra e conferir a reutilização dos dados autorizados. | Com duas contas sem CPF, salvar o mesmo documento sintético simultaneamente em formatos distintos. Exatamente uma associação persiste, sem transferir histórico. |
| [RF-CLI-005](03-REQUISITOS-FUNCIONAIS.md#L125) · M05 | WEB · API · EXT | Solicitar recuperação de A e concluir com a ação recebida. Em navegador limpo, conferir entrada com a senha nova e recusa da antiga. | Somente solicitar a recuperação. O navegador continua anônimo, a senha anterior continua válida e o pedido de recuperação não gera aviso de troca. |
| [RF-CLI-006](03-REQUISITOS-FUNCIONAIS.md#L136) · M05 | WEB · API · EXT | Trocar a senha de A pelo painel e iniciar nova sessão. A nova funciona e a anterior é recusada. | Simular falha de gravação. A senha anterior permanece válida e nenhum aviso de alteração concluída aparece no Mailpit. |
| [RF-CLI-007](03-REQUISITOS-FUNCIONAIS.md#L147) · M03, M05 | WEB · API | Encerrar a sessão, voltar pelo histórico e tentar renovar. Exigir login, sem retorno de dados protegidos ou renovação. | Com consulta de A atrasada, sair e entrar como B. Observar carregamento, resposta tardia e retorno pelo histórico. Nunca exibir dados de A. |

### Endereços e checkout

| Requisito e frente | Níveis | CA-01 · Ação e resultado | CA-02 · Ação e resultado |
| --- | --- | --- | --- |
| [RF-END-001](03-REQUISITOS-FUNCIONAIS.md#L162) · M06 | WEB · API · BD | Cadastrar X e Y para A. Recarregar e confirmar os dois destinos, endereço por endereço. | Salvar Y sem complemento. Ler a lista de B e tentar abrir Y como B. Nenhum dado de Y é entregue. |
| [RF-END-002](03-REQUISITOS-FUNCIONAIS.md#L173) · M06 | WEB · API · BD | Após pedido antigo em X, editar X. A próxima seleção mostra a versão nova e o pedido antigo conserva a original. | Remover Y, usado por pedido anterior e sem ser o principal. Y sai das opções de compra e permanece no histórico daquele pedido. |
| [RF-END-003](03-REQUISITOS-FUNCIONAIS.md#L184) · M06 | API · BD · WEB | Trocar o principal de X para Y e reler. Apenas Y está marcado. Repetir com trocas simultâneas e verificar no máximo um principal. | Conferir pedido concluído em X após a troca. Destino, frete e valor gravados permanecem iguais. |
| [RF-CHK-001](03-REQUISITOS-FUNCIONAIS.md#L199) · M06, M09 | WEB · EXT | Marcar “Usar o endereço cadastral para entrega”. A revisão mostra X e o simulador de frete recebe o CEP de X. | Desmarcar e escolher Y. Conferir Y na revisão e na nova cotação. Reler o perfil e verificar que X continua cadastral. |
| [RF-CHK-002](03-REQUISITOS-FUNCIONAIS.md#L210) · M09 | U · API · WEB · EXT | Usar a oferta de teste, selecionar o serviço e comparar serviço, preço e prazo no retorno da API e na revisão. | Variar separadamente destino, quantidade, livro, vencimento e ausência de cálculo. A seleção anterior não autoriza a entrega nem a criação do pedido. |
| [RF-CHK-003](03-REQUISITOS-FUNCIONAIS.md#L221) · M10 | API · WEB · BD | Aplicar a matriz de acesso, inclusive bloqueio ou expiração entre a revisão e a gravação. Apenas a conta apta conclui. | Reduzir o saldo de L1 para uma unidade depois da revisão de C. Bloquear a compra sem criar pedido ou preferência. Permitir reduzir a quantidade e revisar. |
| [RF-CHK-004](03-REQUISITOS-FUNCIONAIS.md#L232) · M10 | API · BD · WEB | Finalizar C como A. Conferir no histórico um pedido de R$ 87 com itens e destino originais. O carrinho convertido não inicia nova compra. | Enviar duas confirmações em paralelo, repetir após perda de resposta e falhar no início do pagamento. Um pedido persiste, sem nova conversão ou aviso duplicado. |

### Pagamento e painel

| Requisito e frente | Níveis | CA-01 · Ação e resultado | CA-02 · Ação e resultado |
| --- | --- | --- | --- |
| [RF-PAG-001](03-REQUISITOS-FUNCIONAIS.md#L247) · M12 | API · WEB · EXT | Iniciar pagamento do pedido de R$ 87. Comparar vínculo do pagamento local, referência enviada, moeda BRL e valor em todos os pontos. | Retornar à loja antes da aprovação, inclusive após expirar a sessão. Não indicar aprovação, não criar outra compra e respeitar a autorização. |
| [RF-PAG-002](03-REQUISITOS-FUNCIONAIS.md#L258) · M11 | API · BD · EXT | Com três unidades de L1 e compra de duas, aprovar e repetir o evento em série e em paralelo. Conferir saldo de uma unidade, uma confirmação e um aviso de aprovação. | Em base independente, receber recusa sem aprovação anterior. Saldo sem baixa definitiva, pedido sem confirmação e zero avisos de aprovação. |
| [RF-PAI-001](03-REQUISITOS-FUNCIONAIS.md#L273) · M13 | WEB | Abrir o painel da conta P recém-criada. Ver estado sem pedidos, pendência de e-mail e acesso a dados pessoais e endereços. | Como A, selecionar o resumo da compra em andamento. O detalhe apresenta o mesmo pedido, itens e pagamento correspondente. |
| [RF-PAI-002](03-REQUISITOS-FUNCIONAIS.md#L284) · M04, M13 | API · WEB · BD | Com dois pedidos de A de épocas distintas, um de B e um sem titular, percorrer todo o histórico de A. Somente os dois vinculados a A aparecem. | Editar os dados permitidos do perfil. Reler as duas compras e comparar titular, contato histórico, destino, itens e valores com os originais. |
| [RF-PAI-003](03-REQUISITOS-FUNCIONAIS.md#L295) · M04, M12, M13 | WEB · API | Atualizar o estado de uma compra pelo fluxo de teste e consultar novamente. Mudar apenas os estados e datas aplicáveis, preservando valores e destino. | Abrir detalhe e pagamento de A como B e visitante por referência direta e link antigo. Nenhum conteúdo privado aparece na resposta ou na página. |

### Administração

| Requisito e frente | Níveis | CA-01 · Ação e resultado | CA-02 · Ação e resultado |
| --- | --- | --- | --- |
| [RF-ADM-001](03-REQUISITOS-FUNCIONAIS.md#L310) · M04, M13 | WEB · API | Pesquisar A e B como administrador. Alternar seleção antes da primeira resposta. Cadastro e histórico correspondem exclusivamente à seleção visível. | Como cliente, tentar listar e consultar outro cadastro pela API e pela interface. Nenhuma leitura administrativa é liberada. |
| [RF-ADM-002](03-REQUISITOS-FUNCIONAIS.md#L321) · M03, M13 | API · WEB · BD | Estabelecer duas sessões válidas de A e comprovar acesso antes do bloqueio. Bloquear A. Ambas falham na próxima ação protegida. Novo login e renovação são recusados. | Após bloqueio, o administrador ainda consulta o cadastro e pedidos de A. O cliente B continua operando. |
| [RF-ADM-003](03-REQUISITOS-FUNCIONAIS.md#L332) · M03, M13 | API · WEB | Desbloquear A e fazer novo login. Conferir acesso ao mesmo cadastro e aos mesmos pedidos anteriores. | Tentar retomar as duas sessões anteriores sem nova autenticação. Ambas permanecem encerradas. |
| [RF-ADM-004](03-REQUISITOS-FUNCIONAIS.md#L343) · M07 | U · API · WEB | Partir do mesmo estado em duas execuções e comparar edição geral e alteração de status de autor com e sem livros ativos. Mesma decisão e vínculos coerentes conforme Q05. | Ajustar estoque e consultar de novo administração, catálogo e detalhe. Conferir disponibilidade com saldo positivo e zero. Verificar os limites acordados em Q07. |
| [RF-ADM-005](03-REQUISITOS-FUNCIONAIS.md#L354) · M04, M14 | API · EXT | Gerar relatório e etiqueta de A após alterar o perfil. Conferir identidade do pedido, endereço histórico com complemento e itens no relatório. | Comparar acesso ao detalhe como administrador e titular. Os dois PDFs continuam disponíveis ao administrador e indisponíveis ao cliente. |
| [RF-ADM-006](03-REQUISITOS-FUNCIONAIS.md#L365) · M14 | BD · API · WEB | Usar registros de datas e estados conhecidos e comparar cada indicador com uma soma independente segundo Q11. Conferir o período anunciado e o resultado vazio. | Inserir no conjunto de teste um evento fora da janela de uma métrica delimitada. Repetir a consulta e conferir que o total não mudou. |

### Capas e mensagens

| Requisito e frente | Níveis | CA-01 · Ação e resultado | CA-02 · Ação e resultado |
| --- | --- | --- | --- |
| [RF-IMG-001](03-REQUISITOS-FUNCIONAIS.md#L380) · M15 | WEB · API · EXT | Como administrador, selecionar arquivo aceito, pré-visualizar e salvar no cadastro local com SILO. Conferir associação legível sem digitar URL. | Como visitante e cliente, tentar envio, troca e remoção. Conferir negativa e nenhuma alteração no livro ou nos objetos. |
| [RF-IMG-002](03-REQUISITOS-FUNCIONAIS.md#L391) · M15 | WEB · API · EXT | Substituir a capa A pela B. Recarregar e confirmar uma única capa B visível, inclusive com cache previamente preenchido. | Remover a capa e consultar o mesmo livro. Livro preservado e imagem padrão visível sem reexibir a URL antiga. |
| [RF-IMG-003](03-REQUISITOS-FUNCIONAIS.md#L402) · M15 | WEB · EXT | Após gravação, comparar a imagem conhecida nas consultas de catálogo, detalhe e administração, inclusive após recriar o serviço com volume preservado. | Manter um livro com URL legada válida apontando para servidor de teste e outro sem imagem. Exibir a capa antiga e a padrão, respectivamente. |
| [RF-MSG-001](03-REQUISITOS-FUNCIONAIS.md#L417) · M05 | EXT · WEB | Cadastrar e solicitar recuperação. Inspecionar no Mailpit as duas mensagens HTML, identidade da loja, destinatário sintético e ação correta. Não trocar a finalidade dos links. | Concluir troca pelo painel e, em cenário independente, por recuperação. Uma mensagem de alteração efetiva por operação, sem senha. |
| [RF-MSG-002](03-REQUISITOS-FUNCIONAIS.md#L428) · M05, M11 | EXT · BD | Converter C e deixar o pagamento pendente. Conferir no Mailpit apenas o aviso de criação para a compra e o destinatário corretos. | Aprovar a mesma compra e repetir a notificação. Conferir um aviso de aprovação ligado à compra, além do aviso anterior de criação. |

## Concorrência e recuperação

### Protocolo de transação

1. Preparar e confirmar o estado inicial isolado de cada teste. Medir valores e contagens antes de iniciar. Registrar o nível de [isolamento do PostgreSQL 17][pg] usado no ensaio.
2. Abrir duas operações com conexões e transações independentes. Coordenar o início com uma barreira controlada antes da disputa. Não aguardar a segunda operação em uma barreira dentro do bloqueio que ela precisa adquirir. Registrar qual operação concluiu primeiro e se houve espera ou erro.
3. Encerrar as operações, consultar por uma terceira transação sem reutilizar o estado em memória e comparar com a referência. Em cenários assíncronos, aguardar um estado observável dentro do limite definido e verificar ausência de repetição depois da retomada.
4. Repetir em ordem inversa e em série. Para falhas, distinguir [rollback do método de aplicação][tx] da [reversão automática da transação de teste][testtx]. Evitar que um teste externo sempre revertido oculte o que deve ser confirmado antes de emitir um aviso.

| Caso | Interlevação a provocar | O que deve persistir |
| --- | --- | --- |
| T12 · CPF e principal | Duas contas associam um CPF. Em cenário separado, duas chamadas escolhem endereços principais diferentes para A. | Uma associação do CPF e no máximo um principal por perfil. Nenhum vínculo histórico transferido. |
| T20 · Mesmo carrinho | Duas conversões de C. Depois, uma conversão concorrente com alteração de quantidade. | Uma compra no primeiro ensaio. No segundo, revisão válida e gravada integralmente ou nova revisão solicitada. |
| T22 · Mesmo pagamento | Duas aprovações simultâneas do mesmo pagamento válido de C, seguidas de nova entrega do evento. | L1 passa de três para uma unidade e L2 perde uma unidade. Um pedido confirmado, uma baixa por item e um aviso de aprovação em condições normais de envio. |
| T22 · Pedidos distintos | Duas compras disputam uma unidade do mesmo livro. Em outro ensaio, disputar venda com ajuste administrativo ou edição de metadados. | Sem saldo negativo, dupla confirmação sobre a mesma unidade ou sobrescrita silenciosa. Registrar qual compra ficou pendente e aplicar Q09 quando decidida. |
| T23 · Falha parcial | Simular aprovação externa e interromper a operação no segundo livro. Reiniciar o processamento e repetir a entrega. | Distinguir aprovação externa e efeito local. Nenhum pedido apresentado como confirmado sem baixa completa. Registrar a pendência e conferir saldos após recuperação. |
| T24 · Resultado externo incerto | Interromper depois de criar a preferência no simulador e antes da resposta local. Em outra execução, entregar aprovação antes da resposta de criação. | Manter o pedido consultável e impedir repetição cega ou regressão de um estado já confirmado. Conferir a identidade da tentativa. |

Para T21 a T24, o simulador deve registrar a quantidade de chamadas, o vínculo esperado e o resultado externo separadamente do banco da aplicação. Distinguir recebimento da [notificação do Mercado Pago][mp] de conciliação concluída. Testar também um evento pendente seguido de aprovação para o mesmo pagamento. A repetição idêntica deve ser inócua sem descartar a mudança legítima de estado.

### Protocolo de migração e restauração

- **T03 · Caminho limpo** — instalar o esquema em base descartável vazia com as migrations da revisão em teste. Validar as estruturas e consultas consumidas pela aplicação.
- **T03 · Caminho de atualização** — preparar V1 até V22 com os registros sintéticos, depois avaliar as migrations propostas da V2 quando existirem. Conferir identificadores, contatos históricos, valores, itens, referências externas e PDFs. Exercitar colisões em conjunto separado, com interrupção informada e sem descarte automático.
- **T34 · Recuperação** — verificar inventário antes e depois de restaurar em outro ambiente. Medir o tempo total e o último ponto recuperado. Conferir também objeto ausente, referência antiga e arquivo ainda sem vínculo. Limitar a limpeza ao ambiente descartável do próprio ensaio.

### Evidência de desempenho

Em T28, T31, T32 e T33, registrar volume de dados, perfil e duração da carga, recursos, estado do cache, versão dos módulos e latência simulada. Comparar mediana e percentil 95 por operação, taxa de falha, vazão, consultas e conexões. Separar tempo percebido no navegador da resposta da API. Usar a mesma preparação na V1 e V2 quando o fluxo existir em ambas. Sem P04, P07 ou P08 acordados, guardar os valores observados e deixar a avaliação da respectiva meta em aberto.

## Matriz técnica

T identifica um cenário complementar. Os links remetem aos [requisitos de qualidade](05-REQUISITOS-NAO-FUNCIONAIS.md) e às [evidências do catálogo](06-DEBITOS-TECNICOS.md). Nos riscos, começar pela reprodução em ambiente controlado. Nas oportunidades arquiteturais, registrar equivalência do comportamento se a mudança for adotada. Em T26, usar os padrões de [menu expansível][disc] e [diálogo modal][dialog] para orientar a avaliação manual.

### Proteção de dados e base de teste

| Caso e frente | Níveis | Ensaio e resultado esperado | RNF e achados |
| --- | --- | --- | --- |
| **T01** · M01 | REV · EXT | Revisar em privado o inventário de material sensível, imagens de contêiner, pacote do navegador e referências no deploy. Com marcadores sintéticos, verificar logs do frete em depuração, erros e rastros. Exigir ausência dos marcadores protegidos e evidência separada de contenção e rotação autorizadas. O teste não usa credenciais encontradas no histórico. | [RNF-SEG-007](05-REQUISITOS-NAO-FUNCIONAIS.md#L30) · [RNF-OBS-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L111) · [SEG-01](06-DEBITOS-TECNICOS.md#L58) · [SEG-08](06-DEBITOS-TECNICOS.md#L121) |
| **T02** · M02 | REV | Repetir em ambientes limpos o caminho de entrega com Maven Wrapper e npm da mesma revisão. Comparar versões resolvidas, compilação, suítes efetivamente coletadas e verificação de tipos. Documentar divergência com pnpm separadamente. Uma suíte vazia não satisfaz o roteiro de navegador. | [RNF-MAN-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L123) · [ARQ-08](06-DEBITOS-TECNICOS.md#L710) · [QA-02](06-DEBITOS-TECNICOS.md#L730) |
| **T03** · M02 | BD | Aplicar em PostgreSQL 17 isolado as duas trajetórias descritas no protocolo de migração. Comparar esquema, restrições, dados preservados e views. Falha ou colisão sem política aprovada impede validar a transição. | [RNF-MAN-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L124) · [QA-01](06-DEBITOS-TECNICOS.md#L721) |

### Sessões, titularidade e perfil

| Caso e frente | Níveis | Ensaio e resultado esperado | RNF e achados |
| --- | --- | --- | --- |
| **T04** · M02, M03 | BD · API | Simular reutilização de renovação já revogada. Capturar a recusa e consultar em outra transação o estado das demais sessões conforme política. Exercitar também renovação simultânea ao bloqueio. A confirmação de encerramento deve corresponder às operações realmente negadas. | [RNF-SEG-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L25) · [SEG-03](06-DEBITOS-TECNICOS.md#L76) · [QA-03](06-DEBITOS-TECNICOS.md#L739) |
| **T05** · M03 | API · WEB · BD | Na transição de sessões, verificar que a renovação nova persiste apenas o verificador e que o tratamento das sessões legadas segue a decisão de migração, sem exibir valores. Conferir persistência e leitura do usuário, login e saída individual, troca de identidade e bloqueio coletivo. Forçar falha de identificação em `/api/user/me`. A interface não inventa papel nem conserva dados privados. Caracterizar o segundo login na V1 antes de comparar com a política V2. Se a renovação independente for aprovada, renovar as duas sessões do cliente separadamente antes do bloqueio e comprovar que ambas ainda acessam o painel. | [RNF-SEG-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L25) · [RNF-SEG-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L26) · [RNF-SEG-007](05-REQUISITOS-NAO-FUNCIONAIS.md#L30) · [SEG-07](06-DEBITOS-TECNICOS.md#L112) · [SEG-09](06-DEBITOS-TECNICOS.md#L130) · [SEG-12](06-DEBITOS-TECNICOS.md#L157) · [ARQ-07](06-DEBITOS-TECNICOS.md#L701) |
| **T06** · M03 | API · WEB | Conferir atributos dos cookies em perfis locais e publicados simulados, origem autorizada e recusada e mutação com proteção válida, ausente e inválida. Para o contrato web proposto, verificar ausência de tokens no corpo e roteamento somente a destino interno autorizado. Exercitar login, renovação e saída. | [RNF-SEG-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L27) · [SEG-05](06-DEBITOS-TECNICOS.md#L94) · [SEG-06](06-DEBITOS-TECNICOS.md#L103) · [SEG-10](06-DEBITOS-TECNICOS.md#L139) |
| **T07** · M03 | API | Em configurações equivalentes a homologação e produção, comparar saúde, informações, métricas e Prometheus como visitante, cliente e operador. Conferir o conteúdo efetivo e preservar sondas autorizadas. Cliente não recebe dados operacionais restritos. | [RNF-OBS-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L112) · [SEG-13](06-DEBITOS-TECNICOS.md#L166) |
| **T08** · M03, M05 | API · EXT | Com relógio controlado, testar finalidade, reutilização, reenvio e validade imediatamente antes, no instante e depois do vencimento. Comparar recuperação para conta conhecida e ausente. Medir a janela de login, recuperação e reenvio no serviço com o limite P01 e a primeira solicitação excedente. Q02 condiciona o resultado das variantes. | [RNF-SEG-005](05-REQUISITOS-NAO-FUNCIONAIS.md#L28) · [RNF-SEG-006](05-REQUISITOS-NAO-FUNCIONAIS.md#L29) · [SEG-14](06-DEBITOS-TECNICOS.md#L175) |
| **T09** · M02, M04 | API · BD · WEB | Executar a matriz de titularidade por operação via HTTP. Se mantida a consulta legada, verificar o contrato autorizado e a leitura dos itens sem sessão de persistência aberta pela camada web. Confirmar que e-mail coincidente não transfere histórico. Conferir campos, retenção e descarte em dados sintéticos conforme P02 e Q04. | [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125) · [RNF-SEG-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L24) · [RNF-SEG-008](05-REQUISITOS-NAO-FUNCIONAIS.md#L31) · [SEG-02](06-DEBITOS-TECNICOS.md#L67) · [SEG-04](06-DEBITOS-TECNICOS.md#L85) · [DAD-01](06-DEBITOS-TECNICOS.md#L524) · [QA-03](06-DEBITOS-TECNICOS.md#L739) |
| **T10** · M04, M12 | API · WEB | Comparar JSON e renderização de pedido sem pagamento, com tentativa e com cotação ausente em registro legado. Verificar datas e nulidade. Nenhuma consulta de pagamento é iniciada com referência ausente. | [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125) · [API-05](06-DEBITOS-TECNICOS.md#L475) |
| **T11** · M05 | BD · EXT | Reverter a criação antes da confirmação da transação e observar zero avisos. Simular SMTP indisponível e retomar. Não alterar estoque, pedido ou confirmação de conta pelo simples envio. Distinguir pedido de envio agendado, mensagem aceita e confirmação perdida. | [RNF-INT-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L60) · [INT-01](06-DEBITOS-TECNICOS.md#L600) |
| **T12** · M06 | BD · API | Concorrer na associação do mesmo CPF e em duas mudanças de principal. Conferir em nova leitura unicidade do CPF, no máximo um principal por perfil e preservação do destino histórico. Q01 e Q03 definem correção do documento e exclusão do último endereço. | [RNF-DAD-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L41) · [RNF-DAD-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L42) |

### Catálogo, carrinho e frete

| Caso e frente | Níveis | Ensaio e resultado esperado | RNF e achados |
| --- | --- | --- | --- |
| **T13** · M07 | API · WEB | Usar 13 livros com página de 12 e autor presente só no último. Conferir total antes e depois do filtro, disponibilidade, título e preço nas duas direções permitidas. Tamanho fora do limite e ordenação inválida geram erro controlado. Validar a ordenação de preço na administração. | [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125) · [RNF-DES-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L86) · [API-01](06-DEBITOS-TECNICOS.md#L439) · [API-02](06-DEBITOS-TECNICOS.md#L448) · [API-03](06-DEBITOS-TECNICOS.md#L457) · [API-06](06-DEBITOS-TECNICOS.md#L484) |
| **T14** · M07 | U · API · WEB | Comparar resposta de gravação com leitura e tipos esperados. Enviar dois campos inválidos e provocar separadamente erro de negócio. Conferir 400 por campo e 422 com mensagem no contrato atual. Incluir acentos, aspas, sinais de menor e maior e quebras de linha nos campos editoriais. Ler o JSON-LD da página e comparar os valores com a resposta do catálogo. Exigir JSON válido e estrutura HTML preservada. | [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125) · [RNF-ACE-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L98) · [API-04](06-DEBITOS-TECNICOS.md#L466) · [ARQ-02](06-DEBITOS-TECNICOS.md#L656) · [SEG-11](06-DEBITOS-TECNICOS.md#L148) |
| **T15** · M07 | U · API · BD | Comparar edição e status com autor sem livros, com livro ativo e com coautor inativo. Testar saldo absoluto, entrada e saída com valores negativo, zero e positivo. Conferir 0, 4, 5, 9 e 10 unidades em alertas, filtros e disponibilidade. Q05 e Q07 determinam as diferenças legítimas. | [RNF-MAN-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L126) · [CAT-01](06-DEBITOS-TECNICOS.md#L410) · [CAT-02](06-DEBITOS-TECNICOS.md#L419) · [EST-03](06-DEBITOS-TECNICOS.md#L278) · [EST-04](06-DEBITOS-TECNICOS.md#L287) · [ARQ-04](06-DEBITOS-TECNICOS.md#L674) |
| **T16** · M08 | WEB · API | Intercalar alteração local pendente, resposta vazia confirmada e falha de rede. Interromper por login e por validação de saldo indisponível. Preservar itens válidos, distinguir indisponibilidade de carrinho vazio e bloquear a conclusão sem validação. Repetir em duas abas e concorrer com uma redução de saldo. Na retomada, verificar a quantidade disponível na API e a recusa de compra acima do saldo em RF-CHK-003. | [RNF-DAD-006](05-REQUISITOS-NAO-FUNCIONAIS.md#L46) · [RNF-ACE-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L100) · [CAR-02](06-DEBITOS-TECNICOS.md#L372) · [CAR-03](06-DEBITOS-TECNICOS.md#L381) · [ARQ-03](06-DEBITOS-TECNICOS.md#L665) · [ARQ-05](06-DEBITOS-TECNICOS.md#L683) |
| **T17** · M08, M10 | U · API · BD · WEB | Alterar o preço entre inclusão e compra e exercitar moedas distintas segundo Q06. Confrontar subtotal, frete, total do servidor, revisão e valor enviado ao gateway. Uma divergência não pode gerar cobrança silenciosa. | [RNF-DAD-007](05-REQUISITOS-NAO-FUNCIONAIS.md#L47) · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125) · [CAR-04](06-DEBITOS-TECNICOS.md#L390) · [CAR-05](06-DEBITOS-TECNICOS.md#L399) |
| **T18** · M09 | U · API · EXT | Isolar estado e existência do serviço conforme a caracterização de frete. Confirmar erro de negócio sem gravação para seleção inválida. Capturar o produto enviado para 500 g e 0,5 kg, com uma e duas unidades. Conferir peso unitário em kg e quantidade sem aplicar a conversão duas vezes. | [RNF-DAD-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L44) · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125) · [FRE-01](06-DEBITOS-TECNICOS.md#L298) · [FRE-02](06-DEBITOS-TECNICOS.md#L307) · [FRE-05](06-DEBITOS-TECNICOS.md#L334) |
| **T19** · M09 | API · BD · EXT · WEB | Variar CEP equivalente com máscara e destino realmente diferente. Repetir com itens alterados, cotação ausente, nenhuma oferta, ofertas filtradas, gratuidade legítima e falha remota. Selecionar uma oferta vigente, consultar novamente em SELECTED e reabrir o checkout. Registrar a recusa prevista na V1 e conferir a retomada na V2 conforme a política aprovada. Comparar a transportadora e o serviço da resposta com a tela. Conferir ausência de detalhes internos e estado após erro em nova transação. Aplicar Q08. Falha não autoriza frete grátis. | [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125) · [RNF-DAD-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L44) · [RNF-INT-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L58) · [RNF-OBS-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L111) · [FRE-03](06-DEBITOS-TECNICOS.md#L316) · [FRE-04](06-DEBITOS-TECNICOS.md#L325) · [FRE-06](06-DEBITOS-TECNICOS.md#L343) · [FRE-07](06-DEBITOS-TECNICOS.md#L352) · [INT-05](06-DEBITOS-TECNICOS.md#L636) |

### Pedidos, estoque e pagamentos

| Caso e frente | Níveis | Ensaio e resultado esperado | RNF e achados |
| --- | --- | --- | --- |
| **T20** · M10 | BD · API | Concorrer na conversão de C e na alteração de uma quantidade. Verificar pedido coerente com a revisão válida ou recusa para nova revisão. Falha entre gravações não deixa pedido órfão nem carrinho convertido sem compra. A rota legada, enquanto existir, deve responder com o erro documentado, sem gravação. Comparar o caminho usado pela loja com a rota aceita pela API. | [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125) · [RNF-DAD-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L43) · [RNF-DAD-006](05-REQUISITOS-NAO-FUNCIONAIS.md#L46) · [CAR-01](06-DEBITOS-TECNICOS.md#L363) · [EST-01](06-DEBITOS-TECNICOS.md#L260) · [API-07](06-DEBITOS-TECNICOS.md#L493) |
| **T21** · M11 | API · BD · EXT | Usar notificação sintética válida e variantes sem validação de origem, com referência desconhecida, ambígua, valor, moeda ou estado divergente. Nenhuma divergência confirma pedido ou baixa estoque. Separar o teste da unicidade no banco da identificação de colisões em base legada. | [RNF-DAD-007](05-REQUISITOS-NAO-FUNCIONAIS.md#L47) · [PAG-05](06-DEBITOS-TECNICOS.md#L222) · [PAG-06](06-DEBITOS-TECNICOS.md#L231) · [DAD-04](06-DEBITOS-TECNICOS.md#L551) |
| **T22** · M11 | BD · EXT | Executar as disputas de aprovação, última unidade e ajuste administrativo. Contar por pedido os efeitos persistidos e os avisos, inclusive quando o saldo final isolado não distinguir duas gravações concorrentes. | [RNF-DAD-005](05-REQUISITOS-NAO-FUNCIONAIS.md#L45) · [RNF-DAD-006](05-REQUISITOS-NAO-FUNCIONAIS.md#L46) · [PAG-03](06-DEBITOS-TECNICOS.md#L204) · [EST-02](06-DEBITOS-TECNICOS.md#L269) |
| **T23** · M11, M16 | API · BD · EXT | Falhar antes de registrar o recebimento, após o registro e durante a baixa do segundo item. Comparar resposta HTTP, tentativa externa, situação recuperável, saldos e alertas. Nenhuma falha desaparece atrás de sucesso sem registro. Reprocessar e provar que os efeitos anteriores não se repetem. | [RNF-INT-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L59) · [RNF-OBS-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L110) · [RNF-OBS-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L113) · [PAG-01](06-DEBITOS-TECNICOS.md#L186) · [PAG-04](06-DEBITOS-TECNICOS.md#L213) |
| **T24** · M12 | API · BD · EXT | Interromper entre pedido, pagamento, preferência externa e resposta local. Simular recusa, cancelamento, expiração e aprovação tardia em sequências distintas. Identificar a tentativa original antes de repetir a operação. Q10 define retomada e novas tentativas. Repetir a aprovação tardia e verificar que baixa, confirmação e aviso não se duplicam para a mesma compra. | [RNF-DAD-005](05-REQUISITOS-NAO-FUNCIONAIS.md#L45) · [RNF-INT-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L57) · [RNF-INT-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L59) · [PAG-02](06-DEBITOS-TECNICOS.md#L195) · [PAG-07](06-DEBITOS-TECNICOS.md#L240) · [PAG-08](06-DEBITOS-TECNICOS.md#L249) |
| **T25** · M12 | WEB · EXT | Atrasar uma resposta além do intervalo de atualização, trocar de pedido, sair e retornar. Medir chamadas em curso por recurso. No máximo uma por tela e recurso. A tela indica desatualização e descarta respostas antigas após mudança de contexto. | [RNF-DES-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L87) · [RNF-ACE-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L98) · [UX-03](06-DEBITOS-TECNICOS.md#L580) · [UX-04](06-DEBITOS-TECNICOS.md#L589) |

### Interface, documentos e imagens

| Caso e frente | Níveis | Ensaio e resultado esperado | RNF e achados |
| --- | --- | --- | --- |
| **T26** · M13 | WEB · MAN | Percorrer menu, cadastro, destino, frete, diálogo, upload e painel por teclado. Conferir estado expandido, foco, Escape e retorno ao controle. Com leitor de tela, conferir erros e mudanças de total e pagamento. A 320 pixels CSS e com ampliação, ações verticais continuam acessíveis. Avaliar tabelas separadamente. | [RNF-ACE-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L97) · [RNF-ACE-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L98) · [RNF-ACE-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L99) · [UX-01](06-DEBITOS-TECNICOS.md#L562) · [UX-02](06-DEBITOS-TECNICOS.md#L571) |
| **T27** · M14 | BD · API · EXT | Comparar a view com os PDFs servidos pelo artefato empacotado. Usar complemento longo, ausente, vários itens e edição posterior do perfil. Conferir texto e recorte visual da etiqueta, itens do sub-relatório e versão dos modelos compilados. Repetir o empacotamento da mesma revisão e comparar os documentos gerados. | [RNF-MAN-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L123) · [RNF-MAN-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L124) · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125) · [INT-02](06-DEBITOS-TECNICOS.md#L609) · [INT-04](06-DEBITOS-TECNICOS.md#L627) |
| **T28** · M14 | BD · API · WEB | Montar pedidos criados e pagos em datas distintas, cancelados e pendentes. Incluir eventos antes e depois da janela e líder inativo. Recalcular rankings fora da consulta produtiva, conferir títulos, período e limite e medir SQL conforme Q11 e P07. | [RNF-MAN-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L126) · [RNF-DES-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L86) · [ADM-01](06-DEBITOS-TECNICOS.md#L504) · [ADM-02](06-DEBITOS-TECNICOS.md#L513) · [DAD-03](06-DEBITOS-TECNICOS.md#L542) |
| **T29** · M15 | API · EXT | Com arquivos sintéticos, variar formato, conteúdo não decodificável, bytes, dimensões e pixels nos limites de P06. Verificar recusa sem publicação, leitura da capa publicada e escrita restrita à administração. Conferir ausência de credenciais no navegador. | [RNF-IMG-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L72) · [RNF-IMG-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L74) · [CAT-03](06-DEBITOS-TECNICOS.md#L428) |
| **T30** · M15 | BD · WEB · EXT | Falhar no envio e depois de gravar o objeto, antes de atualizar o livro. Disputar duas substituições. Conservar a capa anterior em caso de falha e uma única capa final em caso de sucesso. Verificar objetos sem vínculo, cache e preservação de URLs legadas. | [RNF-IMG-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L73) · [RNF-IMG-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L74) · [CAT-03](06-DEBITOS-TECNICOS.md#L428) |

### Operação e capacidade

| Caso e frente | Níveis | Ensaio e resultado esperado | RNF e achados |
| --- | --- | --- | --- |
| **T31** · M16 | EXT · BD | Medir espera, tentativas efetivas e conexões ocupadas com CEP, frete, pagamento, SMTP e armazenamento normais, lentos e indisponíveis. Repetir com concorrência e volumes crescentes em P07. Conferir limites P03 e operações independentes, inclusive catálogo durante falha de pagamento. Escritas repetidas não duplicam efeitos. | [RNF-DES-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L85) · [RNF-INT-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L57) · [RNF-INT-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L58) · [RNF-DES-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L84) · [INT-03](06-DEBITOS-TECNICOS.md#L618) · [ARQ-06](06-DEBITOS-TECNICOS.md#L692) |
| **T32** · M16 | BD · WEB · REV | Comparar o mesmo perfil de carga P07 em páginas pequenas e grandes. Medir SQL, linhas, tamanho da resposta, vazão e recursos. Antes de extrair contratos ou mudar consultas, congelar resultados esperados e demonstrar equivalência. Comparar a mesma regra com entradas idênticas em cada caminho de consulta afetado. Chamadas ao repositório não são contagem de SQL. | [RNF-MAN-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L126) · [RNF-DES-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L84) · [RNF-DES-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L85) · [RNF-DES-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L86) · [DAD-02](06-DEBITOS-TECNICOS.md#L533) · [ARQ-01](06-DEBITOS-TECNICOS.md#L647) |
| **T33** · M16 | EXT · MAN | Medir disponibilidade por jornada em P04. Injetar falhas controladas em webhook, aprovação local, frete, upload e SMTP. Associar cada falha a uma compra sintética quando aplicável e conferir alerta, destinatário, tempo de detecção e recuperação em P08. | [RNF-OPS-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L61) · [RNF-OBS-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L110) · [RNF-OBS-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L113) |
| **T34** · M16 | BD · EXT · MAN | Restaurar uma cópia de teste do PostgreSQL e do volume SILO em ambiente isolado. Cronometrar e comparar ponto recuperado, compras, saldos, vínculos e leitura das capas com o inventário de origem e P05. Nunca restaurar sobre a origem. | [RNF-OPS-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L62) |
| **T35** · M02, M13 | WEB · MAN | Repetir entrada, confirmação por e-mail, carrinho, entrega, pagamento, histórico e troca de capa na matriz P09. Distinguir execução manual, automação local e jornadas realmente executadas pelo fluxo de entrega. Registrar navegador, versão, dispositivo e resultado por combinação. Manter a avaliação de compatibilidade pendente até a matriz ser aprovada. | [RNF-MAN-005](05-REQUISITOS-NAO-FUNCIONAIS.md#L127) · [QA-02](06-DEBITOS-TECNICOS.md#L730) |

## Ordem de execução e evidência

Esta sequência orienta a execução futura. As frentes M01 a M16 estão no [plano de melhorias](07-PLANO-DE-MELHORIAS.md). Os registros V2-ADR são [propostas](08-DECISOES-ARQUITETURAIS.md). Quando a implementação seguir outra alternativa, preservar o resultado observável aprovado e revisar o modo de medi-lo.

| Quando | Seleção proposta e dependências | Condição de avanço |
| --- | --- | --- |
| Antes de alterar o fluxo | T01 a T03 e caracterização V1 aplicável. [V2-ADR-01](08-DECISOES-ARQUITETURAIS.md#L25), [V2-ADR-03](08-DECISOES-ARQUITETURAIS.md#L59) e [V2-ADR-15](08-DECISOES-ARQUITETURAIS.md#L276). | Identificar falhas preexistentes, configurações e ambiente reproduzível. Tratar a exposição de material sensível em privado antes de distribuir artefatos. |
| Em cada mudança de conta ou autorização | RF-CLI, RF-END, RF-PAI, RF-ADM-001 a RF-ADM-003, T04 a T12 e T26. [V2-ADR-02](08-DECISOES-ARQUITETURAIS.md#L35), [V2-ADR-03](08-DECISOES-ARQUITETURAIS.md#L59), [V2-ADR-04](08-DECISOES-ARQUITETURAIS.md#L75), [V2-ADR-05](08-DECISOES-ARQUITETURAIS.md#L89), [V2-ADR-06](08-DECISOES-ARQUITETURAIS.md#L101), [V2-ADR-07](08-DECISOES-ARQUITETURAIS.md#L123) e [V2-ADR-12](08-DECISOES-ARQUITETURAIS.md#L213). | Bloquear a liberação do fluxo se houver acesso alheio, sessão reativada indevidamente ou vínculo histórico incorreto. |
| Em cada mudança de loja e checkout | RF-CAT, RF-CAR, RF-CHK, RF-ADM-004 e T13 a T20. [V2-ADR-07](08-DECISOES-ARQUITETURAIS.md#L123), [V2-ADR-08](08-DECISOES-ARQUITETURAIS.md#L135), [V2-ADR-09](08-DECISOES-ARQUITETURAIS.md#L147) e [V2-ADR-14](08-DECISOES-ARQUITETURAIS.md#L258). | Revalidar saldo, frete, total, persistência do carrinho e conversão única. Incluir a matriz de acesso no fechamento. |
| Em cada mudança financeira ou de envio | RF-PAG, RF-MSG, T11 e T21 a T25. [V2-ADR-10](08-DECISOES-ARQUITETURAIS.md#L159), [V2-ADR-11](08-DECISOES-ARQUITETURAIS.md#L171), [V2-ADR-12](08-DECISOES-ARQUITETURAIS.md#L213). | Conciliar evento e tentativa antes de repetir. Não liberar com baixa duplicada, pagamento sem caminho de recuperação ou aviso de sucesso após falha. |
| Ao alterar documentos, indicadores ou capas | RF-ADM-005, RF-ADM-006, RF-IMG e T26 a T30. [V2-ADR-13](08-DECISOES-ARQUITETURAIS.md#L235) e [V2-ADR-14](08-DECISOES-ARQUITETURAIS.md#L258). | Preservar histórico, acesso administrativo e capa anterior em caso de falha. |
| Antes da entrega integrada | Repetir a seleção crítica abaixo, os cenários afetados e T31 a T35. [V2-ADR-01](08-DECISOES-ARQUITETURAIS.md#L25) e [V2-ADR-15](08-DECISOES-ARQUITETURAIS.md#L276). | Confrontar resultados com a revisão de referência e metas aprovadas. Documentar riscos residuais, recuperação e critérios ainda pendentes. |

**Seleção crítica de ponta a ponta**

1. Visitante monta C, cadastra-se, entra no painel antes de confirmar o e-mail e retorna ao carrinho. A tentativa prematura de compra é negada. Após confirmação, completa o cadastro com um endereço equivalente a X e informa outro destino equivalente a Y para a própria conta. Simular PAC a R$ 12 para esse destino, recalcular, revisar e criar o pedido. Verificar o aviso de criação, o pagamento de R$ 87, a aprovação repetida, o saldo, o aviso de aprovação e o histórico.
2. B não acessa a compra de A. Bloquear A com duas sessões abertas, conferir atendimento e PDFs, desbloquear e exigir novo login. Usar um pedido de A entregue em X. Alterar X no perfil e confirmar que o destino histórico permanece intacto.
3. Interromper a compra após a conversão e retomar pelo painel. Repetir com resposta financeira perdida e com disputa pela última unidade. Conferir estado local, simulador, saldos e mensagens antes de qualquer nova tentativa.
4. No cadastro administrativo, criar livro com capa, simular falha na troca e verificar as três telas. Concluir troca, remover a imagem e conferir a capa padrão e o livro antigo com URL válida.

**Decisões pendentes** — manter [Q01 a Q11](04-REGRAS-DE-NEGOCIO.md#decisões-em-aberto) e [P01 a P09](05-REQUISITOS-NAO-FUNCIONAIS.md#parâmetros-em-aberto) associados aos cenários. Se faltar decisão, executar futuramente apenas a parte verificável e registrar a variante afetada como pendente. Por exemplo, a proibição de dupla baixa pode ser verificada antes de decidir a política de reserva. A solução comercial para a segunda aprovação depende de Q09.

### Registro de resultado para 00.11

| Campo | Conteúdo esperado por execução |
| --- | --- |
| Identificação | ID funcional com CA ou ID técnico com variante, frente, revisão, ambiente, data e responsável. |
| Preparação | Atores, conjunto sintético, condições iniciais, versões, simulações, parâmetros aprovados e dependências. |
| Comparação | Resultado esperado, observado, estado anterior e posterior, efeitos externos, quantidade de ocorrências e ordem relevante. |
| Evidência | Referência a relatório ou captura sanitizada. Não incluir credenciais, tokens, links privados, dados pessoais ou corpos integrais de mensagens. |
| Situação | Não executado, aprovado, reprovado, bloqueado, pendente de decisão ou não aplicável com justificativa. Registrar falha, impacto e próxima verificação. |

Ao repetir um teste, preservar o resultado original e registrar o motivo da repetição e a revisão usada. Um teste instável não deve ser aprovado apenas por ter passado em nova tentativa.

**Limites desta etapa** — o inventário e a rastreabilidade foram conferidos por leitura. Os roteiros são propostas para execução futura. Não foram criados testes executáveis, instaladas ferramentas, executadas suítes, iniciados serviços, aplicadas migrations ou feitas chamadas operacionais. A consulta documental usa as APIs do Spring Framework 6.2.15 e a série 6.5 do Spring Security. A página de referência geral do MockMvc não estava acessível e foi conferido o fonte oficial do patch. O provedor real, a automação do navegador e as versões efetivas dos serviços novos ainda exigem validação.

**Próxima etapa** — 00.10, organizar o roadmap com dependências e critérios de saída. O planejamento continua com 00.11 e 00.12. Avisar o responsável antes da primeira implementação.

[me]: https://docs.melhorenvio.com.br/reference/calculo-de-fretes-por-produtos
[junit]: https://docs.junit.org/5.12.2/user-guide/
[mvc]: https://raw.githubusercontent.com/spring-projects/spring-framework/v6.2.15/spring-test/src/main/java/org/springframework/test/web/servlet/MockMvc.java
[sec]: https://docs.spring.io/spring-security/reference/6.5/servlet/test/mockmvc/csrf.html
[mail]: https://mailpit.axllent.org/docs/api-v1/
[silo]: https://github.com/pgsty/silo/releases/tag/RELEASE.2026-12-16T00-00-00Z
[owasp]: https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html
[pg]: https://www.postgresql.org/docs/17/transaction-iso.html
[tx]: https://docs.spring.io/spring-framework/docs/6.2.15/javadoc-api/org/springframework/transaction/annotation/Transactional.html
[testtx]: https://docs.spring.io/spring-framework/docs/6.2.15/javadoc-api/org/springframework/test/context/transaction/TransactionalTestExecutionListener.html
[mp]: https://www.mercadopago.com.br/developers/pt/docs/checkout-pro-preferences/payment-notifications
[disc]: https://www.w3.org/WAI/ARIA/apg/patterns/disclosure/
[dialog]: https://www.w3.org/WAI/ARIA/apg/patterns/dialog-modal/
