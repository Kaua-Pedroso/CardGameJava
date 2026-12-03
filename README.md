# CardGameJava — Analisador de Deck e Duelo (Yu-Gi-Oh!)

Aplicação Java desenvolvida para gerenciamento de baralhos, análise de consistência (*risco de brick*) e simulação de partidas no formato *Speed Duel* (4000 LP) contra a CPU, utilizando Orientação a Objetos (herança, polimorfismo e enum) e persistência JDBC com banco de dados relacional H2.

## Diagrama de Classes
![Diagrama UML](diagrama_yugioh.drawio.png)

## Tecnologias Utilizadas
- **Java 17**
- **Maven**
- **H2 Database (JDBC)** — banco relacional em memória inicializado automaticamente via `schema.sql` e `data.sql`.

## Como Executar
1. Clone o repositório:
   ```bash
   git clone [https://github.com/Kaua-Pedroso/CardGameJava.git](https://github.com/Kaua-Pedroso/CardGameJava.git)