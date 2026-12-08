package view;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.*;
import javafx.util.Duration;
import model.Carta;
import model.CartaMonstro;
import model.Duelo;

import java.util.List;

public class ArenaView extends BorderPane {
    private final Duelo duelo;
    private final List<Carta> cartasCatalogo;
    private final PainelInspetor painelInspetor;

    private final Label lblLpCpu;
    private final ProgressBar barraLpCpu;
    private final HBox boxMaoCpu;

    private final StackPane slotMonstroCpu;
    private final StackPane slotMonstroJogador;
    private final Label lblDeckInfo;
    private final Label lblLogEvento;
    private final Button btnFaseTurno;
    private final Button btnAtacar;

    private final Label lblLpJogador;
    private final ProgressBar barraLpJogador;
    private final HBox boxMaoJogador;

    private CartaMonstro ultimoCampoJogador;
    private CartaMonstro ultimoCampoCpu;

    public ArenaView(List<Carta> cartasCatalogo, Runnable aoVoltarCatalogo) {
        this.cartasCatalogo = cartasCatalogo;
        this.duelo = new Duelo();
        this.painelInspetor = new PainelInspetor();

        setStyle("-fx-background-color: #0b1118;");
        setLeft(painelInspetor);

        // --- TOPO: HUD DA CPU ---
        lblLpCpu = new Label("LP 4000");
        lblLpCpu.setStyle("-fx-text-fill: #fc8181; -fx-font-size: 22px; -fx-font-weight: bold;");

        barraLpCpu = new ProgressBar(1.0);
        barraLpCpu.setPrefWidth(200);
        barraLpCpu.setStyle("-fx-accent: #e53e3e;");

        Label lblNomeCpu = new Label("CPU • DUELISTA IA");
        lblNomeCpu.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px; -fx-font-weight: bold;");

        VBox infoCpu = new VBox(4, lblNomeCpu, barraLpCpu, lblLpCpu);

        boxMaoCpu = new HBox(8);
        boxMaoCpu.setAlignment(Pos.CENTER);

        Button btnVoltar = new Button("← Catálogo");
        btnVoltar.setStyle("-fx-background-color: #1e293b; -fx-text-fill: #cbd5e0; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 8 14;");
        btnVoltar.setOnAction(e -> aoVoltarCatalogo.run());

        Region espacoTopo1 = new Region();
        Region espacoTopo2 = new Region();
        HBox.setHgrow(espacoTopo1, Priority.ALWAYS);
        HBox.setHgrow(espacoTopo2, Priority.ALWAYS);

        HBox barraSuperior = new HBox(16, infoCpu, espacoTopo1, boxMaoCpu, espacoTopo2, btnVoltar);
        barraSuperior.setPadding(new Insets(8, 20, 8, 20));
        barraSuperior.setAlignment(Pos.CENTER_LEFT);
        barraSuperior.setStyle("-fx-background-color: #111923; -fx-border-color: #263648; -fx-border-width: 0 0 2 0;");

        // --- CENTRO: CAMPO DE BATALHA ---
        slotMonstroCpu = criarSlotCampo("ZONA DE MONSTRO CPU", "#3b1d24");
        slotMonstroJogador = criarSlotCampo("SUA ZONA DE MONSTRO", "#1a365d");

        lblDeckInfo = new Label("DECK: 0");
        lblDeckInfo.setAlignment(Pos.CENTER);
        lblDeckInfo.setPrefSize(110, 145);
        lblDeckInfo.setStyle("-fx-background-color: linear-gradient(to bottom, #1e293b, #0f172a); " +
                "-fx-border-color: #4a5568; -fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8; " +
                "-fx-text-fill: #90cdf4; -fx-font-weight: bold; -fx-font-size: 13px;");

        btnFaseTurno = new Button("Turn 1\nPASSAR");
        btnFaseTurno.setPrefSize(105, 105);
        btnFaseTurno.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 60%, #f6e05e, #b7791f); " +
                "-fx-background-radius: 60; -fx-border-radius: 60; -fx-border-color: #fefcbf; -fx-border-width: 3; " +
                "-fx-text-fill: #1a202c; -fx-font-weight: bold; -fx-font-size: 13px; -fx-cursor: hand;");
        btnFaseTurno.setOnAction(e -> {
            if (duelo.isDueloEncerrado()) {
                ultimoCampoJogador = null;
                ultimoCampoCpu = null;
                duelo.iniciarDuelo(cartasCatalogo);
                atualizarTela();
            } else {
                int lpAntes = duelo.getLpJogador();
                duelo.encerrarTurnoJogador();
                atualizarTela();
                if (duelo.getLpJogador() < lpAntes) {
                    animarAtaque(slotMonstroCpu, slotMonstroJogador, 40);
                }
            }
        });

