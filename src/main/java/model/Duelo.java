package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Duelo {
    private Integer lpJogador;
    private Integer lpCpu;
    private Integer turnoAtual;
    private List<Carta> baralho;
    private List<Carta> maoJogador;
    private List<Carta> maoCpu;
    private CartaMonstro campoJogador;
    private CartaMonstro campoCpu;

    public void iniciarDuelo(List<Carta> cartasBanco) {
        if (cartasBanco == null || cartasBanco.isEmpty()) {
            System.out.println("Cadastre cartas no banco antes de duelar!");
            return;
        }

        this.lpJogador = 4000;
        this.lpCpu = 4000;
        this.turnoAtual = 1;
        this.baralho = new ArrayList<>(cartasBanco);
        this.maoJogador = new ArrayList<>();
        this.maoCpu = new ArrayList<>();
        this.campoJogador = null;
        this.campoCpu = null;

        // Embaralha a lista de cartas
        Collections.shuffle(baralho);

        // Compra inicial de 4 cartas para cada lado
        for (int i = 0; i < 4; i++) {
            if (!baralho.isEmpty()) {
                maoJogador.add(baralho.remove(0));
            }
            if (!baralho.isEmpty()) {
                maoCpu.add(baralho.remove(0));
            }
        }

        System.out.println("\n=== DUELO INICIADO (4000 LP) ===");

        while (lpJogador > 0 && lpCpu > 0) {
            System.out.println("\n--- TURNO " + turnoAtual + " ---");
            turnoJogador();

            if (lpCpu <= 0) {
                break;
            }

            turnoCpu();

            if (baralho.isEmpty() && maoJogador.isEmpty() && maoCpu.isEmpty()
                    && campoJogador == null && campoCpu == null) {
                break;
            }

            turnoAtual++;
        }

        System.out.println("\n=== FIM DE JOGO ===");
        System.out.println(verificarVencedor());
    }

    public void turnoJogador() {
        Scanner leitor = new Scanner(System.in);
        System.out.println(">> SUA VEZ <<");

        if (!baralho.isEmpty()) {
            Carta comprada = baralho.remove(0);
            maoJogador.add(comprada);
            System.out.println("Você comprou: " + comprada.getNome());
        }

        System.out.println("Seus LP: " + lpJogador + " | LP CPU: " + lpCpu);

        if (campoJogador != null) {
            System.out.println("Seu campo: " + campoJogador.getNome() + " (ATK: " + campoJogador.getAtaque() + ")");
        } else {
            System.out.println("Seu campo: [Vazio]");
        }

        if (campoCpu != null) {
            System.out.println("Campo CPU: " + campoCpu.getNome() + " (ATK: " + campoCpu.getAtaque() + ")");
        } else {
            System.out.println("Campo CPU: [Vazio]");
        }

        if (!maoJogador.isEmpty()) {
            System.out.println("\nSua mão:");
            for (int i = 0; i < maoJogador.size(); i++) {
                System.out.println((i + 1) + " - " + maoJogador.get(i).exibirResumo());
            }
            System.out.println("0 - Passar sem jogar carta");
            System.out.print("Escolha o número da carta: ");
            int escolha = leitor.nextInt();
            leitor.nextLine(); // limpa o Enter do teclado

            if (escolha >= 1 && escolha <= maoJogador.size()) {
                Carta cartaEscolhida = maoJogador.get(escolha - 1);

                if (cartaEscolhida instanceof CartaMonstro monstro) {
                    if (monstro.exigeTributo()) {
                        if (campoJogador != null) {
                            System.out.println("Você sacrificou " + campoJogador.getNome() + " para invocar " + monstro.getNome() + "!");
                            campoJogador = monstro;
                            maoJogador.remove(escolha - 1);
                        } else {
                            System.out.println("Você precisa ter um monstro em campo para sacrificar!");
                        }
                    } else {
                        campoJogador = monstro;
                        maoJogador.remove(escolha - 1);
                        System.out.println("Você invocou: " + monstro.getNome());
                    }
                } else if (cartaEscolhida instanceof CartaMagica magica) {
                    if (campoJogador != null) {
                        campoJogador.aplicarBonus(magica.getBonusAtaque());
                        maoJogador.remove(escolha - 1);
                        System.out.println("Mágica ativada! ATK do seu monstro subiu para " + campoJogador.getAtaque());
                    } else {
                        System.out.println("Você precisa ter um monstro em campo para usar mágica!");
                    }
                }
            }
        }

        // Fase de ataque
        if (campoJogador != null) {
            System.out.print("Deseja atacar com " + campoJogador.getNome() + "? (S/N): ");
            String atacar = leitor.nextLine();

            if (atacar.equalsIgnoreCase("S")) {
                if (campoCpu == null) {
                    lpCpu -= campoJogador.getAtaque();
                    System.out.println("Ataque direto! CPU perdeu " + campoJogador.getAtaque() + " LP.");
                } else {
                    resolverBatalha(campoJogador, campoCpu);
                }
            }
        }
    }

    public void turnoCpu() {
        System.out.println("\n>> VEZ DA CPU <<");

        if (!baralho.isEmpty()) {
            maoCpu.add(baralho.remove(0));
            System.out.println("CPU comprou uma carta.");
        }

        // 1. CPU procura o primeiro monstro possível na mão e invoca
        for (int i = 0; i < maoCpu.size(); i++) {
            Carta carta = maoCpu.get(i);
            if (carta instanceof CartaMonstro monstro) {
                if (!monstro.exigeTributo()) {
                    campoCpu = monstro;
                    maoCpu.remove(i);
                    System.out.println("CPU invocou: " + monstro.getNome() + " (ATK: " + monstro.getAtaque() + ")");
                    break;
                } else if (campoCpu != null) {
                    System.out.println("CPU sacrificou " + campoCpu.getNome() + " para invocar " + monstro.getNome() + "!");
                    campoCpu = monstro;
                    maoCpu.remove(i);
                    break;
                }
            }
        }

        // 2. Se tiver monstro em campo, CPU tenta usar uma mágica da mão
        if (campoCpu != null) {
            for (int i = 0; i < maoCpu.size(); i++) {
                Carta carta = maoCpu.get(i);
                if (carta instanceof CartaMagica magica) {
                    campoCpu.aplicarBonus(magica.getBonusAtaque());
                    maoCpu.remove(i);
                    System.out.println("CPU usou " + magica.getNome() + "! ATK subiu para " + campoCpu.getAtaque());
                    break;
                }
            }
        }

        // 3. CPU ataca se tiver monstro em campo
        if (campoCpu != null) {
            if (campoJogador == null) {
                lpJogador -= campoCpu.getAtaque();
                System.out.println("Ataque direto da CPU! Você perdeu " + campoCpu.getAtaque() + " LP.");
            } else {
                System.out.println("CPU atacou seu monstro!");
                resolverBatalha(campoCpu, campoJogador);
            }
        }
    }

    public Integer resolverBatalha(CartaMonstro atacante, CartaMonstro defensor) {
        int diferenca = atacante.getAtaque() - defensor.getAtaque();

        if (diferenca > 0) {
            System.out.println(atacante.getNome() + " venceu a batalha e destruiu " + defensor.getNome() + "!");
            if (atacante == campoJogador) {
                campoCpu = null;
                lpCpu -= diferenca;
            } else {
                campoJogador = null;
                lpJogador -= diferenca;
            }
            return diferenca;
        } else if (diferenca < 0) {
            int dano = defensor.getAtaque() - atacante.getAtaque();
            System.out.println(atacante.getNome() + " era mais fraco e foi destruído!");
            if (atacante == campoJogador) {
                campoJogador = null;
                lpJogador -= dano;
            } else {
                campoCpu = null;
                lpCpu -= dano;
            }
            return dano;
        } else {
            System.out.println("Empate! Os dois monstros foram destruídos!");
            campoJogador = null;
            campoCpu = null;
            return 0;
        }
    }

    public String verificarVencedor() {
        if (lpJogador < 0) {
            lpJogador = 0;
        }
        if (lpCpu < 0) {
            lpCpu = 0;
        }

        if (lpCpu == 0 && lpJogador > 0) {
            return "VITÓRIA! Você venceu com " + lpJogador + " LP restantes!";
        } else if (lpJogador == 0 && lpCpu > 0) {
            return "DERROTA! A CPU venceu com " + lpCpu + " LP restantes.";
        } else {
            return "EMPATE! Você: " + lpJogador + " LP | CPU: " + lpCpu + " LP.";
        }
    }
}