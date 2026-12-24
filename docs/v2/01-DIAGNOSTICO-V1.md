# 01 · Diagnóstico técnico da Livraria Tunoda V1

[Índice da V2](README.md) · Etapa 00.01 · 24/12/2026

A V1 vende livros a visitantes e concentra a administração em contas com o papel `ADMIN`. O comprador informa seus dados no checkout. O pedido registra esses dados e o endereço, sem vínculo com uma conta de cliente. A aprovação do pagamento pelo Mercado Pago aciona a baixa de estoque.

A mudança de maior alcance na V2 será a identificação do comprador. A confirmação pública e o detalhe administrativo consultam o mesmo pedido pelo mesmo caminho. A nova autorização precisa distinguir o titular, o administrador e o visitante. Também precisa preservar o carrinho durante o cadastro e permitir que o cliente retome o acompanhamento após o pagamento.

## 1. Referência e limites

| Item | Evidência |
| --- | --- |
| Revisão de referência | `develop`, commit `b23afd43928b83e472c2bc8757645033e1223cf8`, de 04/02/2026 |
| Contexto informado pelo responsável | Aplicação em desenvolvimento, sem pedidos reais. O conteúdo do banco não foi inspecionado. |
| Inventário anterior à V2 | 548 arquivos versionados, incluindo 76 documentos Markdown |
| Alterações locais anteriores | `backend/.env` e `frontend/package-lock.json` modificados. `frontend/pnpm-workspace.yaml` fora do controle de versão. |
| Método | Inspeção estática de fontes, configurações, SQL, manifestos, testes e documentação. A numeração das linhas corresponde à revisão de referência. |

Os links relativos abrem os arquivos da revisão em que este documento for lido. Para conferir a V1 depois de alterações, consulte os mesmos caminhos no commit acima. A coluna npm da seção 2 usa o arquivo do commit para isolar a alteração local.

**Limite de evidência.** Não houve build, execução de testes, inicialização de serviços, envio de e-mails, chamadas a provedores, consulta ao banco ou execução de migrations nesta etapa. Os fluxos descrevem chamadas e condições do código. Disponibilidade, entrega efetiva, persistência após falhas, desempenho e cobertura exigem validação posterior.

## 2. Versões e ambientes

### Backend

| Origem | Versões observadas |
| --- | --- |
| [POM da aplicação](../../backend/pom.xml) | Java 25, Spring Boot 3.5.9, MapStruct 1.6.3, JasperReports 7.0.3, JJWT 0.12.3 |
| POMs de gerenciamento de dependências disponíveis localmente | `spring-boot-dependencies` 3.5.9 define Spring Framework 6.2.15, Spring Security 6.5.7, Hibernate 6.6.39.Final, Flyway 11.7.2, pgJDBC 42.7.8 e Lombok 1.18.42. O BOM Spring Data 2025.0.7 define Spring Data JPA 3.5.7. |
| [Maven Wrapper](../../backend/.mvn/wrapper/maven-wrapper.properties) | Maven 3.9.12 |
| [Compose local](../../backend/docker-compose.yml) e [homologação](../../backend/docker-compose.staging.yml) | PostgreSQL 17 Alpine. Homologação inclui a aplicação e Caddy 2. |

