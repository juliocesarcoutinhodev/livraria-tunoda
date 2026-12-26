# Acesso administrativo em desenvolvimento

Use uma conta administrativa do ambiente, com os dados fornecidos pelo responsável por um canal privado. Os exemplos nos guias contêm valores fictícios. Não use exemplos como credenciais reais.

## Estado da conta inicial

Em 26/12/2026 o responsável decidiu manter o acesso administrativo atual durante o desenvolvimento. A migration V13 permanece inalterada, inclusive no JAR. Seu conteúdo histórico inclui a credencial inicial. Considere essa credencial conhecida. Mantenha o ambiente isolado e restrinja o acesso aos artefatos.

A troca das credenciais dos provedores é independente da senha administrativa. Antes de distribuir a aplicação, substituir a credencial da conta inicial em cada base afetada, definir o provisionamento para bases novas, conferir a invalidação das sessões anteriores e testar o novo acesso. Registrar apenas ambiente, responsável, data e resultado. Não editar uma migration já aplicada. Consulte a [documentação do Flyway](https://documentation.red-gate.com/flyway/flyway-concepts/migrations/versioned-migrations).

## Coleções Postman

1. Selecione o ambiente correto antes de autenticar. Defina os valores locais de `admin_email` e `admin_password` nesse ambiente e proteja a senha como variável sensível.
2. A requisição `Login Admin` compõe o JSON no script anterior ao envio. Sem os dois campos, o script solicita ao Postman que ignore o envio.
3. Os scripts de login e renovação continuam preenchendo `access_token` e `refresh_token` na coleção. Ao encerrar, execute a revogação aplicável e limpe os valores locais. Evite compartilhar ou exportar os valores e o histórico de requisições.

Consulte [variáveis do Postman](https://learning.postman.com/docs/sending-requests/variables/variables/). Use ambientes separados para desenvolvimento e homologação.

## Geração local de verificador BCrypt

O utilitário `GenerateBCryptHash` exige um console interativo privado e não recebe argumentos. Depois da compilação do backend, execute na pasta `backend` em um terminal sem gravação de sessão.

```sh
./mvnw dependency:build-classpath -Dmdep.outputFile=target/admin-classpath.txt
java -cp "target/classes:$(cat target/admin-classpath.txt)" br.com.iraquitantunoda.livrariatunoda.GenerateBCryptHash
```

Use uma senha nova e confirme-a quando solicitado. O utilitário exibe o verificador no console e não atualiza o banco. Trate a saída como material restrito. A substituição da credencial e a revogação de sessões exigem um procedimento operacional separado.
