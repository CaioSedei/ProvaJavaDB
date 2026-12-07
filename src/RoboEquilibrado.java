public class RoboEquilibrado extends Robo {
    public RoboEquilibrado(int codigo, String nome, int ataque, int defesa) {
        super(codigo, nome, ataque, defesa);
    }

    public RoboEquilibrado(int codigo, String nome, int ataque, int defesa, int energiaAtual,
            int vitorias, int derrotas, int pontos, int totalCombates) {
        super(codigo, nome, ataque, defesa, energiaAtual, vitorias, derrotas, pontos, totalCombates);
    }

    @Override
    public String getTipo() {
        return "Equilibrado";
    }
}