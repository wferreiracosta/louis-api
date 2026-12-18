# production-configuration Specification

## Purpose

Isolar o simulador local e impedir que a API aceite tráfego em produção sem configuração válida.

## Requirements

### Requirement: Isolamento por ambiente
A implantação de produção DEVE (MUST) ativar prd e acessar o segredo regional pela IAM Role do ambiente, sem recorrer ao simulador.

#### Scenario: Imagem em homologação
- **WHEN** a imagem inicia com prd e parâmetros válidos de homologação
- **THEN** a API fica pronta usando o segredo indicado na região informada pela identidade da role, sem conexões a localhost

#### Scenario: Desenvolvimento local
- **WHEN** apenas lcl está ativo com o simulador configurado
- **THEN** a API consulta o simulador com credenciais fictícias

### Requirement: Falha segura
A API DEVE (MUST) recusar inicialização em prd se faltar configuração obrigatória ou acesso ao segredo.

#### Scenario: Parâmetro inválido
- **WHEN** falta região ou nome do segredo, ou JWT_SECRET está ausente ou inválido
- **THEN** o processo termina com erro antes de aceitar tráfego e os logs omitem credenciais e valores secretos

#### Scenario: Segredo indisponível
- **WHEN** o segredo inexiste ou a role não pode lê-lo
- **THEN** o processo falha sem expor credenciais nem tentar o segredo local

### Requirement: Restrições operacionais
O perfil prd DEVE (MUST) desativar exibição SQL, Swagger UI, documentos OpenAPI e baseline automático.

#### Scenario: Operação normal
- **WHEN** um cliente consulta a documentação e executa uma operação com banco em prd
- **THEN** a API não publica a interface nem o documento e os logs não exibem instruções SQL

#### Scenario: Banco legado
- **WHEN** a aplicação encontra um esquema não vazio sem histórico de migrações em prd
- **THEN** a migração para sem registrar baseline automático