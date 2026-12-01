# 開発環境

| 項目 | 構成 |
|---|---|
| OS | Windows |
| エディター | Visual Studio Code（VS Code）、Extension Pack for Java |
| Java | Temurin Java 21 LTS |
| ビルド | Maven Wrapper |
| DB | MariaDB 11.4 |
| DB接続 | JDBC、MariaDB Connector/J 3.5.3 |
| コンテナ | Docker Desktop（Linuxコンテナー）、Docker Compose |
| DB管理ツール | A5:SQL Mk-2（2026年12月1日追加） |
| バージョン管理 | Git、GitHub |
| アプリケーション | コンソール型 |

Javaは各開発者のPC上で実行し、MariaDBはローカルのDocker上で起動する。各開発者は独立したDBを持ち、SQL定義と初期マスタデータをGitHubで共有する。[GitHubリポジトリ](https://github.com/towa0504100239-glitch/rpg)

## DB接続情報

| 項目 | 値 |
|---|---|
| ホスト | `localhost` |
| ホスト側ポート | `3307` |
| コンテナ内ポート | `3306` |
| DB名 | `rpg` |
| ユーザー名 | `rpg_user` |
| JDBC URL | `jdbc:mariadb://localhost:3307/rpg` |

[compose.yaml](../compose.yaml) では、ホストの `127.0.0.1` にDBポートを公開し、名前付きボリューム `mariadb_data` を `/var/lib/mysql` にマウントしてデータを永続化する。`sql/` はコンテナの `/docker-entrypoint-initdb.d` に読み取り専用でマウントする。このディレクトリに配置したSQLは、DBの初回初期化時のみ自動実行される。`sql/schema.sql` と `sql/seed.sql` は作成予定。

## 環境構築手順

リポジトリのルートで作業する。手順は既存の [README.md](../README.md)、[pom.xml](../pom.xml)、[compose.yaml](../compose.yaml)、[.env.example](../.env.example)、[.vscode/launch.json](../.vscode/launch.json) に基づく。

### 1. ローカルの環境変数を設定する

`.env` が未作成の場合、PowerShellでひな形をコピーする。

```powershell
Copy-Item .env.example .env
```

`.env` の `DB_PASSWORD` と `DB_ROOT_PASSWORD` に、それぞれ異なるローカル用パスワードを設定する。接続先の変数 `DB_HOST`、`DB_PORT`、`DB_NAME`、`DB_USER` の初期値は上の表のとおり。`.env` はGitの管理対象外とし、実際のパスワードはドキュメントやGitに登録しない。

### 2. Maven Wrapperでビルドする

```powershell
.\mvnw.cmd --version
.\mvnw.cmd clean package
```

初回はMaven本体と依存ライブラリが自動でダウンロードされる。Mavenの個別インストールは不要。

### 3. MariaDBを起動する

Docker Desktopを起動し、Linuxコンテナーを使用して以下を実行する。

```powershell
docker compose up -d --wait
docker compose ps
```

`db` サービスの状態を確認する。Docker Composeはルートの `.env` を読み込む。

### 4. VS Codeで起動とJDBC接続を確認する

VS Codeの「実行とデバッグ」で、次の起動構成を選ぶ。どちらも `rpg.Main` を起動し、ワークスペースの `.env` を読み込む。

| 起動構成 | 動作 |
|---|---|
| **RPG** | コンソールアプリを起動する。 |
| **RPG: DB connection check** | `--check-db` を渡してJDBC接続を確認する。接続確認が成功すると `MariaDB connection successful` と表示される。 |

通常のシェルでは `.env` が自動で読み込まれないため、JDBC接続確認には上記のVS Code起動構成を使う。JDBCドライバーが見つからない場合は、コマンドパレットの **Java: Reload Projects** を実行し、Mavenの依存ライブラリが読み込まれてから再実行する。

### 5. MariaDBを停止する

```powershell
docker compose down
```

通常の停止後も名前付きボリュームにDBデータが保持される。

この設計書の作成時は、既存の設定ファイルとソースを参照した。ビルド、Docker起動、JDBC接続の動作確認は未実施。
