# クラス設計

設計確定。全12クラスで構成する。

Characterを抽象クラスとし、PlayerとMonsterが継承する。

属性はprivateとし、変更はメソッドを通じて行う。JobとItemのマスタ情報およびRouteの属性はprivate finalとする。

以下の属性とメソッドを省略せず、クラスごとにMarkdownの表で整理する。

## クラス図

```mermaid
classDiagram
    class Character {
        <<abstract>>
    }
    class Player
    class Monster
    class Job
    class Item
    class Inventory
    class Route
    class Dungeon
    class Battle
    class Database
    class Game
    class Main
    class PlayerStatus {
        <<enumeration>>
    }
    class MonsterType {
        <<enumeration>>
    }
    class Rarity {
        <<enumeration>>
    }
    class EventType {
        <<enumeration>>
    }
    class BattleResult {
        <<enumeration>>
    }

    Character <|-- Player
    Character <|-- Monster
    Player --> Job
    Player --> Inventory
    Player --> PlayerStatus
    Monster --> MonsterType
    Item --> Rarity
    Item ..> Player : 効果を適用
    Route --> EventType
    Dungeon --> Route
    Dungeon ..> Player
    Dungeon ..> Item
    Battle --> Player
    Battle --> Monster
    Battle ..> Item
    Battle ..> BattleResult
    Game --> Database
    Game --> Player
    Game --> Dungeon
    Game --> Item
    Game ..> Route
    Game ..> Battle
    Game ..> BattleResult
    Database ..> Job
    Database ..> Item
    Database ..> Monster
    Database ..> Player
    Database ..> Inventory
    Database ..> Route
    Main ..> Database
    Main ..> Game
```

## クラス詳細

### Character（抽象クラス）

HPは0〜最大HPに制限する。最大HPが増加した分だけ現在HPも増加する。ダメージ計算・クリティカル判定はBattleが担当する。

| 修飾子 | 属性 | 型 | 初期値・備考 |
| --- | --- | --- | --- |
| `private` | `name` | `String` | — |
| `private` | `hp` | `int` | — |
| `private` | `maxHp` | `int` | — |
| `private` | `atk` | `int` | — |
| `private` | `def` | `int` | — |

| 修飾子 | メソッド | 戻り値 | 備考 |
| --- | --- | --- | --- |
| `public` | `takeDamage(int damage)` | `void` | — |
| `public` | `heal(int amount)` | `void` | — |
| `public` | `isAlive()` | `boolean` | — |
| `public` | `increaseMaxHp(int amount)` | `void` | — |
| `public` | `increaseAtk(int amount)` | `void` | — |
| `public` | `increaseDef(int amount)` | `void` | — |
| `public` | `getName()` | `String` | — |
| `public` | `getHp()` | `int` | — |
| `public` | `getMaxHp()` | `int` | — |
| `public` | `getAtk()` | `int` | — |
| `public` | `getDef()` | `int` | — |

### Player（Characterを継承）

| 修飾子 | 属性 | 型 | 初期値・備考 |
| --- | --- | --- | --- |
| `private` | `id` | `int` | — |
| `private` | `job` | `Job` | — |
| `private` | `floor` | `int` | — |
| `private` | `progress` | `int` | — |
| `private` | `killCount` | `int` | — |
| `private` | `status` | `PlayerStatus` | — |
| `private` | `inventory` | `Inventory` | — |

| 修飾子 | メソッド | 戻り値 | 備考 |
| --- | --- | --- | --- |
| `public` | `advance()` | `void` | 進行度＋1 |
| `public` | `nextFloor()` | `void` | 階層移動・能力上昇・全回復 |
| `public` | `onMonsterDefeated()` | `void` | 撃破数＋1・攻撃力＋2 |
| `public` | `clearGame()` | `void` | — |
| `public` | `gameOver()` | `void` | — |
| `public` | `getId()` | `int` | — |
| `public` | `getJob()` | `Job` | — |
| `public` | `getFloor()` | `int` | — |
| `public` | `getProgress()` | `int` | — |
| `public` | `getKillCount()` | `int` | — |
| `public` | `getStatus()` | `PlayerStatus` | — |
| `public` | `getInventory()` | `Inventory` | — |

### Monster（Characterを継承）

