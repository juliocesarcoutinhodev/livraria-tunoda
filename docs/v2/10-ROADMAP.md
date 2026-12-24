# 10 · Roadmap de entregas da Livraria Tunoda V2

[Índice](README.md) · [Escopo](02-ESCOPO-V2.md) · [Melhorias](07-PLANO-DE-MELHORIAS.md) · [Arquitetura](08-DECISOES-ARQUITETURAIS.md) · [Testes](09-PLANO-DE-TESTES.md) · Etapa 00.10 · 24/12/2026

**Situação atual — planejamento.** As 13 entregas abaixo são propostas. Nenhuma foi iniciada nesta etapa. A referência de código é `46e1ae4`. A revisão `88f4282` alterou somente o índice da V2. Na preparação deste roadmap, havia alterações locais nos fontes e binários Jasper do pedido e do sub-relatório de itens. Em E12, confirmar a revisão dos quatro arquivos usada para gerar o PDF. Nenhuma dessas alterações foi feita ou validada nesta etapa.

**Antes de desenvolver** — concluir 00.11 e 00.12 e avisar o responsável antes da primeira implementação. No aviso, indicar o escopo inicial, os componentes e arquivos envolvidos, os impactos, as ações que alterariam o ambiente e as verificações previstas. Este documento não autoriza alterar o sistema, operar credenciais ou publicar uma versão.

## Marcos de entrega

| Marco proposto | Entregas | Demonstração que encerra o marco |
| --- | --- | --- |
| Base para evolução da V1 | E01, E02 e E03 | Exposição tratada em privado, comportamento anterior reproduzível e consultas protegidas sem perda de atendimento. |
| V2 em desenvolvimento · primeira demonstração | E04 e E05 | Cadastrar, consultar os três tipos de mensagem da conta no Mailpit, entrar com confirmação pendente, completar o perfil, manter endereços, bloquear e desbloquear o acesso. |
| V2 em desenvolvimento · compra completa | E06 a E10 | Começar como visitante, retomar o carrinho, confirmar e-mail, finalizar uma compra, recuperar uma interrupção e acompanhar pedidos próprios pelo painel. |
| V2 em desenvolvimento · catálogo e operação | E11 e E12 | Publicar e substituir uma capa no SILO local, consultar o acervo antigo, emitir PDFs e conferir indicadores. Este marco pode avançar em paralelo ao anterior. |
| V2 candidata à publicação | E13 | Repetir a jornada integrada, verificar compatibilidade na transição, recuperação e condições do ambiente de destino. |

Os marcos agrupam resultados demonstráveis da mesma V2. Evitar publicar uma conta de cliente no ambiente compartilhado enquanto o caminho antigo de compra ainda permitir pedidos sem vínculo ou leituras públicas de dados privados. Correções da V1 podem ser entregues isoladamente se preservarem os consumidores e passarem pelas verificações correspondentes.

## Sequência recomendada

1. **Primeiro ciclo** — começar pela contenção E01 e pela referência de teste E02 do fluxo de pedidos. Mapear com prioridade o acesso público de E03, sem aguardar a preparação de todas as suítes. A proteção de pedidos existentes tem precedência sobre a abertura do painel.
2. **Caminho do cliente** — seguir de E03 para E04 e E05. O primeiro painel precisa funcionar sem compras. Acompanhar a criação de pedidos com titular em E09 e o pagamento recuperável em E10.
3. **Correções independentes** — a partir da referência do fluxo em E02, antecipar E06, E07 e E08. Com uma única pessoa disponível, priorizar a conciliação de E08 antes de ampliar a compra e concluir os contratos de catálogo e frete antes de E09.
4. **Capas e administração** — encaixar E11 assim que a leitura de livros estiver estável. Começar a conferência dos documentos de E12 após separar o acesso administrativo. Repetir com os dados históricos de E09.
5. **Integração** — reunir as evidências de todas as entregas em E13. A operação e os testes acompanham cada mudança desde E02.

### Dependências principais

As setas indicam o que precisa estar disponível para integrar a entrega de destino. A preparação de dados, as comparações e a investigação podem começar antes.

