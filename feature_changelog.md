# Registo dos passos

O incremento atual é `feature/static-analysis`, criado a partir do `main` depois do merge do `feature/harness`. A tag `v0.1` marca o template a gerar projetos. A tag `v1.0` fica para o commit da discussão.

## 1. Contexto

Feito, antes deste incremento.

- Ficheiro: `docs/decisoes.md`
- Commit: `7f0db08` em `feature/decisions`
- O que ficou decidido: aplicação Java 21 de linha de comandos, agente Cursor, `pes check` falha em compilação, teste ou verificador, sem interface gráfica, sem outras linguagens e sem deployment para a cloud. A pipeline será GitLab CI.

## 2. Repositório de entrega

Feito.

- `.gitignore` deixa de fora `target/`, classes, logs e ficheiros de IDE.
- `.gitattributes` força fim de linha LF em `bin/pes`, para o script correr dentro do contentor Linux.
- `docs/decisoes.md` regista a regra: `main` só recebe o que passou em `pes check`, e cada incremento tem um branch `feature/<nome>`.
- O `.git` do `demo/` não entra no histórico da harness. O primeiro commit desse projeto fica no repositório interno criado por `pes new`.

## 3. Ambiente isolado

Feito.

- `docker/Dockerfile` parte de `maven:3.9.9-eclipse-temurin-21` e liga `PES_SANDBOX=1`.
- `.devcontainer/devcontainer.json` usa o mesmo Dockerfile.
- Imagem local: `pes-harness`.
- Dentro do contentor: OpenJDK 21.0.7 e Apache Maven 3.9.9.

## 4. `pes new`

Feito.

- Comando: `bin/pes`.
- `pes new <nome>` copia `templates/java-maven/`, substitui `__PROJECT_NAME__`, faz `git init` e o primeiro commit.
- O template tem `pom.xml` com JDK 21, `app.App`, `app.Catalog`, um teste JUnit e um README de uma página.
- `demo/` foi criado com `./bin/pes new demo`. Commit interno: `87bbdcd` com a mensagem `Create the project from the pes java-maven template.`

## 5. `pes check`

Feito. Correu dentro da imagem, no `demo/`.

```text
build    ok
test     ok
nullaway ok
nullness ok
index    ok
```

- `build` é `mvn -B -DskipTests clean package`.
- `test` é `mvn -B test`.
- Os três verificadores correm à parte, cada um com `clean compile`: NullAway, Nullness Checker e Index Checker.
- Se uma fase falha, as seguintes saem como `skip`. A linha `fail` inclui o ficheiro `.java` quando o Maven o indica.
- `pes test` e `pes analyze` existem e usam as mesmas fases.
- Fora do contentor, estes comandos voltam a entrar na imagem. `pes new` corre no host.

## 6. Integração contínua

Em curso, no branch `feature/ci`, e ainda não está neste branch.

- `.github/workflows/ci.yml` corre `./bin/pes check demo`.
- O commit `b392f22` deixa o teste do título em falta a falhar de propósito.
- O GitHub Actions ainda não executou a pipeline. O teste ainda não foi reposto.

## 7. Verificação estática com defeito e correção

Feito, no branch `feature/static-analysis`. O template permanece correto. Os pares estão no `demo/`, que é o projeto que a discussão percorre. Cada `pes analyze demo` correu dentro da imagem.

Par de nullness. O commit `563d477` remove o teste `title == null` e chama `title.length()`. O `findTitle` pode devolver `null`.

```text
nullaway fail  /work/src/main/java/app/Catalog.java
nullness fail  /work/src/main/java/app/Catalog.java
index    ok
```

O Index Checker não vê este erro. O commit `a3542dc` repõe o teste e devolve 0 quando a pesquisa não encontra o título.

Par de índices. O commit `e34f04d` muda o ciclo para `i <= titles.length`, por isso a última iteração usa uma posição que não existe.

```text
nullaway ok
nullness ok
index    fail  /work/src/main/java/app/Catalog.java
```

Os verificadores de nullness não veem este erro. O commit `559f5d8` repõe `i < titles.length`. A análise final passa:

```text
nullaway ok
nullness ok
index    ok
```

## 8. Teste obrigatório no `pes new`

Por fazer como regra da harness. O template já inclui um teste, e esse teste fixa o comprimento 0 quando o título não existe. Falta `pes new` recusar um template sem testes.

## 9. Debugging e profiling

Por fazer. Faltam `pes debug`, `pes profile` e o cenário medido no `demo/`.

## 10. Processo rastreável

Parcial. Há branches e commits com o porquê. Faltam um issue por incremento, a citação do issue no commit, e a tag `v1.0`.

## 11. Contrato do agente

Por fazer. Faltam `AGENTS.md`, a regra do Cursor e uma volta completa: defeito, `pes check` a falhar, correção, `pes check` a passar.

## 12. Documentação da discussão

Parcial. `docs/decisoes.md` existe. Faltam `docs/uso.md`, `docs/arquitetura.md` e `docs/limitacoes.md`.

## 13. Ensaio da discussão

Por fazer.

## 14. ZIP

Por fazer. O arquivo tem de incluir `.git`, a imagem tem de construir e `pes check` tem de passar na tag `v1.0`.
