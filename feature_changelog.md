# Registo dos passos

O incremento atual é `feature/release`. A tag `v0.1` marca o template a gerar projetos. A tag `v1.0` marca o commit que a discussão percorre.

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

O workflow está em `.github/workflows/ci.yml` e corre `./bin/pes check demo`. A resolução do conflito no changelog manteve este texto e o teste partido. A execução vermelha ficou registada: [run 46948587202](https://github.com/fc35977-hub/pes-project-harness/actions/runs/46948587202), no merge do `feature/ci` para o `main`. O commit `bb59ba0`, neste branch, repõe `assertEquals(0, ...)`.

## 7. Verificação estática com defeito e correção

Feito no `feature/static-analysis`. A resolução do conflito no changelog apagou este registo; os commits continuam no histórico.

- `563d477` remove o teste de `null`. NullAway e Nullness Checker falham. O Index Checker passa.
- `a3542dc` repõe o teste.
- `e34f04d` usa `i <= titles.length`. Só o Index Checker falha.
- `559f5d8` repõe `i < titles.length`. Os três passam.

## 8. Teste obrigatório no `pes new`

Feito. Depois de copiar o template, `pes new` procura um `*Test.java` em `src/test`. Se não houver nenhum, apaga a pasta criada e termina com erro. O template real tem `CatalogTest`, por isso um projeto normal continua a ser criado. Sem esse ficheiro, o comando recusou `WithoutTests`.

## 9. Debugging e profiling

Feito, no branch `feature/debug-profile`. Os comandos estão em `docs/uso.md`.

- `pes debug demo` arranca `app.DebugScenario` com JDWP na porta 5005. O breakpoint na linha 10 mostrou `query = "Intro"` e `title = "Intro"`. O `return title.length() + 1` faz o `main` lançar `expected 5 but was 6`.
- `pes profile demo` mede 4000 voltas sobre os três títulos. Com concatenação `+`, 295 ms. Com `StringBuilder`, 2 ms. O comprimento ficou 124000 nos dois casos. A diferença é a cópia da string crescente.

## 10. Processo rastreável

Feito, no branch `feature/traceability`. Cada incremento tem um ficheiro em `docs/issues/`, e este commit cita-os. Não há GitHub CLI nesta máquina, por isso o registo fica no repositório, que é o que o plano prevê quando os issues não são abertos no servidor.

- `docs/issues/01-contexto.md` cita `7f0db08`.
- `docs/issues/02-repositorio.md` cita `86fba61`.
- `docs/issues/03-sandbox.md` cita `2241706`.
- `docs/issues/04-pes-new.md` e `docs/issues/05-pes-check.md` citam `8bcb811`.
- `docs/issues/06-ci.md` cita `fa42571`, `b392f22` e `bb59ba0`.
- `docs/issues/07-static-analysis.md` cita `563d477`, `a3542dc`, `e34f04d` e `559f5d8`.
- `docs/issues/08-required-test.md` cita `edafd90`.
- `docs/issues/09-debug-profile.md` cita `d167139` e `614d8e7`.

A tag `v1.0` não foi criada. Marca o commit que a discussão vai percorrer, e os passos 11 a 14 ainda não estão nesse commit.

A pipeline deixa de correr em todos os pushes. Corre nos pull requests e nos pushes para `main`, para um branch antigo não voltar a enviar um email de falha.

## 11. Contrato do agente

Feito, no branch `feature/agent`. O contrato está em `AGENTS.md` e em `.cursor/rules/pes-agent.mdc`. `docs/decisoes.md` ganhou a entrada sobre o que o agente pode executar. O registo do incremento é `docs/issues/11-agente.md`.

A volta completa ficou em dois commits de `demo/src/main/java/app/Catalog.java`:

- `494d84c` acrescenta `String missing = null` e chama `missing.length()` dentro de `printAll`.
- `pes check demo` leu a causa e falhou assim:

```text
build    ok
test     ok
nullaway fail  /work/src/main/java/app/Catalog.java
nullness fail  /work/src/main/java/app/Catalog.java
index    ok
```

- A correção tira essa desreferência, sem supressão e sem mexer na imagem. `pes check demo` passou:

```text
build    ok
test     ok
nullaway ok
nullness ok
index    ok
```

## 12. Documentação da discussão

Feito, no branch `feature/docs`. O registo é `docs/issues/12-documentacao.md`.

- `docs/uso.md` junta pré-requisitos, a abertura do contentor, `pes new` e `pes check` ao debug e ao profile que já estavam escritos.
- `docs/arquitetura.md` diz quem chama o `bin/pes`: a pessoa, o agente e a pipeline entram no mesmo contentor. `pes new` fica no host.
- `docs/decisoes.md` corrige o sítio da pipeline: o remoto da Faculdade mantém-se, e a execução a partir de casa é GitHub Actions.
- `docs/limitacoes.md` regista uma linguagem só, a ausência de deployment, o LiquidJava dependente do editor, e o profile limitado ao `ProfileScenario`.

## 13. Ensaio da discussão

Feito, no branch `feature/rehearsal`. O guião está em `docs/ensaio.md` e o registo é `docs/issues/13-ensaio.md`.

1. `./bin/pes new ensaio` cria um projeto no host.
2. `java -version` e `mvn -version` correm dentro da imagem `pes-harness`.
3. `563d477` faz falhar os verificadores de nullness e deixa o Index Checker em `ok`. `e34f04d` faz o contrário.
4. A pipeline verde do `main` é a [run 46972858201](https://github.com/fc35977-hub/pes-project-harness/actions/runs/46972858201). A vermelha, com o teste partido, é a [run 46948587202](https://github.com/fc35977-hub/pes-project-harness/actions/runs/46948587202).
5. O branch `feature/agent`, o issue `docs/issues/11-agente.md` e o commit `2712f71` fecham um incremento. A tag `v0.1` está em `8bcb811`.
6. A limitação a dizer em voz alta: o profile mede o `ProfileScenario`, não a harness inteira.

## 14. ZIP

Feito, no branch `feature/release`. O registo é `docs/issues/14-zip.md`. A tag `v1.0` aponta para o commit que fecha este passo.

O arquivo fica ao lado do clone, em `pes-project-harness-v1.0.zip`. Inclui `.git` (história, branches, tags e configuração). Ficam de fora `target/`, `demo/target/` e o `.git` interno do `demo/`, que pertence ao projeto gerado e não à harness.

A confirmação fez-se noutro diretório, depois de descompactar o ZIP. `docker build -t pes-harness docker/` concluiu. Dentro da imagem: OpenJDK 21.0.7 e Apache Maven 3.9.9. `./bin/pes check demo` passou:

```text
build    ok
test     ok
nullaway ok
nullness ok
index    ok
```
