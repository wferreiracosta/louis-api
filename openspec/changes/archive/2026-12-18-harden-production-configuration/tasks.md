## 1. Configuração e credenciais

- [x] 1.1 Isolar o simulador em application-lcl.properties e parametrizar região, nome do segredo e JWT_SECRET por ambiente. Testar a resolução em lcl, qa e prd sem herança local nos perfis remotos.
- [x] 1.2 Registrar a exceção para configs e ajustar SecretsManagerConfig. Cobrir em SecretsManagerConfigTest região diferente de us-east-1, ausência de campos locais, cadeia padrão em prd e simulador exclusivo de lcl.
- [x] 1.3 Validar entradas obrigatórias e erros de leitura do segredo. Testar cada ausência, JWT inválido e acesso negado com valores sentinela e confirmar saída com erro sem vazamento nos logs.

## 2. Operação em prd

- [x] 2.1 Desativar SQL e Springdoc em prd. Executar consulta e verificar logs e indisponibilidade de Swagger UI e OpenAPI.
- [x] 2.2 Desligar baseline automático e testar em esquema descartável não vazio sem histórico, verificando que nenhum baseline foi criado.
- [x] 2.3 Atualizar README com exemplo de execução da imagem, parâmetros, IAM Role, TLS verify-full e procedimento manual de baseline. Conferir que o exemplo usa referências externas sem segredos embutidos.

## 3. Homologação

Ambiente ainda não provisionado. O modelo compose.prd.yaml está preparado. Consulte [validação local](validation.md) antes de executar as verificações remotas.

- [ ] 3.1 Executar mvn test e construir a imagem. Ativar SPRING_PROFILES_ACTIVE=prd no deploy de homologação sem chaves estáticas e confirmar perfil, role efetiva, região, prontidão e ausência de tráfego para localhost.
- [ ] 3.2 Repetir a execução sem JWT_SECRET e com segredo AWS inexistente. Registrar versão da imagem, resultados positivos e negativos, códigos de saída e evidências sanitizadas na documentação de validação.