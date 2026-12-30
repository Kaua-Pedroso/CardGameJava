package view;

import dao.CartaDAO;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Carta;

import java.util.List;

public class MasterDuelApp extends Application {
    private Scene cenaPrincipal;
    private List<Carta> cartas;

    @Override
    public void start(Stage stage) {
        CartaDAO cartaDAO = new CartaDAO();
        cartaDAO.inicializarBanco();
        this.cartas = cartaDAO.listarTodas();

        MenuInicialView menu = new MenuInicialView(cartas, this::abrirArena);
        this.cenaPrincipal = new Scene(menu, 1200, 640);

        stage.setTitle("CardGameJava - Master Duel Edition");
        stage.setMinWidth(1024);
        stage.setMinHeight(600);
        stage.setScene(cenaPrincipal);
        stage.setMaximized(true); // ocupa a área útil, sem passar da tela
        stage.show();
    }

    private void abrirArena() {
        ArenaView arena = new ArenaView(cartas, this::mostrarMenuInicial);
        cenaPrincipal.setRoot(arena);
    }

    private void mostrarMenuInicial() {
        MenuInicialView menu = new MenuInicialView(cartas, this::abrirArena);
        cenaPrincipal.setRoot(menu);
    }

    public static void main(String[] args) {
        launch(args);
    }
}