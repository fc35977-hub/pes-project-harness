# pes-project-harness

Harness de linha de comandos que cria um projeto Java 21 e verifica build, testes e análise estática dentro de uma imagem Docker.

```bash
docker build -t pes-harness docker/
./bin/pes new meu-projeto
./bin/pes check meu-projeto
```

O registo do que cada passo implementou está em `feature_changelog.md`. Para a discussão: `docs/uso.md`, `docs/arquitetura.md`, `docs/decisoes.md` e `docs/limitacoes.md`.
