# Arquitetura

A harness é o comando `bin/pes`. O `demo/` é um projeto gerado por esse comando, e serve para mostrar que a harness funciona. A discussão percorre a harness.

```text
pessoa ──► bin/pes ──► imagem pes-harness ──► Maven
agente  ──► bin/pes ──► imagem pes-harness ──► Maven
CI      ──► bin/pes ──► imagem pes-harness ──► Maven
```

Os três chamam o mesmo comando. `pes check` é o caminho que decide se o projeto passa.

## Quem faz o quê

| Quem | O que faz |
| --- | --- |
| Pessoa | Corre `pes new`, `pes check`, `pes debug` e `pes profile` no Git Bash |
| Agente | Edita ficheiros no workspace e corre `pes new`, `pes check`, `pes test` e `pes analyze`. O contrato está em `AGENTS.md` |
| GitHub Actions | O workflow `.github/workflows/ci.yml` corre `./bin/pes check demo` nos pull requests e nos pushes para `main` |
| Contentor | Imagem `pes-harness`, a partir de `maven:3.9.9-eclipse-temurin-21`. O projeto fica em `/work` e a harness em `/harness` |

## O que corre onde

`pes new` corre no host. Copia `templates/java-maven`, confirma que existe um teste e faz o primeiro commit do projeto gerado.

`pes check` entra no contentor. Aí corre, por esta ordem, o build, os testes, o NullAway, o Nullness Checker e o Index Checker. Cada verificador usa o seu perfil Maven e um `clean`, porque cada um observa uma propriedade diferente. O resumo é uma linha por fase, com `ok` ou `fail` e o ficheiro da falha.

O devcontainer em `.devcontainer/devcontainer.json` constrói o mesmo Dockerfile. O workspace dentro dele é `/work`.