        btnAtacar = new Button("⚔ ATACAR");
        btnAtacar.setStyle("-fx-background-color: #e53e3e; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-font-size: 13px; -fx-padding: 10 18; -fx-background-radius: 6; -fx-cursor: hand;");
        btnAtacar.setOnAction(e -> {
            if (duelo.jogadorAtacar()) {
                atualizarTela();
                animarAtaque(slotMonstroJogador, slotMonstroCpu, -40);
            }
        });

        VBox controlesDireita = new VBox(14, lblDeckInfo, btnFaseTurno);
        controlesDireita.setAlignment(Pos.CENTER);

        lblLogEvento = new Label("Clique em uma carta da sua mão para invocar!");
        lblLogEvento.setWrapText(true);
        lblLogEvento.setAlignment(Pos.CENTER);
        lblLogEvento.setMaxWidth(620);
        lblLogEvento.setStyle("-fx-background-color: rgba(15, 23, 42, 0.92); -fx-text-fill: #f0c95c; " +
                "-fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 8 16; " +
                "-fx-border-color: #d69e2e; -fx-border-radius: 6; -fx-background-radius: 6;");

        HBox linhaJogadorCampo = new HBox(20, slotMonstroJogador, btnAtacar);
        linhaJogadorCampo.setAlignment(Pos.CENTER);

        VBox colunaZonas = new VBox(8, slotMonstroCpu, lblLogEvento, linhaJogadorCampo);
        colunaZonas.setAlignment(Pos.CENTER);
        HBox.setHgrow(colunaZonas, Priority.ALWAYS);

        HBox areaTabuleiro = new HBox(24, colunaZonas, controlesDireita);
        areaTabuleiro.setPadding(new Insets(8, 28, 8, 28));
        areaTabuleiro.setAlignment(Pos.CENTER);
        areaTabuleiro.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 75%, #172433, #0b1118);");

        // --- BASE: HUD DO JOGADOR E MÃO ---
        lblLpJogador = new Label("LP 4000");
        lblLpJogador.setStyle("-fx-text-fill: #63b3ed; -fx-font-size: 22px; -fx-font-weight: bold;");

        barraLpJogador = new ProgressBar(1.0);
        barraLpJogador.setPrefWidth(200);
        barraLpJogador.setStyle("-fx-accent: #3182ce;");

        Label lblNomeJogador = new Label("Kaua • DUELISTA");
        lblNomeJogador.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px; -fx-font-weight: bold;");

        VBox infoJogador = new VBox(4, lblNomeJogador, barraLpJogador, lblLpJogador);

        boxMaoJogador = new HBox(10);
        boxMaoJogador.setAlignment(Pos.CENTER);
        HBox.setHgrow(boxMaoJogador, Priority.ALWAYS);

        HBox barraInferior = new HBox(18, infoJogador, boxMaoJogador);
        barraInferior.setPadding(new Insets(8, 20, 14, 20));
        barraInferior.setAlignment(Pos.CENTER_LEFT);
        barraInferior.setStyle("-fx-background-color: #111923; -fx-border-color: #263648; -fx-border-width: 2 0 0 0;");

        VBox centroCompleto = new VBox(barraSuperior, areaTabuleiro, barraInferior);
        VBox.setVgrow(areaTabuleiro, Priority.ALWAYS);
        setCenter(centroCompleto);