コンストラクタでは、`NORMAL`、`MIMIC`、`BOSS` のすべてに同じ階層補正を適用する。最大HP＝baseHp＋(floor−1)×20、攻撃力＝baseAtk＋(floor−1)×5、防御力＝baseDefとし、現在HPを最大HPに設定する。ボス戦の再開時を含め、戦闘ごとに新しいインスタンスを生成する。基本値は[モンスターマスタ](database-design.md#monsters)から取得する。

| 修飾子 | 属性 | 型 | 初期値・備考 |
| --- | --- | --- | --- |
| `private` | `id` | `int` | — |
| `private` | `type` | `MonsterType` | — |

| 修飾子 | メソッド | 戻り値 | 備考 |
| --- | --- | --- | --- |
| `public` | `getId()` | `int` | — |
| `public` | `getType()` | `MonsterType` | — |
| `public` | `isBoss()` | `boolean` | — |
| `public` | `isMimic()` | `boolean` | — |

### Job

コンストラクタで初期化し、public getterのみを提供する。

| 修飾子 | 属性 | 型 | 初期値・備考 |
| --- | --- | --- | --- |
| `private final` | `id` | `int` | — |
| `private final` | `name` | `String` | — |
| `private final` | `baseHp` | `int` | — |
| `private final` | `baseAtk` | `int` | — |
| `private final` | `baseDef` | `int` | — |

| 修飾子 | メソッド | 戻り値 | 備考 |
| --- | --- | --- | --- |
| `public` | `getId()` | `int` | — |
| `public` | `getName()` | `String` | — |
| `public` | `getBaseHp()` | `int` | — |
| `public` | `getBaseAtk()` | `int` | — |
| `public` | `getBaseDef()` | `int` | — |

### Item

効果適用は最大HP・攻撃力・防御力の増加とHP回復を順に実施する。RARE以上をヒント表示対象とする。所持数はInventoryが管理する。

| 修飾子 | 属性 | 型 | 初期値・備考 |
| --- | --- | --- | --- |
| `private final` | `id` | `int` | — |
| `private final` | `name` | `String` | — |
| `private final` | `rarity` | `Rarity` | — |
| `private final` | `healHp` | `int` | — |
| `private final` | `bonusHp` | `int` | — |
| `private final` | `bonusAtk` | `int` | — |
| `private final` | `bonusDef` | `int` | — |
| `private final` | `dropRate` | `double` | — |

| 修飾子 | メソッド | 戻り値 | 備考 |
| --- | --- | --- | --- |
| `public` | `applyEffect(Player player)` | `void` | — |
| `public` | `hasHint()` | `boolean` | — |
| `public` | `getId()` | `int` | — |
| `public` | `getName()` | `String` | — |
| `public` | `getRarity()` | `Rarity` | — |
| `public` | `getHealHp()` | `int` | — |
| `public` | `getBonusHp()` | `int` | — |
| `public` | `getBonusAtk()` | `int` | — |
| `public` | `getBonusDef()` | `int` | — |
| `public` | `getDropRate()` | `double` | — |

### Inventory

アイテムIDと所持個数を管理する。

所持数0で削除し、未所持なら消費不可。getItemsはコピーを返す。

| 修飾子 | 属性 | 型 | 初期値・備考 |
| --- | --- | --- | --- |
| `private final` | `items` | `Map<Integer, Integer>` | — |

| 修飾子 | メソッド | 戻り値 | 備考 |
| --- | --- | --- | --- |
| `public` | `addItem(int itemId)` | `void` | — |
| `public` | `removeItem(int itemId)` | `boolean` | — |
| `public` | `getQuantity(int itemId)` | `int` | — |
| `public` | `hasItem(int itemId)` | `boolean` | — |
| `public` | `getItems()` | `Map<Integer, Integer>` | — |

### Route

CHESTかつmonsterIdがnullでない場合はミミックと判定する。イベント抽選・実行は担当しない。

| 修飾子 | 属性 | 型 | 初期値・備考 |
| --- | --- | --- | --- |
| `private final` | `id` | `int` | — |
| `private final` | `playerId` | `int` | — |
| `private final` | `direction` | `int` | — |
| `private final` | `eventType` | `EventType` | — |
| `private final` | `monsterId` | `Integer` | `null` 可 |
| `private final` | `itemId` | `Integer` | `null` 可 |

| 修飾子 | メソッド | 戻り値 | 備考 |
| --- | --- | --- | --- |
| `public` | `isMimic()` | `boolean` | — |
| `public` | `getId()` | `int` | — |
| `public` | `getPlayerId()` | `int` | — |
| `public` | `getDirection()` | `int` | — |
| `public` | `getEventType()` | `EventType` | — |
| `public` | `getMonsterId()` | `Integer` | — |
| `public` | `getItemId()` | `Integer` | — |

### Dungeon

分岐の生成・抽選・到達判定を担当する。イベント実行はGameが担当し、階層・進行度はPlayerが保持する。

| 修飾子 | 属性 | 型 | 初期値・備考 |
| --- | --- | --- | --- |
| `private static final` | `MAX_FLOOR` | `int` | `5` |
| `private static final` | `MAX_PROGRESS` | `int` | `5` |
| `private static final` | `ROUTE_COUNT` | `int` | `3` |
| `private final` | `random` | `Random` | — |
| `private` | `routes` | `List<Route>` | — |

| 修飾子 | メソッド | 戻り値 | 備考 |
| --- | --- | --- | --- |
| `public` | `generateRoutes(Player player)` | `List<Route>` | — |
| `public` | `getRoute(int direction)` | `Route` | — |
| `public` | `getRoutes()` | `List<Route>` | — |
| `public` | `isFloorCompleted(Player player)` | `boolean` | — |
| `public` | `isBossReached(Player player)` | `boolean` | 5階・進行度5への到達を判定 |
| `public` | `restoreRoutes(List<Route> routes)` | `void` | — |
| `private` | `drawEvent()` | `EventType` | — |
| `private` | `drawItem()` | `Item` | — |
| `private` | `drawMonster()` | `int` | `NORMAL` の4種類から均等に抽選し、モンスターIDを返す |

### Battle

戦闘結果をGameに返す。戦闘中のアイテム使用は1ターン消費し、敵が攻撃する。敵撃破時は反撃なし。逃走失敗時は敵が攻撃し、成功時は戦闘終了。ボス戦では逃走不可。

| 修飾子 | 属性 | 型 | 初期値・備考 |
| --- | --- | --- | --- |
| `private final` | `player` | `Player` | — |
| `private final` | `monster` | `Monster` | — |
| `private final` | `random` | `Random` | — |
| `private final` | `scanner` | `Scanner` | Gameと共有 |
| `private static final` | `CRITICAL_RATE` | `double` | `0.1` |
| `private static final` | `ESCAPE_RATE` | `double` | `0.8` |
| `private static final` | `CRITICAL_MULTIPLIER` | `int` | `2` |

| 修飾子 | メソッド | 戻り値 | 備考 |
| --- | --- | --- | --- |
| `public` | `start()` | `BattleResult` | — |
| `private` | `playerAttack()` | `void` | — |
| `private` | `monsterAttack()` | `void` | — |
| `private` | `calculateDamage(Character attacker, Character target)` | `int` | — |
| `private` | `tryEscape()` | `boolean` | — |
| `private` | `isCritical()` | `boolean` | — |
| `private` | `useItem(Item item)` | `boolean` | — |

### Database

DAOは分離せずDatabaseに集約する。saveGameはplayers、player_items、routesの更新を1トランザクションで処理し、全成功時COMMIT、失敗時ROLLBACKする。

ボス戦開始前の保存では、空の分岐リストを受け取り、プレイヤー情報・所持アイテムの更新と既存分岐の削除を同じトランザクションで行う。

deleteSaveは、クリア・ゲームオーバー時に指定セーブのroutes、player_items、playersを1トランザクションで削除する。

createPlayerは、セーブIDを作成順に `Queue<Integer>`（`ArrayDeque`）へ積み、件数が `MAX_SAVES`（5）以上の間は先頭から取り出して削除してから登録する。削除と登録は同じトランザクションで処理する。

| 修飾子 | 属性 | 型 | 初期値・備考 |
| --- | --- | --- | --- |
| `public static final` | `MAX_SAVES` | `int` | 5 |
| `private final` | `url` | `String` | — |
| `private final` | `user` | `String` | — |
| `private final` | `password` | `String` | — |

| 修飾子 | メソッド | 戻り値 | 備考 |
| --- | --- | --- | --- |
| 未指定 | `getConnection()` | `Connection` | — |
| 未指定 | `getJobs()` | `List<Job>` | — |
| 未指定 | `getItems()` | `List<Item>` | — |
| 未指定 | `getMonster(int id, int floor)` | `Monster` | — |
| 未指定 | `getMonsterIds(MonsterType type)` | `List<Integer>` | — |
| 未指定 | `createPlayer(Player player)` | `int` | — |
| 未指定 | `getPlayers()` | `List<Player>` | — |
| 未指定 | `loadPlayer(int id)` | `Player` | — |
| 未指定 | `loadInventory(int playerId)` | `Inventory` | — |
| 未指定 | `loadRoutes(int playerId)` | `List<Route>` | — |
| 未指定 | `saveGame(Player player, List<Route> routes)` | `void` | — |
| 未指定 | `deleteSave(int playerId)` | `void` | クリア・ゲームオーバー時に使用 |

### Game

各クラスを連携させ、イベント実行・進行・保存を指示する。コンソール入出力はGameとBattleが直接担当し、Scannerは1つを共有する。

- `executeEvent(Route route)` は `HEAL` の回復量を最大HPの30%とし、小数点以下を切り捨てた値で `Player` が継承する `heal(int amount)` を呼ぶ。回復後のHPは `Character` が最大HP以下に制限する。
- `Dungeon.isBossReached(Player player)` が到達を示したら、既存の分岐を削除するために空の分岐リストで自動保存し、`PLAYING` のままボス戦を開始する。新規分岐は生成しない。
- `loadGame()` で `PLAYING` の5階・進行度5を読み込んだ場合はボス戦を開始する。到達時も再開時も、`BOSS` のドラゴンを5階の補正と満タンのHPで生成する。
- ボス戦の途中は保存しない。戦闘結果が `VICTORY` なら `clearGame()` で `CLEARED`、`DEFEAT` なら `gameOver()` で `GAME_OVER` にする。`saveGame()` は状態が `PLAYING` 以外のとき保存せず `Database.deleteSave` でセーブを削除する。

| 修飾子 | 属性 | 型 | 初期値・備考 |
| --- | --- | --- | --- |
| `private` | `database` | `Database` | — |
| `private` | `player` | `Player` | — |
| `private` | `dungeon` | `Dungeon` | — |
| `private` | `scanner` | `Scanner` | — |
| `private` | `items` | `List<Item>` | — |

| 修飾子 | メソッド | 戻り値 | 備考 |
| --- | --- | --- | --- |
| `public` | `start()` | `void` | — |
| `private` | `showMainMenu()` | `void` | — |
| `private` | `createNewGame()` | `void` | — |
| `private` | `loadGame()` | `void` | — |
| `private` | `gameLoop()` | `void` | — |
| `private` | `showStatus()` | `void` | — |
| `private` | `showRoutes()` | `void` | — |
| `private` | `executeEvent(Route route)` | `void` | — |
| `private` | `startBattle(int monsterId)` | `BattleResult` | — |
| `private` | `showInventory()` | `void` | — |
| `private` | `useItem()` | `void` | — |
| `private` | `saveGame()` | `void` | — |
| `private` | `showResult()` | `void` | — |

### Main

DB接続情報の読み込み、Database・Scanner・Gameの生成、Game.start()の実行、終了時のリソース解放を担当する。

ゲームロジックは記述しない。接続情報は環境変数等で管理する。

| 修飾子 | メソッド | 戻り値 | 備考 |
| --- | --- | --- | --- |
| `public static` | `main(String[] args)` | `void` | アプリケーションのエントリーポイント |

## enum設計

| enum | 値 |
|---|---|
| PlayerStatus | PLAYING、CLEARED、GAME_OVER |
| MonsterType | NORMAL、MIMIC、BOSS |
| Rarity | COMMON、UNCOMMON、RARE、EPIC、LEGENDARY |
| EventType | ENEMY、CHEST、HEAL、TRAP、EMPTY |
| BattleResult | VICTORY、DEFEAT、ESCAPED |

## パッケージ構成

- rpg：Main
- rpg.model：Character、Player、Monster、Job、Item、Inventory、Route
- rpg.game：Game、Dungeon、Battle
- rpg.enums：PlayerStatus、MonsterType、Rarity、EventType、BattleResult
- rpg.database：Database
- src/main/resources：リソース
- src/test/java：テスト
- sql/schema.sql：テーブル定義（作成予定）
- sql/seed.sql：初期データ（作成予定）
