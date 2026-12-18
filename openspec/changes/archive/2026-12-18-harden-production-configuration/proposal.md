## Why

A configuração comum aponta para o simulador AWS e para o segredo local. O perfil prd pode herdar esses valores e iniciar com diagnóstico SQL e baseline automático habilitados.

## What Changes

- Reservar o simulador para lcl e ativar prd explicitamente no deploy.
- **BREAKING** Exigir região, nome do segredo e JWT_SECRET em produção e interromper a inicialização sem revelar credenciais quando faltar configuração obrigatória.
- Usar a IAM Role do ambiente, desligar SQL, Swagger e baseline automático em prd.
- Documentar TLS, baseline manual e evidências de homologação.

## Capabilities

### New Capabilities

- `production-configuration` — isolamento de perfis e inicialização segura da imagem em produção.

### Modified Capabilities

## Impact

Afeta propriedades Spring, cliente do Secrets Manager, implantação da imagem, operação do PostgreSQL e testes de inicialização. A documentação interativa deixa de estar disponível em prd.