import dao.CartaDAO;
import model.*;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner leitor = new Scanner(System.in);
        CartaDAO cartaDAO = new CartaDAO();

        // Cria a tabela e insere as 14 cartas iniciais no banco H2 em memória
        cartaDAO.inicializarBanco();

        Deck deck = new Deck("Deck Principal", "Kaua");
        deck.setCartas(cartaDAO.listarTodas());

        Duelo duelo = new Duelo();
        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n================ YU-GI-OH! DECK & DUELO ================");
            System.out.println("1 - Listar todas as cartas cadastradas");
            System.out.println("2 - Cadastrar nova Carta Monstro");
            System.out.println("3 - Cadastrar nova Carta Mágica");
            System.out.println("4 - Buscar carta por nome");
            System.out.println("5 - Listar monstros que exigem tributo (Nível 5+)");
            System.out.println("6 - Diagnóstico do Deck (Poder Total e Risco de Brick)");
            System.out.println("7 - Iniciar Duelo contra CPU (4000 LP)");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opção: ");

            opcao = leitor.nextInt();
            leitor.nextLine(); // limpa o Enter

            switch (opcao) {
                case 1 -> {
                    System.out.println("\n--- CARTAS NO BANCO (" + deck.getCartas().size() + ") ---");
                    for (Carta c : deck.getCartas()) {
                        System.out.println("ID " + c.getId() + " | " + c.exibirResumo());
                    }
                }
                case 2 -> {
                    System.out.println("\n--- CADASTRAR CARTA MONSTRO ---");
                    System.out.print("Nome do monstro: ");
                    String nome = leitor.nextLine();

                    System.out.print("Código (ex: LOB-005): ");
                    String codigo = leitor.nextLine();

                    Raridade raridade = escolherRaridade(leitor);

                    System.out.print("Nível (1 a 12): ");
                    int nivel = leitor.nextInt();

                    System.out.print("Ataque (ATK): ");
                    int ataque = leitor.nextInt();

                    System.out.print("Defesa (DEF): ");
                    int defesa = leitor.nextInt();
                    leitor.nextLine(); // limpa o Enter

                    System.out.print("Atributo (ex: TREVAS, LUZ, FOGO, TERRA): ");
                    String atributo = leitor.nextLine().toUpperCase();

                    CartaMonstro novoMonstro = new CartaMonstro(
                            null, nome, codigo, raridade, nivel, ataque, defesa, atributo
                    );

                    cartaDAO.cadastrar(novoMonstro);
                    deck.setCartas(cartaDAO.listarTodas());
                    System.out.println("Monstro cadastrado no banco com sucesso!");
                }
                case 3 -> {
                    System.out.println("\n--- CADASTRAR CARTA MÁGICA ---");
                    System.out.print("Nome da mágica: ");
                    String nome = leitor.nextLine();

                    System.out.print("Código (ex: LOB-099): ");
                    String codigo = leitor.nextLine();

                    Raridade raridade = escolherRaridade(leitor);

                    System.out.print("Tipo de mágica (EQUIPAMENTO, RAPIDA, CAMPO, NORMAL): ");
                    String tipoMagica = leitor.nextLine().toUpperCase();

                    System.out.print("Bônus de Ataque (+ATK): ");
                    int bonusAtaque = leitor.nextInt();

                    System.out.print("Velocidade Spell (1 ou 2): ");
                    int velocidadeSpell = leitor.nextInt();
                    leitor.nextLine(); // limpa o Enter

                    CartaMagica novaMagica = new CartaMagica(
                            null, nome, codigo, raridade, tipoMagica, bonusAtaque, velocidadeSpell
                    );

                    cartaDAO.cadastrar(novaMagica);
                    deck.setCartas(cartaDAO.listarTodas());
                    System.out.println("Carta mágica cadastrada no banco com sucesso!");
                }
                case 4 -> {
                    System.out.print("\nDigite o nome (ou parte do nome) da carta: ");
                    String termo = leitor.nextLine();

                    List<Carta> encontradas = deck.buscarPorNome(termo);
                    if (encontradas.isEmpty()) {
                        System.out.println("Nenhuma carta encontrada com '" + termo + "'.");
                    } else {
                        System.out.println("\n--- RESULTADO DA BUSCA ---");
                        for (Carta c : encontradas) {
                            System.out.println("ID " + c.getId() + " | " + c.exibirResumo());
                        }
                    }
                }
                case 5 -> {
                    List<CartaMonstro> monstrosTributo = deck.buscarMonstrosComTributo();
                    System.out.println("\n--- MONSTROS QUE EXIGEM TRIBUTO (" + monstrosTributo.size() + ") ---");
                    for (CartaMonstro m : monstrosTributo) {
                        System.out.println("ID " + m.getId() + " | " + m.exibirResumo());
                    }
                }
                case 6 -> {
                    double poderTotal = deck.calcularPoderTotalDeck();
                    double riscoBrick = deck.calcularRiscoBrick();

                    System.out.println("\n--- DIAGNÓSTICO DO DECK ---");
                    System.out.println("Total de cartas: " + deck.getCartas().size());
                    System.out.printf("Poder de Duelo acumulado: %.1f%n", poderTotal);
                    System.out.printf("Risco de Brick (monstros Nv. 5+): %.1f%%%n", riscoBrick);

                    if (riscoBrick > 30.0) {
                        System.out.println("ALERTA: Muitos monstros pesados! Alta chance de mão travada.");
                    } else {
                        System.out.println("STATUS: Deck equilibrado para invocação nos primeiros turnos.");
                    }
                }
                case 7 -> duelo.iniciarDuelo(deck.getCartas());
                case 0 -> System.out.println("Encerrando o sistema...");
                default -> System.out.println("Opção inválida! Tente novamente.");
            }
        }

        leitor.close();
    }

    private static Raridade escolherRaridade(Scanner leitor) {
        System.out.println("Raridade: 1-COMUM | 2-RARA | 3-SUPER_RARA | 4-ULTRA_RARA");
        System.out.print("Escolha (1 a 4): ");
        int op = leitor.nextInt();
        leitor.nextLine(); // limpa o Enter

        return switch (op) {
            case 2 -> Raridade.RARA;
            case 3 -> Raridade.SUPER_RARA;
            case 4 -> Raridade.ULTRA_RARA;
            default -> Raridade.COMUM;
        };
    }
}