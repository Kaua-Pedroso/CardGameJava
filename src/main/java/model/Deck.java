package model;

import java.util.ArrayList;
import java.util.List;

public class Deck {
    private String nomeDeck;
    private String duelista;
    private List<Carta> cartas;

    public Deck(String nomeDeck, String duelista) {
        this.nomeDeck = nomeDeck;
        this.duelista = duelista;
        this.cartas = new ArrayList<>();
    }

    public void adicionarCarta(Carta carta) {
        if (cartas.size() >= 60) {
            System.out.println("Limite máximo de 60 cartas no deck atingido!");
            return;
        }
        cartas.add(carta);
    }

    public List<Carta> buscarPorNome(String termo) {
        List<Carta> cartasEncontradas = new ArrayList<>();
        for (Carta carta : cartas) {
            if (carta.getNome().toLowerCase().contains(termo.toLowerCase())) {
                cartasEncontradas.add(carta);
            }
        }
        return cartasEncontradas;
    }

    public List<CartaMonstro> buscarMonstrosComTributo() {
        List<CartaMonstro> monstrosTributo = new ArrayList<>();
        for (Carta carta : cartas) {
            if (carta instanceof CartaMonstro monstro && monstro.exigeTributo()) {
                monstrosTributo.add(monstro);
            }
        }
        return monstrosTributo;
    }

    public Double calcularRiscoBrick() {
        if (cartas.isEmpty()) {
            return 0.0;
        }
        int qtdTributo = buscarMonstrosComTributo().size();
        return (qtdTributo * 100.0) / cartas.size();
    }

    public Double calcularPoderTotalDeck() {
        double total = 0.0;
        for (Carta carta : cartas) {
            total += carta.calcularPoderDuelo();
        }
        return total;
    }

    public String getNomeDeck() {
        return nomeDeck;
    }

    public String getDuelista() {
        return duelista;
    }

    public List<Carta> getCartas() {
        return cartas;
    }

    public void setCartas(List<Carta> cartas) {
        this.cartas = cartas;
    }
}