# Decisões iniciais

Registo do contexto fechado no passo 1 do plano. As escolhas seguintes são as que a discussão tem de conseguir defender. Incrementos posteriores acrescentam uma entrada a este ficheiro quando a escolha for difícil.

## Contexto

A harness é uma ferramenta reutilizável de linha de comandos que configura projetos novos e automatiza as práticas de engenharia de software da cadeira. O projeto gerado serve para demonstrar que a harness funciona. O objeto da discussão é a harness.

## Projeto que a harness cria

`pes new` cria uma aplicação Java 21 de linha de comandos, com Maven e JUnit. É uma aplicação com `main`, e não uma biblioteca.

A stack é a do guião de verificação estática. NullAway e Checker Framework já têm perfis Maven nesse ecossistema, por isso o template nasce com JDK 21 e os mesmos verificadores. A interface da harness é um comando de shell (`pes`), para o tema de terminal ficar visível e para a integração contínua chamar o mesmo comando.

## Agente da demonstração

O agente da demonstração é o Cursor. O contrato está em `AGENTS.md` e em `.cursor/rules/pes-agent.mdc`. Lista os comandos permitidos (`pes new`, `pes check`, `pes test`, `pes analyze`), manda correr a verificação dentro do contentor e recusa supressões de avisos. A harness indica os comandos e devolve um resumo `ok` / `fail` com o ficheiro da falha. O modelo continua a ser o do Cursor.

## O que `pes check` considera falha

`pes check` é o único caminho de verdade. A pessoa, o agente e a integração contínua chamam este comando, dentro do contentor. A execução falha quando qualquer fase falha:

1. A resolução de dependências ou a compilação falha.
2. Um teste falha.
3. O NullAway, o Nullness Checker ou o Index Checker reporta um erro.

O resumo tem uma linha por fase, com `ok` ou `fail` e o ficheiro da falha. Cada verificador corre à parte, com `clean`, porque cada um observa uma propriedade diferente: referências que podem ser `null`, o mesmo contrato de nullness confirmado por outro verificador, e índices válidos de arrays.

## Ambiente e integração contínua

O ambiente isolado é uma imagem Docker com JDK 21 e Maven 3.9 ou superior, versões fixadas na imagem. A integração contínua constrói essa imagem e corre `pes check`.

O remoto da Faculdade continua a ser `git.alunos.di.fc.ul.pt`. A partir de casa esse nome não resolve. O remoto onde a pipeline corre é o GitHub `fc35977-hub/pes-project-harness`, com GitHub Actions. O artefacto de entrega é o ZIP com o `.git` e a tag do commit que a discussão percorre. Não há um serviço onde instalar a aplicação.

## Fora de propósito

- Interface gráfica.
- Várias linguagens no template. O template é Java e Maven.
- Deployment para a cloud.
- Embutir um modelo de linguagem na harness.
- Uma máquina virtual completa. A imagem Docker arranca mais depressa e é a mesma na integração contínua.

## Processo Git

`main` recebe apenas incrementos que passaram em `pes check`. Cada incremento vive num branch `feature/<nome>`. `target/`, caches e o `.git` do projeto gerado ficam fora do histórico da harness. A tag `v0.1` marca o template a gerar projetos. A tag `v1.0` fica para o commit da discussão.

## Ambiente isolado

A imagem é `maven:3.9.9-eclipse-temurin-21`, etiquetada localmente como `pes-harness`. O devcontainer usa o mesmo Dockerfile. `pes check`, `pes test` e `pes analyze` fora do contentor voltam a entrar nessa imagem. Sem Docker, esses comandos falham. `pes new` só copia o template e cria o primeiro commit, por isso corre no host. No Git Bash o script define `MSYS_NO_PATHCONV` para o Docker receber `/work` como caminho do contentor.

## O que o agente pode executar

O agente corre `pes new`, `pes check`, `pes test` e `pes analyze`. Esses três últimos correm dentro da imagem. `pes debug` e `pes profile` ficam reservados aos cenários de `docs/uso.md`. Perante uma linha `fail`, o agente corrige o ficheiro indicado e volta a correr `pes check`. A imagem, os perfis dos verificadores e os testes mantêm-se.

## Estado

Os passos 1 a 12 estão fechados: decisões, repositório, imagem, `pes new`, `pes check`, pipeline, verificadores, teste obrigatório, debug, profile, issues, contrato do agente e a documentação da discussão. Faltam o ensaio e o ZIP.