Há um [arquivo base de configuração](../../backend/src/main/resources/application.yml) e variantes `local`, `dev`, `test`, `staging` e `prod`. Os testes também possuem [configuração própria](../../backend/src/test/resources/application.yml). O [Dockerfile](../../backend/Dockerfile#L19) empacota a aplicação com `-DskipTests`. A imagem gerada por esse passo, isoladamente, não demonstra que a suíte passou.

### Frontend

As versões declaradas em [package.json](../../frontend/package.json) admitem resoluções diferentes. A tabela compara [package-lock.json](../../frontend/package-lock.json) e [pnpm-lock.yaml](../../frontend/pnpm-lock.yaml) versionados.

| Dependência | Declaração | npm | pnpm |
| --- | --- | --- | --- |
| Next.js | `^16.1.6` | 16.1.6 | 16.1.6 |
| React | `19.2.3` | 19.2.3 | 19.2.3 |
| TypeScript | `^5` | 5.9.3 | 5.9.3 |
| Tailwind CSS | `^4` | 4.1.18 | 4.1.18 |
| TanStack React Query | `^5.90.19` | 5.90.19 | 5.90.20 |
| Zustand | `^5.0.10` | 5.0.10 | 5.0.11 |
| Axios | `^1.13.2` | 1.13.2 | 1.13.4 |

O [README do frontend](../../frontend/README.md#L292) menciona Next.js 16.1.1. A escolha do gerenciador e a conciliação dos arquivos de dependências ficam para a etapa de reprodutibilidade. Não se pode deduzir a versão implantada a partir dessa tabela.

## 3. Mapa de responsabilidades

O backend é uma aplicação Spring Boot com um ponto de entrada em [StartupApplication](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/StartupApplication.java). O código separa domínio, aplicação e infraestrutura no mesmo módulo Maven. O frontend é uma aplicação Next.js com App Router.

| Área | Inventário e responsabilidades |
| --- | --- |
| [Domínio](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain) | 66 arquivos Java. Modelos, objetos de valor, métricas, exceções e contratos de repositórios e integrações. |
| [Aplicação](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application) | 103 arquivos Java. São 48 casos de uso, 46 DTOs, sete mapeadores e dois serviços. |
| [Infraestrutura](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure) | 109 arquivos Java. Segurança, HTTP, JPA, serviços externos, e-mail e relatórios. |
| Raiz do pacote Java | Dois arquivos, incluindo o inicializador. O backend soma 280 fontes Java de produção. |
| [Frontend](../../frontend/src/) | 84 arquivos em `src`, sendo 42 TS, 40 TSX, um CSS e um ícone. Inclui 19 páginas do App Router e nove serviços HTTP. |

```mermaid
flowchart LR
    UI["Páginas e componentes"] --> S["Serviços TypeScript"]
    S --> AX["Axios"]
    AX -->|HTTP| C["Controllers Spring MVC"]
    C --> U["Casos de uso"]
    U --> D["Modelos de domínio"]
    U --> P["Contratos de repositório"]
    R["Adaptadores de persistência"] -->|implementam| P
    R --> J["Spring Data JPA e Hibernate"]
    J --> DB[("PostgreSQL")]
    U -.->|consultas diretas| J
    U -.->|webhook| MP["MercadoPagoClient"]
```

O diagrama mostra as dependências principais e duas exceções. Quatorze arquivos de `application` importam classes de `infrastructure`. Por exemplo, [GetDashboardMetricsUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetDashboardMetricsUseCase.java#L9) consulta repositórios JPA, [LoginUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/LoginUseCase.java#L13) usa `SecurityProperties` e [ProcessMercadoPagoWebhookUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L7) depende do cliente concreto. Mudanças nesses componentes alcançam os casos de uso.

### Estado no navegador

- O [layout raiz](../../frontend/src/app/layout.tsx#L96) instala os provedores de React Query e carrinho. O [CartContext](../../frontend/src/contexts/CartContext.tsx) mantém itens e totais e lê `cartId` e `cartSnapshot` do armazenamento local. O [checkout](../../frontend/src/app/checkout/page.tsx#L11) consome esse contexto.
- O [cliente Axios](../../frontend/src/lib/api-client.ts) centraliza chamadas com cookies e coordena a renovação de sessão. A interface usa [Zustand para autenticação](../../frontend/src/store/useAuthStore.ts) e hooks de React Query para consultas como [pedidos](../../frontend/src/hooks/useOrders.ts).
- A [tela de checkout](../../frontend/src/app/checkout/page.tsx) também chama diretamente os serviços de carrinho, CEP, frete e pagamento. A tela consulta o andamento do pagamento periodicamente.

## 4. Contratos e fluxos principais

Os [14 controllers](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller) declaram 48 mapeamentos de métodos HTTP sob `/api`. A contagem inclui a rota legada de checkout que rejeita chamadas. Não inclui os endpoints do Actuator.

| Consumidor ou operação | Rotas e responsabilidades na V1 |
| --- | --- |
| Login e sessão | `/auth` para login, renovação e revogação. `GET /user/me` retorna o usuário autenticado. [UserRole](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/vo/UserRole.java#L12) contém somente `ADMIN`. |
| Catálogo | `GET /public/books` aceita `page`, `size`, `title`, `sortBy` e `sortDirection`. Há detalhe, registro de clique e visualização e rankings em [PublicBookController](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/PublicBookController.java). |
| Carrinho | `/carts` cria e consulta carrinhos, altera itens, limpa, valida e converte em pedido. |
| CEP e frete | `GET /public/cep/{cep}` e `/shipping/quotes` para criação, cálculo, consulta e seleção de serviço. |
| Pedidos e pagamentos | `/orders` atende consulta, identificação por e-mail e criação de pagamento. `/payments` atende processamento e consulta. `POST /webhooks/mercadopago` recebe notificações. |
| Administração | `/admin/authors`, `/admin/books`, `/admin/dashboard/metrics`, `/admin/orders` e `/admin/emails/test`. Os PDFs do pedido e da etiqueta têm rotas administrativas próprias. |

### 4.1 Do carrinho ao pagamento

```mermaid
sequenceDiagram
    participant T as Checkout
    participant A as API
    participant B as PostgreSQL
    participant M as Mercado Pago
    T->>A: POST /api/carts/{cartId}/validate
    T->>A: Criar e calcular cotação, selecionar serviço
    T->>A: POST /api/carts/checkout
    A->>B: Salvar pedido e marcar carrinho convertido
    A-->>T: 201 com OrderResponse
    T->>T: Limpar carrinho local
    T->>A: POST /api/orders/{orderId}/payments
    A->>B: Salvar pagamento e associar referência ao pedido
    A-->>T: 201 com PaymentResponse
    T->>A: POST /api/payments/{paymentId}/process
    A->>M: Criar preferência
    A-->>T: Dados para pagamento
    M->>A: POST /api/webhooks/mercadopago
    A->>M: Consultar pagamento
    alt Aprovação e estoque suficiente
        A->>B: Baixar estoque, confirmar pedido e salvar estados
    else Recusa ou cancelamento
        A->>B: Atualizar pagamento e manter pedido pendente
    else Expiração
        A->>B: Atualizar pagamento e expirar pedido
    end
```

O diagrama resume chamadas do fluxo normal e ramos do webhook. O navegador consulta o pagamento em paralelo ao processamento externo. Uma resposta HTTP não comprova a liquidação.

1. **Validação.** A [página](../../frontend/src/app/checkout/page.tsx#L199) solicita a validação do carrinho. Em caso de falha da requisição, exibe um aviso. O [serviço de frete](../../frontend/src/services/shippingService.ts) separa criação, cálculo e seleção.
2. **Conversão.** [CartController](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/CartController.java#L56) rejeita a antiga rota com `cartId` no caminho. A [chamada usada pela loja](../../frontend/src/services/cartService.ts#L234) envia os dados no corpo de `POST /carts/checkout`. [ConvertCartToOrderUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ConvertCartToOrderUseCase.java#L41) verifica o carrinho, consulta livros ativos, aceita caminhos com e sem cotação, salva pedido e carrinho e solicita o e-mail de criação.
3. **Pagamento.** A [página limpa o carrinho](../../frontend/src/app/checkout/page.tsx#L375) antes de [criar e processar o pagamento](../../frontend/src/app/checkout/page.tsx#L401). [CreatePaymentUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CreatePaymentUseCase.java#L28) vincula a referência. [ProcessPaymentUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessPaymentUseCase.java#L39) cria a preferência por meio do gateway. Uma falha entre essas chamadas pode deixar um pedido sem o pagamento concluído.
4. **Notificação.** [ProcessMercadoPagoWebhookUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L35) consulta o provedor, localiza o pagamento por referência externa e retorna antecipadamente se já estiver aprovado. No ramo de aprovação, chama [DeductStockFromOrderUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/DeductStockFromOrderUseCase.java#L61), confirma o pedido e solicita o e-mail de aprovação. A verificação de aprovação anterior, por si só, não demonstra o resultado de duas notificações concorrentes.

### 4.2 Quem consulta o pedido

O [guia de pedidos](../../backend/docs/domain/orders.md#L15) descreve a consulta por identificador e e-mail. [OrderLookupUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/OrderLookupUseCase.java#L22) compara esses dados e devolve um endereço de redirecionamento. A leitura do detalhe segue outro caminho.

| Ponto de entrada | Caminho até o detalhe |
| --- | --- |
| [Confirmação da compra](../../frontend/src/app/pedido/%5Bid%5D/confirmacao/page.tsx#L79) | Chama `orderService.getById` no carregamento e na atualização periódica. |
| [Detalhe administrativo](../../frontend/src/app/admin/orders/%5Bid%5D/page.tsx#L33) | Chama [useOrder](../../frontend/src/hooks/useOrders.ts#L54), que delega ao mesmo `orderService.getById`. |
| [Serviço compartilhado](../../frontend/src/services/orderService.ts#L31) | Solicita `GET /api/orders/{orderId}`. O [controller](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/OrderController.java#L26) passa apenas o identificador a [GetOrderUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetOrderUseCase.java#L20). |

O [controle de acesso](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/config/SecurityConfiguration.java#L66) libera a família de rotas de pedidos. O [DTO retornado](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/OrderResponse.java) inclui nome, e-mail, telefone e endereço. O fluxo de leitura não exige que o chamador tenha passado pelo `lookup`. Esse é o achado `SEG-02`. A validação futura precisa abranger o titular, outro cliente, o administrador e o visitante.

### 4.3 Capas e e-mails

Os formulários de [cadastro](../../frontend/src/app/admin/books/new/page.tsx#L547) e [edição](../../frontend/src/app/admin/books/%5Bid%5D/edit/page.tsx#L566) recebem uma URL opcional. [BookEntity](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/entity/BookEntity.java#L34) persiste `photo_url` com comprimento 500. O campo `photoUrl` é compartilhado por listagem, detalhe e métricas. A migração precisa considerar os livros que já apontam para URLs externas.

[MockEmailService](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/email/MockEmailService.java#L11) cobre `local`, `dev` e `test`. [GmailEmailService](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/email/GmailEmailService.java#L18) cobre `staging` e `prod`. A V1 já possui [templates HTML de pedido](../../backend/src/main/resources/templates/email) e [renderização por Thymeleaf](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/email/ThymeleafEmailTemplateRenderer.java). Mailpit e SILO são decisões para a V2, ausentes do Compose local da V1.

## 5. Persistência e estados

As [22 migrations Flyway](../../backend/src/main/resources/db/migration) contêm a criação de 15 tabelas e duas views distintas. O resumo descreve o SQL versionado. O histórico de aplicação em cada ambiente permanece desconhecido.

| Migrations | Estruturas e mudanças |
| --- | --- |
| V1, V2 e V14 | `tb_authors`, `tb_books`, associação `tb_book_authors`, `tb_book_metrics` e estoque nos livros. |
| V3 a V5 | `tb_carts`, `tb_cart_items`, `tb_orders`, `tb_order_items` e referência de pagamento no pedido. |
| V6 a V8 e V10 | `tb_shipping_quotes`, `tb_shipping_items`, `tb_shipping_options` e `tb_shipping_payloads`. CEP de destino e frete no pedido. |
| V9 | `tb_payments`. |
| V11 a V13 e V22 | `tb_users`, `tb_refresh_tokens`, inicialização administrativa e inclusão de hash de token. |
| V15 a V18 | Dados de contato, datas de mudança de estado, endereço de entrega e serviço contratado no pedido. |
| V19 a V21 | `vw_order_report` e `vw_order_items_report`. V21 redefine a primeira view. |

[Order](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Order.java#L235) admite a sequência `PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED`. Para confirmar, exige referência de pagamento. A expiração exige `PENDING`. O método `cancel` impede cancelamento de pedidos entregues ou já cancelados. A presença de um método no modelo não garante que haja uma operação HTTP correspondente.

## 6. Achados prioritários e evidências

Esta seleção orienta a preparação da V2. A etapa 00.06 detalhará o catálogo, as prioridades, o esforço e as decisões em aberto.

| ID e classificação | Evidência e consequência | Verificação futura |
| --- | --- | --- |
| SEG-01 · confirmado | O índice do Git inclui `backend/.env`. Há material sensível versionado. A validade dos valores não foi testada. | Tratar a exposição antes de compartilhar ambientes. Planejar a rotação separadamente, sem divulgar valores. |
| SEG-02 · confirmado | A seção 4.2 mostra que a leitura pública não exige vínculo com o pedido. | Validar titularidade e acesso administrativo, incluindo retorno do pagamento. |
| SEG-03 · risco transacional | [RefreshTokenUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/RefreshTokenUseCase.java#L53) chama a revogação geral e lança `BusinessException` no mesmo método transacional. | Consultar os registros em outra transação após a falha e verificar todas as sessões. |
| API-01 · confirmado | [BookCatalogResponse](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/BookCatalogResponse.java) omite `stock`. [PageResponse](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/PageResponse.java) fornece `totalElements` e omite `totalPages`. A [listagem](../../frontend/src/app/livros/page.tsx#L58) depende de ambos para compra e paginação nas linhas 318 e 343. | Exercitar catálogo com várias páginas e livros com e sem estoque. |
| CAT-01 · confirmado | [ChangeAuthorStatusUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ChangeAuthorStatusUseCase.java#L47) verifica livros ativos. [UpdateAuthorUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/UpdateAuthorUseCase.java#L31) recebe o status sem repetir a verificação. | Definir a política de inativação e verificar os dois caminhos. |
| FRE-01 · confirmado | [ShippingQuote.selectOption](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuote.java#L73) aceita `CREATED`. A etapa de cálculo não é uma condição obrigatória nesse método. | Verificar seleção antes do cálculo, vencimento e troca de endereço ou itens. |
| EST-01 · risco de divergência | [ValidateCartUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ValidateCartUseCase.java#L114) lê estoque. A [conversão](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ConvertCartToOrderUseCase.java#L107) identifica livros ativos. A baixa ocorre no webhook. | Testar duas compras da última unidade e definir como tratar aprovação sem estoque. |
| PAG-01 · confirmado | [WebhookController](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/WebhookController.java#L60) devolve HTTP 200 mesmo ao capturar exceção do processamento. | Confrontar resposta, estado persistido e possibilidade de reprocessamento após falha. |
| PAG-02 · confirmado | A criação barra pagamentos ativos. [Order.associatePaymentReference](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Order.java#L235) impede substituir uma referência existente. Recusa e cancelamento do pagamento mantêm o pedido pendente. | Reproduzir a segunda tentativa e definir o tratamento de pagamentos anteriores. |
| PAG-04 · risco transacional | Na falha de estoque, o [webhook](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L75) chama `order.expire()` e lança exceção antes das gravações finais. | Verificar pedido, pagamento e estoque em nova transação após a falha. |

**Por que confirmar o estado no banco?** [BusinessException](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/exception/BusinessException.java#L3) estende `RuntimeException`. O [contrato de @Transactional no Spring Framework 6.2.15](https://docs.spring.io/spring-framework/docs/6.2.15/javadoc-api/org/springframework/transaction/annotation/Transactional.html) prevê reversão por padrão para essa categoria de exceção. Em `SEG-03` e `PAG-04`, observar o objeto em memória ou uma chamada a um mock é insuficiente para demonstrar o estado gravado.

## 7. Testes e transição para a V2

O [diretório de testes Java](../../backend/src/test/java) contém 18 arquivos e 182 ocorrências de `@Test`. Há testes de carrinho, frete, pedido, pagamento, webhook e baixa de estoque. [StartupApplicationTests](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/StartupApplicationTests.java) carrega o contexto Spring. O perfil de teste usa H2 em modo PostgreSQL, `create-drop` e Flyway desativado. A suíte, nessa configuração, não comprova a aplicação das migrations no PostgreSQL 17.

Há [duas coleções Postman](../../backend/docs/api/postman). O manifesto do frontend possui scripts de lint, formatação e verificação de tipos, sem script de testes. Não foi identificado relatório de cobertura que permita estimar percentuais.

| Preservar na evolução | Mudança aprovada para a V2 | Cenário de regressão a registrar |
| --- | --- | --- |
| Navegação e carrinho públicos | Cadastro simplificado durante o checkout, login e confirmação de e-mail antes de finalizar | Cliente volta da confirmação com os mesmos itens. |
| Dados históricos da compra | CPF único na complementação, perfil e múltiplos endereços | Alterar o endereço principal mantém o destino original do pedido e exige nova cotação se mudar o destino em uso. |
| Consulta administrativa e geração de PDFs | Histórico próprio, bloqueio de conta e encerramento de sessões | Outro cliente não acessa o pedido. O administrador continua consultando detalhes e relatórios. |
| Integrações com Mercado Pago e Melhor Envio | Correções em pagamentos, frete e estoque | Notificação repetida não deve duplicar a baixa. Falha após a criação do pedido deve ser recuperável. |
| Exibição de uma capa por livro e notificações de pedido | Upload no SILO e e-mails HTML de conta testáveis no Mailpit | Falha na troca da capa preserva a anterior. O ambiente local permite inspecionar mensagens sem envio externo. |

Os cenários da última coluna são objetivos para o plano de testes. A etapa 00.02 formalizará o escopo, incluindo o tratamento dos caminhos públicos antigos e as decisões ainda abertas.
