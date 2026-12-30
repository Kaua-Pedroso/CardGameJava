package view;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.beans.binding.Bindings;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.PerspectiveCamera;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;
import model.Carta;
import model.CartaMagica;
import model.CartaMonstro;
import model.Duelo;

import java.util.List;

public class ArenaView extends BorderPane {
    /** Escala da arte da arena para as unidades da mesa. */
    private static final double K = 0.75;
    private final Duelo duelo;
    private final List<Carta> cartasCatalogo;
    private final PainelInspetor painelInspetor;
    private final Runnable aoVoltar;

    private final StackPane palcoArena;

    private final HBox topoHud;
    private final VBox hudCpu;
    private final Label lblLpCpu;
    private final ProgressBar barraLpCpu;
    private final HBox boxMaoCpu;

    private final StackPane[] slotsMonstroCpu = new StackPane[3];
    private final StackPane[] slotsMagicaCpu = new StackPane[3];
    private final StackPane slotCampoCpu;
    private final Label lblGyCpu;
    private final Circle anelGyCpu;

    private final StackPane[] slotsMonstroJogador = new StackPane[3];
    private final StackPane[] slotsMagicaJogador = new StackPane[3];
    private final StackPane slotCampoJogador;
    private final Label lblGyJogador;
    private final Circle anelGyJogador;

    private final Label lblDeckJogadorQtd;
    private int cartasNaMaoVistas = 0;
    private final Label lblLogEvento;
    private final HBox barraAcoesContexto;
    private final Button btnFaseTurno;
    private final Button btnAtacar;

    private final HBox baseHud;
    private final VBox hudJogador;
    private final Label lblLpJogador;
    private final ProgressBar barraLpJogador;
    private final HBox boxMaoJogador;

    // Overlays de Cemitério e Fim de Duelo
    private final StackPane overlayCemiterio;
    private final VBox painelCemiterio;
    private final Label lblTituloCemiterio;
    private final FlowPane gridCemiterio;

    private final StackPane overlayFimDuelo;

    // Estado de seleção interativa e fim de duelo
    private int indiceCartaMaoSelecionada = -1;
    private Duelo.Posicao modoInvocacaoSelecionado = Duelo.Posicao.ATAQUE;
    private int slotMonstroAtacanteSelecionado = -1;
    private double ultimaAlturaCartaMao = -1;
    private boolean fimDueloExibido = false;
    private PauseTransition timerFimDuelo;

    public ArenaView(List<Carta> cartasCatalogo, Runnable aoVoltarCatalogo) {
        this.cartasCatalogo = cartasCatalogo;
        this.aoVoltar = aoVoltarCatalogo;
        this.duelo = new Duelo();
        this.painelInspetor = new PainelInspetor();

        getStylesheets().add(getClass().getResource("/tema.css").toExternalForm());
        setStyle("-fx-background-color: #070b10;");
        setLeft(painelInspetor);

        // =====================================================================
        // OVERLAYS (INICIALIZADOS ANTES PARA USO SEGURO NOS LISTENERS)
        // =====================================================================
        overlayCemiterio = new StackPane();
        overlayCemiterio.setStyle("-fx-background-color: rgba(4, 7, 12, 0.80);");
        overlayCemiterio.setVisible(false);
        overlayCemiterio.setManaged(false);
        overlayCemiterio.setOnMouseClicked(e -> fecharOverlayCemiterio());

        lblTituloCemiterio = new Label("CEMITÉRIO");
        lblTituloCemiterio.setStyle("-fx-text-fill: #e9d8fd; -fx-font-size: 16px; -fx-font-weight: bold;");

        Button btnFecharGy = new Button("✕ Fechar");
        btnFecharGy.setStyle(
                "-fx-background-color: #2d3748; -fx-text-fill: #edf2f7; -fx-font-weight: bold; -fx-font-size: 11px;" +
                        "-fx-padding: 6 12; -fx-background-radius: 8; -fx-border-color: #718096; -fx-border-radius: 8; -fx-cursor: hand;"
        );
        btnFecharGy.setOnAction(e -> fecharOverlayCemiterio());

        HBox cabecalhoGy = new HBox(12, lblTituloCemiterio, criarEspaco(), btnFecharGy);
        cabecalhoGy.setAlignment(Pos.CENTER_LEFT);

        gridCemiterio = new FlowPane(12, 12);
        gridCemiterio.setPadding(new Insets(12));
        gridCemiterio.setAlignment(Pos.TOP_CENTER);
        gridCemiterio.setStyle("-fx-background-color: transparent;");

        ScrollPane scrollCemiterio = new ScrollPane(gridCemiterio);
        scrollCemiterio.setFitToWidth(true);
        scrollCemiterio.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollCemiterio.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollCemiterio.setPrefHeight(360);
        scrollCemiterio.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        Label lblDicaGy = new Label("Passe o mouse sobre uma carta para ver os detalhes no painel à esquerda.");
        lblDicaGy.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 11px;");

        painelCemiterio = new VBox(12, cabecalhoGy, scrollCemiterio, lblDicaGy);
        painelCemiterio.setAlignment(Pos.TOP_CENTER);
        painelCemiterio.setMaxWidth(680);
        painelCemiterio.setMaxHeight(470);
        painelCemiterio.setPadding(new Insets(18, 20, 14, 20));
        painelCemiterio.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #161b26, #0d1119);" +
                        "-fx-border-color: #9f7aea; -fx-border-width: 2.5;" +
                        "-fx-border-radius: 14; -fx-background-radius: 14;"
        );
        painelCemiterio.setEffect(new DropShadow(28, Color.BLACK));
        painelCemiterio.setOnMouseClicked(e -> e.consume());

        overlayCemiterio.getChildren().add(painelCemiterio);

        overlayFimDuelo = new StackPane();
        overlayFimDuelo.setStyle("-fx-background-color: rgba(3, 6, 10, 0.84);");
        overlayFimDuelo.setVisible(false);
        overlayFimDuelo.setManaged(false);

        // =====================================================================
        // CAMADA 1 (FUNDO): PALCO E TABULEIRO 2.5D RESPONSIVO EM SUBSCENE
        // =====================================================================
        palcoArena = new StackPane();
        palcoArena.getStyleClass().add("cenario");

        // Mesa: a arte de fundo, com as zonas posicionadas sobre os ladrilhos
        Pane tabuleiro25D = new Pane();
        tabuleiro25D.setMinSize(2576 * K, 1449 * K);
        tabuleiro25D.setPrefSize(2576 * K, 1449 * K);
        tabuleiro25D.setMaxSize(2576 * K, 1449 * K);
        tabuleiro25D.setPickOnBounds(false);
        javafx.scene.image.ImageView fundoArena = new javafx.scene.image.ImageView(
                new javafx.scene.image.Image(getClass().getResourceAsStream("/imagens/arena.jpg")));
        fundoArena.setFitWidth(2576 * K);
        fundoArena.setFitHeight(1449 * K);
        tabuleiro25D.getChildren().add(fundoArena);

        // Esfuma a base da arte para não aparecer a borda atrás da mão
        Region sombraBase = new Region();
        sombraBase.setLayoutY(1449 * K * 0.86);
        sombraBase.setPrefSize(2576 * K, 1449 * K * 0.14 + 1);
        sombraBase.setMouseTransparent(true);
        sombraBase.setStyle("-fx-background-color: linear-gradient(to bottom, transparent, #1a1108);");
        tabuleiro25D.getChildren().add(sombraBase);

        // --- Fileira de Mágicas/Armadilhas da CPU ---
        StackPane slotDeckCpu = criarZonaCampo(124, 106);
        slotDeckCpu.getChildren().clear();
        StackPane pilhaDeckCpu = criarPilhaVersoMini(60, 86, 3);
        Label lblTagDeckCpu = new Label("DECK CPU");
        lblTagDeckCpu.setMouseTransparent(true);
        lblTagDeckCpu.setStyle(
                "-fx-background-color: rgba(8, 12, 20, 0.88); -fx-text-fill: #fefcbf;" +
                        "-fx-font-size: 8px; -fx-font-weight: bold; -fx-padding: 1 5;" +
                        "-fx-background-radius: 4; -fx-border-color: #d4af37; -fx-border-width: 0.8; -fx-border-radius: 4;"
        );
        StackPane.setAlignment(lblTagDeckCpu, Pos.BOTTOM_CENTER);
        StackPane.setMargin(lblTagDeckCpu, new Insets(0, 0, 4, 0));
        slotDeckCpu.getChildren().addAll(pilhaDeckCpu, lblTagDeckCpu);

        for (int i = 0; i < 3; i++) {
            slotsMagicaCpu[i] = criarZonaCampo(150, 96);
        }
        lblGyCpu = new Label("GY\n0");
        anelGyCpu = new Circle(38);
        StackPane gyCpu = criarCemiterio(lblGyCpu, anelGyCpu, "#fc8181",
                () -> abrirOverlayCemiterio("CEMITÉRIO • CPU", duelo.getCemiterioCpu(), "#fc8181"));


        // --- Fileira de Monstros da CPU ---
        for (int i = 0; i < 3; i++) {
            final int slotIdx = i;
            slotsMonstroCpu[i] = criarZonaCampo(160, 124);
            slotsMonstroCpu[i].setOnMouseClicked(e -> {
                e.consume();
                clicarSlotMonstroCpu(slotIdx);
            });
            slotsMonstroCpu[i].setOnMouseEntered(e -> {
                if (duelo.getCampoMonstrosCpu()[slotIdx] != null) {
                    painelInspetor.exibirCarta(duelo.getCampoMonstrosCpu()[slotIdx]);
                }
            });
        }

