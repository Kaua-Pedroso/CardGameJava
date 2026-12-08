package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.Carta;
import model.CartaMagica;
import model.CartaMonstro;

public class PainelInspetor extends VBox {
    private final Label lblNome;
    private final Label lblCodigoRaridade;
    private final StackPane caixaArteAmpliada;
    private final Label lblArteDestaque;
    private final Label lblTipoDetalhe;
    private final Label lblStatusPrincipal;
    private final Label lblPoderDuelo;
    private final Label lblDescricao;

    public PainelInspetor() {
        setPrefWidth(300);
        setMinWidth(300);
        setMaxWidth(300);
        setPadding(new Insets(18));
        setSpacing(12);
        setStyle("-fx-background-color: #111923; -fx-border-color: #263648; -fx-border-width: 0 2 0 0;");

        Label lblHeader = new Label("INSPETOR DE CARTA");
        lblHeader.setStyle("-fx-text-fill: #63b3ed; -fx-font-size: 11px; -fx-font-weight: bold;");

        lblNome = new Label("Passe o mouse em uma carta");
        lblNome.setWrapText(true);
        lblNome.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 18px; -fx-font-weight: bold;");

        lblCodigoRaridade = new Label("—");
        lblCodigoRaridade.setStyle("-fx-text-fill: #f0c95c; -fx-font-size: 12px; -fx-font-weight: bold;");

        caixaArteAmpliada = new StackPane();
        caixaArteAmpliada.setPrefSize(250, 220);
        caixaArteAmpliada.setStyle("-fx-background-color: #0b1017; -fx-border-color: #2d3748; " +
                "-fx-border-width: 2; -fx-background-radius: 8; -fx-border-radius: 8;");

        lblArteDestaque = new Label("YU-GI-OH!");
        lblArteDestaque.setStyle("-fx-text-fill: #4a5568; -fx-font-size: 20px; -fx-font-weight: bold;");
        caixaArteAmpliada.getChildren().add(lblArteDestaque);

        lblTipoDetalhe = new Label("Tipo: —");
        lblTipoDetalhe.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 13px; -fx-font-weight: bold;");

        lblStatusPrincipal = new Label("Status: —");
        lblStatusPrincipal.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 15px; -fx-font-weight: bold;");

        lblPoderDuelo = new Label("Poder de Duelo: —");
        lblPoderDuelo.setStyle("-fx-text-fill: #68d391; -fx-font-size: 14px; -fx-font-weight: bold;");

        VBox caixaTexto = new VBox(6);
        caixaTexto.setPadding(new Insets(10));
        caixaTexto.setStyle("-fx-background-color: #0b1017; -fx-border-color: #263648; -fx-border-radius: 6; -fx-background-radius: 6;");

        lblDescricao = new Label("Selecione ou aponte o cursor para qualquer carta do baralho ou arena para visualizar seus atributos e regras de invocação.");
        lblDescricao.setWrapText(true);
        lblDescricao.setStyle("-fx-text-fill: #cbd5e0; -fx-font-size: 12px;");
        caixaTexto.getChildren().add(lblDescricao);

        getChildren().addAll(
                lblHeader,
                lblNome,
                lblCodigoRaridade,
                caixaArteAmpliada,
                new Separator(),
                lblTipoDetalhe,
                lblStatusPrincipal,
                lblPoderDuelo,
                caixaTexto
        );
    }

    public void exibirCarta(Carta carta) {
        if (carta == null) {
            return;
        }

        lblNome.setText(carta.getNome());
        lblCodigoRaridade.setText(carta.getCodigo() + "  •  " + carta.getRaridade());
        lblPoderDuelo.setText(String.format("Poder de Duelo Calculado: %.1f", carta.calcularPoderDuelo()));

        caixaArteAmpliada.getChildren().clear();
        Image imagemReal = CartaView.carregarImagemCarta(carta.getCodigo());

        if (imagemReal != null) {
            String corBorda = (carta instanceof CartaMonstro) ? "#d4af37" : "#4fd1c5";
            caixaArteAmpliada.setStyle("-fx-background-color: #0b1017; -fx-border-color: " + corBorda + "; " +
                    "-fx-border-width: 2; -fx-background-radius: 8; -fx-border-radius: 8;");

            ImageView imageView = new ImageView(imagemReal);
            imageView.setFitWidth(238);
            imageView.setFitHeight(208);
            imageView.setPreserveRatio(true);
            caixaArteAmpliada.getChildren().add(imageView);
        } else {
            caixaArteAmpliada.getChildren().add(lblArteDestaque);
        }

        if (carta instanceof CartaMonstro monstro) {
            if (imagemReal == null) {
                caixaArteAmpliada.setStyle("-fx-background-color: linear-gradient(to bottom, #3b2313, #140b06); " +
                        "-fx-border-color: #d4af37; -fx-border-width: 2; -fx-background-radius: 8; -fx-border-radius: 8;");
                lblArteDestaque.setText(monstro.getAtributo() + "\n★ Nível " + monstro.getNivel());
                lblArteDestaque.setAlignment(Pos.CENTER);
                lblArteDestaque.setStyle("-fx-text-fill: #f0c95c; -fx-font-size: 18px; -fx-font-weight: bold;");
            }

            lblTipoDetalhe.setText("[Monstro / " + monstro.getAtributo() + " / Nível " + monstro.getNivel() + "]");
            lblStatusPrincipal.setText("ATK / " + monstro.getAtaque() + "    DEF / " + monstro.getDefesa());

            String regraTributo = monstro.exigeTributo()
                    ? "Exige o sacrifício (tributo) de 1 monstro já presente no seu campo para ser invocado."
                    : "Invocação Normal direta: pode entrar no campo sem exigir tributos.";
            lblDescricao.setText(regraTributo);

        } else if (carta instanceof CartaMagica magica) {
            if (imagemReal == null) {
                caixaArteAmpliada.setStyle("-fx-background-color: linear-gradient(to bottom, #11473e, #071f1b); " +
                        "-fx-border-color: #4fd1c5; -fx-border-width: 2; -fx-background-radius: 8; -fx-border-radius: 8;");
                lblArteDestaque.setText("CARTA MÁGICA\n[" + magica.getTipoMagica() + "]");
                lblArteDestaque.setAlignment(Pos.CENTER);
                lblArteDestaque.setStyle("-fx-text-fill: #81e6d9; -fx-font-size: 18px; -fx-font-weight: bold;");
            }

            lblTipoDetalhe.setText("[Mágica / " + magica.getTipoMagica() + " / Velocidade Spell " + magica.getVelocidadeSpell() + "]");
            lblStatusPrincipal.setText("Efeito: +" + magica.getBonusAtaque() + " ATK");
            lblDescricao.setText("Ative esta carta quando possuir um monstro em seu campo para aumentar permanentemente o ATK dele em +"
                    + magica.getBonusAtaque() + " pontos durante o duelo.");
        }
    }
}