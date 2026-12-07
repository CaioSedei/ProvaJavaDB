public class RoboOfensivo extends Robo {
    public RoboOfensivo(int codigo, String nome, int ataque, int defesa) {
        super(codigo, nome, ataque, defesa);
    }

    public RoboOfensivo(int codigo, String nome, int ataque, int defesa, int energiaAtual,
            int vitorias, int derrotas, int pontos, int totalCombates) {
        super(codigo, nome, ataque, defesa, energiaAtual, vitorias, derrotas, pontos, totalCombates);
    }

    @Override
    public String getTipo() {
        return "Ofensivo";
    }

    @Override
    public int getBonusAtaque() {
        return 5;
    }
}