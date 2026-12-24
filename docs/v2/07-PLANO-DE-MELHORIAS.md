# 07 · Plano de melhorias da Livraria Tunoda V2

[Índice da V2](README.md) · [Escopo aprovado](02-ESCOPO-V2.md) · [Catálogo de débitos](06-DEBITOS-TECNICOS.md) · Etapa 00.07 · 24/12/2026

**Recomendação de início** — priorizar a contenção do material sensível (M01), a proteção das consultas de pedidos e pagamentos (M04) e a reprodução dos fluxos críticos da V1 (M02). A primeira entrega funcional ao cliente pode ser um painel com conta, perfil e endereços, mesmo sem compras. A abertura do histórico depende de comprovar a titularidade. O checkout completo depende também da validação do frete, do estoque e da recuperação do pagamento.

Este é um plano proposto sobre a revisão `46e1ae4`. Nenhuma frente foi executada nesta etapa. As 16 frentes organizam os 74 registros do catálogo, os 33 [requisitos funcionais](03-REQUISITOS-FUNCIONAIS.md) e os 41 [requisitos não funcionais](05-REQUISITOS-NAO-FUNCIONAIS.md). O [diagnóstico](01-DIAGNOSTICO-V1.md) permanece como referência histórica de `b23afd4`.

## Ordem de trabalho proposta

| Momento | Frentes | Resultado que permite avançar |
| --- | --- | --- |
| Tratar exposições atuais | M01, primeiro recorte de M04 | Contenção conduzida em privado. Consulta administrativa separada e caminho de retorno avaliado antes de mudar o acesso público. |
| Construir evidência | M02 e M16 desde o início | Reproduzir o comportamento de cada fluxo antes de alterá-lo. Preparar os testes daquela entrega sem esperar a suíte completa. |
| Trabalhar em paralelo | M03, M07, M09 e M11 | Preparar sessão, corrigir o catálogo, validar o frete e testar a baixa com pedidos sintéticos. Uma frente não precisa aguardar as demais para investigar ou corrigir problemas independentes. |
| Abrir a área do cliente | M05, M06, primeira parte de M13 | Cliente consegue cadastrar-se, entrar, completar o perfil e gerir endereços. Administração consegue bloquear e desbloquear a conta. |
| Integrar compras próprias | Segundo recorte de M04, M08, M10, M12 e segunda parte de M13 | Cadastro durante a compra, retomada, pedido único, pagamento recuperável e histórico privado funcionam em conjunto, com as verificações de M09 e M11 concluídas. |
| Evoluir em paralelo | M14 e M15 | Documentos e indicadores conferidos. Upload de capas pode avançar com os contratos de livro e permissões administrativas preservados. |

A ordem indica dependências de integração. A prioridade individual de cada achado permanece no catálogo. A numeração M identifica a frente ao longo dos documentos da V2. A divisão em versões, a duração e a ordem de publicação ficam para 00.10.

### Dependências para demonstrar a jornada completa

O diagrama representa a proposta de evolução. As setas indicam o resultado que a próxima integração consome. M01, M02 e M16 atravessam as entregas. M14 e M15 têm validações independentes.

```mermaid
flowchart TD
    S["M03 · Sessões e permissões"] --> A["M05 · Conta e mensagens"]
    A --> E["M06 · Perfil e endereços"]
    A --> T["M04 · Titularidade com conta"]
    A --> C["M08 · Carrinho após login"]
    B["M07 · Disponibilidade do catálogo"] --> C
    E --> F["M09 · Frete para o destino escolhido"]
    E --> P["M13 · Painel sem compras"]
    C --> O["M10 · Criação do pedido"]
    F --> O
    T --> O
    O --> R["M12 · Pagamento e retomada"]
    W["M11 · Aprovação e estoque"] --> R
    T --> H["M13 · Histórico e detalhe"]
    P --> H
    R --> H
```

## Como acompanhar cada frente

Cada achado aparece uma vez no campo **Catálogo**, com um link para as evidências e linhas de código. Os requisitos podem aparecer em várias frentes. A saída de uma frente exige verificar os critérios aplicáveis dos requisitos vinculados. Os exemplos abaixo destacam o que mais expõe a loja a regressões.

| Registro de origem | Tratamento proposto |
| --- | --- |
| Problema confirmado | Reproduzir a condição, registrar o resultado esperado, corrigir e comparar os consumidores afetados. |
| Risco potencial | Investigar primeiro. Se o efeito não se reproduzir, registrar condições e limites da verificação antes de decidir por mudança. |
| Informação pendente | Responder à questão de negócio ou obter evidência técnica antes de fixar a regra correspondente. |
| Oportunidade ou decisão arquitetural | Avaliar durante a mudança do componente. Manter a solução atual quando o ganho não justificar o custo. A entrega funcional aprovada continua no escopo. |

