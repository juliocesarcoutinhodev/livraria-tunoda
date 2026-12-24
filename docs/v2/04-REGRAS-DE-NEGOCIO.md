# 04 · Regras de negócio da Livraria Tunoda V2

[Índice da V2](README.md) · [Diagnóstico da V1](01-DIAGNOSTICO-V1.md) · [Escopo aprovado](02-ESCOPO-V2.md) · [Requisitos funcionais](03-REQUISITOS-FUNCIONAIS.md) · Etapa 00.04 · 24/12/2026

Uma conta ativa permite acessar o painel mesmo com o e-mail pendente. Para criar o pedido, o cliente precisa também confirmar o e-mail e completar o cadastro. O pedido mantém os dados da compra e o vínculo com seu titular. O pagamento tem estado próprio e pode continuar pendente depois da criação do pedido.

## Como interpretar as regras

| Classificação | Alcance |
| --- | --- |
| Aprovada | Decisão explícita do levantamento ou condição já registrada no escopo aprovado. |
| V1 | Comportamento observado no código de referência `b23afd4`. Serve para avaliar compatibilidade. Quando há caminhos divergentes, a política fica em aberto. |
| Proposta | Interpretação para tornar verificável um requisito ou corrigir uma inconsistência. Requer validação antes de virar política comercial. |