        // --- Fileira de Monstros do Jogador ---
        slotCampoJogador = criarZonaCampo(112, 123);
        slotCampoJogador.setOnMouseClicked(e -> {
            e.consume();
            clicarZonaCampoJogador();
        });

        for (int i = 0; i < 3; i++) {
            final int slotIdx = i;
            slotsMonstroJogador[i] = criarZonaCampo(168, 145);
            slotsMonstroJogador[i].setOnMouseClicked(e -> {
                e.consume();
                boolean botaoDireito = (e.getButton() == MouseButton.SECONDARY);
                clicarSlotMonstroJogador(slotIdx, botaoDireito);
            });
            slotsMonstroJogador[i].setOnMouseEntered(e -> {
                if (duelo.getCampoMonstrosJogador()[slotIdx] != null) {
                    painelInspetor.exibirCarta(duelo.getCampoMonstrosJogador()[slotIdx]);
                }
            });
        }

        lblGyJogador = new Label("GY\n0");
        anelGyJogador = new Circle(38);
        StackPane gyJogador = criarCemiterio(lblGyJogador, anelGyJogador, "#b794f4",
                () -> abrirOverlayCemiterio("CEMITÉRIO • JOGADOR", duelo.getCemiterioJogador(), "#b794f4"));


        // --- Fileira de Mágicas/Armadilhas do Jogador ---
        for (int i = 0; i < 3; i++) {
            final int slotIdx = i;
            slotsMagicaJogador[i] = criarZonaCampo(174, 133);
            slotsMagicaJogador[i].setOnMouseClicked(e -> {
                e.consume();
                clicarSlotMagicaJogador(slotIdx);
            });
            slotsMagicaJogador[i].setOnMouseEntered(e -> {
                if (duelo.getCampoMagicasJogador()[slotIdx] != null) {
                    painelInspetor.exibirCarta(duelo.getCampoMagicasJogador()[slotIdx]);
                }
            });
        }
        slotCampoCpu = criarZonaCampo(105, 108);


        posicionar(tabuleiro25D, slotDeckCpu, 645, 248);
        posicionar(tabuleiro25D, gyCpu, 640, 420);
        posicionar(tabuleiro25D, slotCampoCpu, 1922, 533);
        posicionar(tabuleiro25D, slotCampoJogador, 597, 953);
        posicionar(tabuleiro25D, gyJogador, 2045, 897);
        posicionar(tabuleiro25D, slotsMagicaCpu[0], 1075, 375);
        posicionar(tabuleiro25D, slotsMagicaCpu[1], 1290, 375);
        posicionar(tabuleiro25D, slotsMagicaCpu[2], 1505, 375);
        posicionar(tabuleiro25D, slotsMonstroCpu[0], 1065, 540);
        posicionar(tabuleiro25D, slotsMonstroCpu[1], 1287, 540);
        posicionar(tabuleiro25D, slotsMonstroCpu[2], 1510, 540);
        posicionar(tabuleiro25D, slotsMonstroJogador[0], 1048, 945);
        posicionar(tabuleiro25D, slotsMonstroJogador[1], 1287, 945);
        posicionar(tabuleiro25D, slotsMonstroJogador[2], 1525, 945);
        posicionar(tabuleiro25D, slotsMagicaJogador[0], 1038, 1152);
        posicionar(tabuleiro25D, slotsMagicaJogador[1], 1287, 1152);
        posicionar(tabuleiro25D, slotsMagicaJogador[2], 1535, 1152);

        StackPane container3D = new StackPane(tabuleiro25D);
        container3D.setPickOnBounds(false);
        container3D.setStyle("-fx-background-color: transparent;");
        container3D.getStylesheets().add(getClass().getResource("/tema.css").toExternalForm());

        SubScene subSceneTabuleiro = new SubScene(container3D, 980, 720, false, SceneAntialiasing.BALANCED);
        subSceneTabuleiro.setFill(Color.TRANSPARENT);

        PerspectiveCamera camera3D = new PerspectiveCamera();
        camera3D.setNearClip(0.1);
        camera3D.setFarClip(4000);
        subSceneTabuleiro.setCamera(camera3D);

        subSceneTabuleiro.widthProperty().bind(palcoArena.widthProperty());
        subSceneTabuleiro.heightProperty().bind(palcoArena.heightProperty());
        container3D.prefWidthProperty().bind(subSceneTabuleiro.widthProperty());
        container3D.prefHeightProperty().bind(subSceneTabuleiro.heightProperty());

        // =====================================================================
        // CAMADA 2 (HUD FLUTUANTE EM 2D SOBRE A ARENA)
        // =====================================================================
        BorderPane camadaHud = new BorderPane();
        camadaHud.setPickOnBounds(false);
        camadaHud.setPadding(new Insets(10, 16, 8, 16));

        barraAcoesContexto = new HBox(6);
        barraAcoesContexto.setAlignment(Pos.CENTER);
        barraAcoesContexto.setVisible(false);
        barraAcoesContexto.setManaged(false);

        lblLogEvento = new Label("Selecione uma carta da mão e clique na zona desejada.");
        lblLogEvento.setWrapText(false);
        lblLogEvento.setAlignment(Pos.CENTER);
        lblLogEvento.setMaxWidth(640);
        lblLogEvento.setStyle(
                "-fx-background-color: rgba(10, 16, 24, 0.92);" +
                        "-fx-text-fill: #f6e05e; -fx-font-size: 11px; -fx-font-weight: bold;" +
                        "-fx-padding: 5 14; -fx-border-color: #b7791f; -fx-border-radius: 14; -fx-background-radius: 14;"
        );

        // --- TOPO ---
        Button btnVoltar = new Button("← Voltar");
        btnVoltar.setStyle("-fx-background-color: rgba(15, 23, 42, 0.88); -fx-text-fill: #e2e8f0; " +
                "-fx-border-color: #4a5568; -fx-border-radius: 6; -fx-background-radius: 6; " +
                "-fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 6 12;");
        btnVoltar.setOnAction(e -> aoVoltar.run());

        boxMaoCpu = new HBox(6);
        boxMaoCpu.setAlignment(Pos.CENTER);

        lblLpCpu = new Label("4000");
        lblLpCpu.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 22px; -fx-font-weight: bold;");

        barraLpCpu = new ProgressBar(1.0);
        barraLpCpu.setPrefWidth(148);
        barraLpCpu.setPrefHeight(8);
        barraLpCpu.setStyle("-fx-accent: #f56565;");

        hudCpu = criarCaixaHudDuelista("CPU • DUELISTA IA", lblLpCpu, barraLpCpu, "#e53e3e");

        topoHud = new HBox(12, btnVoltar, criarEspaco(), boxMaoCpu, criarEspaco(), hudCpu);
        topoHud.setAlignment(Pos.TOP_CENTER);
        topoHud.setFillHeight(false);
        topoHud.setPickOnBounds(false);
        camadaHud.setTop(topoHud);

        // --- DIREITA: Orbe Dourado de Turno/Fase + Botão de Ataque ---
        btnFaseTurno = new Button("Turn 1\nEnd");
        btnFaseTurno.setPrefSize(94, 94);
        btnFaseTurno.setStyle(
                "-fx-background-color: radial-gradient(center 45% 40%, radius 65%, #fefcbf 0%, #ecc94b 45%, #975a16 100%);" +
                        "-fx-background-radius: 60; -fx-border-radius: 60;" +
                        "-fx-border-color: #fffaf0; -fx-border-width: 3;" +
                        "-fx-text-fill: #1a202c; -fx-font-weight: bold; -fx-font-size: 13px; -fx-cursor: hand;"
        );
        btnFaseTurno.setEffect(new DropShadow(18, Color.web("#ecc94b", 0.6)));
        btnFaseTurno.setOnAction(e -> {
            if (duelo.isDueloEncerrado()) {
                reiniciarDuelo();
            } else {
                indiceCartaMaoSelecionada = -1;
                slotMonstroAtacanteSelecionado = -1;
                ocultarBarraContexto();
                int lpJogAntes = duelo.getLpJogador();
                int lpCpuAntes = duelo.getLpCpu();
                duelo.encerrarTurnoJogador();
                atualizarTela();
                verificarEAnimarMudancaLp(lpJogAntes, lpCpuAntes);
            }
        });

