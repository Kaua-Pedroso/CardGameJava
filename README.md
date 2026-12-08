# CardGameJava — Master Duel Edition (Yu-Gi-Oh!)

Aplicação Java desenvolvida com **JavaFX** e **H2 Database (JDBC)** para gerenciamento de baralhos, análise de consistência (*risco de brick*) e duelo interativo no formato *Speed Duel* (4000 LP) contra a CPU, aplicando Orientação a Objetos (herança, polimorfismo e enum).

## Funcionalidades
- **Painel Inspetor Lateral:** Visualização ampliada dos atributos, nível, código e Poder de Duelo ao passar o cursor sobre qualquer carta.
- **Catálogo & Diagnóstico do Deck:** Busca dinâmica por nome, cadastro de novas cartas (Monstro ou Mágica) persistidas no H2, cálculo de Poder Acumulado e alerta de *Risco de Brick* (monstros Nível 5+).
- **Arena Interativa (4000 LP):** Sistema de invocação normal, sacrifício/tributo para monstros Nível 5+, ativação de mágicas de equipamento/rápidas, animações de invocação/ataque e inteligência artificial da CPU.
- **Artes Customizáveis:** Suporte automático a imagens `.png` / `.jpg` em `src/main/resources/imagens/` nomeadas pelo código da carta (ex.: `LOB-001.png`).

## Tecnologias Utilizadas
- **Java 17** & **JavaFX 17**
- **Maven**
- **H2 Database (JDBC)**

## Como Executar (Windows e Linux)
1. Clone o repositório:
   ```bash
   git clone [https://github.com/Kaua-Pedroso/CardGameJava.git](https://github.com/Kaua-Pedroso/CardGameJava.git)