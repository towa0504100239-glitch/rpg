package rpg.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;

import rpg.model.Player;
import rpg.model.Route;

public class Database {
    private final String url;
    private final String user;
    private final String password;

    public Database(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Opens a new JDBC connection. The caller is responsible for closing it.
     *
     * @throws SQLException if the connection cannot be opened
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** Saves an existing player and the supplied routes. On escape, pass the current routes. */
    public void saveGame(Player player, List<Route> routes) throws SQLException {
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                updatePlayer(connection, player);
                replaceInventory(connection, player);
                replaceRoutes(connection, player.getId(), routes);
                connection.commit();
            } catch (SQLException | RuntimeException failure) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
                throw failure;
            }
        }
    }

    private void updatePlayer(Connection connection, Player player) throws SQLException {
        String sql = """
            UPDATE players SET hp=?, max_hp=?, atk=?, def=?, floor=?, progress=?,
                kill_count=?, status=?, updated_at=CURRENT_TIMESTAMP WHERE id=?
            """;
        try (var update = connection.prepareStatement(sql)) {
            update.setInt(1, player.getHp());
            update.setInt(2, player.getMaxHp());
            update.setInt(3, player.getAtk());
            update.setInt(4, player.getDef());
            update.setInt(5, player.getFloor());
            update.setInt(6, player.getProgress());
            update.setInt(7, player.getKillCount());
            update.setString(8, player.getStatus().name());
            update.setInt(9, player.getId());
            if (update.executeUpdate() == 0) {
                try (var exists = connection.prepareStatement("SELECT id FROM players WHERE id=? FOR UPDATE")) {
                    exists.setInt(1, player.getId());
                    try (var rows = exists.executeQuery()) {
                        if (!rows.next()) {
                            throw new SQLException("Player does not exist: " + player.getId());
                        }
                    }
                }
            }
        }
    }

    private void replaceInventory(Connection connection, Player player) throws SQLException {
        try (var clear = connection.prepareStatement("DELETE FROM player_items WHERE player_id=?");
            var add = connection.prepareStatement("INSERT INTO player_items (player_id,item_id,quantity) VALUES (?,?,?)")) {
            clear.setInt(1, player.getId());
            clear.executeUpdate();
            for (var entry : player.getInventory().getItems().entrySet()) {
                add.setInt(1, player.getId());
                add.setInt(2, entry.getKey());
                add.setInt(3, entry.getValue());
                add.addBatch();
            }
            add.executeBatch();
        }
    }

    private void replaceRoutes(Connection connection, int playerId, List<Route> routes) throws SQLException {
        String sql = "INSERT INTO routes (player_id,direction,event_type,monster_id,item_id) VALUES (?,?,?,?,?)";
        try (var clear = connection.prepareStatement("DELETE FROM routes WHERE player_id=?");
            var add = connection.prepareStatement(sql)) {
            clear.setInt(1, playerId);
            clear.executeUpdate();
            for (Route route : routes) {
                add.setInt(1, playerId);
                add.setInt(2, route.getDirection());
                add.setString(3, route.getEventType().name());
                add.setObject(4, route.getMonsterId(), Types.INTEGER);
                add.setObject(5, route.getItemId(), Types.INTEGER);
                add.addBatch();
            }
            add.executeBatch();
        }
    }
}
