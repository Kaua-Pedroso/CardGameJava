package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Duelo {

    public enum Posicao {
        ATAQUE, DEFESA
    }

    public enum Fase {
        MAIN, BATTLE, END
    }

    private int lpJogador;
    private int lpCpu;
    private int turnoAtual;
    private Fase faseAtual;
    private boolean invocacaoNormalRealizada;

    private List<Carta> baralhoJogador;
    private List<Carta> baralhoCpu;
    private List<Carta> maoJogador;
    private List<Carta> maoCpu;

    private final CartaMonstro[] campoMonstrosJogador = new CartaMonstro[3];
    private final Posicao[] posicoesJogador = new Posicao[3];
    private final int[] bonusAtkJogador = new int[3];
    private final boolean[] monstroAtacouJogador = new boolean[3];
    private final boolean[] monstroMudouPosicaoJogador = new boolean[3];
    private final CartaMagica[] campoMagicasJogador = new CartaMagica[3];
    private CartaMagica magiaCampoJogador;

    private final CartaMonstro[] campoMonstrosCpu = new CartaMonstro[3];
    private final Posicao[] posicoesCpu = new Posicao[3];
    private final int[] bonusAtkCpu = new int[3];
    private final CartaMagica[] campoMagicasCpu = new CartaMagica[3];
    private CartaMagica magiaCampoCpu;

    private List<Carta> cemiterioJogador;
    private List<Carta> cemiterioCpu;
    private String ultimoEvento;

    public Duelo() {
        this.lpJogador = 4000;
        this.lpCpu = 4000;
        this.turnoAtual = 1;
        this.faseAtual = Fase.MAIN;
        this.baralhoJogador = new ArrayList<>();
        this.baralhoCpu = new ArrayList<>();
        this.maoJogador = new ArrayList<>();
        this.maoCpu = new ArrayList<>();
        this.cemiterioJogador = new ArrayList<>();
        this.cemiterioCpu = new ArrayList<>();
        this.ultimoEvento = "Aguardando início do duelo...";
    }

    public void iniciarDuelo(List<Carta> cartasCatalogo) {
        this.lpJogador = 4000;
        this.lpCpu = 4000;
        this.turnoAtual = 1;
        this.faseAtual = Fase.MAIN;
        this.invocacaoNormalRealizada = false;

        for (int i = 0; i < 3; i++) {
            campoMonstrosJogador[i] = null;
            posicoesJogador[i] = Posicao.ATAQUE;
            bonusAtkJogador[i] = 0;
            monstroAtacouJogador[i] = false;
            monstroMudouPosicaoJogador[i] = false;
            campoMagicasJogador[i] = null;

            campoMonstrosCpu[i] = null;
            posicoesCpu[i] = Posicao.ATAQUE;
            bonusAtkCpu[i] = 0;
            campoMagicasCpu[i] = null;
        }
        magiaCampoJogador = null;
        magiaCampoCpu = null;

        this.cemiterioJogador = new ArrayList<>();
        this.cemiterioCpu = new ArrayList<>();
        this.baralhoJogador = montarBaralhoEmbaralhado(cartasCatalogo);
        this.baralhoCpu = montarBaralhoEmbaralhado(cartasCatalogo);
        this.maoJogador = new ArrayList<>();
        this.maoCpu = new ArrayList<>();

        // Mão inicial oficial de 4 cartas (formato Speed Duel 4000 LP)
        for (int i = 0; i < 4; i++) {
            comprarCartaJogador();
            comprarCartaCpu();
        }

        // Regra oficial: quem começa no Turno 1 não compra carta extra e não pode atacar
        this.ultimoEvento = "Turno 1 (Main Phase): Selecione uma carta da mão e clique na zona desejada. (Sem ataques no Turno 1)";
    }

    private List<Carta> montarBaralhoEmbaralhado(List<Carta> base) {
        List<Carta> deck = new ArrayList<>();
        if (base != null && !base.isEmpty()) {
            while (deck.size() < 15) {
                deck.addAll(base);
            }
            Collections.shuffle(deck);
            if (deck.size() > 20) {
                deck = new ArrayList<>(deck.subList(0, 20));
            }
        }
        return deck;
    }

    public Carta comprarCartaJogador() {
        if (baralhoJogador.isEmpty()) {
            return null;
        }
        Carta comprada = baralhoJogador.remove(0);
        maoJogador.add(comprada);
        return comprada;
    }

    private Carta comprarCartaCpu() {
        if (baralhoCpu.isEmpty()) {
            return null;
        }
        Carta comprada = baralhoCpu.remove(0);
        maoCpu.add(comprada);
        return comprada;
    }

    // =========================================================================
    // AÇÕES DO JOGADOR (ESCOLHA DE SLOT E POSIÇÃO)
    // =========================================================================

    public boolean invocarMonstroNoSlot(int indiceMao, int slot, Posicao posicao) {
        if (isDueloEncerrado() || indiceMao < 0 || indiceMao >= maoJogador.size() || slot < 0 || slot >= 3) {
            return false;
        }
        if (faseAtual != Fase.MAIN) {
            ultimoEvento = "Você só pode invocar monstros durante a Main Phase!";
            return false;
        }
        if (invocacaoNormalRealizada) {
            ultimoEvento = "Regra Oficial: Você já realizou sua Invocação Normal/Baixar neste turno!";
            return false;
        }

        Carta carta = maoJogador.get(indiceMao);
        if (!(carta instanceof CartaMonstro monstro)) {
            ultimoEvento = "Esta carta não é um monstro. Escolha uma zona de Mágica/Armadilha.";
            return false;
        }

        if (monstro.exigeTributo()) {
            int qtdMonstros = contarMonstrosJogador();
            if (qtdMonstros == 0) {
                ultimoEvento = monstro.getNome() + " (Nv." + monstro.getNivel() + ") exige o tributo de 1 monstro em seu campo!";
                return false;
            }

            // Se clicou em um slot ocupado, tributa aquele monstro; senão, tributa o primeiro disponível
            int slotTributo = (campoMonstrosJogador[slot] != null) ? slot : primeiroSlotMonstroJogador();
            CartaMonstro tributado = campoMonstrosJogador[slotTributo];
            cemiterioJogador.add(tributado);
            campoMonstrosJogador[slotTributo] = null;
            bonusAtkJogador[slotTributo] = 0;

            maoJogador.remove(indiceMao);
            campoMonstrosJogador[slot] = monstro;
            posicoesJogador[slot] = posicao;
            bonusAtkJogador[slot] = (magiaCampoJogador != null) ? magiaCampoJogador.getBonusAtaque() : 0;
            monstroAtacouJogador[slot] = false;
            monstroMudouPosicaoJogador[slot] = true;
            invocacaoNormalRealizada = true;

            ultimoEvento = "Invocação-Tributo! Você sacrificou " + tributado.getNome()
                    + " e invocou " + monstro.getNome() + " em modo de " + posicao + " na Zona " + (slot + 1) + "!";
            return true;
        } else {
            if (campoMonstrosJogador[slot] != null) {
                ultimoEvento = "A Zona de Monstro " + (slot + 1) + " já está ocupada! Escolha um espaço vazio.";
                return false;
            }

            maoJogador.remove(indiceMao);
            campoMonstrosJogador[slot] = monstro;
            posicoesJogador[slot] = posicao;
            bonusAtkJogador[slot] = (magiaCampoJogador != null) ? magiaCampoJogador.getBonusAtaque() : 0;
            monstroAtacouJogador[slot] = false;
            monstroMudouPosicaoJogador[slot] = true;
            invocacaoNormalRealizada = true;

            String acao = (posicao == Posicao.ATAQUE) ? "invocou em ATAQUE" : "colocou em DEFESA";
            ultimoEvento = "Você " + acao + " " + monstro.getNome() + " na Zona " + (slot + 1) + "!";
            return true;
        }
    }

    public boolean ativarMagicaNoSlot(int indiceMao, int slot, boolean naZonaDeCampo) {
        if (isDueloEncerrado() || indiceMao < 0 || indiceMao >= maoJogador.size()) {
            return false;
        }
        if (faseAtual != Fase.MAIN) {
            ultimoEvento = "Cartas Mágicas só podem ser ativadas na Main Phase!";
            return false;
        }

        Carta carta = maoJogador.get(indiceMao);
        if (!(carta instanceof CartaMagica magica)) {
            ultimoEvento = "Selecione uma Zona de Monstro para invocar este monstro.";
            return false;
        }

        boolean cartaDeCampo = "CAMPO".equalsIgnoreCase(magica.getTipoMagica());

        if (cartaDeCampo || naZonaDeCampo) {
            if (!cartaDeCampo) {
                ultimoEvento = "Apenas mágicas do tipo CAMPO podem ir para a Zona de Campo! Use uma zona Spell/Trap.";
                return false;
            }
            if (magiaCampoJogador != null) {
                cemiterioJogador.add(magiaCampoJogador);
            }
            maoJogador.remove(indiceMao);
            magiaCampoJogador = magica;
            for (int i = 0; i < 3; i++) {
                if (campoMonstrosJogador[i] != null) {
                    bonusAtkJogador[i] += magica.getBonusAtaque();
                }
            }
            ultimoEvento = "Mágica de Campo ativada: " + magica.getNome() + " (+" + magica.getBonusAtaque() + " ATK para seus monstros)!";
            return true;
        }

        if (slot < 0 || slot >= 3 || campoMagicasJogador[slot] != null) {
            ultimoEvento = "Escolha uma Zona Spell/Trap vazia!";
            return false;
        }

        int alvoMonstro = melhorSlotMonstroJogador();
        if (alvoMonstro == -1) {
            ultimoEvento = "Você precisa ter ao menos 1 monstro em campo para receber o efeito de " + magica.getNome() + "!";
            return false;
        }

        maoJogador.remove(indiceMao);
        campoMagicasJogador[slot] = magica;
        bonusAtkJogador[alvoMonstro] += magica.getBonusAtaque();

        ultimoEvento = "Você ativou " + magica.getNome() + " na Zona S/T " + (slot + 1)
                + "! " + campoMonstrosJogador[alvoMonstro].getNome()
                + " ganhou +" + magica.getBonusAtaque() + " ATK (Total: " + getAtaqueTotalJogador(alvoMonstro) + ").";
        return true;
    }

    public boolean alternarPosicaoSlot(int slot) {
        if (isDueloEncerrado() || slot < 0 || slot >= 3 || campoMonstrosJogador[slot] == null) {
            return false;
        }
        if (faseAtual != Fase.MAIN) {
            ultimoEvento = "Você só pode mudar a posição de batalha durante a Main Phase!";
            return false;
        }
        if (monstroMudouPosicaoJogador[slot] || monstroAtacouJogador[slot]) {
            ultimoEvento = "Este monstro não pode mudar de posição neste turno (recém-invocado ou já alterado).";
            return false;
        }

        posicoesJogador[slot] = (posicoesJogador[slot] == Posicao.ATAQUE) ? Posicao.DEFESA : Posicao.ATAQUE;
        monstroMudouPosicaoJogador[slot] = true;
        ultimoEvento = campoMonstrosJogador[slot].getNome() + " mudou para Posição de " + posicoesJogador[slot] + "!";
        return true;
    }

    // =========================================================================
    // COMBATE OFICIAL YU-GI-OH!
    // =========================================================================

    public boolean podeEntrarEmBatalha() {
        if (isDueloEncerrado() || turnoAtual == 1) {
            return false;
        }
        for (int i = 0; i < 3; i++) {
            if (campoMonstrosJogador[i] != null
                    && posicoesJogador[i] == Posicao.ATAQUE
                    && !monstroAtacouJogador[i]) {
                return true;
            }
        }
        return false;
    }

    public boolean atacarComSlot(int slotAtacante, int slotAlvoCpu) {
        if (isDueloEncerrado() || slotAtacante < 0 || slotAtacante >= 3) {
            return false;
        }
        if (turnoAtual == 1) {
            ultimoEvento = "Regra Oficial: O jogador do Turno 1 não pode atacar!";
            return false;
        }
        if (campoMonstrosJogador[slotAtacante] == null) {
            return false;
        }
        if (posicoesJogador[slotAtacante] != Posicao.ATAQUE) {
            ultimoEvento = "Monstros em Posição de Defesa não podem atacar!";
            return false;
        }
        if (monstroAtacouJogador[slotAtacante]) {
            ultimoEvento = campoMonstrosJogador[slotAtacante].getNome() + " já atacou neste turno!";
            return false;
        }

        this.faseAtual = Fase.BATTLE;
        CartaMonstro atacante = campoMonstrosJogador[slotAtacante];
        int atkAtacante = getAtaqueTotalJogador(slotAtacante);

        // Ataque Direto se a CPU não tiver nenhum monstro
        if (contarMonstrosCpu() == 0) {
            lpCpu = Math.max(0, lpCpu - atkAtacante);
            monstroAtacouJogador[slotAtacante] = true;
            ultimoEvento = "Ataque Direto! " + atacante.getNome() + " causou " + atkAtacante + " de dano direto na CPU!";
            return true;
        }

        if (slotAlvoCpu < 0 || slotAlvoCpu >= 3 || campoMonstrosCpu[slotAlvoCpu] == null) {
            ultimoEvento = "Selecione um monstro da CPU para atacar!";
            return false;
        }

        CartaMonstro defensor = campoMonstrosCpu[slotAlvoCpu];
        Posicao posDefensor = posicoesCpu[slotAlvoCpu];
        monstroAtacouJogador[slotAtacante] = true;

        if (posDefensor == Posicao.ATAQUE) {
            int atkDefensor = getAtaqueTotalCpu(slotAlvoCpu);
            if (atkAtacante > atkDefensor) {
                int dano = atkAtacante - atkDefensor;
                lpCpu = Math.max(0, lpCpu - dano);
                destruirMonstroCpu(slotAlvoCpu);
                ultimoEvento = atacante.getNome() + " (" + atkAtacante + ") destruiu "
                        + defensor.getNome() + " (" + atkDefensor + ") e causou " + dano + " de dano!";
            } else if (atkAtacante == atkDefensor) {
                destruirMonstroJogador(slotAtacante);
                destruirMonstroCpu(slotAlvoCpu);
                ultimoEvento = "Empate de ATK (" + atkAtacante + ")! Ambos os monstros foram destruídos!";
            } else {
                int dano = atkDefensor - atkAtacante;
                lpJogador = Math.max(0, lpJogador - dano);
                destruirMonstroJogador(slotAtacante);
                ultimoEvento = defensor.getNome() + " (" + atkDefensor + ") era mais forte! "
                        + atacante.getNome() + " foi destruído e você perdeu " + dano + " LP!";
            }
        } else {
            // Alvo em Posição de DEFESA (regra oficial: sem dano nos LP do defensor)
            int defDefensor = defensor.getDefesa();
            if (atkAtacante > defDefensor) {
                destruirMonstroCpu(slotAlvoCpu);
                ultimoEvento = atacante.getNome() + " (" + atkAtacante + " ATK) destruiu "
                        + defensor.getNome() + " (" + defDefensor + " DEF) em defesa! (Sem dano de LP)";
            } else if (atkAtacante == defDefensor) {
                ultimoEvento = "ATK (" + atkAtacante + ") igual à DEF (" + defDefensor + ")! Nenhum monstro foi destruído.";
            } else {
                int danoReflexo = defDefensor - atkAtacante;
                lpJogador = Math.max(0, lpJogador - danoReflexo);
                ultimoEvento = "Defesa impenetrável! " + defensor.getNome() + " (" + defDefensor + " DEF) bloqueou o ataque e você sofreu "
                        + danoReflexo + " de dano de reflexão!";
            }
        }
        return true;
    }

    private void destruirMonstroJogador(int slot) {
        if (campoMonstrosJogador[slot] != null) {
            cemiterioJogador.add(campoMonstrosJogador[slot]);
            campoMonstrosJogador[slot] = null;
            bonusAtkJogador[slot] = 0;
            monstroAtacouJogador[slot] = false;
            monstroMudouPosicaoJogador[slot] = false;
        }
    }

    private void destruirMonstroCpu(int slot) {
        if (campoMonstrosCpu[slot] != null) {
            cemiterioCpu.add(campoMonstrosCpu[slot]);
            campoMonstrosCpu[slot] = null;
            bonusAtkCpu[slot] = 0;
        }
    }

    // =========================================================================
    // ENCERRAR TURNO E IA DA CPU (SEGUINDO AS MESMAS REGRAS)
    // =========================================================================

    public void encerrarTurnoJogador() {
        if (isDueloEncerrado()) {
            return;
        }

        // Mágicas Normais/Rápidas usadas no turno vão para o Cemitério no End Phase
        for (int i = 0; i < 3; i++) {
            if (campoMagicasJogador[i] != null && !"EQUIPAMENTO".equalsIgnoreCase(campoMagicasJogador[i].getTipoMagica())) {
                cemiterioJogador.add(campoMagicasJogador[i]);
                campoMagicasJogador[i] = null;
            }
        }

        // --- TURNO DA CPU ---
        turnoAtual++;
        StringBuilder logCpu = new StringBuilder("Turno " + turnoAtual + " (CPU): ");
        comprarCartaCpu();

        // 1. IA tenta invocar 1 monstro (com tributo se Nível 5+)
        boolean cpuInvocou = false;
        for (int i = 0; i < maoCpu.size(); i++) {
            if (maoCpu.get(i) instanceof CartaMonstro monstro) {
                if (monstro.exigeTributo()) {
                    if (contarMonstrosCpu() > 0) {
                        int slotTributo = piorSlotMonstroCpu();
                        CartaMonstro sac = campoMonstrosCpu[slotTributo];
                        cemiterioCpu.add(sac);
                        campoMonstrosCpu[slotTributo] = null;
                        bonusAtkCpu[slotTributo] = 0;

                        maoCpu.remove(i);
                        campoMonstrosCpu[slotTributo] = monstro;
                        posicoesCpu[slotTributo] = Posicao.ATAQUE;
                        logCpu.append("CPU sacrificou ").append(sac.getNome())
                                .append(" e invocou ").append(monstro.getNome()).append(". ");
                        cpuInvocou = true;
                        break;
                    }
                } else {
                    int slotLivre = primeiroSlotLivreCpu();
                    if (slotLivre != -1) {
                        maoCpu.remove(i);
                        campoMonstrosCpu[slotLivre] = monstro;
                        int maiorAtkJog = maiorAtaqueJogador();
                        Posicao posEscolhida = (monstro.getAtaque() >= maiorAtkJog || maiorAtkJog == 0)
                                ? Posicao.ATAQUE : Posicao.DEFESA;
                        posicoesCpu[slotLivre] = posEscolhida;
                        logCpu.append("CPU colocou ").append(monstro.getNome())
                                .append(" em ").append(posEscolhida).append(". ");
                        cpuInvocou = true;
                        break;
                    }
                }
            }
        }
        if (!cpuInvocou) {
            logCpu.append("CPU manteve sua formação. ");
        }

        // 2. IA ativa 1 Carta Mágica se tiver monstro e espaço
        int alvoBuffCpu = melhorSlotMonstroCpu();
        int slotMagiaLivreCpu = primeiroSlotMagiaLivreCpu();
        if (alvoBuffCpu != -1 && slotMagiaLivreCpu != -1) {
            for (int i = 0; i < maoCpu.size(); i++) {
                if (maoCpu.get(i) instanceof CartaMagica magica) {
                    maoCpu.remove(i);
                    campoMagicasCpu[slotMagiaLivreCpu] = magica;
                    bonusAtkCpu[alvoBuffCpu] += magica.getBonusAtaque();
                    logCpu.append("CPU ativou ").append(magica.getNome())
                            .append(" (+").append(magica.getBonusAtaque()).append(" ATK). ");
                    break;
                }
            }
        }

        // 3. IA realiza ataques se não for Turno 1
        if (turnoAtual > 1 && !isDueloEncerrado()) {
            for (int s = 0; s < 3; s++) {
                if (isDueloEncerrado()) break;
                if (campoMonstrosCpu[s] != null && posicoesCpu[s] == Posicao.ATAQUE) {
                    int atkCpu = getAtaqueTotalCpu(s);
                    if (contarMonstrosJogador() == 0) {
                        lpJogador = Math.max(0, lpJogador - atkCpu);
                        logCpu.append(campoMonstrosCpu[s].getNome()).append(" atacou diretamente (-").append(atkCpu).append(" LP)! ");
                    } else {
                        int alvo = escolherAlvoParaCpu(atkCpu);
                        if (alvo != -1) {
                            CartaMonstro alvoJog = campoMonstrosJogador[alvo];
                            if (posicoesJogador[alvo] == Posicao.ATAQUE) {
                                int atkJog = getAtaqueTotalJogador(alvo);
                                if (atkCpu > atkJog) {
                                    int dano = atkCpu - atkJog;
                                    lpJogador = Math.max(0, lpJogador - dano);
                                    destruirMonstroJogador(alvo);
                                    logCpu.append(campoMonstrosCpu[s].getNome()).append(" destruiu ").append(alvoJog.getNome())
                                            .append(" (-").append(dano).append(" LP)! ");
                                }
                            } else if (atkCpu > alvoJog.getDefesa()) {
                                destruirMonstroJogador(alvo);
                                logCpu.append(campoMonstrosCpu[s].getNome()).append(" destruiu ").append(alvoJog.getNome())
                                        .append(" em defesa! ");
                            }
                        }
                    }
                }
            }
        }

        // Limpa mágicas não-equipamento da CPU no fim do turno dela
        for (int i = 0; i < 3; i++) {
            if (campoMagicasCpu[i] != null && !"EQUIPAMENTO".equalsIgnoreCase(campoMagicasCpu[i].getTipoMagica())) {
                cemiterioCpu.add(campoMagicasCpu[i]);
                campoMagicasCpu[i] = null;
            }
        }

        if (isDueloEncerrado()) {
            this.ultimoEvento = logCpu.toString() + " | " + verificarVencedor();
            return;
        }

        // --- INÍCIO DO PRÓXIMO TURNO DO JOGADOR ---
        turnoAtual++;
        faseAtual = Fase.MAIN;
        invocacaoNormalRealizada = false;
        for (int i = 0; i < 3; i++) {
            monstroAtacouJogador[i] = false;
            monstroMudouPosicaoJogador[i] = false;
        }
        Carta comprada = comprarCartaJogador();
        String textoCompra = (comprada != null) ? "Você comprou: " + comprada.getNome() + "." : "Baralho vazio!";
        this.ultimoEvento = logCpu + " | Turno " + turnoAtual + " (Main Phase): " + textoCompra;
    }

    // =========================================================================
    // AUXILIARES E MÉTODOS DE CONSULTA
    // =========================================================================

    public int getAtaqueTotalJogador(int slot) {
        if (campoMonstrosJogador[slot] == null) return 0;
        return campoMonstrosJogador[slot].getAtaque() + bonusAtkJogador[slot];
    }

    public int getAtaqueTotalCpu(int slot) {
        if (campoMonstrosCpu[slot] == null) return 0;
        return campoMonstrosCpu[slot].getAtaque() + bonusAtkCpu[slot];
    }

    public int contarMonstrosJogador() {
        int c = 0;
        for (CartaMonstro m : campoMonstrosJogador) if (m != null) c++;
        return c;
    }

    public int contarMonstrosCpu() {
        int c = 0;
        for (CartaMonstro m : campoMonstrosCpu) if (m != null) c++;
        return c;
    }

    private int primeiroSlotMonstroJogador() {
        for (int i = 0; i < 3; i++) if (campoMonstrosJogador[i] != null) return i;
        return -1;
    }

    private int melhorSlotMonstroJogador() {
        int melhor = -1;
        int maxAtk = -1;
        for (int i = 0; i < 3; i++) {
            if (campoMonstrosJogador[i] != null && getAtaqueTotalJogador(i) > maxAtk) {
                maxAtk = getAtaqueTotalJogador(i);
                melhor = i;
            }
        }
        return melhor;
    }

    private int maiorAtaqueJogador() {
        int max = 0;
        for (int i = 0; i < 3; i++) {
            if (campoMonstrosJogador[i] != null) {
                int valor = (posicoesJogador[i] == Posicao.ATAQUE)
                        ? getAtaqueTotalJogador(i)
                        : campoMonstrosJogador[i].getDefesa();
                if (valor > max) max = valor;
            }
        }
        return max;
    }

    private int primeiroSlotLivreCpu() {
        int[] ordemPreferencia = {1, 0, 2};
        for (int s : ordemPreferencia) if (campoMonstrosCpu[s] == null) return s;
        return -1;
    }

    private int piorSlotMonstroCpu() {
        int pior = -1;
        int minAtk = Integer.MAX_VALUE;
        for (int i = 0; i < 3; i++) {
            if (campoMonstrosCpu[i] != null && getAtaqueTotalCpu(i) < minAtk) {
                minAtk = getAtaqueTotalCpu(i);
                pior = i;
            }
        }
        return pior;
    }

    private int melhorSlotMonstroCpu() {
        int melhor = -1;
        int maxAtk = -1;
        for (int i = 0; i < 3; i++) {
            if (campoMonstrosCpu[i] != null && getAtaqueTotalCpu(i) > maxAtk) {
                maxAtk = getAtaqueTotalCpu(i);
                melhor = i;
            }
        }
        return melhor;
    }

    private int primeiroSlotMagiaLivreCpu() {
        int[] ordem = {1, 0, 2};
        for (int s : ordem) if (campoMagicasCpu[s] == null) return s;
        return -1;
    }

    private int escolherAlvoParaCpu(int atkCpu) {
        for (int i = 0; i < 3; i++) {
            if (campoMonstrosJogador[i] != null) {
                int resistencia = (posicoesJogador[i] == Posicao.ATAQUE)
                        ? getAtaqueTotalJogador(i)
                        : campoMonstrosJogador[i].getDefesa();
                if (atkCpu > resistencia) return i;
            }
        }
        return -1;
    }

    public boolean isDueloEncerrado() {
        return lpJogador <= 0 || lpCpu <= 0;
    }

    public String verificarVencedor() {
        if (lpCpu <= 0 && lpJogador <= 0) return "EMPATE! Ambos os duelistas chegaram a 0 LP.";
        if (lpCpu <= 0) return "VITÓRIA! Você reduziu os LP da CPU a 0!";
        if (lpJogador <= 0) return "DERROTA! Seus Pontos de Vida chegaram a 0.";
        return "Duelo em andamento.";
    }

    // Getters novos para a Arena 3x3
    public CartaMonstro[] getCampoMonstrosJogador() { return campoMonstrosJogador; }
    public Posicao[] getPosicoesJogador() { return posicoesJogador; }
    public boolean[] getMonstroAtacouJogador() { return monstroAtacouJogador; }
    public CartaMagica[] getCampoMagicasJogador() { return campoMagicasJogador; }
    public CartaMagica getMagiaCampoJogador() { return magiaCampoJogador; }

    public CartaMonstro[] getCampoMonstrosCpu() { return campoMonstrosCpu; }
    public Posicao[] getPosicoesCpu() { return posicoesCpu; }
    public CartaMagica[] getCampoMagicasCpu() { return campoMagicasCpu; }
    public CartaMagica getMagiaCampoCpu() { return magiaCampoCpu; }

    public List<Carta> getCemiterioJogador() { return cemiterioJogador; }
    public List<Carta> getCemiterioCpu() { return cemiterioCpu; }
    public Fase getFaseAtual() { return faseAtual; }
    public boolean isInvocacaoNormalRealizada() { return invocacaoNormalRealizada; }

    // Getters e métodos legados mantidos para compatibilidade
    public int getLpJogador() { return lpJogador; }
    public int getLpCpu() { return lpCpu; }
    public int getTurnoAtual() { return turnoAtual; }
    public List<Carta> getBaralho() { return baralhoJogador; }
    public List<Carta> getBaralhoCpu() { return baralhoCpu; }
    public List<Carta> getMaoJogador() { return maoJogador; }
    public List<Carta> getMaoCpu() { return maoCpu; }
    public String getUltimoEvento() { return ultimoEvento; }

    public CartaMonstro getCampoJogador() {
        int s = primeiroSlotMonstroJogador();
        return (s != -1) ? campoMonstrosJogador[s] : null;
    }

    public CartaMonstro getCampoCpu() {
        for (CartaMonstro m : campoMonstrosCpu) if (m != null) return m;
        return null;
    }

    public boolean isJaAtacouNoTurno() {
        return !podeEntrarEmBatalha();
    }

    public boolean jogarCartaDaMao(int indiceMao) {
        if (indiceMao < 0 || indiceMao >= maoJogador.size()) return false;
        Carta c = maoJogador.get(indiceMao);
        if (c instanceof CartaMonstro) {
            for (int i = 0; i < 3; i++) {
                if (campoMonstrosJogador[i] == null) {
                    return invocarMonstroNoSlot(indiceMao, i, Posicao.ATAQUE);
                }
            }
            return invocarMonstroNoSlot(indiceMao, 1, Posicao.ATAQUE);
        } else if (c instanceof CartaMagica) {
            for (int i = 0; i < 3; i++) {
                if (campoMagicasJogador[i] == null) {
                    return ativarMagicaNoSlot(indiceMao, i, false);
                }
            }
        }
        return false;
    }

    public boolean jogadorAtacar() {
        for (int i = 0; i < 3; i++) {
            if (campoMonstrosJogador[i] != null && posicoesJogador[i] == Posicao.ATAQUE && !monstroAtacouJogador[i]) {
                int alvo = -1;
                for (int j = 0; j < 3; j++) {
                    if (campoMonstrosCpu[j] != null) {
                        alvo = j;
                        break;
                    }
                }
                return atacarComSlot(i, alvo);
            }
        }
        return false;
    }
}