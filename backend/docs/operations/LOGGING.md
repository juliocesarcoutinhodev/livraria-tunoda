# 📝 Logs Estruturados - Livraria Tunoda

## 🎯 Visão Geral

Sistema de logs estruturados e padronizados para facilitar diagnóstico, auditoria e observabilidade da aplicação.

## 📋 Características

### ✅ Implementado:

- ✅ Logs em JSON no profile `production`
- ✅ Logs legíveis nos profiles `local` e `dev`
- ✅ Nível de log configurável por ambiente
- ✅ MDC (Mapped Diagnostic Context) com `requestId`
- ✅ Logs de startup, erros globais e requisições críticas
- ✅ Falhas em operações críticas registradas por tipo de exceção
- ✅ Proteções específicas para dados de autenticação, CEP e CPF

## 🏗️ Arquitetura

### Componentes

```
infrastructure/
  └── config/
      └── logging/
          ├── RequestIdFilter.java                # Adiciona requestId ao MDC
          ├── CriticalOperationsLoggingAspect.java # Logs de operações críticas
          └── (logback-spring.xml na resources)    # Configuração Logback
```

## 📊 Formato de Logs

### Local / Dev (Legível)

```
2026-01-17 10:30:45 [http-nio-8080-exec-1] [a1b2c3d4-e5f6-7890] INFO  c.i.l.a.u.CreatePaymentUseCase - Iniciando operação crítica: CreatePaymentUseCase.execute com argumentos: [cartId=123, token=***]
```

**Formato:**
```
timestamp [thread] [requestId] level logger - mensagem
```

### Produção (JSON)

```json
{
  "timestamp": "2026-01-17T10:30:45.123Z",
  "level": "INFO",
  "logger": "br.com.iraquitantunoda.livrariatunoda.application.usecase.CreatePaymentUseCase",
  "message": "Iniciando operação crítica: CreatePaymentUseCase.execute",
  "thread": "http-nio-8080-exec-1",
  "requestId": "a1b2c3d4-e5f6-7890",
  "application": "livraria-tunoda"
}
```

## 🔧 Configuração

### Logback (logback-spring.xml)

Arquivo localizado em: `src/main/resources/logback-spring.xml`

**Profiles:**

- `local`, `dev` → Console legível com detalhes
- `staging` → Console legível com menos detalhes
- `prod`, `production` → Console JSON

### Níveis de Log por Ambiente

#### Local / Dev
```yaml
root: INFO
aplicacao: DEBUG
sql: DEBUG
web: INFO
melhor-envio: DEBUG
mercado-pago: DEBUG
```

#### Staging
```yaml
root: INFO
aplicacao: INFO
sql: WARN
web: INFO
```

#### Produção
```yaml
root: WARN
aplicacao: INFO
sql: ERROR
web: WARN
melhor-envio: INFO
mercado-pago: INFO
```

## 🔍 MDC (Mapped Diagnostic Context)

### RequestId

O `RequestIdFilter` aceita `X-Request-ID` no formato hexadecimal de um UUID com hífens. Sem o cabeçalho ou com outro formato, gera um UUID. Durante a chamada, o filtro disponibiliza `requestId` no MDC da thread e remove essa chave ao terminar. O identificador serve para correlação. Repetições são possíveis e o formato não comprova identidade.

```bash
curl -H "X-Request-ID: 5c95ffbb-42e6-4cfe-b48f-20f91269a938" http://localhost:8080/api/public/books
```

### Como Usar no Código

```java
import org.slf4j.MDC;

// Obter requestId atual
String requestId = MDC.get("requestId");

// Adicionar informação customizada ao MDC
MDC.put("userId", "user-123");
log.info("Processando pagamento"); // Logs incluirão userId

// Limpar informação customizada
MDC.remove("userId");
```

## 📌 Operações Críticas Logadas

O `CriticalOperationsLoggingAspect` registra automaticamente:

