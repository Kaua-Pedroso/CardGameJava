package dao;

import model.Carta;
import model.CartaMagica;
import model.CartaMonstro;
import model.Raridade;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartaDAO {
    // DB_CLOSE_DELAY=-1 mantém o banco em memória ativo enquanto o programa estiver rodando
    private static final String URL = "jdbc:h2:mem:yugioh;DB_CLOSE_DELAY=-1";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public void inicializarBanco() {
        try (Connection conn = conectar();
             Statement stmt = conn.createStatement()) {

            stmt.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
            stmt.execute("RUNSCRIPT FROM 'classpath:data.sql'");

        } catch (SQLException e) {
            System.out.println("Erro ao inicializar banco H2: " + e.getMessage());
        }
    }

    public void cadastrar(Carta carta) {
        String sql = """
                INSERT INTO carta (
                    tipo_carta, nome, codigo, raridade,
                    nivel, ataque, defesa, atributo,
                    tipo_magica, bonus_ataque, velocidade_spell
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(2, carta.getNome());
            ps.setString(3, carta.getCodigo());
            ps.setString(4, carta.getRaridade().name());

            if (carta instanceof CartaMonstro monstro) {
                ps.setString(1, "MONSTRO");
                ps.setInt(5, monstro.getNivel());
                ps.setInt(6, monstro.getAtaque());
                ps.setInt(7, monstro.getDefesa());
                ps.setString(8, monstro.getAtributo());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.INTEGER);
            } else if (carta instanceof CartaMagica magica) {
                ps.setString(1, "MAGICA");
                ps.setNull(5, Types.INTEGER);
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.VARCHAR);
                ps.setString(9, magica.getTipoMagica());
                ps.setInt(10, magica.getBonusAtaque());
                ps.setInt(11, magica.getVelocidadeSpell());
            }

            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Erro ao cadastrar carta: " + e.getMessage());
        }
    }

    public List<Carta> listarTodas() {
        List<Carta> cartas = new ArrayList<>();
        String sql = "SELECT * FROM carta";

        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Integer id = rs.getInt("id");
                String tipo = rs.getString("tipo_carta");
                String nome = rs.getString("nome");
                String codigo = rs.getString("codigo");
                Raridade raridade = Raridade.valueOf(rs.getString("raridade"));

                if ("MONSTRO".equalsIgnoreCase(tipo)) {
                    cartas.add(new CartaMonstro(
                            id, nome, codigo, raridade,
                            rs.getInt("nivel"),
                            rs.getInt("ataque"),
                            rs.getInt("defesa"),
                            rs.getString("atributo")
                    ));
                } else if ("MAGICA".equalsIgnoreCase(tipo)) {
                    cartas.add(new CartaMagica(
                            id, nome, codigo, raridade,
                            rs.getString("tipo_magica"),
                            rs.getInt("bonus_ataque"),
                            rs.getInt("velocidade_spell")
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao listar cartas: " + e.getMessage());
        }

        return cartas;
    }
}