```mermaid
flowchart TD
    E01["E01 · Contenção"] --> E13["E13 · Validação integrada"]
    E02["E02 · Referência V1"] --> E03["E03 · Sessões e acesso"]
    E03 --> E04["E04 · Conta e Mailpit"]
    E04 --> E05["E05 · Perfil e endereços"]
    E02 --> E06["E06 · Catálogo"]
    E02 --> E07["E07 · Frete"]
    E02 --> E08["E08 · Aprovação e estoque"]
    E05 --> E09["E09 · Checkout e histórico"]
    E06 --> E09
    E07 --> E09
    E08 --> E10["E10 · Pagamento e acompanhamento"]
    E09 --> E10
    E06 --> E11["E11 · Capas no SILO"]
    E03 --> E12["E12 · PDFs e indicadores"]
    E10 --> E13
    E11 --> E13
    E12 --> E13
```

**Dependências parciais** — em E02 basta a referência verificável do fluxo a alterar. De E06, E09 e E11 consomem o contrato de leitura de livros. Uma decisão pendente sobre autores não bloqueia automaticamente essas duas entregas. A política de saldo de E08 e E09 precisa ser compatível antes da compra integrada. A primeira demonstração de E09 pode usar pagamento simulado sem efetivar uma aprovação.

## Entregas e critérios de saída

