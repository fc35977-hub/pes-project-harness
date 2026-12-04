# 14 — ZIP

Estado: feito.

- Branch: `feature/release`
- Tag: `v1.0`, no commit que cita este ficheiro
- O ZIP inclui o `.git` da harness e deixa de fora `target/`, `demo/target/` e `demo/.git`
- A confirmação noutro diretório: `docker build` concluiu, a imagem tem OpenJDK 21.0.7 e Maven 3.9.9, e `pes check` ficou `ok` nas cinco fases. A tag `v1.0` marca o commit que acrescenta esta confirmação.
