package view;

import dao.CartaDAO;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Carta;

import java.util.List;

public class MasterDuelApp extends Application {

    @Override
    public void start(Stage stage) {
        CartaDAO cartaDAO = new CartaDAO();
        cartaDAO.inicializarBanco();
        List<Carta> cartas = cartaDAO.listarTodas();

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0d131a;");

        // Painel Inspetor fixo na esquerda (estilo Master Duel)
        PainelInspetor painelInspetor = new PainelInspetor();
        if (!cartas.isEmpty()) {
            painelInspetor.exibirCarta(cartas.get(0));
        }
        root.setLeft(painelInspetor);

        // Cabeçalho + Galeria interativa das cartas no centro
        Label titulo = new Label("CATÁLOGO DE CARTAS — PASSE O MOUSE PARA INSPECIONAR");
        titulo.setStyle("-fx-text-fill: #f0c95c; -fx-font-size: 18px; -fx-font-weight: bold;");

        FlowPane gradeCartas = new FlowPane(16, 16);
        gradeCartas.setPadding(new Insets(16));
        gradeCartas.setAlignment(Pos.TOP_CENTER);

        for (Carta carta : cartas) {
            CartaView cardVisual = new CartaView(carta, painelInspetor::exibirCarta);
            gradeCartas.getChildren().add(cardVisual);
        }

        ScrollPane scroll = new ScrollPane(gradeCartas);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #0d131a; -fx-background-color: transparent;");

        VBox areaCentral = new VBox(14, titulo, scroll);
        areaCentral.setPadding(new Insets(20));
        areaCentral.setAlignment(Pos.TOP_CENTER);
        root.setCenter(areaCentral);

        Scene scene = new Scene(root, 1280, 720);
        stage.setTitle("CardGameJava - Master Duel Edition");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}