# 03 · Requisitos funcionais da Livraria Tunoda V2

[Índice da V2](README.md) · [Escopo aprovado](02-ESCOPO-V2.md) · [Diagnóstico da V1](01-DIAGNOSTICO-V1.md) · Etapa 00.03 · 24/12/2026

O cliente pode começar a compra como visitante. A conta passa a ser obrigatória ao finalizar o pedido. O painel fica disponível antes da confirmação de e-mail, mas a criação do pedido exige conta ativa, e-mail confirmado e cadastro completo. O histórico reúne as compras vinculadas à conta, inclusive as antigas.

## Como ler e verificar

Cada requisito identifica o ator, a condição inicial, as decisões de origem, as dependências funcionais e dois resultados observáveis. Os critérios são propostas para **verificar a futura implementação**. Não há resultados de testes nesta etapa. Para referenciar um critério, combine o requisito e o número local, como `RF-CLI-001/CA-01`.

- **Origem** aponta para as decisões do escopo. Nos fluxos da V1, o diagnóstico ajuda a localizar o código que deve continuar funcionando ou ser corrigido.
- **Dependências** indicam capacidades relacionadas. A ordem das seções acompanha o uso da loja, sem definir a ordem de implementação.
- **Em aberto** indica uma decisão que ainda exige detalhamento. Os critérios limitam-se ao resultado já definido ou necessário para preservar o fluxo. A seção final reúne as perguntas pendentes.

### Mapa por ator

