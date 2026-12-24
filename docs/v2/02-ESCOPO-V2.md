# 02 · Escopo da Livraria Tunoda V2

[Índice da V2](README.md) · [Diagnóstico da V1](01-DIAGNOSTICO-V1.md) · Etapa 00.02 · 24/12/2026

O cliente poderá montar o carrinho como visitante, criar uma conta durante a compra e voltar ao painel para acompanhar pedidos atuais e antigos. O administrador poderá consultar e bloquear contas e enviar uma capa por livro. A loja manterá o catálogo, a operação de pedidos e as integrações comerciais da V1.

Este documento registra o escopo acordado no levantamento funcional. As decisões descrevem a V2 planejada. O [diagnóstico](01-DIAGNOSTICO-V1.md) descreve a implementação de referência da V1 no commit `b23afd4`.

## 1. Limites da experiência de compra

| Momento | O que o cliente poderá fazer | Condição que muda o fluxo |
| --- | --- | --- |
| Antes do login | Navegar pelo catálogo, consultar livros, montar o carrinho e iniciar o checkout. | Para concluir a compra, deverá entrar ou criar uma conta. |
| Após o cadastro simplificado | Entrar no painel, consultar e completar os dados pessoais e cadastrar endereços. | A confirmação de e-mail pendente permite esse acesso e impede a finalização da compra. |
| Na primeira compra | Completar o cadastro, informar CPF e telefone e escolher o destino. | O CPF deve ser único entre as contas. O cliente pode usar o endereço cadastral ou indicar outro para entrega. |
| Na finalização | Revisar os dados, o frete e os valores e criar o pedido vinculado à conta. | A conta deve estar ativa, com e-mail confirmado e dados obrigatórios preenchidos. Confirmar o e-mail não substitui completar o cadastro. |
| Após a compra | Consultar no painel os próprios pedidos, itens, valores, frete, pagamento e informações de entrega disponíveis. | Uma alteração posterior no cadastro deve preservar os dados registrados na compra. |
| Após bloqueio administrativo | Continuar usando os recursos públicos como visitante. | O bloqueio encerra as sessões da conta e impede novos logins. O histórico permanece preservado. |

O carrinho deve acompanhar o cliente quando ele interromper o checkout para se cadastrar, entrar ou confirmar o e-mail. A definição de como recuperar esse estado fica para o detalhamento técnico.

## 2. Registro das decisões aprovadas

A numeração segue o registro final de 32 decisões do levantamento. As próximas etapas podem referenciar esses identificadores ao descrever requisitos, regras e testes.

### Continuidade da loja

| ID | Decisão |
| --- | --- |
| DEC-001 | Preservar as funcionalidades atuais da V1, com as mudanças explícitas deste escopo. |
| DEC-002 | Corrigir os problemas identificados no diagnóstico e validar os riscos antes de definir as correções. |
| DEC-003 | Evoluir a arquitetura por etapas, considerando dependências e risco de regressão. |

### Cadastro e identificação

| ID | Decisão |
| --- | --- |
| DEC-004 | Disponibilizar cadastro e autenticação de clientes. |
| DEC-005 | Exigir conta autenticada para finalizar a compra. |
| DEC-006 | Oferecer cadastro durante o checkout para quem ainda não possui conta. |
| DEC-007 | Solicitar inicialmente nome completo, e-mail, senha e confirmação de senha. |
| DEC-008 | Permitir a complementação dos dados pessoais e do endereço durante a primeira compra. |
| DEC-009 | Exigir CPF para finalizar a compra. O cadastro inicial dispensa esse dado. |
| DEC-010 | Permitir que cada CPF seja associado a uma única conta de cliente. |

A unicidade passa a ser verificável quando o cliente informa o CPF. Antes desse momento, cadastros com e-mails diferentes podem pertencer à mesma pessoa. A regra de unicidade, por si só, não comprova a titularidade do documento.

### Endereços e painel do cliente

| ID | Decisão |
| --- | --- |
| DEC-011 | Permitir que o cliente cadastre, edite e exclua múltiplos endereços próprios. |
| DEC-012 | Permitir a escolha de um endereço principal por vez. |
| DEC-013 | Oferecer a opção de usar o endereço cadastral para entrega ou selecionar outro destino. |
| DEC-014 | Disponibilizar uma área exclusiva com visão geral, pedidos, dados pessoais, alteração de senha, endereços e saída da conta. |
| DEC-015 | Manter acessível o histórico de compras vinculado à conta, inclusive pedidos antigos. |
| DEC-016 | Permitir consultar os detalhes do pedido e acompanhar a situação da compra, do pagamento e da entrega conforme os dados disponíveis. |

