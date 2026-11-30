# RPG 開発環境

Java 21、Maven Wrapper、MariaDB 11.4、JDBC を使うコンソール型RPGの開発環境です。データベースは各開発者のローカルDocker上で動きます。ゲームのテーブルや初期データはまだ作成しません。

## 必要なもの

- JDK 21
- Visual Studio Code と Extension Pack for Java
- Docker Desktop（Linuxコンテナー）

Mavenの個別インストールは不要です。

## 初回セットアップ

リポジトリのルートで、以下を実行します。

1. 個人用の環境ファイルを作成します。

   ```powershell
   Copy-Item .env.example .env
   ```

   `.env` の `DB_PASSWORD` と `DB_ROOT_PASSWORD` を、それぞれ別の十分に強いローカル用パスワードに変更してください。このファイルはGit管理対象外です。`.env.example` やソースコードに実際のパスワードを書かないでください。

2. Maven Wrapperでビルドします。初回はMaven本体と依存ライブラリが自動でダウンロードされます。

   ```powershell
   .\mvnw.cmd --version
   .\mvnw.cmd clean package
   ```

3. Docker Desktopを起動してから、MariaDBを起動します。

   ```powershell
   docker compose up -d --wait
   docker compose ps
   ```

   DBは `localhost:3307`、データベース名 `rpg`、ユーザー名 `rpg_user` で接続できます。データはDockerの名前付きボリュームに保存されます。各開発者のDocker環境と `.env` はそれぞれ独立しています。

## Javaの起動とDB接続確認

VS Codeの「実行とデバッグ」から構成を選びます。

- **RPG**: コンソールアプリを起動します。
- **RPG: DB connection check**: `.env` の接続情報を使い、JDBCでMariaDBに接続できることを確認します。成功すると `MariaDB connection successful` と表示されます。

`.env` はDocker Composeが自動で読み込みますが、通常のシェルには自動で読み込まれません。DB接続確認にはVS Codeの **RPG: DB connection check** 構成を使ってください。

VS CodeでJDBCドライバーが見つからない場合は、コマンドパレットから **Java: Reload Projects** を実行し、Maven依存関係の読み込み後に再度起動してください。

## 停止

```powershell
docker compose down
```

停止してもDBデータは保持されます。`docker compose down -v` はDBデータを削除するため、必要な場合以外は実行しないでください。
