# Deploy contínuo — Livraria Tunoda

Este diretório guarda os modelos de `compose.yml` e `.env` usados na VPS.
Os arquivos reais ficam em `/srv/apps/<app>/` na VPS, com dono `root:root`
e `.env` em modo `0600`. **Nunca** versione segredos reais.

## Arquitetura

| App | Conteúdo | Imagem GHCR | Domínio |
|---|---|---|---|
| `livraria-api` | Spring Boot + PostgreSQL 17 | `ghcr.io/juliocesarcoutinhodev/livraria-tunoda-api` | `api.iraquitantunoda.com.br` |
| `livraria-web` | Next.js 16 standalone | `ghcr.io/juliocesarcoutinhodev/livraria-tunoda-web` | `www.iraquitantunoda.com.br` |

O workflow `.github/workflows/deploy.yml` roda em `push` para `main`:

1. `test-api`: executa `./mvnw -B verify` no backend.
2. `test-web`: instala com `npm ci` e roda `npm run type-check`.
3. `publish-api` / `publish-web`: builda e envia a imagem ao GHCR com tag
   imutável `sha-<commit>` e expõe o **digest real** do push.
4. `deploy`: com `environment: production`, executa via SSH restrito, em
   sequência, `deploy livraria-api sha256:<digest>` e `deploy livraria-web
   sha256:<digest>`. O runner não faz SCP/SFTP, não abre shell e não acessa o
   Docker da VPS diretamente.

Rollback manual: repetir o mesmo protocolo com o digest de uma versão anterior
mantida no GHCR. O `deploy.sh` também restaura a versão anterior se o
`compose up --wait` falhar. Migrações Flyway rodam na inicialização da API e
não são revertidas pelo rollback de imagem — use migrações compatíveis para
trás e faça backup antes de mudanças de schema.

## 1. Configuração no GitHub

Antes de tudo: o repositório precisa ser **privado**, os pacotes no GHCR
**privados**, e as credenciais que já vazaram em `backend/.env` precisam ser
rotacionadas/revogadas (o arquivo está versionado no histórico do Git).

Crie o environment `production` em Settings → Environments. Se quiser deploy
totalmente automático no push da `main`, não adicione revisores obrigatórios;
se quiser aprovação manual, adicione revisores (o job `deploy` ficará pausado
até a aprovação).

### Secrets (Settings → Secrets and variables → Actions → Secrets)

| Nome | Valor |
|---|---|
| `DEPLOY_SSH_KEY` | chave privada Ed25519 de deploy (conteúdo completo do arquivo) |
| `DEPLOY_KNOWN_HOSTS` | linha de host key fixada: `79.182.4.105 ssh-ed25519 AAAA...` |

Nunca use `ssh-keyscan` no workflow. A host key atual da VPS tem fingerprint
`SHA256:0ipivSrnNGvdqvCp3NljzAPj374/rdo52yiJbBCbO2I`; confira com
`ssh-keygen -lf` antes de salvar o secret.

### Variables (Settings → Secrets and variables → Actions → Variables)

| Nome | Valor |
|---|---|
| `DEPLOY_HOST` | `79.182.4.105` |
| `DEPLOY_USER` | `deploy` |
| `DEPLOY_APP_API` | `livraria-api` |
| `DEPLOY_APP_WEB` | `livraria-web` |
| `NEXT_PUBLIC_API_URL` | `https://api.iraquitantunoda.com.br/api` |
| `NEXT_PUBLIC_SITE_URL` | `https://www.iraquitantunoda.com.br` |
| `NEXT_PUBLIC_MERCADO_PAGO_PUBLIC_KEY` | chave pública do Mercado Pago |

As variáveis `NEXT_PUBLIC_*` são embutidas no bundle durante o build da imagem
web; mudar qualquer uma exige novo build/deploy. O `GITHUB_TOKEN` é usado
apenas no login temporário do GHCR para push.

## 2. Preparação na VPS (executar com `sudo` pelo `ops`)

1. Faça backup completo do disco no painel EletricHost antes de mudanças
   relevantes.
2. Gere o par de chaves de deploy **fora do repositório**:

   ```bash
   ssh-keygen -t ed25519 -a 100 -N "" -C "github-actions-livraria-tunoda" \
     -f ~/.ssh/livraria_deploy_ed25519
   ssh-keygen -lf ~/.ssh/livraria_deploy_ed25519.pub
   ```

   Copie a chave pública para a VPS e instale:

   ```bash
   sudo /opt/platform/scripts/add-deploy-key.sh /caminho/livraria_deploy_ed25519.pub
   ```

   A chave privada vai somente no secret `DEPLOY_SSH_KEY`.

