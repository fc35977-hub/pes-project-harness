# Utilização

A harness corre em Git Bash, com Docker. O comando está em `bin/pes`. Fora do contentor, `pes check`, `pes test`, `pes analyze`, `pes debug` e `pes profile` voltam a entrar na imagem `pes-harness`. Se a imagem ainda não existir, o script constrói-a a partir de `docker/Dockerfile`.

## Pré-requisitos

- Docker em execução.
- Git.
- No Windows, Git Bash. O script é Bash e define `MSYS_NO_PATHCONV` para o Docker receber `/work` como caminho do contentor.

Dentro da imagem ficam o OpenJDK 21.0.7 e o Maven 3.9.9, os da base `maven:3.9.9-eclipse-temurin-21`.

## Abrir o contentor

Construir a imagem e ver as versões:

```bash
docker build -t pes-harness docker/
MSYS_NO_PATHCONV=1 docker run --rm -v "$PWD:/work" -w /work pes-harness java -version
MSYS_NO_PATHCONV=1 docker run --rm -v "$PWD:/work" -w /work pes-harness mvn -version
```

O devcontainer usa o mesmo Dockerfile. Ao reabrir a pasta no contentor, o workspace fica em `/work` e `PES_SANDBOX` fica a `1`.

## pes new

```bash
./bin/pes new meu-projeto
```

O comando copia `templates/java-maven`, substitui o nome no `pom.xml` e no `README`, e faz o primeiro commit dentro da pasta nova. Corre no host: não precisa da imagem. Se `src/test` não tiver um `*Test.java`, apaga a pasta e termina com erro.

O `demo/` deste repositório foi criado por `./bin/pes new demo`.

## pes check

```bash
./bin/pes check demo
```

Dentro do contentor, por esta ordem: `mvn -B -DskipTests clean package`, `mvn -B test`, e depois, cada um com `clean`, NullAway, Nullness Checker e Index Checker. O resumo tem uma linha por fase. Quando o build ou o teste falha, as fases seguintes ficam `skip`.

```text
build    ok
test     ok
nullaway ok
nullness ok
index    ok
```

`./bin/pes test demo` corre só os testes. `./bin/pes analyze demo` corre só os três verificadores.

## Debug

O cenário está em `demo/src/main/java/app/DebugScenario.java`. `reportedLength("Intro")` devolve `title.length() + 1`. `Intro` tem 5 letras, por isso o `main` lança `IllegalStateException: expected 5 but was 6`.

```bash
./bin/pes debug demo
```

O comando compila dentro da imagem e fica à espera de um debugger em `localhost:5005`. Noutra janela:

```text
stop at app.DebugScenario:10
cont
locals
```

No breakpoint, a linha 10 é `return title.length() + 1`. As variáveis locais foram `query = "Intro"` e `title = "Intro"`. O `+ 1` explica a exceção: o comprimento medido passa de 5 para 6. A exceção é o cenário, e o comando termina com código 1 por causa dela.

## Profile

O cenário está em `demo/src/main/java/app/ProfileScenario.java`. Junta os três títulos 4000 vezes. O comprimento final é 124000 nas duas versões.

```bash
./bin/pes profile demo
```

| Versão | Commit | Resultado |
| --- | --- | --- |
| Concatenação com `+` | `d167139` | `mode=concat length=124000 ms=295` |
| `StringBuilder` | o commit seguinte | `mode=builder length=124000 ms=2` |

A diferença vem da cópia repetida da string crescente. O `StringBuilder` acrescenta os títulos sem copiar o resultado em cada volta. O comprimento não mudou.
