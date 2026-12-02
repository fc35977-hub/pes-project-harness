# Limitações

Estas são escolhas fechadas. A discussão explica-as como limites do que a harness faz, e não como trabalho em falta.

- O template é só Java 21 e Maven. Outra linguagem obrigava a reexplicar o NullAway e o Checker Framework.
- Não há interface gráfica. A interface é o comando `pes`.
- Não há deployment. Não existe um serviço onde instalar a aplicação. A pipeline corre `pes check` e o artefacto da entrega é o ZIP com o `.git` e a tag da discussão.
- A harness não embute um modelo. Diz ao agente quais comandos correr e devolve o resumo `ok` / `fail`.
- O LiquidJava fica de fora dos perfis Maven. A verificação de protocolos depende da extensão do editor. Os perfis do template verificam nullness e índices.
- `pes profile` mede `app.ProfileScenario`: 4000 voltas a juntar três títulos. Os 295 ms e os 2 ms são desse cenário, nesta máquina. Não medem a harness inteira.
- `pes debug` mostra um cenário que termina com exceção. O código 1 desse comando é o `expected 5 but was 6`, e não uma falha da imagem.
- O remoto da Faculdade não resolve a partir de casa. A pipeline que corre é a do GitHub. O ZIP é que reúne a história para a entrega.
