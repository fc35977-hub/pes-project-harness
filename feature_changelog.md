# Registo dos passos

O incremento atual é `feature/debug-profile`. A tag `v0.1` marca o template a gerar projetos. A tag `v1.0` fica para o commit da discussão.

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

Parcial. Há branches e commits com o porquê. Faltam um issue por incremento, a citação do issue no commit, e a tag `v1.0`.

## 11. Contrato do agente

Por fazer. Faltam `AGENTS.md`, a regra do Cursor e uma volta completa: defeito, `pes check` a falhar, correção, `pes check` a passar.

## 12. Documentação da discussão

Parcial. `docs/decisoes.md` existe. Faltam `docs/uso.md`, `docs/arquitetura.md` e `docs/limitacoes.md`.

## 13. Ensaio da discussão

Por fazer.

## 14. ZIP

Por fazer. O arquivo tem de incluir `.git`, a imagem tem de construir e `pes check` tem de passar na tag `v1.0`.