3. Crie um token GitHub com permissão mínima `read:packages` e configure o
   pull do GHCR na VPS:

   ```bash
   # /opt/platform/secrets/ghcr-read-token (0600 root:root) -> conteúdo: token
   # /opt/platform/deploy/ghcr.conf (0600 root:root):
   # GHCR_USERNAME=juliocesarcoutinhodev
   sudo /opt/platform/scripts/ghcr-login.sh
   ```

   Confirme `/root/.docker/config.json` com modo `0600 root:root`.

4. Crie os diretórios das aplicações a partir dos modelos deste diretório:

   ```bash
   sudo install -d -m 0755 -o root -g root /srv/apps/livraria-api
   sudo install -d -m 0755 -o root -g root /srv/apps/livraria-web
   ```

   - Copie `deploy/api/compose.yml` para `/srv/apps/livraria-api/compose.yml`
     e `deploy/api/.env.example` para `/srv/apps/livraria-api/.env` (`0600
     root:root`), preenchendo os segredos reais.
   - Crie `/srv/apps/livraria-api/releases/` e
     `/srv/apps/livraria-api/data/postgres` (dono `70:70`, modo `0700`).
   - Copie `deploy/web/compose.yml` para `/srv/apps/livraria-web/compose.yml`
     e `deploy/web/.env.example` para `/srv/apps/livraria-web/.env` (`0600
     root:root`); crie `/srv/apps/livraria-web/releases/`.
   - Valide a sintaxe (sem subir):

     ```bash
     sudo docker compose --project-directory /srv/apps/livraria-api \
       --env-file /srv/apps/livraria-api/.env \
       -f /srv/apps/livraria-api/compose.yml config -q
     sudo docker compose --project-directory /srv/apps/livraria-web \
       --env-file /srv/apps/livraria-web/.env \
       -f /srv/apps/livraria-web/compose.yml config -q
     ```

   As versões iniciais de `APP_IMAGE` podem ser o placeholder com 64 zeros;
   o primeiro deploy via `deploy.sh` grava o digest real.

5. Registre as aplicações na allowlist:

   ```bash
   # /opt/platform/deploy/apps.d/livraria-api.conf (0600 root:root)
   IMAGE_REPO=ghcr.io/juliocesarcoutinhodev/livraria-tunoda-api

   # /opt/platform/deploy/apps.d/livraria-web.conf (0600 root:root)
   IMAGE_REPO=ghcr.io/juliocesarcoutinhodev/livraria-tunoda-web
   ```

## 3. DNS

- `api.iraquitantunoda.com.br` → A `79.182.4.105` (sem AAAA; sem proxy na
  primeira emissão).
- `www.iraquitantunoda.com.br` → A `79.182.4.105` no cutover final (valide
  antes em `hml.iraquitantunoda.com.br`, ajustando `APP_DOMAIN` no `.env` da
  web e depois trocando para `www`).
- Apex `iraquitantunoda.com.br` deve continuar redirecionando para `www`.
- O CAA atual já permite `letsencrypt.org`; o Traefik emite/renova os
  certificados via HTTP-01 automaticamente.

## 4. Primeiro deploy e validação

1. Faça o push/merge em `main` (ou rode o workflow manualmente em `main`).
2. Valide na VPS:
   - `sudo docker ps` e healthchecks `healthy`;
   - `sudo docker logs --tail=100 traefik` (emissão do certificado);
   - `curl -fsS https://api.iraquitantunoda.com.br/api/v1/actuator/health`;
   - `curl -fsS https://www.iraquitantunoda.com.br/health`;
   - `sudo cat /srv/apps/livraria-api/releases/last-deploy.txt` (e da web);
   - portas públicas apenas 22/80/443 e banco sem portas publicadas.
3. Ajuste o webhook do Mercado Pago para
   `https://api.iraquitantunoda.com.br/api/webhooks/mercadopago` e confira as
   URLs de retorno do checkout no `.env` da API.
4. Mantenha a Vercel/DNS antigo como fallback até a validação completa do
   cutover.

## Observações

- `next lint` ainda possui erros pré-existentes no frontend; por isso o
  workflow bloqueia apenas em `type-check` e no build Docker.
- O frontend usa `npm ci` com `frontend/package-lock.json` (Node 24); os
  arquivos de pnpm podem ser removidos quando não forem mais usados.
- O endpoint `/health` da web fica fora de `/api` para não colidir com futuras
  rotas de API no mesmo domínio.
