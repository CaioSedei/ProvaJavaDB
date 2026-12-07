import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Conexao {
    private static final String URL_PADRAO =
            "jdbc:mysql://localhost:3306/rinha_robos?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true";

    private Conexao() {
    }

    public static Connection obterConexao() throws SQLException {
        Properties propriedades = new Properties();
        try (FileInputStream arquivo = new FileInputStream("config.properties")) {
            propriedades.load(arquivo);
        } catch (IOException e) {
            // O arquivo é opcional; podem ser usadas as configurações padrão/ambiente.
        }

        String url = obterConfiguracao("CAMPEONATO_DB_URL", "db.url", URL_PADRAO, propriedades);
        String usuario = obterConfiguracao("CAMPEONATO_DB_USER", "db.user", "", propriedades);
        String senha = obterConfiguracao("CAMPEONATO_DB_PASSWORD", "db.password", "", propriedades);

        try {
            if (usuario.isBlank()) {
                return DriverManager.getConnection(url);
            }
            return DriverManager.getConnection(url, usuario, senha);
        } catch (SQLException e) {
            throw new SQLException("Não foi possível conectar ao MySQL. Confira se o servidor está iniciado, "
                    + "se o banco 'rinha_robos' existe e se usuário/senha estão corretos. Detalhe: "
                    + e.getMessage(), e);
        }
    }

    private static String obterConfiguracao(String variavelAmbiente, String propriedade,
                                           String valorPadrao, Properties propriedades) {
        String valor = System.getenv(variavelAmbiente);
        if (valor == null || valor.isBlank()) {
            valor = propriedades.getProperty(propriedade, valorPadrao);
        }
        return valor == null ? valorPadrao : valor.trim();
    }
}
