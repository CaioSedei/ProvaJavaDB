
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner s = new Scanner(System.in);
        RoboDAO dao;
        ArrayList<Robo> robos;
        try {
            dao = new RoboDAO();
            robos = dao.listarTodos();
            // Banco vazio: grava os robôs iniciais
        } catch (SQLException e) {
            System.out.println("Não foi possível iniciar o campeonato: " + e.getMessage());
            s.close();
            return;
        }

        int opt = -1;
        do {
            System.out.println("==== Rinha de robos ====");
            System.out.println("0. Sair");
            System.out.println("1. Cadastrar robô");
            System.out.println("2. Consultar robô");
            System.out.println("3. Realizar um combate");
            System.out.println("4. Recuperar energia");
            System.out.println("5. Executar uma rodada geral");
            System.out.println("6. Exibir a classificação");
            System.out.println("7. Emitir estatísticas");
            System.out.println("8. Excluir participante");
            System.out.println("9. Listar robôs");
            System.out.println("Digite a operação: ");
            opt = buscarOperacao(s);
            switch (opt) {
                case 0:
                    System.out.println("Adeus!");
                    break;
                case 1:
                    Campeonato.cadastrar(s, robos, dao);
                    break;
                case 2:
                    Campeonato.consultar(s, robos);
                    break;
                case 3:
                    Campeonato.iniciarCombate(s, robos, dao);
                    break;
                case 4:
                    Campeonato.recuperarEnergia(s, robos, dao);
                    break;
                case 5:
                    Campeonato.rodadaGeral(robos, dao);
                    break;
                case 6:
                    Campeonato.classificacaoGeral(robos);
                    break;
                case 7:
                    Campeonato.estatisticas(robos);
                    break;
                case 8:
                    Campeonato.excluirRobo(s, robos, dao);
                    break;
                case 9:
                    Campeonato.listar(robos);
                    break;
            }

        } while (opt != 0);

        s.close();
    }

    public static int buscarOperacao(Scanner s) {
        int opt = -1;
        do {
            try {
                opt = s.nextInt();
            } catch (InputMismatchException e) {
                s.next();
                System.out.println("Operação inválida");
                opt = -1;
            }
        } while (opt < 0);
        s.nextLine();

        return opt;
    }
}