## Frentes de melhoria

### M01 · Contenção e proteção de dados

**Imediata**

Começar em privado por SEG-01. Identificar os ambientes e consumidores afetados sem copiar valores. Verificar vigência e alcance com os responsáveis. Coordenar revogação ou troca do material exposto, substituição nos ambientes e prevenção de novo rastreamento. Tratar uma eventual alteração do histórico como decisão separada.

Em paralelo, verificar a saída do interceptor de frete. Limitar o diagnóstico aos campos necessários e usar marcadores sintéticos, inclusive com depuração habilitada.

**Critério de saída** — Cada ocorrência tem destino e responsável registrados sem segredos. As integrações continuam operando com a configuração válida, o material substituído não concede acesso e os marcadores protegidos não aparecem em respostas, imagens de contêiner distribuídas ou logs. Em caso de falha, recuperar a integração com configuração segura. Nunca restaurar o material exposto.

- **Catálogo** — [SEG-01](06-DEBITOS-TECNICOS.md#L58) · [SEG-08](06-DEBITOS-TECNICOS.md#L121)
- **Qualidade** — [RNF-SEG-007](05-REQUISITOS-NAO-FUNCIONAIS.md#L30) · [RNF-OBS-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L111)

### M02 · Base de verificação da V1

**Antes de alterar o fluxo correspondente**

Registrar a revisão e reproduzir o caminho npm usado pelo deploy e o Maven Wrapper do backend. Comparar as resoluções alternativas antes de conciliar o guia e os arquivos de dependências. Conservar as verificações existentes na integração contínua.

Preparar PostgreSQL 17 isolado com Flyway, partindo de base vazia e de uma V1 sintética. Manter testes rápidos. Acrescentar verificações HTTP, de navegador e de concorrência conforme cada frente avançar. Separar comportamento a preservar de defeito reproduzido.

**Critério de saída** — Há uma referência reproduzível do fluxo afetado, com resultados e falhas anteriores identificados. A evolução do esquema preserva registros e views nas duas trajetórias. Os cenários de rollback consultam outra transação. Definir os navegadores de aceite em P09.

- **Catálogo** — [ARQ-08](06-DEBITOS-TECNICOS.md#L710) · [QA-01](06-DEBITOS-TECNICOS.md#L721) · [QA-02](06-DEBITOS-TECNICOS.md#L730) · [QA-03](06-DEBITOS-TECNICOS.md#L739)
- **Qualidade** — [RNF-MAN-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L123) · [RNF-MAN-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L124) · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125) · [RNF-MAN-005](05-REQUISITOS-NAO-FUNCIONAIS.md#L127) · [RNF-SEG-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L24)

### M03 · Sessões e fronteiras de acesso

**Alta, antes de habilitar clientes**

Mapear consumidores dos tokens no corpo e nos cookies. Planejar a transição do armazenamento de renovação e das sessões existentes. Verificar a revogação após erro, o efeito da saída sobre o acesso já emitido e a segurança do mapeamento de usuário. Limitar redirecionamentos e testar proteção de operações por cookie e origens por ambiente.

Antes de introduzir o papel de cliente, verificar o Actuator em homologação e produção e separar as permissões da administração. Cobrir limite de tentativas no servidor ou na borda conforme P01. Tratar saída, expiração, troca de conta e respostas em andamento sem apagar o carrinho público.

**Critério de saída** — Bloquear uma conta impede a próxima operação protegida em duas sessões, impede login e renovação e preserva uma conta de controle. Desbloquear exige novo login. O usuário seguinte não vê dados anteriores. Sondas e acesso administrativo legítimo permanecem disponíveis. Repetir com contas sintéticas criadas pelo fluxo de M05.

- **Catálogo** — [SEG-03](06-DEBITOS-TECNICOS.md#L76) · [SEG-05](06-DEBITOS-TECNICOS.md#L94) · [SEG-06](06-DEBITOS-TECNICOS.md#L103) · [SEG-07](06-DEBITOS-TECNICOS.md#L112) · [SEG-09](06-DEBITOS-TECNICOS.md#L130) · [SEG-10](06-DEBITOS-TECNICOS.md#L139) · [SEG-12](06-DEBITOS-TECNICOS.md#L157) · [SEG-13](06-DEBITOS-TECNICOS.md#L166) · [SEG-14](06-DEBITOS-TECNICOS.md#L175) · [ARQ-07](06-DEBITOS-TECNICOS.md#L701)
- **Funcionais** — [RF-CLI-002](03-REQUISITOS-FUNCIONAIS.md#L92) · [RF-CLI-007](03-REQUISITOS-FUNCIONAIS.md#L147) · [RF-ADM-002](03-REQUISITOS-FUNCIONAIS.md#L321) · [RF-ADM-003](03-REQUISITOS-FUNCIONAIS.md#L332)
- **Qualidade** — [RNF-SEG-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L25) · [RNF-SEG-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L26) · [RNF-SEG-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L27) · [RNF-SEG-006](05-REQUISITOS-NAO-FUNCIONAIS.md#L29) · [RNF-OBS-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L112) · [RNF-SEG-007](05-REQUISITOS-NAO-FUNCIONAIS.md#L30)

### M04 · Titularidade de pedidos e pagamentos

**Alta, tratar a exposição desde o início**

Primeiro mapear o contrato compartilhado por confirmação, detalhe administrativo, consulta por e-mail, links, atualização periódica e retorno do provedor. Reduzir a exposição atual de dados privados e isolar a leitura administrativa. Até haver titular, decidir em Q04 como tratar o retorno antigo e manter os registros sem vínculo fora do histórico de terceiros.

Com a identidade de M03 e M05, vincular novas compras à conta autenticada no servidor. Verificar o vínculo ao listar, ler, criar ou processar pagamento e consultar seu estado. Tratar referências ainda ausentes e verificar a leitura tardia se o lookup continuar. Aplicar P02 aos campos visíveis.

**Critério de saída** — Com dois titulares, visitante e administrador, a matriz de acesso vale para todas as entradas. Uma negativa não inicia pagamento, nem devolve dados privados. Histórico antigo vinculado continua acessível. O administrador mantém detalhe e PDFs. Sessão vencida no retorno não confirma pagamento nem divulga o pedido.

- **Catálogo** — [SEG-02](06-DEBITOS-TECNICOS.md#L67) · [SEG-04](06-DEBITOS-TECNICOS.md#L85) · [API-05](06-DEBITOS-TECNICOS.md#L475) · [DAD-01](06-DEBITOS-TECNICOS.md#L524)
- **Funcionais** — [RF-PAI-002](03-REQUISITOS-FUNCIONAIS.md#L284) · [RF-PAI-003](03-REQUISITOS-FUNCIONAIS.md#L295) · [RF-ADM-001](03-REQUISITOS-FUNCIONAIS.md#L310) · [RF-ADM-005](03-REQUISITOS-FUNCIONAIS.md#L354)
- **Qualidade** — [RNF-SEG-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L24) · [RNF-SEG-008](05-REQUISITOS-NAO-FUNCIONAIS.md#L31) · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125)

### M05 · Cadastro e mensagens de conta

**Essencial para o painel**

Preparar o Mailpit no desenvolvimento e reaproveitar a renderização HTML da loja. Distinguir confirmação, recuperação e aviso de senha alterada. Preservar criação de pedido e aprovação de pagamento. Relacionar os avisos a eventos efetivados e verificar recuperação de falhas de envio.

Oferecer cadastro direto e durante a compra com nome completo, e-mail, senha e confirmação. Permitir entrada no painel com confirmação pendente. Separar confirmação e recuperação por finalidade e conta. Decidir troca de e-mail, reenvio, validade, reutilização e retomada em Q02 e P01.

**Critério de saída** — O cadastro dispensa CPF, endereço e telefone. Senhas divergentes não criam conta nem mensagem. Inspecionar no Mailpit os cinco tipos de mensagem, inclusive links e apresentação em tela estreita. A solicitação de recuperação não altera a senha. A troca efetiva invalida a senha anterior. Falhas de gravação não geram avisos de sucesso.

- **Catálogo** — [INT-01](06-DEBITOS-TECNICOS.md#L600)
- **Funcionais** — [RF-CLI-001](03-REQUISITOS-FUNCIONAIS.md#L81) · [RF-CLI-002](03-REQUISITOS-FUNCIONAIS.md#L92) · [RF-CLI-003](03-REQUISITOS-FUNCIONAIS.md#L103) · [RF-CLI-005](03-REQUISITOS-FUNCIONAIS.md#L125) · [RF-CLI-006](03-REQUISITOS-FUNCIONAIS.md#L136) · [RF-CLI-007](03-REQUISITOS-FUNCIONAIS.md#L147) · [RF-MSG-001](03-REQUISITOS-FUNCIONAIS.md#L417) · [RF-MSG-002](03-REQUISITOS-FUNCIONAIS.md#L428)
- **Qualidade** — [RNF-SEG-005](05-REQUISITOS-NAO-FUNCIONAIS.md#L28) · [RNF-SEG-006](05-REQUISITOS-NAO-FUNCIONAIS.md#L29) · [RNF-INT-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L60) · [RNF-OBS-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L111)

### M06 · Perfil e endereços

**Essencial para a primeira compra**

Permitir completar dados pelo painel ou na compra, reutilizar os dados salvos e exigir CPF ao finalizar. Garantir uma conta por CPF, inclusive com formatações diferentes e gravações simultâneas. Definir correção e conflito em Q01, visibilidade e retenção em P02.

Permitir vários endereços próprios e no máximo um principal. No checkout, marcar “Usar o endereço cadastral para entrega” ou escolher outro destino. Resolver em Q03 o vínculo entre cadastral e principal, a exclusão e o destino de uso único.

**Critério de saída** — Duas contas disputando o mesmo CPF não ficam ambas associadas. A troca simultânea de principal mantém a restrição. Editar ou excluir endereço não altera pedido anterior. Um destino diferente muda a revisão e exige cotação válida para aquele destino.

- **Funcionais** — [RF-CLI-004](03-REQUISITOS-FUNCIONAIS.md#L114) · [RF-END-001](03-REQUISITOS-FUNCIONAIS.md#L162) · [RF-END-002](03-REQUISITOS-FUNCIONAIS.md#L173) · [RF-END-003](03-REQUISITOS-FUNCIONAIS.md#L184) · [RF-CHK-001](03-REQUISITOS-FUNCIONAIS.md#L199)
- **Qualidade** — [RNF-DAD-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L41) · [RNF-DAD-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L42) · [RNF-SEG-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L24) · [RNF-SEG-008](05-REQUISITOS-NAO-FUNCIONAIS.md#L31)

### M07 · Catálogo e manutenção de livros

**Alta para disponibilidade e paginação**

Começar pelo contrato de disponibilidade, paginação e filtro de autor antes do corte da página. Conciliar ordenação por preço e parâmetros aceitos. Conferir datas na gravação e na leitura, escape do JSON-LD e apresentação de erros de validação e negócio na edição de autor.

Em uma entrega separada, decidir Q05 e Q07. Aplicar a política de autores na edição e na alteração de status. Conferir reativação com coautores, ajuste absoluto para zero e limites de estoque baixo. Compartilhar verificações apenas onde a regra coincidir.

**Critério de saída** — Um autor presente só na segunda página é encontrado com o total correto. Um livro indisponível continua consultável e não entra no carrinho como disponível. Administração e loja refletem o saldo após nova consulta. Verificar filtros, preços e limites também com resultado vazio.

- **Catálogo** — [API-01](06-DEBITOS-TECNICOS.md#L439) · [API-02](06-DEBITOS-TECNICOS.md#L448) · [API-03](06-DEBITOS-TECNICOS.md#L457) · [API-04](06-DEBITOS-TECNICOS.md#L466) · [API-06](06-DEBITOS-TECNICOS.md#L484) · [CAT-01](06-DEBITOS-TECNICOS.md#L410) · [CAT-02](06-DEBITOS-TECNICOS.md#L419) · [EST-03](06-DEBITOS-TECNICOS.md#L278) · [EST-04](06-DEBITOS-TECNICOS.md#L287) · [SEG-11](06-DEBITOS-TECNICOS.md#L148) · [ARQ-02](06-DEBITOS-TECNICOS.md#L656) · [ARQ-04](06-DEBITOS-TECNICOS.md#L674)
- **Funcionais** — [RF-CAT-001](03-REQUISITOS-FUNCIONAIS.md#L44) · [RF-ADM-004](03-REQUISITOS-FUNCIONAIS.md#L343)
- **Qualidade** — [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125) · [RNF-MAN-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L126) · [RNF-DES-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L86) · [RNF-ACE-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L98)

### M08 · Carrinho e retomada da compra

**Alta no caminho da compra**

Caracterizar o CartContext usado pelo checkout, a cópia local e os caminhos alternativos antes de centralizar qualquer lógica. Diferenciar carrinho vazio confirmado, alteração pendente e servidor indisponível. Permitir ajustes de quantidade e nova validação após falha.

Integrar a volta de cadastro, login e confirmação de M05. Conservar itens sem duplicá-los e revalidar preço e disponibilidade. Definir Q06 para preço alterado e moeda e Q02 para retorno em outro dispositivo. Separar a coordenação da tela apenas onde a mudança exigir.

**Critério de saída** — Limpar e recarregar em outra aba não restaura itens antigos. Voltar à compra na mesma navegação mantém quantidades válidas, não conclui o pedido e sinaliza alterações. Sem validação final válida, não há conversão nem início de pagamento.

- **Catálogo** — [CAR-02](06-DEBITOS-TECNICOS.md#L372) · [CAR-03](06-DEBITOS-TECNICOS.md#L381) · [CAR-04](06-DEBITOS-TECNICOS.md#L390) · [ARQ-03](06-DEBITOS-TECNICOS.md#L665) · [ARQ-05](06-DEBITOS-TECNICOS.md#L683)
- **Funcionais** — [RF-CAR-001](03-REQUISITOS-FUNCIONAIS.md#L55) · [RF-CAR-002](03-REQUISITOS-FUNCIONAIS.md#L66)
- **Qualidade** — [RNF-ACE-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L100) · [RNF-DAD-006](05-REQUISITOS-NAO-FUNCIONAIS.md#L46) · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125) · [RNF-DAD-007](05-REQUISITOS-NAO-FUNCIONAIS.md#L47)

### M09 · Cotação e escolha da entrega

**Alta, correções isoláveis na V1**

Corrigir a conversão do peso na fronteira do Melhor Envio e validar a seleção antes de acessar o preço. Preservar o filtro de transportadoras e serviços de 46e1ae4. Verificar título da tela, resposta vazia, ausência de opções permitidas, mensagem ao usuário e estado persistido após erro.

Distinguir a opção provisória de uma opção calculada, inclusive uma gratuita legítima. Revalidar carrinho, itens, quantidades, destino e prazo ao converter. Conferir a retomada da cotação já selecionada. Decidir Q08 para dispensa de frete, vencimento e ausência de serviço.

**Critério de saída** — 500 g e 0,5 kg produzem o mesmo peso na requisição. Alterar o CEP ou a quantidade invalida a seleção anterior. Falha do provedor não concede gratuidade nem perde o carrinho. O destino escolhido em M06 coincide com o usado na cotação e no pedido.

- **Catálogo** — [FRE-01](06-DEBITOS-TECNICOS.md#L298) · [FRE-02](06-DEBITOS-TECNICOS.md#L307) · [FRE-03](06-DEBITOS-TECNICOS.md#L316) · [FRE-04](06-DEBITOS-TECNICOS.md#L325) · [FRE-05](06-DEBITOS-TECNICOS.md#L334) · [FRE-06](06-DEBITOS-TECNICOS.md#L343) · [FRE-07](06-DEBITOS-TECNICOS.md#L352) · [INT-05](06-DEBITOS-TECNICOS.md#L636)
- **Funcionais** — [RF-CHK-001](03-REQUISITOS-FUNCIONAIS.md#L199) · [RF-CHK-002](03-REQUISITOS-FUNCIONAIS.md#L210)
- **Qualidade** — [RNF-DAD-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L44) · [RNF-INT-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L58) · [RNF-OBS-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L111) · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125)

### M10 · Conversão do carrinho em pedido

**Alta, integrar após M04, M05, M06, M08 e M09**

Na revisão e de novo no servidor ao criar, conferir conta ativa, sessão, confirmação de e-mail, cadastro completo com CPF, titular, itens, saldo, preços e entrega. A API calcula o valor final e a tela confronta esse valor com o que foi apresentado. Q06, Q08 e Q09 condicionam as políticas comerciais.

Criar o pedido com dados históricos e concluir o carrinho de forma consistente, mesmo com duas submissões. Identificar consumidores da rota legada antes de decidir sua retirada. A compra precisa continuar consultável se a etapa financeira falhar.

**Critério de saída** — Apenas a conta apta finaliza, inclusive se for bloqueada entre revisão e envio. Duas submissões do mesmo carrinho produzem um pedido. Uma falha de gravação deixa a compra recuperável. Duas unidades de R$ 30, uma de R$ 15 e frete de R$ 12 resultam em R$ 87 na revisão, no pedido e no pagamento.

- **Catálogo** — [CAR-01](06-DEBITOS-TECNICOS.md#L363) · [CAR-05](06-DEBITOS-TECNICOS.md#L399) · [EST-01](06-DEBITOS-TECNICOS.md#L260) · [API-07](06-DEBITOS-TECNICOS.md#L493)
- **Funcionais** — [RF-CHK-003](03-REQUISITOS-FUNCIONAIS.md#L221) · [RF-CHK-004](03-REQUISITOS-FUNCIONAIS.md#L232)
- **Qualidade** — [RNF-DAD-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L43) · [RNF-DAD-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L44) · [RNF-DAD-006](05-REQUISITOS-NAO-FUNCIONAIS.md#L46) · [RNF-DAD-007](05-REQUISITOS-NAO-FUNCIONAIS.md#L47) · [RNF-MAN-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L125)

### M11 · Aprovação, conciliação e baixa de estoque

**Alta, iniciar com pedidos sintéticos da V1**

Conferir origem do evento, consulta ao Mercado Pago, vínculo da referência, valor e moeda antes dos efeitos. Examinar unicidade da referência. Distinguir evento já tratado, aceitação com recuperação garantida e falha que precisa de nova tentativa. Registrar correlação sem dados pessoais.

Separar repetição do mesmo pagamento de disputa entre pedidos e ajuste administrativo. Definir Q09 para aprovação sem saldo e Q10 para evento tardio. Preservar evidência da aprovação externa quando a baixa falhar. Verificar o aviso de M05 após confirmação local.

**Critério de saída** — Com três unidades e compra de duas, repetir a aprovação em paralelo deixa uma unidade, uma confirmação e um aviso. Duas compras da última unidade não terminam ambas confirmadas. Falha no segundo item não deixa baixa parcial invisível. Reconsultar os saldos e os estados persistidos antes de reprocessar.

- **Catálogo** — [PAG-01](06-DEBITOS-TECNICOS.md#L186) · [PAG-03](06-DEBITOS-TECNICOS.md#L204) · [PAG-04](06-DEBITOS-TECNICOS.md#L213) · [PAG-05](06-DEBITOS-TECNICOS.md#L222) · [PAG-06](06-DEBITOS-TECNICOS.md#L231) · [EST-02](06-DEBITOS-TECNICOS.md#L269) · [DAD-04](06-DEBITOS-TECNICOS.md#L551)
- **Funcionais** — [RF-PAG-002](03-REQUISITOS-FUNCIONAIS.md#L258) · [RF-MSG-002](03-REQUISITOS-FUNCIONAIS.md#L428)
- **Qualidade** — [RNF-DAD-005](05-REQUISITOS-NAO-FUNCIONAIS.md#L45) · [RNF-DAD-006](05-REQUISITOS-NAO-FUNCIONAIS.md#L46) · [RNF-DAD-007](05-REQUISITOS-NAO-FUNCIONAIS.md#L47) · [RNF-INT-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L59) · [RNF-INT-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L60) · [RNF-OBS-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L110)

### M12 · Início e retomada do pagamento

**Alta, depende do tratamento de eventos de M11**

Tratar separadamente pedido criado, tentativa local, preferência externa e resultado confirmado. Definir em Q10 como retomar ou substituir uma tentativa, resolver cancelamento, recusa e expiração e reconhecer eventos tardios. Confrontar cada transição com o vínculo de M04 e o total de M10.

No retorno e na atualização periódica, distinguir estado pendente de falha de consulta. Impedir consultas simultâneas ao mesmo recurso na tela, descartar respostas antigas e encerrar consultas ao trocar de conta ou sair.

**Critério de saída** — Interromper após cada chamada, inclusive após o provedor aceitar a operação e antes de a loja receber a resposta. A compra original permanece consultável. Confirmar o estado externo antes de repetir a operação. O retorno por si só não confirma a compra e a retomada não duplica pedido ou cobrança.

- **Catálogo** — [PAG-02](06-DEBITOS-TECNICOS.md#L195) · [PAG-07](06-DEBITOS-TECNICOS.md#L240) · [PAG-08](06-DEBITOS-TECNICOS.md#L249) · [UX-03](06-DEBITOS-TECNICOS.md#L580) · [UX-04](06-DEBITOS-TECNICOS.md#L589)
- **Funcionais** — [RF-PAG-001](03-REQUISITOS-FUNCIONAIS.md#L247) · [RF-PAI-003](03-REQUISITOS-FUNCIONAIS.md#L295)
- **Qualidade** — [RNF-INT-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L59) · [RNF-DES-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L87) · [RNF-ACE-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L98) · [RNF-DAD-005](05-REQUISITOS-NAO-FUNCIONAIS.md#L45)

### M13 · Painel do cliente e atendimento

**Entrega em duas partes**

Primeiro entregar a visão geral com estado vazio, identificação, confirmação pendente, dados pessoais, endereços, alteração de senha e saída. Integrar pesquisa, consulta, bloqueio e desbloqueio na administração. Corrigir o estado anunciado do menu móvel e verificar foco e teclado nos diálogos compartilhados.

Depois integrar histórico e detalhe com itens, quantidades, valores, frete, destino, pedido, pagamento e entrega conforme dados disponíveis. Usar a mesma política de acesso para abertura direta, links antigos e retorno. Manter o atendimento administrativo separado.

**Critério de saída** — A conta nova navega sem compra prévia. Com dois pedidos próprios de épocas diferentes e um de terceiro, apenas os dois próprios aparecem. O resumo abre a compra correta. Trocar de cliente no atendimento não mantém o histórico anterior. Verificar teclado, leitor de tela e largura de 320 pixels CSS.

- **Catálogo** — [UX-01](06-DEBITOS-TECNICOS.md#L562) · [UX-02](06-DEBITOS-TECNICOS.md#L571)
- **Funcionais** — [RF-PAI-001](03-REQUISITOS-FUNCIONAIS.md#L273) · [RF-PAI-002](03-REQUISITOS-FUNCIONAIS.md#L284) · [RF-PAI-003](03-REQUISITOS-FUNCIONAIS.md#L295) · [RF-ADM-001](03-REQUISITOS-FUNCIONAIS.md#L310) · [RF-ADM-002](03-REQUISITOS-FUNCIONAIS.md#L321) · [RF-ADM-003](03-REQUISITOS-FUNCIONAIS.md#L332)
- **Qualidade** — [RNF-SEG-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L24) · [RNF-SEG-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L25) · [RNF-SEG-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L26) · [RNF-ACE-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L97) · [RNF-ACE-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L98) · [RNF-ACE-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L99)

### M14 · Documentos e indicadores

**Média, preservar acesso aos PDFs desde M04**

Verificar os PDFs efetivamente servidos contra as views e os arquivos compilados do Jasper. Conferir o complemento de entrega, pedidos antigos, endereços extensos e sub-relatório. Documentar como reproduzir as versões dos arquivos.

Para os indicadores, resolver Q11 por quadro. Comparar data de criação e aprovação, estados incluídos e período dos eventos. Validar o efeito de excluir inativos após o limite e medir o custo da leitura individual de livros antes de otimizar.

**Critério de saída** — A etiqueta e o relatório correspondem à compra original mesmo após editar o cadastro. O período declarado corresponde à consulta. Registros fora da janela não alteram a métrica delimitada. Conferir resultado vazio, títulos alterados e líder inativo.

- **Catálogo** — [INT-02](06-DEBITOS-TECNICOS.md#L609) · [INT-04](06-DEBITOS-TECNICOS.md#L627) · [ADM-01](06-DEBITOS-TECNICOS.md#L504) · [ADM-02](06-DEBITOS-TECNICOS.md#L513) · [DAD-03](06-DEBITOS-TECNICOS.md#L542)
- **Funcionais** — [RF-ADM-005](03-REQUISITOS-FUNCIONAIS.md#L354) · [RF-ADM-006](03-REQUISITOS-FUNCIONAIS.md#L365)
- **Qualidade** — [RNF-MAN-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L124) · [RNF-MAN-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L126) · [RNF-DES-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L86) · [RNF-MAN-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L123)

### M15 · Capas no PGSTY SILO

**Funcionalidade aprovada, independente da conta de cliente**

Planejar o serviço local no Docker Compose, o bucket da loja, a persistência e os acessos de leitura e escrita. Decidir versão, cliente de integração e tratamento das referências antigas em 00.08. Fechar P06 antes de aceitar arquivos. Restringir escrita e exclusão à administração.

Substituir o campo de URL por seleção de arquivo e prévia no cadastro e na edição. Publicar uma única capa por livro, permitir troca e remoção e manter a imagem padrão. Inventariar URLs válidas antes de restringir origens. Prever tratamento de objetos sem vínculo.

**Critério de saída** — Catálogo, detalhe e administração exibem a mesma capa após nova consulta e após recriar o serviço com os dados persistidos. Falha no envio ou na gravação mantém a anterior. Remover a capa preserva o livro. Confirmar leitura de URL antiga e negar gravação ao visitante e ao cliente.

- **Catálogo** — [CAT-03](06-DEBITOS-TECNICOS.md#L428)
- **Funcionais** — [RF-IMG-001](03-REQUISITOS-FUNCIONAIS.md#L380) · [RF-IMG-002](03-REQUISITOS-FUNCIONAIS.md#L391) · [RF-IMG-003](03-REQUISITOS-FUNCIONAIS.md#L402)
- **Qualidade** — [RNF-IMG-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L72) · [RNF-IMG-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L73) · [RNF-IMG-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L74) · [RNF-ACE-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L97) · [RNF-OPS-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L62)

### M16 · Operação, medição e recuperação

**Transversal, iniciar em M02 e verificar por entrega**

Medir tempos e tentativas efetivas de CEP, frete, pagamentos, e-mail e armazenamento. Correlacionar falhas e identificar alertas acionáveis. Comparar páginas de tamanhos diferentes, número de consultas, volume transferido, duração das transações e ocupação de conexões sob demora externa.

Usar os parâmetros P03, P04, P05, P07 e P08. Ensaiar restauração isolada do PostgreSQL e dos objetos do SILO, verificando correspondência com livros, pedidos, pagamentos e saldos. Alterar fronteiras de infraestrutura e estratégias de consulta apenas quando a medição ou a necessidade de isolamento justificar.

**Critério de saída** — Há resultado reproduzível por jornada e cenário de falha, com comparação sob a mesma carga, recuperação cronometrada e alertas verificados. Sem meta aprovada, registrar a medição como referência e manter a avaliação correspondente pendente.

- **Catálogo** — [INT-03](06-DEBITOS-TECNICOS.md#L618) · [ARQ-01](06-DEBITOS-TECNICOS.md#L647) · [ARQ-06](06-DEBITOS-TECNICOS.md#L692) · [DAD-02](06-DEBITOS-TECNICOS.md#L533)
- **Qualidade** — [RNF-INT-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L57) · [RNF-INT-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L58) · [RNF-OPS-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L61) · [RNF-OPS-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L62) · [RNF-DES-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L84) · [RNF-DES-002](05-REQUISITOS-NAO-FUNCIONAIS.md#L85) · [RNF-DES-003](05-REQUISITOS-NAO-FUNCIONAIS.md#L86) · [RNF-OBS-001](05-REQUISITOS-NAO-FUNCIONAIS.md#L110) · [RNF-OBS-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L113) · [RNF-MAN-004](05-REQUISITOS-NAO-FUNCIONAIS.md#L126)

## Decisões que condicionam a execução

As [questões de negócio](04-REGRAS-DE-NEGOCIO.md#decisões-em-aberto) e os [parâmetros de qualidade](05-REQUISITOS-NAO-FUNCIONAIS.md#parâmetros-em-aberto) continuam em aberto. Cada decisão condiciona apenas a parte indicada. É possível caracterizar o código atual e ensaiar alternativas enquanto a política correspondente estiver em discussão.

| Decidir antes de | Pendências | O que pode avançar desde já no planejamento |
| --- | --- | --- |
| Fechar o acesso e migrar o histórico | Q04 e P02, para links antigos, registros sem titular, visibilidade e retenção | Matriz de permissões e dados sintéticos com e sem vínculo. Não atribuir compras por coincidência de e-mail nem excluir registros sem decisão. |
| Disponibilizar cadastro e recuperação | Q02 e P01, para mudança de e-mail, confirmação, expiração, uso e tentativas | Conteúdo dos três e-mails de conta, inspeção local no Mailpit e estados do painel. |
| Salvar a complementação e reutilizar o destino | Q01 e Q03, para correção do CPF e ciclo de vida dos endereços | Verificar unicidade, isolamento e preservação dos dados históricos. |
| Uniformizar o catálogo | Q05 e Q07, para autores, saldo zero e alertas | Corrigir disponibilidade, paginação, ordenação e contratos de erro. |
| Aceitar o total e criar o pedido | Q06 e Q08, para mudança de preço, moeda, validade e dispensa de cotação | Verificar unidades de peso, seleção provisória, mudança de destino e cálculo com o mesmo carrinho. |
| Liberar o fluxo financeiro | Q09, Q10 e P03, para compromisso de saldo, exceções, retomada e tentativas | Comparar estados e efeitos persistidos de aprovações simultâneas, tardias e com resposta perdida. |
| Publicar indicadores e capas | Q11 para os indicadores e P06 para o upload | Separar a validação dos rankings da prova de leitura e persistência das capas. |
| Declarar prontidão operacional | P04, P05, P07, P08 e P09, para disponibilidade, recuperação, carga, alertas e navegadores | Registrar medições iniciais, versões e condições de execução. |

## Quando interromper ou retomar uma entrega

| Sinal encontrado em validação | Conduta proposta |
| --- | --- |
| Dados de outro cliente aparecem ou um bloqueio deixa sessão ativa | Suspender a liberação do caminho afetado, preservar o acesso administrativo autorizado e repetir a matriz de acesso após o ajuste. Evitar reabrir a consulta pública por identificador. |
| Contagem de pedidos ou vínculos difere após migração | Interromper a transição. Comparar identificadores e vínculos com a base de referência. Ensaiar recuperação em cópia isolada antes de retomar. |
| Pagamento pode ter sido aceito sem confirmação local | Consultar a situação externa e conciliar a tentativa original, a baixa e os avisos antes de repetir efeitos. Reverter uma versão da API não desfaz a operação no provedor. |
| Troca de capa deixa referência inválida | Preservar a associação anterior até confirmar a nova leitura. Identificar objetos sem vínculo antes de autorizar qualquer descarte. |
| Um alerta, limite ou critério não pôde ser verificado | Registrar o que ficou pendente, o impacto e a evidência faltante. Não declarar aprovado o critério correspondente. |

Para cada entrega futura, registrar revisão, ambiente, dados sintéticos, IDs de origem, resultado anterior e posterior, evidência sem dados privados, compatibilidade com a versão anterior e procedimento de recuperação. Manter separados os estados de planejado, implementado, verificado e publicado.

## Continuidade

- **00.08 · Decisões arquiteturais** — comparar opções para sessões, autorização e vínculo histórico, consistência da conversão, concorrência no estoque, conciliação, envio após confirmação da transação e integração com Mailpit e PGSTY SILO. Registrar compatibilidade com a stack vigente e impactos de migração. Versões, SDK, políticas do bucket e SMTP real permanecem por definir.
- **00.09 · Plano de testes** — transformar cada saída em cenários com os dois critérios de aceitação de cada requisito funcional, os RNFs e os achados pertinentes. Diferenciar caracterização da V1 e aceitação da V2.
- **00.10 e 00.11** — converter as dependências em entregas graduais e acompanhar resultados e pendências por ID. A revisão de 00.12 deve identificar qualquer lacuna antes da implementação.
