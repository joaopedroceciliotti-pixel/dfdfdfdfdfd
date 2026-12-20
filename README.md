# Dread Hollow — mod de terror psicológico (Minecraft 1.20.1 · Forge 47.x)

O escuro agora é perigoso. Sua **sanidade** cai no breu, nas cavernas fundas, de noite e perto das criaturas.
Com a mente em frangalhos, o jogo começa a mentir pra você.

## O que tem
**Sanidade (0–100)** — olho + barra no canto superior esquerdo.
- Cai: escuridão (luz ≤ 3), cavernas fundas, noite ao relento, criaturas por perto.
- Sobe: luz, dormir, **Vela Ritual** acesa (raio de 6) e **Tônico da Lucidez** (+35).
- Efeitos: vinheta de sangue, neblina que fecha, batimentos cardíacos, tremor de câmera,
  Escuridão pulsante (≤ 25), lentidão e cegueira rápida (≤ 10).

**Alucinações** (só você ouve/vê; ≤ 65): passos que se aproximam por trás, chiado de creeper falso,
porta rangendo ao longe, batidas, sussurros e mensagens na barra de ação.

**O Observador** — fica parado ao longe, olhando fixo. Se você o encara por ~3,5 s ou chega perto,
ele some (−6 de sanidade) e, com a mente fraca, às vezes **algo pior toma o lugar dele**. Invulnerável.

**O Espreitador** — alto, pálido, sem rosto. **Só se mexe quando ninguém olha para ele** (como o Anjo Chorão).
Teleporta para as suas costas, causa 6 de dano, −12 de sanidade e o **susto de tela**.
Velas rituais acesas o repelem. Nasce raramente no escuro (Overworld) e some de dia se não tiver alvo.

**Itens/blocos**: Vela Ritual (acende com isqueiro/bola de fogo, apaga com a mão vazia), Tônico da Lucidez, ovos de invocação.

### Receitas
- **Vela Ritual (x2)**: Vela + Fragmento de Ametista + Farinha de Osso (sem forma).
- **Tônico da Lucidez**: Frasco de Vidro + 2 Bagas Brilhantes + Cenoura Dourada (sem forma).

### Comandos (OP nível 2)
`/dread sanity get|set <0-100>` · `/dread scare` · `/dread event` · `/dread stalker` · `/dread watcher`

### Configuração
- `config/dreadhollow-common.toml`: liga/desliga sanidade, multiplicador de perda (0.1–5.0), alucinações, sustos, spawn natural.
- `config/dreadhollow-client.toml`: HUD, neblina, tremor, batimentos e **`reduceFlashing`** (acessibilidade: sem clarão branco e tremor reduzido).

## Como compilar e rodar
Requisitos: **JDK 17** e internet (o Gradle baixa o Forge 47.3.0).
```
./gradlew build          # gera build/libs/dreadhollow-1.0.0.jar
./gradlew runClient      # abre o jogo de teste
./gradlew runServer
```
Para jogar de verdade: coloque o `.jar` em `.minecraft/mods` com **Forge 1.20.1 (47.x)**.
Teste rápido no criativo: `/dread sanity set 20` e depois `/dread event`, `/dread watcher`, `/dread stalker`.
(Criativo/espectador não perdem sanidade; use survival para o ciclo completo.)

## Estrutura
- `sanity/` regras de sanidade e alucinações · `entity/` Espreitador e Observador · `client/` HUD, fog, susto, renderers
- `network/` pacotes servidor→cliente · `block/` `item/` `registry/` `command/` `util/`
- `tools/gen_textures.py` regenera todas as texturas (Pillow). Os sons reaproveitam os do jogo via `sounds.json`
  (type `event`), então dá pra trocar por `.ogg` próprios depois.

## Aviso honesto
Este projeto foi escrito sem acesso ao Maven do Forge no ambiente de criação, então **não foi compilado nem testado no jogo**.
Passou apenas em verificação estática (pacotes, chaves, imports internos, JSON e texturas). Se o `./gradlew build`
apontar algum erro de assinatura da API, é ajuste pontual — me mande a saída.

## Compilar sem instalar nada (GitHub Actions)
1. Crie um repositório no GitHub e envie esta pasta (`git init && git add . && git commit -m mod && git push`).
2. Aba **Actions** → workflow **Build mod** → quando terminar, baixe o artefato **dreadhollow-jar**.
3. Se falhar, abra o log do passo `./gradlew build` e me mande o erro.