        btnAtacar = new Button("⚔ BATTLE");
        btnAtacar.setPrefWidth(98);
        btnAtacar.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #f56565, #9b2c2c);" +
                        "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11px;" +
                        "-fx-padding: 8 8; -fx-background-radius: 20; -fx-border-radius: 20;" +
                        "-fx-border-color: #feb2b2; -fx-border-width: 1.5; -fx-cursor: hand;"
        );
        btnAtacar.setEffect(new DropShadow(14, Color.web("#e53e3e", 0.7)));
        btnAtacar.setOnAction(e -> {
            if (slotMonstroAtacanteSelecionado != -1 && duelo.contarMonstrosCpu() == 0) {
                int s = slotMonstroAtacanteSelecionado;
                slotMonstroAtacanteSelecionado = -1;
                ocultarBarraContexto();
                executarAtaqueVisual(s, -1);
            } else {
                for (int i = 0; i < 3; i++) {
                    if (duelo.getCampoMonstrosJogador()[i] != null
                            && duelo.getPosicoesJogador()[i] == Duelo.Posicao.ATAQUE
                            && !duelo.getMonstroAtacouJogador()[i]) {
                        slotMonstroAtacanteSelecionado = i;
                        if (duelo.contarMonstrosCpu() == 0) {
                            slotMonstroAtacanteSelecionado = -1;
                            ocultarBarraContexto();
                            executarAtaqueVisual(i, -1);
                        } else {
                            atualizarTela();
                        }
                        break;
                    }
                }
            }
        });

        VBox colunaDireita = new VBox(12, btnFaseTurno, btnAtacar);
        colunaDireita.setAlignment(Pos.CENTER);
        colunaDireita.setPickOnBounds(false);
        camadaHud.setRight(colunaDireita);

        // --- BASE: Placar LP Jogador + Barra Única de Log/Ações + Mão + Deck ---
        lblLpJogador = new Label("4000");
        lblLpJogador.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 22px; -fx-font-weight: bold;");

        barraLpJogador = new ProgressBar(1.0);
        barraLpJogador.setPrefWidth(148);
        barraLpJogador.setPrefHeight(8);
        barraLpJogador.setStyle("-fx-accent: #4299e1;");

        hudJogador = criarCaixaHudDuelista("Kaua • DUELISTA", lblLpJogador, barraLpJogador, "#3182ce");

        HBox faixaLogEAcoes = new HBox(8, lblLogEvento, barraAcoesContexto);
        faixaLogEAcoes.setAlignment(Pos.CENTER);
        faixaLogEAcoes.setMinHeight(34);
        faixaLogEAcoes.setPrefHeight(34);
        faixaLogEAcoes.setMaxHeight(34);
        faixaLogEAcoes.setPickOnBounds(false);

        boxMaoJogador = new HBox(10);
        boxMaoJogador.setAlignment(Pos.BOTTOM_CENTER);
        boxMaoJogador.setPickOnBounds(false);

        VBox centroInferior = new VBox(6, faixaLogEAcoes, boxMaoJogador);
        centroInferior.setAlignment(Pos.BOTTOM_CENTER);
        centroInferior.setPickOnBounds(false);

        lblDeckJogadorQtd = new Label("BARALHO\n0");
        StackPane monteDeckVisual = criarMonteDeckInclinado(lblDeckJogadorQtd, -8);

        baseHud = new HBox(10, hudJogador, criarEspaco(), centroInferior, criarEspaco(), monteDeckVisual);
        baseHud.setAlignment(Pos.BOTTOM_CENTER);
        baseHud.setFillHeight(false);
        baseHud.setPickOnBounds(false);
        camadaHud.setBottom(baseHud);

        // =====================================================================
        // ESCALA E CENTRALIZAÇÃO DINÂMICAS NA ÁREA LIVRE ENTRE TOPO E BASE
        // =====================================================================
        var escalaResponsiva = Bindings.createDoubleBinding(() -> {
            double cobrir = Math.max(palcoArena.getWidth() / (2576 * K), palcoArena.getHeight() / (1449 * K));
            double livre = palcoArena.getHeight() - calcularAlturaCartaMao() - 42 - 92;
            return Math.max(0.3, Math.min(cobrir, livre / (935 * K)));
        }, palcoArena.widthProperty(), palcoArena.heightProperty());

        tabuleiro25D.scaleXProperty().bind(escalaResponsiva);
        tabuleiro25D.scaleYProperty().bind(escalaResponsiva);

        // Centraliza as zonas entre a mão da CPU e a sua mão
        tabuleiro25D.translateYProperty().bind(Bindings.createDoubleBinding(() -> {
            double h = palcoArena.getHeight();
            double centroLivre = (92 + h - calcularAlturaCartaMao() - 42) / 2.0;
            return centroLivre - h / 2.0 - (777.5 - 724.5) * K * escalaResponsiva.get();
        }, palcoArena.heightProperty(), escalaResponsiva));

        palcoArena.heightProperty().addListener((obs, ov, nv) -> {
            double novaAlturaCard = calcularAlturaCartaMao();
            if (Math.abs(novaAlturaCard - ultimaAlturaCartaMao) >= 6) {
                renderizarMaoJogador();
            }
        });

        palcoArena.getChildren().addAll(subSceneTabuleiro, camadaHud, overlayCemiterio, overlayFimDuelo);
        setCenter(palcoArena);

        duelo.iniciarDuelo(cartasCatalogo);
        atualizarTela();
    }

    private void reiniciarDuelo() {
        cartasNaMaoVistas = 0;
        if (timerFimDuelo != null) {
            timerFimDuelo.stop();
        }
        fimDueloExibido = false;
        indiceCartaMaoSelecionada = -1;
        slotMonstroAtacanteSelecionado = -1;
        modoInvocacaoSelecionado = Duelo.Posicao.ATAQUE;

        ocultarBarraContexto();
        fecharOverlayCemiterio();
        overlayFimDuelo.setVisible(false);
        overlayFimDuelo.setManaged(false);

        duelo.iniciarDuelo(cartasCatalogo);
        atualizarTela();
        mostrarPopupFlutuante(lblLogEvento, "NOVO DUELO!", "#ffd700");
    }

    private double calcularAlturaCartaMao() {
        double hPalco = palcoArena.getHeight() > 120 ? palcoArena.getHeight() : 720;
        return Math.round(Math.max(130, Math.min(206, hPalco * 0.22)));
    }

    private double calcularLarguraCartaMao(double altura) {
        return Math.round(altura * 0.686);
    }

    // =========================================================================
    // OVERLAY DO CEMITÉRIO (GY)
    // =========================================================================

    private void abrirOverlayCemiterio(String titulo, List<? extends Carta> cartas, String corDestaque) {
        lblTituloCemiterio.setText(titulo + " (" + cartas.size() + (cartas.size() == 1 ? " carta)" : " cartas)"));
        lblTituloCemiterio.setStyle("-fx-text-fill: " + corDestaque + "; -fx-font-size: 16px; -fx-font-weight: bold;");
        painelCemiterio.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #161b26, #0d1119);" +
                        "-fx-border-color: " + corDestaque + "; -fx-border-width: 2.5;" +
                        "-fx-border-radius: 14; -fx-background-radius: 14;"
        );

        gridCemiterio.getChildren().clear();
        if (cartas.isEmpty()) {
            Label lblVazio = new Label("Nenhuma carta no Cemitério ainda.");
            lblVazio.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 60 0 0 0;");
            gridCemiterio.getChildren().add(lblVazio);
        } else {
            for (int i = cartas.size() - 1; i >= 0; i--) {
                Carta carta = cartas.get(i);
                CartaView cardGy = new CartaView(carta, painelInspetor::exibirCarta, 114, 166);
                gridCemiterio.getChildren().add(cardGy);
            }
        }

        overlayCemiterio.setVisible(true);
        overlayCemiterio.setManaged(true);

        FadeTransition fade = new FadeTransition(Duration.millis(180), overlayCemiterio);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);

        ScaleTransition zoom = new ScaleTransition(Duration.millis(200), painelCemiterio);
        zoom.setFromX(0.90);
        zoom.setFromY(0.90);
        zoom.setToX(1.0);
        zoom.setToY(1.0);

        new ParallelTransition(fade, zoom).play();
    }

    private void fecharOverlayCemiterio() {
        overlayCemiterio.setVisible(false);
        overlayCemiterio.setManaged(false);
    }

    // =========================================================================
    // OVERLAY DE VITÓRIA / DERROTA / EMPATE
    // =========================================================================

    private void exibirOverlayFimDuelo() {
        boolean empate = false;
        boolean jogadorVenceu;

        if (duelo.getLpCpu() <= 0 && duelo.getLpJogador() <= 0) {
            empate = true;
            jogadorVenceu = false;
        } else if (duelo.getLpCpu() <= 0) {
            jogadorVenceu = true;
        } else if (duelo.getLpJogador() <= 0) {
            jogadorVenceu = false;
        } else {
            String msg = duelo.verificarVencedor() != null ? duelo.verificarVencedor().toUpperCase() : "";
            empate = msg.contains("EMPATE");
            jogadorVenceu = msg.contains("VITÓRIA") || msg.contains("VITORIA")
                    || msg.contains("VOCÊ VENCEU") || msg.contains("JOGADOR VENCEU") || msg.contains("VENCEU!");
            if (msg.contains("CPU VENCEU") || msg.contains("DERROTA")) {
                jogadorVenceu = false;
            }
        }

        String corPrincipal = empate ? "#e2e8f0" : (jogadorVenceu ? "#ffd700" : "#ff4d4d");
        String corFundoGradiente = empate
                ? "linear-gradient(to bottom, #232b38, #0f141d)"
                : (jogadorVenceu
                ? "linear-gradient(to bottom, #2d250f, #111520)"
                : "linear-gradient(to bottom, #361215, #111218)");
        String titulo = empate ? "⚖ EMPATE" : (jogadorVenceu ? "♛ VITÓRIA!" : "✖ DERROTA");
        String textoMotivo = duelo.verificarVencedor() != null ? duelo.verificarVencedor() : "Duelo encerrado.";

        Label lblTitulo = new Label(titulo);
        lblTitulo.setStyle("-fx-text-fill: " + corPrincipal + "; -fx-font-size: 38px; -fx-font-weight: bold;");
        lblTitulo.setEffect(new DropShadow(22, Color.web(corPrincipal, 0.55)));

        Label lblMotivo = new Label(textoMotivo);
        lblMotivo.setWrapText(true);
        lblMotivo.setAlignment(Pos.CENTER);
        lblMotivo.setMaxWidth(380);
        lblMotivo.setStyle("-fx-text-fill: #edf2f7; -fx-font-size: 13px; -fx-font-weight: bold;");

        HBox resumoPlacar = new HBox(12,
                criarCardResumoFim("SEUS LP", String.valueOf(duelo.getLpJogador()), "#63b3ed"),
                criarCardResumoFim("LP CPU", String.valueOf(duelo.getLpCpu()), "#fc8181"),
                criarCardResumoFim("TURNOS", String.valueOf(duelo.getTurnoAtual()), "#f6e05e")
        );
        resumoPlacar.setAlignment(Pos.CENTER);

        Button btnRejogar = new Button("⚔ Jogar Novamente");
        btnRejogar.setPrefWidth(210);
        btnRejogar.setStyle(
                "-fx-background-color: " + (jogadorVenceu ? "linear-gradient(to bottom, #ecc94b, #b7791f)" : "linear-gradient(to bottom, #4299e1, #2b6cb0)") + ";" +
                        "-fx-text-fill: " + (jogadorVenceu ? "#1a202c" : "#ffffff") + ";" +
                        "-fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 10 18;" +
                        "-fx-background-radius: 10; -fx-cursor: hand;"
        );
        btnRejogar.setOnAction(e -> reiniciarDuelo());

        Button btnVerCampo = new Button("👁 Ver Campo");
        btnVerCampo.setStyle(
                "-fx-background-color: #2d3748; -fx-text-fill: #edf2f7; -fx-font-size: 12px; -fx-font-weight: bold;" +
                        "-fx-padding: 8 14; -fx-background-radius: 10; -fx-border-color: #4a5568; -fx-border-radius: 10; -fx-cursor: hand;"
        );
        btnVerCampo.setOnAction(e -> {
            overlayFimDuelo.setVisible(false);
            overlayFimDuelo.setManaged(false);
        });

        Button btnVoltarFim = new Button("← Voltar");
        btnVoltarFim.setStyle(
                "-fx-background-color: #1a202c; -fx-text-fill: #cbd5e0; -fx-font-size: 12px; -fx-font-weight: bold;" +
                        "-fx-padding: 8 14; -fx-background-radius: 10; -fx-border-color: #4a5568; -fx-border-radius: 10; -fx-cursor: hand;"
        );
        btnVoltarFim.setOnAction(e -> aoVoltar.run());

        HBox botoesSecundarios = new HBox(10, btnVerCampo, btnVoltarFim);
        botoesSecundarios.setAlignment(Pos.CENTER);

        VBox caixaFim = new VBox(16, lblTitulo, lblMotivo, resumoPlacar, btnRejogar, botoesSecundarios);
        caixaFim.setAlignment(Pos.CENTER);
        caixaFim.setMaxWidth(450);
        caixaFim.setMaxHeight(Region.USE_PREF_SIZE);
        caixaFim.setPadding(new Insets(30, 34, 26, 34));
        caixaFim.setStyle(
                "-fx-background-color: " + corFundoGradiente + ";" +
                        "-fx-border-color: " + corPrincipal + "; -fx-border-width: 3;" +
                        "-fx-border-radius: 18; -fx-background-radius: 18;"
        );
        caixaFim.setEffect(new DropShadow(38, Color.BLACK));

        overlayFimDuelo.getChildren().setAll(caixaFim);
        overlayFimDuelo.setOpacity(0.0);
        overlayFimDuelo.setVisible(true);
        overlayFimDuelo.setManaged(true);

        caixaFim.setScaleX(0.78);
        caixaFim.setScaleY(0.78);

        FadeTransition fade = new FadeTransition(Duration.millis(280), overlayFimDuelo);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);

        ScaleTransition zoom = new ScaleTransition(Duration.millis(320), caixaFim);
        zoom.setFromX(0.78);
        zoom.setFromY(0.78);
        zoom.setToX(1.0);
        zoom.setToY(1.0);

        new ParallelTransition(fade, zoom).play();
    }

    private VBox criarCardResumoFim(String rotulo, String valor, String corValor) {
        Label lblRotulo = new Label(rotulo);
        lblRotulo.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 10px; -fx-font-weight: bold;");

        Label lblValor = new Label(valor);
        lblValor.setStyle("-fx-text-fill: " + corValor + "; -fx-font-size: 20px; -fx-font-weight: bold;");

        VBox box = new VBox(2, lblRotulo, lblValor);
        box.setAlignment(Pos.CENTER);
        box.setPrefWidth(104);
        box.setPadding(new Insets(8, 10, 8, 10));
        box.setStyle(
                "-fx-background-color: rgba(8, 12, 20, 0.78);" +
                        "-fx-border-color: rgba(255, 255, 255, 0.14); -fx-border-width: 1;" +
                        "-fx-border-radius: 8; -fx-background-radius: 8;"
        );
        return box;
    }

    // =========================================================================
    // INTERAÇÃO COM OS SLOTS DO TABULEIRO 3x3
    // =========================================================================

    private void clicarSlotMonstroJogador(int slot, boolean emDefesaPorBotaoDireito) {
        if (duelo.isDueloEncerrado()) return;

        if (indiceCartaMaoSelecionada != -1 && indiceCartaMaoSelecionada < duelo.getMaoJogador().size()) {
            Carta carta = duelo.getMaoJogador().get(indiceCartaMaoSelecionada);
            if (carta instanceof CartaMonstro) {
                Duelo.Posicao posicaoFinal = emDefesaPorBotaoDireito ? Duelo.Posicao.DEFESA : modoInvocacaoSelecionado;
                int idx = indiceCartaMaoSelecionada;
                indiceCartaMaoSelecionada = -1;
                ocultarBarraContexto();

                duelo.invocarMonstroNoSlot(idx, slot, posicaoFinal);
                atualizarTela();

                if (duelo.getCampoMonstrosJogador()[slot] == carta) {
                    animarInvocacao(slotsMonstroJogador[slot], "#ffd700",
                            posicaoFinal == Duelo.Posicao.DEFESA ? "DEFESA!" : "INVOCADO!");
                }
            } else {
                atualizarTextoLog("Carta Mágica! Clique em SPELL / TRAP ou CAMPO.");
            }
            return;
        }

        CartaMonstro monstroNoSlot = duelo.getCampoMonstrosJogador()[slot];
        if (monstroNoSlot != null) {
            painelInspetor.exibirCarta(monstroNoSlot);
            if (slotMonstroAtacanteSelecionado == slot) {
                slotMonstroAtacanteSelecionado = -1;
                ocultarBarraContexto();
            } else {
                slotMonstroAtacanteSelecionado = slot;
                exibirAcoesMonstroEmCampo(slot);
            }
            atualizarTela();
        }
    }

    private void clicarSlotMagicaJogador(int slot) {
        if (duelo.isDueloEncerrado()) return;
        if (indiceCartaMaoSelecionada != -1 && indiceCartaMaoSelecionada < duelo.getMaoJogador().size()) {
            Carta carta = duelo.getMaoJogador().get(indiceCartaMaoSelecionada);
            if (carta instanceof CartaMagica) {
                int idx = indiceCartaMaoSelecionada;
                int lpJogAntes = duelo.getLpJogador();
                int lpCpuAntes = duelo.getLpCpu();
                indiceCartaMaoSelecionada = -1;
                ocultarBarraContexto();

                duelo.ativarMagicaNoSlot(idx, slot, false);
                atualizarTela();

                if (duelo.getCampoMagicasJogador()[slot] == carta) {
                    animarInvocacao(slotsMagicaJogador[slot], "#4fd1c5", "MÁGICA ATIVA!");
                }
                verificarEAnimarMudancaLp(lpJogAntes, lpCpuAntes);
            } else {
                atualizarTextoLog("Monstro! Clique em uma das 3 Zonas de Monstro.");
            }
        }
    }

    private void clicarZonaCampoJogador() {
        if (duelo.isDueloEncerrado()) return;
        if (indiceCartaMaoSelecionada != -1 && indiceCartaMaoSelecionada < duelo.getMaoJogador().size()) {
            Carta carta = duelo.getMaoJogador().get(indiceCartaMaoSelecionada);
            int idx = indiceCartaMaoSelecionada;
            int lpJogAntes = duelo.getLpJogador();
            int lpCpuAntes = duelo.getLpCpu();
            indiceCartaMaoSelecionada = -1;
            ocultarBarraContexto();

            duelo.ativarMagicaNoSlot(idx, -1, true);
            atualizarTela();

            if (duelo.getMagiaCampoJogador() == carta) {
                animarInvocacao(slotCampoJogador, "#38b2ac", "CAMPO ATIVO!");
            }
            verificarEAnimarMudancaLp(lpJogAntes, lpCpuAntes);
        }
    }

    private void clicarSlotMonstroCpu(int slotCpu) {
        if (duelo.isDueloEncerrado()) return;
        CartaMonstro alvoCpu = duelo.getCampoMonstrosCpu()[slotCpu];
        if (alvoCpu != null) {
            painelInspetor.exibirCarta(alvoCpu);
        }

        if (slotMonstroAtacanteSelecionado != -1 && alvoCpu != null) {
            int atacante = slotMonstroAtacanteSelecionado;
            slotMonstroAtacanteSelecionado = -1;
            ocultarBarraContexto();
            executarAtaqueVisual(atacante, slotCpu);
        }
    }

    private void executarAtaqueVisual(int slotAtacante, int slotAlvoCpu) {
        int lpJogAntes = duelo.getLpJogador();
        int lpCpuAntes = duelo.getLpCpu();
        CartaMonstro atacanteAntes = duelo.getCampoMonstrosJogador()[slotAtacante];
        CartaMonstro alvoAntes = (slotAlvoCpu >= 0) ? duelo.getCampoMonstrosCpu()[slotAlvoCpu] : null;

        if (duelo.atacarComSlot(slotAtacante, slotAlvoCpu)) {
            // As cartas antigas continuam na tela até o momento do impacto
            Node noAtacante = slotsMonstroJogador[slotAtacante];
            Node noAlvo = (slotAlvoCpu >= 0) ? slotsMonstroCpu[slotAlvoCpu] : hudCpu;
            boolean alvoDestruido = (slotAlvoCpu >= 0 && alvoAntes != null && duelo.getCampoMonstrosCpu()[slotAlvoCpu] == null);
            boolean atacanteDestruido = (atacanteAntes != null && duelo.getCampoMonstrosJogador()[slotAtacante] == null);

            animarAtaqueCompleto(noAtacante, noAlvo, alvoDestruido, atacanteDestruido, () -> {
                atualizarTela();
                verificarEAnimarMudancaLp(lpJogAntes, lpCpuAntes);
            });
        }
    }

    private void verificarEAnimarMudancaLp(int lpJogAntes, int lpCpuAntes) {
        int diffJog = duelo.getLpJogador() - lpJogAntes;
        int diffCpu = duelo.getLpCpu() - lpCpuAntes;

        if (diffJog < 0) {
            mostrarPopupFlutuante(hudJogador, diffJog + " LP", "#ff4d4d");
            animarDanoPlacar(hudJogador, "#3182ce");
        } else if (diffJog > 0) {
            mostrarPopupFlutuante(hudJogador, "+" + diffJog + " LP", "#48bb78");
        }

        if (diffCpu < 0) {
            mostrarPopupFlutuante(hudCpu, diffCpu + " LP", "#ff4d4d");
            animarDanoPlacar(hudCpu, "#e53e3e");
        } else if (diffCpu > 0) {
            mostrarPopupFlutuante(hudCpu, "+" + diffCpu + " LP", "#48bb78");
        }
    }

    private void exibirSeletorModoInvocacao(Carta carta) {
        barraAcoesContexto.getChildren().clear();
        if (!(carta instanceof CartaMonstro)) {
            ocultarBarraContexto();
            return;
        }

        boolean isAtaque = (modoInvocacaoSelecionado == Duelo.Posicao.ATAQUE);

        Button btnModoAtk = new Button(isAtaque ? "⚔ ATK ✓" : "⚔ ATK");
        btnModoAtk.setStyle(
                "-fx-background-color: " + (isAtaque ? "#c53030" : "#2d3748") + ";" +
                        "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 10.5px;" +
                        "-fx-padding: 4 10; -fx-background-radius: 12; -fx-cursor: hand;" +
                        (isAtaque ? "-fx-border-color: #feb2b2; -fx-border-radius: 12;" : "")
        );
        btnModoAtk.setOnAction(e -> {
            modoInvocacaoSelecionado = Duelo.Posicao.ATAQUE;
            exibirSeletorModoInvocacao(carta);
            atualizarTela();
        });

        Button btnModoDef = new Button(!isAtaque ? "🛡 DEF ✓" : "🛡 DEF");
        btnModoDef.setStyle(
                "-fx-background-color: " + (!isAtaque ? "#2b6cb0" : "#2d3748") + ";" +
                        "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 10.5px;" +
                        "-fx-padding: 4 10; -fx-background-radius: 12; -fx-cursor: hand;" +
                        (!isAtaque ? "-fx-border-color: #90cdf4; -fx-border-radius: 12;" : "")
        );
        btnModoDef.setOnAction(e -> {
            modoInvocacaoSelecionado = Duelo.Posicao.DEFESA;
            exibirSeletorModoInvocacao(carta);
            atualizarTela();
        });

        Button btnCancelar = new Button("✕");
        btnCancelar.setStyle("-fx-background-color: #1a202c; -fx-text-fill: #cbd5e0; -fx-font-weight: bold; " +
                "-fx-font-size: 10.5px; -fx-padding: 4 8; -fx-background-radius: 12; -fx-cursor: hand;");
        btnCancelar.setOnAction(e -> {
            indiceCartaMaoSelecionada = -1;
            ocultarBarraContexto();
            atualizarTela();
        });

        barraAcoesContexto.getChildren().addAll(btnModoAtk, btnModoDef, btnCancelar);
        barraAcoesContexto.setVisible(true);
        barraAcoesContexto.setManaged(true);
    }

    private void exibirAcoesMonstroEmCampo(int slot) {
        barraAcoesContexto.getChildren().clear();

        Button btnGirarPosicao = new Button("↻ " + duelo.getPosicoesJogador()[slot]);
        btnGirarPosicao.setStyle("-fx-background-color: #2c5282; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-font-size: 10.5px; -fx-padding: 4 10; -fx-background-radius: 12; -fx-cursor: hand;");
        btnGirarPosicao.setOnAction(e -> {
            slotMonstroAtacanteSelecionado = -1;
            ocultarBarraContexto();
            duelo.alternarPosicaoSlot(slot);
            atualizarTela();
            animarInvocacao(slotsMonstroJogador[slot], "#63b3ed", "POSIÇÃO!");
        });

        barraAcoesContexto.getChildren().add(btnGirarPosicao);

        if (duelo.getTurnoAtual() > 1
                && duelo.getPosicoesJogador()[slot] == Duelo.Posicao.ATAQUE
                && !duelo.getMonstroAtacouJogador()[slot]
                && duelo.contarMonstrosCpu() == 0) {
            Button btnAtaqueDireto = new Button("⚔ DIRETO (" + duelo.getAtaqueTotalJogador(slot) + ")");
            btnAtaqueDireto.setStyle("-fx-background-color: #e53e3e; -fx-text-fill: white; -fx-font-weight: bold; " +
                    "-fx-font-size: 10.5px; -fx-padding: 4 10; -fx-background-radius: 12; -fx-cursor: hand;");
            btnAtaqueDireto.setOnAction(e -> {
                slotMonstroAtacanteSelecionado = -1;
                ocultarBarraContexto();
                executarAtaqueVisual(slot, -1);
            });
            barraAcoesContexto.getChildren().add(btnAtaqueDireto);
        }

        barraAcoesContexto.setVisible(true);
        barraAcoesContexto.setManaged(true);
    }

    private void ocultarBarraContexto() {
        barraAcoesContexto.getChildren().clear();
        barraAcoesContexto.setVisible(false);
        barraAcoesContexto.setManaged(false);
    }

    private void atualizarTextoLog(String texto) {
        lblLogEvento.setText(texto);
        lblLogEvento.setTooltip(new Tooltip(texto));
    }

    // =========================================================================
    // RENDERIZAÇÃO DE ZONAS, BARALHO EMPILHADO E HUD
    // =========================================================================

    private void posicionar(Pane mesa, Region no, double x, double y) {
        no.layoutXProperty().bind(no.widthProperty().divide(-2).add(x * K));
        no.layoutYProperty().bind(no.heightProperty().divide(-2).add(y * K));
        mesa.getChildren().add(no);
    }

    private StackPane criarZonaCampo(double largura, double altura) {
        StackPane slot = new StackPane();
        slot.setPrefSize(largura, altura);
        slot.setMaxSize(largura, altura);
        slot.getStyleClass().add("zona");
        slot.getChildren().add(criarGravura());
        return slot;
    }

    /** Entalhe octogonal das zonas vazias (visual definido no tema.css). */
    private Region criarGravura() {
        Region gravura = new Region();
        gravura.getStyleClass().add("gravura");
        gravura.setMouseTransparent(true);
        StackPane.setMargin(gravura, new Insets(18));
        return gravura;
    }

    private void marcarZona(StackPane zona, String estado) {
        zona.getStyleClass().removeAll("zona-destaque", "zona-atacante");
        if (estado != null) zona.getStyleClass().add(estado);
    }

    private StackPane criarCemiterio(Label lblGy, Circle anel, String corHover, Runnable aoClicar) {
        StackPane gy = new StackPane();
        gy.setPrefSize(92, 92);
        gy.setMaxSize(92, 92);
        gy.setStyle("-fx-cursor: hand;");

        anel.setFill(Color.web("#0b1118", 0.85));
        anel.setStroke(Color.web("#3fd9c8", 0.7));
        anel.setStrokeWidth(2.5);
        anel.setMouseTransparent(true);

        lblGy.setAlignment(Pos.CENTER);
        lblGy.setMouseTransparent(true);
        lblGy.setStyle("-fx-text-fill: #d6bcfa; -fx-font-size: 11px; -fx-font-weight: bold;");

        gy.getChildren().addAll(anel, lblGy);

        gy.setOnMouseEntered(e -> {
            gy.setScaleX(1.08);
            gy.setScaleY(1.08);
            gy.setEffect(new DropShadow(18, Color.web(corHover, 0.85)));
        });
        gy.setOnMouseExited(e -> {
            gy.setScaleX(1.0);
            gy.setScaleY(1.0);
            gy.setEffect(null);
        });
        gy.setOnMouseClicked(e -> {
            e.consume();
            aoClicar.run();
        });

        Tooltip.install(gy, new Tooltip("Clique para inspecionar o Cemitério (GY)"));
        return gy;
    }

    private VBox criarCaixaHudDuelista(String nome, Label lblLp, ProgressBar barra, String corDestaque) {
        Label lblNome = new Label(nome);
        lblNome.setStyle("-fx-text-fill: #cbd5e0; -fx-font-size: 10.5px; -fx-font-weight: bold;");

        Label tagLp = new Label("LP");
        tagLp.setStyle("-fx-text-fill: #f6e05e; -fx-font-size: 13px; -fx-font-weight: bold;");

        HBox linhaValor = new HBox(6, tagLp, lblLp);
        linhaValor.setAlignment(Pos.BASELINE_LEFT);

        VBox box = new VBox(2, lblNome, barra, linhaValor);
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        box.setPadding(new Insets(6, 12, 6, 12));
        box.setStyle(
                "-fx-background-color: rgba(11, 18, 28, 0.92);" +
                        "-fx-border-color: " + corDestaque + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 8; -fx-background-radius: 8;"
        );
        box.setEffect(new DropShadow(12, Color.BLACK));
        return box;
    }

    private StackPane criarPilhaVersoMini(double largura, double altura, int camadas) {
        StackPane pilha = new StackPane();
        pilha.setMouseTransparent(true);
        pilha.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        for (int i = 0; i < camadas; i++) {
            StackPane cartaVerso = CartaView.criarVersoCarta(largura, altura);
            double offset = (camadas - 1 - i) * 2.0;
            cartaVerso.setTranslateX(-offset);
            cartaVerso.setTranslateY(-offset);
            if (i == 0) {
                cartaVerso.setEffect(new DropShadow(12, Color.BLACK));
            }
            pilha.getChildren().add(cartaVerso);
        }
        return pilha;
    }

    private StackPane criarMonteDeckInclinado(Label lblContagem, double angulo) {
        StackPane monte = new StackPane();
        monte.setPrefSize(92, 118);
        monte.setMaxSize(92, 118);
        monte.setRotate(angulo);

        StackPane pilha = criarPilhaVersoMini(74, 106, 4);

        lblContagem.setAlignment(Pos.CENTER);
        lblContagem.setMouseTransparent(true);
        lblContagem.setStyle(
                "-fx-background-color: rgba(10, 14, 22, 0.88);" +
                        "-fx-text-fill: #fefcbf; -fx-font-size: 10px; -fx-font-weight: bold;" +
                        "-fx-padding: 3 7; -fx-border-color: #d69e2e; -fx-border-width: 1.2;" +
                        "-fx-border-radius: 6; -fx-background-radius: 6;"
        );

        monte.getChildren().addAll(pilha, lblContagem);
        return monte;
    }

    private Region criarEspaco() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    private void atualizarTela() {
        lblLpJogador.setText(String.valueOf(duelo.getLpJogador()));
        barraLpJogador.setProgress(Math.max(0.0, duelo.getLpJogador() / 4000.0));

        lblLpCpu.setText(String.valueOf(duelo.getLpCpu()));
        barraLpCpu.setProgress(Math.max(0.0, duelo.getLpCpu() / 4000.0));

        lblDeckJogadorQtd.setText("BARALHO\n" + duelo.getBaralho().size());

        int qtdGyJog = duelo.getCemiterioJogador().size();
        int qtdGyCpu = duelo.getCemiterioCpu().size();
        lblGyJogador.setText("GY\n" + qtdGyJog);
        lblGyCpu.setText("GY\n" + qtdGyCpu);

        anelGyJogador.setStroke(Color.web(qtdGyJog > 0 ? "#c4b5fd" : "#3fd9c8", qtdGyJog > 0 ? 1.0 : 0.65));
        anelGyCpu.setStroke(Color.web(qtdGyCpu > 0 ? "#fca5a5" : "#3fd9c8", qtdGyCpu > 0 ? 1.0 : 0.65));

        // Mão da CPU com verso realista
        boxMaoCpu.getChildren().clear();
        for (int i = 0; i < duelo.getMaoCpu().size(); i++) {
            StackPane versoCarta = CartaView.criarVersoCarta(40, 56);
            versoCarta.setEffect(new DropShadow(8, Color.BLACK));
            boxMaoCpu.getChildren().add(versoCarta);
        }

        Carta cartaSelecionadaMao = (indiceCartaMaoSelecionada >= 0 && indiceCartaMaoSelecionada < duelo.getMaoJogador().size())
                ? duelo.getMaoJogador().get(indiceCartaMaoSelecionada) : null;

        // Renderiza os 3 slots de Monstros da CPU
        for (int i = 0; i < 3; i++) {
            slotsMonstroCpu[i].getChildren().clear();
            CartaMonstro mCpu = duelo.getCampoMonstrosCpu()[i];
            boolean alvoValido = (slotMonstroAtacanteSelecionado != -1 && mCpu != null);
            marcarZona(slotsMonstroCpu[i], alvoValido ? "zona-destaque" : null);

            if (mCpu != null) {
                slotsMonstroCpu[i].getChildren().add(criarMiniCartaCampo(
                        mCpu,
                        duelo.getPosicoesCpu()[i],
                        duelo.getAtaqueTotalCpu(i),
                        mCpu.getDefesa(),
                        false
                ));
            } else {
                slotsMonstroCpu[i].getChildren().add(criarGravura());
            }
        }

        // Renderiza os 3 slots de Mágicas da CPU
        for (int i = 0; i < 3; i++) {
            slotsMagicaCpu[i].getChildren().clear();
            CartaMagica magCpu = duelo.getCampoMagicasCpu()[i];
            if (magCpu != null) {
                slotsMagicaCpu[i].getChildren().add(criarMiniMagicaCampo(magCpu, 64, 92));
            } else {
                slotsMagicaCpu[i].getChildren().add(criarGravura());
            }
        }

        // Renderiza os 3 slots de Monstros do Jogador
        for (int i = 0; i < 3; i++) {
            slotsMonstroJogador[i].getChildren().clear();
            CartaMonstro mJog = duelo.getCampoMonstrosJogador()[i];

            boolean destacarParaInvocar = (cartaSelecionadaMao instanceof CartaMonstro mSel)
                    && (mJog == null || (mSel.exigeTributo() && duelo.contarMonstrosJogador() > 0));
            boolean selecionadoAtacante = (slotMonstroAtacanteSelecionado == i);

            marcarZona(slotsMonstroJogador[i],
                    selecionadoAtacante ? "zona-atacante" : (destacarParaInvocar ? "zona-destaque" : null));

            if (mJog != null) {
                boolean jaAtacou = (duelo.getTurnoAtual() > 1)
                        && (duelo.getPosicoesJogador()[i] == Duelo.Posicao.ATAQUE)
                        && duelo.getMonstroAtacouJogador()[i];

                slotsMonstroJogador[i].getChildren().add(criarMiniCartaCampo(
                        mJog,
                        duelo.getPosicoesJogador()[i],
                        duelo.getAtaqueTotalJogador(i),
                        mJog.getDefesa(),
                        jaAtacou
                ));
            } else {
                slotsMonstroJogador[i].getChildren().add(criarGravura());
            }
        }

        // Renderiza os 3 slots de Mágicas e a Zona de Campo do Jogador
        boolean destacarMagica = (cartaSelecionadaMao instanceof CartaMagica magSel)
                && !"CAMPO".equalsIgnoreCase(magSel.getTipoMagica());
        boolean destacarCampo = (cartaSelecionadaMao instanceof CartaMagica magCampo)
                && "CAMPO".equalsIgnoreCase(magCampo.getTipoMagica());

        slotCampoJogador.getChildren().clear();
        marcarZona(slotCampoJogador, destacarCampo ? "zona-destaque" : null);
        if (duelo.getMagiaCampoJogador() != null) {
            slotCampoJogador.getChildren().add(criarMiniMagicaCampo(duelo.getMagiaCampoJogador(), 74, 108));
        } else {
            slotCampoJogador.getChildren().add(criarGravura());
        }

        for (int i = 0; i < 3; i++) {
            slotsMagicaJogador[i].getChildren().clear();
            CartaMagica magJog = duelo.getCampoMagicasJogador()[i];
            boolean slotLivreDestaque = (destacarMagica && magJog == null);

            marcarZona(slotsMagicaJogador[i], slotLivreDestaque ? "zona-destaque" : null);

            if (magJog != null) {
                slotsMagicaJogador[i].getChildren().add(criarMiniMagicaCampo(magJog, 64, 92));
            } else {
                slotsMagicaJogador[i].getChildren().add(criarGravura());
            }
        }

        renderizarMaoJogador();

        boolean podeBatalhar = duelo.podeEntrarEmBatalha();
        btnAtacar.setDisable(!podeBatalhar);
        btnAtacar.setOpacity(podeBatalhar ? 1.0 : 0.45);
        btnAtacar.setText(duelo.getTurnoAtual() == 1 ? "Turno 1\nSem Atk" : "⚔ BATTLE");

        if (duelo.isDueloEncerrado()) {
            atualizarTextoLog(duelo.verificarVencedor());
            btnFaseTurno.setText("FIM\nREJOGAR");
            if (!fimDueloExibido) {
                fimDueloExibido = true;
                fecharOverlayCemiterio();
                timerFimDuelo = new PauseTransition(Duration.millis(800));
                timerFimDuelo.setOnFinished(e -> exibirOverlayFimDuelo());
                timerFimDuelo.play();
            }
        } else if (indiceCartaMaoSelecionada != -1 && indiceCartaMaoSelecionada < duelo.getMaoJogador().size()) {
            Carta sel = duelo.getMaoJogador().get(indiceCartaMaoSelecionada);
            atualizarTextoLog(sel.getNome() + " → clique na zona destacada!");
            btnFaseTurno.setText("Turn " + duelo.getTurnoAtual() + "\nEnd");
        } else if (slotMonstroAtacanteSelecionado != -1 && duelo.getCampoMonstrosJogador()[slotMonstroAtacanteSelecionado] != null) {
            atualizarTextoLog("Atacante: " + duelo.getCampoMonstrosJogador()[slotMonstroAtacanteSelecionado].getNome()
                    + " → escolha o alvo!");
            btnFaseTurno.setText("Turn " + duelo.getTurnoAtual() + "\nEnd");
        } else {
            atualizarTextoLog(duelo.getUltimoEvento());
            btnFaseTurno.setText("Turn " + duelo.getTurnoAtual() + "\nEnd");
        }

        FadeTransition pulsoLog = new FadeTransition(Duration.millis(200), lblLogEvento);
        pulsoLog.setFromValue(0.55);
        pulsoLog.setToValue(1.0);
        pulsoLog.play();
    }

    /** Faz a carta voar do baralho até o lugar dela na mão. */
    private void animarCompra(CartaView carta, int ordem) {
        // A mão pode ter sido redesenhada antes de a tela estar pronta
        if (carta.getParent() != boxMaoJogador || getScene() == null) return;
        getScene().getRoot().applyCss();
        getScene().getRoot().layout();
        if (carta.getParent() != boxMaoJogador) return;
        cartasNaMaoVistas = duelo.getMaoJogador().size();

        Bounds deck = lblDeckJogadorQtd.localToScene(lblDeckJogadorQtd.getBoundsInLocal());
        Bounds destino = carta.localToScene(carta.getBoundsInLocal());

        TranslateTransition voo = new TranslateTransition(Duration.millis(480), carta);
        voo.setFromX(deck.getCenterX() - destino.getCenterX());
        voo.setFromY(deck.getCenterY() - destino.getCenterY());
        voo.setToX(0);
        voo.setToY(carta.getTranslateY());

        ScaleTransition crescer = new ScaleTransition(Duration.millis(480), carta);
        crescer.setFromX(0.55);
        crescer.setFromY(0.55);
        crescer.setToX(1);
        crescer.setToY(1);

        FadeTransition aparecer = new FadeTransition(Duration.millis(140), carta);
        aparecer.setFromValue(0);
        aparecer.setToValue(1);

        ParallelTransition compra = new ParallelTransition(voo, crescer, aparecer);
        compra.setDelay(Duration.millis(160 * ordem));
        compra.play();
    }

    private void renderizarMaoJogador() {
        double alturaCard = calcularAlturaCartaMao();
        double larguraCard = calcularLarguraCartaMao(alturaCard);
        ultimaAlturaCartaMao = alturaCard;

        boxMaoJogador.getChildren().clear();
        List<Carta> mao = duelo.getMaoJogador();
        for (int i = 0; i < mao.size(); i++) {
            final int indiceCarta = i;
            Carta carta = mao.get(i);
            CartaView cardMao = new CartaView(carta, null, larguraCard, alturaCard);
            cardMao.setAnimarHoverPadrao(false);

            boolean selecionada = (indiceCarta == indiceCartaMaoSelecionada);
            if (selecionada) {
                cardMao.setTranslateY(-16);
                cardMao.setViewOrder(-1.0);
                cardMao.setEffect(new DropShadow(22, Color.web("#ffd700")));
            }

            cardMao.setOnMouseEntered(e -> {
                cardMao.setScaleX(1.13);
                cardMao.setScaleY(1.13);
                cardMao.setTranslateY(selecionada ? -26 : -20);
                cardMao.setViewOrder(-2.0);
                painelInspetor.exibirCarta(carta);
            });

            cardMao.setOnMouseExited(e -> {
                cardMao.setScaleX(1.0);
                cardMao.setScaleY(1.0);
                cardMao.setTranslateY(selecionada ? -16 : 0);
                cardMao.setViewOrder(selecionada ? -1.0 : 0.0);
            });

            cardMao.setOnMouseClicked(e -> {
                e.consume();
                slotMonstroAtacanteSelecionado = -1;
                if (indiceCartaMaoSelecionada == indiceCarta) {
                    indiceCartaMaoSelecionada = -1;
                    ocultarBarraContexto();
                } else {
                    indiceCartaMaoSelecionada = indiceCarta;
                    modoInvocacaoSelecionado = Duelo.Posicao.ATAQUE;
                    painelInspetor.exibirCarta(carta);
                    exibirSeletorModoInvocacao(carta);
                }
                atualizarTela();
            });

            boxMaoJogador.getChildren().add(cardMao);

            if (i >= cartasNaMaoVistas) {
                final int ordem = i - cartasNaMaoVistas;
                cardMao.setOpacity(0);
                javafx.application.Platform.runLater(() -> animarCompra(cardMao, ordem));
            }
        }
        // Cartas jogadas diminuem a mão; a próxima compra volta a ser animada
        cartasNaMaoVistas = Math.min(cartasNaMaoVistas, mao.size());
    }

    private StackPane criarMiniMagicaCampo(CartaMagica magica, double largura, double altura) {
        StackPane wrapper = new StackPane();
        wrapper.setMouseTransparent(true);

        CartaView mini = new CartaView(magica, painelInspetor::exibirCarta, largura, altura);
        mini.setMouseTransparent(true);
        wrapper.getChildren().add(mini);

        if (magica.getBonusAtaque() > 0) {
            Label lblBuff = new Label("+" + magica.getBonusAtaque() + " ATK");
            lblBuff.setStyle(
                    "-fx-background-color: rgba(8, 28, 22, 0.94); -fx-text-fill: #68d391;" +
                            "-fx-font-size: 7.5px; -fx-font-weight: bold; -fx-padding: 1 4;" +
                            "-fx-border-color: #38a169; -fx-border-width: 1; -fx-border-radius: 4; -fx-background-radius: 4;"
            );
            StackPane.setAlignment(lblBuff, Pos.BOTTOM_CENTER);
            StackPane.setMargin(lblBuff, new Insets(0, 0, 2, 0));
            wrapper.getChildren().add(lblBuff);
        }
        return wrapper;
    }

    private StackPane criarMiniCartaCampo(CartaMonstro monstro, Duelo.Posicao posicao,
                                          int atkAtual, int defAtual, boolean jaAtacouNoTurno) {
        StackPane wrapper = new StackPane();
        wrapper.setMouseTransparent(true);

        CartaView miniCard = (posicao == Duelo.Posicao.DEFESA)
                ? new CartaView(monstro, painelInspetor::exibirCarta, 88, 128)
                : new CartaView(monstro, painelInspetor::exibirCarta, 96, 140);
        miniCard.setMouseTransparent(true);

        if (posicao == Duelo.Posicao.DEFESA) {
            miniCard.setRotate(90);
        }
        if (jaAtacouNoTurno) {
            miniCard.setOpacity(0.72);
        }

        wrapper.getChildren().add(miniCard);

        int bonusAtk = atkAtual - monstro.getAtaque();
        if (bonusAtk > 0) {
            Label lblBonus = new Label("▲ +" + bonusAtk + " ATK");
            lblBonus.setStyle(
                    "-fx-background-color: rgba(8, 28, 20, 0.94);" +
                            "-fx-text-fill: #68d391;" +
                            "-fx-font-size: 8px; -fx-font-weight: bold;" +
                            "-fx-padding: 1 5; -fx-border-color: #38a169; -fx-border-width: 1;" +
                            "-fx-border-radius: 4; -fx-background-radius: 4;"
            );
            StackPane.setAlignment(lblBonus, Pos.TOP_CENTER);
            StackPane.setMargin(lblBonus, new Insets(4, 0, 0, 0));
            wrapper.getChildren().add(lblBonus);
        }

        if (jaAtacouNoTurno) {
            Label lblAtacou = new Label("ATACOU");
            lblAtacou.setStyle(
                    "-fx-background-color: rgba(20, 14, 14, 0.88);" +
                            "-fx-text-fill: #cbd5e0;" +
                            "-fx-font-size: 8px; -fx-font-weight: bold;" +
                            "-fx-padding: 1 6; -fx-border-color: #718096; -fx-border-width: 1;" +
                            "-fx-border-radius: 4; -fx-background-radius: 4;"
            );
            StackPane.setAlignment(lblAtacou, Pos.CENTER);
            wrapper.getChildren().add(lblAtacou);
        }

        String corAtk = (bonusAtk > 0) ? "#68d391" : "#ffffff";
        String corBordaPlacar = (bonusAtk > 0) ? "#38a169" : "#d4af37";
        Label lblPlacar = new Label("ATK " + atkAtual + " / DEF " + defAtual);
        lblPlacar.setStyle(
                "-fx-background-color: rgba(8, 12, 20, 0.92);" +
                        "-fx-text-fill: " + corAtk + ";" +
                        "-fx-font-size: 9px; -fx-font-weight: bold;" +
                        "-fx-padding: 1 5; -fx-border-color: " + corBordaPlacar + "; -fx-border-width: 1;" +
                        "-fx-border-radius: 4; -fx-background-radius: 4;"
        );
        StackPane.setAlignment(lblPlacar, Pos.BOTTOM_CENTER);
        StackPane.setMargin(lblPlacar, new Insets(0, 0, 3, 0));

        wrapper.getChildren().add(lblPlacar);
        return wrapper;
    }

    // =========================================================================
    // EFEITOS VISUAIS DE INVOCAÇÃO, ATAQUE, DANO E POPUPS FLUTUANTES
    // =========================================================================

    private void animarInvocacao(StackPane slotAlvo, String corBrilhoHex, String textoBadge) {
        DropShadow aura = new DropShadow(34, Color.web(corBrilhoHex));
        slotAlvo.setEffect(aura);

        // A carta cai sobre a zona
        Node carta = slotAlvo.getChildren().isEmpty() ? slotAlvo : slotAlvo.getChildren().get(0);
        ScaleTransition queda = new ScaleTransition(Duration.millis(300), carta);
        queda.setFromX(2.0);
        queda.setFromY(2.0);
        queda.setToX(1.0);
        queda.setToY(1.0);
        queda.setInterpolator(javafx.animation.Interpolator.EASE_IN);

        // Ao tocar a mesa, um anel de luz se espalha
        Circle onda = new Circle(40, Color.TRANSPARENT);
        onda.setStroke(Color.web(corBrilhoHex));
        onda.setStrokeWidth(6);
        onda.setManaged(false);
        onda.setMouseTransparent(true);
        onda.setCenterX(slotAlvo.getPrefWidth() / 2);
        onda.setCenterY(slotAlvo.getPrefHeight() / 2);
        onda.setVisible(false);
        slotAlvo.getChildren().add(onda);

        queda.setOnFinished(e -> {
            onda.setVisible(true);
            ScaleTransition expandir = new ScaleTransition(Duration.millis(420), onda);
            expandir.setFromX(0.4);
            expandir.setFromY(0.4);
            expandir.setToX(3.2);
            expandir.setToY(3.2);
            FadeTransition sumir = new FadeTransition(Duration.millis(420), onda);
            sumir.setFromValue(1);
            sumir.setToValue(0);
            ParallelTransition impacto = new ParallelTransition(expandir, sumir);
            impacto.setOnFinished(f -> {
                slotAlvo.getChildren().remove(onda);
                slotAlvo.setEffect(null);
            });
            impacto.play();
        });
        queda.play();

        mostrarPopupFlutuante(slotAlvo, textoBadge, corBrilhoHex);
    }

    private void animarAtaqueCompleto(Node atacante, Node alvo, boolean alvoDestruido,
                                      boolean atacanteDestruido, Runnable noImpacto) {
        Node mesa = atacante.getParent();
        Point2D origem = mesa.sceneToLocal(centroNaJanela(atacante), true);
        Point2D destino = mesa.sceneToLocal(centroNaJanela(alvo), true);
        Point2D caminho = destino.subtract(origem).multiply(0.8);
        atacante.setViewOrder(-1);

        // 1) recua para pegar impulso
        TranslateTransition recuo = new TranslateTransition(Duration.millis(170), atacante);
        recuo.setToX(-caminho.getX() * 0.12);
        recuo.setToY(-caminho.getY() * 0.12);

        // 2) avança até o alvo, acelerando
        TranslateTransition investida = new TranslateTransition(Duration.millis(150), atacante);
        investida.setToX(caminho.getX());
        investida.setToY(caminho.getY());
        investida.setInterpolator(javafx.animation.Interpolator.EASE_IN);

        javafx.animation.SequentialTransition ataque = new javafx.animation.SequentialTransition(recuo, investida);
        ataque.setOnFinished(e -> {
            explodir(alvo, alvoDestruido ? 60 : 30);
            tremerMesa(mesa);
            mostrarPopupFlutuante(alvo, alvoDestruido ? "💥 DESTRUÍDO!" : "⚔ IMPACTO!",
                    alvoDestruido ? "#ff6b6b" : "#fbd38d");
            if (atacanteDestruido) {
                explodir(atacante, 45);
                mostrarPopupFlutuante(atacante, "💥 DESTRUÍDO!", "#ff6b6b");
            }
            noImpacto.run();

            // 3) volta para a zona
            TranslateTransition volta = new TranslateTransition(Duration.millis(240), atacante);
            volta.setToX(0);
            volta.setToY(0);
            volta.setOnFinished(f -> atacante.setViewOrder(0));
            volta.play();
        });
        ataque.play();
    }

    private Point2D centroNaJanela(Node no) {
        Bounds b = no.localToScene(no.getBoundsInLocal(), true);
        return new Point2D(b.getCenterX(), b.getCenterY());
    }

    private void tremerMesa(Node mesa) {
        TranslateTransition tremor = new TranslateTransition(Duration.millis(45), mesa);
        tremor.setFromX(-14);
        tremor.setToX(14);
        tremor.setAutoReverse(true);
        tremor.setCycleCount(7);
        tremor.setOnFinished(e -> mesa.setTranslateX(0));
        tremor.play();
    }

    /** Clarão e faíscas que se espalham a partir do alvo. */
    private void explodir(Node alvo, int quantidade) {
        Point2D centro = palcoArena.sceneToLocal(centroNaJanela(alvo));
        javafx.scene.Group efeito = new javafx.scene.Group();
        efeito.setManaged(false);
        efeito.setMouseTransparent(true);
        efeito.setBlendMode(javafx.scene.effect.BlendMode.ADD);
        ParallelTransition explosao = new ParallelTransition();

        Circle clarao = new Circle(centro.getX(), centro.getY(), 30, Color.web("#ffe9a8"));
        efeito.getChildren().add(clarao);
        ScaleTransition abrir = new ScaleTransition(Duration.millis(260), clarao);
        abrir.setToX(3.5);
        abrir.setToY(3.5);
        FadeTransition apagar = new FadeTransition(Duration.millis(260), clarao);
        apagar.setToValue(0);
        explosao.getChildren().addAll(abrir, apagar);

        String[] cores = {"#ffd54a", "#ff8a1f", "#ff4d2e", "#ffffff"};
        java.util.Random sorteio = new java.util.Random();
        for (int i = 0; i < quantidade; i++) {
            Circle faisca = new Circle(centro.getX(), centro.getY(), 2 + sorteio.nextDouble() * 4,
                    Color.web(cores[sorteio.nextInt(cores.length)]));
            efeito.getChildren().add(faisca);

            double angulo = sorteio.nextDouble() * Math.PI * 2;
            double distancia = 50 + sorteio.nextDouble() * 170;
            Duration tempo = Duration.millis(400 + sorteio.nextInt(400));

            TranslateTransition voar = new TranslateTransition(tempo, faisca);
            voar.setByX(Math.cos(angulo) * distancia);
            voar.setByY(Math.sin(angulo) * distancia + 30);
            voar.setInterpolator(javafx.animation.Interpolator.EASE_OUT);
            FadeTransition sumir = new FadeTransition(tempo, faisca);
            sumir.setFromValue(1);
            sumir.setToValue(0);
            explosao.getChildren().addAll(voar, sumir);
        }

        palcoArena.getChildren().add(efeito);
        explosao.setOnFinished(e -> palcoArena.getChildren().remove(efeito));
        explosao.play();
    }

    private void animarDanoPlacar(VBox caixaHud, String corOriginal) {
        caixaHud.setStyle(
                "-fx-background-color: rgba(120, 18, 18, 0.95);" +
                        "-fx-border-color: #ff4d4d;" +
                        "-fx-border-width: 2.5;" +
                        "-fx-border-radius: 8; -fx-background-radius: 8;"
        );

        TranslateTransition tremor = new TranslateTransition(Duration.millis(50), caixaHud);
        tremor.setByX(9);
        tremor.setAutoReverse(true);
        tremor.setCycleCount(4);
        tremor.setOnFinished(e -> caixaHud.setStyle(
                "-fx-background-color: rgba(11, 18, 28, 0.92);" +
                        "-fx-border-color: " + corOriginal + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 8; -fx-background-radius: 8;"
        ));
        tremor.play();
    }

    private void mostrarPopupFlutuante(Node alvo, String texto, String corTextoHex) {
        if (alvo == null || alvo.getScene() == null) return;

        Label popup = new Label(texto);
        popup.setMouseTransparent(true);
        popup.setManaged(false);
        popup.setStyle(
                "-fx-background-color: rgba(8, 12, 20, 0.92);" +
                        "-fx-text-fill: " + corTextoHex + ";" +
                        "-fx-font-size: 14px; -fx-font-weight: bold;" +
                        "-fx-padding: 4 12;" +
                        "-fx-border-color: " + corTextoHex + ";" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 12; -fx-background-radius: 12;"
        );
        popup.setEffect(new DropShadow(14, Color.BLACK));

        Bounds boundsCena = alvo.localToScene(alvo.getBoundsInLocal(), true);
        Bounds boundsPalco = palcoArena.sceneToLocal(boundsCena);

        double x = boundsPalco.getMinX() + (boundsPalco.getWidth() / 2.0) - 52;
        double y = boundsPalco.getMinY() + (boundsPalco.getHeight() / 2.0) - 16;
        popup.relocate(x, y);

        palcoArena.getChildren().add(popup);

        TranslateTransition subir = new TranslateTransition(Duration.millis(950), popup);
        subir.setByY(-46);

        ScaleTransition pop = new ScaleTransition(Duration.millis(220), popup);
        pop.setFromX(0.65);
        pop.setFromY(0.65);
        pop.setToX(1.12);
        pop.setToY(1.12);

        FadeTransition sumir = new FadeTransition(Duration.millis(950), popup);
        sumir.setFromValue(1.0);
        sumir.setToValue(0.0);

        ParallelTransition animacao = new ParallelTransition(subir, pop, sumir);
        animacao.setOnFinished(e -> palcoArena.getChildren().remove(popup));
        animacao.play();
    }
}