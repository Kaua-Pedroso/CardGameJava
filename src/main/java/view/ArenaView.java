package view;

import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.PerspectiveCamera;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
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
    private final Duelo duelo;
    private final List<Carta> cartasCatalogo;
    private final PainelInspetor painelInspetor;

    private final Label lblLpCpu;
    private final ProgressBar barraLpCpu;
    private final HBox boxMaoCpu;

    private final StackPane[] slotsMonstroCpu = new StackPane[3];
    private final StackPane[] slotsMagicaCpu = new StackPane[3];
    private final StackPane slotCampoCpu;
    private final Label lblGyCpu;

    private final StackPane[] slotsMonstroJogador = new StackPane[3];
    private final StackPane[] slotsMagicaJogador = new StackPane[3];
    private final StackPane slotCampoJogador;
    private final Label lblGyJogador;

    private final Label lblDeckJogadorQtd;
    private final Label lblLogEvento;
    private final HBox barraAcoesContexto;
    private final Button btnFaseTurno;
    private final Button btnAtacar;

    private final Label lblLpJogador;
    private final ProgressBar barraLpJogador;
    private final HBox boxMaoJogador;

    // Estado de seleção interativa do jogador
    private int indiceCartaMaoSelecionada = -1;
    private Duelo.Posicao modoInvocacaoSelecionado = Duelo.Posicao.ATAQUE;
    private int slotMonstroAtacanteSelecionado = -1;

    public ArenaView(List<Carta> cartasCatalogo, Runnable aoVoltarCatalogo) {
        this.cartasCatalogo = cartasCatalogo;
        this.duelo = new Duelo();
        this.painelInspetor = new PainelInspetor();

        setStyle("-fx-background-color: #070b10;");
        setLeft(painelInspetor);

        // =====================================================================
        // CAMADA 1 (FUNDO): PALCO E TABULEIRO 2.5D RESPONSIVO EM SUBSCENE
        // =====================================================================
        StackPane palcoArena = new StackPane();
        palcoArena.setStyle("-fx-background-color: radial-gradient(center 50% 45%, radius 75%, #233d33 0%, #111f26 55%, #070b10 100%);");

        VBox tabuleiro25D = new VBox(12);
        tabuleiro25D.setAlignment(Pos.CENTER);
        tabuleiro25D.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        tabuleiro25D.setPickOnBounds(false);
        tabuleiro25D.setPadding(new Insets(20, 32, 20, 32));
        tabuleiro25D.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #2c3b33, #1e2b27 48%, #25303d 52%, #18222e);" +
                        "-fx-border-color: #d4af37;" +
                        "-fx-border-width: 3;" +
                        "-fx-border-radius: 18;" +
                        "-fx-background-radius: 18;"
        );
        tabuleiro25D.setEffect(new DropShadow(32, Color.BLACK));
        tabuleiro25D.setRotationAxis(Rotate.X_AXIS);
        tabuleiro25D.setRotate(-24);

        // --- Fileira de Mágicas/Armadilhas da CPU (3 slots centrais) ---
        for (int i = 0; i < 3; i++) {
            slotsMagicaCpu[i] = criarZonaCampo("SPELL / TRAP", 122, 118, "rgba(212, 175, 55, 0.45)");
        }
        lblGyCpu = new Label("GY\n0");
        HBox fileiraMagicasCpu = new HBox(16,
                criarZonaCampo("DECK CPU", 122, 118, "#d4af37"),
                slotsMagicaCpu[0],
                slotsMagicaCpu[1],
                slotsMagicaCpu[2],
                criarCemiterio(lblGyCpu)
        );
        fileiraMagicasCpu.setAlignment(Pos.CENTER);
        fileiraMagicasCpu.setPickOnBounds(false);

        // --- Fileira de Monstros da CPU (3 slots interativos) ---
        for (int i = 0; i < 3; i++) {
            final int slotIdx = i;
            slotsMonstroCpu[i] = criarZonaCampo("MONSTRO CPU " + (i + 1), 134, 166, "rgba(245, 101, 101, 0.65)");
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
        HBox fileiraMonstrosCpu = new HBox(16,
                criarZonaCampo("EXTRA", 122, 166, "rgba(212, 175, 55, 0.35)"),
                slotsMonstroCpu[0],
                slotsMonstroCpu[1],
                slotsMonstroCpu[2],
                criarZonaCampo("BANIDAS", 122, 166, "rgba(212, 175, 55, 0.35)")
        );
        fileiraMonstrosCpu.setAlignment(Pos.CENTER);
        fileiraMonstrosCpu.setPickOnBounds(false);

        // --- Linha Central Luminosa ---
        Line linhaDivisoria = new Line(0, 0, 740, 0);
        linhaDivisoria.setStroke(Color.web("#f6e05e", 0.75));
        linhaDivisoria.setStrokeWidth(2.5);
        linhaDivisoria.setMouseTransparent(true);

        // --- Fileira de Monstros do Jogador (3 slots interativos) ---
        slotCampoJogador = criarZonaCampo("CAMPO", 122, 166, "rgba(79, 209, 197, 0.5)");
        slotCampoJogador.setOnMouseClicked(e -> {
            e.consume();
            clicarZonaCampoJogador();
        });

        for (int i = 0; i < 3; i++) {
            final int slotIdx = i;
            slotsMonstroJogador[i] = criarZonaCampo("MONSTRO " + (i + 1), 134, 166, "rgba(79, 209, 255, 0.7)");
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
        HBox fileiraMonstrosJogador = new HBox(16,
                slotCampoJogador,
                slotsMonstroJogador[0],
                slotsMonstroJogador[1],
                slotsMonstroJogador[2],
                criarCemiterio(lblGyJogador)
        );
        fileiraMonstrosJogador.setAlignment(Pos.CENTER);
        fileiraMonstrosJogador.setPickOnBounds(false);

        // --- Fileira de Mágicas/Armadilhas do Jogador (3 slots interativos) ---
        for (int i = 0; i < 3; i++) {
            final int slotIdx = i;
            slotsMagicaJogador[i] = criarZonaCampo("SPELL / TRAP " + (i + 1), 122, 118, "rgba(79, 209, 197, 0.55)");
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
        slotCampoCpu = criarZonaCampo("EXTRA", 122, 118, "rgba(212, 175, 55, 0.35)");

        HBox fileiraMagicasJogador = new HBox(16,
                slotCampoCpu,
                slotsMagicaJogador[0],
                slotsMagicaJogador[1],
                slotsMagicaJogador[2],
                criarZonaCampo("DECK", 122, 118, "#d4af37")
        );
        fileiraMagicasJogador.setAlignment(Pos.CENTER);
        fileiraMagicasJogador.setPickOnBounds(false);

        tabuleiro25D.getChildren().addAll(
                fileiraMagicasCpu,
                fileiraMonstrosCpu,
                linhaDivisoria,
                fileiraMonstrosJogador,
                fileiraMagicasJogador
        );

        // SubScene com depthBuffer=false para picking exato nos nós 2.5D rotacionados
        StackPane container3D = new StackPane(tabuleiro25D);
        container3D.setPickOnBounds(false);
        container3D.setStyle("-fx-background-color: transparent;");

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

        var escalaResponsiva = Bindings.createDoubleBinding(() -> {
            double sx = (palcoArena.getWidth() - 180) / 860.0;
            double sy = (palcoArena.getHeight() - 250) / 680.0;
            return Math.max(0.68, Math.min(1.28, Math.min(sx, sy)));
        }, palcoArena.widthProperty(), palcoArena.heightProperty());

        tabuleiro25D.scaleXProperty().bind(escalaResponsiva);
        tabuleiro25D.scaleYProperty().bind(escalaResponsiva);
        tabuleiro25D.translateYProperty().bind(palcoArena.heightProperty().multiply(-0.065));

        // =====================================================================
        // CAMADA 2 (HUD FLUTUANTE EM 2D SOBRE A ARENA)
        // =====================================================================
        BorderPane camadaHud = new BorderPane();
        camadaHud.setPickOnBounds(false);
        camadaHud.setPadding(new Insets(12, 18, 10, 18));

        barraAcoesContexto = new HBox(10);
        barraAcoesContexto.setAlignment(Pos.CENTER);
        barraAcoesContexto.setVisible(false);
        barraAcoesContexto.setManaged(false);

        lblLogEvento = new Label("Selecione uma carta da mão e clique na zona onde deseja invocá-la!");
        lblLogEvento.setWrapText(true);
        lblLogEvento.setAlignment(Pos.CENTER);
        lblLogEvento.setMaxWidth(640);
        lblLogEvento.setStyle(
                "-fx-background-color: rgba(10, 16, 24, 0.92);" +
                        "-fx-text-fill: #f6e05e; -fx-font-size: 12px; -fx-font-weight: bold;" +
                        "-fx-padding: 6 16; -fx-border-color: #b7791f; -fx-border-radius: 14; -fx-background-radius: 14;"
        );

        // --- TOPO ---
        Button btnVoltar = new Button("← Catálogo");
        btnVoltar.setStyle("-fx-background-color: rgba(15, 23, 42, 0.88); -fx-text-fill: #e2e8f0; " +
                "-fx-border-color: #4a5568; -fx-border-radius: 6; -fx-background-radius: 6; " +
                "-fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 7 14;");
        btnVoltar.setOnAction(e -> aoVoltarCatalogo.run());

        boxMaoCpu = new HBox(6);
        boxMaoCpu.setAlignment(Pos.CENTER);

        lblLpCpu = new Label("4000");
        lblLpCpu.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 24px; -fx-font-weight: bold;");

        barraLpCpu = new ProgressBar(1.0);
        barraLpCpu.setPrefWidth(165);
        barraLpCpu.setPrefHeight(9);
        barraLpCpu.setStyle("-fx-accent: #f56565;");

        VBox hudCpu = criarCaixaHudDuelista("CPU • DUELISTA IA", lblLpCpu, barraLpCpu, "#e53e3e");

        HBox topoHud = new HBox(14, btnVoltar, criarEspaco(), boxMaoCpu, criarEspaco(), hudCpu);
        topoHud.setAlignment(Pos.TOP_CENTER);
        topoHud.setFillHeight(false);
        topoHud.setPickOnBounds(false);
        camadaHud.setTop(topoHud);

        // --- DIREITA: Orbe Dourado de Turno/Fase + Botão de Ataque ---
        btnFaseTurno = new Button("Turn 1\nEnd");
        btnFaseTurno.setPrefSize(102, 102);
        btnFaseTurno.setStyle(
                "-fx-background-color: radial-gradient(center 45% 40%, radius 65%, #fefcbf 0%, #ecc94b 45%, #975a16 100%);" +
                        "-fx-background-radius: 60; -fx-border-radius: 60;" +
                        "-fx-border-color: #fffaf0; -fx-border-width: 3;" +
                        "-fx-text-fill: #1a202c; -fx-font-weight: bold; -fx-font-size: 14px; -fx-cursor: hand;"
        );
        btnFaseTurno.setEffect(new DropShadow(18, Color.web("#ecc94b", 0.6)));
        btnFaseTurno.setOnAction(e -> {
            indiceCartaMaoSelecionada = -1;
            slotMonstroAtacanteSelecionado = -1;
            ocultarBarraContexto();
            if (duelo.isDueloEncerrado()) {
                duelo.iniciarDuelo(cartasCatalogo);
                atualizarTela();
            } else {
                duelo.encerrarTurnoJogador();
                atualizarTela();
            }
        });

        btnAtacar = new Button("⚔ BATTLE");
        btnAtacar.setPrefWidth(106);
        btnAtacar.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #f56565, #9b2c2c);" +
                        "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px;" +
                        "-fx-padding: 10 10; -fx-background-radius: 20; -fx-border-radius: 20;" +
                        "-fx-border-color: #feb2b2; -fx-border-width: 1.5; -fx-cursor: hand;"
        );
        btnAtacar.setEffect(new DropShadow(14, Color.web("#e53e3e", 0.7)));
        btnAtacar.setOnAction(e -> {
            if (slotMonstroAtacanteSelecionado != -1 && duelo.contarMonstrosCpu() == 0) {
                int s = slotMonstroAtacanteSelecionado;
                slotMonstroAtacanteSelecionado = -1;
                ocultarBarraContexto();
                if (duelo.atacarComSlot(s, -1)) {
                    atualizarTela();
                    animarAtaque(slotsMonstroJogador[s], slotsMonstroCpu[1], -45);
                }
            } else {
                for (int i = 0; i < 3; i++) {
                    if (duelo.getCampoMonstrosJogador()[i] != null
                            && duelo.getPosicoesJogador()[i] == Duelo.Posicao.ATAQUE
                            && !duelo.getMonstroAtacouJogador()[i]) {
                        slotMonstroAtacanteSelecionado = i;
                        if (duelo.contarMonstrosCpu() == 0) {
                            slotMonstroAtacanteSelecionado = -1;
                            ocultarBarraContexto();
                            if (duelo.atacarComSlot(i, -1)) {
                                atualizarTela();
                                animarAtaque(slotsMonstroJogador[i], slotsMonstroCpu[1], -45);
                            }
                        } else {
                            atualizarTela();
                        }
                        break;
                    }
                }
            }
        });

        VBox colunaDireita = new VBox(14, btnFaseTurno, btnAtacar);
        colunaDireita.setAlignment(Pos.CENTER);
        colunaDireita.setPickOnBounds(false);
        camadaHud.setRight(colunaDireita);

        // --- BASE: Placar LP Jogador + Barra Contextual + Mão Flutuante + Deck ---
        lblLpJogador = new Label("4000");
        lblLpJogador.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 24px; -fx-font-weight: bold;");

        barraLpJogador = new ProgressBar(1.0);
        barraLpJogador.setPrefWidth(165);
        barraLpJogador.setPrefHeight(9);
        barraLpJogador.setStyle("-fx-accent: #4299e1;");

        VBox hudJogador = criarCaixaHudDuelista("Kaua • DUELISTA", lblLpJogador, barraLpJogador, "#3182ce");

        boxMaoJogador = new HBox(8);
        boxMaoJogador.setAlignment(Pos.BOTTOM_CENTER);
        boxMaoJogador.setPickOnBounds(false);

        VBox centroInferior = new VBox(6, barraAcoesContexto, lblLogEvento, boxMaoJogador);
        centroInferior.setAlignment(Pos.BOTTOM_CENTER);
        centroInferior.setPickOnBounds(false);

        lblDeckJogadorQtd = new Label("BARALHO\n0");
        StackPane monteDeckVisual = criarMonteDeckInclinado(lblDeckJogadorQtd, -12);

        HBox baseHud = new HBox(12, hudJogador, criarEspaco(), centroInferior, criarEspaco(), monteDeckVisual);
        baseHud.setAlignment(Pos.BOTTOM_CENTER);
        baseHud.setFillHeight(false);
        baseHud.setPickOnBounds(false);
        camadaHud.setBottom(baseHud);

        palcoArena.getChildren().addAll(subSceneTabuleiro, camadaHud);
        setCenter(palcoArena);

        duelo.iniciarDuelo(cartasCatalogo);
        atualizarTela();
    }

    // =========================================================================
    // INTERAÇÃO COM OS SLOTS DO TABULEIRO 3x3
    // =========================================================================

    private void clicarSlotMonstroJogador(int slot, boolean emDefesaPorBotaoDireito) {
        if (duelo.isDueloEncerrado()) return;

        // Caso 1: Há uma carta selecionada na mão -> coloca IMEDIATAMENTE neste slot!
        if (indiceCartaMaoSelecionada != -1 && indiceCartaMaoSelecionada < duelo.getMaoJogador().size()) {
            Carta carta = duelo.getMaoJogador().get(indiceCartaMaoSelecionada);
            if (carta instanceof CartaMonstro) {
                Duelo.Posicao posicaoFinal = emDefesaPorBotaoDireito ? Duelo.Posicao.DEFESA : modoInvocacaoSelecionado;
                int idx = indiceCartaMaoSelecionada;
                indiceCartaMaoSelecionada = -1;
                ocultarBarraContexto();
                duelo.invocarMonstroNoSlot(idx, slot, posicaoFinal);
                atualizarTela();
            } else {
                lblLogEvento.setText("Esta carta é uma Mágica! Clique em uma das 3 Zonas SPELL / TRAP (ou CAMPO).");
            }
            return;
        }

        // Caso 2: Clicou em um monstro já presente no campo -> seleciona para atacar ou girar posição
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
                indiceCartaMaoSelecionada = -1;
                ocultarBarraContexto();
                duelo.ativarMagicaNoSlot(idx, slot, false);
                atualizarTela();
            } else {
                lblLogEvento.setText("Esta carta é um Monstro! Clique em uma das 3 Zonas de Monstro destacadas em dourado.");
            }
        }
    }

    private void clicarZonaCampoJogador() {
        if (duelo.isDueloEncerrado()) return;
        if (indiceCartaMaoSelecionada != -1 && indiceCartaMaoSelecionada < duelo.getMaoJogador().size()) {
            int idx = indiceCartaMaoSelecionada;
            indiceCartaMaoSelecionada = -1;
            ocultarBarraContexto();
            duelo.ativarMagicaNoSlot(idx, -1, true);
            atualizarTela();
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
            if (duelo.atacarComSlot(atacante, slotCpu)) {
                atualizarTela();
                animarAtaque(slotsMonstroJogador[atacante], slotsMonstroCpu[slotCpu], -45);
            }
        }
    }

    private void exibirSeletorModoInvocacao(Carta carta) {
        barraAcoesContexto.getChildren().clear();
        if (!(carta instanceof CartaMonstro)) {
            ocultarBarraContexto();
            return;
        }

        boolean isAtaque = (modoInvocacaoSelecionado == Duelo.Posicao.ATAQUE);

        Button btnModoAtk = new Button(isAtaque ? "⚔ MODO ATAQUE ✓" : "⚔ MODO ATAQUE");
        btnModoAtk.setStyle(
                "-fx-background-color: " + (isAtaque ? "#c53030" : "#2d3748") + ";" +
                        "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11px;" +
                        "-fx-padding: 5 12; -fx-background-radius: 12; -fx-cursor: hand;" +
                        (isAtaque ? "-fx-border-color: #feb2b2; -fx-border-radius: 12;" : "")
        );
        btnModoAtk.setOnAction(e -> {
            modoInvocacaoSelecionado = Duelo.Posicao.ATAQUE;
            exibirSeletorModoInvocacao(carta);
            atualizarTela();
        });

        Button btnModoDef = new Button(!isAtaque ? "🛡 MODO DEFESA ✓" : "🛡 MODO DEFESA");
        btnModoDef.setStyle(
                "-fx-background-color: " + (!isAtaque ? "#2b6cb0" : "#2d3748") + ";" +
                        "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11px;" +
                        "-fx-padding: 5 12; -fx-background-radius: 12; -fx-cursor: hand;" +
                        (!isAtaque ? "-fx-border-color: #90cdf4; -fx-border-radius: 12;" : "")
        );
        btnModoDef.setOnAction(e -> {
            modoInvocacaoSelecionado = Duelo.Posicao.DEFESA;
            exibirSeletorModoInvocacao(carta);
            atualizarTela();
        });

        Button btnCancelar = new Button("✕");
        btnCancelar.setStyle("-fx-background-color: #1a202c; -fx-text-fill: #cbd5e0; -fx-font-weight: bold; " +
                "-fx-padding: 5 10; -fx-background-radius: 12; -fx-cursor: hand;");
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

        Button btnGirarPosicao = new Button("↻ MUDAR POSIÇÃO (" + duelo.getPosicoesJogador()[slot] + ")");
        btnGirarPosicao.setStyle("-fx-background-color: #2c5282; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-padding: 5 14; -fx-background-radius: 12; -fx-cursor: hand;");
        btnGirarPosicao.setOnAction(e -> {
            slotMonstroAtacanteSelecionado = -1;
            ocultarBarraContexto();
            duelo.alternarPosicaoSlot(slot);
            atualizarTela();
        });

        barraAcoesContexto.getChildren().add(btnGirarPosicao);

        if (duelo.getTurnoAtual() > 1
                && duelo.getPosicoesJogador()[slot] == Duelo.Posicao.ATAQUE
                && !duelo.getMonstroAtacouJogador()[slot]
                && duelo.contarMonstrosCpu() == 0) {
            Button btnAtaqueDireto = new Button("⚔ ATAQUE DIRETO (" + duelo.getAtaqueTotalJogador(slot) + ")");
            btnAtaqueDireto.setStyle("-fx-background-color: #e53e3e; -fx-text-fill: white; -fx-font-weight: bold; " +
                    "-fx-padding: 5 14; -fx-background-radius: 12; -fx-cursor: hand;");
            btnAtaqueDireto.setOnAction(e -> {
                slotMonstroAtacanteSelecionado = -1;
                ocultarBarraContexto();
                if (duelo.atacarComSlot(slot, -1)) {
                    atualizarTela();
                    animarAtaque(slotsMonstroJogador[slot], slotsMonstroCpu[1], -45);
                }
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

    // =========================================================================
    // RENDERIZAÇÃO DE ZONAS E HUD
    // =========================================================================

    private StackPane criarZonaCampo(String texto, double largura, double altura, String corBorda) {
        StackPane slot = new StackPane();
        slot.setPrefSize(largura, altura);
        slot.setMaxSize(largura, altura);
        slot.setStyle(
                "-fx-background-color: rgba(10, 16, 24, 0.68);" +
                        "-fx-border-color: " + corBorda + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 8; -fx-background-radius: 8; -fx-cursor: hand;"
        );
        Label lbl = new Label(texto);
        lbl.setWrapText(true);
        lbl.setAlignment(Pos.CENTER);
        lbl.setMouseTransparent(true);
        lbl.setStyle("-fx-text-fill: rgba(226, 232, 240, 0.38); -fx-font-size: 9px; -fx-font-weight: bold;");
        slot.getChildren().add(lbl);
        return slot;
    }

    private StackPane criarCemiterio(Label lblGy) {
        StackPane gy = new StackPane();
        gy.setPrefSize(96, 96);
        gy.setMaxSize(96, 96);
        Circle anel = new Circle(40);
        anel.setFill(Color.web("#0b1118", 0.82));
        anel.setStroke(Color.web("#9f7aea", 0.85));
        anel.setStrokeWidth(2.5);

        lblGy.setAlignment(Pos.CENTER);
        lblGy.setStyle("-fx-text-fill: #d6bcfa; -fx-font-size: 11px; -fx-font-weight: bold;");
        gy.getChildren().addAll(anel, lblGy);
        return gy;
    }

    private VBox criarCaixaHudDuelista(String nome, Label lblLp, ProgressBar barra, String corDestaque) {
        Label lblNome = new Label(nome);
        lblNome.setStyle("-fx-text-fill: #cbd5e0; -fx-font-size: 11px; -fx-font-weight: bold;");

        Label tagLp = new Label("LP");
        tagLp.setStyle("-fx-text-fill: #f6e05e; -fx-font-size: 14px; -fx-font-weight: bold;");

        HBox linhaValor = new HBox(6, tagLp, lblLp);
        linhaValor.setAlignment(Pos.BASELINE_LEFT);

        VBox box = new VBox(3, lblNome, barra, linhaValor);
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        box.setPadding(new Insets(8, 14, 8, 14));
        box.setStyle(
                "-fx-background-color: rgba(11, 18, 28, 0.92);" +
                        "-fx-border-color: " + corDestaque + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 8; -fx-background-radius: 8;"
        );
        box.setEffect(new DropShadow(12, Color.BLACK));
        return box;
    }

    private StackPane criarMonteDeckInclinado(Label lblContagem, double angulo) {
        StackPane monte = new StackPane();
        monte.setPrefSize(96, 116);
        monte.setMaxSize(96, 116);
        monte.setRotate(angulo);
        monte.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #4a2016, #1a0b07);" +
                        "-fx-border-color: #d69e2e; -fx-border-width: 2;" +
                        "-fx-border-radius: 6; -fx-background-radius: 6;"
        );
        monte.setEffect(new DropShadow(14, Color.BLACK));

        lblContagem.setAlignment(Pos.CENTER);
        lblContagem.setStyle("-fx-text-fill: #fefcbf; -fx-font-size: 11px; -fx-font-weight: bold;");
        monte.getChildren().add(lblContagem);
        return monte;
    }

    private Region criarEspaco() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    private void atualizarTela() {
        lblLpJogador.setText(String.valueOf(duelo.getLpJogador()));
        barraLpJogador.setProgress(duelo.getLpJogador() / 4000.0);

        lblLpCpu.setText(String.valueOf(duelo.getLpCpu()));
        barraLpCpu.setProgress(duelo.getLpCpu() / 4000.0);

        lblDeckJogadorQtd.setText("BARALHO\n" + duelo.getBaralho().size());
        lblGyJogador.setText("GY\n" + duelo.getCemiterioJogador().size());
        lblGyCpu.setText("GY\n" + duelo.getCemiterioCpu().size());

        // Mão da CPU
        boxMaoCpu.getChildren().clear();
        for (int i = 0; i < duelo.getMaoCpu().size(); i++) {
            StackPane versoCarta = new StackPane();
            versoCarta.setPrefSize(40, 56);
            versoCarta.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, #4a2016, #1a0b07);" +
                            "-fx-border-color: #d69e2e; -fx-border-width: 1.5; -fx-border-radius: 4; -fx-background-radius: 4;"
            );
            Label simbolo = new Label("✦");
            simbolo.setStyle("-fx-text-fill: #f6e05e; -fx-font-size: 13px;");
            versoCarta.getChildren().add(simbolo);
            boxMaoCpu.getChildren().add(versoCarta);
        }

        Carta cartaSelecionadaMao = (indiceCartaMaoSelecionada >= 0 && indiceCartaMaoSelecionada < duelo.getMaoJogador().size())
                ? duelo.getMaoJogador().get(indiceCartaMaoSelecionada) : null;

        // Renderiza os 3 slots de Monstros da CPU
        for (int i = 0; i < 3; i++) {
            slotsMonstroCpu[i].getChildren().clear();
            CartaMonstro mCpu = duelo.getCampoMonstrosCpu()[i];
            boolean alvoValido = (slotMonstroAtacanteSelecionado != -1 && mCpu != null);
            String borda = alvoValido ? "#ffd700" : "rgba(245, 101, 101, 0.65)";
            slotsMonstroCpu[i].setStyle(
                    "-fx-background-color: rgba(10, 16, 24, 0.72); -fx-border-color: " + borda + ";" +
                            "-fx-border-width: " + (alvoValido ? "3" : "2") + "; -fx-border-radius: 8; -fx-background-radius: 8; -fx-cursor: hand;"
            );

            if (mCpu != null) {
                slotsMonstroCpu[i].getChildren().add(criarMiniCartaCampo(
                        mCpu,
                        duelo.getPosicoesCpu()[i],
                        duelo.getAtaqueTotalCpu(i),
                        mCpu.getDefesa()
                ));
            } else {
                Label lbl = new Label("MONSTRO CPU " + (i + 1));
                lbl.setMouseTransparent(true);
                lbl.setStyle("-fx-text-fill: rgba(255,255,255,0.32); -fx-font-size: 9px; -fx-font-weight: bold;");
                slotsMonstroCpu[i].getChildren().add(lbl);
            }
        }

        // Renderiza os 3 slots de Mágicas da CPU
        for (int i = 0; i < 3; i++) {
            slotsMagicaCpu[i].getChildren().clear();
            CartaMagica magCpu = duelo.getCampoMagicasCpu()[i];
            if (magCpu != null) {
                CartaView mini = new CartaView(magCpu, painelInspetor::exibirCarta);
                mini.setMouseTransparent(true);
                mini.setScaleX(0.55);
                mini.setScaleY(0.55);
                slotsMagicaCpu[i].getChildren().add(mini);
            } else {
                Label lbl = new Label("SPELL / TRAP");
                lbl.setMouseTransparent(true);
                lbl.setStyle("-fx-text-fill: rgba(226, 232, 240, 0.28); -fx-font-size: 8px; -fx-font-weight: bold;");
                slotsMagicaCpu[i].getChildren().add(lbl);
            }
        }

        // Renderiza os 3 slots de Monstros do Jogador
        for (int i = 0; i < 3; i++) {
            slotsMonstroJogador[i].getChildren().clear();
            CartaMonstro mJog = duelo.getCampoMonstrosJogador()[i];

            boolean destacarParaInvocar = (cartaSelecionadaMao instanceof CartaMonstro mSel)
                    && (mJog == null || (mSel.exigeTributo() && duelo.contarMonstrosJogador() > 0));
            boolean selecionadoAtacante = (slotMonstroAtacanteSelecionado == i);

            String borda = selecionadoAtacante ? "#ff4d4d" : (destacarParaInvocar ? "#ffd700" : "rgba(79, 209, 255, 0.7)");
            slotsMonstroJogador[i].setStyle(
                    "-fx-background-color: rgba(10, 16, 24, 0.72); -fx-border-color: " + borda + ";" +
                            "-fx-border-width: " + (destacarParaInvocar || selecionadoAtacante ? "3" : "2") + ";" +
                            "-fx-border-radius: 8; -fx-background-radius: 8; -fx-cursor: hand;"
            );

            if (mJog != null) {
                slotsMonstroJogador[i].getChildren().add(criarMiniCartaCampo(
                        mJog,
                        duelo.getPosicoesJogador()[i],
                        duelo.getAtaqueTotalJogador(i),
                        mJog.getDefesa()
                ));
            } else {
                Label lbl = new Label(destacarParaInvocar ? "CLIQUE\nP/ INVOCAR" : "MONSTRO " + (i + 1));
                lbl.setAlignment(Pos.CENTER);
                lbl.setMouseTransparent(true);
                lbl.setStyle("-fx-text-fill: " + (destacarParaInvocar ? "#ffd700" : "rgba(255,255,255,0.32)") + "; -fx-font-size: 9px; -fx-font-weight: bold;");
                slotsMonstroJogador[i].getChildren().add(lbl);
            }
        }

        // Renderiza os 3 slots de Mágicas e a Zona de Campo do Jogador
        boolean destacarMagica = (cartaSelecionadaMao instanceof CartaMagica magSel)
                && !"CAMPO".equalsIgnoreCase(magSel.getTipoMagica());
        boolean destacarCampo = (cartaSelecionadaMao instanceof CartaMagica magCampo)
                && "CAMPO".equalsIgnoreCase(magCampo.getTipoMagica());

        slotCampoJogador.getChildren().clear();
        slotCampoJogador.setStyle(
                "-fx-background-color: rgba(10, 16, 24, 0.68); -fx-border-color: " + (destacarCampo ? "#ffd700" : "rgba(79, 209, 197, 0.5)") + ";" +
                        "-fx-border-width: " + (destacarCampo ? "3" : "2") + "; -fx-border-radius: 8; -fx-background-radius: 8; -fx-cursor: hand;"
        );
        if (duelo.getMagiaCampoJogador() != null) {
            CartaView miniCampo = new CartaView(duelo.getMagiaCampoJogador(), painelInspetor::exibirCarta);
            miniCampo.setMouseTransparent(true);
            miniCampo.setScaleX(0.55);
            miniCampo.setScaleY(0.55);
            slotCampoJogador.getChildren().add(miniCampo);
        } else {
            Label lblC = new Label(destacarCampo ? "ATIVAR\nCAMPO" : "CAMPO");
            lblC.setAlignment(Pos.CENTER);
            lblC.setMouseTransparent(true);
            lblC.setStyle("-fx-text-fill: " + (destacarCampo ? "#ffd700" : "rgba(226, 232, 240, 0.35)") + "; -fx-font-size: 9px; -fx-font-weight: bold;");
            slotCampoJogador.getChildren().add(lblC);
        }

        for (int i = 0; i < 3; i++) {
            slotsMagicaJogador[i].getChildren().clear();
            CartaMagica magJog = duelo.getCampoMagicasJogador()[i];
            boolean slotLivreDestaque = (destacarMagica && magJog == null);

            slotsMagicaJogador[i].setStyle(
                    "-fx-background-color: rgba(10, 16, 24, 0.68); -fx-border-color: " + (slotLivreDestaque ? "#ffd700" : "rgba(79, 209, 197, 0.55)") + ";" +
                            "-fx-border-width: " + (slotLivreDestaque ? "3" : "2") + "; -fx-border-radius: 8; -fx-background-radius: 8; -fx-cursor: hand;"
            );

            if (magJog != null) {
                CartaView mini = new CartaView(magJog, painelInspetor::exibirCarta);
                mini.setMouseTransparent(true);
                mini.setScaleX(0.55);
                mini.setScaleY(0.55);
                slotsMagicaJogador[i].getChildren().add(mini);
            } else {
                Label lbl = new Label(slotLivreDestaque ? "ATIVAR\nAQUI" : "SPELL / TRAP");
                lbl.setAlignment(Pos.CENTER);
                lbl.setMouseTransparent(true);
                lbl.setStyle("-fx-text-fill: " + (slotLivreDestaque ? "#ffd700" : "rgba(226, 232, 240, 0.32)") + "; -fx-font-size: 9px; -fx-font-weight: bold;");
                slotsMagicaJogador[i].getChildren().add(lbl);
            }
        }

        // Mão do Jogador flutuando na base
        boxMaoJogador.getChildren().clear();
        List<Carta> mao = duelo.getMaoJogador();
        for (int i = 0; i < mao.size(); i++) {
            final int indiceCarta = i;
            Carta carta = mao.get(i);
            CartaView cardMao = new CartaView(carta, painelInspetor::exibirCarta);

            if (indiceCarta == indiceCartaMaoSelecionada) {
                cardMao.setTranslateY(-16);
                cardMao.setEffect(new DropShadow(22, Color.web("#ffd700")));
            }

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
        }

        boolean podeBatalhar = duelo.podeEntrarEmBatalha();
        btnAtacar.setDisable(!podeBatalhar);
        btnAtacar.setOpacity(podeBatalhar ? 1.0 : 0.45);
        btnAtacar.setText(duelo.getTurnoAtual() == 1 ? "Turno 1\nSem Atk" : "⚔ BATTLE");

        if (duelo.isDueloEncerrado()) {
            lblLogEvento.setText(duelo.verificarVencedor());
            btnFaseTurno.setText("FIM\nREJOGAR");
        } else if (indiceCartaMaoSelecionada != -1 && indiceCartaMaoSelecionada < duelo.getMaoJogador().size()) {
            Carta sel = duelo.getMaoJogador().get(indiceCartaMaoSelecionada);
            lblLogEvento.setText("Selecionada: " + sel.getNome() + " (" + modoInvocacaoSelecionado
                    + ") — Clique no espaço do tabuleiro onde deseja colocá-la!");
            btnFaseTurno.setText("Turn " + duelo.getTurnoAtual() + "\nEnd");
        } else if (slotMonstroAtacanteSelecionado != -1 && duelo.getCampoMonstrosJogador()[slotMonstroAtacanteSelecionado] != null) {
            lblLogEvento.setText("Atacante: " + duelo.getCampoMonstrosJogador()[slotMonstroAtacanteSelecionado].getNome()
                    + " — Clique no monstro da CPU alvo (ou em ATAQUE DIRETO)!");
            btnFaseTurno.setText("Turn " + duelo.getTurnoAtual() + "\nEnd");
        } else {
            lblLogEvento.setText(duelo.getUltimoEvento());
            btnFaseTurno.setText("Turn " + duelo.getTurnoAtual() + "\nEnd");
        }

        FadeTransition pulsoLog = new FadeTransition(Duration.millis(200), lblLogEvento);
        pulsoLog.setFromValue(0.55);
        pulsoLog.setToValue(1.0);
        pulsoLog.play();
    }

    private StackPane criarMiniCartaCampo(CartaMonstro monstro, Duelo.Posicao posicao, int atkAtual, int defAtual) {
        StackPane wrapper = new StackPane();
        wrapper.setMouseTransparent(true);

        CartaView miniCard = new CartaView(monstro, painelInspetor::exibirCarta);
        miniCard.setMouseTransparent(true);
        miniCard.setScaleX(0.68);
        miniCard.setScaleY(0.68);

        if (posicao == Duelo.Posicao.DEFESA) {
            miniCard.setRotate(90);
        }

        String corAtk = (atkAtual > monstro.getAtaque()) ? "#68d391" : "#ffffff";
        Label lblPlacar = new Label("ATK " + atkAtual + " / DEF " + defAtual);
        lblPlacar.setStyle(
                "-fx-background-color: rgba(8, 12, 20, 0.92);" +
                        "-fx-text-fill: " + corAtk + ";" +
                        "-fx-font-size: 9px; -fx-font-weight: bold;" +
                        "-fx-padding: 2 6; -fx-border-color: #d4af37; -fx-border-width: 1; -fx-border-radius: 4; -fx-background-radius: 4;"
        );
        StackPane.setAlignment(lblPlacar, Pos.BOTTOM_CENTER);
        StackPane.setMargin(lblPlacar, new Insets(0, 0, 4, 0));

        wrapper.getChildren().addAll(miniCard, lblPlacar);
        return wrapper;
    }

    private void animarAtaque(Node atacante, Node alvo, double deslocamentoY) {
        TranslateTransition investida = new TranslateTransition(Duration.millis(130), atacante);
        investida.setByY(deslocamentoY);
        investida.setAutoReverse(true);
        investida.setCycleCount(2);

        TranslateTransition tremor = new TranslateTransition(Duration.millis(60), alvo);
        tremor.setByX(12);
        tremor.setAutoReverse(true);
        tremor.setCycleCount(4);

        investida.setOnFinished(e -> tremor.play());
        investida.play();
    }
}