Os códigos `RN` identificam regras. A coluna de origem remete às decisões `DEC`, aos requisitos `RF` e aos achados do diagnóstico. `Q` identifica uma questão pendente na [lista de decisões em aberto](#decisões-em-aberto). A evolução incremental de `DEC-003` orienta o planejamento técnico.

A verificação da V1 foi estática. Os estados descritos no modelo Java mostram quais operações ele admite. A persistência efetiva após falhas, os efeitos de concorrência e a disponibilidade de operações na interface exigem verificações próprias.

## Conta, identificação e sessão

| Regra | Classificação | Condição e resultado | Origem e requisitos afetados |
| --- | --- | --- | --- |
| RN-CLI-001 | Aprovada | O visitante pode abrir conta na loja ou durante o checkout com nome completo, e-mail, senha e confirmação. CPF, telefone e endereço ficam para a complementação. | DEC-004, DEC-006, DEC-007, DEC-008 · RF-CLI-001, RF-CAR-002 |
| RN-CLI-002 | Aprovada | A conta ativa permite login, saída, acesso ao painel e complementação cadastral antes de confirmar o e-mail. | DEC-014, DEC-019 · RF-CLI-002, RF-CLI-004, RF-CLI-007, RF-PAI-001 |
| RN-CLI-003 | Aprovada | A criação do pedido exige sessão de cliente válida, conta ativa, e-mail confirmado, CPF, telefone e endereço. Confirmar o e-mail não supre dados ausentes. | DEC-005, DEC-008, DEC-009, DEC-020 · RF-CLI-003, RF-CLI-004, RF-CHK-003, RF-CHK-004 |
| RN-CLI-004 | Aprovada | Um CPF pode pertencer a uma única conta. A restrição passa a ser aplicável no momento da associação. Uma conta sem CPF ainda pode acessar o painel. | DEC-009, DEC-010 · RF-CLI-004, RF-CHK-003 |
| RN-CLI-005 | Proposta | Comparar o CPF independentemente da pontuação. Se duas contas tentarem associar o mesmo documento, aceitar no máximo uma associação e preservar a titularidade existente. A resolução de conflitos depende de Q01. | RF-CLI-004, RF-CHK-003 |
| RN-CLI-006 | Aprovada | O cliente pode recuperar a senha por e-mail ou alterá-la no painel. Uma mudança concluída gera aviso ao cliente. | DEC-014, DEC-017, DEC-021 · RF-CLI-005, RF-CLI-006, RF-MSG-001 |
| RN-CLI-007 | Proposta | Solicitar recuperação não altera a senha. Uma ação inválida, uma confirmação de senha divergente ou uma falha na alteração mantém a credencial anterior e não gera aviso de sucesso. | RF-CLI-001, RF-CLI-005, RF-CLI-006, RF-MSG-001 |
| RN-CLI-008 | Aprovada | O administrador pode bloquear e desbloquear clientes. O bloqueio encerra todas as sessões da conta, impede login e renovação e preserva cadastro e pedidos. A navegação pública continua disponível. | DEC-025, DEC-026 · RF-CLI-002, RF-ADM-002, RF-ADM-003, RF-CHK-003 |
| RN-CLI-009 | Proposta | Sair encerra o acesso da sessão atual. Desbloquear exige novo login, mantém pendências anteriores e não reativa sessões encerradas. O bloqueio de uma conta não afeta outra. | SEG-03 · RF-CLI-007, RF-ADM-002, RF-ADM-003 |

### Decisão no instante da compra

A tabela considera um carrinho válido com itens disponíveis e frete resolvido quando exigido. “Completo” inclui os dados da RN-CLI-003. Cada linha vale também para uma tentativa de finalizar a compra a partir de uma página aberta anteriormente.

| Sessão e conta | E-mail confirmado | Cadastro completo | Painel | Resultado da tentativa |
| --- | --- | --- | --- | --- |
| Sem sessão válida | Qualquer | Qualquer | Exigir entrada | Pedir login ou cadastro. Não criar pedido. |
| Conta bloqueada, mesmo com sessão anterior | Qualquer | Qualquer | Negar | Negar a compra. |
| Ativa e autenticada | Não | Não | Permitir | Exigir confirmação e complementação. |
| Ativa e autenticada | Não | Sim | Permitir | Exigir confirmação. |
| Ativa e autenticada | Sim | Não | Permitir | Solicitar os dados faltantes. |
| Ativa e autenticada | Sim | Sim | Permitir | Permitir a criação do pedido para o titular. |

Na V1, [UserRole](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/vo/UserRole.java#L12) contém apenas `ADMIN`. [LoginUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/LoginUseCase.java#L69) e [RefreshTokenUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/RefreshTokenUseCase.java#L98) consultam o bloqueio. Isso não demonstra o encerramento de todas as sessões já emitidas, exigido na V2.

## Endereços, titularidade e histórico

| Regra | Classificação | Condição e resultado | Origem e requisitos afetados |
| --- | --- | --- | --- |
| RN-END-001 | Aprovada | O cliente pode consultar, cadastrar, editar e excluir os próprios endereços. Pode manter vários, com no máximo um principal por vez. A exclusão do principal ou do último depende de Q03. | DEC-011, DEC-012 · RF-END-001, RF-END-002, RF-END-003 |
| RN-END-002 | Aprovada | Com a opção “Usar o endereço cadastral para entrega” marcada, esse endereço será o destino. Ao desmarcar, o cliente pode selecionar outro endereço ou informar um novo. | DEC-013 · RF-END-001, RF-CHK-001, RF-CHK-002 |
| RN-END-003 | Proposta | Trocar o destino de uma compra não troca automaticamente o endereço principal nem sobrescreve o cadastro. O endereço cadastral e o principal podem ter funções diferentes. Ver Q03. | RF-END-003, RF-CHK-001 |
| RN-END-004 | V1 | No corpo do checkout, rua, número, bairro, cidade, estado e CEP são obrigatórios. O complemento é opcional. | DEC-001 · RF-END-001, RF-CHK-001 |
| RN-PED-001 | Aprovada | Um pedido novo pertence à conta autenticada que o criou. O painel reúne as compras vinculadas a essa conta, inclusive antigas. Alterar o cadastro não muda os dados históricos da compra. | DEC-005, DEC-014, DEC-015 · RF-CHK-004, RF-END-002, RF-PAI-001, RF-PAI-002 |
| RN-PED-002 | Aprovada | A consulta pelo cliente exige vínculo com o pedido, tanto para o detalhe como para o pagamento. Isso inclui links recebidos, retorno do provedor e atualizações periódicas. O identificador sozinho não libera dados privados. | DEC-015, DEC-016, SEG-02 · RF-PAI-002, RF-PAI-003, RF-PAG-001 |
| RN-PED-003 | Aprovada | O titular pode consultar itens, quantidades, valores, frete, destino e situações do pedido, pagamento e entrega conforme os dados disponíveis. | DEC-014, DEC-016 · RF-PAI-001, RF-PAI-003 |
| RN-PED-004 | Aprovada | A administração pode listar e pesquisar clientes, consultar cadastro e compras e manter o acesso aos detalhes, relatórios e etiquetas. O papel de cliente não concede essas permissões. | DEC-001, DEC-024 · RF-ADM-001, RF-ADM-005 |
| RN-PED-005 | Proposta | Manter sem atribuição automática os pedidos de desenvolvimento sem vínculo conhecido. Coincidência de e-mail, isoladamente, não transfere uma compra para outra conta. Ver Q04. | RF-PAI-002, RF-PAI-003, RF-ADM-001 |

**Referências da V1.** [CheckoutRequest](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/CheckoutRequest.java) define os campos de entrega. [Order.createFromCartWithShipping](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Order.java#L161) copia títulos, quantidades e preços e monta o endereço do pedido. O [diagnóstico da consulta compartilhada](01-DIAGNOSTICO-V1.md) mostra por que as permissões do comprador e do administrador precisam ser verificadas separadamente.

**Exemplo de aplicação.** Um cliente recebe o pedido A no endereço X e depois escolhe Y como principal. A consulta de A deve continuar exibindo X. Se o destino do próximo carrinho mudar de X para Y, a seleção anterior de frete precisa ser revista conforme RN-FRE-003.

## Catálogo, carrinho e estoque

| Regra | Classificação | Condição e resultado | Origem e requisitos afetados |
| --- | --- | --- | --- |
| RN-CAT-001 | V1 | O catálogo público lista livros ativos e o detalhe exige livro ativo. Um livro pode estar ativo com estoque zero. | DEC-001 · RF-CAT-001, RF-ADM-004 |
| RN-CAT-002 | V1 | Na criação e edição de livros, são exigidos título de até 300 caracteres, descrição, preço e peso positivos, unidade de peso, estoque não negativo e ao menos um autor. Os autores informados precisam existir e estar ativos. | DEC-001 · RF-ADM-004 |
| RN-CAT-003 | V1 | A mudança específica de status impede inativar autor com livro ativo. A edição geral recebe o status sem a mesma verificação. A ação de ativar um livro exige pelo menos um autor ativo. Ver Q05. | CAT-01 · RF-ADM-004 |
| RN-CAT-004 | Proposta | Aplicar a mesma política de inativação de autor em todos os caminhos. Distinguir visibilidade e disponibilidade para compra e refletir o mesmo saldo na gestão e na loja. | DEC-002, API-01, CAT-01 · RF-CAT-001, RF-CAR-001, RF-ADM-004 |
| RN-CAR-001 | V1 | Somente carrinhos ativos aceitam alterações. Quantidades são positivas. Adicionar novamente o mesmo livro soma unidades ao item existente. Atualizar quantidade substitui o valor anterior. Para retirar o livro, existe uma operação de remoção. | DEC-001 · RF-CAR-001 |
| RN-CAR-002 | V1 | O subtotal é a soma dos preços unitários registrados nos itens multiplicados pelas quantidades. O carrinho vazio tem subtotal zero. O código usa a moeda do primeiro item quando há itens. Ver Q06. | RF-CAR-001, RF-CHK-004, RF-PAG-001 |
| RN-CAR-003 | Aprovada | O visitante pode navegar, montar o carrinho e iniciar o checkout. A passagem por cadastro, login ou confirmação de e-mail preserva o carrinho. | DEC-001, DEC-005, DEC-006 · RF-CAT-001, RF-CAR-002 |
| RN-CAR-004 | Proposta | Retomar a compra não duplica itens. Uma limpeza confirmada não pode ser desfeita pelo carregamento de uma cópia antiga do navegador. Revalidar itens que mudaram de disponibilidade. | RF-CAR-001, RF-CAR-002, RF-CHK-003 |
| RN-EST-001 | V1 | O estoque admite saldo zero. Entradas e saídas exigem quantidades positivas. A retirada não pode superar o saldo. Há divergência ao definir o saldo absoluto como zero. Ver Q07. | RF-ADM-004, RF-PAG-002 |
| RN-EST-002 | Proposta | Recusar a inclusão de livro indisponível e verificar o estoque novamente na criação do pedido. Se faltar quantidade, identificar o item e permitir ajuste sem criar pedido ou iniciar pagamento. Essa validação não reserva unidades. | EST-01 · RF-CAT-001, RF-CAR-001, RF-CHK-003, RF-PAG-001 |

### Evidências e diferenças entre caminhos

- **Estoque baixo.** Com cinco unidades, o livro entra no [filtro administrativo abaixo de dez](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/repository/BookJpaRepository.java#L34), fica fora da [faixa abaixo de cinco na lista administrativa](../../frontend/src/app/admin/books/page.tsx#L216) e atende à condição de [até cinco no detalhe público](../../frontend/src/app/livros/%5Bid%5D/page.tsx#L306). A intenção de usar limites diferentes para públicos distintos depende de Q07.
- **Catálogo.** [ListActiveBooksUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ListActiveBooksUseCase.java#L33) e [GetBookDetailUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetBookDetailUseCase.java#L45) verificam a situação do livro. [Book.create](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Book.java#L52) inicia o livro ativo. [CreateBookRequest](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/CreateBookRequest.java) e [UpdateBookRequest](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/UpdateBookRequest.java) aceitam saldo zero. Os dois casos de uso verificam os autores durante a [criação](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CreateBookUseCase.java) e a [edição](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/UpdateBookUseCase.java).
- **Autores.** Compare [ChangeAuthorStatusUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ChangeAuthorStatusUseCase.java#L47), [UpdateAuthorUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/UpdateAuthorUseCase.java#L31) e [ChangeBookStatusUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ChangeBookStatusUseCase.java#L54). Com dois autores, dos quais só um está ativo, ativar o livro e editar a lista completa passam por condições diferentes.
- **Estoque zero.** [Book.setStock](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Book.java#L135) aceita zero. O [ajuste administrativo](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/AdminBookController.java#L82) valida [UpdateStockRequest](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/UpdateStockRequest.java), que aplica `@Positive` também à operação `SET`. A [especificação Jakarta Bean Validation 3.0, seções 8.11 e 8.12](https://jakarta.ee/specifications/bean-validation/3.0/jakarta-bean-validation-spec-3.0.html) exclui zero em `@Positive` e o admite em `@PositiveOrZero`. Essa diferença é verificável nas declarações. A resposta HTTP não foi exercitada.
- **Carrinho.** [AddItemToCartUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/AddItemToCartUseCase.java#L35) consulta atividade e preço. [Cart](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Cart.java#L56) acumula quantidades e [CartItem](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/vo/CartItem.java#L63) calcula o subtotal. [ValidateCartUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ValidateCartUseCase.java#L114) lê estoque, enquanto a [conversão do carrinho](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ConvertCartToOrderUseCase.java#L107) busca livros ativos. Uma validação anterior não comprova o saldo no momento da conversão.

## Frete e criação do pedido

| Regra | Classificação | Condição e resultado | Origem e requisitos afetados |
| --- | --- | --- | --- |
| RN-FRE-001 | V1 | A cotação requer carrinho ativo com itens e CEP de destino. O modelo calcula o vencimento em 24 horas a partir da criação e considera expirada a cotação marcada como tal ou cujo prazo já passou. | DEC-032 · RF-CHK-001, RF-CHK-002 |
| RN-FRE-002 | V1 | Para criar pedido com frete, a cotação deve pertencer ao carrinho, estar selecionada e vigente e conter o serviço escolhido. A seleção pode ocorrer ainda em `CREATED`, antes do cálculo. | FRE-01 · RF-CHK-002, RF-CHK-004 |
| RN-FRE-003 | Proposta | Quando houver frete, aceitar apenas opção calculada pelo Melhor Envio para os itens, quantidades e destino atuais. Mudança desses dados ou vencimento exige nova cotação. Uma opção provisória sem cálculo não concede gratuidade. | DEC-002, DEC-032 · RF-CHK-001, RF-CHK-002, RF-CHK-003 |
| RN-CHK-001 | V1 | O carrinho a converter deve estar ativo, com itens, total positivo e livros ativos. O fluxo marca o carrinho como convertido e cria pedido pendente. A V1 também admite um caminho sem cotação no backend. Ver Q08. | RF-CAR-001, RF-CHK-003, RF-CHK-004 |
| RN-CHK-002 | V1 | Na compra com entrega cotada, o total é a soma do subtotal e do preço da opção de frete. O modelo exige subtotal e total positivos e frete não negativo. | RF-CHK-002, RF-CHK-004, RF-PAG-001 |
| RN-CHK-003 | Proposta | Revalidar as condições na criação do pedido. Uma confirmação repetida do mesmo carrinho deve resultar em uma única compra. O pedido permanece consultável se o pagamento falhar na etapa seguinte. | RF-CHK-003, RF-CHK-004, RF-PAG-001, RF-PAI-002 |

### Cotação na V1

| Ação | Comportamento encontrado | Consequência para a V2 |
| --- | --- | --- |
| Criar | [CreateShippingQuoteUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CreateShippingQuoteUseCase.java#L49) insere uma opção provisória de valor zero. [ShippingQuote.create](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuote.java#L50) define `CREATED`. | Diferenciar opção provisória de serviço efetivamente calculado. |
| Calcular | [CalculateShippingUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CalculateShippingUseCase.java#L42) exige `CREATED` e verifica vencimento. [updateCalculatedOptions](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuote.java#L97) aceita uma lista não vazia e leva a `CALCULATED`. | Cobrir indisponibilidade do provedor e ausência de opções. |
| Selecionar | [selectOption](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuote.java#L73) aceita `CREATED`, `CALCULATED` ou `SELECTED`, verifica prazo e código e passa a `SELECTED`. | O estado selecionado isolado não prova que o cálculo ocorreu. |
| Consultar | [GetShippingQuoteUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetShippingQuoteUseCase.java#L29) exige `CALCULATED` e cotação vigente. | A consulta não aceita o estado posterior à seleção. Considerar a retomada do checkout. |
| Converter | [Order](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Order.java#L165) compara o carrinho e chama [validateForOrder](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/ShippingQuote.java#L140). O [checkout da loja](../../frontend/src/app/checkout/page.tsx#L324) exige serviço e cotação. [ConvertCartToOrderUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ConvertCartToOrderUseCase.java#L70) admite ausência de cotação. | A escolha comercial sobre pedidos sem frete continua pendente. |

**Exemplo de cálculo.** Para duas unidades de R$ 30,00, uma de R$ 15,00 e frete de R$ 12,00, o subtotal é R$ 75,00 e o total do pedido é R$ 87,00. A cotação anterior deixa de servir ao cenário proposto se o cliente alterar a quantidade ou o destino.

## Pagamento, pedido e baixa de estoque

| Regra | Classificação | Condição e resultado | Origem e requisitos afetados |
| --- | --- | --- | --- |
| RN-PAG-001 | V1 | A criação do pagamento exige pedido `PENDING` sem pagamento em `CREATED` ou `PENDING`. Usa o total do pedido e o Mercado Pago. O pedido aceita uma única associação de referência. | DEC-032, PAG-02 · RF-PAG-001, RF-CHK-004 |
| RN-PAG-002 | V1 | O processamento cria uma preferência para pagamento sem referência externa e marca o pagamento como pendente. O webhook consulta o provedor e localiza o pagamento pela referência externa. | RF-PAG-001, RF-PAG-002, RF-PAI-003 |
| RN-PAG-003 | V1 | Na aprovação, o fluxo tenta baixar estoque antes de confirmar o pedido. A recusa e o cancelamento do pagamento deixam o pedido pendente. A expiração do pagamento chama a expiração do pedido. | RF-PAG-002, RF-PAI-003, RF-MSG-002 |
| RN-PAG-004 | Proposta | Confirmar uma compra somente se a aprovação corresponder ao pedido, ao valor e à moeda esperados. O retorno do navegador, sozinho, não comprova pagamento. | DEC-002, DEC-032 · RF-PAG-001, RF-PAG-002, RF-PAI-003 |
| RN-PAG-005 | Proposta | Uma aprovação processada mais de uma vez, inclusive em paralelo, deve produzir uma única baixa por item, uma confirmação do pedido e um único aviso de aprovação. Uma recusa sem aprovação não gera esses efeitos. | PAG-01, PAG-04 · RF-PAG-002, RF-MSG-002 |
| RN-EST-003 | Proposta | A compra só pode ser apresentada como confirmada quando a baixa correspondente tiver sido concluída. Se a aprovação externa ocorrer sem saldo suficiente, preservar a distinção entre pagamento aprovado e pedido ainda sem solução. Ver Q09. | EST-01, PAG-04 · RF-PAG-002, RF-PAI-003, RF-ADM-005 |

### Estados observados na V1

A tabela descreve o fluxo em [CreatePaymentUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/CreatePaymentUseCase.java#L37), [ProcessPaymentUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessPaymentUseCase.java#L39) e [ProcessMercadoPagoWebhookUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L35). Cada linha pressupõe que as condições do modelo foram atendidas e que o processamento terminou sem exceção, salvo na última linha.

| Evento | Pagamento local | Pedido | Efeito de estoque |
| --- | --- | --- | --- |
| Criação do pagamento | `CREATED` | `PENDING` com referência | Sem baixa nesse passo |
| Preferência criada e processamento concluído | `PENDING` | `PENDING` | Sem baixa nesse passo |
| Aprovação com saldo suficiente | `APPROVED` | `CONFIRMED` | Retirar as quantidades do pedido |
| Nova notificação com pagamento já lido como aprovado | Continua `APPROVED` | Sem alteração neste fluxo | Retorno antecipado |
| Recusa com motivo | `REJECTED` | Continua `PENDING` | Sem baixa nesse ramo |
| Cancelamento do pagamento pendente | `CANCELLED` | Continua `PENDING` | Sem baixa nesse ramo |
| Expiração com pedido ainda pendente | `EXPIRED` | `EXPIRED` | Sem baixa nesse ramo |
| Exceção na baixa após aprovação externa | Aprovação chamada em memória | Expiração chamada antes da exceção | Conferir em banco o resultado de toda a transação |

O [modelo de pagamento](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Payment.java#L127) aceita aprovação de `CREATED` e `PENDING`. O [modelo de pedido](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Order.java#L245) exige referência para confirmar um pedido pendente. Depois de confirmado, prevê a sequência `CONFIRMED → PROCESSING → SHIPPED → DELIVERED`. O método `cancel` recusa `DELIVERED` e `CANCELLED`. Essas operações do modelo não estabelecem novas permissões de cancelamento ou expedição na V2.

**Recusa e nova tentativa.** A verificação de pagamento ativo deixa de bloquear quando a tentativa anterior é recusada. Porém, [associatePaymentReference](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/domain/model/Order.java#L235) recusa a segunda referência. Logo, `PENDING` no pedido não garante que o comprador consiga pagar novamente. Ver Q10.

**Falha e repetição.** O [controller do webhook](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/web/controller/WebhookController.java#L60) responde com sucesso HTTP mesmo ao capturar exceção do processamento. O [diagnóstico](01-DIAGNOSTICO-V1.md) registra o risco transacional em PAG-04. Uma resposta HTTP de sucesso ou uma alteração em memória não comprova o resultado persistido.

**Cenários a distinguir.** Com três unidades e uma compra de duas, duas notificações da mesma aprovação devem deixar uma unidade conforme RN-PAG-005. Já duas compras diferentes disputando a última unidade exigem uma política comercial de disponibilidade. Evitar uma segunda baixa do mesmo pagamento não resolve essa disputa.

## Comunicação, imagens e indicadores

| Regra | Classificação | Condição e resultado | Origem e requisitos afetados |
| --- | --- | --- | --- |
| RN-MSG-001 | Aprovada | Cadastro gera confirmação de e-mail, recuperação solicitada gera instruções e senha alterada gera aviso. As três mensagens usam HTML com a identidade da loja. Em desenvolvimento, o destino de inspeção é o Mailpit. | DEC-017, DEC-018, DEC-021, DEC-022, DEC-023 · RF-CLI-001, RF-CLI-003, RF-CLI-005, RF-CLI-006, RF-MSG-001 |
| RN-MSG-002 | Aprovada | Preservar as notificações de criação de pedido e aprovação de pagamento. A existência do pedido não equivale à aprovação. | DEC-001, DEC-022 · RF-CHK-004, RF-PAG-002, RF-MSG-002 |
| RN-MSG-003 | Proposta | Os avisos devem refletir eventos concluídos. Falhar no envio de confirmação de conta não confirma o endereço de e-mail. Um pedido cuja criação falhou não deve gerar aviso de criação concluída. | RF-MSG-001, RF-MSG-002 |
| RN-IMG-001 | Aprovada | O administrador pode selecionar, pré-visualizar, enviar, substituir ou remover uma capa. Cada livro tem no máximo uma capa e usa imagem padrão quando não houver arquivo associado. | DEC-027, DEC-028 · RF-ADM-004, RF-IMG-001, RF-IMG-002, RF-IMG-003 |
| RN-IMG-002 | Aprovada | A nova capa é enviada ao bucket da loja e deve aparecer na listagem, no detalhe e na administração. As referências externas existentes continuam visíveis durante a transição. O escopo técnico prevê SILO e Docker Compose local. | DEC-029, DEC-030, DEC-031 · RF-IMG-001, RF-IMG-003, RF-CAT-001 |
| RN-IMG-003 | Proposta | Uma substituição que falhar durante o envio ou a gravação deve preservar a capa anterior. Remover a capa não remove o livro. | RF-IMG-002, RF-IMG-003 |
| RN-ADM-001 | V1 | O ranking de vendidos soma unidades desde uma data de criação do pedido, sem filtro de status. Os rankings de cliques e visualizações agrupam eventos sem filtro temporal. A tela indica um intervalo em dias. | RF-ADM-006 |
| RN-ADM-002 | Proposta | Cada indicador deve aplicar o período comunicado ao administrador e documentar quais estados e datas entram na contagem. Os critérios específicos dependem de Q11. | DEC-001, DEC-002 · RF-ADM-006 |

**Evidências dos indicadores.** [GetDashboardMetricsUseCase](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/GetDashboardMetricsUseCase.java#L78) usa uma data inicial para vendas. Compare as consultas de [itens de pedidos](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/repository/OrderItemJpaRepository.java#L16) e de [eventos de livros](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/infrastructure/persistence/repository/BookMetricJpaRepository.java#L19) com os títulos do [dashboard](../../frontend/src/app/admin/dashboard/page.tsx#L429). Um pedido pendente com itens pode entrar no ranking atual de vendidos.

## Decisões em aberto

As perguntas são independentes. A ordem abaixo segue a jornada do usuário. Para a integridade da venda, Q08, Q09 e Q10 devem ser discutidas em conjunto antes de alterar o processamento dos pedidos.

| ID | Decisão necessária | Regras afetadas |
| --- | --- | --- |
| Q01 | Quem pode corrigir CPF após a primeira compra? Como resolver um conflito sem transferir pedidos ou revelar o cadastro de outra pessoa? | RN-CLI-004, RN-CLI-005, RN-PED-001 |
| Q02 | Ao mudar o e-mail, quando exigir nova confirmação? Como tratar expiração, reutilização e reenvio de links, indisponibilidade de envio e retorno em outro dispositivo? | RN-CLI-003, RN-CLI-006, RN-CAR-003, RN-MSG-001 |
| Q03 | O endereço cadastral é sempre o principal? Ao excluir o principal ou o último, deve haver substituição obrigatória? Em que condições salvar um destino de uso único? | RN-END-001, RN-END-002, RN-END-003 |
| Q04 | Como conduzir links antigos e o retorno do Mercado Pago sem sessão válida? Qual destino dar aos pedidos de desenvolvimento sem titular? | RN-PED-002, RN-PED-005, RN-PAG-004 |
| Q05 | Um autor com livros ativos pode ser inativado? Para reativar um livro com vários autores, basta um ativo ou todos precisam estar ativos? | RN-CAT-002, RN-CAT-003, RN-CAT-004 |
| Q06 | Se o preço mudar antes do pedido, qual valor prevalece e como o cliente o confirma? Quais moedas a loja aceita em uma compra? | RN-CAR-002, RN-CHK-002, RN-PAG-004 |
| Q07 | O ajuste de estoque absoluto pode definir zero? Que limite caracteriza estoque baixo e em quais telas? | RN-EST-001, RN-CAT-004 |
| Q08 | Há modalidade que dispense cotação? O que fazer quando o provedor não oferece serviço? O prazo de 24 horas da V1 deve ser mantido? | RN-FRE-001, RN-FRE-003, RN-CHK-001 |
| Q09 | Quando comprometer o estoque? Se dois compradores disputarem a última unidade e houver aprovação sem saldo, qual providência a loja tomará e o que informará ao cliente? | RN-EST-002, RN-EST-003, RN-PAG-005 |
| Q10 | Após interrupção, recusa, cancelamento ou expiração, quando retomar a tentativa, permitir outra no mesmo pedido ou iniciar nova compra? Como tratar aprovação tardia? | RN-PAG-001, RN-PAG-003, RN-CHK-003 |
| Q11 | Quais estados e qual data caracterizam uma venda para cada indicador? Os rankings de eventos usam o período selecionado ou todo o histórico? | RN-ADM-001, RN-ADM-002 |

Os prazos e limites técnicos dos links, os critérios de aceitação dos arquivos de imagem e as condições de operação seguem para a etapa 00.05. A escolha do SDK, as políticas do bucket, a migração de capas e o mecanismo de controle das sessões seguem para a etapa 00.08.

## Continuidade

Na etapa 00.05, relacionar os requisitos não funcionais às regras que dependem de segurança, integridade, disponibilidade e desempenho. Manter as propostas e perguntas identificadas até haver decisão. A etapa 00.09 poderá usar os identificadores RN em conjunto com os critérios do [catálogo de requisitos](03-REQUISITOS-FUNCIONAIS.md).
