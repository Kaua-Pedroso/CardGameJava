package view;

import dao.CartaDAO;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.CartaMagica;
import model.CartaMonstro;
import model.Raridade;

public class CadastroCartaModal {

    public static void exibir(Stage janelaPai, CartaDAO cartaDAO, Runnable aoSalvar) {
        Stage modal = new Stage();
        modal.initOwner(janelaPai);
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.setTitle("Cadastrar Nova Carta no Banco H2");

        VBox root = new VBox(12);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #111923;");

        Label titulo = new Label("NOVA CARTA PARA O BARALHO");
        titulo.setStyle("-fx-text-fill: #f0c95c; -fx-font-size: 18px; -fx-font-weight: bold;");

        // Campos comuns
        ComboBox<String> cbTipo = new ComboBox<>();
        cbTipo.getItems().addAll("MONSTRO", "MAGICA");
        cbTipo.setValue("MONSTRO");
        cbTipo.setMaxWidth(Double.MAX_VALUE);

        TextField txtNome = criarCampo("Nome da carta (ex: Exodia, Pote da Ganância)");
        TextField txtCodigo = criarCampo("Código (ex: LOB-124)");

        ComboBox<Raridade> cbRaridade = new ComboBox<>();
        cbRaridade.getItems().addAll(Raridade.values());
        cbRaridade.setValue(Raridade.RARA);
        cbRaridade.setMaxWidth(Double.MAX_VALUE);

        // Campos específicos de Monstro
        TextField txtNivel = criarCampo("Nível (1 a 12)");
        TextField txtAtaque = criarCampo("Ataque (ATK)");
        TextField txtDefesa = criarCampo("Defesa (DEF)");
        TextField txtAtributo = criarCampo("Atributo (ex: TREVAS, LUZ, FOGO, TERRA)");

        VBox boxMonstro = new VBox(8,
                criarRotulo("Nível (5+ exige tributo):"), txtNivel,
                criarRotulo("Ataque (ATK):"), txtAtaque,
                criarRotulo("Defesa (DEF):"), txtDefesa,
                criarRotulo("Atributo:"), txtAtributo
        );

        // Campos específicos de Mágica
        TextField txtTipoMagica = criarCampo("Tipo (EQUIPAMENTO, RAPIDA, CAMPO, NORMAL)");
        TextField txtBonusAtaque = criarCampo("Bônus de Ataque (+ATK)");
        TextField txtVelocidade = criarCampo("Velocidade Spell (1 ou 2)");

        VBox boxMagica = new VBox(8,
                criarRotulo("Tipo de Mágica:"), txtTipoMagica,
                criarRotulo("Bônus de Ataque (+ATK):"), txtBonusAtaque,
                criarRotulo("Velocidade Spell:"), txtVelocidade
        );
        boxMagica.setVisible(false);
        boxMagica.setManaged(false);

        // Alterna os campos visíveis conforme o tipo escolhido
        cbTipo.setOnAction(e -> {
            boolean isMonstro = "MONSTRO".equals(cbTipo.getValue());
            boxMonstro.setVisible(isMonstro);
            boxMonstro.setManaged(isMonstro);
            boxMagica.setVisible(!isMonstro);
            boxMagica.setManaged(!isMonstro);
            modal.sizeToScene();
        });

        Label lblErro = new Label();
        lblErro.setStyle("-fx-text-fill: #fc8181; -fx-font-size: 12px; -fx-font-weight: bold;");
        lblErro.setWrapText(true);

        Button btnSalvar = new Button("SALVAR NO BANCO");
        btnSalvar.setStyle("-fx-background-color: #38a169; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 18; -fx-cursor: hand;");

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #2d3748; -fx-text-fill: #e2e8f0; -fx-padding: 10 16; -fx-cursor: hand;");
        btnCancelar.setOnAction(e -> modal.close());

        btnSalvar.setOnAction(e -> {
            try {
                String nome = txtNome.getText().trim();
                String codigo = txtCodigo.getText().trim().toUpperCase();
                Raridade raridade = cbRaridade.getValue();

                if (nome.isEmpty() || codigo.isEmpty()) {
                    lblErro.setText("Preencha o nome e o código da carta.");
                    return;
                }

                if ("MONSTRO".equals(cbTipo.getValue())) {
                    int nivel = Integer.parseInt(txtNivel.getText().trim());
                    int ataque = Integer.parseInt(txtAtaque.getText().trim());
                    int defesa = Integer.parseInt(txtDefesa.getText().trim());
                    String atributo = txtAtributo.getText().trim().toUpperCase();

                    if (atributo.isEmpty()) {
                        lblErro.setText("Informe o atributo do monstro.");
                        return;
                    }

                    CartaMonstro monstro = new CartaMonstro(null, nome, codigo, raridade, nivel, ataque, defesa, atributo);
                    cartaDAO.cadastrar(monstro);
                } else {
                    String tipoMagica = txtTipoMagica.getText().trim().toUpperCase();
                    int bonus = Integer.parseInt(txtBonusAtaque.getText().trim());
                    int velocidade = Integer.parseInt(txtVelocidade.getText().trim());

                    if (tipoMagica.isEmpty()) {
                        lblErro.setText("Informe o tipo da carta mágica.");
                        return;
                    }

                    CartaMagica magica = new CartaMagica(null, nome, codigo, raridade, tipoMagica, bonus, velocidade);
                    cartaDAO.cadastrar(magica);
                }

                aoSalvar.run();
                modal.close();
            } catch (NumberFormatException ex) {
                lblErro.setText("Os campos numéricos (Nível, ATK, DEF, Bônus, Velocidade) devem conter apenas números inteiros.");
            }
        });

        HBox botoes = new HBox(10, btnCancelar, btnSalvar);
        botoes.setAlignment(Pos.CENTER_RIGHT);

        root.getChildren().addAll(
                titulo,
                criarRotulo("Tipo de Carta:"), cbTipo,
                criarRotulo("Nome:"), txtNome,
                criarRotulo("Código:"), txtCodigo,
                criarRotulo("Raridade:"), cbRaridade,
                boxMonstro,
                boxMagica,
                lblErro,
                botoes
        );

        Scene scene = new Scene(root, 420, 560);
        modal.setScene(scene);
        modal.showAndWait();
    }

    private static Label criarRotulo(String texto) {
        Label lbl = new Label(texto);
        lbl.setStyle("-fx-text-fill: #cbd5e0; -fx-font-size: 12px; -fx-font-weight: bold;");
        return lbl;
    }

    private static TextField criarCampo(String placeholder) {
        TextField tf = new TextField();
        tf.setPromptText(placeholder);
        tf.setStyle("-fx-background-color: #1e293b; -fx-text-fill: white; -fx-prompt-text-fill: #718096; " +
                "-fx-border-color: #334155; -fx-border-radius: 4; -fx-background-radius: 4; -fx-padding: 7;");
        return tf;
    }
}