| Ator | O que pode fazer | Onde consultar |
| --- | --- | --- |
| Visitante | Explorar a loja, montar o carrinho, entrar, cadastrar-se e solicitar recuperação de senha. | [Loja e carrinho](#loja-e-carrinho) · [Conta e acesso](#conta-e-acesso) |
| Cliente com conta ativa | Gerenciar perfil e endereços e acessar o painel, inclusive com e-mail ainda pendente. | [Conta e acesso](#conta-e-acesso) · [Endereços](#endereços) · [Painel e pedidos](#painel-e-pedidos) |
| Cliente apto a comprar | Revisar a compra, escolher a entrega, finalizar o pedido e acompanhar o pagamento. | [Checkout](#checkout) · [Pagamento e estoque](#pagamento-e-estoque) |
| Administrador | Atender clientes, gerenciar contas, operar os módulos existentes e manter capas de livros. | [Administração](#administração) · [Capas dos livros](#capas-dos-livros) |
| Serviços da loja e equipe de desenvolvimento | Processar atualizações externas e conferir notificações em desenvolvimento. | [Pagamento e estoque](#pagamento-e-estoque) · [Mensagens](#mensagens) |

### Condições de acesso

Os casos abaixo isolam as condições de identificação. Considere um carrinho válido e frete aplicável já selecionado. As restrições de acesso também devem valer nas chamadas à API, inclusive quando uma tela já estava aberta.

| Situação | Área do cliente | Criar pedido | Pedido de outro cliente |
| --- | --- | --- | --- |
| Visitante | Solicitar login | Exigir login ou cadastro | Negar |
| Conta ativa, e-mail pendente, cadastro incompleto | Permitir | Exigir confirmação e dados faltantes | Negar |
| Conta ativa, e-mail pendente, cadastro completo | Permitir | Solicitar confirmação | Negar |
| Conta ativa, e-mail confirmado, cadastro incompleto | Permitir | Solicitar os dados faltantes | Negar |
| Conta ativa, e-mail confirmado, cadastro completo | Permitir | Permitir | Negar |
| Conta bloqueada, inclusive com sessão anterior | Negar | Negar | Negar |

O acesso administrativo para atendimento tem finalidade e permissões próprias. Uma pessoa bloqueada continua podendo navegar pelas páginas públicas como visitante.

## Loja e carrinho

Referências da V1 para esta seção incluem a [listagem de livros](../../frontend/src/app/livros/page.tsx), o [contexto do carrinho](../../frontend/src/contexts/CartContext.tsx) e o achado `API-01`.

### RF-CAT-001 · Consultar o catálogo e o detalhe de um livro

**Origem** — `DEC-001`, `DEC-002`.

- **Ator e pré-condição** — Visitante ou cliente. Há livros ativos disponíveis para consulta.
- **Dependências** — Catálogo público.
- **Fluxo principal** — Pesquisar por título, ordenar, percorrer as páginas e abrir o detalhe de um livro.
- **Alternativa** — Sem correspondências, a loja informa que a busca não retornou resultados e permite alterar a pesquisa.
- **CA-01** — Com resultados em duas páginas, avançar e voltar preserva o filtro e a ordenação escolhidos.
- **CA-02** — O detalhe corresponde ao livro selecionado. Um livro indisponível para compra não pode ser incluído como se tivesse estoque.

### RF-CAR-001 · Montar e revisar o carrinho

**Origem** — `DEC-001`, `DEC-002`.

- **Ator e pré-condição** — Visitante ou cliente. Um livro está disponível para compra.
- **Dependências** — RF-CAT-001.
- **Fluxo principal** — Adicionar livros, alterar quantidades, remover itens ou limpar o carrinho.
- **Alternativa** — Se um item deixar de estar disponível, indicar o item afetado antes da conclusão da compra.
- **CA-01** — Ao alterar a quantidade de um item, o subtotal reflete a quantidade aceita e o preço exibido.
- **CA-02** — Após limpar o carrinho e recarregar a página, itens removidos não reaparecem a partir de uma cópia local antiga.

### RF-CAR-002 · Retomar o carrinho após identificação

**Origem** — `DEC-005`, `DEC-006`, `DEC-018`, `DEC-019`, `DEC-020`.

- **Ator e pré-condição** — Visitante com itens no carrinho que inicia o checkout.
- **Dependências** — RF-CAR-001, RF-CLI-001, RF-CLI-002, RF-CLI-003.
- **Fluxo principal** — Entrar ou criar uma conta durante a compra e retomar a revisão dos itens, inclusive após confirmar o e-mail.
- **Alternativa** — Se a identificação ainda não foi concluída, manter o carrinho disponível sem criar o pedido.
- **CA-01** — Na mesma navegação, ao voltar do login ou cadastro, os livros e quantidades permanecem se a disponibilidade não mudou.
- **CA-02** — Confirmar o e-mail e retornar à compra não duplica itens nem conclui o pedido automaticamente.

## Conta e acesso

A conta pode estar ativa com e-mail pendente e cadastro incompleto. O cliente pode resolver essas duas pendências em qualquer ordem antes de concluir a compra.

### RF-CLI-001 · Criar uma conta simplificada

**Origem** — `DEC-004`, `DEC-006`, `DEC-007`, `DEC-018`.

- **Ator e pré-condição** — Visitante na loja ou durante o checkout.
- **Dependências** — Formulário de cadastro e envio de confirmação em RF-MSG-001.
- **Fluxo principal** — Informar nome completo, e-mail, senha e confirmação de senha. Criar a conta e solicitar o envio da confirmação de e-mail.
- **Alternativa** — Se faltar um campo inicial ou se as senhas divergirem, indicar o problema e permitir correção.
- **CA-01** — Com os quatro campos válidos, o cadastro pode ser concluído sem CPF, telefone ou endereço.
- **CA-02** — Senhas divergentes impedem a criação da conta e o envio da confirmação.

### RF-CLI-002 · Entrar na área do cliente

**Origem** — `DEC-004`, `DEC-014`, `DEC-019`, `DEC-026`.

- **Ator e pré-condição** — Pessoa com conta de cliente que solicita acesso.
- **Dependências** — Conta cadastrada e controle de bloqueio em RF-ADM-002.
- **Fluxo principal** — Informar e-mail e senha e acessar o painel ou prosseguir com o checkout iniciado.
- **Alternativa** — Credenciais inválidas ou conta bloqueada impedem a abertura de uma sessão autenticada.
- **CA-01** — Com credenciais válidas e conta ativa, o painel abre mesmo que o e-mail esteja pendente.
- **CA-02** — Uma tentativa recusada não libera dados da conta nem permite criar um pedido.

### RF-CLI-003 · Confirmar o e-mail da conta

**Origem** — `DEC-018`, `DEC-019`, `DEC-020`, `DEC-022`.

- **Ator e pré-condição** — Cliente com e-mail pendente que recebeu a mensagem de confirmação.
- **Dependências** — RF-CLI-001, RF-MSG-001.
- **Fluxo principal** — Acessar a ação de confirmação enviada e consultar a situação atualizada da conta.
- **Alternativa** — Uma confirmação inválida não altera a conta. Validade e reenvio permanecem em aberto.
- **CA-01** — Uma confirmação válida atualiza a situação apenas da conta correspondente.
- **CA-02** — Se ainda faltar CPF, confirmar o e-mail mantém a exigência de completar o cadastro antes da compra.

### RF-CLI-004 · Consultar e completar os dados pessoais

**Origem** — `DEC-008`, `DEC-009`, `DEC-010`, `DEC-014`.

- **Ator e pré-condição** — Cliente autenticado no painel ou no checkout.
- **Dependências** — RF-CLI-002.
- **Fluxo principal** — Consultar nome e e-mail, informar CPF e telefone, salvar os dados e reutilizá-los na compra.
- **Alternativa** — Se o CPF já pertencer a outra conta, impedir a segunda associação. O tratamento do conflito fica em aberto.
- **CA-01** — O cliente pode começar sem CPF. Após salvar a complementação e retornar ao checkout, pode reutilizar os dados pessoais sem digitá-los novamente.
- **CA-02** — Duas contas não podem concluir a associação do mesmo CPF, mesmo que a apresentação do documento varie.

### RF-CLI-005 · Recuperar uma senha esquecida

**Origem** — `DEC-017`, `DEC-021`, `DEC-022`.

- **Ator e pré-condição** — Pessoa sem acesso à senha de uma conta cadastrada.
- **Dependências** — RF-MSG-001.
- **Fluxo principal** — Solicitar recuperação pelo e-mail da conta, acessar a ação recebida e definir uma nova senha.
- **Alternativa** — Se a recuperação não for válida, preservar a senha existente. A política de expiração fica em aberto.
- **CA-01** — Após redefinição válida em conta ativa, a nova senha permite login e a anterior deixa de funcionar.
- **CA-02** — Apenas solicitar a recuperação não altera a senha nem concede acesso à conta.

### RF-CLI-006 · Alterar a senha pelo painel

**Origem** — `DEC-014`, `DEC-021`, `DEC-022`.

- **Ator e pré-condição** — Cliente autenticado na própria conta.
- **Dependências** — RF-CLI-002, RF-MSG-001.
- **Fluxo principal** — Acessar a alteração de senha, informar e confirmar a nova senha e receber o aviso da alteração concluída.
- **Alternativa** — Se a confirmação divergir, interromper a alteração e permitir nova entrada.
- **CA-01** — Após salvar, a nova senha permite o próximo login e a anterior é recusada.
- **CA-02** — Quando a alteração falha, a senha anterior continua válida e não há aviso de alteração concluída.

### RF-CLI-007 · Sair da conta

**Origem** — `DEC-014`.

- **Ator e pré-condição** — Cliente com uma sessão aberta.
- **Dependências** — RF-CLI-002.
- **Fluxo principal** — Selecionar a opção de sair e voltar à navegação pública.
- **Alternativa** — Se a sessão já tiver expirado, manter a área privada protegida.
- **CA-01** — Depois de sair, reabrir o painel exige autenticação e a sessão encerrada não pode ser renovada.
- **CA-02** — Em novo login de outro cliente no mesmo navegador, o painel não exibe dados do usuário anterior.

## Endereços

O endereço cadastral pode ser usado para entrega. O endereço principal é uma escolha do cliente. A seção não presume que ambos sejam sempre o mesmo registro.

### RF-END-001 · Cadastrar e consultar endereços

**Origem** — `DEC-008`, `DEC-011`, `DEC-014`.

- **Ator e pré-condição** — Cliente autenticado no painel ou completando a primeira compra.
- **Dependências** — RF-CLI-002, consulta de CEP.
- **Fluxo principal** — Informar CEP, conferir logradouro, bairro, cidade e estado, preencher número e eventual complemento e salvar o endereço.
- **Alternativa** — Se a consulta de CEP falhar, informar a falha e permitir corrigir o CEP ou tentar novamente.
- **CA-01** — Ao cadastrar dois endereços distintos, ambos ficam disponíveis para a conta após recarregar.
- **CA-02** — Um endereço sem complemento pode ser salvo. Outra conta não recebe esse endereço na sua lista.

### RF-END-002 · Editar e excluir endereços próprios

**Origem** — `DEC-011`, `DEC-015`.

- **Ator e pré-condição** — Cliente autenticado com endereço cadastrado.
- **Dependências** — RF-END-001.
- **Fluxo principal** — Editar os dados de um endereço ou remover um endereço que não seja o principal.
- **Alternativa** — Impedir alterações em endereço pertencente a outra conta. A exclusão do principal ou do último endereço permanece em aberto.
- **CA-01** — A edição aparece nas próximas seleções de destino e preserva o endereço dos pedidos anteriores.
- **CA-02** — Um endereço removido deixa de estar disponível para novas entregas e continua no histórico das compras que o usaram.

### RF-END-003 · Escolher o endereço principal

**Origem** — `DEC-011`, `DEC-012`.

- **Ator e pré-condição** — Cliente com mais de um endereço salvo.
- **Dependências** — RF-END-001.
- **Fluxo principal** — Selecionar um dos endereços próprios como principal e consultar a indicação na lista.
- **Alternativa** — Se a escolha não puder ser salva, informar a falha e manter a indicação anterior.
- **CA-01** — Ao trocar o principal de A para B, somente B aparece como principal após nova consulta.
- **CA-02** — A troca não modifica o destino registrado em pedido já criado.

## Checkout

A [página de checkout da V1](../../frontend/src/app/checkout/page.tsx#L354) cria o pedido antes de solicitar o pagamento. O [contrato de checkout da V1](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/dto/CheckoutRequest.java) recebe dados do comprador e admite cotação ausente. As condições para dispensar frete ainda precisam de decisão.

### RF-CHK-001 · Escolher o destino da compra

**Origem** — `DEC-008`, `DEC-011`, `DEC-012`, `DEC-013`.

- **Ator e pré-condição** — Cliente autenticado no checkout.
- **Dependências** — RF-CLI-004, RF-END-001, RF-END-003.
- **Fluxo principal** — Marcar a opção de usar o endereço cadastral ou desmarcá-la para escolher outro endereço salvo ou informar um novo destino.
- **Alternativa** — Se o destino selecionado não estiver mais disponível, pedir nova seleção antes de calcular o frete.
- **CA-01** — Com a opção marcada, a revisão da entrega mostra os dados do endereço cadastral.
- **CA-02** — Ao escolher outro destino, a revisão e o cálculo usam esse destino sem modificar automaticamente o endereço cadastral.

### RF-CHK-002 · Cotar e selecionar o frete

**Origem** — `DEC-001`, `DEC-002`, `DEC-013`, `DEC-032`.

- **Ator e pré-condição** — Cliente com itens e destino informado para uma entrega que exige frete.
- **Dependências** — RF-CAR-001, RF-CHK-001, Melhor Envio.
- **Fluxo principal** — Consultar opções calculadas para os itens e o CEP de destino, comparar preço e prazo e selecionar um serviço.
- **Alternativa** — Quando não houver opção calculada ou o serviço falhar, informar a indisponibilidade e permitir nova consulta.
- **CA-01** — O serviço, o valor e o prazo na revisão correspondem à opção calculada e selecionada.
- **CA-02** — Uma mudança de destino ou de itens invalida a seleção anterior. Uma cotação vencida ou ainda não calculada não autoriza essa entrega.

### RF-CHK-003 · Verificar se a compra pode ser finalizada

**Origem** — `DEC-002`, `DEC-005`, `DEC-008`, `DEC-009`, `DEC-010`, `DEC-019`, `DEC-020`, `DEC-026`.

- **Ator e pré-condição** — Pessoa que solicita a finalização com itens no carrinho.
- **Dependências** — RF-CAR-002, RF-CLI-003, RF-CLI-004, RF-CHK-002 quando aplicável.
- **Fluxo principal** — Verificar sessão, situação da conta, confirmação do e-mail, dados obrigatórios, destino, frete aplicável e disponibilidade dos itens. Apresentar a revisão da compra.
- **Alternativa** — Indicar a pendência ao cliente. Se o estoque for insuficiente, identificar o item afetado para correção.
- **CA-01** — Aplicando a matriz de acesso deste documento, somente a conta apta pode concluir a compra. Repetir a verificação ao criar o pedido, inclusive se a sessão mudou desde a revisão.
- **CA-02** — Com quantidade indisponível na validação final, a tentativa não cria pedido nem inicia pagamento. O cliente pode ajustar o carrinho.

### RF-CHK-004 · Criar o pedido do cliente

**Origem** — `DEC-001`, `DEC-005`, `DEC-013`, `DEC-015`, `DEC-016`, `DEC-020`.

- **Ator e pré-condição** — Cliente apto com revisão concluída e carrinho ainda não convertido.
- **Dependências** — RF-CHK-003, RF-MSG-002.
- **Fluxo principal** — Confirmar itens, quantidades, preços, frete e total. Registrar o pedido para a conta autenticada com os dados da compra e apresentar sua identificação.
- **Alternativa** — Se o carrinho já tiver sido convertido, impedir a criação de um segundo pedido para a mesma conversão.
- **CA-01** — O pedido aparece no histórico da conta correta com itens, destino e valores da revisão. O carrinho convertido não continua disponível para outra compra.
- **CA-02** — Repetir a solicitação de criação para o mesmo carrinho não gera dois pedidos. Uma falha posterior no pagamento não apaga o pedido.

## Pagamento e estoque

Os achados `PAG-01`, `PAG-02`, `PAG-04` e `EST-01` do diagnóstico orientam os cenários de falha. O [processamento atual do webhook](../../backend/src/main/java/br/com/iraquitantunoda/livrariatunoda/application/usecase/ProcessMercadoPagoWebhookUseCase.java#L35) é a referência para verificar mudanças no pedido, no pagamento e no estoque.

### RF-PAG-001 · Iniciar e acompanhar o pagamento

**Origem** — `DEC-001`, `DEC-002`, `DEC-016`, `DEC-032`.

- **Ator e pré-condição** — Cliente com pedido próprio pendente de pagamento.
- **Dependências** — RF-CHK-004, Mercado Pago.
- **Fluxo principal** — Iniciar o pagamento do pedido pelo Mercado Pago e consultar o estado registrado pela loja.
- **Alternativa** — Se a criação ou o processamento falhar, preservar o pedido consultável. A política de nova tentativa após recusa permanece em aberto.
- **CA-01** — O pagamento apresentado corresponde ao pedido selecionado e ao total registrado para ele.
- **CA-02** — Retornar à loja sem aprovação confirmada não apresenta a compra como paga nem cria outro pedido.

### RF-PAG-002 · Processar notificações sem duplicar a baixa

**Origem** — `DEC-001`, `DEC-002`, `DEC-032`.

- **Ator e pré-condição** — Serviço da loja ao receber atualização de um pagamento.
- **Dependências** — RF-PAG-001, notificação do Mercado Pago, estoque e RF-MSG-002.
- **Fluxo principal** — Consultar o estado no provedor, identificar a compra correspondente e, diante de aprovação válida com estoque suficiente, registrar a baixa e confirmar o pedido.
- **Alternativa** — Recusa e cancelamento não representam aprovação. Falha após aprovação externa exige tratamento próprio, ainda em aberto.
- **CA-01** — Com três unidades e compra de duas, uma aprovação válida deixa uma unidade e o pedido confirmado. Repetir a mesma notificação, inclusive em paralelo, mantém esse resultado.
- **CA-02** — Uma recusa sem aprovação anterior não confirma o pedido, não reduz estoque e não gera aviso de aprovação.

## Painel e pedidos

A [confirmação de compra](../../frontend/src/app/pedido/%5Bid%5D/confirmacao/page.tsx#L79) e a [consulta administrativa](../../frontend/src/app/admin/orders/%5Bid%5D/page.tsx#L33) usam o mesmo serviço de detalhe na V1. A verificação de acesso envolve também o pagamento consultado pela tela de confirmação. Ver `SEG-02` no diagnóstico.

### RF-PAI-001 · Consultar a visão geral da conta

**Origem** — `DEC-014`, `DEC-019`.

- **Ator e pré-condição** — Cliente com sessão ativa, inclusive antes de confirmar o e-mail.
- **Dependências** — RF-CLI-002.
- **Fluxo principal** — Abrir a visão geral, consultar compras recentes e em andamento e navegar para os próprios pedidos, dados, endereços, senha ou saída.
- **Alternativa** — Uma conta sem compras exibe uma indicação de histórico vazio e mantém o acesso aos demais recursos.
- **CA-01** — A conta recém-criada permite completar o perfil e acessar endereços sem realizar uma compra prévia.
- **CA-02** — Quando há uma compra em andamento, abrir seu resumo leva ao detalhe da mesma compra.

### RF-PAI-002 · Consultar o histórico de compras

**Origem** — `DEC-014`, `DEC-015`, `DEC-016`.

- **Ator e pré-condição** — Cliente autenticado que abre a seção de pedidos.
- **Dependências** — RF-CLI-002, pedidos vinculados à conta.
- **Fluxo principal** — Consultar pedidos antigos e recentes da própria conta e selecionar uma compra para acompanhamento.
- **Alternativa** — Registros sem vínculo comprovado não são atribuídos automaticamente por coincidência de e-mail. A destinação dos dados de teste permanece em aberto.
- **CA-01** — Com dois pedidos próprios de períodos diferentes e um de outra conta, o titular encontra os dois próprios e nenhum do outro cliente.
- **CA-02** — Alterar os dados cadastrais permitidos não remove pedidos anteriores nem muda os dados originais da compra.

### RF-PAI-003 · Acompanhar um pedido e seu pagamento

**Origem** — `DEC-001`, `DEC-002`, `DEC-015`, `DEC-016`, `DEC-032`.

- **Ator e pré-condição** — Cliente que abre o detalhe pelo histórico, por um link recebido ou no retorno do pagamento.
- **Dependências** — RF-PAI-002, RF-PAG-001, RF-PAG-002.
- **Fluxo principal** — Verificar a titularidade e mostrar itens, quantidades, valores, frete, destino, situação do pedido, pagamento e dados de entrega disponíveis.
- **Alternativa** — Sem sessão válida ou sem vínculo, negar acesso aos dados privados do pedido e do pagamento. O destino da navegação após expiração da sessão está em aberto.
- **CA-01** — Após uma atualização confirmada pela loja, a nova consulta do titular mostra o estado correspondente sem alterar o histórico de valores e destino.
- **CA-02** — Outro cliente ou visitante não obtém dados do pedido ou pagamento usando somente o identificador, inclusive por um link antigo.

## Administração

Os fluxos administrativos pressupõem autenticação e permissão administrativa. Uma conta de cliente, mesmo confirmada, não concede esse acesso. As consultas para atendimento precisam continuar funcionando quando o acesso do cliente estiver restrito.

### RF-ADM-001 · Localizar um cliente e consultar seu histórico

**Origem** — `DEC-015`, `DEC-024`.

- **Ator e pré-condição** — Administrador na seção de clientes.
- **Dependências** — Cadastro de clientes e vínculo dos pedidos.
- **Fluxo principal** — Listar e pesquisar clientes, abrir o cadastro selecionado e consultar dados, endereços e histórico de compras.
- **Alternativa** — Se a pesquisa não encontrar clientes ou a conta não tiver pedidos, informar o resultado correspondente.
- **CA-01** — Trocar a seleção entre dois clientes exibe dados e histórico apenas da conta selecionada.
- **CA-02** — Um usuário com apenas a permissão de cliente não consegue listar nem consultar os demais cadastros.

### RF-ADM-002 · Bloquear uma conta e encerrar suas sessões

**Origem** — `DEC-002`, `DEC-025`, `DEC-026`.

- **Ator e pré-condição** — Administrador com uma conta de cliente ativa selecionada.
- **Dependências** — RF-ADM-001, controle de sessão.
- **Fluxo principal** — Bloquear a conta, atualizar sua situação e impedir novas operações autenticadas em todas as sessões anteriores.
- **Alternativa** — Se uma sessão já estava com o checkout aberto, impedir a finalização como cliente bloqueado.
- **CA-01** — Com a mesma conta aberta em dois navegadores, após o bloqueio ambos perdem acesso na próxima operação protegida. Login e renovação são recusados.
- **CA-02** — O histórico e o cadastro continuam disponíveis para atendimento administrativo. Outra conta ativa mantém seu acesso.

### RF-ADM-003 · Desbloquear uma conta

**Origem** — `DEC-025`, `DEC-026`.

- **Ator e pré-condição** — Administrador com conta bloqueada selecionada.
- **Dependências** — RF-ADM-002.
- **Fluxo principal** — Desbloquear a conta para que o cliente possa entrar novamente com credenciais válidas.
- **Alternativa** — Se o e-mail estava pendente ou o cadastro incompleto, a pendência continua valendo para o checkout.
- **CA-01** — O cliente consegue efetuar novo login e acessar os mesmos pedidos que possuía antes do bloqueio.
- **CA-02** — Uma sessão encerrada pelo bloqueio não volta a dar acesso com o desbloqueio.

### RF-ADM-004 · Manter autores, livros e estoque

**Origem** — `DEC-001`, `DEC-002`.

- **Ator e pré-condição** — Administrador na gestão do catálogo.
- **Dependências** — Módulos administrativos de autores e livros.
- **Fluxo principal** — Cadastrar, pesquisar, editar e alterar o status de autores e livros e atualizar o estoque dos livros.
- **Alternativa** — Se uma mudança de status for vedada pela regra aplicável, preservar o estado anterior. A política para autor com livros ativos está em aberto.
- **CA-01** — Para o mesmo autor e os mesmos vínculos, a edição geral e a ação específica de status aplicam a mesma decisão.
- **CA-02** — Após alterar o estoque de um livro ativo, o painel e o catálogo refletem a mesma disponibilidade em nova consulta.

### RF-ADM-005 · Consultar pedidos e obter documentos

**Origem** — `DEC-001`, `DEC-002`, `DEC-016`, `DEC-024`.

- **Ator e pré-condição** — Administrador com acesso aos pedidos da loja.
- **Dependências** — Pedidos, relatórios e etiquetas da V1.
- **Fluxo principal** — Localizar um pedido, abrir seus detalhes para atendimento e solicitar o relatório ou a etiqueta em PDF.
- **Alternativa** — Se um documento não puder ser gerado, indicar a falha sem apresentar um PDF de outro pedido.
- **CA-01** — Para um pedido com dados de entrega, relatório e etiqueta correspondem à compra selecionada, mesmo após mudança de endereço no perfil.
- **CA-02** — Restringir a consulta do cliente ao titular preserva o detalhe administrativo. O cliente não ganha acesso às rotas administrativas de PDF.

### RF-ADM-006 · Consultar indicadores da loja

**Origem** — `DEC-001`, `DEC-002`.

- **Ator e pré-condição** — Administrador autenticado no painel de indicadores.
- **Dependências** — Dashboard e registros de pedidos e catálogo.
- **Fluxo principal** — Consultar os indicadores e rankings existentes com indicação do período correspondente.
- **Alternativa** — Sem dados para o período, mostrar o resultado vazio ou o valor zero aplicável. As definições de período e estados elegíveis estão em aberto.
- **CA-01** — O período anunciado na interface coincide com o usado para obter os dados de cada indicador.
- **CA-02** — Em uma métrica delimitada por período, um registro fora do intervalo não altera o valor apresentado.

## Capas dos livros

Os formulários de [cadastro](../../frontend/src/app/admin/books/new/page.tsx#L547) e [edição](../../frontend/src/app/admin/books/%5Bid%5D/edit/page.tsx#L566) da V1 usam uma URL. Na V2 o administrador seleciona um arquivo. A transição deve preservar a exibição das capas existentes.

### RF-IMG-001 · Selecionar e enviar a capa de um livro

**Origem** — `DEC-027`, `DEC-028`, `DEC-029`, `DEC-030`, `DEC-031`.

- **Ator e pré-condição** — Administrador cadastrando ou editando um livro.
- **Dependências** — RF-ADM-004, bucket no PGSTY SILO.
- **Fluxo principal** — Selecionar um arquivo, conferir a pré-visualização e salvar a capa no armazenamento da loja.
- **Alternativa** — Se o arquivo for recusado, indicar a falha e permitir outra seleção. Formatos e limites ainda serão definidos.
- **CA-01** — Ao salvar uma imagem aceita no ambiente local com SILO pelo Docker Compose, a capa fica associada ao livro sem exigir URL digitada.
- **CA-02** — Uma conta sem permissão administrativa não pode enviar, substituir ou remover a capa.

### RF-IMG-002 · Substituir ou remover uma capa

**Origem** — `DEC-027`, `DEC-028`, `DEC-029`, `DEC-030`.

- **Ator e pré-condição** — Administrador editando um livro com capa.
- **Dependências** — RF-IMG-001.
- **Fluxo principal** — Selecionar uma substituta, conferir a prévia e salvar, ou solicitar a remoção da associação atual.
- **Alternativa** — Se o envio ou a gravação do livro falhar, preservar a capa anterior.
- **CA-01** — Após substituir a capa A pela B com sucesso, o livro passa a ter somente B como capa visível.
- **CA-02** — A remoção bem-sucedida preserva o livro e passa a exibir a imagem padrão.

### RF-IMG-003 · Exibir capas em todas as consultas

**Origem** — `DEC-001`, `DEC-028`, `DEC-029`, `DEC-030`.

- **Ator e pré-condição** — Visitante, cliente ou administrador consultando livros.
- **Dependências** — RF-CAT-001, RF-IMG-001, RF-IMG-002.
- **Fluxo principal** — Apresentar a capa correspondente ao livro na listagem, no detalhe e na administração.
- **Alternativa** — Para livro sem capa, apresentar a imagem padrão. Preservar as referências externas ainda válidas durante a transição.
- **CA-01** — Após salvar uma capa e consultar novamente as três telas, todas apresentam a mesma capa do livro.
- **CA-02** — Durante a transição, um livro antigo com URL válida continua exibindo sua capa e um livro sem imagem continua consultável.

## Mensagens

Os [templates de pedido da V1](../../backend/src/main/resources/templates/email) são a referência das notificações comerciais. Mailpit permite verificar as mensagens em desenvolvimento. A configuração do provedor real continua pendente.

### RF-MSG-001 · Receber mensagens da conta em HTML

**Origem** — `DEC-017`, `DEC-018`, `DEC-021`, `DEC-022`, `DEC-023`.

- **Ator e pré-condição** — Serviço de e-mail da loja diante de cadastro concluído, solicitação válida de recuperação ou alteração efetiva da senha.
- **Dependências** — Cadastro, recuperação e alteração de senha, Mailpit em desenvolvimento.
- **Fluxo principal** — Gerar a mensagem HTML da Livraria Tunoda correspondente ao evento e encaminhá-la ao endereço da conta.
- **Alternativa** — Uma falha de envio não equivale a confirmação do e-mail. A política de reenvio e os prazos continuam em aberto.
- **CA-01** — Em desenvolvimento, o Mailpit recebe mensagens distintas de confirmação e recuperação. Cada uma identifica a loja, o destinatário e a ação correspondente.
- **CA-02** — Após alterar a senha pelo painel ou pela recuperação, o Mailpit recebe um aviso da alteração concluída sem expor a senha.

### RF-MSG-002 · Preservar os avisos relacionados à compra

**Origem** — `DEC-001`, `DEC-022`, `DEC-023`, `DEC-032`.

- **Ator e pré-condição** — Serviço de e-mail da loja após um dos eventos comerciais previstos.
- **Dependências** — Eventos de criação do pedido e aprovação do pagamento.
- **Fluxo principal** — Enviar ao comprador a notificação de criação e, quando houver aprovação com confirmação do pedido, o aviso correspondente.
- **Alternativa** — Um pagamento ainda pendente ou recusado não dispara confirmação de aprovação.
- **CA-01** — Em desenvolvimento, a criação de um pedido com pagamento pendente gera no Mailpit o aviso de criação, sem aviso de aprovação.
- **CA-02** — Para a mesma compra, a aprovação concluída gera o aviso correspondente ao pedido correto. A repetição da mesma notificação já processada não duplica o aviso.

## Rastreabilidade e pendências

As decisões `DEC-001` e `DEC-002` ligam a continuidade da loja e as correções aos fluxos que o usuário pode observar. A `DEC-003` orienta a evolução incremental e será tratada no plano de melhorias e nas decisões arquiteturais. As demais decisões aparecem na origem dos requisitos. Aspectos técnicos de `DEC-023`, `DEC-029`, `DEC-030` e `DEC-031` também serão retomados nas etapas 00.05 e 00.08.

As questões abaixo delimitam os critérios que ainda precisam ser completados. Não há valores de prazo, limites de arquivo, novas permissões ou políticas de compensação definidos por este registro.

| Fluxo | Decisão ainda necessária | Destino |
| --- | --- | --- |
| RF-CLI-003, RF-CLI-005, RF-MSG-001 | Validade, reutilização e reenvio de links, resposta à indisponibilidade do envio e retomada após confirmação em outro dispositivo. | 00.04 e 00.05 |
| RF-CLI-004 | Tratamento do conflito de CPF, correção do documento após a primeira compra e mudança de e-mail já confirmado. | 00.04 |
| RF-END-002, RF-END-003, RF-CHK-001 | Como proceder ao remover o endereço principal ou o último endereço e ao escolher um destino novo para uma única compra? | 00.04 |
| RF-CHK-002, RF-CHK-003, RF-PAG-002 | Quando admitir pedido sem cotação e como tratar a disputa pela última unidade ou a aprovação externa sem estoque suficiente? | 00.04 |
| RF-PAG-001, RF-PAI-003 | Como retomar um pagamento interrompido ou recusado e como conduzir o retorno do provedor com sessão expirada? | 00.04 |
| RF-PAI-002, RF-PAI-003 | Destino das URLs antigas e dos registros de desenvolvimento sem titular vinculado. | 00.04 e 00.08 |
| RF-ADM-004, RF-ADM-006 | Política de inativação de autores com livros ativos, períodos e estados incluídos em cada indicador. | 00.04 |
| RF-IMG-001, RF-IMG-002, RF-IMG-003 | Tipos, dimensões e limites de arquivos, migração das URLs, acesso ao bucket e tratamento de objetos sem vínculo. | 00.05 e 00.08 |

## Próxima etapa

Na etapa 00.04, relacionar cada regra aos requisitos afetados. Começar pelas condições de acesso, identificação por CPF, endereços e propriedade dos pedidos. Os cenários de teste da etapa 00.09 poderão referenciar diretamente os critérios deste documento.
