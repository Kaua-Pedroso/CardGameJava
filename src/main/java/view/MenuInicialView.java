package view;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.util.Duration;
import model.Carta;
import model.Raridade;

import java.util.ArrayList;
import java.util.List;

public class MenuInicialView extends StackPane {

    private static final String ESTILO_BTN_JOGAR =
            "-fx-background-color: linear-gradient(to bottom, #f6e05e, #d69e2e 55%, #975a16);" +
                    "-fx-text-fill: #1a202c;" +
                    "-fx-font-size: 20px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 14 58;" +
                    "-fx-background-radius: 30;" +
                    "-fx-border-color: #fffaf0;" +
                    "-fx-border-width: 2.5;" +
                    "-fx-border-radius: 30;" +
                    "-fx-cursor: hand;";

    private static final String ESTILO_BTN_JOGAR_HOVER =
            "-fx-background-color: linear-gradient(to bottom, #fefcbf, #ecc94b 55%, #b7791f);" +
                    "-fx-text-fill: #1a202c;" +
                    "-fx-font-size: 20px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 14 58;" +
                    "-fx-background-radius: 30;" +
                    "-fx-border-color: #ffffff;" +
                    "-fx-border-width: 2.5;" +
                    "-fx-border-radius: 30;" +
                    "-fx-cursor: hand;";

    public MenuInicialView(List<Carta> cartas, Runnable aoJogar) {
        setStyle(
                "-fx-background-color: radial-gradient(center 50% 42%, radius 72%, " +
                        "#233d33 0%, #111f26 52%, #070b10 100%);"
        );

        // Cartão central do menu
        VBox conteudo = new VBox(16);
        conteudo.setAlignment(Pos.CENTER);
        conteudo.setPadding(new Insets(36, 48, 34, 48));
        conteudo.setMaxWidth(640);
        conteudo.setMaxHeight(USE_PREF_SIZE);
        conteudo.setStyle(
                "-fx-background-color: rgba(8, 13, 21, 0.72);" +
                        "-fx-border-color: rgba(212, 175, 55, 0.55);" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 22;" +
                        "-fx-background-radius: 22;"
        );
        conteudo.setEffect(new DropShadow(40, Color.BLACK));

        // Selo superior
        Label lblSelo = new Label("YU-GI-OH! • DUELO CLÁSSICO");
        lblSelo.setStyle(
                "-fx-background-color: rgba(212, 175, 55, 0.14);" +
                        "-fx-text-fill: #f6e05e;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 4 14;" +
                        "-fx-border-color: rgba(212, 175, 55, 0.55);" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 16;" +
                        "-fx-background-radius: 16;"
        );

        // Título principal
        Label lblTitulo = new Label("CARD GAME JAVA");
        lblTitulo.setStyle(
                "-fx-text-fill: #fefcbf;" +
                        "-fx-font-size: 40px;" +
                        "-fx-font-weight: bold;"
        );
        lblTitulo.setEffect(new DropShadow(22, Color.web("#d69e2e", 0.55)));

        Label lblSubtitulo = new Label("Master Duel Edition • Jogador vs CPU • 4000 LP");
        lblSubtitulo.setStyle("-fx-text-fill: #cbd5e0; -fx-font-size: 13px; -fx-font-weight: bold;");

        // Linha divisória dourada
        Line divisoria = new Line(0, 0, 340, 0);
        divisoria.setStroke(Color.web("#d4af37", 0.55));
        divisoria.setStrokeWidth(1.5);

        // Vitrine com leque de 3 cartas do deck
        StackPane vitrineCartas = criarVitrineCartas(cartas);

        // Info do deck carregado
        int totalCartas = cartas != null ? cartas.size() : 0;
        boolean semCartas = totalCartas == 0;
        Label lblDeckInfo = new Label(semCartas
                ? "⚠ Nenhuma carta encontrada no banco de dados."
                : "Deck carregado: " + totalCartas + (totalCartas == 1 ? " carta" : " cartas"));
        lblDeckInfo.setStyle(
                "-fx-text-fill: " + (semCartas ? "#fc8181" : "#9ae6b4") + ";" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;"
        );

        // Botão principal: JOGAR
        Button btnJogar = new Button("⚔ JOGAR");
        btnJogar.setStyle(ESTILO_BTN_JOGAR);
        btnJogar.setEffect(new DropShadow(22, Color.web("#ecc94b", 0.45)));
        btnJogar.setDisable(semCartas);
        btnJogar.setOnAction(e -> aoJogar.run());

        btnJogar.setOnMouseEntered(e -> {
            if (!btnJogar.isDisabled()) {
                btnJogar.setStyle(ESTILO_BTN_JOGAR_HOVER);
                btnJogar.setScaleX(1.04);
                btnJogar.setScaleY(1.04);
            }
        });
        btnJogar.setOnMouseExited(e -> {
            btnJogar.setStyle(ESTILO_BTN_JOGAR);
            btnJogar.setScaleX(1.0);
            btnJogar.setScaleY(1.0);
        });

        // Botão secundário: Sair
        Button btnSair = new Button("Sair");
        btnSair.setStyle(
                "-fx-background-color: rgba(26, 32, 44, 0.85);" +
                        "-fx-text-fill: #cbd5e0;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 7 24;" +
                        "-fx-background-radius: 16;" +
                        "-fx-border-color: #4a5568;" +
                        "-fx-border-radius: 16;" +
                        "-fx-cursor: hand;"
        );
        btnSair.setOnMouseEntered(e -> btnSair.setStyle(
                "-fx-background-color: rgba(45, 55, 72, 0.95);" +
                        "-fx-text-fill: #ffffff;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 7 24;" +
                        "-fx-background-radius: 16;" +
                        "-fx-border-color: #a0aec0;" +
                        "-fx-border-radius: 16;" +
                        "-fx-cursor: hand;"
        ));
        btnSair.setOnMouseExited(e -> btnSair.setStyle(
                "-fx-background-color: rgba(26, 32, 44, 0.85);" +
                        "-fx-text-fill: #cbd5e0;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 7 24;" +
                        "-fx-background-radius: 16;" +
                        "-fx-border-color: #4a5568;" +
                        "-fx-border-radius: 16;" +
                        "-fx-cursor: hand;"
        ));
        btnSair.setOnAction(e -> Platform.exit());

        HBox linhaAcoesSecundarias = new HBox(10, btnSair);
        linhaAcoesSecundarias.setAlignment(Pos.CENTER);

        conteudo.getChildren().addAll(
                lblSelo,
                lblTitulo,
                lblSubtitulo,
                divisoria,
                vitrineCartas,
                lblDeckInfo,
                btnJogar,
                linhaAcoesSecundarias
        );

        getChildren().add(conteudo);

        // Animação suave de entrada
        conteudo.setOpacity(0.0);
        conteudo.setScaleX(0.94);
        conteudo.setScaleY(0.94);

        FadeTransition fade = new FadeTransition(Duration.millis(280), conteudo);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);

