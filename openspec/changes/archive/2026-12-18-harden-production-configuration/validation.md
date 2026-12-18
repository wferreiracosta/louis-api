# Validação da configuração de produção

Imagem local louis-api:prd-check, ID sha256:1263cd5ffc5370d40352d63d28b27b8466669b895cf9262d743c99f17f4b1a7a.

| Verificação | Resultado |
| --- | --- |
| Maven test | 132 testes, 7 ignorados, nenhuma falha ou erro |
| ProductionProfileTest após incluir casos de JWT | 5 passaram, incluindo chave vazia, Base64 inválido e chave curta |
| Perfis e AWS simulada | Região alternativa, ausência de propriedades locais, provedor padrão e erro de acesso sanitizado verificados |
| H2 e MockMvc | Consulta sem SQL nos logs, rotas de documentação com 404 e esquema legado sem baseline |
| Compose config --quiet com parâmetros fictícios | Saída 0 com parâmetros completos e 1 sem JWT_SECRET |
| Imagem sem rede, omitindo região ou nome do segredo separadamente | Saída 1 em ambos, sem sentinela nos logs |
| Imagem sem rede, sem JWT e sem acesso à AWS | Saída 1 por falha na leitura do segredo. Este ensaio não isola a falta de JWT. |

## Registro futuro de homologação

Utilizar o procedimento do README com recursos isolados. Para cada ensaio registrar data, digest publicado, perfil, região, identidade da role observada, código de saída ou prontidão, verificação de tráfego e evidência sanitizada. Confirmar TLS com certificado válido e rejeição de CA ou nome incorreto. Repetir sem JWT mantendo o banco disponível e com JWT válido apontando para segredo inexistente. Não anexar valores de ambiente, credenciais ou configuração renderizada.
