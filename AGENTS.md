# Contrato do agente

O agente da demonstração é o Cursor. Este ficheiro é o contrato. A mesma regra está em `.cursor/rules/pes-agent.mdc`.

## Comandos permitidos

| Comando | Função |
| --- | --- |
| `pes new <nome>` | Cria um projeto Java 21 a partir do template |
| `pes check [dir]` | Build, testes e verificadores, dentro do contentor |
| `pes test [dir]` | Só os testes, dentro do contentor |
| `pes analyze [dir]` | Só os verificadores, dentro do contentor |

`pes debug` e `pes profile` servem os cenários descritos em `docs/uso.md`. Não substituem `pes check`.

## Onde corre cada coisa

O agente edita código no workspace. `pes check`, `pes test` e `pes analyze` correm na imagem `pes-harness`. O resumo tem uma linha por fase:

```text
build    ok
test     ok
nullaway fail  /work/src/main/java/app/Catalog.java
nullness fail  /work/src/main/java/app/Catalog.java
index    ok
```

A linha com `fail` indica o ficheiro da causa. A correção é nesse ficheiro.

## O que fica de fora

O agente mantém os verificadores ligados. Não acrescenta `@SuppressWarnings`, não retira um perfil do `pom.xml` e não altera `docker/Dockerfile` para o check passar. Também não muda o teste para esconder a falha.
