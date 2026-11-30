# PROJECT-PES — plano para a harness

Prazo de entrega: sexta-feira, 4 de dezembro de 2026, 23h55. A nota é individual e sai da discussão: cada um tem de explicar o funcionamento, as decisões e os compromissos. O ZIP tem de trazer o repositório Git completo (histórico, branches, etiquetas e configuração).

A harness é a camada reutilizável. O projeto de demonstração é só a prova de que a harness funciona. Na discussão, o objeto é a harness.

## O que o enunciado exige

| Requisito | Peça concreta |
| --- | --- |
| Configurar novos projetos | Um comando que cria um projeto já com Git, build, testes, análise e CI |
| Ambiente reproduzível e isolado | Contentor (ou devcontainer) com JDK, Maven e as ferramentas fixadas |
| Código-fonte e processo rastreável | Git, branches, tags, e um registo de decisões |
| Build, dependências, testes e qualidade | Um único comando que corre a mesma sequência em local e na CI |
| Integração contínua e, se fizer sentido, entrega | Workflow que executa esse comando; entrega só se houver um artefacto real |
| Análise estática, regras e diagnóstico | Perfis separados, com o diagnóstico a apontar para a causa |
| Documentação | Utilização, arquitetura, limitações e decisões técnicas |

O módulo de LLMs no Moodle está marcado como indisponível. O apoio ao agente continua a ser requisito do projeto: desenhem-no a partir do enunciado (Cursor, Claude, Codex ou OpenCode) e documentem o que a harness oferece ao agente.

## Temas da cadeira e onde entram

| Tema | Onde vive na harness | O que têm de saber explicar |
| --- | --- | --- |
| Terminal, shell e linha de comandos | CLI `pes` e scripts que a CI também chama | Porque é que a interface é um comando, e o que cada subcomando faz |
| Máquinas virtuais e contentores | Imagem Docker / devcontainer | O que está isolado, o que está fixado na imagem, e como se reproduz noutra máquina |
| Controlo de versões | Git desde o primeiro commit; branches e tags com significado | História do repositório, o que cada branch representa, porque é que o ZIP inclui `.git` |
| Integração e entrega contínuas | Workflow que corre o mesmo comando que o developer | O que falha o build, o que é só informativo, e se há ou não deployment |
| Testes | Testes no template e execução obrigatória no `pes check` | O que os testes provam e o que deixam passar |
| Gestão do ciclo de vida | Issues ou um quadro leve ligado aos commits | Como uma alteração vai de pedido a commit, verificação e tag |
| Verificação estática | Análise no mesmo sítio que o build, com perfis separados | Que propriedade cada ferramenta verifica, e qual é que não verifica |
| Debugging | Um alvo documentado (`pes debug` ou o comando equivalente no contentor) | Como se chega ao sítio da falha sem alterar o código de produção |
| Profiling | Um alvo documentado sobre o projeto de demonstração | O que mediram, o que o número significa, e o que não mediram |
| Agente de desenvolvimento | Contrato escrito: comandos permitidos, sandbox, formato do resultado | O que o agente pode correr, e o que a harness recusa a automatizar |

## Arquitetura recomendada

Uma harness pequena, em linha de comandos, que gera um projeto Java 21 + Maven. É a stack do guião de verificação estática, por isso NullAway e Checker Framework encaixam sem inventar outro ecossistema. A interface em shell mostra o tema da linha de comandos. O contentor é o ambiente isolado.

```text
pes/
  bin/pes                  # CLI: new, check, test, analyze, debug, profile
  templates/java-maven/    # projeto que o comando new copia
  docker/Dockerfile        # JDK 21, Maven, ferramentas fixadas
  .devcontainer/           # abre o mesmo ambiente no editor
  .github/workflows/ci.yml # corre pes check dentro da imagem
  docs/
    uso.md
    arquitetura.md
    decisoes.md
    limitacoes.md
  demo/                    # projeto gerado, já com um defeito corrigido no histórico
  AGENTS.md                # contrato para Cursor / Claude / Codex / OpenCode
```

Comandos que chegam para a discussão:

| Comando | Efeito |
| --- | --- |
| `pes new <nome>` | Cria a pasta, copia o template, faz o primeiro commit |
| `pes check` | Dentro do contentor: build, testes, análise estática |
| `pes test` | Só os testes |
| `pes analyze` | Só a análise estática, um verificador de cada vez |
| `pes debug` | Arranque documentado do debugger no contentor |
| `pes profile` | Arranque documentado do profiler sobre um cenário fixo |

`pes check` é o único caminho de verdade. A CI chama esse comando. O agente também. Assim local, contentor e integração contínua não divergem.

### Compromissos a assumir por escrito

