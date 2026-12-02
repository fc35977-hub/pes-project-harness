# Utilização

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

No breakpoint, a linha 10 é `return title.length() + 1`. As variáveis locais foram `query = "Intro"` e `title = "Intro"`. O `+ 1` explica a exceção: o comprimento medido passa de 5 para 6.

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
