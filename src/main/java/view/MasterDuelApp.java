package view;

import dao.CartaDAO;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Carta;

import java.util.List;

public class MasterDuelApp extends Application {

    @Override
    public void start(Stage stage) {
        // Inicializa o banco H2 e carrega as 14 cartas iniciais
        CartaDAO cartaDAO = new CartaDAO();
        cartaDAO.inicializarBanco();
        List<Carta> cartas = cartaDAO.listarTodas();

        // Estrutura principal da arena
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0d131a;");

        Label titulo = new Label("YU-GI-OH! MASTER DUEL — ARENA JAVA");
        titulo.setStyle("-fx-text-fill: #f0c95c; -fx-font-size: 26px; -fx-font-weight: bold;");

        Label subtitulo = new Label("Banco H2 conectado com sucesso! Cartas prontas para duelo: " + cartas.size());
        subtitulo.setStyle("-fx-text-fill: #a8c0d6; -fx-font-size: 15px;");

        VBox centro = new VBox(12, titulo, subtitulo);
        centro.setAlignment(Pos.CENTER);
        root.setCenter(centro);

        Scene scene = new Scene(root, 1280, 720);
        stage.setTitle("CardGameJava - Master Duel Edition");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}