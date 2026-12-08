package view;

import dao.CartaDAO;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.PerspectiveCamera;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.Carta;
import model.Deck;

import java.util.List;

public class MasterDuelApp extends Application {
    private Stage stage;
    private CartaDAO cartaDAO;
    private Deck deck;
    private List<Carta> cartas;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        this.cartaDAO = new CartaDAO();
        this.cartaDAO.inicializarBanco();

        this.cartas = cartaDAO.listarTodas();
        this.deck = new Deck("Deck Principal", "Kaua");
        this.deck.setCartas(cartas);

        Scene scene = new Scene(criarTelaCatalogo(), 1280, 720);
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

        // Cabeçalho com título e botões de ação
        Label titulo = new Label("CATÁLOGO & DECK (" + cartas.size() + " cartas)");
        titulo.setStyle("-fx-text-fill: #f0c95c; -fx-font-size: 20px; -fx-font-weight: bold;");

        Button btnNovaCarta = new Button("+ NOVA CARTA");
        btnNovaCarta.setStyle("-fx-background-color: #2b6cb0; -fx-text-fill: white; -fx-font-size: 13px; " +
                "-fx-font-weight: bold; -fx-padding: 10 16; -fx-background-radius: 8; -fx-cursor: hand;");

        Button btnIniciarDuelo = new Button("⚔ INICIAR DUELO (4000 LP)");
        btnIniciarDuelo.setStyle("-fx-background-color: linear-gradient(to bottom, #f6e05e, #d69e2e); " +
                "-fx-text-fill: #1a202c; -fx-font-size: 14px; -fx-font-weight: bold; " +
                "-fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;");
        btnIniciarDuelo.setOnAction(e -> abrirArenaDuelo());

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        HBox topo = new HBox(12, titulo, espaco, btnNovaCarta, btnIniciarDuelo);
        topo.setAlignment(Pos.CENTER_LEFT);

        // Barra de Busca e Diagnóstico do Deck
        TextField txtBusca = new TextField();
        txtBusca.setPromptText("Buscar carta por nome...");
        txtBusca.setPrefWidth(260);
        txtBusca.setStyle("-fx-background-color: #16202c; -fx-text-fill: white; -fx-prompt-text-fill: #718096; " +
                "-fx-border-color: #2d3748; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 8;");

        Label lblPoderTotal = new Label();
        lblPoderTotal.setStyle("-fx-text-fill: #68d391; -fx-font-size: 13px; -fx-font-weight: bold;");

        Label lblRiscoBrick = new Label();
        lblRiscoBrick.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");

        Runnable atualizarDiagnostico = () -> {
            double poder = deck.calcularPoderTotalDeck();
            double risco = deck.calcularRiscoBrick();
            lblPoderTotal.setText(String.format("Poder Acumulado: %.1f", poder));
            lblRiscoBrick.setText(String.format("Risco de Brick (Nv.5+): %.1f%%", risco));
            lblRiscoBrick.setStyle(risco > 30.0
                    ? "-fx-text-fill: #fc8181; -fx-font-size: 13px; -fx-font-weight: bold;"
                    : "-fx-text-fill: #63b3ed; -fx-font-size: 13px; -fx-font-weight: bold;");
        };
        atualizarDiagnostico.run();

        Region espacoBarra = new Region();
        HBox.setHgrow(espacoBarra, Priority.ALWAYS);

        HBox barraInfo = new HBox(16, txtBusca, espacoBarra, lblPoderTotal, lblRiscoBrick);
        barraInfo.setPadding(new Insets(10, 14, 10, 14));
        barraInfo.setAlignment(Pos.CENTER_LEFT);
        barraInfo.setStyle("-fx-background-color: #111923; -fx-border-color: #263648; -fx-border-radius: 8; -fx-background-radius: 8;");

        // Grade de cartas
        FlowPane gradeCartas = new FlowPane(16, 16);
        gradeCartas.setPadding(new Insets(12));
        gradeCartas.setAlignment(Pos.TOP_CENTER);

        Runnable renderizarGrade = () -> {
            gradeCartas.getChildren().clear();
            String termo = txtBusca.getText().trim();
            List<Carta> listaExibida = termo.isEmpty() ? cartas : deck.buscarPorNome(termo);
            for (Carta carta : listaExibida) {
                gradeCartas.getChildren().add(new CartaView(carta, painelInspetor::exibirCarta));
            }
        };
        renderizarGrade.run();

        txtBusca.textProperty().addListener((obs, antigo, novo) -> renderizarGrade.run());

        btnNovaCarta.setOnAction(e -> CadastroCartaModal.exibir(stage, cartaDAO, () -> {
            this.cartas = cartaDAO.listarTodas();
            this.deck.setCartas(this.cartas);
            titulo.setText("CATÁLOGO & DECK (" + cartas.size() + " cartas)");
            atualizarDiagnostico.run();
            renderizarGrade.run();
        }));

        ScrollPane scroll = new ScrollPane(gradeCartas);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #0d131a; -fx-background-color: transparent;");

        VBox areaCentral = new VBox(12, topo, barraInfo, scroll);
        areaCentral.setPadding(new Insets(18));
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