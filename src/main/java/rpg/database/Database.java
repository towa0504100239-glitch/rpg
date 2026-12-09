package rpg.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Queue;

import rpg.enums.EventType;
import rpg.enums.MonsterType;
import rpg.enums.Rarity;
import rpg.enums.PlayerStatus;
import rpg.model.Inventory;
import rpg.model.Item;
import rpg.model.Monster;
import rpg.model.Job;
import rpg.model.Player;
import rpg.model.Route;

public class Database {
    /** Maximum number of save data. When exceeded, the oldest save is removed first (FIFO). */
    public static final int MAX_SAVES = 5;

    private final String url;
    private final String user;
    private final String password;

    public Database(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public List<Job> getJobs() throws SQLException {
        List<Job> jobs = new ArrayList<>();
        try (var connection = getConnection();
            var query = connection.prepareStatement("SELECT id,name,base_hp,base_atk,base_def FROM jobs ORDER BY id");
            var rows = query.executeQuery()) {
            while (rows.next()) {
                jobs.add(new Job(rows.getInt("id"), rows.getString("name"), rows.getInt("base_hp"),
                    rows.getInt("base_atk"), rows.getInt("base_def")));
            }
        }
        return jobs;
    }

    public List<Item> getItems() throws SQLException {
        List<Item> items = new ArrayList<>();
        try (var connection = getConnection();
            var query = connection.prepareStatement("SELECT * FROM items ORDER BY id");
            var rows = query.executeQuery()) {
            while (rows.next()) {
                items.add(new Item(rows.getInt("id"), rows.getString("name"), Rarity.valueOf(rows.getString("rarity")),
                    rows.getInt("heal_hp"), rows.getInt("bonus_hp"), rows.getInt("bonus_atk"),
                    rows.getInt("bonus_def"), rows.getDouble("drop_rate")));
            }
        }
        return items;
    }

    public Monster getMonster(int id, int floor) throws SQLException {
        try (var connection = getConnection();
            var query = connection.prepareStatement("SELECT * FROM monsters WHERE id=?")) {
            query.setInt(1, id);
            try (var rows = query.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("Monster does not exist: " + id);
                }
                return new Monster(id, rows.getString("name"), rows.getInt("base_hp"), rows.getInt("base_atk"),
                    rows.getInt("base_def"), MonsterType.valueOf(rows.getString("type")), floor);
            }
        }
    }

    public List<Integer> getMonsterIds(MonsterType type) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        try (var connection = getConnection();
            var query = connection.prepareStatement("SELECT id FROM monsters WHERE type=? ORDER BY id")) {
            query.setString(1, type.name());
            try (var rows = query.executeQuery()) {
                while (rows.next()) {
                    ids.add(rows.getInt("id"));
                }
            }
        }
        return ids;
    }

    public int createPlayer(Player player) throws SQLException {
        return createPlayer(player, List.of());
    }

    public int createPlayer(Player player, List<Route> initialRoutes) throws SQLException {
        try (var connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                evictOldestSaves(connection);
                int id = insertPlayer(connection, player);
                replaceInventory(connection, id, player.getInventory());
                replaceRoutes(connection, id, initialRoutes);
                connection.commit();
                return id;
            } catch (SQLException | RuntimeException failure) {
                rollback(connection, failure);
                throw failure;
            }
        }
    }

    /** Dequeues saves in creation order until a new save fits within {@link #MAX_SAVES}. */
    private void evictOldestSaves(Connection connection) throws SQLException {
        Queue<Integer> saves = new ArrayDeque<>();
        try (var query = connection.prepareStatement("SELECT id FROM players ORDER BY id FOR UPDATE");
            var rows = query.executeQuery()) {
            while (rows.next()) {
                saves.add(rows.getInt("id"));
            }
        }
        while (saves.size() >= MAX_SAVES) {
            deletePlayer(connection, saves.poll());
        }
    }

    /** Deletes a save with its items and routes. Used when the game is cleared or over. */
    public void deleteSave(int playerId) throws SQLException {
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                deletePlayer(connection, playerId);
                connection.commit();
            } catch (SQLException | RuntimeException failure) {
                rollback(connection, failure);
                throw failure;
            }
        }
    }

    private void deletePlayer(Connection connection, int playerId) throws SQLException {
        String[] sqls = {
            "DELETE FROM routes WHERE player_id=?",
            "DELETE FROM player_items WHERE player_id=?",
            "DELETE FROM players WHERE id=?",
        };
        for (String sql : sqls) {
            try (var delete = connection.prepareStatement(sql)) {
                delete.setInt(1, playerId);
                delete.executeUpdate();
            }
        }
    }

    private int insertPlayer(Connection connection, Player player) throws SQLException {
        String sql = """
            INSERT INTO players (name,job_id,hp,max_hp,atk,def,floor,progress,kill_count,status,created_at,updated_at)
            VALUES (?,?,?,?,?,?,?,?,?,?,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)
            """;
        try (var insert = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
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

    /** Saves an existing player and the supplied routes. On escape, pass the current routes. */
    public void saveGame(Player player, List<Route> routes) throws SQLException {
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                updatePlayer(connection, player);
                replaceInventory(connection, player.getId(), player.getInventory());
                replaceRoutes(connection, player.getId(), routes);
                connection.commit();
            } catch (SQLException | RuntimeException failure) {
                rollback(connection, failure);
                throw failure;
            }
        }
    }

    private void rollback(Connection connection, Exception failure) {
        try {
            connection.rollback();
        } catch (SQLException rollbackFailure) {
            failure.addSuppressed(rollbackFailure);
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

    private void replaceInventory(Connection connection, int playerId, Inventory inventory) throws SQLException {
        try (var clear = connection.prepareStatement("DELETE FROM player_items WHERE player_id=?");
            var add = connection.prepareStatement("INSERT INTO player_items (player_id,item_id,quantity) VALUES (?,?,?)")) {
            clear.setInt(1, playerId);
            clear.executeUpdate();
            for (var entry : inventory.getItems().entrySet()) {
                add.setInt(1, playerId);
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