- Java e Maven, porque a verificação estática da cadeira já está nesse ecossistema. Outra linguagem obrigava a reexplicar NullAway e o Checker Framework.
- Docker, e não uma VM completa: arranque mais curto e a mesma imagem na CI. A VM ficaria justificada se precisassem de um sistema operativo diferente do anfitrião.
- GitHub Actions como CI. Entrega contínua fica de fora se não existir um serviço para instalar; nesse caso a tag Git é o artefacto, e a limitação fica escrita.
- A harness não substitui o agente. Diz-lhe quais comandos correr e devolve um resultado que ele consegue ler. Não embute um modelo.

## Passos

### 1. Fechar o contexto numa página

Antes de código, escrever em `docs/decisoes.md`:

- Que tipo de projeto a harness cria (serviço Java de linha de comandos, ou uma biblioteca).
- Qual agente vão apoiar na demonstração (chega um: Cursor).
- O que `pes check` considera falha.
- O que fica de fora de propósito (interface gráfica, deployment para a cloud, vários linguagens).

Sem esta página, a discussão transforma-se numa lista de ferramentas.

### 2. Criar o repositório como vão entregá-lo

```sh
git init
git checkout -b main
```

Ignorar `target/`, imagens e caches. O `.git` tem de ir no ZIP. Combinar já:

- `main` só recebe o que passou em `pes check`.
- Uma branch por incremento (`sandbox`, `template`, `ci`, `static-analysis`, `agent`).
- Tags `v0.1` (template a gerar projetos) e `v1.0` (harness que a discussão vai percorrer).

Mensagens de commit a explicar o porquê. O histórico é material de avaliação: um ZIP com um único commit não mostra processo.

### 3. Fixar o ambiente isolado

Um `Dockerfile` com JDK 21 e Maven 3.9 ou superior, versões escritas na imagem. O devcontainer usa essa imagem. Comandos úteis para a discussão:

```sh
docker build -t pes-harness docker/
docker run --rm -v "$PWD:/work" -w /work pes-harness mvn -version
```

Mostrem que `java -version` e `mvn -version` dentro do contentor são os mesmos em qualquer máquina. Fora do contentor, a harness recusa correr o build, ou avisa que o resultado não é o da sandbox.

### 4. Fazer o comando que cria projetos

`pes new nome` deve deixar um projeto que já compila dentro do contentor:

- `pom.xml` com JDK 21.
- Uma classe e um teste que falha se alguém parte o build.
- `README` de uma página gerado a partir do template.
- Git inicializado e primeiro commit feito pela harness.

Gerem `demo/` com esse comando e deixem esse facto no histórico. Recriar o demo à mão esconde o requisito de configuração.

### 5. Unificar build, dependências, testes e qualidade

`pes check` corre, por esta ordem, dentro do contentor:

1. Resolução de dependências e compilação (`mvn -B clean verify` ou o equivalente).
2. Testes, já incluídos no `verify`.
3. Análise estática, em perfis separados.

O relatório final é curto e estável, para um agente o conseguir ler: uma linha por fase, com `ok` ou `fail` e o ficheiro da falha. Exemplo:

```text
build    ok
test     ok
nullness fail  src/main/java/.../Playlist.java  title.length()
index    ok
```

### 6. Ligar a integração contínua ao mesmo comando

O workflow constrói a imagem e corre `pes check`. Nada de uma sequência Maven diferente da usada no portátil. Um push para uma branch de trabalho mostra a CI a falhar; o merge em `main` mostra a CI a passar. Guardem esses dois resultados (link ou captura no `docs/`) para a discussão.

Entrega contínua: publiquem o jar como artefacto da CI, ou uma tag `v1.0`. Se não houver ambiente de deployment, escrevam isso em `docs/limitacoes.md` em vez de simular um deploy.

### 7. Verificação estática com propriedades separadas

Reutilizem o que o guião 7 separou. Cada ferramenta verifica uma coisa:

- NullAway, via perfil Maven: uma referência anotada como ausente não é desreferenciada.
- Checker Framework, nullness: o mesmo contrato, confirmado por outro verificador.
- Checker Framework, index: um acesso a array usa um índice no intervalo (`@IndexFor` ou o equivalente no template).

No projeto de demonstração, deixem no histórico um commit em que cada verificador falha e o commit seguinte em que passa. Na discussão, percorram um desses pares e digam a propriedade e o que essa ferramenta não vê. LiquidJava pode entrar como verificação extra de protocolo (ordem de chamadas), corrida pela extensão ou por um passo opcional: os perfis Maven acima não verificam typestate.

Correr um perfil de cada vez, sempre com `clean`, como no guião:

