package rpg.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

import rpg.enums.MonsterType;
import rpg.enums.Rarity;

class MasterDataTest {
    @Test
    void readsMasterRowsAndBuildsFloorAdjustedMonsters() throws SQLException {
        try (var container = TestDatabase.newContainer()) {
            container.start();
            Database db = new Database(container.getJdbcUrl(), container.getUsername(), container.getPassword());
            var jobs = db.getJobs();
            assertEquals(3, jobs.size());
            var warrior = jobs.getFirst();
            assertEquals(1, warrior.getId());
            assertEquals("戦士", warrior.getName());
            assertEquals(120, warrior.getBaseHp());
            assertEquals(20, warrior.getBaseAtk());
            assertEquals(15, warrior.getBaseDef());

            var items = db.getItems();
            assertEquals(6, items.size());
            assertEquals(30, items.getFirst().getHealHp());
            assertEquals(7.5, items.get(2).getDropRate());
            var fruit = items.getLast();
            assertEquals(6, fruit.getId());
            assertEquals("万能の実", fruit.getName());
            assertEquals(Rarity.LEGENDARY, fruit.getRarity());
            assertEquals(50, fruit.getBonusHp());
            assertEquals(10, fruit.getBonusAtk());
            assertEquals(10, fruit.getBonusDef());

            assertEquals(List.of(1, 2, 3, 4), db.getMonsterIds(MonsterType.NORMAL));
            assertEquals(List.of(5), db.getMonsterIds(MonsterType.MIMIC));
            assertEquals(List.of(6), db.getMonsterIds(MonsterType.BOSS));
            var boss = db.getMonster(6, 5);
            assertEquals("ドラゴン", boss.getName());
            assertEquals(380, boss.getHp());
            assertEquals(380, boss.getMaxHp());
            assertEquals(70, boss.getAtk());
            assertEquals(25, boss.getDef());
            assertEquals(MonsterType.BOSS, boss.getType());
            assertThrows(SQLException.class, () -> db.getMonster(-1, 1));
        }
    }
}
