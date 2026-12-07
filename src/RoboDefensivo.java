public class RoboDefensivo extends Robo {
    public RoboDefensivo(int codigo, String nome, int ataque, int defesa) {
        super(codigo, nome, ataque, defesa);
    }

    public RoboDefensivo(int codigo, String nome, int ataque, int defesa, int energiaAtual,
            int vitorias, int derrotas, int pontos, int totalCombates) {
        super(codigo, nome, ataque, defesa, energiaAtual, vitorias, derrotas, pontos, totalCombates);
    }

    @Override
    public String getTipo() {
        return "Defensivo";
    }

    @Override
    public int ajustarDanoRecebido(int dano) {
        int reduzido = dano - 3;
        if (reduzido < 2) {
            reduzido = 2;
        }
        return reduzido;
    }
}