# Ensaio da discussão

Percorrer nesta ordem. Cada ponto usa um comando ou um commit que já está no repositório. O `demo/` da tag de entrega fica verde: os defeitos mostram-se no histórico, com `git show`.

## 1. Criar um projeto

```bash
./bin/pes new ensaio
```

O comando corre no host. Copia `templates/java-maven`, confirma que existe um `*Test.java` em `src/test` e faz o primeiro commit dentro de `ensaio/`. O `demo/` nasceu do mesmo comando. Apagar `ensaio/` no fim.

## 2. A mesma versão de JDK no contentor

```bash
docker build -t pes-harness docker/
MSYS_NO_PATHCONV=1 docker run --rm pes-harness java -version
MSYS_NO_PATHCONV=1 docker run --rm pes-harness mvn -version
```

A imagem parte de `maven:3.9.9-eclipse-temurin-21`. O que aparece aqui é o que a pipeline usa, porque a pipeline chama `./bin/pes check demo` e esse comando entra na mesma imagem.

## 3. Partir uma propriedade e dizer o que o outro verificador não vê

Nullness, no commit `563d477`:

```bash
git show 563d477 -- demo/src/main/java/app/Catalog.java
```

`titleLength` usa o resultado de `findTitle` sem testar `null`. O NullAway e o Nullness Checker falham. O Index Checker passa: um acesso com índice válido não é uma referência `null`.

Índice, no commit `e34f04d`:

```bash
git show e34f04d -- demo/src/main/java/app/Catalog.java
```

O ciclo fica `i <= titles.length`. Só o Index Checker falha. O NullAway passa: o índice saiu do intervalo, e a referência continua não nula.

O commit seguinte de cada um, `a3542dc` e `559f5d8`, repõe o código. Na tag de entrega os três verificadores passam.

## 4. A pipeline a correr o mesmo comando

O workflow é `.github/workflows/ci.yml`. O único passo de verificação é `./bin/pes check demo`.

A execução verde do `main`, depois do merge do contrato do agente, está em https://github.com/fc35977-hub/pes-project-harness/actions/runs/46972858201. A execução vermelha, com o teste à espera de comprimento 1, está em https://github.com/fc35977-hub/pes-project-harness/actions/runs/46948587202.

## 5. Branch, issue e tag

```bash
git branch -a
git tag
git log --oneline --decorate
```

Um incremento fechado: o branch `feature/agent`, o issue `docs/issues/11-agente.md`, e o commit `2712f71`, cuja mensagem cita esse ficheiro. A tag `v0.1` está em `8bcb811`, o commit em que `pes new` e `pes check` passaram pela primeira vez. A tag `v1.0` marca o commit da discussão. Nesse commit, `git describe --tags` mostra `v1.0`.

## 6. Uma limitação, dita como limite

Abrir `docs/limitacoes.md`. Uma frase chega: o `pes profile` mede 4000 voltas de `ProfileScenario`, 295 ms com concatenação e 2 ms com `StringBuilder`. Esse número não mede a harness inteira. O limite está escrito de propósito. O LiquidJava também fica de fora, porque a verificação de protocolos depende da extensão do editor e os perfis Maven verificam nullness e índices.