### Acesso e comunicação

| ID | Decisão |
| --- | --- |
| DEC-017 | Permitir recuperação de senha por e-mail. |
| DEC-018 | Enviar confirmação de e-mail ao cadastrar a conta. |
| DEC-019 | Permitir login e acesso ao painel enquanto o e-mail estiver pendente de confirmação. |
| DEC-020 | Exigir e-mail confirmado antes de finalizar a compra. |
| DEC-021 | Notificar o cliente por e-mail quando sua senha for alterada. |
| DEC-022 | Usar mensagens em HTML com identidade visual da Livraria Tunoda nos três fluxos de conta e preservar as notificações de pedido. |
| DEC-023 | Usar Mailpit para receber e inspecionar mensagens em desenvolvimento. A configuração de envio real fica para uma etapa posterior. |

### Administração de clientes

| ID | Decisão |
| --- | --- |
| DEC-024 | Incluir uma seção de clientes no painel administrativo com listagem, pesquisa, consulta cadastral e histórico de pedidos. |
| DEC-025 | Permitir ao administrador bloquear e desbloquear contas de clientes. |
| DEC-026 | Ao bloquear uma conta, encerrar as sessões existentes e impedir novo login ou renovação enquanto o bloqueio durar. |

### Capas e integrações

| ID | Decisão |
| --- | --- |
| DEC-027 | Substituir a digitação de URL pelo envio de arquivo nos formulários administrativos de cadastro e edição de livros. |
| DEC-028 | Manter no máximo uma capa por livro, com pré-visualização, substituição, remoção e imagem padrão na ausência de capa. |
| DEC-029 | Armazenar os arquivos em bucket próprio e disponibilizar as capas no catálogo, no detalhe e na administração. |
| DEC-030 | Usar o PGSTY SILO como serviço de armazenamento de objetos. |
| DEC-031 | Executar o SILO em container com Docker Compose no ambiente local. |
| DEC-032 | Manter Mercado Pago para pagamentos e Melhor Envio para frete, com as correções necessárias nos fluxos atuais. |

## 3. O que preservar e corrigir na V1

As correções abaixo integram o escopo de trabalho. O [diagnóstico da V1](01-DIAGNOSTICO-V1.md) registra as evidências iniciais. A etapa 00.06 detalhará prioridade, impacto, confiança e esforço. Um risco ainda sem reprodução requer validação antes de se escolher a solução.

| Frente | Comportamento a preservar | Trabalho previsto | Referência |
| --- | --- | --- | --- |
| Segurança e sessão | Acesso administrativo e identificação do usuário autenticado. | Tratar credenciais versionadas, revisar autorização de pedidos e pagamentos e verificar se as revogações persistem após falhas. | SEG-01, SEG-02, SEG-03 |
| Autores, livros e catálogo | Cadastro, edição, busca, filtros, ordenação, paginação e controle de disponibilidade. | Conciliar estoque e paginação entre API e interface e uniformizar as regras de alteração de status de autores. | API-01, CAT-01 |
| Carrinho, CEP e frete | Gestão de itens, consulta de CEP, cálculo e seleção do frete. | Revisar a consistência entre carrinho local e remoto, verificar a validade da cotação para os itens e o destino em uso e impedir seleção indevida. | FRE-01, EST-01 |
| Pedido, pagamento e estoque | Registro da compra, processamento do pagamento, baixa de estoque e notificações. | Tratar falhas entre criação e processamento, novas tentativas, notificações repetidas, concorrência e falhas de estoque após aprovação. | PAG-01, PAG-02, PAG-04, EST-01 |
| Administração e relatórios | Consulta de pedidos, painel de indicadores, relatórios e etiquetas em PDF. | Preservar o acesso administrativo ao restringir a consulta do cliente. Conferir os períodos e os estados usados nos indicadores. | SEG-02 e diagnóstico funcional do painel |
| Qualidade e operação | Aplicação Java e frontend Next.js com PostgreSQL e migrations Flyway. | Conciliar dependências, ampliar testes, validar migrations, revisar consultas, acessibilidade, observabilidade e componentes de maior acoplamento. | Diagnóstico, seções 2, 3 e 7 |

