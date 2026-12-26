# 06 · Catálogo de débitos técnicos da Livraria Tunoda

[Índice da V2](README.md) · Etapa 00.06 · 24/12/2026 · Revisão conferida `46e1ae4`

**A primeira providência é tratar SEG-01 em ambiente privado.** O material sensível versionado exige triagem imediata. A inclusão no histórico está confirmada. Validade das credenciais, alcance da exposição e eventual uso por terceiros permanecem desconhecidos. Nenhum valor é reproduzido aqui.

O catálogo reúne **74 registros em 13 áreas**. São 26 problemas confirmados por inspeção, 32 riscos potenciais, oito informações pendentes de validação, seis oportunidades de melhoria e duas decisões arquiteturais. Um registro pode descrever o mesmo fluxo sob uma condição diferente. As contagens não correspondem a incidentes, tarefas ou estimativas de prazo.

## Como usar na próxima etapa

| Frente | Registros que precisam ser lidos juntos | O que preservar ou decidir |
| --- | --- | --- |
| Contenção e acesso | SEG-01, SEG-02, SEG-04, SEG-06 a SEG-08 | Tratar o material sensível. Delimitar as leituras e operações financeiras antes de expor um histórico ao cliente. Preservar o acesso administrativo e o retorno ao pedido. |
| Conta e sessão | SEG-03, SEG-05, SEG-09, SEG-10, SEG-12 a SEG-14, CAR-02, QA-03 | O cliente pode entrar no painel antes da confirmação de e-mail. Exigir confirmação ao finalizar a compra. Preservar o carrinho na identificação sem compartilhar dados privados entre contas. |
| Conversão e entrega | API-01, CAR-01 a CAR-05, FRE-01 a FRE-07, EST-01 | Confirmar o total e a cotação para o endereço escolhido, inclusive quando for o cadastral. Proteger contra conclusão duplicada. |
| Pagamento e estoque | PAG-01 a PAG-08, EST-01 e EST-02, DAD-04, INT-01 | Distinguir repetição da mesma aprovação, duas compras distintas e aprovação sem saldo. Conferir baixa, pedido, pagamento e aviso em conjunto. |
| Operação e evolução | CAT-01 a CAT-03, ADM-01 e ADM-02, INT-02 a INT-05, ARQ-08, QA-01 e QA-02 | Manter acervo e PDFs legados. Validar a entrega dos e-mails no Mailpit e a transição de capas para SILO em etapas futuras. |

