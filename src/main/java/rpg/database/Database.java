package rpg.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import rpg.enums.EventType;
import rpg.enums.PlayerStatus;
import rpg.model.Inventory;
import rpg.model.Job;
import rpg.model.Player;
import rpg.model.Route;
import java.sql.SQLException;

public class Database {
    private final String url;
    private final String user;
    private final String password;

    public Database(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public int createPlayer(Player player) throws SQLException {
        String sql = """
            INSERT INTO players (name,job_id,hp,max_hp,atk,def,floor,progress,kill_count,status,created_at,updated_at)
            VALUES (?,?,?,?,?,?,?,?,?,?,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)
            """;
        try (var connection = getConnection();
            var insert = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            insert.setString(1, player.getName());
            insert.setInt(2, player.getJob().getId());
            insert.setInt(3, player.getHp());
            insert.setInt(4, player.getMaxHp());
            insert.setInt(5, player.getAtk());
            insert.setInt(6, player.getDef());
            insert.setInt(7, player.getFloor());
            insert.setInt(8, player.getProgress());
            insert.setInt(9, player.getKillCount());
            insert.setString(10, player.getStatus().name());
            insert.executeUpdate();
            try (var keys = insert.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Player insert returned no ID");
            }
        }
    }

    public List<Player> getPlayers() throws SQLException {
        return readPlayers(null);
    }

    public Player loadPlayer(int id) throws SQLException {
        List<Player> players = readPlayers(id);
        if (players.isEmpty()) {
            throw new SQLException("Player does not exist: " + id);
        }
        return players.getFirst();
    }

    private List<Player> readPlayers(Integer id) throws SQLException {
        String sql = """
            SELECT p.*, j.name AS job_name, j.base_hp, j.base_atk, j.base_def, i.item_id, i.quantity
            FROM players p JOIN jobs j ON j.id=p.job_id
            LEFT JOIN player_items i ON i.player_id=p.id
            """ + (id == null ? "" : " WHERE p.id=?") + " ORDER BY p.id, i.item_id";
        var players = new LinkedHashMap<Integer, Player>();
        try (var connection = getConnection(); var query = connection.prepareStatement(sql)) {
            if (id != null) {
                query.setInt(1, id);
            }
            try (var rows = query.executeQuery()) {
                while (rows.next()) {
                    int playerId = rows.getInt("id");
                    Player player = players.get(playerId);
                    if (player == null) {
                        player = readPlayer(rows);
                        players.put(playerId, player);
                    }
                    Integer item = rows.getObject("item_id", Integer.class);
                    if (item != null) {
                        player.getInventory().addItem(item, rows.getInt("quantity"));
                    }
                }
            }
        }
        return new ArrayList<>(players.values());
    }

    private Player readPlayer(ResultSet rows) throws SQLException {
        Job job = new Job(rows.getInt("job_id"), rows.getString("job_name"),
            rows.getInt("base_hp"), rows.getInt("base_atk"), rows.getInt("base_def"));
        return new Player(rows.getInt("id"), rows.getString("name"), job,
            rows.getInt("hp"), rows.getInt("max_hp"), rows.getInt("atk"), rows.getInt("def"),
            rows.getInt("floor"), rows.getInt("progress"), rows.getInt("kill_count"),
            PlayerStatus.valueOf(rows.getString("status")), new Inventory());
    }

    public Inventory loadInventory(int playerId) throws SQLException {
        Inventory inventory = new Inventory();
        try (var connection = getConnection();
            var query = connection.prepareStatement("SELECT item_id, quantity FROM player_items WHERE player_id=?")) {
            query.setInt(1, playerId);
            try (var rows = query.executeQuery()) {
                while (rows.next()) {
                    inventory.addItem(rows.getInt("item_id"), rows.getInt("quantity"));
                }
            }
        }
        return inventory;
    }

    public List<Route> loadRoutes(int playerId) throws SQLException {
        List<Route> routes = new ArrayList<>();
        try (var connection = getConnection();
            var query = connection.prepareStatement("SELECT * FROM routes WHERE player_id=? ORDER BY direction")) {
            query.setInt(1, playerId);
            try (var rows = query.executeQuery()) {
                while (rows.next()) {
                    routes.add(new Route(rows.getInt("id"), playerId, rows.getInt("direction"),
                        EventType.valueOf(rows.getString("event_type")), rows.getObject("monster_id", Integer.class),
                        rows.getObject("item_id", Integer.class)));
                }
            }
        }
        return routes;
    }

    /**
     * Opens a new JDBC connection. The caller is responsible for closing it.
     *
     * @throws SQLException if the connection cannot be opened
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