## 4. Transição entre as versões

### Consulta de pedidos e retorno do pagamento

Na V1, a [confirmação da compra](../../frontend/src/app/pedido/%5Bid%5D/confirmacao/page.tsx#L79) e o [detalhe administrativo](../../frontend/src/app/admin/orders/%5Bid%5D/page.tsx#L33) compartilham a consulta de pedido descrita na seção 4.2 do diagnóstico. A confirmação também consulta o [pagamento](../../frontend/src/app/pedido/%5Bid%5D/confirmacao/page.tsx#L110).

Na V2, o cliente deve acessar apenas as próprias compras e o administrador deve manter a consulta necessária ao atendimento. A transição abrange links de e-mail, consulta pública antiga, retorno do Mercado Pago, atualização periódica do pedido e do pagamento e acesso administrativo aos PDFs. A apresentação de um identificador de pedido, isoladamente, não deve liberar dados pessoais.

O responsável informou que ainda não existem pedidos reais. O histórico da conta inclui compras antigas vinculadas ao cliente. Permanece aberta a destinação dos registros de desenvolvimento sem titular vinculado. Não há decisão de excluir esses registros ou de atribuí-los automaticamente por coincidência de e-mail.

### Capas e mensagens

As referências externas de capa da V1 devem continuar visíveis durante a transição. O planejamento deve cobrir livros sem imagem e falhas ao trocar a capa. A forma de migração das URLs existentes permanece em aberto.

Os e-mails de criação de pedido e aprovação de pagamento já fazem parte da loja. As mensagens de confirmação de conta, recuperação e alteração de senha ampliam esse conjunto. A inspeção no Mailpit cobre o desenvolvimento. O provedor para envio real será definido separadamente.

## 5. Fora do escopo acordado

- Marketplace, múltiplas lojas, novos tipos de produto e galeria de imagens por livro.
- Cupons, programa de fidelidade, favoritos, avaliações e recomendações personalizadas.
- Novos gateways de pagamento, transportadoras, integração com WhatsApp ou rastreamento em tempo real por um novo serviço.
- Novos módulos de emissão fiscal, gestão financeira, trocas, devoluções ou reembolsos por autoatendimento.
- Reescrita integral da aplicação, substituição geral da stack ou redesenho completo da interface.

Esses itens poderão voltar à discussão por solicitação do responsável. Correções dos fluxos atuais de pagamento, frete, interface e relatórios permanecem previstas.

## 6. Decisões ainda abertas

| Tema | Questão a resolver | Etapa de detalhamento |
| --- | --- | --- |
| Conta e CPF | Como tratar correção do CPF após a primeira compra, conflito com outra conta e mudança do e-mail já confirmado? | 00.04 · Regras de negócio |
| Confirmação e recuperação | Qual a validade dos links, como tratar reenvio e como retomar a compra após a confirmação? | 00.03 a 00.05 · Requisitos e regras |
| Pedidos e links antigos | Qual experiência oferecer para URLs antigas, sessão expirada no retorno do pagamento e registros de teste sem vínculo? | 00.03 e 00.04 · Fluxos e regras |
| Frete, estoque e pagamento | Quando admitir compra sem cotação, como tratar disputa pela última unidade, aprovação sem estoque e nova tentativa após recusa? | 00.04 · Regras de negócio |
| Autores e indicadores | Qual regra de inativação deve valer nos dois caminhos e quais períodos e estados devem compor os indicadores? | 00.04 · Regras de negócio |
| Imagens e infraestrutura | Quais formatos, limites, SDK, versão do SILO, políticas de acesso e estratégia de transição das capas adotar? | 00.05 e 00.08 · Requisitos técnicos e arquitetura |
| Implantação | Como configurar SMTP real, armazenamento e proteção dos dados por ambiente? | 00.08 e 00.10 · Arquitetura e roteiro |

## 7. Continuidade

A etapa 00.03 vai transformar as decisões funcionais em ações por ator, com pré-condições, fluxos alternativos e critérios de aceitação. As regras em aberto devem permanecer identificadas até serem resolvidas. As decisões técnicas e os testes terão registros próprios nas etapas 00.08 e 00.09.
