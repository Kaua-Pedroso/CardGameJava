package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Duelo {
    private Integer lpJogador;
    private Integer lpCpu;
    private Integer turnoAtual;
    private List<Carta> baralho;
    private List<Carta> maoJogador;
    private List<Carta> maoCpu;
    private CartaMonstro campoJogador;
    private CartaMonstro campoCpu;

    private boolean jaAtacouNoTurno;
    private boolean semJogadasPossiveis;
    private String ultimoEvento;

    public void iniciarDuelo(List<Carta> cartasBanco) {
        this.lpJogador = 4000;
        this.lpCpu = 4000;
        this.turnoAtual = 1;
        this.baralho = new ArrayList<>();
        this.maoJogador = new ArrayList<>();
        this.maoCpu = new ArrayList<>();
        this.campoJogador = null;
        this.campoCpu = null;
        this.jaAtacouNoTurno = false;
        this.semJogadasPossiveis = false;

        if (cartasBanco == null || cartasBanco.isEmpty()) {
            this.ultimoEvento = "Nenhuma carta encontrada no banco!";
            return;
        }

        // Clona as cartas para que bônus de mágicas não alterem o catálogo original
        for (Carta c : cartasBanco) {
            baralho.add(clonarCarta(c));
        }
        Collections.shuffle(baralho);

        // Compra inicial de 4 cartas para cada duelista + 1 compra do Turno 1
        for (int i = 0; i < 4; i++) {
            if (!baralho.isEmpty()) {
                maoJogador.add(baralho.remove(0));
            }
            if (!baralho.isEmpty()) {
                maoCpu.add(baralho.remove(0));
            }
        }

        if (!baralho.isEmpty()) {
            Carta primeiraCompra = baralho.remove(0);
            maoJogador.add(primeiraCompra);
            this.ultimoEvento = "Duelo iniciado! Turno 1 — Você comprou: " + primeiraCompra.getNome();
        } else {
            this.ultimoEvento = "Duelo iniciado! Sua vez.";
        }
    }

    public boolean jogarCartaDaMao(int indice) {
        if (isDueloEncerrado() || indice < 0 || indice >= maoJogador.size()) {
            return false;
        }

        Carta cartaEscolhida = maoJogador.get(indice);

        if (cartaEscolhida instanceof CartaMonstro monstro) {
            if (monstro.exigeTributo()) {
                if (campoJogador != null) {
                    String sacrificado = campoJogador.getNome();
                    campoJogador = monstro;
                    maoJogador.remove(indice);
                    ultimoEvento = "Você sacrificou " + sacrificado + " e invocou " + monstro.getNome() + "!";
                    return true;
                } else {
                    ultimoEvento = "Invocação bloqueada: " + monstro.getNome() + " (Nv." + monstro.getNivel() + ") exige 1 monstro no campo como tributo!";
                    return false;
                }
            } else {
                campoJogador = monstro;
                maoJogador.remove(indice);
                ultimoEvento = "Você invocou " + monstro.getNome() + " (ATK: " + monstro.getAtaque() + ")!";
                return true;
            }
        } else if (cartaEscolhida instanceof CartaMagica magica) {
            if (campoJogador != null) {
                campoJogador.aplicarBonus(magica.getBonusAtaque());
                maoJogador.remove(indice);
                ultimoEvento = "Mágica '" + magica.getNome() + "' ativada! " + campoJogador.getNome() + " subiu para " + campoJogador.getAtaque() + " ATK!";
                return true;
            } else {
                ultimoEvento = "Você precisa ter um monstro em campo para ativar " + magica.getNome() + "!";
                return false;
            }
        }
        return false;
    }

    public boolean jogadorAtacar() {
        if (isDueloEncerrado() || campoJogador == null || jaAtacouNoTurno) {
            return false;
        }

        jaAtacouNoTurno = true;

        if (campoCpu == null) {
            int dano = campoJogador.getAtaque();
            lpCpu -= dano;
            ultimoEvento = "Ataque direto com " + campoJogador.getNome() + "! CPU sofreu " + dano + " de dano!";
        } else {
            resolverBatalha(campoJogador, campoCpu);
        }
        return true;
    }

    public void encerrarTurnoJogador() {
        if (isDueloEncerrado()) {
            return;
        }

        StringBuilder resumoCpu = new StringBuilder();

        // 1. CPU compra 1 carta
        if (!baralho.isEmpty()) {
            maoCpu.add(baralho.remove(0));
        }

        // 2. CPU procura monstro para invocar (priorizando o mais forte que puder entrar)
        CartaMonstro escolhido = null;
        int indiceEscolhido = -1;
        for (int i = 0; i < maoCpu.size(); i++) {
            if (maoCpu.get(i) instanceof CartaMonstro m) {
                boolean podeInvocar = !m.exigeTributo() || campoCpu != null;
                boolean melhoraCampo = (campoCpu == null) || (m.getAtaque() > campoCpu.getAtaque());
                if (podeInvocar && melhoraCampo) {
                    if (escolhido == null || m.getAtaque() > escolhido.getAtaque()) {
                        escolhido = m;
                        indiceEscolhido = i;
                    }
                }
            }
        }

        if (escolhido != null) {
            if (escolhido.exigeTributo() && campoCpu != null) {
                resumoCpu.append("CPU sacrificou ").append(campoCpu.getNome())
                        .append(" e invocou ").append(escolhido.getNome()).append(". ");
            } else {
                resumoCpu.append("CPU invocou ").append(escolhido.getNome())
                        .append(" (ATK ").append(escolhido.getAtaque()).append("). ");
            }
            campoCpu = escolhido;
            maoCpu.remove(indiceEscolhido);
        }

        // 3. CPU usa carta mágica se tiver monstro
        if (campoCpu != null) {
            for (int i = 0; i < maoCpu.size(); i++) {
                if (maoCpu.get(i) instanceof CartaMagica magica) {
                    campoCpu.aplicarBonus(magica.getBonusAtaque());
                    maoCpu.remove(i);
                    resumoCpu.append("CPU ativou ").append(magica.getNome())
                            .append(" (+").append(magica.getBonusAtaque()).append(" ATK). ");
                    break;
                }
            }
        }

        // 4. CPU ataca
        if (campoCpu != null) {
            if (campoJogador == null) {
                int dano = campoCpu.getAtaque();
                lpJogador -= dano;
                resumoCpu.append("Ataque direto da CPU! Você perdeu ").append(dano).append(" LP.");
            } else if (campoCpu.getAtaque() >= campoJogador.getAtaque()) {
                resumoCpu.append("CPU atacou seu ").append(campoJogador.getNome()).append("! ");
                resolverBatalha(campoCpu, campoJogador);
                resumoCpu.append(ultimoEvento);
            } else {
                resumoCpu.append("CPU manteve ").append(campoCpu.getNome()).append(" em guarda.");
            }
        } else if (resumoCpu.isEmpty()) {
            resumoCpu.append("CPU passou o turno sem jogadas.");
        }

        // Avança para o próximo turno do jogador
        if (!isDueloEncerrado()) {
            turnoAtual++;
            jaAtacouNoTurno = false;

            if (!baralho.isEmpty()) {
                Carta novaCarta = baralho.remove(0);
                maoJogador.add(novaCarta);
                resumoCpu.append(" | Turno ").append(turnoAtual).append(": Você comprou ").append(novaCarta.getNome()).append(".");
            }

            if (baralho.isEmpty() && maoJogador.isEmpty() && maoCpu.isEmpty()
                    && campoJogador == null && campoCpu == null) {
                semJogadasPossiveis = true;
            }
        }

        this.ultimoEvento = resumoCpu.toString();
    }

    public Integer resolverBatalha(CartaMonstro atacante, CartaMonstro defensor) {
        int diferenca = atacante.getAtaque() - defensor.getAtaque();
        boolean jogadorAtacando = (atacante == campoJogador);

        if (diferenca > 0) {
            ultimoEvento = atacante.getNome() + " destruiu " + defensor.getNome() + " e causou " + diferenca + " de dano!";
            if (jogadorAtacando) {
                campoCpu = null;
                lpCpu -= diferenca;
            } else {
                campoJogador = null;
                lpJogador -= diferenca;
            }
            return diferenca;
        } else if (diferenca < 0) {
            int dano = defensor.getAtaque() - atacante.getAtaque();
            ultimoEvento = atacante.getNome() + " foi destruído por " + defensor.getNome() + "! Dano sofrido: " + dano + ".";
            if (jogadorAtacando) {
                campoJogador = null;
                lpJogador -= dano;
            } else {
                campoCpu = null;
                lpCpu -= dano;
            }
            return dano;
        } else {
            ultimoEvento = "Empate! " + atacante.getNome() + " e " + defensor.getNome() + " foram destruídos!";
            campoJogador = null;
            campoCpu = null;
            return 0;
        }
    }

    public boolean isDueloEncerrado() {
        return lpJogador <= 0 || lpCpu <= 0 || semJogadasPossiveis;
    }

    public String verificarVencedor() {
        int finalJogador = Math.max(0, lpJogador);
        int finalCpu = Math.max(0, lpCpu);

        if (finalCpu == 0 && finalJogador > 0) {
            return "VITÓRIA! Você venceu o duelo com " + finalJogador + " LP restantes!";
        } else if (finalJogador == 0 && finalCpu > 0) {
            return "DERROTA! A CPU venceu com " + finalCpu + " LP restantes.";
        } else if (finalJogador > finalCpu) {
            return "VITÓRIA POR PONTOS! Você: " + finalJogador + " LP | CPU: " + finalCpu + " LP.";
        } else if (finalCpu > finalJogador) {
            return "DERROTA POR PONTOS! Você: " + finalJogador + " LP | CPU: " + finalCpu + " LP.";
        }
        return "EMPATE! Placar final -> Você: " + finalJogador + " LP | CPU: " + finalCpu + " LP.";
    }

    private Carta clonarCarta(Carta c) {
        if (c instanceof CartaMonstro m) {
            return new CartaMonstro(m.getId(), m.getNome(), m.getCodigo(), m.getRaridade(),
                    m.getNivel(), m.getAtaque(), m.getDefesa(), m.getAtributo());
        } else if (c instanceof CartaMagica mag) {
            return new CartaMagica(mag.getId(), mag.getNome(), mag.getCodigo(), mag.getRaridade(),
                    mag.getTipoMagica(), mag.getBonusAtaque(), mag.getVelocidadeSpell());
        }
        return c;
    }

    public Integer getLpJogador() { return Math.max(0, lpJogador); }
    public Integer getLpCpu() { return Math.max(0, lpCpu); }
    public Integer getTurnoAtual() { return turnoAtual; }
    public List<Carta> getBaralho() { return baralho; }
    public List<Carta> getMaoJogador() { return maoJogador; }
    public List<Carta> getMaoCpu() { return maoCpu; }
    public CartaMonstro getCampoJogador() { return campoJogador; }
    public CartaMonstro getCampoCpu() { return campoCpu; }
    public boolean isJaAtacouNoTurno() { return jaAtacouNoTurno; }
    public String getUltimoEvento() { return ultimoEvento; }
}