import java.sql.*;
import java.util.ArrayList;

public class RoboDAO {
    public RoboDAO() throws SQLException {
        criarTabelaSeNecessario();
    }

    private void criarTabelaSeNecessario() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS robo ("
                + "codigo INT PRIMARY KEY,"
                + "nome VARCHAR(100) NOT NULL,"
                + "ataque INT NOT NULL,"
                + "defesa INT NOT NULL,"
                + "energia INT NOT NULL,"
                + "vitorias INT NOT NULL DEFAULT 0,"
                + "derrotas INT NOT NULL DEFAULT 0,"
                + "total_combates INT NOT NULL DEFAULT 0,"
                + "pontos INT NOT NULL DEFAULT 0,"
                + "tipo VARCHAR(20) NOT NULL,"
                + "CONSTRAINT chk_robo_codigo CHECK (codigo > 0),"
                + "CONSTRAINT chk_robo_nome CHECK (CHAR_LENGTH(TRIM(nome)) > 0),"
                + "CONSTRAINT chk_robo_ataque CHECK (ataque BETWEEN 10 AND 30),"
                + "CONSTRAINT chk_robo_defesa CHECK (defesa BETWEEN 0 AND 20),"
                + "CONSTRAINT chk_robo_energia CHECK (energia BETWEEN 0 AND 100),"
                + "CONSTRAINT chk_robo_vitorias CHECK (vitorias >= 0),"
                + "CONSTRAINT chk_robo_derrotas CHECK (derrotas >= 0),"
                + "CONSTRAINT chk_robo_total CHECK (total_combates >= 0),"
                + "CONSTRAINT chk_robo_pontos CHECK (pontos >= 0),"
                + "CONSTRAINT chk_robo_tipo CHECK (tipo IN ('Ofensivo','Defensivo','Equilibrado'))"
                + ") ENGINE=InnoDB";
        try (Connection con = Conexao.obterConexao();
             Statement stmt = con.createStatement()) {
            stmt.execute(sql);
        }
    }

    public void inserir(Robo robo) throws SQLException {
        String sql = "INSERT INTO robo "
                + "(codigo,nome,ataque,defesa,energia,vitorias,derrotas,total_combates,pontos,tipo) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = Conexao.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, robo);
            ps.executeUpdate();
        }
    }

    public ArrayList<Robo> listarTodos() throws SQLException {
        ArrayList<Robo> robos = new ArrayList<>();
        String sql = "SELECT * FROM robo ORDER BY codigo";
        try (Connection con = Conexao.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) robos.add(reconstruir(rs));
        }
        return robos;
    }

    public void atualizar(Robo robo) throws SQLException {
        String sql = "UPDATE robo SET nome=?,ataque=?,defesa=?,energia=?,"
                + "vitorias=?,derrotas=?,total_combates=?,pontos=?,tipo=? WHERE codigo=?";
        try (Connection con = Conexao.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, robo.getNome());
            ps.setInt(2, robo.getAtaque());
            ps.setInt(3, robo.getDefesa());
            ps.setInt(4, robo.getEnergiaAtual());
            ps.setInt(5, robo.getVitorias());
            ps.setInt(6, robo.getDerrotas());
            ps.setInt(7, robo.getTotalCombates());
            ps.setInt(8, robo.getPontos());
            ps.setString(9, robo.getTipo());
            ps.setInt(10, robo.getCodigo());
            if (ps.executeUpdate() != 1) throw new SQLException("Robô não encontrado para atualização.");
        }
    }

    // Os dois UPDATEs pertencem à mesma transação: ambos confirmam ou ambos são desfeitos.
    public void atualizarDois(Robo primeiro, Robo segundo) throws SQLException {
        String sql = "UPDATE robo SET energia=?,vitorias=?,derrotas=?,total_combates=?,pontos=? WHERE codigo=?";
        try (Connection con = Conexao.obterConexao()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                atualizarEstado(ps, primeiro);
                atualizarEstado(ps, segundo);
                con.commit();
            } catch (SQLException e) {
                try {
                    con.rollback();
                } catch (SQLException erroRollback) {
                    e.addSuppressed(erroRollback);
                }
                throw e;
            } finally {
                try {
                    con.setAutoCommit(true);
                } catch (SQLException ignored) {
                    // A conexão será fechada pelo try-with-resources.
                }
            }
        }
    }

    private void atualizarEstado(PreparedStatement ps, Robo robo) throws SQLException {
        ps.setInt(1, robo.getEnergiaAtual());
        ps.setInt(2, robo.getVitorias());
        ps.setInt(3, robo.getDerrotas());
        ps.setInt(4, robo.getTotalCombates());
        ps.setInt(5, robo.getPontos());
        ps.setInt(6, robo.getCodigo());
        if (ps.executeUpdate() != 1) {
            throw new SQLException("Falha ao atualizar o robô de código " + robo.getCodigo());
        }
    }

    public void excluir(int codigo) throws SQLException {
        String sql = "DELETE FROM robo WHERE codigo = ?";
        try (Connection con = Conexao.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            if (ps.executeUpdate() != 1) throw new SQLException("Robô não encontrado para exclusão.");
        }
    }

    private void preencher(PreparedStatement ps, Robo robo) throws SQLException {
        ps.setInt(1, robo.getCodigo());
        ps.setString(2, robo.getNome());
        ps.setInt(3, robo.getAtaque());
        ps.setInt(4, robo.getDefesa());
        ps.setInt(5, robo.getEnergiaAtual());
        ps.setInt(6, robo.getVitorias());
        ps.setInt(7, robo.getDerrotas());
        ps.setInt(8, robo.getTotalCombates());
        ps.setInt(9, robo.getPontos());
        ps.setString(10, robo.getTipo());
    }

    private Robo reconstruir(ResultSet rs) throws SQLException {
        int codigo = rs.getInt("codigo");
        String nome = rs.getString("nome");
        int ataque = rs.getInt("ataque");
        int defesa = rs.getInt("defesa");
        int energia = rs.getInt("energia");
        int vitorias = rs.getInt("vitorias");
        int derrotas = rs.getInt("derrotas");
        int totalCombates = rs.getInt("total_combates");
        int pontos = rs.getInt("pontos");
        String tipo = rs.getString("tipo");

        // A seleção do tipo ocorre somente na reconstrução, não no cálculo do dano.
        switch (tipo) {
            case "Ofensivo":
                return new RoboOfensivo(codigo, nome, ataque, defesa,
                        energia, vitorias, derrotas, pontos, totalCombates);
            case "Defensivo":
                return new RoboDefensivo(codigo, nome, ataque, defesa,
                        energia, vitorias, derrotas, pontos, totalCombates);
            case "Equilibrado":
                return new RoboEquilibrado(codigo, nome, ataque, defesa,
                        energia, vitorias, derrotas, pontos, totalCombates);
            default:
                throw new SQLException("Tipo de robô desconhecido no banco: " + tipo);
        }
    }
}
