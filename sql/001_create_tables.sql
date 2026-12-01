-- DB設計書（docs/database-design.md）に基づき、RPGのテーブルと制約を作成するためのファイルです。
CREATE TABLE jobs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    base_hp INT NOT NULL,
    base_atk INT NOT NULL,
    base_def INT NOT NULL
);
CREATE TABLE monsters (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    base_hp INT NOT NULL,
    base_atk INT NOT NULL,
    base_def INT NOT NULL,
    type VARCHAR(20) NOT NULL
);
CREATE TABLE items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    rarity VARCHAR(20) NOT NULL,
    heal_hp INT NOT NULL DEFAULT 0,
    bonus_hp INT NOT NULL DEFAULT 0,
    bonus_atk INT NOT NULL DEFAULT 0,
    bonus_def INT NOT NULL DEFAULT 0,
    drop_rate DECIMAL(5,2) NOT NULL
);
CREATE TABLE player_items (
    player_id INT,
    item_id INT,
    quantity INT NOT NULL DEFAULT 1,
    PRIMARY KEY (player_id, item_id),
    FOREIGN KEY (player_id) REFERENCES players(id),
    FOREIGN KEY (item_id) REFERENCES items(id)
);
CREATE TABLE players (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    job_id INT NOT NULL,
    hp INT NOT NULL,
    max_hp INT NOT NULL,
    atk INT NOT NULL,
    def INT NOT NULL,
    floor INT DEFAULT 1,
    progress INT DEFAULT 0,
    kill_count INT DEFAULT 0,
    status VARCHAR(20) DEFAULT 'PLAYING',
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (job_id) REFERENCES jobs(id)
);
CREATE TABLE routes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    player_id INT NOT NULL,
    direction INT NOT NULL,
    event_type VARCHAR(20) NOT NULL,
    monster_id INT,
    item_id INT,
    UNIQUE (player_id, direction),
    FOREIGN KEY (player_id) REFERENCES players(id),
    FOREIGN KEY (monster_id) REFERENCES monsters(id),
    FOREIGN KEY (item_id) REFERENCES items(id)
);