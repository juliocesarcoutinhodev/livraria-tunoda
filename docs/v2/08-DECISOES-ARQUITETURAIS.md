# 08 · Decisões arquiteturais da Livraria Tunoda V2

[Índice](README.md) · [Escopo aprovado](02-ESCOPO-V2.md) · [Plano de melhorias](07-PLANO-DE-MELHORIAS.md) · Etapa 00.08 · 24/12/2026

**Fase atual — planejamento.** Estes registros comparam alternativas para a V2. A implementação continua pendente. Antes da primeira alteração de desenvolvimento, avisar o responsável de que o planejamento terminou e indicar a entrega que começará, os componentes afetados e as verificações previstas.

## O que já está decidido

| Origem | Compromisso preservado | Escolha técnica proposta aqui |
| --- | --- | --- |
| DEC-001 a DEC-003 | Manter a operação da loja e evoluir por etapas. | Preservar o módulo Spring Boot e a aplicação Next.js. Isolar as mudanças onde há risco de regressão. |
| DEC-004 a DEC-016 | Uma conta por cliente, CPF único na complementação, múltiplos endereços e histórico próprio. | Reutilizar a identidade existente, separar o perfil comercial e manter uma cópia dos dados da compra no pedido. |
| DEC-017 a DEC-026 | Painel antes da confirmação, compra após confirmação, três e-mails HTML de conta, Mailpit local e bloqueio administrativo. | Controlar cada sessão no servidor e testar o envio por SMTP local, inclusive os dois avisos atuais de pedido. |
| DEC-027 a DEC-031 | Uma capa, envio por arquivo, bucket no PGSTY SILO e Docker Compose local. | Intermediar o envio pela API, armazenar a chave do objeto e servir apenas a capa publicada. |
| DEC-032 | Manter Melhor Envio e Mercado Pago. | Separar chamadas externas das transações que decidem pedido, pagamento e saldo. |