A numeração do [diagnóstico](01-DIAGNOSTICO-V1.md) foi preservada. O [escopo](02-ESCOPO-V2.md) e os [requisitos funcionais](03-REQUISITOS-FUNCIONAIS.md) delimitam a evolução. As referências Q remetem às [decisões de negócio em aberto](04-REGRAS-DE-NEGOCIO.md#decisões-em-aberto) e as referências P aos [parâmetros de qualidade](05-REQUISITOS-NAO-FUNCIONAIS.md#parâmetros-em-aberto). Cada registro aponta para um critério de qualidade principal. As abordagens são propostas para discussão em 00.07.

## O que mudou desde o diagnóstico

O documento 01 retrata `b23afd4`. Os links abaixo acompanham a árvore em que o leitor abrir este documento. Para reproduzir a numeração de linhas, consultar os mesmos caminhos em `46e1ae4`.

- **Frete.** Em `b23afd4`, a resposta vazia podia devolver a própria cotação. O [caso de uso](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CalculateShippingUseCase.java#L57) repassava uma visão da lista ao [método que limpa a coleção antes de copiar](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuote.java#L105). Em `46e1ae4`, o [adaptador](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/melhorenvio/MelhorEnvioShippingCalculator.java#L39) rejeita o resultado sem opções permitidas. Há [dois testes do filtro](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/melhorenvio/MelhorEnvioShippingCalculatorTest.java#L51). O caminho antigo foi retirado da lista de problemas vigentes. Ainda cabe verificar a resposta vazia original e a persistência após erro em FRE-06.
- **CI e dependências.** O [fluxo de deploy](../../.github/workflows/deploy.yml#L35) contém verificações antes de publicar as imagens. O [empacotamento isolado da API](../../backend/Dockerfile#L19) pula testes. O lockfile npm atual difere do diagnóstico. Ver ARQ-08 e QA-02.
- **Autenticação.** A [criação de cookies](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/service/CookieService.java#L44) já usa nomes calculados conforme a configuração. O [middleware](../../frontend/src/middleware.ts#L38) procura as duas variantes do cookie de acesso. É preciso conferir o comportamento por perfil e navegador antes de atribuir uma falha ao prefixo.
- **Testes.** Há 19 fontes Java de teste e 184 ocorrências de `@Test` na revisão atual. São contagens de fonte, sem resultado de execução ou percentual de cobertura.

## Critérios de leitura

- **Evidência e confiança.** Alta para diferenças verificáveis no código, decisões observadas e oportunidades concretas. Média para hipóteses de impacto ou políticas por confirmar. Uma condição observada no código não comprova ocorrência em produção.
- **Prioridade.** Crítica exige atenção imediata. Alta envolve segurança, integridade ou continuidade de uma jornada essencial. Média dificulta a evolução ou afeta parte de um fluxo. Baixa admite correção pontual. Opcional depende da evolução escolhida. A classificação de CAT-03 refere-se à dívida da V1. O upload no SILO permanece no escopo aprovado.
- **Complexidade estimada.** Pequena indica mudança localizada. Média envolve mais de uma camada, migração limitada ou validação de integração. Grande envolve coordenação entre sistemas, histórico, concorrência ou políticas de recuperação.
- **Risco de regressão da mudança.** Alto quando uma alteração pode afetar acesso, histórico, compra, saldo ou integração financeira. Médio quando afeta um fluxo delimitado, vários consumidores ou um contrato compartilhado. Baixo quando a mudança é local e tem poucos consumidores. O campo de verificação identifica o comportamento a conservar.

## Índice por categoria

| Área | Crítica | Alta | Média | Baixa | Opcional | Total |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| [SEG · Segurança e sessão](#segurança-e-sessão) | 1 | 11 | 2 | 0 | 0 | 14 |
| [PAG · Pagamentos e conciliação](#pagamentos-e-conciliação) | 0 | 7 | 1 | 0 | 0 | 8 |
| [EST · Estoque](#estoque) | 0 | 2 | 2 | 0 | 0 | 4 |
| [FRE · Frete](#frete) | 0 | 4 | 2 | 1 | 0 | 7 |
| [CAR · Carrinho e checkout](#carrinho-e-checkout) | 0 | 2 | 3 | 0 | 0 | 5 |
| [CAT · Autores e capas](#autores-e-capas) | 0 | 0 | 2 | 0 | 1 | 3 |
| [API · Contratos HTTP e catálogo](#contratos-http-e-catálogo) | 0 | 1 | 5 | 1 | 0 | 7 |
| [ADM · Indicadores administrativos](#indicadores-administrativos) | 0 | 0 | 2 | 0 | 0 | 2 |
| [DAD · Persistência e consultas](#persistência-e-consultas) | 0 | 0 | 4 | 0 | 0 | 4 |
| [UX · Acessibilidade e atualização da interface](#acessibilidade-e-atualização-da-interface) | 0 | 0 | 4 | 0 | 0 | 4 |
| [INT · Integrações e relatórios](#integrações-e-relatórios) | 0 | 1 | 3 | 1 | 0 | 5 |
| [ARQ · Arquitetura e manutenção](#arquitetura-e-manutenção) | 0 | 0 | 5 | 2 | 1 | 8 |
| [QA · Testes e entrega](#testes-e-entrega) | 0 | 2 | 1 | 0 | 0 | 3 |
| **Total** | 1 | 30 | 36 | 5 | 2 | 74 |

## Segurança e sessão

### SEG-01 · Material sensível no histórico do Git

**Problema confirmado** · Prioridade **CRÍTICA** · Complexidade grande · Risco de regressão alto · Confiança alta · [RNF-SEG-007](05-REQUISITOS-NAO-FUNCIONAIS.md#L30)

- **Evidência** — A árvore versionada de `46e1ae4` inclui `backend/.env`. O arquivo foi alterado após o diagnóstico. Não se reproduzem valores ou diferenças.
- **Impacto e risco** — Quem tem acesso à revisão pode obter o conteúdo. Vigência, uso indevido e alcance da distribuição são desconhecidos.
- **Abordagem e verificação** — Restringir a circulação, inventariar as credenciais afetadas em ambiente privado e coordenar [revogação e rotação][secret]. Verificar referências de CI e implantação antes da troca. Retirada do rastreamento e eventual saneamento do histórico exigem ações separadas e autorizadas.
- **Fontes** — `backend/.env` (índice e histórico do Git, sem link ou conteúdo)

### SEG-02 · Detalhe do pedido acessível sem comprovação de titularidade

**Problema confirmado** · Prioridade **ALTA** · Complexidade grande · Risco de regressão alto · Confiança alta · [RNF-SEG-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L24)

- **Evidência** — A leitura por ID é pública e devolve contato e endereço. A validação de e-mail em `lookup` pertence a outra chamada. Confirmação e administração usam a mesma leitura.
- **Impacto e risco** — Não há controle por comprador nesse caminho. Restringi-lo sem tratar os dois consumidores pode interromper a volta do pagamento e o atendimento.
- **Abordagem e verificação** — Aplicar autorização no servidor e definir Q04 antes de vincular históricos. Conferir titular, segunda conta, visitante, administrador e retorno sem sessão, incluindo pedido sem titular.
- **Fontes** — [`SecurityConfiguration:67`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/config/SecurityConfiguration.java#L67) · [`OrderController:26`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/OrderController.java#L26) · [`GetOrderUseCase:20`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetOrderUseCase.java#L20) · [`OrderLookupUseCase:22`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/OrderLookupUseCase.java#L22) · [`OrderResponse:21`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/OrderResponse.java#L21) · [`orderService.ts:31`](../../frontend/src/services/orderService.ts#L31) · [`pedido/[id]/confirmacao:79`](../../frontend/src/app/pedido/%5Bid%5D/confirmacao/page.tsx#L79) · [`admin/orders/[id]:33`](../../frontend/src/app/admin/orders/%5Bid%5D/page.tsx#L33)

### SEG-03 · Revogação coletiva sujeita a reversão

**Risco potencial** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança média · [RNF-SEG-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L25)

- **Evidência** — Ao reconhecer reutilização, `execute` revoga sessões e lança uma exceção não verificada na mesma transação.
- **Impacto e risco** — A mensagem afirma encerramento geral. Pela [regra de rollback][tx], as gravações podem ser desfeitas e outras sessões permanecerem renováveis.
- **Abordagem e verificação** — Separar o resultado da revogação da resposta de erro. Consultar as sessões em outra transação após a falha e conferir uma conta de controle.
- **Fontes** — [`RefreshTokenUseCase:53`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/RefreshTokenUseCase.java#L53) · [`RefreshTokenUseCase:74`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/RefreshTokenUseCase.java#L74) · [`RefreshTokenJpaRepository:27`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/repository/RefreshTokenJpaRepository.java#L27) · [`BusinessException:3`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/exception/BusinessException.java#L3)

### SEG-04 · Operações de pagamento sem verificação do titular

**Problema confirmado** · Prioridade **ALTA** · Complexidade grande · Risco de regressão alto · Confiança alta · [RNF-SEG-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L24)

- **Evidência** — Os caminhos de criação, consulta e processamento são públicos. Os casos recebem identificadores sem uma identidade de comprador para comparação.
- **Impacto e risco** — A autorização do detalhe isoladamente deixaria operações financeiras sem o mesmo limite de acesso.
- **Abordagem e verificação** — Verificar o vínculo pagamento → pedido → titular em cada operação. Garantir que uma recusa não grave tentativa nem invoque o provedor. Tratar o webhook separadamente.
- **Fontes** — [`SecurityConfiguration:67`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/config/SecurityConfiguration.java#L67) · [`OrderController:32`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/OrderController.java#L32) · [`PaymentController:19`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/PaymentController.java#L19) · [`CreatePaymentUseCase:33`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CreatePaymentUseCase.java#L33) · [`ProcessPaymentUseCase:39`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessPaymentUseCase.java#L39) · [`GetPaymentUseCase:26`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetPaymentUseCase.java#L26)

### SEG-05 · Autenticação por cookie com proteção CSRF do Spring desligada

**Risco potencial** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança média · [RNF-SEG-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L27)

- **Evidência** — O filtro aceita cookie e a cadeia desativa CSRF. A revisão de cookies e CORS em `c887135` preservou essa combinação.
- **Impacto e risco** — A proteção efetiva depende das origens, dos atributos do cookie e das verificações adicionais. Não foi demonstrada uma operação indevida.
- **Abordagem e verificação** — Definir [proteção CSRF para a aplicação web][csrf] e exercitar alterações com e sem a prova esperada, por perfil. Preservar notificações assinadas e login local.
- **Fontes** — [`SecurityConfiguration:47`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/config/SecurityConfiguration.java#L47) · [`JwtAuthenticationFilter:52`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/security/JwtAuthenticationFilter.java#L52) · [`CookieService:44`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/service/CookieService.java#L44) · [`api-client.ts:30`](../../frontend/src/lib/api-client.ts#L30)

### SEG-06 · Tokens também retornam no corpo HTTP

**Problema confirmado** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança alta · [RNF-SEG-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L27)

- **Evidência** — Login e renovação configuram cookies e retornam o mesmo DTO com os dois tokens.
- **Impacto e risco** — O corpo oferece outro meio de leitura ao cliente HTTP. A restrição [HttpOnly][sess] vale para os cookies. Não há evidência de captura.
- **Abordagem e verificação** — Inventariar consumidores do corpo. Limitar a resposta do navegador aos campos necessários e verificar login, renovação e compatibilidade de outros clientes.
- **Fontes** — [`AuthController:52`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/AuthController.java#L52) · [`AuthController:89`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/AuthController.java#L89) · [`AuthenticationResponse:8`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/AuthenticationResponse.java#L8)

### SEG-07 · Persistência do valor original junto ao hash

**Problema confirmado** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança alta · [RNF-SEG-007](05-REQUISITOS-NAO-FUNCIONAIS.md#L30)

- **Evidência** — A rotação passa o valor original e o hash ao modelo. A entidade mantém as duas colunas e o mapeador lê ambas.
- **Impacto e risco** — O dado reutilizável permanece representado na persistência e pode atingir cópias de segurança. O conteúdo do banco não foi consultado.
- **Abordagem e verificação** — Planejar transição para apenas o verificador persistido. Ensaiar migração com sessões antigas, emissão, rotação, reutilização e logout.
- **Fontes** — [`RefreshTokenUseCase:113`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/RefreshTokenUseCase.java#L113) · [`RefreshTokenEntity:29`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/entity/RefreshTokenEntity.java#L29) · [`RefreshTokenMapper:21`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/mapper/RefreshTokenMapper.java#L21) · [`RefreshTokenRepositoryAdapter:27`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/adapter/RefreshTokenRepositoryAdapter.java#L27) · [`V22__add-token-hash-to-refresh-tokens.sql:1`](../../backend/src/main/resources/db/migration/V22__add-token-hash-to-refresh-tokens.sql#L1)

### SEG-08 · Diagnóstico de frete registra cabeçalhos e corpos

**Risco potencial** · Prioridade **ALTA** · Complexidade média · Risco de regressão médio · Confiança média · [RNF-OBS-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L111)

- **Evidência** — O cliente configura autorização e instala um interceptor que, em DEBUG, registra cabeçalhos e conteúdo de requisição e resposta.
- **Impacto e risco** — Dados de autenticação e entrega podem alcançar os logs conforme configuração e ordem de montagem. Não se inspecionaram logs reais.
- **Abordagem e verificação** — Aplicar uma [lista de campos seguros][logs] e conferir com marcadores sintéticos nos dois sentidos, inclusive em erros.
- **Fontes** — [`MelhorEnvioRestTemplateConfig:32`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/melhorenvio/config/MelhorEnvioRestTemplateConfig.java#L32) · [`MelhorEnvioLoggingInterceptor:43`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/melhorenvio/config/MelhorEnvioLoggingInterceptor.java#L43) · [`MelhorEnvioLoggingInterceptor:58`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/melhorenvio/config/MelhorEnvioLoggingInterceptor.java#L58)

### SEG-09 · Encerramento de sessão e JWT já emitido

**Risco potencial** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança média · [RNF-SEG-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L25)

- **Evidência** — A saída revoga a renovação. O filtro monta a autenticação com os dados do JWT sem consultar o bloqueio da conta nesse ponto.
- **Impacto e risco** — O token de acesso pode continuar válido até expirar. A política da V2 requer efeito na próxima operação protegida.
- **Abordagem e verificação** — Escolher como verificar a situação da sessão e da conta. Testar duas sessões, saída individual, bloqueio, desbloqueio e conta de controle.
- **Fontes** — [`RevokeTokenUseCase:65`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/RevokeTokenUseCase.java#L65) · [`JwtAuthenticationFilter:67`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/security/JwtAuthenticationFilter.java#L67) · [`JwtAuthenticationFilter:86`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/security/JwtAuthenticationFilter.java#L86) · [`RefreshTokenUseCase:98`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/RefreshTokenUseCase.java#L98)

### SEG-10 · Destino do login vem diretamente da URL

**Risco potencial** · Prioridade **ALTA** · Complexidade pequena · Risco de regressão médio · Confiança média · [RNF-SEG-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L27)

- **Evidência** — A página lê `redirect` da consulta e o passa a `router.push` após autenticação.
- **Impacto e risco** — Um destino recebido pode tirar o usuário do fluxo esperado. O [guia do Next.js][router] exige validar URLs entregues ao roteador.
- **Abordagem e verificação** — Aceitar somente rotas internas autorizadas ao papel, com destino padrão seguro. Conferir retorno ao checkout e à administração.
- **Fontes** — [`login:25`](../../frontend/src/app/login/page.tsx#L25) · [`login:143`](../../frontend/src/app/login/page.tsx#L143)

### SEG-11 · Dados editoriais interpolados em JSON-LD

**Risco potencial** · Prioridade **MÉDIA** · Complexidade pequena · Risco de regressão médio · Confiança média · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125) no consumo dos dados do catálogo. A verificação de segurança específica está em [T14](09-PLANO-DE-TESTES.md#L207).

- **Evidência** — Título, descrição e autores entram no bloco de script por `JSON.stringify` e `dangerouslySetInnerHTML`.
- **Impacto e risco** — O serializador não faz todo o escape do contexto HTML segundo o [guia de JSON-LD][jsonld]. O efeito depende do conteúdo e da renderização.
- **Abordagem e verificação** — Serializar de modo seguro para HTML e testar caracteres especiais, acentos e quebras de linha sem perder os metadados.
- **Fontes** — [`livros/[id]:137`](../../frontend/src/app/livros/%5Bid%5D/page.tsx#L137) · [`livros/[id]:256`](../../frontend/src/app/livros/%5Bid%5D/page.tsx#L256)

### SEG-12 · Troca de usuário e dados em cache

**Risco potencial** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança média · [RNF-SEG-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L26)

- **Evidência** — O logout explícito limpa o cliente de consultas. O caminho de falha de identificação chama a saída da store. As chaves de pedidos usam ID ou filtros.
- **Impacto e risco** — Com o painel, mudanças de identidade sem limpeza equivalente podem manter dados da sessão anterior. Nenhuma exposição entre clientes foi observada.
- **Abordagem e verificação** — Unificar o encerramento e isolar consultas privadas por identidade. Simular expiração, troca de conta e resposta atrasada sem apagar o carrinho público.
- **Fontes** — [`useAuth.ts:69`](../../frontend/src/hooks/useAuth.ts#L69) · [`useAuth.ts:201`](../../frontend/src/hooks/useAuth.ts#L201) · [`react-query.ts:169`](../../frontend/src/lib/react-query.ts#L169) · [`useOrders.ts:53`](../../frontend/src/hooks/useOrders.ts#L53) · [`useOrders.ts:102`](../../frontend/src/hooks/useOrders.ts#L102) · [`useAuthStore.ts:160`](../../frontend/src/store/useAuthStore.ts#L160)

### SEG-13 · Permissão do Actuator em homologação depende apenas de autenticação

**Risco potencial** · Prioridade **ALTA** · Complexidade pequena · Risco de regressão médio · Confiança média · [RNF-OBS-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L112)

- **Evidência** — Saúde é pública. Para outras rotas da cadeia, homologação exige autenticação e produção exige administrador. A V1 só define o papel administrativo.
- **Impacto e risco** — A introdução do papel de cliente amplia quem satisfaz a condição em homologação. A resposta efetiva também depende da exposição e do ambiente.
- **Abordagem e verificação** — Seguir a [distinção entre exposição e autorização](05-REQUISITOS-NAO-FUNCIONAIS.md#7-observabilidade-e-suporte). Conferir saúde, informações, métricas e Prometheus com os três atores em cada perfil, preservando as sondas.
- **Fontes** — [`ActuatorSecurityConfiguration:69`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/config/ActuatorSecurityConfiguration.java#L69) · [`ActuatorSecurityConfiguration:94`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/config/ActuatorSecurityConfiguration.java#L94) · [`application-staging.yml:55`](../../backend/src/main/resources/application-staging.yml#L55) · [`application-prod.yml:55`](../../backend/src/main/resources/application-prod.yml#L55) · [`UserRole:12`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/vo/UserRole.java#L12)

### SEG-14 · Limite de login demonstrado apenas na interface

**Informação pendente de validação** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão médio · Confiança média · [RNF-SEG-006](05-REQUISITOS-NAO-FUNCIONAIS.md#L29)

- **Evidência** — A tela contabiliza tentativas no navegador. O caso de uso verifica credenciais e bloqueio. Não se confirmou limite equivalente na API ou na borda.
- **Impacto e risco** — O limite exibido não comprova a proteção do serviço. A mesma dúvida afeta o planejamento de reenvio e recuperação.
- **Abordagem e verificação** — Inventariar controles do ambiente e decidir P01. Verificar a política do servidor em ambiente isolado, com recuperação após a janela e sem afetar contas independentes.
- **Fontes** — [`login:39`](../../frontend/src/app/login/page.tsx#L39) · [`login:121`](../../frontend/src/app/login/page.tsx#L121) · [`useRateLimit.ts:69`](../../frontend/src/hooks/useRateLimit.ts#L69) · [`LoginUseCase:56`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/LoginUseCase.java#L56)

## Pagamentos e conciliação

### PAG-01 · Falha no processamento recebe resposta de sucesso

**Problema confirmado** · Prioridade **ALTA** · Complexidade grande · Risco de regressão alto · Confiança alta · [RNF-INT-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L59)

- **Evidência** — O bloco de exceção registra o erro e devolve HTTP 200, assim como o caminho concluído.
- **Impacto e risco** — O remetente recebe a mesma confirmação nos dois casos. Uma falha local pode ficar sem recuperação automática.
- **Abordagem e verificação** — Distinguir evento ignorado, aceito com persistência e falha recuperável conforme o [contrato do provedor][mp]. Simular indisponibilidade e conferir resposta, reprocessamento e estado final.
- **Fontes** — [`WebhookController:55`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/WebhookController.java#L55) · [`WebhookController:60`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/WebhookController.java#L60) · [`ProcessMercadoPagoWebhookUseCase:116`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L116)

### PAG-02 · Pedido pendente sem caminho consistente para nova tentativa

**Problema confirmado** · Prioridade **ALTA** · Complexidade grande · Risco de regressão alto · Confiança alta · [RNF-INT-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L59)

- **Evidência** — Após recusa ou cancelamento do pagamento, o pedido continua pendente. A criação verifica pagamentos ativos, mas o pedido rejeita substituir a referência existente.
- **Impacto e risco** — Uma segunda associação no mesmo pedido falha. O painel precisa explicar o que ainda pode ser feito.
- **Abordagem e verificação** — Resolver Q10. Exercitar recusa, cancelamento, nova tentativa e aprovação tardia, preservando o histórico e impedindo cobrança duplicada.
- **Fontes** — [`CreatePaymentUseCase:37`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CreatePaymentUseCase.java#L37) · [`CreatePaymentUseCase:58`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CreatePaymentUseCase.java#L58) · [`Order:235`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Order.java#L235) · [`ProcessMercadoPagoWebhookUseCase:89`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L89)

### PAG-03 · Aprovações concorrentes podem passar pela mesma guarda

**Risco potencial** · Prioridade **ALTA** · Complexidade grande · Risco de regressão alto · Confiança média · [RNF-DAD-005](05-REQUISITOS-NAO-FUNCIONAIS.md#L45)

- **Evidência** — Há retorno antecipado para pagamento já aprovado. Leitura, verificação, baixa e gravação são etapas distintas, sem exclusão explícita nessa consulta.
- **Impacto e risco** — Duas transações podem entrar no ramo de aprovação. O risco envolve baixa, confirmação e aviso, mesmo que o estado final pareça único.
- **Abordagem e verificação** — Garantir decisão atômica por pagamento. Repetir em série e em paralelo no [PostgreSQL 17][iso], contando movimentos e mensagens além dos estados.
- **Fontes** — [`ProcessMercadoPagoWebhookUseCase:46`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L46) · [`ProcessMercadoPagoWebhookUseCase:53`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L53) · [`ProcessMercadoPagoWebhookUseCase:75`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L75) · [`PaymentJpaRepository:16`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/repository/PaymentJpaRepository.java#L16) · [`PaymentEntity:41`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/entity/PaymentEntity.java#L41)

### PAG-04 · Aprovação externa com falha de estoque sem estado local comprovado

**Risco potencial** · Prioridade **ALTA** · Complexidade grande · Risco de regressão alto · Confiança média · [RNF-INT-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L59)

- **Evidência** — O código aprova em memória, tenta baixar, expira o pedido e lança `BusinessException` antes dos salvamentos finais. O teste consulta os objetos locais.
- **Impacto e risco** — Com o [rollback padrão][tx], o pedido pode permanecer pendente apesar da aprovação externa. A asserção do teste não demonstra expiração persistida.
- **Abordagem e verificação** — Resolver Q09. Simular falha no segundo livro, consultar pagamento, pedido e saldos em nova transação e acompanhar a resolução sem repetir efeitos.
- **Fontes** — [`ProcessMercadoPagoWebhookUseCase:35`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L35) · [`ProcessMercadoPagoWebhookUseCase:80`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L80) · [`ProcessMercadoPagoWebhookUseCase:116`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L116) · [`ProcessMercadoPagoWebhookUseCaseTest:315`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCaseTest.java#L315)

### PAG-05 · Conciliação sem comparar valor e moeda

**Problema confirmado** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança alta · [RNF-DAD-007](05-REQUISITOS-NAO-FUNCIONAIS.md#L47)

- **Evidência** — O cliente consulta o pagamento externo. O DTO traz montante e moeda, mas o ramo de aprovação usa referência e estado sem confrontar esses campos com o total local.
- **Impacto e risco** — Uma divergência financeira não é barrada por esse trecho antes da baixa de estoque. Não há comprovação de divergência real.
- **Abordagem e verificação** — [Comparar pedido, valor e moeda][gateway] antes de produzir efeitos. Simular total diferente, moeda diferente e confirmação válida, com registro para suporte.
- **Fontes** — [`MercadoPagoPaymentDetails:13`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/mercadopago/dto/MercadoPagoPaymentDetails.java#L13) · [`ProcessMercadoPagoWebhookUseCase:40`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L40) · [`ProcessMercadoPagoWebhookUseCase:67`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L67)

### PAG-06 · Origem da notificação sem validação explícita na aplicação

**Problema confirmado** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança alta · [RNF-DAD-007](05-REQUISITOS-NAO-FUNCIONAIS.md#L47)

- **Evidência** — O controller público recebe evento e parâmetros sem verificar a assinatura divulgada pelo [Mercado Pago][mp]. Há consulta posterior ao provedor.
- **Impacto e risco** — A consulta confirma dados externos, mas o recebimento não distingue a origem nesse ponto. Controles de borda permanecem desconhecidos.
- **Abordagem e verificação** — Conferir a modalidade configurada e a proteção da borda. Validar a origem antes de processar, preservando eventos legítimos e descartando notificações inválidas sem efeitos.
- **Fontes** — [`SecurityConfiguration:56`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/config/SecurityConfiguration.java#L56) · [`WebhookController:31`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/WebhookController.java#L31) · [`ProcessMercadoPagoWebhookUseCase:40`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L40)

### PAG-07 · Interrupção entre pedido e pagamento

**Risco potencial** · Prioridade **ALTA** · Complexidade grande · Risco de regressão alto · Confiança média · [RNF-INT-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L59)

- **Evidência** — O checkout limpa o carrinho após criar o pedido. Criar pagamento e gerar preferência são chamadas posteriores. O processamento recusa referência externa já associada.
- **Impacto e risco** — Se a resposta se perder, o cliente pode perder o caminho para pagar uma compra existente ou tentar criá-la de novo.
- **Abordagem e verificação** — Definir retomada por pedido com Q10. Interromper após cada chamada e após criação externa antes da gravação local. Conferir uma compra e o destino correto ao recarregar.
- **Fontes** — [`checkout:354`](../../frontend/src/app/checkout/page.tsx#L354) · [`checkout:375`](../../frontend/src/app/checkout/page.tsx#L375) · [`checkout:401`](../../frontend/src/app/checkout/page.tsx#L401) · [`CreatePaymentUseCase:55`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CreatePaymentUseCase.java#L55) · [`ProcessPaymentUseCase:39`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessPaymentUseCase.java#L39) · [`ProcessPaymentUseCase:51`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessPaymentUseCase.java#L51)

### PAG-08 · Tratamento de eventos fora de ordem

**Informação pendente de validação** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão alto · Confiança média · [RNF-DAD-005](05-REQUISITOS-NAO-FUNCIONAIS.md#L45)

- **Evidência** — `approve` rejeita cancelamento e expiração anteriores, sem guarda equivalente para recusa. O webhook tem retorno antecipado para aprovação já gravada.
- **Impacto e risco** — O resultado depende da sequência recebida. A política para mudança tardia ainda não foi definida.
- **Abordagem e verificação** — Documentar em Q10 as transições autorizadas e caracterizar recusa seguida de aprovação, repetição de recusa e expiração seguida de aprovação.
- **Fontes** — [`Payment:127`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Payment.java#L127) · [`Payment:148`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Payment.java#L148) · [`Payment:176`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Payment.java#L176) · [`ProcessMercadoPagoWebhookUseCase:89`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L89)

## Estoque

### EST-01 · Validação de saldo separada da conversão e da baixa

**Risco potencial** · Prioridade **ALTA** · Complexidade grande · Risco de regressão alto · Confiança média · [RNF-DAD-006](05-REQUISITOS-NAO-FUNCIONAIS.md#L46)

- **Evidência** — A validação consulta saldo. Na conversão a checagem recebe IDs ativos. A baixa é posterior, na aprovação.
- **Impacto e risco** — O saldo pode mudar entre as etapas ou já ser insuficiente ao criar o pedido. Uma nova consulta sozinha não reserva estoque.
- **Abordagem e verificação** — Conferir saldo na conversão e decidir Q09 sobre compromisso de unidades. Disputar a última unidade em dois carrinhos e verificar a resposta dada a cada comprador.
- **Fontes** — [`AddItemToCartUseCase:35`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/AddItemToCartUseCase.java#L35) · [`ValidateCartUseCase:114`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ValidateCartUseCase.java#L114) · [`ConvertCartToOrderUseCase:66`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ConvertCartToOrderUseCase.java#L66) · [`Cart:135`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Cart.java#L135) · [`DeductStockFromOrderUseCase:61`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/DeductStockFromOrderUseCase.java#L61)

### EST-02 · Atualizações concorrentes do mesmo livro

**Risco potencial** · Prioridade **ALTA** · Complexidade grande · Risco de regressão alto · Confiança média · [RNF-DAD-006](05-REQUISITOS-NAO-FUNCIONAIS.md#L46)

- **Evidência** — O caso lê o livro, calcula o saldo e salva. Não há `@Version` na entidade nem bloqueio explícito na leitura comum.
- **Impacto e risco** — Pedidos distintos e ajuste administrativo podem sobrescrever alterações. A duplicidade de um único webhook é tratada em PAG-03.
- **Abordagem e verificação** — Comparar alternativas de atualização condicional ou sincronização no banco. Validar duas vendas distintas e uma venda simultânea a ajuste, incluindo saldo zero e falha parcial.
- **Fontes** — [`DeductStockFromOrderUseCase:51`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/DeductStockFromOrderUseCase.java#L51) · [`DeductStockFromOrderUseCase:73`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/DeductStockFromOrderUseCase.java#L73) · [`UpdateBookStockUseCase:28`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/UpdateBookStockUseCase.java#L28) · [`BookEntity:55`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/entity/BookEntity.java#L55) · [`BookJpaRepository:17`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/repository/BookJpaRepository.java#L17)

### EST-03 · Definir saldo zero depende da operação

**Problema confirmado** · Prioridade **MÉDIA** · Complexidade pequena · Risco de regressão médio · Confiança alta · [RNF-MAN-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L126)

- **Evidência** — O ajuste com `SET` passa por `@Positive`. O modelo e a edição do livro aceitam zero. A [especificação Jakarta][bean] distingue positivo de não negativo.
- **Impacto e risco** — O administrador encontra condições diferentes para definir o mesmo saldo.
- **Abordagem e verificação** — Após Q07, validar por operação. Comparar zero, uma unidade e valor negativo em edição, definição, entrada e saída, sem permitir retirada excessiva.
- **Fontes** — [`AdminBookController:82`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/AdminBookController.java#L82) · [`UpdateStockRequest:11`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/UpdateStockRequest.java#L11) · [`Book:135`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Book.java#L135) · [`UpdateBookRequest:38`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/UpdateBookRequest.java#L38)

### EST-04 · Três critérios de estoque baixo

**Informação pendente de validação** · Prioridade **MÉDIA** · Complexidade pequena · Risco de regressão médio · Confiança média · [RNF-MAN-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L126)

- **Evidência** — O filtro considera menos de dez, a listagem administrativa destaca menos de cinco e o detalhe público destaca até cinco.
- **Impacto e risco** — Um livro com cinco unidades recebe sinais distintos. Pode haver intenção de diferenciar os públicos.
- **Abordagem e verificação** — Resolver Q07 por público e validar 0, 4, 5, 9 e 10 unidades em filtro, destaque, detalhe e alertas.
- **Fontes** — [`BookJpaRepository:34`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/repository/BookJpaRepository.java#L34) · [`admin/books:216`](../../frontend/src/app/admin/books/page.tsx#L216) · [`livros/[id]:306`](../../frontend/src/app/livros/%5Bid%5D/page.tsx#L306) · [`DeductStockFromOrderUseCase:85`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/DeductStockFromOrderUseCase.java#L85)

## Frete

### FRE-01 · Opção provisória selecionável antes do cálculo

**Problema confirmado** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança alta · [RNF-DAD-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L44)

- **Evidência** — A cotação nasce com serviço provisório de preço zero. `selectOption` admite `CREATED`, e a validação do pedido exige seleção vigente sem comprovar a etapa de cálculo.
- **Impacto e risco** — O modelo permite chegar a selecionada sem um preço do Melhor Envio. O filtro de transportadoras atua apenas no cálculo.
- **Abordagem e verificação** — Exigir cálculo efetivo na seleção e na conversão. Exercitar seleção prematura, opção calculada gratuita legítima, troca de serviço e expiração.
- **Fontes** — [`CreateShippingQuoteUseCase:49`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CreateShippingQuoteUseCase.java#L49) · [`ShippingQuote:73`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuote.java#L73) · [`ShippingQuote:140`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuote.java#L140) · [`Order:170`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Order.java#L170)

### FRE-02 · Peso em gramas enviado como quilogramas

**Problema confirmado** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança alta · [RNF-DAD-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L44)

- **Evidência** — O peso conserva unidade e valor. `convertToProduct` envia o número sem converter, e o [Melhor Envio especifica kg][me]. O teste novo usa quilogramas.
- **Impacto e risco** — Para 500 g o campo recebe 500 em vez de 0,5. Preço, disponibilidade e prazo reais não foram medidos.
- **Abordagem e verificação** — Converter uma vez na fronteira do provedor. Capturar a requisição em teste e comparar 500 g com 0,5 kg e quantidades maiores que um.
- **Fontes** — [`Weight:23`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/vo/Weight.java#L23) · [`CreateShippingQuoteUseCase:75`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CreateShippingQuoteUseCase.java#L75) · [`ShippingQuoteMapper:45`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/mapper/ShippingQuoteMapper.java#L45) · [`MelhorEnvioShippingCalculator:123`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/melhorenvio/MelhorEnvioShippingCalculator.java#L123) · [`MelhorEnvioShippingCalculatorTest:88`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/melhorenvio/MelhorEnvioShippingCalculatorTest.java#L88)

### FRE-03 · Cotação sem comparação com o destino e os itens atuais

**Problema confirmado** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança alta · [RNF-DAD-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L44)

- **Evidência** — O pedido compara o ID do carrinho e a validade da seleção. Itens vêm do carrinho e destino vem do formulário, sem confronto com os dados cotados.
- **Impacto e risco** — Mudanças de CEP, livro ou quantidade podem manter um preço anterior, inclusive quando a tela conserva a seleção.
- **Abordagem e verificação** — Invalidar a seleção ao alterar dados relevantes e comparar novamente na API. Testar CEP equivalente com máscara, troca real de destino e alteração em outra aba.
- **Fontes** — [`Order:162`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Order.java#L162) · [`Order:172`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Order.java#L172) · [`ShippingQuote:140`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuote.java#L140) · [`checkout:256`](../../frontend/src/app/checkout/page.tsx#L256) · [`checkout:356`](../../frontend/src/app/checkout/page.tsx#L356)

### FRE-04 · Checkout sem cotação permitido na API

**Informação pendente de validação** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança média · [RNF-DAD-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L44)

- **Evidência** — Na ausência de ID de cotação a API cria o pedido sem frete. A tela exige cotação e seleção para prosseguir.
- **Impacto e risco** — O custo depende do caminho de entrada. A existência de modalidade gratuita ou de retirada ainda precisa de confirmação.
- **Abordagem e verificação** — Resolver Q08. Verificar ausência, campo vazio, opção expirada e eventual modalidade aprovada, sempre com total explícito.
- **Fontes** — [`CheckoutRequest:14`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/CheckoutRequest.java#L14) · [`ConvertCartToOrderUseCase:70`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ConvertCartToOrderUseCase.java#L70) · [`ConvertCartToOrderUseCase:81`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ConvertCartToOrderUseCase.java#L81) · [`checkout:342`](../../frontend/src/app/checkout/page.tsx#L342)

### FRE-05 · Preço acessado antes da validação de seleção

**Problema confirmado** · Prioridade **MÉDIA** · Complexidade pequena · Risco de regressão médio · Confiança alta · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125)

- **Evidência** — `getSelectedOption` pode retornar nulo. O argumento do log acessa `getPrice()` antes de `validateForOrder`.
- **Impacto e risco** — Uma cotação existente sem seleção pode provocar erro técnico antes da mensagem de negócio.
- **Abordagem e verificação** — Validar antes do acesso. Verificar resposta e ausência de pedido para cotação sem escolha ou sem correspondência.
- **Fontes** — [`ConvertCartToOrderUseCase:75`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ConvertCartToOrderUseCase.java#L75) · [`ShippingQuote:126`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuote.java#L126) · [`ShippingQuote:140`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuote.java#L140)

### FRE-06 · Expiração gravada dentro do fluxo que falha

**Risco potencial** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão alto · Confiança média · [RNF-DAD-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L44)

- **Evidência** — O caso salva a cotação expirada e lança exceção não verificada. O ramo de erro do cálculo também segue essa sequência.
- **Impacto e risco** — Pelo [contrato transacional][tx], a mudança pode ser desfeita. A expiração por horário continua independente do estado salvo.
- **Abordagem e verificação** — Definir se ausência de opções admite novo cálculo. Conferir em outra transação os casos de prazo vencido, falha remota e ausência de opções após o filtro.
- **Fontes** — [`CalculateShippingUseCase:35`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CalculateShippingUseCase.java#L35) · [`CalculateShippingUseCase:48`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CalculateShippingUseCase.java#L48) · [`CalculateShippingUseCase:74`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CalculateShippingUseCase.java#L74) · [`BusinessException:3`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/exception/BusinessException.java#L3)

### FRE-07 · Nome de transportadora fixo na interface

**Risco potencial** · Prioridade **BAIXA** · Complexidade pequena · Risco de regressão baixo · Confiança média · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125)

- **Evidência** — A lista de transportadoras é configurável. O cabeçalho da tela fixa Correios e as opções exibem o nome retornado.
- **Impacto e risco** — O padrão atual coincide com o título. Uma configuração diferente pode tornar a indicação contraditória.
- **Abordagem e verificação** — Usar título independente da empresa ou derivá-lo das opções. Conferir uma e várias empresas com respostas simuladas.
- **Fontes** — [`application.yml:66`](../../backend/src/main/resources/application.yml#L66) · [`MelhorEnvioShippingCalculator:73`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/melhorenvio/MelhorEnvioShippingCalculator.java#L73) · [`checkout:914`](../../frontend/src/app/checkout/page.tsx#L914) · [`checkout:962`](../../frontend/src/app/checkout/page.tsx#L962)

## Carrinho e checkout

### CAR-01 · Conversão concorrente de um mesmo carrinho

**Risco potencial** · Prioridade **ALTA** · Complexidade grande · Risco de regressão alto · Confiança média · [RNF-DAD-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L43)

- **Evidência** — A verificação do estado ocorre antes da gravação. O índice sobre `cart_id` no pedido é comum, e o carrinho não declara versão para concorrência.
- **Impacto e risco** — Duas leituras de um carrinho ativo podem produzir mais de um pedido. O efeito depende da interlevação e do banco.
- **Abordagem e verificação** — Garantir unicidade da conversão conforme RN-CHK-003. Testar duas confirmações simultâneas e repetição após perda da resposta no PostgreSQL, verificando pedidos e avisos.
- **Fontes** — [`ConvertCartToOrderUseCase:54`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ConvertCartToOrderUseCase.java#L54) · [`ConvertCartToOrderUseCase:90`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ConvertCartToOrderUseCase.java#L90) · [`CartEntity:36`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/entity/CartEntity.java#L36) · [`V4__create-table-orders.sql:12`](../../backend/src/main/resources/db/migration/V4__create-table-orders.sql#L12)

### CAR-02 · Cópia local pode prevalecer sobre resposta vazia

**Problema confirmado** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão alto · Confiança alta · [RNF-ACE-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L100)

- **Evidência** — Na inicialização, `applyCart` só roda se houver itens no servidor ou se não existirem itens locais.
- **Impacto e risco** — O navegador pode continuar exibindo uma cópia antiga após limpeza em outro contexto. A passagem por login torna a reconciliação importante.
- **Abordagem e verificação** — Definir quando há alteração local pendente e quando vale o vazio confirmado. Testar duas abas, retorno de login, falha de rede e carrinho recriado.
- **Fontes** — [`CartContext.tsx:187`](../../frontend/src/contexts/CartContext.tsx#L187) · [`CartContext.tsx:208`](../../frontend/src/contexts/CartContext.tsx#L208) · [`CartContext.tsx:220`](../../frontend/src/contexts/CartContext.tsx#L220) · [`CartContext.tsx:279`](../../frontend/src/contexts/CartContext.tsx#L279)

### CAR-03 · Falha de validação de saldo não bloqueia a continuação

**Problema confirmado** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança alta · [RNF-DAD-006](05-REQUISITOS-NAO-FUNCIONAIS.md#L46)

- **Evidência** — A tela avisa quando a consulta falha. Os bloqueios dependem da presença de um resultado inválido. O servidor confere atividade sem a mesma validação de quantidade.
- **Impacto e risco** — Uma falha deixa a compra sem evidência de saldo válido. A checagem visual perde eficácia se os dados mudarem.
- **Abordagem e verificação** — Oferecer nova consulta sem perder dados e garantir a decisão final na API junto com EST-01. Testar indisponibilidade, falta e recuperação.
- **Fontes** — [`checkout:199`](../../frontend/src/app/checkout/page.tsx#L199) · [`checkout:329`](../../frontend/src/app/checkout/page.tsx#L329) · [`checkout:347`](../../frontend/src/app/checkout/page.tsx#L347) · [`ConvertCartToOrderUseCase:66`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ConvertCartToOrderUseCase.java#L66)

### CAR-04 · Preço histórico e moeda do subtotal

**Informação pendente de validação** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão alto · Confiança média · [RNF-DAD-007](05-REQUISITOS-NAO-FUNCIONAIS.md#L47)

- **Evidência** — O carrinho soma valores e usa a moeda do primeiro item. O pedido copia preços dos itens e a tela apresenta reais.
- **Impacto e risco** — O resultado esperado para alteração de preço ou combinação de moedas não está definido. Não se confirmou catálogo com moedas distintas.
- **Abordagem e verificação** — Resolver Q06. Comparar inclusão, alteração de preço, segunda inclusão e conversão. Verificar moeda única ou rejeição explícita de combinações.
- **Fontes** — [`Cart:116`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Cart.java#L116) · [`CartItem:63`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/vo/CartItem.java#L63) · [`Order:172`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Order.java#L172) · [`UpdateBookUseCase:49`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/UpdateBookUseCase.java#L49) · [`checkout:120`](../../frontend/src/app/checkout/page.tsx#L120)

### CAR-05 · Resumo recomposto pelo navegador

**Risco potencial** · Prioridade **MÉDIA** · Complexidade pequena · Risco de regressão médio · Confiança média · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125)

- **Evidência** — Após a compra, a tela soma subtotal local e opção selecionada mesmo recebendo o total do pedido.
- **Impacto e risco** — Uma diferença de preço, arredondamento ou frete pode deixar a revisão divergente do valor a pagar.
- **Abordagem e verificação** — Conferir os valores retornados e tratar divergência antes do pagamento. Simular resposta com total diferente da prévia e conferir o valor exibido.
- **Fontes** — [`checkout:368`](../../frontend/src/app/checkout/page.tsx#L368) · [`cart.ts:99`](../../frontend/src/types/cart.ts#L99) · [`OrderResponse:12`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/OrderResponse.java#L12)

## Autores e capas

### CAT-01 · Inativação do autor com verificações diferentes

**Problema confirmado** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão médio · Confiança alta · [RNF-MAN-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L126)

- **Evidência** — A alteração específica verifica livros ativos. A edição geral recebe status sem aplicar o mesmo teste.
- **Impacto e risco** — Uma mesma mudança pode ter efeitos distintos conforme a operação escolhida, atingindo livros ainda à venda.
- **Abordagem e verificação** — Resolver Q05 e aplicar a política nos dois caminhos. Comparar autor sem livro, com livro inativo e com livro ativo.
- **Fontes** — [`ChangeAuthorStatusUseCase:47`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ChangeAuthorStatusUseCase.java#L47) · [`UpdateAuthorUseCase:31`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/UpdateAuthorUseCase.java#L31)

### CAT-02 · Reativação de livro com autores em estados diferentes

**Informação pendente de validação** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão médio · Confiança média · [RNF-MAN-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L126)

- **Evidência** — A ativação procura ao menos um autor ativo. A edição verifica todos os autores informados.
- **Impacto e risco** — Um livro com dois autores, sendo um inativo, pode passar na ativação e falhar na edição completa.
- **Abordagem e verificação** — Decidir em Q05 se as operações têm condições distintas. Testar combinações com nenhum, um e todos os autores ativos.
- **Fontes** — [`ChangeBookStatusUseCase:54`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ChangeBookStatusUseCase.java#L54) · [`CreateBookUseCase:79`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CreateBookUseCase.java#L79) · [`UpdateBookUseCase:91`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/UpdateBookUseCase.java#L91)

### CAT-03 · Dependência de URL externa para a capa

**Decisão arquitetural** · Prioridade **OPCIONAL** · Complexidade média · Risco de regressão médio · Confiança alta · [RNF-IMG-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L73)

- **Evidência** — O cadastro e a edição recebem URL opcional. A entidade armazena `photo_url` e a configuração de imagens admite padrões amplos de host HTTP e HTTPS.
- **Impacto e risco** — A disponibilidade depende da origem. Restringir [origens de imagem][image] durante a adoção do SILO pode afetar o acervo existente.
- **Abordagem e verificação** — Inventariar referências antigas antes da migração. Validar livro sem capa, leitura pública, troca malsucedida e preservação da anterior. O upload é evolução de escopo.
- **Fontes** — [`admin/books/new:547`](../../frontend/src/app/admin/books/new/page.tsx#L547) · [`admin/books/[id]/edit:566`](../../frontend/src/app/admin/books/%5Bid%5D/edit/page.tsx#L566) · [`BookEntity:34`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/entity/BookEntity.java#L34) · [`next.config.ts:50`](../../frontend/next.config.ts#L50)

## Contratos HTTP e catálogo

### API-01 · Disponibilidade e paginação ausentes no contrato público

**Problema confirmado** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança alta · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125)

- **Evidência** — A API omite `stock` e `totalPages`. O serviço retorna os dados sem adaptação. A tela condiciona a compra ao estoque positivo e paginação a mais de uma página.
- **Impacto e risco** — Sem esses campos, as comparações não habilitam essas ações na listagem. O DTO de detalhe é distinto.
- **Abordagem e verificação** — Acordar o dado de disponibilidade e calcular o total de páginas com tamanho e total ou fornecê-lo na API. Testar duas páginas, saldo zero e positivo e página final incompleta.
- **Fontes** — [`ListActiveBooksUseCase:75`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ListActiveBooksUseCase.java#L75) · [`BookCatalogResponse:6`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/BookCatalogResponse.java#L6) · [`PageResponse:5`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/PageResponse.java#L5) · [`bookService.ts:47`](../../frontend/src/services/bookService.ts#L47) · [`api.ts:57`](../../frontend/src/types/api.ts#L57) · [`livros:58`](../../frontend/src/app/livros/page.tsx#L58) · [`livros:318`](../../frontend/src/app/livros/page.tsx#L318) · [`livros:343`](../../frontend/src/app/livros/page.tsx#L343)

### API-02 · Filtro de autor aplicado depois da paginação

**Problema confirmado** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão médio · Confiança alta · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125)

- **Evidência** — A tela filtra `content` em memória por autor. A consulta pública pagina sem esse critério e devolve o total da pesquisa anterior ao filtro.
- **Impacto e risco** — Uma página pode parecer vazia mesmo havendo livros do autor em outras páginas. O total não representa o filtro.
- **Abordagem e verificação** — Filtrar antes da paginação e conferir o total com autor presente somente na segunda página, busca por título e limpeza do filtro.
- **Fontes** — [`livros:45`](../../frontend/src/app/livros/page.tsx#L45) · [`livros:61`](../../frontend/src/app/livros/page.tsx#L61) · [`PublicBookController:34`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/PublicBookController.java#L34) · [`ListActiveBooksUseCase:33`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ListActiveBooksUseCase.java#L33)

### API-03 · Ordenação por preço usa nome diferente do atributo persistente

**Problema confirmado** · Prioridade **MÉDIA** · Complexidade pequena · Risco de regressão médio · Confiança alta · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125)

- **Evidência** — O painel envia `price`. O caso passa o nome a `Sort.by`. A entidade define `priceAmount`, sem tradução nesse caminho.
- **Impacto e risco** — Há incompatibilidade com a [resolução de propriedades do Spring Data JPA][sort]. O código HTTP efetivo não foi observado.
- **Abordagem e verificação** — Mapear campos públicos permitidos para os atributos reais. Verificar preço crescente e decrescente, título, data e nome inválido.
- **Fontes** — [`admin/books:373`](../../frontend/src/app/admin/books/page.tsx#L373) · [`AdminBookController:45`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/AdminBookController.java#L45) · [`ListBooksUseCase:34`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ListBooksUseCase.java#L34) · [`ListBooksUseCase:100`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ListBooksUseCase.java#L100) · [`BookEntity:41`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/entity/BookEntity.java#L41)

### API-04 · Tratamento de erros por campo na edição de autor

**Problema confirmado** · Prioridade **MÉDIA** · Complexidade pequena · Risco de regressão médio · Confiança alta · [RNF-ACE-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L98)

- **Evidência** — Validação de campos retorna 400 com lista. Regra de negócio retorna 422 com mensagem. A tela classifica apenas 422 como validação e procura a lista diretamente no erro.
- **Impacto e risco** — A tela pode perder erros de campo ou deixar de mostrar a mensagem da regra. O login usa um extrator diferente.
- **Abordagem e verificação** — Ler o corpo HTTP de forma consistente. Testar 400 com dois campos, 422 com mensagem e ausência de resposta, com anúncio acessível.
- **Fontes** — [`GlobalExceptionHandler:68`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/exception/GlobalExceptionHandler.java#L68) · [`GlobalExceptionHandler:91`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/exception/GlobalExceptionHandler.java#L91) · [`api-client.ts:185`](../../frontend/src/lib/api-client.ts#L185) · [`api-client.ts:198`](../../frontend/src/lib/api-client.ts#L198) · [`admin/authors/[id]/edit:162`](../../frontend/src/app/admin/authors/%5Bid%5D/edit/page.tsx#L162)

### API-05 · Referências opcionais tratadas como obrigatórias

**Problema confirmado** · Prioridade **MÉDIA** · Complexidade pequena · Risco de regressão médio · Confiança alta · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125)

- **Evidência** — Antes da associação de pagamento e no caminho sem frete, há referências ausentes. O tipo da interface exige duas strings.
- **Impacto e risco** — A tipagem permite consumir identificadores inexistentes. O novo painel precisará representar pedido sem tentativa de pagamento.
- **Abordagem e verificação** — Alinhar ausência e nulidade aos dados serializados. Conferir resposta logo após a criação, sem frete e após vincular pagamento.
- **Fontes** — [`Order:113`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Order.java#L113) · [`OrderDTOMapper:25`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/mapper/OrderDTOMapper.java#L25) · [`OrderResponse:16`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/OrderResponse.java#L16) · [`order.ts:66`](../../frontend/src/types/order.ts#L66) · [`order.ts:104`](../../frontend/src/types/order.ts#L104)

### API-06 · Parâmetros de listagem sem limites explícitos no controlador

**Risco potencial** · Prioridade **MÉDIA** · Complexidade pequena · Risco de regressão médio · Confiança média · [RNF-DES-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L86)

- **Evidência** — Os parâmetros chegam a `PageRequest` e à ordenação sem uma política uniforme de tamanho máximo e campos aceitos nesses caminhos.
- **Impacto e risco** — Valores inválidos ou páginas muito grandes podem produzir erros técnicos ou carga excessiva. Não há medição de impacto.
- **Abordagem e verificação** — Definir limites conforme P07 e respostas de validação. Testar limites inferiores, superiores, direção desconhecida, filtros e ordenação estável.
- **Fontes** — [`AdminBookController:39`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/AdminBookController.java#L39) · [`PublicBookController:31`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/PublicBookController.java#L31) · [`ListBooksUseCase:35`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ListBooksUseCase.java#L35) · [`BookRepositoryAdapter:67`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/adapter/BookRepositoryAdapter.java#L67) · [`ListOrdersUseCase:24`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ListOrdersUseCase.java#L24)

### API-07 · Caminho de checkout mantido apenas para rejeição

**Oportunidade de melhoria** · Prioridade **BAIXA** · Complexidade pequena · Risco de regressão baixo · Confiança alta · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125)

- **Evidência** — A rota com ID no caminho lança exceção orientando o uso da rota com corpo. A loja já usa a segunda.
- **Impacto e risco** — Os dois caminhos ampliam a superfície de documentação e suporte. Consumidores externos ainda são desconhecidos.
- **Abordagem e verificação** — Identificar uso antes de decidir pela retirada. Garantir rejeição sem criação de pedido e preservar a rota ativa.
- **Fontes** — [`CartController:56`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/CartController.java#L56) · [`CartController:62`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/CartController.java#L62) · [`cartService.ts:234`](../../frontend/src/services/cartService.ts#L234)

## Indicadores administrativos

### ADM-01 · Critérios de venda e período no painel

**Informação pendente de validação** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão médio · Confiança média · [RNF-MAN-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L126)

- **Evidência** — Mais vendidos soma quantidades pela data de criação sem restrição de estado. Cliques e visualizações usam agregação por tipo sem janela de dias.
- **Impacto e risco** — Pedidos pendentes e cancelados podem entrar no ranking e os períodos podem diferir entre quadros.
- **Abordagem e verificação** — Definir Q11 por indicador. Comparar pedidos criados e pagos em datas distintas, cancelamentos e eventos dentro e fora da janela.
- **Fontes** — [`GetDashboardMetricsUseCase:55`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetDashboardMetricsUseCase.java#L55) · [`GetDashboardMetricsUseCase:77`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetDashboardMetricsUseCase.java#L77) · [`OrderItemJpaRepository:17`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/repository/OrderItemJpaRepository.java#L17) · [`BookMetricJpaRepository:19`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/repository/BookMetricJpaRepository.java#L19)

### ADM-02 · Limite aplicado antes de excluir livros inativos

**Risco potencial** · Prioridade **MÉDIA** · Complexidade pequena · Risco de regressão médio · Confiança média · [RNF-MAN-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L126)

- **Evidência** — Os primeiros resultados já chegam limitados. O caso descarta livros ausentes e inativos depois da classificação.
- **Impacto e risco** — O painel pode exibir menos livros ativos do que o limite, mesmo havendo outros elegíveis.
- **Abordagem e verificação** — Confirmar a expectativa de Q11. Se o limite for de ativos, filtrar antes do corte. Verificar um líder inativo e um ativo logo abaixo do limite.
- **Fontes** — [`BookMetricRepositoryAdapter:47`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/adapter/BookMetricRepositoryAdapter.java#L47) · [`GetDashboardMetricsUseCase:89`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetDashboardMetricsUseCase.java#L89) · [`GetDashboardMetricsUseCase:99`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetDashboardMetricsUseCase.java#L99)

## Persistência e consultas

### DAD-01 · Carregamento de itens durante a consulta por e-mail

**Risco potencial** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão médio · Confiança média · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125)

- **Evidência** — O lookup não declara transação. O adaptador converte o pedido após a busca e o mapeador percorre uma coleção tardia.
- **Impacto e risco** — Se o contexto de persistência estiver fechado e os itens não inicializados, pode ocorrer [falha de carregamento][lazy]. Não se comprovou falha no perfil implantado.
- **Abordagem e verificação** — Verificar o caminho com o contexto fechado após a consulta. Se o lookup permanecer após Q04, consultar apenas os campos de identificação necessários.
- **Fontes** — [`OrderLookupUseCase:33`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/OrderLookupUseCase.java#L33) · [`OrderRepositoryAdapter:32`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/adapter/OrderRepositoryAdapter.java#L32) · [`OrderMapper:16`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/mapper/OrderMapper.java#L16) · [`OrderEntity:121`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/entity/OrderEntity.java#L121)

### DAD-02 · Coleções acessadas durante a montagem de páginas

**Risco potencial** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão médio · Confiança média · [RNF-DES-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L86)

- **Evidência** — A página de pedidos mapeia itens e a de livros percorre IDs de autores. Ambas as coleções têm carregamento tardio.
- **Impacto e risco** — Há possibilidade de consultas por elemento e de respostas volumosas. O número de operações SQL é desconhecido.
- **Abordagem e verificação** — Medir páginas pequenas e grandes com os mesmos filtros. Avaliar projeção de resumo ou busca em lote se o custo crescer, mantendo totais e detalhe.
- **Fontes** — [`ListOrdersUseCase:25`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ListOrdersUseCase.java#L25) · [`OrderDTOMapper:53`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/mapper/OrderDTOMapper.java#L53) · [`OrderEntity:121`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/entity/OrderEntity.java#L121) · [`ListBooksUseCase:49`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ListBooksUseCase.java#L49) · [`BookEntity:60`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/entity/BookEntity.java#L60)

### DAD-03 · Busca de livro dentro de cada ranking

**Risco potencial** · Prioridade **MÉDIA** · Complexidade pequena · Risco de regressão médio · Confiança média · [RNF-DES-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L86)

- **Evidência** — Para cada resultado de visualização e clique, o caso chama `findById`. O limite validado chega a 50 por lista.
- **Impacto e risco** — O número de chamadas aumenta com os resultados. Cache e contexto de persistência influenciam o SQL efetivo.
- **Abordagem e verificação** — Medir chamadas e consultas com livros repetidos e distintos. Se necessário, buscar por conjunto e preservar a ordem e a política de ativos.
- **Fontes** — [`GetDashboardMetricsUseCase:40`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetDashboardMetricsUseCase.java#L40) · [`GetDashboardMetricsUseCase:94`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetDashboardMetricsUseCase.java#L94) · [`GetDashboardMetricsUseCase:116`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetDashboardMetricsUseCase.java#L116)

### DAD-04 · Consulta unitária por referência sem unicidade no esquema

**Risco potencial** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão médio · Confiança média · [RNF-DAD-007](05-REQUISITOS-NAO-FUNCIONAIS.md#L47)

- **Evidência** — A referência externa recebe o ID local, mas o índice comum não impõe [unicidade][idx]. A consulta usa [Optional][optional], que pressupõe no máximo um resultado.
- **Impacto e risco** — O fluxo regular usa IDs distintos. Dados importados ou inconsistentes podem inviabilizar a conciliação. Não se constatou duplicidade.
- **Abordagem e verificação** — Confirmar o escopo da chave e o tratamento de referências nulas. Ensaiar verificação prévia em base sintética e validar a regra antes de alterar o esquema.
- **Fontes** — [`V9__create-table-payments.sql:18`](../../backend/src/main/resources/db/migration/V9__create-table-payments.sql#L18) · [`PaymentJpaRepository:16`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/repository/PaymentJpaRepository.java#L16) · [`ProcessPaymentUseCase:55`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessPaymentUseCase.java#L55) · [`ProcessMercadoPagoWebhookUseCase:46`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L46)

## Acessibilidade e atualização da interface

### UX-01 · Menu móvel anuncia sempre fechado

**Problema confirmado** · Prioridade **MÉDIA** · Complexidade pequena · Risco de regressão baixo · Confiança alta · [RNF-ACE-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L97)

- **Evidência** — A expansão visual usa `isMenuOpen`, enquanto `aria-expanded` permanece falso.
- **Impacto e risco** — O estado informado a tecnologias assistivas diverge da apresentação quando aberto.
- **Abordagem e verificação** — Sincronizar o atributo conforme o [padrão de expansão][disclosure]. Verificar teclado, anúncio, fechamento e tabulação com menu recolhido.
- **Fontes** — [`Navigation.tsx:297`](../../frontend/src/components/layout/Navigation.tsx#L297) · [`Navigation.tsx:299`](../../frontend/src/components/layout/Navigation.tsx#L299) · [`Navigation.tsx:337`](../../frontend/src/components/layout/Navigation.tsx#L337)

### UX-02 · Foco no diálogo compartilhado

**Risco potencial** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão médio · Confiança média · [RNF-ACE-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L97)

- **Evidência** — O componente declara diálogo modal e trata Escape. Não se identificou controle explícito de entrada, contenção e retorno de foco no componente.
- **Impacto e risco** — A navegação pode alcançar o fundo ou perder o ponto de origem. Não houve teste em navegador.
- **Abordagem e verificação** — Verificar o [padrão de diálogo modal][dialog] nos usos reais com Tab, retorno, Escape, fechamento e reabertura.
- **Fontes** — [`Modal.tsx:60`](../../frontend/src/components/ui/Modal.tsx#L60) · [`Modal.tsx:162`](../../frontend/src/components/ui/Modal.tsx#L162) · [`Modal.tsx:189`](../../frontend/src/components/ui/Modal.tsx#L189)

### UX-03 · Consultas periódicas podem se sobrepor

**Risco potencial** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão médio · Confiança média · [RNF-DES-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L87)

- **Evidência** — As telas iniciam consultas assíncronas com `setInterval` e limpam o temporizador. Uma chamada já em curso pode durar mais que o intervalo.
- **Impacto e risco** — Respostas fora de ordem podem substituir estado recente ou atualizar a tela após a mudança de contexto.
- **Abordagem e verificação** — Controlar uma consulta por recurso e descartar respostas obsoletas. Simular lentidão, saída, troca de pedido e estado final.
- **Fontes** — [`checkout:445`](../../frontend/src/app/checkout/page.tsx#L445) · [`pedido/[id]/confirmacao:131`](../../frontend/src/app/pedido/%5Bid%5D/confirmacao/page.tsx#L131) · [`pedido/[id]/confirmacao:156`](../../frontend/src/app/pedido/%5Bid%5D/confirmacao/page.tsx#L156)

### UX-04 · Falha persistente de atualização sem indicação na tela

**Risco potencial** · Prioridade **MÉDIA** · Complexidade pequena · Risco de regressão médio · Confiança média · [RNF-ACE-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L98)

- **Evidência** — Os blocos de falha conservam o estado anterior sem distinguir consulta indisponível de situação inalterada.
- **Impacto e risco** — Um pagamento pode parecer pendente por falta de atualização. O comprador pode reiniciar uma compra existente.
- **Abordagem e verificação** — Indicar última atualização e recuperação quando a falha persistir. Conferir indisponibilidade, retorno da rede e aprovação sem duplicar processamento.
- **Fontes** — [`checkout:450`](../../frontend/src/app/checkout/page.tsx#L450) · [`pedido/[id]/confirmacao:115`](../../frontend/src/app/pedido/%5Bid%5D/confirmacao/page.tsx#L115) · [`pedido/[id]/confirmacao:161`](../../frontend/src/app/pedido/%5Bid%5D/confirmacao/page.tsx#L161)

## Integrações e relatórios

### INT-01 · E-mail disparado antes da confirmação da transação

**Risco potencial** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança média · [RNF-INT-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L60)

- **Evidência** — Os casos solicitam envio assíncrono durante a transação. Na aprovação a solicitação antecede inclusive as gravações finais.
- **Impacto e risco** — O aviso pode sair mesmo se a gravação falhar, ou se perder em uma interrupção do processo. Não houve envio observado.
- **Abordagem e verificação** — Associar o disparo à [confirmação da transação][event]. Decidir separadamente a necessidade de recuperação durável. Verificar rollback, SMTP indisponível e repetição com Mailpit.
- **Fontes** — [`ConvertCartToOrderUseCase:41`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ConvertCartToOrderUseCase.java#L41) · [`ConvertCartToOrderUseCase:101`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ConvertCartToOrderUseCase.java#L101) · [`SendOrderCreatedEmailUseCase:44`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/SendOrderCreatedEmailUseCase.java#L44) · [`ProcessMercadoPagoWebhookUseCase:87`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L87) · [`SendOrderApprovedEmailUseCase:44`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/SendOrderApprovedEmailUseCase.java#L44) · [`EmailDispatchService:25`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/service/EmailDispatchService.java#L25)

### INT-02 · Complemento fora das linhas impressas da etiqueta

**Risco potencial** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão médio · Confiança média · [RNF-MAN-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L124)

- **Evidência** — A view expõe o complemento separado e as duas linhas compostas não o incluem. O fonte da etiqueta usa essas linhas e CEP. O gerador lê um binário compilado.
- **Impacto e risco** — O destinatário pode ficar sem informação de unidade ou apartamento. A saída do binário precisa ser conferida.
- **Abordagem e verificação** — Gerar PDF sintético com e sem complemento e endereço longo. Conferir texto, espaço e legibilidade antes de decidir o ajuste.
- **Fontes** — [`V21__update_view_order_report_coalesce.sql:23`](../../backend/src/main/resources/db/migration/V21__update_view_order_report_coalesce.sql#L23) · [`V21__update_view_order_report_coalesce.sql:29`](../../backend/src/main/resources/db/migration/V21__update_view_order_report_coalesce.sql#L29) · [`etiqueta_envio.jrxml:35`](../../backend/src/main/resources/reports/etiqueta_envio.jrxml#L35) · [`JasperShippingLabelGenerator:28`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/report/JasperShippingLabelGenerator.java#L28)

### INT-03 · Número efetivo de tentativas e prazo total de integrações

**Informação pendente de validação** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão alto · Confiança média · [RNF-INT-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L57)

- **Evidência** — Os clientes declaram três tentativas para `RestClientException`. O cliente de pagamento encapsula a exceção. O Axios tem limite de 30 segundos.
- **Impacto e risco** — A [declaração de retry][retry] isolada não demonstra o comportamento da cadeia de exceções nem a duração percebida pelo usuário.
- **Abordagem e verificação** — Medir tentativas, duração e efeitos com falha transitória, falha definitiva e demora. Definir P03 por operação e proteger a criação de preferência contra repetição.
- **Fontes** — [`MercadoPagoClient:39`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/mercadopago/MercadoPagoClient.java#L39) · [`MercadoPagoClient:66`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/mercadopago/MercadoPagoClient.java#L66) · [`MercadoPagoClient:98`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/mercadopago/MercadoPagoClient.java#L98) · [`MelhorEnvioClient:40`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/melhorenvio/MelhorEnvioClient.java#L40) · [`api-client.ts:30`](../../frontend/src/lib/api-client.ts#L30)

### INT-04 · Correspondência entre fontes e binários Jasper

**Oportunidade de melhoria** · Prioridade **BAIXA** · Complexidade pequena · Risco de regressão baixo · Confiança alta · [RNF-MAN-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L123)

- **Evidência** — Os geradores carregam arquivos compilados no início. O repositório mantém fontes e binários e o POM não declara uma etapa de recompilação de relatórios.
- **Impacto e risco** — Uma edição do fonte pode não chegar ao documento servido. Não se constatou divergência binária.
- **Abordagem e verificação** — Registrar como reproduzir os artefatos e conferir pedido, sub-relatório e etiqueta na imagem resultante com dados sintéticos.
- **Fontes** — [`JasperOrderReportGenerator:28`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/report/JasperOrderReportGenerator.java#L28) · [`JasperShippingLabelGenerator:34`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/report/JasperShippingLabelGenerator.java#L34) · [`pedido.jrxml:1`](../../backend/src/main/resources/reports/pedido.jrxml#L1) · [`etiqueta_envio.jrxml:13`](../../backend/src/main/resources/reports/etiqueta_envio.jrxml#L13) · [`pom.xml:109`](../../backend/pom.xml#L109)

### INT-05 · Mensagem técnica de cálculo pode atravessar a API

**Risco potencial** · Prioridade **MÉDIA** · Complexidade pequena · Risco de regressão médio · Confiança média · [RNF-OBS-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L111)

- **Evidência** — O caso inclui a mensagem da exceção capturada na mensagem de negócio. O handler devolve o texto no 422. A tela apresenta um aviso genérico.
- **Impacto e risco** — Detalhes do provedor podem chegar a outros consumidores da resposta. Não se confirmou presença de dados pessoais ou credenciais em uma mensagem concreta.
- **Abordagem e verificação** — Distinguir erros de negócio previstos de falhas de transporte. Conferir resposta e logs com marcadores sintéticos e manter correlação para suporte.
- **Fontes** — [`CalculateShippingUseCase:77`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CalculateShippingUseCase.java#L77) · [`GlobalExceptionHandler:65`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/exception/GlobalExceptionHandler.java#L65) · [`GlobalExceptionHandler:70`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/exception/GlobalExceptionHandler.java#L70) · [`checkout:263`](../../frontend/src/app/checkout/page.tsx#L263)

## Arquitetura e manutenção

### ARQ-01 · Dependências diretas de infraestrutura na aplicação

**Decisão arquitetural** · Prioridade **OPCIONAL** · Complexidade média · Risco de regressão médio · Confiança alta · [RNF-MAN-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L126)

- **Evidência** — Quatorze fontes da aplicação importam infraestrutura. Há consultas JPA, propriedades de segurança e cliente de pagamento concretos.
- **Impacto e risco** — Alterações nessas dependências alcançam os casos de uso. A consulta direta pode ser adequada para leitura simples.
- **Abordagem e verificação** — Preservar consultas simples. Avaliar um contrato específico onde uma substituição, teste ou mudança de provedor justificar o custo. Comparar resultados e persistência antes e depois.
- **Fontes** — [`GetDashboardMetricsUseCase:9`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetDashboardMetricsUseCase.java#L9) · [`LoginUseCase:13`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/LoginUseCase.java#L13) · [`ProcessMercadoPagoWebhookUseCase:7`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L7)

### ARQ-02 · Respostas variam conforme a origem do mapeamento

**Risco potencial** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão médio · Confiança média · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125)

- **Evidência** — O mapeamento de livro a partir do domínio ignora as datas. O caminho de entidade as preenche. Pedidos também têm dois mapeamentos.
- **Impacto e risco** — Uma resposta de gravação e uma leitura podem ter metadados diferentes. Novos campos precisam ser examinados nos dois caminhos.
- **Abordagem e verificação** — Comparar criação, edição, listagem e detalhe com o contrato esperado. Compartilhar apenas as transformações com semântica idêntica.
- **Fontes** — [`BookDTOMapper:51`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/mapper/BookDTOMapper.java#L51) · [`BookDTOMapper:67`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/mapper/BookDTOMapper.java#L67) · [`CreateBookUseCase:70`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CreateBookUseCase.java#L70) · [`ListBooksUseCase:52`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ListBooksUseCase.java#L52) · [`OrderDTOMapper:74`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/mapper/OrderDTOMapper.java#L74)

### ARQ-03 · Múltiplas abstrações para o carrinho

**Oportunidade de melhoria** · Prioridade **BAIXA** · Complexidade média · Risco de regressão alto · Confiança alta · [RNF-ACE-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L100)

- **Evidência** — O checkout usa o contexto. Existem também hooks de consulta e uma store para carrinho. Não se identificou consumo equivalente dos dois últimos pela página.
- **Impacto e risco** — A retomada após identificação pode ser implementada no lugar errado ou duplicada.
- **Abordagem e verificação** — Mapear importações e estados persistidos antes de simplificar. Caracterizar o carrinho público e o retorno de autenticação. Evitar eliminar código apenas por semelhança.
- **Fontes** — [`CartContext.tsx:107`](../../frontend/src/contexts/CartContext.tsx#L107) · [`checkout:11`](../../frontend/src/app/checkout/page.tsx#L11) · [`useCart.ts:50`](../../frontend/src/hooks/useCart.ts#L50) · [`useCartStore.ts:187`](../../frontend/src/store/useCartStore.ts#L187)

### ARQ-04 · Validação de autores repetida

**Oportunidade de melhoria** · Prioridade **BAIXA** · Complexidade pequena · Risco de regressão baixo · Confiança alta · [RNF-MAN-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L126)

- **Evidência** — Criação e edição convertem IDs e validam existência e atividade em rotinas locais semelhantes.
- **Impacto e risco** — Uma revisão de Q05 pode alcançar apenas um dos fluxos.
- **Abordagem e verificação** — Cobrir os mesmos conjuntos de autores nos dois casos. Concentrar a parte comum se a decisão confirmar a mesma regra.
- **Fontes** — [`CreateBookUseCase:79`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CreateBookUseCase.java#L79) · [`UpdateBookUseCase:91`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/UpdateBookUseCase.java#L91)

### ARQ-05 · Checkout concentra coordenação de etapas independentes

**Oportunidade de melhoria** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão alto · Confiança alta · [RNF-ACE-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L100)

- **Evidência** — A página gerencia validação, destino, cotação, criação de pedido, pagamento e consulta periódica.
- **Impacto e risco** — A adição de sessão e múltiplos endereços cruza estados locais e amplia a possibilidade de manter uma seleção inválida ou perder dados.
- **Abordagem e verificação** — Primeiro registrar transições e cenários de retorno. Separar a coordenação que mudar em cada entrega e verificar ida e volta das etapas.
- **Fontes** — [`checkout:199`](../../frontend/src/app/checkout/page.tsx#L199) · [`checkout:256`](../../frontend/src/app/checkout/page.tsx#L256) · [`checkout:354`](../../frontend/src/app/checkout/page.tsx#L354) · [`checkout:401`](../../frontend/src/app/checkout/page.tsx#L401) · [`checkout:445`](../../frontend/src/app/checkout/page.tsx#L445)

### ARQ-06 · Operações remotas dentro de transações locais

**Risco potencial** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão alto · Confiança média · [RNF-DES-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L85)

- **Evidência** — O escopo transacional abrange criação de preferência, consulta externa ou cálculo de frete nos respectivos casos.
- **Impacto e risco** — Demora do provedor pode prolongar a transação. Ocupação de conexões, bloqueios e impacto no atendimento não foram medidos.
- **Abordagem e verificação** — Medir duração, conexões e concorrência com provedor lento. Se necessário, reduzir o escopo mantendo reconciliação e idempotência em caso de interrupção.
- **Fontes** — [`ProcessPaymentUseCase:30`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessPaymentUseCase.java#L30) · [`ProcessPaymentUseCase:51`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessPaymentUseCase.java#L51) · [`ProcessMercadoPagoWebhookUseCase:35`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L35) · [`CalculateShippingUseCase:35`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CalculateShippingUseCase.java#L35) · [`CalculateShippingUseCase:54`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CalculateShippingUseCase.java#L54)

### ARQ-07 · Mapeamento de usuário por reflexão

**Oportunidade de melhoria** · Prioridade **MÉDIA** · Complexidade pequena · Risco de regressão alto · Confiança alta · [RNF-SEG-007](05-REQUISITOS-NAO-FUNCIONAIS.md#L30)

- **Evidência** — O mapeador procura um método por nome e modifica a acessibilidade para obter o verificador de senha.
- **Impacto e risco** — Renomeação ou mudança de acesso pode falhar durante a persistência da conta. Não se observou falha atual.
- **Abordagem e verificação** — Ao evoluir a conta, avaliar mapeamento explícito e restrito. Testar ida e volta sem expor o dado em DTOs, logs ou erros.
- **Fontes** — [`UserMapper:70`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/mapper/UserMapper.java#L70) · [`UserMapper:75`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/mapper/UserMapper.java#L75)

### ARQ-08 · Resoluções divergentes de dependências do frontend

**Problema confirmado** · Prioridade **MÉDIA** · Complexidade pequena · Risco de regressão médio · Confiança alta · [RNF-MAN-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L123)

- **Evidência** — O guia cita Next.js 16.1.1. O manifesto aceita `^16.1.6`. npm registra Next.js 16.3.6 e Axios 1.20.0. pnpm registra 16.1.6 e 1.13.4. CI e imagem usam npm.
- **Impacto e risco** — As instruções e os arquivos permitem resultados diferentes. As versões instaladas ou em produção não foram aferidas.
- **Abordagem e verificação** — Documentar o caminho de entrega e decidir como manter os lockfiles. Reproduzir instalações isoladas da mesma revisão antes de qualquer atualização.
- **Fontes** — [`frontend/README.md:292`](../../frontend/README.md#L292) · [`package.json:21`](../../frontend/package.json#L21) · [`package-lock.json:5694`](../../frontend/package-lock.json#L5694) · [`pnpm-lock.yaml:31`](../../frontend/pnpm-lock.yaml#L31) · [`package-lock.json:2841`](../../frontend/package-lock.json#L2841) · [`pnpm-lock.yaml:25`](../../frontend/pnpm-lock.yaml#L25) · [`deploy.yml:55`](../../.github/workflows/deploy.yml#L55) · [`frontend/Dockerfile:11`](../../frontend/Dockerfile#L11)

## Testes e entrega

### QA-01 · Configuração de teste não exercita migrations no PostgreSQL

**Problema confirmado** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança alta · [RNF-MAN-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L124)

- **Evidência** — O teste de contexto dispõe de H2, criação e descarte do esquema pelo ORM e Flyway desligado na configuração de testes.
- **Impacto e risco** — Essa verificação não demonstra compatibilidade das migrations, das views ou das restrições com PostgreSQL 17.
- **Abordagem e verificação** — Preservar os testes rápidos e adicionar validação isolada de base vazia e atualização com dados V1 sintéticos, inclusive históricos sem titular.
- **Fontes** — [`test/resources/application.yml:4`](../../backend/src/test/resources/application.yml#L4) · [`test/resources/application.yml:11`](../../backend/src/test/resources/application.yml#L11) · [`test/resources/application.yml:18`](../../backend/src/test/resources/application.yml#L18) · [`StartupApplicationTests:7`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/StartupApplicationTests.java#L7)

### QA-02 · Verificação do frontend sem jornada automatizada no fluxo de entrega

**Problema confirmado** · Prioridade **MÉDIA** · Complexidade média · Risco de regressão médio · Confiança alta · [RNF-MAN-005](05-REQUISITOS-NAO-FUNCIONAIS.md#L127)

- **Evidência** — O fluxo executa Maven verify no backend. No frontend instala com npm e verifica tipos antes da publicação. O Dockerfile compila a aplicação. Não há script de testes no manifesto.
- **Impacto e risco** — Essas verificações não comprovam que paginação, troca de conta, carrinho, frete e pagamento funcionem no navegador.
- **Abordagem e verificação** — Priorizar contratos e uma jornada curta com provedores simulados. Conferir os caminhos de erro e retorno nas versões aprovadas em P09.
- **Fontes** — [`package.json:5`](../../frontend/package.json#L5) · [`deploy.yml:35`](../../.github/workflows/deploy.yml#L35) · [`deploy.yml:53`](../../.github/workflows/deploy.yml#L53) · [`deploy.yml:99`](../../.github/workflows/deploy.yml#L99) · [`frontend/Dockerfile:33`](../../frontend/Dockerfile#L33)

### QA-03 · Cobertura insuficiente de efeitos transacionais e autorização

**Risco potencial** · Prioridade **ALTA** · Complexidade média · Risco de regressão alto · Confiança média · [RNF-SEG-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L24)

- **Evidência** — O teste de falha de baixa usa repositórios simulados. Nos 19 arquivos Java de teste não foi identificada uma matriz HTTP de titularidade nem releitura transacional dessa falha.
- **Impacto e risco** — Uma regressão em permissões, revogação ou reconciliação pode coexistir com os testes atuais passando. Não foi medido percentual de cobertura.
- **Abordagem e verificação** — Exercitar controllers e filtros com identidades distintas. Usar transações independentes para SEG-03 e PAG-04 e concorrência controlada para CAR-01, PAG-03 e EST-02.
- **Fontes** — [`ProcessMercadoPagoWebhookUseCaseTest:305`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCaseTest.java#L305) · [`ProcessMercadoPagoWebhookUseCaseTest:315`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCaseTest.java#L315) · [`StartupApplicationTests:11`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/StartupApplicationTests.java#L11) · [`RefreshTokenUseCase:74`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/RefreshTokenUseCase.java#L74) · [`OrderController:26`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/OrderController.java#L26)

## Limites e referências

Inspeção estática da árvore de trabalho, dos registros anteriores e do histórico de alterações pertinentes. Nenhum teste, build, migration, acesso ao banco, envio de e-mail ou chamada aos provedores foi executado nesta etapa. As verificações descritas dependem de ambiente isolado, dados sintéticos e autorização de execução. O catálogo não atesta funcionamento, incidente, desempenho ou disponibilidade em produção.

As referências técnicas estão junto aos itens. As páginas do Spring Framework correspondem a 6.2.15, as do Spring Security à série 6.5, as do Spring Data JPA à série 3.5, as do Hibernate à série 6.6 e as do PostgreSQL à versão 17. Os guias do Next.js e dos provedores são páginas mantidas continuamente, sem garantia de equivalência a cada versão instalada ou configuração de conta. Para as versões de referência do backend, consultar a seção 2 do [diagnóstico](01-DIAGNOSTICO-V1.md).

A etapa 00.07 deve agrupar os registros por dependência e definir critérios de saída. A ordem numérica dos itens não determina a ordem de implementação.

[tx]: https://docs.spring.io/spring-framework/docs/6.2.15/javadoc-api/org/springframework/transaction/annotation/Transactional.html
[csrf]: https://docs.spring.io/spring-security/reference/6.5/servlet/exploits/csrf.html
[logs]: https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html#data-to-exclude
[router]: https://nextjs.org/docs/app/api-reference/functions/use-router
[jsonld]: https://nextjs.org/docs/app/guides/json-ld
[gateway]: https://cheatsheetseries.owasp.org/cheatsheets/Third_Party_Payment_Gateway_Integration_Cheat_Sheet.html
[mp]: https://www.mercadopago.com.br/developers/pt/docs/checkout-pro-preferences/payment-notifications
[iso]: https://www.postgresql.org/docs/17/transaction-iso.html
[me]: https://docs.melhorenvio.com.br/reference/calculo-de-fretes-por-produtos
[event]: https://docs.spring.io/spring-framework/docs/6.2.15/javadoc-api/org/springframework/transaction/event/TransactionalEventListener.html
[bean]: https://jakarta.ee/specifications/bean-validation/3.0/jakarta-bean-validation-spec-3.0.html
[sess]: https://cheatsheetseries.owasp.org/cheatsheets/Session_Management_Cheat_Sheet.html#httponly-attribute
[dialog]: https://www.w3.org/WAI/ARIA/apg/patterns/dialog-modal/
[disclosure]: https://www.w3.org/WAI/ARIA/apg/patterns/disclosure/
[image]: https://nextjs.org/docs/app/api-reference/components/image#remotepatterns
[secret]: https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html
[sort]: https://docs.spring.io/spring-data/jpa/reference/3.5/jpa/query-methods.html
[lazy]: https://docs.hibernate.org/orm/6.6/javadocs/org/hibernate/LazyInitializationException.html
[optional]: https://docs.spring.io/spring-data/jpa/reference/3.5/repositories/query-return-types-reference.html
[retry]: https://raw.githubusercontent.com/spring-projects/spring-retry/v2.0.12/src/main/java/org/springframework/retry/annotation/Retryable.java
[idx]: https://www.postgresql.org/docs/17/indexes-unique.html
