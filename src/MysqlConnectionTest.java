import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class MysqlConnectionTest {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/test?useSSL=false&serverTimezone=Asia/Taipei&characterEncoding=utf8";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    public static void main(String[] args) {
        String url = getConfig("MYSQL_URL", DEFAULT_URL);
        String user = getConfig("MYSQL_USER", DEFAULT_USER);
        String password = getConfig("MYSQL_PASSWORD", DEFAULT_PASSWORD);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver was not found. Put mysql-connector-j jar in the lib folder.");
            System.out.println("Example: lib/mysql-connector-j-9.7.0.jar");
            return;
        }

        try (Connection connection = DriverManager.getConnection(url, user, password);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT DATABASE() AS db_name, NOW() AS server_time")) {

            if (resultSet.next()) {
                System.out.println("MySQL connection succeeded.");
                System.out.println("Current database: " + resultSet.getString("db_name"));
                System.out.println("Server time: " + resultSet.getString("server_time"));
            }
        } catch (SQLException e) {
            System.out.println("MySQL connection failed.");
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static String getConfig(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value.trim();
    }
}