```sh
mvn -Pnullaway clean compile
mvn -Pchecker-nullness clean compile
mvn -Pchecker-index clean compile
```

### 8. Testes que a harness obriga a existir

O template inclui JUnit. `pes new` falha se o projeto gerado não tiver pelo menos um teste. Acrescentem um teste que fixa o comportamento que a análise estática não cobre (por exemplo, o valor devolvido quando uma pesquisa não encontra título). Na discussão: o teste observa comportamento; o verificador observa uma propriedade do código.

### 9. Debugging e profiling como alvos da harness

Não chega mencionar as ferramentas. Cada uma precisa de um comando e de um cenário no demo.

- Debugging: um teste ou um `main` que falha de forma determinística, e o comando para o arrancar com o debugger na porta do contentor. Expliquem um breakpoint e o que inspecionaram.
- Profiling: uma operação pequena e repetível (percorrer a lista de títulos muitas vezes, ou um método com um ciclo óbvio). Guardem uma medida antes e depois de uma alteração, e digam o que atribuem à alteração.

Os dois ficam documentados em `docs/uso.md` com o comando exato.

### 10. Processo rastreável

Para além do Git:

- Um issue (GitHub, ou um ficheiro `docs/issues/` se o remoto ainda não existir) por incremento.
- O commit que fecha o incremento cita o issue.
- `docs/decisoes.md` com uma entrada por escolha difícil: sandbox, stack, o que a CI bloqueia, o que o agente pode executar.

Uma tag `v1.0` no commit que vai ser defendido. A discussão parte dessa tag.

### 11. Contrato do agente

`AGENTS.md` na raiz, mais uma regra do editor (`.cursor/rules` se o agente da demo for o Cursor). O texto diz:

- Os comandos permitidos são os da tabela (`pes new`, `pes check`, `pes test`, `pes analyze`).
- O agente edita código no workspace; a verificação corre no contentor.
- O agente lê o resumo `ok` / `fail` e corrige a causa indicada.
- O agente não desliga verificadores, não acrescenta supressões e não altera a imagem para fazer o check passar.

Demonstrem uma volta completa: defeito introduzido, agente (ou vocês a seguir o contrato) a correr `pes check`, falha legível, correção, check a passar, commit. É esta volta que liga o tema do agente ao resto da cadeira.

### 12. Documentação que a discussão vai usar

Quatro ficheiros, curtos:

- `docs/uso.md` — pré-requisitos, `pes new`, `pes check`, debug, profile, como abrir o contentor.
- `docs/arquitetura.md` — o diagrama de cima e quem chama quem (pessoa, agente, CI, contentor).
- `docs/decisoes.md` — cada escolha, a alternativa que consideraram, e a razão da escolha.
- `docs/limitacoes.md` — uma linguagem só, sem deployment se for o caso, LiquidJava dependente do editor, o profiler mede um cenário e não a harness inteira.

### 13. Ensaio da discussão

Cada elemento percorre, sem ler o outro:

1. Criar um projeto com `pes new`.
2. Mostrar a mesma versão de JDK dentro do contentor.
3. Partir uma propriedade (null ou índice), mostrar o verificador certo a falhar, e dizer qual verificador não apanharia esse erro.
4. Mostrar a CI a executar `pes check`.
5. Abrir o histórico: branch, issue e tag correspondentes.
6. Explicar uma limitação sem a tratar como falha por fazer.

### 14. Empacotar o ZIP

Na raiz do clone, com o `.git` incluído:

```sh
git status
git tag
git branch -a
git log --oneline --decorate
```

O arquivo é o diretório do repositório, incluindo `.git`, `Dockerfile`, workflows e `docs/`. Excluir `target/` e caches. Confirmar noutro sítio: descompactar, `docker build`, `pes check` na tag `v1.0`.

## Ordem sugerida até 4 de dezembro

| Dia | Resultado visível no Git |
| --- | --- |
| 1 | Contexto, decisões iniciais, repositório, `.gitignore` |
| 2 | Imagem e devcontainer; `java` e `mvn` fixos |
| 3 | `pes new` a gerar um projeto que compila |
| 4 | `pes check` com testes |
| 5 | Três perfis de análise estática e um defeito corrigido no histórico |
| 6 | CI a correr `pes check`; tag intermédia |
| 7 | Debug, profile, `AGENTS.md` e a volta completa do agente |
| 8 | Documentação, ensaio da discussão, tag `v1.0`, ZIP testado noutra pasta |

Se o tempo apertar, cortar o deployment e o segundo verificador de nullness. Manter sandbox, `pes new`, `pes check`, um verificador de null e um de índices, CI, Git com história real, e o contrato do agente. São estes que cobrem o enunciado e os temas da imagem.
