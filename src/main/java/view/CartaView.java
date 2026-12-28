package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import model.Carta;
import model.CartaMagica;
import model.CartaMonstro;
import model.Raridade;

import java.io.InputStream;
import java.util.function.Consumer;

public class CartaView extends StackPane {
    private static final double LARGURA_PADRAO = 136;
    private static final double ALTURA_PADRAO = 198;

    private static boolean versoCarregado = false;
    private static Image imagemVersoCache = null;

    private final Carta carta;
    private boolean animarHoverPadrao = true;

    public CartaView(Carta carta, Consumer<Carta> aoPassarMouse) {
        this(carta, aoPassarMouse, LARGURA_PADRAO, ALTURA_PADRAO);
    }

    public CartaView(Carta carta, Consumer<Carta> aoPassarMouse, double largura, double altura) {
        this.carta = carta;

        setPrefSize(largura, altura);
        setMinSize(largura, altura);
        setMaxSize(largura, altura);
        setAlignment(Pos.CENTER);

        Image imagemReal = carregarImagemCarta(carta.getCodigo());
        boolean isCartaCompleta = imagemReal != null
                && imagemReal.getWidth() > 0
                && (imagemReal.getHeight() / imagemReal.getWidth()) > 1.22;

        if (isCartaCompleta) {
            montarCartaCompleta(imagemReal, largura, altura);
        } else {
            montarCartaFrameCustom(imagemReal, largura, altura);
        }

        setOnMouseEntered(e -> {
            if (animarHoverPadrao) {
                setScaleX(1.07);
                setScaleY(1.07);
                setTranslateY(-6);
                setViewOrder(-1.0);
            }
            if (aoPassarMouse != null) {
                aoPassarMouse.accept(carta);
            }
        });

        setOnMouseExited(e -> {
            if (animarHoverPadrao) {
                setScaleX(1.0);
                setScaleY(1.0);
                setTranslateY(0);
                setViewOrder(0.0);
            }
        });
    }

    public void setAnimarHoverPadrao(boolean animarHoverPadrao) {
        this.animarHoverPadrao = animarHoverPadrao;
    }

    public static StackPane criarVersoCarta(double largura, double altura) {
        StackPane verso = new StackPane();
        verso.setPrefSize(largura, altura);
        verso.setMinSize(largura, altura);
        verso.setMaxSize(largura, altura);

        double borda = largura < 60 ? 1.5 : 2.2;
        double raio = Math.max(3, largura * 0.05);
        double innerW = Math.max(12, largura - (borda * 2));
        double innerH = Math.max(18, altura - (borda * 2));

        Image imagemVerso = carregarImagemVerso();
        if (imagemVerso != null) {
            verso.setStyle(
                    "-fx-background-color: #1a0d08;" +
                            "-fx-border-color: #b7791f; -fx-border-width: " + borda + ";" +
                            "-fx-border-radius: " + raio + "; -fx-background-radius: " + raio + ";"
            );

            ImageView iv = new ImageView(imagemVerso);
            iv.setFitWidth(innerW);
            iv.setFitHeight(innerH);
            iv.setPreserveRatio(false);
            iv.setSmooth(true);

            Rectangle clip = new Rectangle(innerW, innerH);
            clip.setArcWidth(Math.max(3, raio * 1.4));
            clip.setArcHeight(Math.max(3, raio * 1.4));
            iv.setClip(clip);

            verso.getChildren().add(iv);
            return verso;
        }

        // Fallback clássico inspirado no verso oficial de Yu-Gi-Oh!
        verso.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #6b3416, #3b190b 52%, #220c04);" +
                        "-fx-border-color: #c69c6d; -fx-border-width: " + borda + ";" +
                        "-fx-border-radius: " + raio + "; -fx-background-radius: " + raio + ";"
        );

        Rectangle molduraInterna = new Rectangle(innerW * 0.84, innerH * 0.88);
        molduraInterna.setFill(Color.web("#7a3a18", 0.55));
        molduraInterna.setStroke(Color.web("#d69e2e", 0.50));
        molduraInterna.setStrokeWidth(Math.max(0.8, largura * 0.015));
        molduraInterna.setArcWidth(2);
        molduraInterna.setArcHeight(2);