        ScaleTransition zoom = new ScaleTransition(Duration.millis(300), conteudo);
        zoom.setFromX(0.94);
        zoom.setFromY(0.94);
        zoom.setToX(1.0);
        zoom.setToY(1.0);

        new ParallelTransition(fade, zoom).play();
    }

    private StackPane criarVitrineCartas(List<Carta> cartas) {
        StackPane vitrine = new StackPane();
        vitrine.setMinHeight(230);
        vitrine.setPrefHeight(230);

        List<Carta> destaque = escolherCartasDestaque(cartas);
        Node[] nos = new Node[3];

        if (destaque.size() == 3) {
            nos[0] = criarCartaVitrine(destaque.get(1));
            nos[1] = criarCartaVitrine(destaque.get(0));
            nos[2] = criarCartaVitrine(destaque.get(2));
        } else {
            for (int i = 0; i < 3; i++) {
                if (i < destaque.size()) {
                    nos[i] = criarCartaVitrine(destaque.get(i));
                } else {
                    nos[i] = criarVersoVitrine();
                }
            }
        }

        nos[0].setRotate(-15);
        nos[0].setTranslateX(-108);
        nos[0].setTranslateY(18);
        nos[0].setViewOrder(1.0);

        nos[1].setScaleX(1.08);
        nos[1].setScaleY(1.08);
        nos[1].setViewOrder(-1.0);

        nos[2].setRotate(15);
        nos[2].setTranslateX(108);
        nos[2].setTranslateY(18);
        nos[2].setViewOrder(1.0);

        vitrine.getChildren().addAll(nos[0], nos[2], nos[1]);
        return vitrine;
    }

    private Node criarCartaVitrine(Carta carta) {
        CartaView card = new CartaView(carta, null, 126, 184);
        card.setAnimarHoverPadrao(false);
        card.setMouseTransparent(true);
        card.setEffect(new DropShadow(18, Color.BLACK));
        return card;
    }

    private Node criarVersoVitrine() {
        StackPane verso = CartaView.criarVersoCarta(126, 184);
        verso.setMouseTransparent(true);
        verso.setEffect(new DropShadow(18, Color.BLACK));
        return verso;
    }

    private List<Carta> escolherCartasDestaque(List<Carta> cartas) {
        List<Carta> destaque = new ArrayList<>();
        if (cartas == null || cartas.isEmpty()) {
            return destaque;
        }
        for (Carta c : cartas) {
            if (c.getRaridade() == Raridade.ULTRA_RARA && destaque.size() < 3) {
                destaque.add(c);
            }
        }
        for (Carta c : cartas) {
            if (c.getRaridade() == Raridade.SUPER_RARA && !destaque.contains(c) && destaque.size() < 3) {
                destaque.add(c);
            }
        }
        for (Carta c : cartas) {
            if (!destaque.contains(c) && destaque.size() < 3) {
                destaque.add(c);
            }
        }
        return destaque;
    }
}