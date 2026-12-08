package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import model.Carta;
import model.CartaMagica;
import model.CartaMonstro;
import model.Raridade;

import java.util.function.Consumer;

public class CartaView extends VBox {
    private final Carta carta;

    public CartaView(Carta carta, Consumer<Carta> aoPassarMouse) {
        this.carta = carta;

        setPrefSize(135, 195);
        setMaxSize(135, 195);
        setPadding(new Insets(7));
        setSpacing(5);
        setAlignment(Pos.TOP_CENTER);

        aplicarEstiloPorTipoERaridade();

        // 1. Cabeçalho da carta (Nome + Nível ou Tipo)
        Label lblNome = new Label(carta.getNome());
        lblNome.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11px;");
        lblNome.setMaxWidth(118);

        Label lblTopoInfo = new Label();
        lblTopoInfo.setStyle("-fx-text-fill: #ffe066; -fx-font-weight: bold; -fx-font-size: 10px;");

        if (carta instanceof CartaMonstro monstro) {
            lblTopoInfo.setText("★".repeat(Math.min(monstro.getNivel(), 8)) + " (Nv." + monstro.getNivel() + ")");
        } else if (carta instanceof CartaMagica magica) {
            lblTopoInfo.setText("[MÁGICA • " + magica.getTipoMagica() + "]");
            lblTopoInfo.setStyle("-fx-text-fill: #a8ffef; -fx-font-weight: bold; -fx-font-size: 9px;");
        }

        // 2. Moldura central da arte (será substituída pelas imagens PNG na Etapa 5)
        StackPane quadroArte = new StackPane();
        quadroArte.setPrefHeight(95);
        VBox.setVgrow(quadroArte, Priority.ALWAYS);

        Label lblArteTexto = new Label();
        lblArteTexto.setWrapText(true);
        lblArteTexto.setAlignment(Pos.CENTER);

        if (carta instanceof CartaMonstro monstro) {
            quadroArte.setStyle("-fx-background-color: linear-gradient(to bottom, #2c1e16, #140d0a); " +
                    "-fx-border-color: #d4af37; -fx-border-width: 1.5; -fx-background-radius: 4; -fx-border-radius: 4;");
            lblArteTexto.setText(monstro.getAtributo());
            lblArteTexto.setStyle("-fx-text-fill: #f0c95c; -fx-font-weight: bold; -fx-font-size: 13px;");
        } else if (carta instanceof CartaMagica magica) {
            quadroArte.setStyle("-fx-background-color: linear-gradient(to bottom, #0f3d36, #081f1b); " +
                    "-fx-border-color: #4fd1c5; -fx-border-width: 1.5; -fx-background-radius: 4; -fx-border-radius: 4;");
            lblArteTexto.setText("SPELL\nVEL. " + magica.getVelocidadeSpell());
            lblArteTexto.setStyle("-fx-text-fill: #81e6d9; -fx-font-weight: bold; -fx-font-size: 12px;");
        }
        quadroArte.getChildren().add(lblArteTexto);

        // 3. Rodapé com Status (ATK/DEF ou Bônus) e Raridade
        HBox rodape = new HBox();
        rodape.setAlignment(Pos.CENTER_LEFT);
        rodape.setPadding(new Insets(3, 5, 3, 5));
        rodape.setStyle("-fx-background-color: rgba(0, 0, 0, 0.55); -fx-background-radius: 4;");

        Label lblStatus = new Label();
        lblStatus.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-font-size: 10px;");

        if (carta instanceof CartaMonstro monstro) {
            lblStatus.setText("ATK " + monstro.getAtaque() + " / DEF " + monstro.getDefesa());
        } else if (carta instanceof CartaMagica magica) {
            lblStatus.setText("BÔNUS +" + magica.getBonusAtaque() + " ATK");
            lblStatus.setStyle("-fx-text-fill: #68d391; -fx-font-weight: bold; -fx-font-size: 10px;");
        }

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        Label lblRaridade = new Label(abreviarRaridade(carta.getRaridade()));
        lblRaridade.setStyle("-fx-text-fill: " + corRaridade(carta.getRaridade()) + "; -fx-font-weight: bold; -fx-font-size: 9px;");

        rodape.getChildren().addAll(lblStatus, espaco, lblRaridade);

        getChildren().addAll(lblNome, lblTopoInfo, quadroArte, rodape);

        // Efeito ao passar o mouse (eleva a carta e atualiza o Painel Inspetor)
        setOnMouseEntered(e -> {
            setScaleX(1.07);
            setScaleY(1.07);
            setTranslateY(-6);
            if (aoPassarMouse != null) {
                aoPassarMouse.accept(carta);
            }
        });

        setOnMouseExited(e -> {
            setScaleX(1.0);
            setScaleY(1.0);
            setTranslateY(0);
        });
    }

    private void aplicarEstiloPorTipoERaridade() {
        String fundo = (carta instanceof CartaMonstro)
                ? "linear-gradient(to bottom, #9c6234, #593315)"
                : "linear-gradient(to bottom, #1c7c6b, #0d4239)";

        String corBorda = corRaridade(carta.getRaridade());

        setStyle("-fx-background-color: " + fundo + ";" +
                "-fx-border-color: " + corBorda + ";" +
                "-fx-border-width: 2.5;" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;");

        if (carta.getRaridade() == Raridade.ULTRA_RARA || carta.getRaridade() == Raridade.SUPER_RARA) {
            DropShadow brilho = new DropShadow();
            brilho.setColor(Color.web(corBorda));
            brilho.setRadius(12);
            setEffect(brilho);
        }
    }

    private String corRaridade(Raridade raridade) {
        return switch (raridade) {
            case ULTRA_RARA -> "#ffd700"; // Dourado
            case SUPER_RARA -> "#4fd1ff"; // Azul holográfico
            case RARA -> "#cbd5e0";       // Prata
            case COMUM -> "#4a5568";      // Cinza escuro
        };
    }

    private String abreviarRaridade(Raridade raridade) {
        return switch (raridade) {
            case ULTRA_RARA -> "UR";
            case SUPER_RARA -> "SR";
            case RARA -> "R";
            case COMUM -> "N";
        };
    }

    public Carta getCarta() {
        return carta;
    }
}