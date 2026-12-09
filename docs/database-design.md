# DB設計

MariaDBを使用する。

レビュー完了。

- マスタテーブルは `jobs`、`monsters`、`items`。
- トランザクションテーブルは `players`、`player_items`、`routes`。

## ER図

```mermaid
erDiagram
    jobs ||..o{ players : "選択職業"
    players ||--o{ player_items : "所持"
    items ||--o{ player_items : "アイテム種別"
    players ||..o{ routes : "現在の分岐"
    monsters |o..o{ routes : "出現モンスター"
    items |o..o{ routes : "宝箱の報酬"

    jobs {
        INT id PK
        VARCHAR(50) name UK
        INT base_hp
        INT base_atk
        INT base_def
    }
    monsters {
        INT id PK
        VARCHAR(50) name UK
        INT base_hp
        INT base_atk
        INT base_def
        VARCHAR(20) type
    }
    items {
        INT id PK
        VARCHAR(50) name UK
        VARCHAR(20) rarity
        INT heal_hp
        INT bonus_hp
        INT bonus_atk
        INT bonus_def
        DECIMAL drop_rate "精度 5, スケール 2"
    }
    players {
        INT id PK
        VARCHAR(50) name
        INT job_id FK
        INT hp
        INT max_hp
        INT atk
        INT def
        INT floor
        INT progress
        INT kill_count
        VARCHAR(20) status
        DATETIME created_at
        DATETIME updated_at
    }
    player_items {
        INT player_id PK, FK
        INT item_id PK, FK
        INT quantity
    }
    routes {
        INT id PK
        INT player_id FK
        INT direction
        VARCHAR(20) event_type
        INT monster_id FK
        INT item_id FK
    }
```

`routes` の `player_id` と `direction` には複合UNIQUE制約を設定する。

## テーブル定義

### jobs

| カラム | 型 | 制約・説明 |
|---|---|---|
| id | INT | PK、AUTO_INCREMENT |
| name | VARCHAR(50) | NOT NULL、UNIQUE、職業名 |
| base_hp | INT | NOT NULL、初期最大HP |
| base_atk | INT | NOT NULL、初期攻撃力 |
| base_def | INT | NOT NULL、初期防御力 |

### monsters

| カラム | 型 | 制約・説明 |
|---|---|---|
| id | INT | PK、AUTO_INCREMENT |
| name | VARCHAR(50) | NOT NULL、UNIQUE |
| base_hp | INT | NOT NULL |
| base_atk | INT | NOT NULL |
| base_def | INT | NOT NULL |
| type | VARCHAR(20) | NOT NULL、NORMAL / MIMIC / BOSS |

モンスターマスタの初期データは以下のとおり。基本ステータスは初期設定値とし、結合テスト後に調整できる。

| name | base_hp | base_atk | base_def | type |
|---|---:|---:|---:|---|
| スライム | 30 | 12 | 3 | NORMAL |
| ゴブリン | 45 | 18 | 5 | NORMAL |
| ウルフ | 40 | 22 | 4 | NORMAL |
| スケルトン | 60 | 20 | 8 | NORMAL |
| ミミック | 80 | 28 | 10 | MIMIC |
| ドラゴン | 300 | 50 | 25 | BOSS |

### items

| カラム | 型 | 制約・説明 |
|---|---|---|
| id | INT | PK、AUTO_INCREMENT |
| name | VARCHAR(50) | NOT NULL、UNIQUE |
| rarity | VARCHAR(20) | NOT NULL |
| heal_hp | INT | NOT NULL、DEFAULT 0 |
| bonus_hp | INT | NOT NULL、DEFAULT 0 |
| bonus_atk | INT | NOT NULL、DEFAULT 0 |
| bonus_def | INT | NOT NULL、DEFAULT 0 |
| drop_rate | DECIMAL(5,2) | NOT NULL、出現確率（%） |

### players

| カラム | 型 | 制約・説明 |
|---|---|---|
| id | INT | PK、AUTO_INCREMENT |
| name | VARCHAR(50) | NOT NULL、重複可 |
| job_id | INT | NOT NULL、FK → jobs.id |
| hp | INT | NOT NULL |
| max_hp | INT | NOT NULL |
| atk | INT | NOT NULL |
| def | INT | NOT NULL |
| floor | INT | DEFAULT 1、現在階層1〜5 |
| progress | INT | DEFAULT 0、進行度0〜5 |
| kill_count | INT | DEFAULT 0、リザルト表示用 |
| status | VARCHAR(20) | DEFAULT 'PLAYING' |
| created_at | DATETIME | NOT NULL |
| updated_at | DATETIME | NOT NULL |

statusはPLAYING / CLEARED / GAME_OVER。CLEARED・GAME_OVERになったセーブは削除するため、保存されるのは原則PLAYINGのみ。

### player_items

| カラム | 型 | 制約・説明 |
|---|---|---|
| player_id | INT | PK、FK → players.id |
| item_id | INT | PK、FK → items.id |
| quantity | INT | NOT NULL、DEFAULT 1 |

player_idとitem_idの複合主キー。

### routes

| カラム | 型 | 制約・説明 |
|---|---|---|
| id | INT | PK、AUTO_INCREMENT |
| player_id | INT | NOT NULL、FK → players.id |
| direction | INT | NOT NULL、左1・中央2・右3 |
| event_type | VARCHAR(20) | NOT NULL |
| monster_id | INT | FK → monsters.id、NULL可 |
| item_id | INT | FK → items.id、NULL可 |

event_typeはENEMY / CHEST / HEAL / TRAP / EMPTY。

ミミックはCHESTとし、monster_id・item_idの両方を設定する。

## DBとJavaの責務

- DBは各マスタ、プレイヤーのステータス・進行状況、所持アイテム、現在の分岐を保持する。

- Javaはゲーム進行、抽選、戦闘処理、敵の残りHP、ダメージ計算、クリティカル・逃走判定、HP回復、アイテム使用、階層補正を担当する。
- 通常モンスターはJavaで `NORMAL` の4種類から均等に抽選する。階層補正は全モンスターに適用し、補正後の値はモンスターマスタに書き戻さない。
- `HEAL` の回復量は、Javaで最大HPの30%を小数点以下切り捨てで求める。回復後のHPは最大HPを上限とする。

## 保存処理

- 探索成功時はプレイヤー情報・所持アイテムを更新し、古い分岐を削除する。探索を続ける場合は新しい分岐を保存する。
- 分岐生成時は3レコード登録する。
- 逃走成功時は分岐を維持する。
- 探索の再開時は保存済みの分岐を読み込む。
- 再戦時は敵のHPを全回復する。
- クリア・ゲームオーバー時は `routes`、`player_items`、`players` の順に該当セーブを1トランザクションで削除する。
- 関連更新は1トランザクションにまとめる。
- 新規セーブ作成時、`players` が5件以上あれば `id` の昇順（作成順）でキューに積み、先頭から取り出して5件未満になるまで削除する。削除は `routes`、`player_items`、`players` の順に行い、新規セーブの登録と同じトランザクションで処理する。登録に失敗した場合は削除も取り消す。

### ボス戦のセーブ・再開

- 5階・進行度5への到達時は、ボス戦開始前に `floor = 5`、`progress = 5`、`status = PLAYING` でプレイヤー情報と所持アイテムを保存する。同じトランザクションで既存の分岐を削除し、新規分岐は登録しない。
- この状態をロードした場合、Javaは保存済みの階層・進行度・状態からボス戦開始を判定する。ボスは5階の補正を適用し、毎回HP全回復で開始する。
- 戦闘途中の状態は保存しない。勝利時・敗北時はセーブを削除する。
