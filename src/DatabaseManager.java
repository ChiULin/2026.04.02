import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/1150513db?useSSL=false&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=Asia/Taipei&useUnicode=true&characterEncoding=UTF-8";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "kiki1170";

    private final String url;
    private final String user;
    private final String password;

    public DatabaseManager() {
        url = getConfig("MYSQL_URL", DEFAULT_URL);
        user = getConfig("MYSQL_USER", DEFAULT_USER);
        password = getConfig("MYSQL_PASSWORD", DEFAULT_PASSWORD);
    }

    public void initialize() throws SQLException {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS players ("
                            + "id INT PRIMARY KEY AUTO_INCREMENT,"
                            + "player_name VARCHAR(50) NOT NULL UNIQUE,"
                            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                            + ")"
            );

            statement.executeUpdate(
                    "INSERT IGNORE INTO players (id, player_name) VALUES (1, 'player1')"
            );

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS pet_status ("
                            + "id INT PRIMARY KEY,"
                            + "player_id INT NOT NULL DEFAULT 1,"
                            + "pet_name VARCHAR(50) NOT NULL,"
                            + "hunger INT NOT NULL,"
                            + "happiness INT NOT NULL,"
                            + "health INT NOT NULL,"
                            + "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
                            + ") DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci"
            );

            addColumnIfMissing(
                    connection,
                    "pet_status",
                    "player_id",
                    "ALTER TABLE pet_status ADD COLUMN player_id INT NOT NULL DEFAULT 1 AFTER id"
            );

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS action_logs ("
                            + "id INT PRIMARY KEY AUTO_INCREMENT,"
                            + "pet_id INT NOT NULL,"
                            + "action_name VARCHAR(30) NOT NULL,"
                            + "hunger INT NOT NULL,"
                            + "happiness INT NOT NULL,"
                            + "health INT NOT NULL,"
                            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                            + ") DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci"
            );

            statement.executeUpdate(
                    "ALTER TABLE players CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci"
            );
            statement.executeUpdate(
                    "ALTER TABLE pet_status CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci"
            );
            statement.executeUpdate(
                    "ALTER TABLE action_logs CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci"
            );
        }
    }

    public int findOrCreatePlayer(String playerName) throws SQLException {
        String normalizedName = playerName.trim();
        if (normalizedName.isEmpty()) {
            normalizedName = "player1";
        }

        Integer existingPlayerId = findPlayerId(normalizedName);
        if (existingPlayerId != null) {
            return existingPlayerId;
        }

        String insertSql = "INSERT INTO players (player_name) VALUES (?)";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, normalizedName);
            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        Integer createdPlayerId = findPlayerId(normalizedName);
        if (createdPlayerId == null) {
            throw new SQLException("Unable to create player: " + normalizedName);
        }
        return createdPlayerId;
    }

    public List<PetStatus> loadPetsByPlayer(int playerId) throws SQLException {
        List<PetStatus> pets = new ArrayList<>();
        String selectSql = "SELECT id, pet_name, hunger, happiness, health "
                + "FROM pet_status WHERE player_id = ? ORDER BY id";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(selectSql)) {
            statement.setInt(1, playerId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    pets.add(new PetStatus(
                            resultSet.getInt("id"),
                            resultSet.getString("pet_name"),
                            resultSet.getInt("hunger"),
                            resultSet.getInt("happiness"),
                            resultSet.getInt("health")
                    ));
                }
            }
        }

        return pets;
    }

    public PetStatus createPet(int playerId, String petName) throws SQLException {
        int id = nextPetId();
        String normalizedPetName = petName.trim();
        if (normalizedPetName.isEmpty()) {
            normalizedPetName = "my_pet";
        }

        PetStatus petStatus = new PetStatus(id, normalizedPetName, 50, 50, 100);
        String sql = "INSERT INTO pet_status (id, player_id, pet_name, hunger, happiness, health) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, petStatus.getId());
            statement.setInt(2, playerId);
            statement.setString(3, petStatus.getPetName());
            statement.setInt(4, petStatus.getHunger());
            statement.setInt(5, petStatus.getHappiness());
            statement.setInt(6, petStatus.getHealth());
            statement.executeUpdate();
        }

        logAction(petStatus, "create");
        return petStatus;
    }

    public PetStatus loadOrCreateDefaultPet() throws SQLException {
        int playerId = findOrCreatePlayer("player1");
        List<PetStatus> pets = loadPetsByPlayer(playerId);
        if (!pets.isEmpty()) {
            return pets.get(0);
        }
        return createPet(playerId, "my_pet");
    }

    public PetStatus loadPet(int petId) throws SQLException {
        String selectSql = "SELECT id, pet_name, hunger, happiness, health FROM pet_status WHERE id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(selectSql)) {
            statement.setInt(1, petId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new PetStatus(
                            resultSet.getInt("id"),
                            resultSet.getString("pet_name"),
                            resultSet.getInt("hunger"),
                            resultSet.getInt("happiness"),
                            resultSet.getInt("health")
                    );
                }
            }
        }

        throw new SQLException("Pet not found: " + petId);
    }

    public void save(PetStatus petStatus, String actionName) throws SQLException {
        save(petStatus);
        logAction(petStatus, actionName);
    }

    public void renamePet(PetStatus petStatus, String newName) throws SQLException {
        petStatus.setPetName(newName);
        save(petStatus, "rename");
    }

    public void save(PetStatus petStatus) throws SQLException {
        String sql = "INSERT INTO pet_status (id, pet_name, hunger, happiness, health) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "pet_name = VALUES(pet_name), "
                + "hunger = VALUES(hunger), "
                + "happiness = VALUES(happiness), "
                + "health = VALUES(health)";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, petStatus.getId());
            statement.setString(2, petStatus.getPetName());
            statement.setInt(3, petStatus.getHunger());
            statement.setInt(4, petStatus.getHappiness());
            statement.setInt(5, petStatus.getHealth());
            statement.executeUpdate();
        }
    }

    public List<String> loadRecentLogs(int petId, int limit) throws SQLException {
        List<String> logs = new ArrayList<>();
        String sql = "SELECT action_name, hunger, happiness, health, created_at "
                + "FROM action_logs WHERE pet_id = ? ORDER BY id DESC LIMIT ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, petId);
            statement.setInt(2, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    logs.add(resultSet.getString("created_at")
                            + " | " + resultSet.getString("action_name")
                            + " | hunger=" + resultSet.getInt("hunger")
                            + ", happiness=" + resultSet.getInt("happiness")
                            + ", health=" + resultSet.getInt("health"));
                }
            }
        }

        return logs;
    }

    private Integer findPlayerId(String playerName) throws SQLException {
        String sql = "SELECT id FROM players WHERE player_name = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, playerName);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("id");
                }
            }
        }

        return null;
    }

    private int nextPetId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(id), 0) + 1 AS next_id FROM pet_status";

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            resultSet.next();
            return resultSet.getInt("next_id");
        }
    }

    private void logAction(PetStatus petStatus, String actionName) throws SQLException {
        String sql = "INSERT INTO action_logs (pet_id, action_name, hunger, happiness, health) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, petStatus.getId());
            statement.setString(2, actionName);
            statement.setInt(3, petStatus.getHunger());
            statement.setInt(4, petStatus.getHappiness());
            statement.setInt(5, petStatus.getHealth());
            statement.executeUpdate();
        }
    }

    private void addColumnIfMissing(Connection connection, String tableName, String columnName, String alterSql)
            throws SQLException {
        if (hasColumn(connection, tableName, columnName)) {
            return;
        }

        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(alterSql);
        }
    }

    private boolean hasColumn(Connection connection, String tableName, String columnName) throws SQLException {
        try (ResultSet resultSet = connection.getMetaData().getColumns(null, null, tableName, columnName)) {
            return resultSet.next();
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private String getConfig(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value.trim();
    }
}
