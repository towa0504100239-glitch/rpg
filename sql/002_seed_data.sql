-- テーブル作成後に、職業・モンスター・アイテムのマスタに初期データを登録するためのファイルです。
USE rpg;

INSERT INTO jobs (name, base_hp, base_atk, base_def)
VALUES
    ('戦士', 120, 20, 15),
    ('魔法使い', 80, 35, 5),
    ('盗賊', 100, 25, 10);

INSERT INTO monsters (name, base_hp, base_atk, base_def, type)
VALUES
    ('スライム', 30, 12, 3, 'NORMAL'),
    ('ゴブリン', 45, 18, 5, 'NORMAL'),
    ('ウルフ', 40, 22, 4, 'NORMAL'),
    ('スケルトン', 60, 20, 8, 'NORMAL'),
    ('ミミック', 80, 28, 10, 'MIMIC'),
    ('ドラゴン', 300, 50, 25, 'BOSS');

INSERT INTO items (
    name, rarity, heal_hp, bonus_hp,
    bonus_atk, bonus_def, drop_rate
)
VALUES
    ('回復薬', 'COMMON', 30, 0, 0, 0, 50.00),
    ('上級回復薬', 'UNCOMMON', 60, 0, 0, 0, 30.00),
    ('力の実', 'RARE', 0, 0, 5, 0, 7.50),
    ('守りの実', 'RARE', 0, 0, 0, 5, 7.50),
    ('生命の実', 'EPIC', 0, 30, 0, 0, 4.00),
    ('万能の実', 'LEGENDARY', 0, 50, 10, 10, 1.00);