        Ellipse elipseExterna = new Ellipse(innerW * 0.30, innerH * 0.34);
        elipseExterna.setFill(Color.web("#140905", 0.92));
        elipseExterna.setStroke(Color.web("#a0522d", 0.75));
        elipseExterna.setStrokeWidth(Math.max(0.8, largura * 0.016));

        Ellipse elipseInterna = new Ellipse(innerW * 0.16, innerH * 0.21);
        elipseInterna.setFill(Color.web("#050302"));

        verso.getChildren().addAll(molduraInterna, elipseExterna, elipseInterna);
        return verso;
    }

    private static Image carregarImagemVerso() {
        if (versoCarregado) {
            return imagemVersoCache;
        }
        versoCarregado = true;

        String[] nomes = {"verso", "VERSO", "card_back", "CARD_BACK"};
        String[] extensoes = {".png", ".jpg", ".jpeg"};
        for (String nome : nomes) {
            for (String ext : extensoes) {
                InputStream stream = CartaView.class.getResourceAsStream("/imagens/" + nome + ext);
                if (stream != null) {
                    imagemVersoCache = new Image(stream);
                    return imagemVersoCache;
                }
            }
        }
        return null;
    }

    private void montarCartaCompleta(Image imagemReal, double largura, double altura) {
        double borda = largura < 100 ? 1.8 : 2.5;
        double raio = Math.max(4, largura * 0.05);
        double innerW = Math.max(20, largura - (borda * 2));
        double innerH = Math.max(28, altura - (borda * 2));

        String corBorda = corRaridade(carta.getRaridade());

        setStyle(
                "-fx-background-color: #0b1017;" +
                        "-fx-border-color: " + corBorda + ";" +
                        "-fx-border-width: " + borda + ";" +
                        "-fx-border-radius: " + raio + ";" +
                        "-fx-background-radius: " + raio + ";" +
                        "-fx-cursor: hand;"
        );

        if (carta.getRaridade() == Raridade.ULTRA_RARA || carta.getRaridade() == Raridade.SUPER_RARA) {
            DropShadow brilho = new DropShadow();
            brilho.setColor(Color.web(corBorda));
            brilho.setRadius(largura < 100 ? 8 : 13);
            setEffect(brilho);
        }

        StackPane conteudoImagem = new StackPane();
        conteudoImagem.setPrefSize(innerW, innerH);
        conteudoImagem.setMaxSize(innerW, innerH);

        Rectangle clip = new Rectangle(innerW, innerH);
        clip.setArcWidth(Math.max(4, raio * 1.4));
        clip.setArcHeight(Math.max(4, raio * 1.4));
        conteudoImagem.setClip(clip);

        ImageView imageView = new ImageView(imagemReal);
        imageView.setFitWidth(innerW);
        imageView.setFitHeight(innerH);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        conteudoImagem.getChildren().add(imageView);

        if (carta.getRaridade() == Raridade.ULTRA_RARA || carta.getRaridade() == Raridade.SUPER_RARA) {
            Polygon reflexoFoil = new Polygon(
                    0.0, 0.0,
                    innerW * 0.42, 0.0,
                    innerW * 0.14, innerH,
                    0.0, innerH
            );
            reflexoFoil.setFill(carta.getRaridade() == Raridade.ULTRA_RARA
                    ? Color.web("#ffd700", 0.12)
                    : Color.web("#81e6d9", 0.12));
            reflexoFoil.setMouseTransparent(true);
            StackPane.setAlignment(reflexoFoil, Pos.TOP_LEFT);
            conteudoImagem.getChildren().add(reflexoFoil);
        }

        getChildren().add(conteudoImagem);
    }

    private void montarCartaFrameCustom(Image imagemReal, double largura, double altura) {
        VBox frame = new VBox(4);
        frame.setPrefSize(LARGURA_PADRAO, ALTURA_PADRAO);
        frame.setMinSize(LARGURA_PADRAO, ALTURA_PADRAO);
        frame.setMaxSize(LARGURA_PADRAO, ALTURA_PADRAO);
        frame.setPadding(new Insets(6, 7, 6, 7));
        frame.setAlignment(Pos.TOP_CENTER);

        String fundo = (carta instanceof CartaMonstro)
                ? "linear-gradient(to bottom, #b77938, #7c4a1d 55%, #5c3310)"
                : "linear-gradient(to bottom, #1f8a78, #115e51 55%, #0a3d35)";
        String corBorda = corRaridade(carta.getRaridade());

        frame.setStyle("-fx-background-color: " + fundo + ";" +
                "-fx-border-color: " + corBorda + ";" +
                "-fx-border-width: 2.5;" +
                "-fx-border-radius: 7;" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;");

        if (carta.getRaridade() == Raridade.ULTRA_RARA || carta.getRaridade() == Raridade.SUPER_RARA) {
            DropShadow brilho = new DropShadow();
            brilho.setColor(Color.web(corBorda));
            brilho.setRadius(largura < 100 ? 8 : 13);
            setEffect(brilho);
        }

        // 1. Cabeçalho
        HBox cabecalho = new HBox(4);
        cabecalho.setAlignment(Pos.CENTER_LEFT);
        cabecalho.setPadding(new Insets(2, 5, 2, 5));
        cabecalho.setStyle(
                "-fx-background-color: rgba(15, 20, 28, 0.52);" +
                        "-fx-border-color: rgba(255, 255, 255, 0.35);" +
                        "-fx-border-width: 1;" +
                        "-fx-background-radius: 3; -fx-border-radius: 3;"
        );

        Label lblNome = new Label(carta.getNome());
        lblNome.setMaxWidth(94);
        String corTitulo = switch (carta.getRaridade()) {
            case ULTRA_RARA -> "#ffd700";
            case SUPER_RARA -> "#b2f5ea";
            default -> "#ffffff";
        };
        lblNome.setStyle("-fx-text-fill: " + corTitulo + "; -fx-font-weight: bold; -fx-font-size: 9.5px;");

        Region espacoTopo = new Region();
        HBox.setHgrow(espacoTopo, Priority.ALWAYS);

        cabecalho.getChildren().addAll(lblNome, espacoTopo, criarOrbeAtributo());

        // 2. Estrelas / Subtipo
        HBox faixaNivel = new HBox(2);
        faixaNivel.setAlignment(Pos.CENTER_RIGHT);
        faixaNivel.setPadding(new Insets(0, 2, 0, 2));

        if (carta instanceof CartaMonstro monstro) {
            int estrelasExibidas = Math.min(monstro.getNivel(), 8);
            for (int i = 0; i < estrelasExibidas; i++) {
                faixaNivel.getChildren().add(criarEstrelaNivel());
            }
            if (monstro.getNivel() > 8) {
                Label lblNvExtra = new Label("+" + (monstro.getNivel() - 8));
                lblNvExtra.setStyle("-fx-text-fill: #fefcbf; -fx-font-size: 8px; -fx-font-weight: bold;");
                faixaNivel.getChildren().add(lblNvExtra);
            }
        } else if (carta instanceof CartaMagica magica) {
            Label lblSubtipo = new Label("[MÁGICA • VEL." + magica.getVelocidadeSpell() + "]");
            lblSubtipo.setStyle("-fx-text-fill: #e6fffa; -fx-font-weight: bold; -fx-font-size: 8.5px;");
            faixaNivel.getChildren().add(lblSubtipo);
        }

        // 3. Quadro da Arte
        StackPane quadroArte = new StackPane();
        quadroArte.setPrefHeight(88);
        VBox.setVgrow(quadroArte, Priority.ALWAYS);

        String bordaArte = (carta instanceof CartaMonstro) ? "#b7791f" : "#2c7a7b";
        quadroArte.setStyle(
                "-fx-background-color: #0b1017;" +
                        "-fx-border-color: " + bordaArte + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-background-radius: 3; -fx-border-radius: 3;"
        );

        if (imagemReal != null) {
            ImageView imageView = new ImageView(imagemReal);
            imageView.setFitWidth(114);
            imageView.setFitHeight(84);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);
            quadroArte.getChildren().add(imageView);
        } else {
            quadroArte.getChildren().add(criarArteFallback());
        }

        if (carta.getRaridade() == Raridade.ULTRA_RARA || carta.getRaridade() == Raridade.SUPER_RARA) {
            Polygon reflexoFoil = new Polygon(
                    0.0, 0.0,
                    48.0, 0.0,
                    18.0, 82.0,
                    0.0, 82.0
            );
            reflexoFoil.setFill(carta.getRaridade() == Raridade.ULTRA_RARA
                    ? Color.web("#ffd700", 0.16)
                    : Color.web("#81e6d9", 0.16));
            reflexoFoil.setMouseTransparent(true);
            StackPane.setAlignment(reflexoFoil, Pos.TOP_LEFT);
            quadroArte.getChildren().add(reflexoFoil);
        }

        // 4. Caixa Inferior
        VBox caixaInferior = new VBox(2);
        caixaInferior.setPadding(new Insets(3, 5, 3, 5));
        boolean isMonstro = (carta instanceof CartaMonstro);
        caixaInferior.setStyle(
                "-fx-background-color: " + (isMonstro ? "#f3e5ab" : "#d6f5ee") + ";" +
                        "-fx-border-color: " + (isMonstro ? "#8c6222" : "#236b5e") + ";" +
                        "-fx-border-width: 1.5;" +
                        "-fx-background-radius: 3; -fx-border-radius: 3;"
        );

        Label lblResumoRegra = new Label();
        lblResumoRegra.setStyle("-fx-text-fill: #1a202c; -fx-font-size: 7.5px; -fx-font-weight: bold;");
        if (carta instanceof CartaMonstro monstro) {
            lblResumoRegra.setText(monstro.exigeTributo()
                    ? "[" + monstro.getAtributo() + " / Nv." + monstro.getNivel() + " • 1 Tributo]"
                    : "[" + monstro.getAtributo() + " / Nv." + monstro.getNivel() + "]");
        } else if (carta instanceof CartaMagica magica) {
            lblResumoRegra.setText("[" + magica.getTipoMagica() + " • +" + magica.getBonusAtaque() + " ATK]");
        }

        Line linhaStatus = new Line(0, 0, 108, 0);
        linhaStatus.setStroke(Color.web(isMonstro ? "#744210" : "#234e52", 0.65));
        linhaStatus.setStrokeWidth(1.0);

        HBox linhaRodape = new HBox(3);
        linhaRodape.setAlignment(Pos.CENTER_LEFT);

        Label lblStatus = new Label();
        lblStatus.setStyle("-fx-text-fill: #1a202c; -fx-font-weight: bold; -fx-font-size: 8px;");
        if (carta instanceof CartaMonstro monstro) {
            lblStatus.setText("ATK/" + monstro.getAtaque() + " DEF/" + monstro.getDefesa());
        } else if (carta instanceof CartaMagica magica) {
            lblStatus.setText("BÔNUS +" + magica.getBonusAtaque() + " ATK");
            lblStatus.setStyle("-fx-text-fill: #22543d; -fx-font-weight: bold; -fx-font-size: 8px;");
        }

        Region espacoRodape = new Region();
        HBox.setHgrow(espacoRodape, Priority.ALWAYS);

        Label lblRaridade = new Label(abreviarRaridade(carta.getRaridade()));
        lblRaridade.setPadding(new Insets(0, 4, 0, 4));
        lblRaridade.setStyle(
                "-fx-background-color: #1a202c;" +
                        "-fx-text-fill: " + corRaridade(carta.getRaridade()) + ";" +
                        "-fx-font-weight: bold; -fx-font-size: 7.5px;" +
                        "-fx-background-radius: 3;"
        );

        linhaRodape.getChildren().addAll(lblStatus, espacoRodape, lblRaridade);
        caixaInferior.getChildren().addAll(lblResumoRegra, linhaStatus, linhaRodape);

        frame.getChildren().addAll(cabecalho, faixaNivel, quadroArte, caixaInferior);

        if (Math.abs(largura - LARGURA_PADRAO) > 0.5 || Math.abs(altura - ALTURA_PADRAO) > 0.5) {
            frame.setScaleX(largura / LARGURA_PADRAO);
            frame.setScaleY(altura / ALTURA_PADRAO);
        }

        getChildren().add(frame);
    }

    private StackPane criarOrbeAtributo() {
        StackPane orbe = new StackPane();
        orbe.setPrefSize(16, 16);
        orbe.setMaxSize(16, 16);

        String corFundo = "#4a5568";
        String sigla = "✦";

        if (carta instanceof CartaMonstro monstro) {
            String attr = monstro.getAtributo() != null ? monstro.getAtributo().toUpperCase() : "";
            if (attr.contains("LUZ")) {
                corFundo = "#d69e2e";
                sigla = "LZ";
            } else if (attr.contains("TREVAS")) {
                corFundo = "#6b46c1";
                sigla = "TR";
            } else if (attr.contains("FOGO")) {
                corFundo = "#c53030";
                sigla = "FG";
            } else if (attr.contains("AGUA") || attr.contains("ÁGUA")) {
                corFundo = "#2b6cb0";
                sigla = "AG";
            } else if (attr.contains("TERRA")) {
                corFundo = "#975a16";
                sigla = "TE";
            } else if (attr.contains("VENTO")) {
                corFundo = "#2f855a";
                sigla = "VT";
            }
        } else {
            corFundo = "#2c7a7b";
            sigla = "MG";
        }

        Circle circulo = new Circle(8, Color.web(corFundo));
        circulo.setStroke(Color.web("#ffffff", 0.75));
        circulo.setStrokeWidth(1);

        Label lblSigla = new Label(sigla);
        lblSigla.setStyle("-fx-text-fill: white; -fx-font-size: 7px; -fx-font-weight: bold;");

        orbe.getChildren().addAll(circulo, lblSigla);
        return orbe;
    }

    private StackPane criarEstrelaNivel() {
        StackPane badge = new StackPane();
        badge.setPrefSize(11, 11);
        Circle fundo = new Circle(5.5, Color.web("#c53030"));
        fundo.setStroke(Color.web("#fbd38d"));
        fundo.setStrokeWidth(0.8);

        Label estrela = new Label("★");
        estrela.setStyle("-fx-text-fill: #fefcbf; -fx-font-size: 7.5px; -fx-font-weight: bold;");
        badge.getChildren().addAll(fundo, estrela);
        return badge;
    }

    private VBox criarArteFallback() {
        VBox arte = new VBox(3);
        arte.setAlignment(Pos.CENTER);
        if (carta instanceof CartaMonstro monstro) {
            arte.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 70%, #3d2616 0%, #120b07 100%);");
            Label lblAttr = new Label(monstro.getAtributo());
            lblAttr.setStyle("-fx-text-fill: #f6e05e; -fx-font-weight: bold; -fx-font-size: 11px;");
            Label lblPoder = new Label("★ NÍVEL " + monstro.getNivel());
            lblPoder.setStyle("-fx-text-fill: #cbd5e0; -fx-font-size: 9px; -fx-font-weight: bold;");
            arte.getChildren().addAll(lblAttr, lblPoder);
        } else if (carta instanceof CartaMagica magica) {
            arte.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 70%, #134e4a 0%, #061a18 100%);");
            Label lblSpell = new Label("SPELL CARD");
            lblSpell.setStyle("-fx-text-fill: #81e6d9; -fx-font-weight: bold; -fx-font-size: 10.5px;");
            Label lblTipo = new Label(magica.getTipoMagica());
            lblTipo.setStyle("-fx-text-fill: #e6fffa; -fx-font-size: 8.5px; -fx-font-weight: bold;");
            arte.getChildren().addAll(lblSpell, lblTipo);
        }
        return arte;
    }

    public static Image carregarImagemCarta(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        String[] extensoes = {".png", ".jpg", ".jpeg"};
        for (String ext : extensoes) {
            InputStream stream = CartaView.class.getResourceAsStream("/imagens/" + codigo.toUpperCase() + ext);
            if (stream != null) {
                return new Image(stream);
            }
        }
        return null;
    }

    private String corRaridade(Raridade raridade) {
        return switch (raridade) {
            case ULTRA_RARA -> "#ffd700";
            case SUPER_RARA -> "#4fd1ff";
            case RARA -> "#cbd5e0";
            case COMUM -> "#4a5568";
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