Os identificadores **V2-ADR** pertencem a este documento. Todos têm estado **proposto**. Só as decisões DEC do [escopo](02-ESCOPO-V2.md) contam como aprovadas. Os nomes no modelo conceitual descrevem responsabilidades futuras. As referências Q e P preservam as [questões de negócio](04-REGRAS-DE-NEGOCIO.md#decisões-em-aberto) e os [parâmetros de qualidade](05-REQUISITOS-NAO-FUNCIONAIS.md#parâmetros-em-aberto) ainda pendentes.

A revisão de código é `46e1ae4`. O commit `88f4282` atualizou apenas o índice da V2. O [diagnóstico](01-DIAGNOSTICO-V1.md) descreve a base anterior. O [catálogo](06-DEBITOS-TECNICOS.md) reúne evidências, prioridades e verificações. Os links de código abrem os arquivos na revisão em que este documento estiver sendo lido.

**Navegação** — [Estrutura e dados](#estrutura-e-compatibilidade) · [Identificação e painel](#identificação-autorização-e-painel) · [Compra e pagamentos](#compra-entrega-e-integridade-financeira) · [Mensagens, capas e contratos](#mensagens-capas-e-contratos) · [Próximas verificações](#pendências-e-passagem-para-a-etapa-0009)

## Estrutura e compatibilidade

### V2-ADR-01 · Preservar o backend único e delimitar mudanças por fluxo

**Contexto** — M02, M07, M13 e M16. Os registros [ADR-001](../../backend/docs/decisions/001-clean-architecture.md) e [ADR-002](../../backend/docs/decisions/002-postgresql-over-mysql.md) aceitam Clean Architecture e PostgreSQL. O [índice da V1](../../backend/docs/decisions/README.md) também cita ADR-003 e ADR-004, cujos arquivos não estão nesse diretório. O catálogo ARQ-01 registra dependências reais de infraestrutura dentro da aplicação.

**Alternativas** — separar serviços por domínio exigiria coordenar implantação e consistência de compras entre processos. Reorganizar todos os pacotes primeiro ampliaria o conjunto de mudanças sem validar o fluxo do cliente.

**Proposta** — manter Java 25, Spring Boot 3.5.9, um módulo Maven, PostgreSQL 17 e o frontend Next.js com App Router. Agrupar as novas responsabilidades de conta, perfil e pedidos nas camadas existentes. Casos de uso coordenam autorização, transação e integrações. Regras como aptidão para compra e transições permanecem testáveis sem HTTP. Traduzir entidades de persistência e respostas externas nas fronteiras. Manter consultas diretas de leitura quando uma projeção resolver o caso sem duplicar regras de escrita.

**Custo e revisão** — coexistirão caminhos antigos e novos. Exigir um contrato pequeno quando houver uma fronteira real, como armazenamento de capas. Reavaliar a separação em serviços se houver necessidade demonstrada de escala, implantação ou operação independente. Usar o caminho npm já presente no [`deploy.yml:55`](../../.github/workflows/deploy.yml#L55) e no [`frontend/Dockerfile:11`](../../frontend/Dockerfile#L11) como referência de reprodução. Conciliar os dois lockfiles em mudança específica, após comparar os resultados.

### V2-ADR-02 · Separar identidade, perfil do cliente e histórico

**Contexto** — M03, M05 e M06. A [`V11__create-table-users.sql:4`](../../backend/src/main/resources/db/migration/V11__create-table-users.sql#L4) estabelece unicidade de e-mail. [`UserRole:12`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/vo/UserRole.java#L12) contém apenas `ADMIN` e [`User:62`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/User.java#L62) cria um administrador. [`OrderMapper:108`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/mapper/OrderMapper.java#L108) já grava contato e endereço na compra.

**Alternativas** — colocar CPF e endereços no usuário misturaria dados de autenticação e entrega para administradores. Criar outro mecanismo de senha e login para clientes duplicaria recuperação, bloqueio e renovação.

**Proposta** — compartilhar a identidade de autenticação e separar o perfil comercial em relação um para um. O cadastro público deve criar exclusivamente cliente, com papel atribuído no servidor. Não aceitar escolha de papel no formulário nem usar a criação administrativa atual sem alteração. Manter uma única origem para nome e e-mail atuais. Registrar confirmação do endereço de e-mail de forma independente do bloqueio. Guardar o CPF normalizado no perfil, inicialmente ausente e único quando preenchido.

**Modelo conceitual proposto para a V2**

```mermaid
erDiagram
    CONTA ||--o| PERFIL_CLIENTE : possui
    CONTA ||--o{ SESSAO : inicia
    PERFIL_CLIENTE ||--o{ ENDERECO : cadastra
    PERFIL_CLIENTE o|--o{ PEDIDO : identifica
    PEDIDO ||--|{ ITEM_PEDIDO : preserva
    PEDIDO ||--o{ PAGAMENTO : registra
```

A conta administrativa pode ficar sem perfil comercial. Criar conta de cliente e perfil juntos com nome completo, e-mail, senha e confirmação de senha. Adiar CPF, telefone e endereço para a complementação. A titularidade opcional no diagrama contempla somente o legado sem vínculo. Todo novo pedido exige titular. A cardinalidade de pagamentos representa o histórico possível, sem autorizar automaticamente nova tentativa.

**Custo e revisão** — a leitura do perfil exige o vínculo adicional. Conservar a unicidade de e-mail global da V1 e decidir explicitamente qualquer necessidade futura de usar o mesmo e-mail em papéis distintos. Testar cadastro concorrente, ausência de privilégios administrativos e CPF equivalente com pontuações diferentes. Q01 e P02 regem correção do CPF e visibilidade.

### V2-ADR-03 · Proteger invariantes no PostgreSQL e migrar de forma aditiva

**Contexto** — M02, M04, M06 e M10. O índice por carrinho em [`V4__create-table-orders.sql:12`](../../backend/src/main/resources/db/migration/V4__create-table-orders.sql#L12) é comum. A [`V9__create-table-payments.sql:18`](../../backend/src/main/resources/db/migration/V9__create-table-payments.sql#L18) também cria índice comum para referência externa. Validações de aplicação isoladas podem observar o mesmo estado antes de duas gravações.

**Alternativas** — uma consulta prévia melhora a mensagem ao usuário, mas não arbitra duas gravações simultâneas. Um vínculo obrigatório imediato para todos os pedidos exigiria atribuir ou excluir registros históricos sem decisão.

**Proposta** — manter Flyway, preservar migrations anteriores e introduzir modificações em etapas. Aplicar [restrições de integridade][pgc] ao vínculo único de perfil com conta, ao CPF normalizado quando presente e à conversão única por carrinho. Avaliar [índice único parcial][partial] para no máximo um endereço principal por perfil. Ele não exige a existência de um principal. Tratar a substituição ou remoção em transação conforme Q03.

1. Conferir duplicidades, referências e estado dos dados em cópia autorizada antes de propor restrições. Interromper a migração diante de uma colisão sem política aprovada.
2. Acrescentar estruturas e vínculos compatíveis com leitura da V1. Escrever o titular nas compras novas e preservar os pedidos antigos. Durante a transição, impedir que um escritor legado continue criando pedidos sem titular após a ativação da regra.
3. Restringir ou retirar caminhos antigos somente após verificar consumidores, integridade e recuperação. Definir o escopo da referência externa em V2-ADR-10 antes de impor unicidade.

**Custo e revisão** — haverá um intervalo de compatibilidade entre versões. Ensaiar banco vazio e atualização a partir da V1 com dados sintéticos, incluindo PDFs, duas trocas concorrentes de principal e dois envios do mesmo carrinho. Verificar persistência em transação independente. A configuração [`test/resources/application.yml:11`](../../backend/src/test/resources/application.yml#L11) com H2 e Flyway desativado não cobre essa transição.

## Identificação, autorização e painel

### V2-ADR-04 · Manter JWT com controle de sessão no servidor

**Contexto** — M03 e M13. [`JwtAuthenticationFilter:74`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/security/JwtAuthenticationFilter.java#L74) usa dados do JWT. [`LoginUseCase:75`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/LoginUseCase.java#L75) revoga os tokens de renovação anteriores a cada entrada. [`RevokeTokenUseCase:65`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/RevokeTokenUseCase.java#L65) revoga a renovação. Os critérios RF-ADM-002 e RF-ADM-003 precisam distinguir duas sessões, bloqueio coletivo e desbloqueio.

**Alternativas** — aguardar a expiração do JWT deixaria uma janela de acesso após o bloqueio. Trocar todo o modelo por sessão opaca simplificaria a revogação, mas exigiria revisar a compatibilidade de clientes, filtros e renovação junto com a entrada dos clientes.

**Proposta** — manter o transporte atual durante a transição e associar cada login a uma sessão revogável. Validar a sessão e a situação atual da conta em toda operação protegida. A saída encerra a sessão corrente. Bloqueio encerra todas e impede login e renovação. Desbloqueio não restaura sessões anteriores. A renovação substitui a credencial da mesma sessão de forma atômica. Serializar a emissão e o bloqueio da mesma conta para que uma operação simultânea não recrie acesso.

**Decisão a confirmar** — permitir que duas sessões de cliente permaneçam renováveis de forma independente até saída ou bloqueio. Isso altera o comportamento de [`LoginUseCase:75`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/LoginUseCase.java#L75) e permite testar o bloqueio com duas sessões realmente ativas. Preservar a política administrativa até avaliá-la separadamente.

**Transição** — a [`V22__add-token-hash-to-refresh-tokens.sql:9`](../../backend/src/main/resources/db/migration/V22__add-token-hash-to-refresh-tokens.sql#L9) copia o valor anterior para a nova coluna durante a migração. [`RefreshTokenEntity:29`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/entity/RefreshTokenEntity.java#L29) mantém valor e verificador. Não inferir a qualidade de registros antigos pelo nome da coluna. Propor nova autenticação para sessões legadas incompatíveis, com aviso do impacto, persistindo apenas o verificador das novas credenciais de renovação. Em SEG-03, concluir a revogação pretendida antes de devolver a falha, considerando a [reversão padrão do Spring 6.2.15][tx].

**Custo e revisão** — uma consulta adicional por operação protegida. Medir a latência. Confirmar em duas sessões e uma conta de controle que a próxima operação respeita a revogação, inclusive após renovação concorrente. Referências de [sessão][sess] e [autorização por requisição][owasp].

### V2-ADR-05 · Definir uma fonte de identidade para a interface

**Contexto** — M03, M05 e M13. [`UserController:50`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/UserController.java#L50) recebe a identidade e volta a extrair e-mail e papel do token. [`CurrentUserResponse:12`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/CurrentUserResponse.java#L12) não inclui o nome lido por [`authService.ts:54`](../../frontend/src/services/authService.ts#L54). Na falha de identificação, o serviço grava um usuário com ID vazio e papel `USER`. O [`login:25`](../../frontend/src/app/login/page.tsx#L25) assume destino administrativo por padrão.

**Alternativas** — preencher os dados pelo armazenamento local facilita a primeira renderização, porém permite estado antigo ou incompleto. Uma camada nova de servidor no Next.js alteraria a topologia de acesso à API e o tratamento de cookies.

**Proposta** — manter Axios e a API como autoridade. Usar `GET /api/user/me` com identidade atual, nome, papel e estado necessário à navegação, sem carregar CPF, endereços ou histórico. Diferenciar sessão em verificação, anônima, autenticada e falha de consulta. Evitar criar identidade local quando a confirmação falha. Permitir apenas destinos internos compatíveis com o papel. Usar React Query para dados remotos e limitar o estado compartilhado do navegador ao necessário para apresentação.

**Segurança e compatibilidade** — para o navegador, priorizar cookies HttpOnly com transporte seguro em ambientes publicados. Inventariar outros consumidores antes de remover tokens das respostas de [`AuthController:52`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/AuthController.java#L52). Proteger alterações autenticadas por cookie com o [fluxo de CSRF para aplicações JavaScript][csrf], incluindo renovação da proteção ao entrar e sair. Conferir origens autorizadas, política de cookies e acesso em cada perfil. Limitar a exceção do webhook à integração autenticada de V2-ADR-11. Revisar [`ActuatorSecurityConfiguration:69`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/config/ActuatorSecurityConfiguration.java#L69) antes de habilitar o papel cliente.

**Custo e revisão** — a primeira leitura privada depende da identificação no servidor. Cancelar consultas privadas e limpar dados da identidade anterior ao trocar de conta. Conferir resposta atrasada, duas abas, saída, bloqueio e retorno do checkout, preservando o carrinho público. O [código do Spring Security 6.5.7][csrf657] e a [configuração atual](06-DEBITOS-TECNICOS.md#L94) orientam a revisão.

### V2-ADR-06 · Autorizar os recursos pelo titular e separar o atendimento

**Contexto** — M04, M12 e M13. [`OrderController:26`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/OrderController.java#L26), [`PaymentController:19`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/PaymentController.java#L19) e [`SecurityConfiguration:67`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/config/SecurityConfiguration.java#L67) mostram os caminhos públicos. A confirmação e a administração compartilham [`orderService.ts:31`](../../frontend/src/services/orderService.ts#L31). O lookup por e-mail retorna uma URL em [`OrderLookupUseCase:43`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/OrderLookupUseCase.java#L43).

**Alternativas** — esconder botões ou conferir e-mail em uma consulta anterior não protege as demais operações. Um único DTO com todos os campos para todos os públicos aumenta o custo de conferir quais dados cada ator pode receber.

**Proposta** — delimitar consultas do titular e do atendimento. Obter o titular da identidade autenticada, validar a relação no servidor e compartilhar as regras de leitura que forem comuns. Manter respostas com os campos necessários por finalidade.

| Operação proposta | Visitante | Cliente ativo | Administrador |
| --- | --- | --- | --- |
| Catálogo e montagem do carrinho | Permitido | Permitido | Preservar a navegação pública |
| Painel, perfil e endereços | Exigir entrada | Próprios, inclusive antes da confirmação | Atendimento pelos caminhos administrativos autorizados |
| Finalizar a compra | Exigir entrada | Conta apta conforme RN-CLI-003 e RF-CHK-003 | O papel administrativo isolado não concede compra por terceiros |
| Histórico, detalhe e pagamento | Sem dados privados | Compras vinculadas à conta | Consulta necessária ao atendimento, sem iniciar pagamento pelo comprador |
| PDFs e gestão de clientes | Negado | Negado | Permitido conforme a operação |

**Transição** — disponibilizar primeiro a leitura administrativa protegida. Coordenar a restrição dos caminhos antigos com as páginas de confirmação e retorno. Propor que um link sem sessão leve à identificação e só depois retome a compra autorizada. A consulta por ID e e-mail não transfere titularidade. Q04 permanece aberta para URLs antigas e registros sem titular. Preservar compras antigas com vínculo conhecido e nunca atribuir por coincidência de e-mail.

**Custo e revisão** — contratos e testes por ator. Conferir visitante, titular, outro cliente, conta bloqueada e administrador em leitura direta, polling, PDFs e ações de pagamento. Aplicar P02. Decidir a retirada do lookup após identificar seus consumidores e avaliar DAD-01.

## Compra, entrega e integridade financeira

### V2-ADR-07 · Separar carrinho público, perfil e cópia histórica

**Contexto** — M06, M08, M10 e M13. [`CartContext.tsx:66`](../../frontend/src/contexts/CartContext.tsx#L66) recupera itens locais e [`CartContext.tsx:220`](../../frontend/src/contexts/CartContext.tsx#L220) condiciona a aplicação do resultado remoto. O [`checkout:375`](../../frontend/src/app/checkout/page.tsx#L375) limpa o carrinho antes de iniciar o pagamento. O [`OrderMapper:112`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/mapper/OrderMapper.java#L112) conserva os dados de entrega.

**Alternativas** — copiar todo o formulário para o armazenamento do navegador aumenta a exposição de dados pessoais. Recriar o carrinho após cada autenticação pode somar quantidades, pois [`Cart:64`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Cart.java#L64) incrementa itens repetidos. Consultar sempre o endereço atual para mostrar pedidos antigos mudaria a história da compra.

**Proposta** — preservar a referência do carrinho durante a identificação e reconciliar a cópia local com o servidor. Uma resposta vazia confirmada prevalece sobre uma cópia antiga, salvo operação local pendente identificada. Diferenciar ausência de itens de indisponibilidade. Vincular a retomada ao contexto do carrinho antes da conversão, sem usar o ID isolado para dar acesso a dados privados. Limpar estado privado ao sair. Evitar persistir perfil, CPF, endereço ou credenciais junto aos itens.

**Entrega** — carregar endereço cadastral quando marcado, permitir outro endereço ou destino informado e copiar para o pedido o destino efetivamente confirmado. Preservar também valores, itens, contato e serviço de frete da compra. Alterações de cadastro atingem seleções futuras. Após a conversão, a referência de retomada é o pedido autorizado, mesmo se a preferência de pagamento falhar.

**Custo e revisão** — explicitar estados de retomada na interface. Testar confirmação na mesma navegação, limpeza em outra aba, troca de usuário, mudança de principal e edição após a compra. Q02, Q03 e Q06 ainda condicionam retorno em outro dispositivo, persistência de destino avulso e alteração de preço.

### V2-ADR-08 · Fazer a cotação corresponder à compra revisada

**Contexto** — M08 a M10. [`CreateShippingQuoteUseCase:49`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CreateShippingQuoteUseCase.java#L49) cria uma opção temporária, [`ShippingQuote:73`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuote.java#L73) aceita seleção em `CREATED` e [`Order:165`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Order.java#L165) verifica a referência do carrinho. A seleção e a consulta posterior têm condições diferentes, conforme a [tabela de frete](04-REGRAS-DE-NEGOCIO.md#cotação-na-v1).

**Alternativas** — confiar no estado da página deixa outras entradas sem a verificação. Recalcular remotamente dentro de toda conversão prolonga a transação e pode alterar o valor já aceito.

**Proposta** — aproveitar os itens e o destino da cotação. Permitir seleção apenas de serviço efetivamente calculado. Na conversão, comparar titularidade do contexto de compra, carrinho, composição, quantidades, pesos, valores relevantes, CEP normalizado, serviço selecionado e prazo. Invalidar a seleção ao mudar o destino de entrega. Ler o preço somente depois de validar a opção. Fazer a consulta de retomada distinguir seleção vigente de cotação inválida.

Manter o filtro de transportadoras e serviços de `46e1ae4`. No [`MelhorEnvioShippingCalculator:123`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/melhorenvio/MelhorEnvioShippingCalculator.java#L123) converter a unidade uma única vez para [quilogramas, conforme o Melhor Envio][me]. Manter o serviço e o prazo exibidos consistentes com a resposta aceita.

**Custo e revisão** — uma cotação antiga pode exigir nova escolha. Confirmar que 500 g e 0,5 kg produzem a mesma entrada, que indisponibilidade não vira gratuidade e que uma opção calculada gratuita continua distinguível da provisória. Q08 define exceções, prazo e tratamento da ausência de serviço. Não ativar uma nova modalidade por conveniência técnica.

### V2-ADR-09 · Garantir uma conversão por carrinho

**Contexto** — M08, M09 e M10. [`ConvertCartToOrderUseCase:54`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ConvertCartToOrderUseCase.java#L54) lê o estado e só depois salva pedido e carrinho. [`Cart:135`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Cart.java#L135) recebe IDs ativos, enquanto [`ValidateCartUseCase:114`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ValidateCartUseCase.java#L114) lê o saldo separadamente.

**Alternativas** — desabilitar o botão ajuda na interface e não cobre duas abas. Um bloqueio global serializaria compras de carrinhos independentes. Uma restrição única sozinha impede segunda gravação, mas exige tratar a resposta e a concorrência com alterações de itens.

**Proposta** — em transação curta, serializar a conversão e as mutações do mesmo carrinho pela mesma regra de acesso à linha do carrinho. Recarregar e validar conta ativa, confirmação do e-mail, CPF, telefone, endereço, composição, preços, saldo, destino e cotação. O servidor determina o total. Divergência relevante volta à revisão conforme Q06. Gravar pedido com titular, itens, cópias históricas e carrinho convertido na mesma transação. Usar a unicidade de V2-ADR-03 como proteção adicional.

Se o cliente repetir a solicitação após perda da resposta, recuperar o pedido original apenas para o mesmo titular e intenção compatível. Tratar divergência sem devolver dados de outra conta. Preservar a rejeição da rota legada em [`CartController:56`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/CartController.java#L56) enquanto houver consumidores desconhecidos.

**Custo e revisão** — chamadas para frete, SMTP e Mercado Pago ficam fora do trecho que bloqueia o carrinho. Testar conversão concorrente com edição de quantidade e com segunda confirmação. Uma falha antes da confirmação da transação preserva o carrinho. A verificação de saldo nessa etapa não constitui reserva. A política de compromisso depende de Q09. Referências de [isolamento][iso] e [bloqueios no PostgreSQL 17][locks].

### V2-ADR-10 · Manter a identidade de cada tentativa de pagamento

**Contexto** — M10 e M12. [`CreatePaymentUseCase:42`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CreatePaymentUseCase.java#L42) verifica pagamentos ativos. [`Order:235`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Order.java#L235) impede trocar a referência. [`ProcessPaymentUseCase:39`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessPaymentUseCase.java#L39) recusa reprocessar quando a referência externa já existe e [`MercadoPagoPaymentService:89`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/mercadopago/MercadoPagoPaymentService.java#L89) envia o ID local como referência.

**Alternativas** — sobrescrever a referência anterior simplificaria a consulta corrente, mas impediria distinguir a notificação tardia de uma tentativa anterior. Criar outro pedido a cada interrupção fragmentaria o histórico e repetiria a conversão.

**Proposta** — usar o pagamento local como tentativa identificável e o pedido como compra estável. Manter o histórico por pedido. Em transação curta, decidir se há uma tentativa ativa ou se uma nova é permitida. Registrar o vínculo estável antes da chamada externa. Criar a preferência fora da transação e registrar o resultado em outra transação, sem sobrescrever uma aprovação que possa ter chegado antes. Distinguir referência local, identificador de preferência e identificador do pagamento no provedor.

**Recuperação** — perante resposta perdida, tratar o resultado como desconhecido. Verificar qual consulta ou reconciliação o produto contratado permite antes de repetir uma chamada com efeitos. Caso não haja confirmação suficiente, manter a pendência visível ao atendimento. Preservar a referência consumida pelas telas durante a transição. Não assumir que uma chave de idempotência seja suportada por toda operação do provedor.

**Custo e revisão** — se Q10 permitir mais de uma tentativa, definir qual fica ativa, como impor essa condição sob concorrência e como tratar aprovação posterior de outra. Se a política for tentativa única, manter o limite e definir a retomada. Validar o escopo único da referência externa inclusive para registros antigos antes de restringir a base.

### V2-ADR-11 · Conciliar aprovação e estoque com efeitos controlados

**Contexto** — M11 e M12. [`WebhookController:60`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/WebhookController.java#L60) responde sucesso mesmo no bloco de falha. [`ProcessMercadoPagoWebhookUseCase:53`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L53) retorna para pagamento já aprovado e [`ProcessMercadoPagoWebhookUseCase:80`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L80) expira o pedido em memória antes de lançar exceção. O [`ProcessMercadoPagoWebhookUseCaseTest:315`](../../backend/src/test/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCaseTest.java#L315) verifica o objeto local.

**Alternativas** — processar tudo dentro de uma chamada HTTP e da mesma transação acopla o tempo do provedor à retenção de recursos. Criar um serviço e um broker separados exigiria nova operação distribuída. Para o porte observado, propor um registro recuperável de notificações no próprio PostgreSQL e processamento na mesma aplicação.

**Fluxo proposto para a V2**

```mermaid
sequenceDiagram
    participant MP as Mercado Pago
    participant API as API da loja
    participant DB as PostgreSQL
    participant P as Processamento na aplicação
    MP->>API: Notificação
    API->>API: Conferir origem e dados exigidos
    API->>DB: Gravar recebimento recuperável
    DB-->>API: Gravação confirmada
    API-->>MP: Acusar recebimento conforme contrato
    P->>MP: Consultar situação externa
    MP-->>P: Referência, estado, moeda e valor
    P->>DB: Conferir compra e efeitos já aplicados
    alt Aprovação válida com saldo
        P->>DB: Baixa, confirmação e aviso pendente na mesma transação
    else Efeito anteriormente concluído
        P->>DB: Registrar repetição sem nova baixa
    else Divergência ou falta de saldo
        P->>DB: Registrar pendência sem confirmar a compra
    else Recusa sem aprovação anterior
        P->>DB: Atualizar tentativa sem baixa nem aviso de aprovação
    end
```

1. Validar a [origem da notificação][mp] conforme a modalidade configurada. Confirmar recebimento só após aceitação recuperável. Definir respostas para entrada inválida, evento ignorado e falha de persistência conforme o contrato vigente. Não registrar o corpo integral por padrão.
2. Consultar o provedor sem manter bloqueios locais. Antes de produzir efeitos, [comparar referência, total e moeda][gateway]. Distinguir aviso repetido de nova mudança de estado do mesmo pagamento. Deduplicar somente por ID do pagamento na entrada poderia eliminar uma aprovação posterior a um aviso pendente.
3. Na gravação local, coordenar pelo pedido e pela tentativa. Propor bloqueio das linhas de livros em ordem estável de identificadores. Verificar **todos** os saldos antes de alterar qualquer item. Aplicar a mesma disciplina aos ajustes administrativos e à edição geral do livro. Evitar que uma edição de metadados com saldo desatualizado sobrescreva uma baixa.
4. Registrar uma única confirmação comercial por pedido e um único aviso lógico. Se duas tentativas externas forem aprovadas, identificar ambas, impedir segunda baixa e encaminhar a divergência para conciliação. Se faltar saldo, preservar o fato financeiro e a pendência sem depender de uma gravação revertida. O tratamento comercial continua em Q09 e Q10.

**Custo e revisão** — o registro recuperável exige controle de tentativas, retomada após interrupção, retenção e alertas. P02, P03 e P08 permanecem abertos. Medir contenção e comparar com atualização condicional se o bloqueio for caro. Provar com duas transações reais os três casos distintos de repetição da aprovação, duas vendas da última unidade e falha no segundo livro. Se Q09 determinar reserva antecipada, revisar V2-ADR-09 e este fluxo para não descontar duas vezes.

## Mensagens, capas e contratos

### V2-ADR-12 · Usar SMTP local e separar a gravação do envio

**Contexto** — M05 e M11. O [`pom.xml:78`](../../backend/pom.xml#L78) já inclui Mail e Thymeleaf. [`MockEmailService:11`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/email/MockEmailService.java#L11) atende local, dev e test. [`GmailEmailService:18`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/email/GmailEmailService.java#L18) atende staging e prod. [`MailSenderConfiguration:13`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/config/MailSenderConfiguration.java#L13) configura o remetente e [`EmailDispatchService:25`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/service/EmailDispatchService.java#L25) agenda a tarefa em memória. Alterar apenas o host SMTP local deixaria o adaptador simulado ativo.

**Alternativas** — enviar dentro da transação coloca o resultado do pedido na dependência do SMTP. Um [listener após o commit][event] evita avisos de uma transação revertida, porém sozinho não recupera uma interrupção entre a gravação e o envio. Um serviço de mensageria separado adicionaria outra dependência operacional.

**Proposta** — manter `EmailSender` e a renderização Thymeleaf. Selecionar o adaptador SMTP no desenvolvimento integrado ao Mailpit, conservar um simulador nos testes rápidos e verificar que haja uma única implementação ativa por perfil. Reaproveitar os dois modelos de compra e preparar três mensagens HTML de conta com identidade da livraria. A entrega externa da V2 fica sujeita a definição de provedor e validação por ambiente.

| Mensagem | O que autoriza o envio | Cuidados de recuperação |
| --- | --- | --- |
| Confirmação de e-mail | Cadastro ou reenvio autorizado | Conferir conta, e-mail de destino e ação vigente. Falha de envio mantém confirmação pendente e acesso ao painel. |
| Recuperação de senha | Solicitação elegível | Resposta pública uniforme. Separar a finalidade da confirmação. A solicitação por si só não altera a senha. |
| Senha alterada | Alteração ou redefinição concluída | Avisar sem incluir senha ou link reutilizável. |
| Pedido criado | Conversão confirmada | Retomada do pagamento não cria outro aviso de pedido. |
| Pagamento aprovado | Confirmação comercial efetivada | Repetição do evento não agenda novo aviso. Aprovação com pendência segue Q09. |

**Recuperação proposta** — para avisos de compra, registrar a intenção de envio na transação comercial, com chave por evento e processamento posterior na própria aplicação. A [caixa de saída transacional][outbox] custa persistência, limpeza e monitoramento. Se o servidor SMTP aceitar a mensagem e a confirmação se perder, uma repetição pode duplicá-la. A unicidade da intenção não garante entrega física exatamente uma vez. Medir e definir o tratamento de envio incerto em P03 e P08.

Para links de conta, propor ação vinculada ao destinatário e finalidade, com expiração e consumo único conforme [OWASP][forgot]. Preferir geração no momento do despacho e reenvio controlado em caso de falha, sem persistir o link completo em filas, métricas ou logs. Definir em Q02 e P01 a validade e a relação entre ações anteriores e reenvios.

**Validação local** — candidata [Mailpit v1.35.1][mver], imagem `axllent/mailpit:v1.35.1` no Compose local. Usar a rede interna para SMTP quando a aplicação estiver em contêiner. Se executada na máquina, limitar a publicação local ao necessário. As [portas padrão][mail] são 1025 para SMTP e 8025 para inspeção. Não encaminhar mensagens de teste a endereços reais. Definir tempos de conexão, leitura e escrita considerando o [remetente do Spring Boot 3.5][sboot] e a configuração própria. Inspecionar as cinco mensagens com dados sintéticos e simular SMTP indisponível.

### V2-ADR-13 · Armazenar capas no PGSTY SILO e manter URLs antigas durante a transição

**Contexto** — M07 e M15. [`admin/books/new:547`](../../frontend/src/app/admin/books/new/page.tsx#L547) e [`admin/books/[id]/edit:566`](../../frontend/src/app/admin/books/%5Bid%5D/edit/page.tsx#L566) recebem URL. [`BookEntity:34`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/entity/BookEntity.java#L34) persiste `photo_url`. [`next.config.ts:50`](../../frontend/next.config.ts#L50) aceita origens amplas. A decisão DEC-030 fixa o PGSTY SILO.

Na cópia local de `ff-realestate` consultada, revisão `bf85aff`, `docker-compose.local.yml` nas linhas 23 e 42 usa imagens MinIO. O `api/pom.xml` nas linhas 98–100 declara o cliente MinIO. O `MinioPhotoAdapter` na linha 14 implementa contratos de envio e exclusão. Essa separação serve como referência de organização. A compatibilidade com SILO precisa de validação própria. Nenhum valor de configuração desse projeto deve ser copiado.

**Alternativas** — envio direto do navegador por URL temporária reduz tráfego pela aplicação, mas requer autorização temporária, tratamento de objetos incompletos e validação do vínculo. Para uma capa por livro, propor envio pela API administrativa. A API recebe o custo da transferência e da validação. Reavaliar se as medições justificarem outro caminho.

| Componente | Proposta para prova local futura | Verificação antes de adotar |
| --- | --- | --- |
| Serviço de objetos | [PGSTY SILO][silo], imagem `pgsty/silo:RELEASE.2026-12-16T00-00-00Z` conforme [release publicada][sver]. Volume persistente em `/data`, API S3 na porta 9000, console separado em 9001. | Confirmar imagem e digest para a plataforma, política de acesso, persistência após recriação e recuperação do volume. |
| Cliente Java | Avaliar primeiro o módulo S3 do [AWS SDK for Java 2.x, candidato 2.61.7][aver], com [BOM Maven][awsbom]. Comparar com o cliente MinIO se a integração justificar outra dependência. | Verificar resolução no Java 25 e Spring Boot 3.5.9, [endpoint local explícito][sdk], região e [endereçamento por caminho][s3path]. Exercitar gravação, leitura e remoção no SILO. |
| Autorização | Bucket próprio privado. Dar à API somente as permissões necessárias sobre as capas. Oferecer leitura pública pela aplicação para a chave já publicada do livro. | O navegador não recebe credenciais nem seleciona livremente uma chave do bucket. Verificar leitura pública, negação de escrita e ausência de acesso ao console. |

**Ciclo de vida proposto**

1. Autorizar administrador, conferir tamanho, formato real, dimensões e pixels antes de aceitar o arquivo. Gerar a chave no servidor. P06 permanece sem valores definidos. Seguir os [critérios defensivos para arquivos][upload].
2. Enviar para uma chave nova e verificar leitura. Gravar a associação ao livro com controle de edição concorrente. Uma substituição só publica a nova capa quando a gravação local termina com sucesso.
3. Manter uma única referência ativa. Se o banco falhar, preservar a anterior e identificar o objeto novo sem vínculo. Após troca ou remoção confirmada, verificar que nenhum registro utiliza a chave antiga antes do descarte. Nunca apagar URL externa.
4. Durante a transição, resolver a capa pela chave publicada, pela URL legada ainda válida ou pela imagem padrão. A remoção explícita deve impedir que a URL antiga reapareça. Usar endereço de leitura com versão da capa para invalidar cache. Inventariar origens antes de restringir a configuração de imagens.

**Custo e revisão** — o PostgreSQL e o bucket não compartilham uma transação. Testar falha em cada passo e duas edições concorrentes, além da restauração conjunta prevista em P05. Adiar a importação em massa das URLs. A escolha do SDK, o digest e a compatibilidade efetiva seguem pendentes de ensaio. As versões citadas são candidatas documentais.

### V2-ADR-14 · Manter contratos pequenos e previsíveis entre API e telas

**Contexto** — M07, M12, M13 e M14. [`PageResponse:5`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/PageResponse.java#L5) fornece `totalElements` e [`livros:58`](../../frontend/src/app/livros/page.tsx#L58) espera `totalPages`. [`BookCatalogResponse:6`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/BookCatalogResponse.java#L6) omite o saldo usado na listagem. [`ListOrdersUseCase:25`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ListOrdersUseCase.java#L25) percorre entidades para a resposta. [`GetDashboardMetricsUseCase:78`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetDashboardMetricsUseCase.java#L78) e [`OrderItemJpaRepository:17`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/repository/OrderItemJpaRepository.java#L17) calculam vendas a partir da criação do pedido.

**Alternativas** — reutilizar a entidade inteira em toda tela leva detalhes de persistência à interface e amplia os dados transferidos. Criar uma segunda API completa duplicaria os caminhos que já atendem à V2.

**Proposta** — evoluir contratos por consumidor e validar os dois lados na mesma entrega. Manter nomes e formatos compatíveis enquanto houver consumidores dependentes. Versionar um contrato específico se a migração coordenada for inviável.

| Área | Direção proposta | Condição de revisão |
| --- | --- | --- |
| Catálogo | Calcular o número de páginas a partir de `size` e `totalElements` em um adaptador compartilhado. Oferecer disponibilidade suficiente para os controles atuais. Filtrar por autor antes do corte e mapear ordenação pública para campos válidos. | Testar busca com várias páginas, saldo zero, autor somente na página seguinte e preço crescente e decrescente. |
| Autores, livros e saldo | Uniformizar verificações equivalentes na edição e na mudança de status. Separar definição de saldo de entrada e saída. | A política de autores e os limites de estoque dependem de Q05 e Q07. |
| Erros e datas | Preservar 400 com erros de campo e 422 com mensagem de negócio na transição. Usar um extrator no frontend. Tratar referências ausentes e datas legadas explicitamente. | Conferir [`GlobalExceptionHandler:78`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/exception/GlobalExceptionHandler.java#L78), [`api-client.ts:197`](../../frontend/src/lib/api-client.ts#L197) e o formato de [`OrderDTOMapper:21`](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/mapper/OrderDTOMapper.java#L21) antes de alterar tipos. Não inventar fuso para valores sem essa informação. |
| Painel | Resumo paginado por titular e detalhe sob demanda. Uma consulta periódica por recurso na tela, com cancelamento ou descarte de resposta obsoleta e aviso quando o estado estiver desatualizado. | Pedido sem pagamento, estado final, troca de conta e retorno com rede lenta. |
| Atendimento | Manter acesso administrativo aos relatórios. Conferir os binários Jasper e as views com dados históricos. Definir elegibilidade antes do limite do ranking. | Complemento legível na etiqueta. Período e estados coerentes com Q11. Comparar custo SQL antes de mudar carregamento. |

**Custo e revisão** — contratos separados exigem verificação conjunta da API e da interface. Medir páginas e cardinalidades antes de adotar otimizações. Incluir teclado, foco, anúncio de erros, largura de 320 pixels CSS e navegadores de P09.

### V2-ADR-15 · Separar configurações, evidência operacional e recuperação

**Contexto** — M01, M02 e M16. O achado [SEG-01](06-DEBITOS-TECNICOS.md#L58) exige tratamento privado. O [workflow](../../.github/workflows/deploy.yml#L35) já separa verificações e publicação. O [interceptor de frete](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/gateway/melhorenvio/config/MelhorEnvioLoggingInterceptor.java#L43) pode incluir cabeçalhos e conteúdo nos registros de diagnóstico.

**Alternativas** — reaproveitar segredos entre ambientes facilita a configuração e amplia o impacto de uma exposição. Registrar mensagens integrais facilita uma investigação pontual, mas mistura dados pessoais e operacionais. Introduzir outro serviço de monitoramento agora exigiria operação adicional sem metas acordadas.

**Proposta** — separar configurações públicas e segredos de execução por serviço e ambiente. Fornecer material sensível fora do repositório e do pacote do navegador. Tratar inventário, alcance, [rotação][secret] e eventual saneamento de histórico como ações distintas. Preservar a configuração existente de deploy até validar o impacto nas duas aplicações.

Usar identificadores técnicos para correlacionar pedido, tentativa, notificação e mensagem. Aplicar uma lista de campos permitidos e as [exclusões de dados sensíveis][logs]. Acompanhar atraso de conciliação, erros de frete, pendências de envio e falhas de publicação de capas. Manter acesso operacional restrito. Preservar informação de falha sem copiar payloads de clientes.

**Custo e revisão** — definir tempos e tentativas por operação, incluindo o prazo do navegador. Evitar repetir efeitos com resultado desconhecido. Usar P03, P04, P07 e P08 para julgar latência, carga, disponibilidade e alertas. Ensaiar restauração isolada do banco e dos objetos, conferindo pedidos, saldos, vínculos e capas em P05. Uma reversão de versão não desfaz pagamentos externos nem recompõe dados perdidos.

## Pendências e passagem para a etapa 00.09

| Evidência a especificar no plano de testes | Registros envolvidos |
| --- | --- |
| Cadastro público sem privilégios administrativos, CPF único, troca de conta, duas sessões renováveis antes do bloqueio e transição de tokens antigos | V2-ADR-02 a V2-ADR-06 |
| Retorno com carrinho, confirmação pendente, mudança de endereço, cotação vigente, falha de gravação e repetição da conversão | V2-ADR-07 a V2-ADR-09 |
| Aprovação repetida, duas tentativas no mesmo pedido, aprovação sem saldo, última unidade concorrente e recuperação após interrupção | V2-ADR-10 e V2-ADR-11 |
| Cinco mensagens no Mailpit, falha de SMTP, arquivos recusados, substituição simultânea, URL legada e restauração do SILO | V2-ADR-12 e V2-ADR-13 |
| Build reproduzível, migração de dados sintéticos, contratos HTTP, navegação por teclado, PDFs, indicadores e recuperação operacional | V2-ADR-01, V2-ADR-03, V2-ADR-14 e V2-ADR-15 |

**Limites** — inspeção estática e consulta documental. Nenhuma dependência foi instalada. Não houve build, testes, envio, chamada operacional a provedores, inicialização de serviços, modificação de banco ou decisão final sobre parâmetros. As referências externas aparecem junto aos motivos de cada proposta. A referência do Spring Boot para e-mail abrange a série 3.5, pois a página específica do patch 3.5.9 não pôde ser consultada. O guia de CSRF abrange a série 6.5 e o código de configuração consultado corresponde a 6.5.7.

Após o plano de testes ainda estão previstos o roteiro de entregas, o controle de progresso e a revisão do conjunto. O aviso de passagem ao desenvolvimento precede a primeira mudança de implementação.

[pgc]: https://www.postgresql.org/docs/17/ddl-constraints.html
[partial]: https://www.postgresql.org/docs/17/indexes-partial.html
[tx]: https://docs.spring.io/spring-framework/docs/6.2.15/javadoc-api/org/springframework/transaction/annotation/Transactional.html
[sess]: https://cheatsheetseries.owasp.org/cheatsheets/Session_Management_Cheat_Sheet.html#httponly-attribute
[owasp]: https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html
[csrf]: https://docs.spring.io/spring-security/reference/6.5/servlet/exploits/csrf.html
[csrf657]: https://raw.githubusercontent.com/spring-projects/spring-security/6.5.7/config/src/main/java/org/springframework/security/config/annotation/web/builders/HttpSecurity.java
[me]: https://docs.melhorenvio.com.br/reference/calculo-de-fretes-por-produtos
[iso]: https://www.postgresql.org/docs/17/transaction-iso.html
[locks]: https://www.postgresql.org/docs/17/explicit-locking.html
[mp]: https://www.mercadopago.com.br/developers/pt/docs/checkout-pro-preferences/payment-notifications
[gateway]: https://cheatsheetseries.owasp.org/cheatsheets/Third_Party_Payment_Gateway_Integration_Cheat_Sheet.html
[event]: https://docs.spring.io/spring-framework/docs/6.2.15/javadoc-api/org/springframework/transaction/event/TransactionalEventListener.html
[outbox]: https://docs.aws.amazon.com/prescriptive-guidance/latest/cloud-design-patterns/transactional-outbox.html
[forgot]: https://cheatsheetseries.owasp.org/cheatsheets/Forgot_Password_Cheat_Sheet.html
[mver]: https://github.com/axllent/mailpit/releases/tag/v1.35.1
[mail]: https://mailpit.axllent.org/docs/install/docker/
[sboot]: https://docs.spring.io/spring-boot/3.5/reference/io/email.html
[silo]: https://github.com/pgsty/silo
[sver]: https://github.com/pgsty/silo/releases/tag/RELEASE.2026-12-16T00-00-00Z
[aver]: https://github.com/aws/aws-sdk-java-v2/releases/tag/2.61.7
[awsbom]: https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/setup-project-maven.html
[sdk]: https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/endpoint-config.html
[s3path]: https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/examples-s3.html
[upload]: https://cheatsheetseries.owasp.org/cheatsheets/File_Upload_Cheat_Sheet.html
[secret]: https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html
[logs]: https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html#data-to-exclude
