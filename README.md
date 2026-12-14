# IscoT — Sistema de Domótica Distribuído

Projeto desenvolvido no âmbito da unidade curricular de **Programação Concorrente e Distribuída (PCD)**, no Iscte, no ano letivo 2026/2027.

O IscoT simula uma casa inteligente através de um sistema distribuído em Java, no qual sensores, decisores e atuadores comunicam através de um servidor central (*message broker*). O objetivo é aplicar conceitos de concorrência, sincronização, coordenação de threads e comunicação em rede.

## Funcionalidades

- Simulação de sensores de luminosidade, temperatura, humidade do ar e humidade do solo.
- Decisores que interpretam as leituras e geram ordens automaticamente.
- Atuadores para iluminação, ar condicionado, ventilação e rega, com interfaces gráficas em Java Swing e histórico de ações.
- Registo de clientes com identificadores únicos e subscrição de tópicos por área da casa.
- Comunicação cliente-servidor através de sockets TCP e canais de objetos.
- Filas FIFO de eventos organizadas por área, tópico e categoria.
- Confirmação de receção através de mensagens `AckEvent` e de um `ModifiedCountdownLatch` implementado no projeto, com timeout de 5 segundos.

## Arquitetura

```mermaid
flowchart LR
    S[Sensor] -->|Leitura| B[Servidor IscoT]
    B -->|Evento de sensor| D[Decisor]
    D -->|Ordem| B
    B -->|Evento de ordem| A[Atuador]
    D -.->|ACK| B
    A -.->|ACK| B
```

Os sensores publicam leituras, os decisores recebem essas leituras e publicam ordens, e os atuadores executam as ordens recebidas. Os clientes não comunicam diretamente entre si.

O servidor utiliza uma thread `ClientHandler` por ligação, uma thread de envio por cliente registado e uma thread `TopicHandler` por fila criada. Cada fila é identificada pela combinação de área, tópico e categoria de evento. O evento à cabeça da fila permanece disponível até serem recebidos todos os ACKs esperados ou decorrerem 5 segundos. O ACK confirma a receção, não necessariamente a execução bem-sucedida da ação.

## Automações

| Sensor | Decisor | Atuador | Regra |
| --- | --- | --- | --- |
| `LightSensor` | `LightingDecider` | `Light` | Liga a luz abaixo de 500 lux. |
| `TemperatureSensor` | `TemperatureDecider` | `AC` | Aquecimento abaixo de 18 °C; arrefecimento acima de 25 °C; desligado nos restantes casos. |
| `HumiditySensor` | `HumidityDecider` | `Ventilator` | Liga a ventilação acima de 50% de humidade. |
| `GroundMoistureSensor` | `IrrigationDecider` | `Irrigation` | Liga a rega abaixo de 50% de humidade do solo. |

## Estrutura do projeto

```text
src/iscot/
├── client/
│   ├── sensor/       # Sensores
│   ├── decisor/      # Lógica de decisão
│   ├── atuador/      # Atuadores e histórico
│   └── gui/          # Componentes gráficos
├── enums/            # Áreas, tipos, tópicos e categorias
├── events/
│   ├── sensor/       # Eventos de leitura
│   └── order/        # Ordens de alto nível
└── server/
    ├── IscoTServer.java
    ├── ClientHandler.java
    ├── TopicHandler.java
    └── ModifiedCountdownLatch.java
```

## Tecnologias e requisitos

- Java (compilação verificada com JDK 21).
- Java Swing.
- TCP/IP, `Socket` e `ServerSocket`.
- `ObjectInputStream` e `ObjectOutputStream`.
- Threads, `synchronized`, `wait()` e `notifyAll()`.
- Ambiente gráfico para executar sensores e atuadores.

Não são necessárias bibliotecas externas.

## Como executar

### 1. Compilar

Na raiz do repositório, onde se encontra a pasta `src`, executar (macOS/Linux):

```bash
mkdir -p out
find src -name '*.java' -print0 | xargs -0 javac -encoding UTF-8 -d out
```

Também é possível importar a pasta `src` num IDE Java, como o IntelliJ IDEA ou o Eclipse.

### 2. Iniciar o servidor

```bash
java -cp out iscot.server.IscoTServer
```

O servidor utiliza o porto `12345`.

### 3. Iniciar os clientes

Cada cliente recebe quatro argumentos: `IP PORT Area Tipo`.

Para demonstrar a iluminação automática da sala, executar os seguintes comandos em terminais separados, pela ordem apresentada:

**Atuador:**

```bash
java -cp out iscot.client.atuador.Light localhost 12345 LivingRoom ACTUATOR
```

**Decisor:**

```bash
java -cp out iscot.client.decisor.LightingDecider localhost 12345 LivingRoom DECIDER
```

**Sensor:**

```bash
java -cp out iscot.client.sensor.LightSensor localhost 12345 LivingRoom SENSOR
```

Ao alterar a luminosidade na interface do sensor, o decisor envia uma ordem para ligar ou desligar a lâmpada, e o atuador apresenta a ação no histórico.

Áreas disponíveis (respeitando maiúsculas e minúsculas): `Kitchen`, `WC`, `LivingRoom`, `BedRoom` e `Garden`.

## Conceitos de PCD aplicados

O projeto explora o modelo cliente-servidor, o padrão produtor-consumidor, a exclusão mútua no acesso a recursos partilhados, a espera bloqueante, a serialização de objetos e a coordenação de consumidores através de um contador de confirmações com limite temporal.

## Autor

**Salman Ayoob** — Iscte, 2026/2027.

Projeto académico. Inclui componentes gráficos e classes de apoio disponibilizados no âmbito da unidade curricular.