### 1. Pagamento
- `CreatePaymentUseCase`
- `ProcessPaymentUseCase`

### 2. Frete
- `CalculateShippingUseCase`
- `SelectShippingOptionUseCase`

### Informações Logadas:

**Entrada:**
```
INFO - Iniciando operação crítica: CreatePaymentUseCase.execute
```

**Sucesso:**
```
INFO - Operação crítica concluída com sucesso: CreatePaymentUseCase.execute em 245ms
```

Em caso de erro, o aspecto registra classe, método, duração e tipo da exceção. A exceção segue para o tratamento da aplicação.

## 🛡️ Segurança e Sanitização

### Dados Sensíveis NÃO Logados

❌ **Nunca logue:**
- Tokens de autenticação (JWT, Bearer)
- Senhas
- CPF / CNPJ
- Números de cartão de crédito
- Códigos de segurança (CVV)
- Chaves de API

### Limites do diagnóstico

O aspecto registra metadados e não inspeciona os argumentos. Os interceptores de frete e pagamento omitem caminhos, cabeçalhos e corpos. Os handlers usam `RequestPathSanitizer` para a rota de CEP e os segmentos reconhecidos de CPF e CEP. Essa proteção não abrange campos novos ou outros emissores de log automaticamente.

Mantenha `org.springframework.web` em `INFO` ou mais restritivo. Com `DEBUG`, o [Spring MVC](https://github.com/spring-projects/spring-framework/blob/v6.2.15/spring-webmvc/src/main/java/org/springframework/web/servlet/mvc/method/annotation/AbstractMessageConverterMethodArgumentResolver.java#L223-L225) e o [RestTemplate](https://github.com/spring-projects/spring-framework/blob/v6.2.15/spring-web/src/main/java/org/springframework/web/client/RestTemplate.java#L1060-L1069) podem registrar objetos fora dos interceptores da aplicação. Confira a [orientação da OWASP](https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html#data-to-exclude).

## 📈 Exemplos de Logs

### Startup

```
2026-01-17 10:30:00 [main] INFO  o.s.boot.SpringApplication - Starting application
2026-01-17 10:30:02 [main] INFO  b.c.i.l.i.c.StartupLogger - ========================================
2026-01-17 10:30:02 [main] INFO  b.c.i.l.i.c.StartupLogger - Application started successfully!
2026-01-17 10:30:02 [main] INFO  b.c.i.l.i.c.StartupLogger - Active profile(s): local
2026-01-17 10:30:02 [main] INFO  b.c.i.l.i.c.StartupLogger - Port: 8080
2026-01-17 10:30:02 [main] INFO  b.c.i.l.i.c.StartupLogger - ========================================
```

### Requisição Crítica (Pagamento)

```
2026-01-17 10:30:45 [http-nio-8080-exec-1] [a1b2c3d4] INFO  CreatePaymentUseCase - Iniciando operação crítica
2026-01-17 10:30:45 [http-nio-8080-exec-1] [a1b2c3d4] DEBUG MercadoPagoClient - Criando preferência de pagamento
2026-01-17 10:30:46 [http-nio-8080-exec-1] [a1b2c3d4] INFO  MercadoPagoClient - Preferência criada: pref-123
2026-01-17 10:30:46 [http-nio-8080-exec-1] [a1b2c3d4] INFO  CreatePaymentUseCase - Operação crítica concluída em 1234ms
```

### Erro global

Para uma falha inesperada, o handler registra identificador de correlação, caminho tratado e classe da exceção. A mensagem original do provedor permanece fora da resposta de erro interno.

## 🔎 Busca e Análise

### Buscar por RequestId

```bash
# Local (arquivo)
grep "a1b2c3d4" application.log

# Produção (JSON + jq)
cat application.log | jq 'select(.requestId == "a1b2c3d4")'

# ELK Stack / Kibana
requestId: "a1b2c3d4"

# CloudWatch / Datadog
{"requestId": "a1b2c3d4"}
```

### Buscar Erros

```bash
# Local
grep "ERROR" application.log

# Produção (JSON)
cat application.log | jq 'select(.level == "ERROR")'

# Por operação crítica
cat application.log | jq 'select(.message | contains("operação crítica"))'
```

## 🚀 Integração com Ferramentas

### ELK Stack (Elasticsearch, Logstash, Kibana)

Logs em JSON são compatíveis nativamente:

```yaml
# logstash.conf
input {
  stdin {
    codec => json
  }
}

output {
  elasticsearch {
    hosts => ["localhost:9200"]
    index => "livraria-tunoda-%{+YYYY.MM.dd}"
  }
}
```

### Datadog

```yaml
# datadog.yaml
logs_enabled: true
logs_config:
  container_collect_all: true
  processing_rules:
    - type: include_at_match
      name: livraria-tunoda
      pattern: "livraria-tunoda"
```

### CloudWatch Logs

```bash
# AWS CLI
aws logs tail /aws/ecs/livraria-tunoda --follow --format json
```

## 📚 Boas Práticas

### ✅ Fazer:

1. **Use níveis apropriados:**
   - `ERROR` → Erros que impedem operação
   - `WARN` → Situações anormais não críticas
   - `INFO` → Eventos importantes
   - `DEBUG` → Detalhes para debugging
   - `TRACE` → Informações extremamente detalhadas

2. **Contextualize logs:**
   ```java
   log.info("Pagamento processado - PaymentId: {}, Amount: {}", paymentId, amount);
   ```

3. **Use MDC para contexto:**
   ```java
   MDC.put("userId", userId);
   MDC.put("cartId", cartId);
   ```

4. **Log no nível correto do flow:**
   - Controller → INFO (entrada/saída)
   - UseCase → INFO (operações críticas)
   - Gateway → DEBUG (integrações)
   - Repository → DEBUG (queries)

### ❌ Evitar:

1. **Não logue dados sensíveis:**
   ```java
   // ❌ ERRADO
   log.info("Token: {}", jwtToken);
   
   // ✅ CORRETO
   log.info("Token gerado para user: {}", userId);
   ```

2. **Não use System.out / System.err:**
   ```java
   // ❌ ERRADO
   System.out.println("Debug: " + value);
   
   // ✅ CORRETO
   log.debug("Value: {}", value);
   ```

3. **Não faça logs excessivos em loops:**
   ```java
   // ❌ ERRADO
   for (Item item : items) {
       log.info("Processing item: {}", item.getId());
   }
   
   // ✅ CORRETO
   log.info("Processing {} items", items.size());
   ```

4. **Não concatene strings nos logs:**
   ```java
   // ❌ ERRADO
   log.info("User " + userId + " created order " + orderId);
   
   // ✅ CORRETO
   log.info("User {} created order {}", userId, orderId);
   ```

## 🧪 Testando Logs

### Teste integrado local

Em `backend`, execute `./mvnw -Dtest=SensitiveDataLoggingTest test` com o agente Mockito configurado, conforme a [evidência de T01](../../../docs/v2/11-CONTROLE-DE-PROGRESSO.md#t01-em-desenvolvimento). Os cenários usam MockMvc, H2 e provedores simulados. Verificam a saída do console com diagnóstico da aplicação e das integrações habilitado.

### Validar JSON em Produção

```bash
# Executar com profile prod
SPRING_PROFILES_ACTIVE=prod ./mvnw spring-boot:run

# Validar formato JSON
./mvnw spring-boot:run | jq '.'
```

## 📖 Referências

- [Logback Documentation](https://logback.qos.ch/documentation.html)
- [SLF4J Manual](https://www.slf4j.org/manual.html)
- [Logstash Logback Encoder](https://github.com/logfellow/logstash-logback-encoder)
- [MDC Best Practices](https://www.baeldung.com/mdc-in-log4j-2-logback)

