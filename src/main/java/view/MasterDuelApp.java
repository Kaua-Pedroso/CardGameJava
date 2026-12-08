package view;

import dao.CartaDAO;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Carta;

import java.util.List;

public class MasterDuelApp extends Application {
    private Stage stage;
    private List<Carta> cartas;

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        CartaDAO cartaDAO = new CartaDAO();
        cartaDAO.inicializarBanco();
        this.cartas = cartaDAO.listarTodas();

        Scene scene = new Scene(criarTelaCatalogo(), 1280, 740);
        stage.setTitle("CardGameJava - Master Duel Edition");
        stage.setScene(scene);
        stage.show();
    }

    private BorderPane criarTelaCatalogo() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0d131a;");

        PainelInspetor painelInspetor = new PainelInspetor();
        if (!cartas.isEmpty()) {
            painelInspetor.exibirCarta(cartas.get(0));
        }
        root.setLeft(painelInspetor);

        Label titulo = new Label("CATÁLOGO DE CARTAS (" + cartas.size() + ")");
        titulo.setStyle("-fx-text-fill: #f0c95c; -fx-font-size: 20px; -fx-font-weight: bold;");

        Button btnIniciarDuelo = new Button("⚔ INICIAR DUELO (4000 LP)");
        btnIniciarDuelo.setStyle("-fx-background-color: linear-gradient(to bottom, #f6e05e, #d69e2e); " +
                "-fx-text-fill: #1a202c; -fx-font-size: 14px; -fx-font-weight: bold; " +
                "-fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;");
        btnIniciarDuelo.setOnAction(e -> abrirArenaDuelo());

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        HBox topo = new HBox(12, titulo, espaco, btnIniciarDuelo);
        topo.setAlignment(Pos.CENTER_LEFT);

        FlowPane gradeCartas = new FlowPane(16, 16);
        gradeCartas.setPadding(new Insets(12));
        gradeCartas.setAlignment(Pos.TOP_CENTER);

        for (Carta carta : cartas) {
            CartaView cardVisual = new CartaView(carta, painelInspetor::exibirCarta);
            gradeCartas.getChildren().add(cardVisual);
        }

        ScrollPane scroll = new ScrollPane(gradeCartas);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #0d131a; -fx-background-color: transparent;");

        VBox areaCentral = new VBox(14, topo, scroll);
        areaCentral.setPadding(new Insets(20));
        areaCentral.setAlignment(Pos.TOP_CENTER);
        root.setCenter(areaCentral);

        return root;
    }

    private void abrirArenaDuelo() {
        ArenaView arena = new ArenaView(cartas, () -> stage.getScene().setRoot(criarTelaCatalogo()));
        stage.getScene().setRoot(arena);
    }

    public static void main(String[] args) {
        launch(args);
    }
}