        duelo.iniciarDuelo(cartasCatalogo);
        atualizarTela();
    }

    private StackPane criarSlotCampo(String textoPlaceholder, String corBorda) {
        StackPane slot = new StackPane();
        slot.setPrefSize(156, 208);
        slot.setMaxSize(156, 208);
        slot.setStyle("-fx-background-color: rgba(13, 19, 26, 0.75); " +
                "-fx-border-color: " + corBorda + "; -fx-border-width: 2.5; " +
                "-fx-border-style: dashed; -fx-border-radius: 10; -fx-background-radius: 10;");

        Label lbl = new Label(textoPlaceholder);
        lbl.setWrapText(true);
        lbl.setAlignment(Pos.CENTER);
        lbl.setStyle("-fx-text-fill: #4a5568; -fx-font-size: 11px; -fx-font-weight: bold;");
        slot.getChildren().add(lbl);
        return slot;
    }

    private void atualizarTela() {
        lblLpJogador.setText("LP " + duelo.getLpJogador());
        barraLpJogador.setProgress(duelo.getLpJogador() / 4000.0);

        lblLpCpu.setText("LP " + duelo.getLpCpu());
        barraLpCpu.setProgress(duelo.getLpCpu() / 4000.0);

        lblDeckInfo.setText("BARALHO\n" + duelo.getBaralho().size() + " cartas");

        // Mão da CPU (cartas viradas)
        boxMaoCpu.getChildren().clear();
        for (int i = 0; i < duelo.getMaoCpu().size(); i++) {
            StackPane versoCarta = new StackPane();
            versoCarta.setPrefSize(44, 62);
            versoCarta.setStyle("-fx-background-color: linear-gradient(to bottom, #3b1d14, #1a0d08); " +
                    "-fx-border-color: #b7791f; -fx-border-width: 1.5; -fx-border-radius: 4; -fx-background-radius: 4;");
            Label simbolo = new Label("✦");
            simbolo.setStyle("-fx-text-fill: #d69e2e; -fx-font-size: 14px;");
            versoCarta.getChildren().add(simbolo);
            boxMaoCpu.getChildren().add(versoCarta);
        }

        // Campo da CPU
        slotMonstroCpu.getChildren().clear();
        if (duelo.getCampoCpu() != null) {
            CartaView cardCpu = new CartaView(duelo.getCampoCpu(), painelInspetor::exibirCarta);
            slotMonstroCpu.getChildren().add(cardCpu);
            if (duelo.getCampoCpu() != ultimoCampoCpu) {
                animarInvocacao(cardCpu);
            }
        } else {
            Label vazioCpu = new Label("ZONA DE MONSTRO CPU");
            vazioCpu.setStyle("-fx-text-fill: #4a5568; -fx-font-size: 11px; -fx-font-weight: bold;");
            slotMonstroCpu.getChildren().add(vazioCpu);
        }
        ultimoCampoCpu = duelo.getCampoCpu();

        // Campo do Jogador
        slotMonstroJogador.getChildren().clear();
        if (duelo.getCampoJogador() != null) {
            CartaView cardJogador = new CartaView(duelo.getCampoJogador(), painelInspetor::exibirCarta);
            slotMonstroJogador.getChildren().add(cardJogador);
            if (duelo.getCampoJogador() != ultimoCampoJogador) {
                animarInvocacao(cardJogador);
            }
        } else {
            Label vazioJog = new Label("SUA ZONA DE MONSTRO");
            vazioJog.setStyle("-fx-text-fill: #4a5568; -fx-font-size: 11px; -fx-font-weight: bold;");
            slotMonstroJogador.getChildren().add(vazioJog);
        }
        ultimoCampoJogador = duelo.getCampoJogador();

        // Mão do Jogador
        boxMaoJogador.getChildren().clear();
        List<Carta> mao = duelo.getMaoJogador();
        for (int i = 0; i < mao.size(); i++) {
            final int indiceCarta = i;
            Carta carta = mao.get(i);
            CartaView cardMao = new CartaView(carta, painelInspetor::exibirCarta);

            FadeTransition fade = new FadeTransition(Duration.millis(180), cardMao);
            fade.setFromValue(0.35);
            fade.setToValue(1.0);
            fade.play();

            cardMao.setOnMouseClicked(e -> {
                duelo.jogarCartaDaMao(indiceCarta);
                atualizarTela();
            });

            boxMaoJogador.getChildren().add(cardMao);
        }

        boolean podeAtacar = !duelo.isDueloEncerrado()
                && duelo.getCampoJogador() != null
                && !duelo.isJaAtacouNoTurno();
        btnAtacar.setVisible(podeAtacar);
        btnAtacar.setManaged(podeAtacar);

        if (duelo.isDueloEncerrado()) {
            lblLogEvento.setText(duelo.verificarVencedor());
            btnFaseTurno.setText("FIM\nREJOGAR");
        } else {
            lblLogEvento.setText(duelo.getUltimoEvento());
            btnFaseTurno.setText("Turn " + duelo.getTurnoAtual() + "\nPASSAR");
        }

        FadeTransition pulsoLog = new FadeTransition(Duration.millis(240), lblLogEvento);
        pulsoLog.setFromValue(0.4);
        pulsoLog.setToValue(1.0);
        pulsoLog.play();
    }

    private void animarInvocacao(Node node) {
        ScaleTransition escala = new ScaleTransition(Duration.millis(240), node);
        escala.setFromX(0.55);
        escala.setFromY(0.55);
        escala.setToX(1.0);
        escala.setToY(1.0);

        FadeTransition fade = new FadeTransition(Duration.millis(240), node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);

        new ParallelTransition(escala, fade).play();
    }

    private void animarAtaque(Node atacante, Node alvo, double deslocamentoY) {
        TranslateTransition investida = new TranslateTransition(Duration.millis(130), atacante);
        investida.setByY(deslocamentoY);
        investida.setAutoReverse(true);
        investida.setCycleCount(2);

        TranslateTransition tremor = new TranslateTransition(Duration.millis(60), alvo);
        tremor.setByX(10);
        tremor.setAutoReverse(true);
        tremor.setCycleCount(4);

        investida.setOnFinished(e -> tremor.play());
        investida.play();
    }
}