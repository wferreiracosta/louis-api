---
name: atualizar-branch
description: Atualiza uma branch Git com as mudanças de outra por merge. Use quando o usuário quiser atualizar uma branch a partir de outra ou sincronizar uma branch de trabalho com a base. Pergunta o destino e a origem e solicita confirmação final antes do push.
---

# Atualizar branch

## Escolher as branches

Converse em português. Ao iniciar, peça em conjunto os dados que faltarem e aguarde a resposta antes de alterar o repositório.

1. Qual branch você quer atualizar? (destino)
2. De qual branch devem vir as alterações? (origem)

Se o usuário já informou as duas, mostre a direção escolhida e prossiga. Por exemplo, “atualizar feat/16 com develop” significa incorporar develop em feat/16. Nunca deduza a direção apenas pela branch atual.

## Integrar localmente

- Confira as regras do projeto, git status, git worktree list, branches, upstreams e remotos. Valide nomes com git check-ref-format --branch e use referências exatas. Esclareça nomes ambíguos, inexistentes ou iguais. Use argumentos separados, sem executar texto fornecido pelo usuário como comando.
- Trabalhe na worktree do destino. Se necessário, use uma worktree separada sem trocar a branch da sessão atual. Preserve alterações locais e operações Git pendentes. Se impedirem a atualização, pare e explique. Não use stash automático, reset destrutivo ou rebase.
- Atualize as referências com git fetch. Para uma origem acompanhada remotamente, use o commit remoto atualizado. Se a origem local estiver aberta, limpa e apenas atrasada, faça antes git pull --ff-only na worktree dela. Se houver commits locais exclusivos na origem, pergunte se deve incluir esses commits ou usar só a referência remota. Respeite uma origem explicitamente local ou remota.
- Se o destino só existir no remoto, crie a branch local com rastreamento. Se estiver apenas atrasado, avance por fast-forward. Se tiver divergido do próprio remoto, interrompa e peça orientação.
- Registre os hashes. Confirme a branch ativa e integre o commit da origem no destino com git merge, permitindo fast-forward. Respeite a convenção de commits do projeto. Se houver conflitos, apresente os arquivos e peça orientação antes de decidir entre alterações incompatíveis. Não publique com conflitos ou merge pendente.
- Verifique a inclusão do commit de origem com git merge-base --is-ancestor, revise o diff, execute git diff --check entre os commits anterior e final e os testes exigidos pelo projeto. Informe falhas e interrompa a publicação se a validação falhar.

## Decidir sobre o push

Apresente o destino, a origem, o hash final, o resultado dos testes e os commits que seriam publicados, inclusive os preexistentes. Se o remoto for ambíguo, esclareça antes. Se já estiver sincronizado, informe que não há push pendente.

Quando houver algo a publicar, sempre pergunte ao final, mesmo que o pedido inicial mencione push. Substitua os campos pelos valores reais.

**Deseja fazer push de <destino> para <remoto>/<branch-remota> agora?**

Aguarde um sim explícito nesta etapa. Sem resposta ou com recusa, mantenha tudo local. Se o destino ou commit mudar, revise e peça nova confirmação. Publique somente o destino aprovado com refspec explícito, sem force, e configure upstream se necessário. Confira o hash remoto com git ls-remote e informe o resultado. Em caso de rejeição, pare e explique. Não crie PR nem publique outras branches.