E identifica uma entrega para o [controle de progresso](README.md#índice-de-trabalho). M identifica uma frente de melhoria. Os links V2-ADR apontam para propostas técnicas. Para cada RF, verificar CA-01 e CA-02 no plano de testes. T identifica um cenário técnico complementar. Quando uma verificação atravessar entregas, registrar o resultado parcial e repeti-la após a integração. Os links selecionam as verificações principais e preservam os vínculos aos RNFs e ao catálogo.

### E01 · Contenção de dados sensíveis

**Imediata** · Pode começar após o aviso de transição · [M01](07-PLANO-DE-MELHORIAS.md#L58)

Começar com SEG-01 em privado e verificar os registros do frete em SEG-08. Identificar ambientes e consumidores afetados, planejar a troca ou revogação de cada credencial aplicável e separar o tratamento do histórico Git. Não reproduzir valores nas evidências.

**Saída** — Cada ocorrência tem responsável e destino verificado. Material substituído não concede acesso. Integrações usam configuração válida e marcadores sintéticos protegidos não aparecem nos artefatos nem nos logs. Interromper a distribuição de artefatos afetados até concluir a contenção.

- **Decisões técnicas** — [V2-ADR-15](08-DECISOES-ARQUITETURAIS.md#L276)
- **Verificações** — [T01](09-PLANO-DE-TESTES.md#L184)

### E02 · Referência verificável da V1

**Preparação** · Pode começar após o aviso de transição · [M02](07-PLANO-DE-MELHORIAS.md#L71) · [M16](07-PLANO-DE-MELHORIAS.md#L265)

Reproduzir o build da revisão escolhida e registrar as diferenças entre os ambientes. Preparar PostgreSQL 17 isolado, dados sintéticos e simuladores. Começar pelas consultas compartilhadas, pelo login e pelas falhas transacionais. Acrescentar os demais casos V1-01 a V1-06 à medida que as frentes avancem.

**Saída** — Há um procedimento repetível e resultados anteriores para o fluxo que mudará. Identificar falhas preexistentes separadamente. Repetir T03 nas mudanças de esquema e T35 nas telas entregues. A suíte completa de navegador pode crescer junto com as entregas.

- **Decisões técnicas** — [V2-ADR-01](08-DECISOES-ARQUITETURAIS.md#L25) · [V2-ADR-03](08-DECISOES-ARQUITETURAIS.md#L59) · [V2-ADR-15](08-DECISOES-ARQUITETURAIS.md#L276)
- **Verificações** — [T02](09-PLANO-DE-TESTES.md#L185) · [T03](09-PLANO-DE-TESTES.md#L186) · [T35](09-PLANO-DE-TESTES.md#L243)

### E03 · Sessão e proteção dos caminhos existentes

**Segurança** · Depende de E02 · [M03](07-PLANO-DE-MELHORIAS.md#L84) · [M04](07-PLANO-DE-MELHORIAS.md#L98)

Iniciar a análise de exposição junto de E01. Separar a leitura administrativa do detalhe público, preservar PDFs e reduzir dados expostos no retorno antigo. Tratar controle de sessão, renovação, proteção das operações por cookie, destinos de login, cache por identidade e permissões operacionais. Conferir consumidores dos tokens antes de mudar a resposta.

**Saída** — Nos caminhos já existentes, uma referência isolada não concede acesso privado. O administrador mantém atendimento e o retorno não sinaliza aprovação indevida. Conferir a revogação fora da transação de falha. Validar a política de sessões simultâneas antes de abrir o papel de cliente. Completar a matriz com contas em E04 e pedidos próprios em E09.

- **Decisões técnicas** — [V2-ADR-04](08-DECISOES-ARQUITETURAIS.md#L75) · [V2-ADR-05](08-DECISOES-ARQUITETURAIS.md#L89) · [V2-ADR-06](08-DECISOES-ARQUITETURAIS.md#L101)
- **Verificações** — [T04](09-PLANO-DE-TESTES.md#L192) · [T05](09-PLANO-DE-TESTES.md#L193) · [T06](09-PLANO-DE-TESTES.md#L194) · [T07](09-PLANO-DE-TESTES.md#L195) · [T09](09-PLANO-DE-TESTES.md#L197) · [T10](09-PLANO-DE-TESTES.md#L198)

### E04 · Cadastro, acesso e mensagens no Mailpit

**Conta** · Depende de E03 · [M03](07-PLANO-DE-MELHORIAS.md#L84) · [M05](07-PLANO-DE-MELHORIAS.md#L112) · [M13](07-PLANO-DE-MELHORIAS.md#L223)

Entregar primeiro cadastro com nome, e-mail, senha e confirmação, login com identificação pelo servidor e painel em estado vazio. Integrar confirmação, recuperação e alteração de senha com os três e-mails HTML. Usar Mailpit no ambiente local. Incluir na administração a seleção de cliente necessária ao bloqueio e desbloqueio.

**Saída** — O cadastro público gera exclusivamente cliente. A conta pendente entra no painel e não conclui compra. Duas sessões comprovadamente ativas perdem acesso após bloqueio e não voltam com o desbloqueio. O Mailpit demonstra os avisos esperados e a ausência de aviso de sucesso em falhas. A integração com o carrinho fica para E09.

- **Decisões técnicas** — [V2-ADR-02](08-DECISOES-ARQUITETURAIS.md#L35) · [V2-ADR-04](08-DECISOES-ARQUITETURAIS.md#L75) · [V2-ADR-05](08-DECISOES-ARQUITETURAIS.md#L89) · [V2-ADR-12](08-DECISOES-ARQUITETURAIS.md#L213)
- **Verificações** — [RF-CLI-001](09-PLANO-DE-TESTES.md#L95) · [RF-CLI-002](09-PLANO-DE-TESTES.md#L96) · [RF-CLI-003](09-PLANO-DE-TESTES.md#L97) · [RF-CLI-005](09-PLANO-DE-TESTES.md#L99) · [RF-CLI-006](09-PLANO-DE-TESTES.md#L100) · [RF-CLI-007](09-PLANO-DE-TESTES.md#L101) · [RF-ADM-002](09-PLANO-DE-TESTES.md#L130) · [RF-ADM-003](09-PLANO-DE-TESTES.md#L131) · [RF-MSG-001](09-PLANO-DE-TESTES.md#L143) · [T04](09-PLANO-DE-TESTES.md#L192) · [T05](09-PLANO-DE-TESTES.md#L193) · [T06](09-PLANO-DE-TESTES.md#L194) · [T07](09-PLANO-DE-TESTES.md#L195) · [T08](09-PLANO-DE-TESTES.md#L196) · [T11](09-PLANO-DE-TESTES.md#L199) · [T26](09-PLANO-DE-TESTES.md#L229)

### E05 · Perfil, endereços e atendimento

**Primeiro painel utilizável** · Depende de E04 · [M06](07-PLANO-DE-MELHORIAS.md#L126) · [M13](07-PLANO-DE-MELHORIAS.md#L223)

Permitir completar os dados pelo painel, associar um CPF a uma só conta e administrar vários endereços com no máximo um principal. Disponibilizar pesquisa e consulta administrativa. Mostrar o estado sem compras e os caminhos de edição de perfil, senha, endereços e saída.

**Saída** — O cliente utiliza o painel sem compra prévia. CPF e principal resistem a gravações simultâneas. A troca de seleção no atendimento não mistura clientes. Conferir histórico e resumo de compra com dados de teste e repetir com compras da loja em E09 e E10.

- **Decisões técnicas** — [V2-ADR-02](08-DECISOES-ARQUITETURAIS.md#L35) · [V2-ADR-03](08-DECISOES-ARQUITETURAIS.md#L59) · [V2-ADR-06](08-DECISOES-ARQUITETURAIS.md#L101) · [V2-ADR-07](08-DECISOES-ARQUITETURAIS.md#L123)
- **Verificações** — [RF-CLI-004](09-PLANO-DE-TESTES.md#L98) · [RF-END-001](09-PLANO-DE-TESTES.md#L107) · [RF-END-002](09-PLANO-DE-TESTES.md#L108) · [RF-END-003](09-PLANO-DE-TESTES.md#L109) · [RF-PAI-001](09-PLANO-DE-TESTES.md#L121) · [RF-ADM-001](09-PLANO-DE-TESTES.md#L129) · [T09](09-PLANO-DE-TESTES.md#L197) · [T12](09-PLANO-DE-TESTES.md#L200) · [T26](09-PLANO-DE-TESTES.md#L229)

### E06 · Catálogo e manutenção de livros

**Correção independente** · Depende de E02 · [M07](07-PLANO-DE-MELHORIAS.md#L139)

Separar a correção de disponibilidade, filtro de autor, paginação, ordenação, validação e metadados da decisão comercial sobre autores e estoque. Estabilizar os campos de leitura de livro usados pelo carrinho e pelas capas antes de modificar o envio de imagem.

**Saída** — A busca alcança livros fora da primeira página, a disponibilidade coincide com o saldo e a edição apresenta os erros corretos. O contrato de leitura pode seguir para E09 e E11 enquanto as verificações condicionadas a Q05 e Q07 permanecem registradas em E06.

- **Decisões técnicas** — [V2-ADR-01](08-DECISOES-ARQUITETURAIS.md#L25) · [V2-ADR-14](08-DECISOES-ARQUITETURAIS.md#L258)
- **Verificações** — [RF-CAT-001](09-PLANO-DE-TESTES.md#L87) · [RF-ADM-004](09-PLANO-DE-TESTES.md#L132) · [T13](09-PLANO-DE-TESTES.md#L206) · [T14](09-PLANO-DE-TESTES.md#L207) · [T15](09-PLANO-DE-TESTES.md#L208)

### E07 · Cotação e seleção do frete

**Correção independente** · Depende de E02 · [M09](07-PLANO-DE-MELHORIAS.md#L167)

Corrigir unidades de peso e validar a seleção antes de ler o preço. Preservar o filtro de transportadoras e serviços de `46e1ae4`. Distinguir opção provisória, serviço calculado gratuito e ausência de oferta. Conferir estado persistido após falha e retomada da seleção.

**Saída** — O simulador recebe peso equivalente para 500 g e 0,5 kg. A opção provisória não autoriza entrega. Troca de destino ou de itens invalida a seleção anterior. Conferir novamente com os endereços da conta em E09.

- **Decisões técnicas** — [V2-ADR-08](08-DECISOES-ARQUITETURAIS.md#L135)
- **Verificações** — [RF-CHK-002](09-PLANO-DE-TESTES.md#L111) · [T18](09-PLANO-DE-TESTES.md#L211) · [T19](09-PLANO-DE-TESTES.md#L212) · [T31](09-PLANO-DE-TESTES.md#L239)

### E08 · Conciliação, aprovação e estoque

**Integridade financeira** · Depende de E02 · [M11](07-PLANO-DE-MELHORIAS.md#L195) · [M16](07-PLANO-DE-MELHORIAS.md#L265)

Começar com pedidos sintéticos da V1 e notificações simuladas. Verificar origem, referência, valor, moeda e estado. Separar recebimento recuperável, decisão sobre a compra e efeitos da aprovação. Coordenar a baixa com ajustes de saldo e impedir que alterações de metadados sobrescrevam uma venda.

**Saída** — Mesmo com repetições simultâneas do evento, há uma única baixa por item. Duas vendas da última unidade não terminam ambas confirmadas. Uma falha no segundo livro deixa evidência recuperável e nenhum efeito parcial sem tratamento. Validar a emissão lógica do aviso aqui e a chegada ao Mailpit em E10.

- **Decisões técnicas** — [V2-ADR-09](08-DECISOES-ARQUITETURAIS.md#L147) · [V2-ADR-10](08-DECISOES-ARQUITETURAIS.md#L159) · [V2-ADR-11](08-DECISOES-ARQUITETURAIS.md#L171) · [V2-ADR-12](08-DECISOES-ARQUITETURAIS.md#L213)
- **Verificações** — [RF-PAG-002](09-PLANO-DE-TESTES.md#L120) · [T21](09-PLANO-DE-TESTES.md#L219) · [T22](09-PLANO-DE-TESTES.md#L220) · [T23](09-PLANO-DE-TESTES.md#L221) · [T31](09-PLANO-DE-TESTES.md#L239) · [T33](09-PLANO-DE-TESTES.md#L241)

### E09 · Carrinho, checkout e pedido do titular

**Integração da compra** · Depende de E03, E05, E06, E07 · [M04](07-PLANO-DE-MELHORIAS.md#L98) · [M06](07-PLANO-DE-MELHORIAS.md#L126) · [M08](07-PLANO-DE-MELHORIAS.md#L153) · [M09](07-PLANO-DE-MELHORIAS.md#L167) · [M10](07-PLANO-DE-MELHORIAS.md#L181) · [M13](07-PLANO-DE-MELHORIAS.md#L223)

Preservar o carrinho ao entrar, cadastrar e confirmar. Permitir completar dados no checkout, marcar “Usar o endereço cadastral para entrega” ou escolher outro destino. Revalidar sessão, confirmação, CPF, telefone, endereço, saldo, preços e frete no servidor. Vincular o pedido à conta e preservar a cópia dos dados da compra.

**Saída** — Dois envios de um carrinho produzem um pedido. O titular vê o pedido novo e as compras antigas já vinculadas. B não vê compras de A. Uma compra sem titular não é transferida pelo e-mail. Mudar o perfil preserva os dados históricos. Demonstrar a conversão isoladamente em desenvolvimento. Integrar pagamento e retorno antes de liberar o fluxo completo.

- **Decisões técnicas** — [V2-ADR-03](08-DECISOES-ARQUITETURAIS.md#L59) · [V2-ADR-06](08-DECISOES-ARQUITETURAIS.md#L101) · [V2-ADR-07](08-DECISOES-ARQUITETURAIS.md#L123) · [V2-ADR-08](08-DECISOES-ARQUITETURAIS.md#L135) · [V2-ADR-09](08-DECISOES-ARQUITETURAIS.md#L147)
- **Verificações** — [RF-CAR-001](09-PLANO-DE-TESTES.md#L88) · [RF-CAR-002](09-PLANO-DE-TESTES.md#L89) · [RF-CHK-001](09-PLANO-DE-TESTES.md#L110) · [RF-CHK-002](09-PLANO-DE-TESTES.md#L111) · [RF-CHK-003](09-PLANO-DE-TESTES.md#L112) · [RF-CHK-004](09-PLANO-DE-TESTES.md#L113) · [RF-PAI-002](09-PLANO-DE-TESTES.md#L122) · [RF-ADM-001](09-PLANO-DE-TESTES.md#L129) · [T09](09-PLANO-DE-TESTES.md#L197) · [T10](09-PLANO-DE-TESTES.md#L198) · [T12](09-PLANO-DE-TESTES.md#L200) · [T16](09-PLANO-DE-TESTES.md#L209) · [T17](09-PLANO-DE-TESTES.md#L210) · [T18](09-PLANO-DE-TESTES.md#L211) · [T19](09-PLANO-DE-TESTES.md#L212) · [T20](09-PLANO-DE-TESTES.md#L218) · [T26](09-PLANO-DE-TESTES.md#L229)

### E10 · Pagamento recuperável e acompanhamento

**Jornada integrada** · Depende de E08, E09 · [M04](07-PLANO-DE-MELHORIAS.md#L98) · [M05](07-PLANO-DE-MELHORIAS.md#L112) · [M10](07-PLANO-DE-MELHORIAS.md#L181) · [M11](07-PLANO-DE-MELHORIAS.md#L195) · [M12](07-PLANO-DE-MELHORIAS.md#L209) · [M13](07-PLANO-DE-MELHORIAS.md#L223)

Integrar tentativa, preferência, consulta e retorno do Mercado Pago com o pedido autorizado. Permitir acompanhar a compra pelo painel, inclusive após interrupção. Diferenciar falha de consulta de pagamento pendente. Reconciliar resposta perdida ou tardia antes de repetir qualquer efeito.

**Saída** — Na jornada de R$ 87 do plano de testes, o pedido permanece consultável e o resumo leva ao detalhe correto. Uma volta sem aprovação não confirma pagamento. Comparar os dois avisos de compra no Mailpit, inclusive com repetição da notificação. Confirmar ausência de cobrança ou baixa duplicada no simulador e no banco.

- **Decisões técnicas** — [V2-ADR-06](08-DECISOES-ARQUITETURAIS.md#L101) · [V2-ADR-10](08-DECISOES-ARQUITETURAIS.md#L159) · [V2-ADR-11](08-DECISOES-ARQUITETURAIS.md#L171) · [V2-ADR-12](08-DECISOES-ARQUITETURAIS.md#L213) · [V2-ADR-14](08-DECISOES-ARQUITETURAIS.md#L258)
- **Verificações** — [RF-PAG-001](09-PLANO-DE-TESTES.md#L119) · [RF-PAG-002](09-PLANO-DE-TESTES.md#L120) · [RF-PAI-001](09-PLANO-DE-TESTES.md#L121) · [RF-PAI-003](09-PLANO-DE-TESTES.md#L123) · [RF-MSG-002](09-PLANO-DE-TESTES.md#L144) · [T09](09-PLANO-DE-TESTES.md#L197) · [T10](09-PLANO-DE-TESTES.md#L198) · [T11](09-PLANO-DE-TESTES.md#L199) · [T20](09-PLANO-DE-TESTES.md#L218) · [T21](09-PLANO-DE-TESTES.md#L219) · [T22](09-PLANO-DE-TESTES.md#L220) · [T23](09-PLANO-DE-TESTES.md#L221) · [T24](09-PLANO-DE-TESTES.md#L222) · [T25](09-PLANO-DE-TESTES.md#L223) · [T26](09-PLANO-DE-TESTES.md#L229)

### E11 · Capas no PGSTY SILO

**Entrega paralela** · Depende de E06 · [M07](07-PLANO-DE-MELHORIAS.md#L139) · [M15](07-PLANO-DE-MELHORIAS.md#L251)

Preparar Compose local, bucket e acesso restrito à escrita administrativa. Validar cliente e persistência antes de trocar o formulário de URL por seleção, prévia, substituição e remoção. Preservar referência antiga válida e imagem padrão. A integração do serviço pode ser ensaiada antes de E06.

**Saída** — As três telas mostram a mesma capa. Uma falha de envio ou gravação conserva a anterior. A remoção preserva o livro. Conferir troca concorrente, leitura após recriação, objetos sem vínculo e negação de escrita a quem não é administrador. A publicação depende também da permissão de E03.

- **Decisões técnicas** — [V2-ADR-13](08-DECISOES-ARQUITETURAIS.md#L235) · [V2-ADR-14](08-DECISOES-ARQUITETURAIS.md#L258)
- **Verificações** — [RF-IMG-001](09-PLANO-DE-TESTES.md#L140) · [RF-IMG-002](09-PLANO-DE-TESTES.md#L141) · [RF-IMG-003](09-PLANO-DE-TESTES.md#L142) · [T26](09-PLANO-DE-TESTES.md#L229) · [T29](09-PLANO-DE-TESTES.md#L232) · [T30](09-PLANO-DE-TESTES.md#L233) · [T34](09-PLANO-DE-TESTES.md#L242)

### E12 · PDFs, atendimento e indicadores

**Entrega paralela** · Depende de E03 · [M04](07-PLANO-DE-MELHORIAS.md#L98) · [M14](07-PLANO-DE-MELHORIAS.md#L237)

Validar relatório, sub-relatório e etiqueta com os arquivos realmente empacotados. Comparar rankings e filtros com dados de referência conhecidos. Fazer a conferência dos documentos independentemente da decisão sobre quais eventos entram em cada indicador.

**Saída** — A administração consulta os documentos da compra correta. O complemento fica legível quando informado. O período de cada indicador coincide com a consulta. Repetir os PDFs após E09 com endereço editado e permissão do cliente negada.

- **Decisões técnicas** — [V2-ADR-06](08-DECISOES-ARQUITETURAIS.md#L101) · [V2-ADR-14](08-DECISOES-ARQUITETURAIS.md#L258)
- **Verificações** — [RF-ADM-005](09-PLANO-DE-TESTES.md#L133) · [RF-ADM-006](09-PLANO-DE-TESTES.md#L134) · [T09](09-PLANO-DE-TESTES.md#L197) · [T27](09-PLANO-DE-TESTES.md#L230) · [T28](09-PLANO-DE-TESTES.md#L231) · [T32](09-PLANO-DE-TESTES.md#L240)

### E13 · Validação integrada e decisão de publicação

**Candidata à V2** · Depende de E01, E02, E03, E04, E05, E06, E07, E08, E09, E10, E11, E12 · [M01](07-PLANO-DE-MELHORIAS.md#L58) · [M02](07-PLANO-DE-MELHORIAS.md#L71) · [M16](07-PLANO-DE-MELHORIAS.md#L265)

Revalidar os contratos na ordem real do deploy. Executar as quatro jornadas críticas da etapa 00.09, os cenários afetados e a recuperação conjunta de PostgreSQL e SILO. Registrar o que depende de provedor ou ambiente real e as decisões ainda pendentes. Verificar a configuração de SMTP apropriada ao destino.

**Saída** — Há evidência por entrega, riscos residuais identificados, procedimento de recuperação ensaiado e decisão explícita sobre o ambiente de destino. A validação local com Mailpit e provedores simulados demonstra a jornada local. A publicação externa permanece uma decisão posterior.

- **Decisões técnicas** — [V2-ADR-01](08-DECISOES-ARQUITETURAIS.md#L25) · [V2-ADR-03](08-DECISOES-ARQUITETURAIS.md#L59) · [V2-ADR-15](08-DECISOES-ARQUITETURAIS.md#L276)
- **Verificações** — [T01](09-PLANO-DE-TESTES.md#L184) · [T02](09-PLANO-DE-TESTES.md#L185) · [T03](09-PLANO-DE-TESTES.md#L186) · [T31](09-PLANO-DE-TESTES.md#L239) · [T32](09-PLANO-DE-TESTES.md#L240) · [T33](09-PLANO-DE-TESTES.md#L241) · [T34](09-PLANO-DE-TESTES.md#L242) · [T35](09-PLANO-DE-TESTES.md#L243)

## Decisões a resolver no momento certo

| Antes de concluir | Questões de negócio e parâmetros | Efeito da decisão |
| --- | --- | --- |
| E03 e E04 | Q02, Q04, P01 e P02 | Definir o caminho de links antigos e de sessão ausente, a visibilidade dos dados, reenvio e validade das ações. Confirmar a política de sessões de clientes de V2-ADR-04 sem alterar silenciosamente a de administradores. |
| E05 | Q01 e Q03 | Definir correção ou conflito de CPF, relação entre endereço cadastral e principal, exclusão e destino avulso. |
| E06 | Q05 e Q07 | Acordar as regras de autores, reativação, saldo absoluto zero e alertas de estoque. |
| E07 e E09 | Q06 e Q08 | Resolver alterações de preço, moeda, dispensa ou vencimento da cotação e ausência de oferta. |
| E08, E09 e E10 | Q09, Q10 e P03 | Decidir quando comprometer estoque, como tratar aprovação sem saldo, nova tentativa e evento tardio. Confirmar prazos e repetições das integrações antes de liberar a compra. |
| E11 | P06 e V2-ADR-13 | Validar formatos, limites, cliente Java, versão do SILO e transição de referências antigas. |
| E12 | Q11 | Fixar período, data e estados elegíveis de cada indicador. |
| E13 | P04, P05, P07, P08 e P09 | Confrontar disponibilidade, restauração, capacidade, alertas e navegadores com metas aprovadas. Iniciar as medições e a escolha da matriz em E02. |

Consultar as [questões completas](04-REGRAS-DE-NEGOCIO.md#decisões-em-aberto) e os [parâmetros de aceite](05-REQUISITOS-NAO-FUNCIONAIS.md#parâmetros-em-aberto). Uma variante sem decisão permanece pendente. Conservar os resultados das variantes independentes.

## Publicação e recuperação

O [workflow versionado](../../.github/workflows/deploy.yml#L3) reage a envios para `main` e permite acionamento manual. Os trabalhos de publicação e deploy têm condição de branch. A [sequência de implantação](../../.github/workflows/deploy.yml#L219) chama a API antes da web. O [guia de operação](../../deploy/README.md#L25) informa que a troca de imagem não reverte migrations Flyway. A ordem abaixo é uma recomendação para ensaio futuro. Nenhum deploy foi acionado.

1. **Preparar** — identificar revisões e imagens de origem e destino, confirmar cópias recuperáveis e ensaiar a migração. Ensaiar o estado intermediário com API nova e interface anterior. Um corte de acesso precisa manter um caminho seguro de retorno. Se a combinação for incompatível, preparar primeiro uma versão intermediária que suporte a transição.
2. **Integrar** — validar o frontend novo com a API nova, repetir as quatro [jornadas críticas](09-PLANO-DE-TESTES.md#ordem-de-execução-e-evidência) e conferir retorno do pagamento, links de e-mail, histórico, PDFs e capas legadas. Retirar contratos antigos só depois de identificar e migrar consumidores.
3. **Decidir a publicação** — registrar resultados por ambiente. Antes de uma publicação externa, confirmar remetente e envio real, armazenamento persistente, política de acesso e configuração dos provedores. Mailpit permanece restrito ao desenvolvimento. Não usar aprovação local como evidência de entrega externa.
4. **Interromper e recuperar** — se a web falhar após a atualização da API, manter apenas uma combinação comprovadamente compatível. Avaliar esquema e dados gravados desde a mudança antes de retornar imagens. Repetir os testes que motivaram a interrupção.

| Motivo para interromper a liberação afetada | Condição de retomada |
| --- | --- |
| Exposição de dados, conta bloqueada com acesso ou pedido transferido indevidamente | Corrigir o vínculo ou a autorização e repetir os testes por ator. Não restaurar a leitura pública para contornar a falha. |
| Duplicidade de compra ou baixa, aprovação sem estado local verificável | Conciliar o provedor, as tentativas, o pedido, os saldos e os avisos antes de qualquer repetição com efeitos. |
| Diferença de esquema, perda de histórico ou documento inconsistente | Comparar a referência de origem e a restauração isolada. Revalidar views, dados históricos e PDFs. |
| Capa ilegível ou perda do objeto anterior | Manter a última associação legível, comparar inventário e referências e conferir as três telas antes do descarte de qualquer objeto. |

## Duração e continuidade

O projeto não informa a capacidade da equipe, o ritmo de entregas nem uma janela de publicação que sustentem datas. A estimativa de duração será revista ao concluir E02, usando o tempo observado de preparação, o esforço por componente e a disponibilidade da equipe. Em E05, reavaliar a previsão da compra integrada considerando os resultados de E07 e E08 disponíveis até então. Distinguir tempo de implementação, espera de decisão e validação.

O primeiro registro de **00.11** deve manter E01 a E13 como planejadas, com dependências, variantes pendentes e espaço para evidências. Em **00.12**, revisar a coerência entre requisitos, propostas técnicas, testes e ordem de entrega. Ao chegar à transição para o desenvolvimento, avisar o responsável antes de iniciar a primeira alteração.
