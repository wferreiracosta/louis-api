## Context

O workflow main executa Maven. O ambiente prd do GitHub não ativa o perfil Spring na imagem. O cliente AWS fixa US_EAST_1 e consulta campos locais que podem estar ausentes.

## Goals / Non-Goals

**Goals** — Usar a mesma imagem em homologação e produção, com identidade e segredos próprios de cada ambiente.

**Non-Goals** — Criar infraestrutura AWS, mudar o formato do JWT ou executar migrações em produção durante a homologação.

## Decisions

- Definir SPRING_PROFILES_ACTIVE=prd na execução do contêiner para evitar dependência do perfil filtrado pelo Maven. Como o workflow só compila, entregar exemplo executável e verificar a configuração no destino real.
- Mover URL, chaves fictícias e valores locais para application-lcl.properties. Vincular aws.region e aws.secrets-manager-name a AWS_REGION e AWS_SECRETS_MANAGER_NAME nos ambientes remotos. Injetar JWT_SECRET em execução, preservando a validação Base64 existente.
- Registrar a exceção para alterar SecretsManagerConfig. Propriedades sozinhas não mudam a região fixa. Usar a região configurada e restringir o ramo estático ao perfil local exclusivo. Em prd, dispensar os campos locais e usar DefaultCredentialsProvider sem chaves externas que precedam a role.
- Sobrescrever em prd as duas opções de exibição SQL, logs SQL, Swagger UI, documentos OpenAPI e baseline-on-migrate. Isso preserva a experiência local.

## Risks / Trade-offs

- Credenciais herdadas podem ocultar a role → verificar a identidade efetiva e remover fontes estáticas do deploy.
- Base legada sem histórico pode bloquear o início → conferir backup, esquema e versão antes de autorizar baseline manual. Não assumir versão 3.

## Migration Plan

Documentar a CA confiável e sslmode=verify-full com nome DNS correspondente ao certificado. Preparar parâmetros e permissões, validar a imagem em homologação com recursos isolados e registrar evidências sanitizadas antes da promoção. Em falha, suspender a promoção e manter a última revisão validada com configuração segura.