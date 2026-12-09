# fullstack-lab-web

学習用のタスク管理アプリ [fullstack-lab](https://github.com/ht-0328/fullstack-lab) の、画面と BFF です。

- 画面: ブラウザに表示するページ。Nuxt（Vue で画面を作るフレームワーク）と TypeScript で作る
- BFF: 画面専用のサーバー側 API。Kotlin と Spring Boot で作る
- BFF の機能: 利用者の認証（JWT の検証）、操作の認可（認可 API への問い合わせ）、API と認証 API の呼び出し、結果を画面向けの形にまとめること
- 呼び出し元: 画面が BFF を呼ぶ
- BFF の呼び出し先: API（[fullstack-lab-api](https://github.com/ht-0328/fullstack-lab-api)）、認可 API（[fullstack-lab-authz](https://github.com/ht-0328/fullstack-lab-authz)）、認証 API（[fullstack-lab-auth](https://github.com/ht-0328/fullstack-lab-auth)）
- 外部公開: fullstack-lab では、入口の Nginx が、画面と `/bff/` を公開する
- サブモジュール: fullstack-lab の `web/`
- 画面と BFF が同じリポジトリにある理由: 同じチームが開発する想定のため

JWT は、ログインした利用者に発行されるトークンです。

```
ブラウザ ─▶ Nginx ─┬─▶ 画面 ──┐
                   │          ▼
                   └────────▶ BFF ─┬─▶ 認可 API
                                   ├─▶ API
                                   └─▶ 認証 API
```

このリポジトリにあるのは、図の「画面」と「BFF」です。全体の構成と起動の手順は、[fullstack-lab の README](https://github.com/ht-0328/fullstack-lab#readme) にあります。

## 画面

| 画面 | パス | ファイル |
|---|---|---|
| タスク一覧 | `/` | [index.vue](frontend/app/pages/index.vue) |
| タスク登録 | `/tasks/new` | [tasks/new.vue](frontend/app/pages/tasks/new.vue) |
| タスク詳細 | `/tasks/{id}` | [`tasks/[id].vue`](<frontend/app/pages/tasks/[id].vue>) |
| 会員登録 | `/signup` | [signup.vue](frontend/app/pages/signup.vue) |
| パスワード変更 | `/me/password` | [me/password.vue](frontend/app/pages/me/password.vue) |

## BFF のエンドポイント

リクエストとレスポンスの項目は、[openapi/bff.yaml](openapi/bff.yaml) にあります。

| 機能 | メソッドとパス | 説明 |
|---|---|---|
| 会員登録 | `POST /bff/signup` | 一般利用者のアカウントを登録する。ログインしていなくても呼べる |
| ログイン中の利用者の取得 | `GET /bff/me` | ログイン中の利用者と、その利用者に許可された操作を返す。画面は、ボタンを出すかどうかの判断に使う |
| パスワード変更 | `PUT /bff/me/password` | ログイン中の利用者のパスワードを変える。一般利用者だけが使える |
| タスクの一覧取得 | `GET /bff/tasks` | 一般利用者には自分のタスクだけを、社員には全員のタスクを返す |
| タスクの登録 | `POST /bff/tasks` | 新しいタスクを登録する |
| タスクの詳細取得 | `GET /bff/tasks/{id}` | ID で指定したタスクと、期限日の補足情報（営業日か祝日か）をまとめて返す |
| タスクの完了 | `POST /bff/tasks/{id}/complete` | ID で指定したタスクを完了にする。本人か、ロール `task-admin` の社員だけが使える |

## フォルダ構成

```
web/
├── openapi/bff.yaml                    # 画面と BFF の間の OpenAPI の仕様
├── frontend/                           # 画面
│   ├── app/pages/                      # ページ
│   ├── app/composables/useBff.ts       # BFF を呼ぶ関数
│   ├── app/types/bff.d.ts              # 仕様から生成した型（手で直さない）
│   └── Dockerfile                      # 画面のイメージ。型チェックもここで動かす
├── bff/                                # BFF
│   ├── src/main/kotlin/                # BFF の実装（手で書くコード）
│   ├── src/generated/                  # 仕様から生成したコード（手で直さない）
│   ├── src/test/                       # 単体テスト
│   ├── gradle.properties               # 使う API クライアントのバージョン
│   └── Dockerfile                      # BFF のイメージ。単体テストもここで動かす
└── e2e/                                # E2E テスト
```

## OpenAPI の仕様と生成コード

- [openapi/bff.yaml](openapi/bff.yaml) は、画面と BFF の間の、リクエストとレスポンスの形式を書いた OpenAPI の仕様です。
- fullstack-lab では、この仕様を「契約」とも呼びます。
- 仕様から、次の 2 つのコードを生成します。

| 生成物 | 出力先 | 説明 |
|---|---|---|
| BFF 側のコード | `bff/src/generated` | リクエストを受け取るクラスのインターフェースと、リクエストとレスポンスのクラス。[BffController](bff/src/main/kotlin/com/example/fullstacklab/bff/task/BffController.kt) と [SignupController](bff/src/main/kotlin/com/example/fullstacklab/bff/account/SignupController.kt) が、このインターフェースを実装する |
| 画面側の型 | `frontend/app/types/bff.d.ts` | リクエストとレスポンスの TypeScript の型。[useBff.ts](frontend/app/composables/useBff.ts) が、この型を使って BFF を呼ぶ |

- 画面側は、型だけを生成します。HTTP の呼び出しは、`openapi-fetch`（生成した型を使って `fetch` を呼ぶライブラリ）が行います。理由は、fullstack-lab の [「画面側のクライアントは型だけ生成する」](https://github.com/ht-0328/fullstack-lab/blob/main/docs/architecture/README.md#画面側のクライアントは型だけ生成する) にあります。
- 生成したコードは git に入れます。手では直しません。
- 生成し忘れと手での修正は、「テスト」の節の型チェックと単体テストが見つけます（各 Dockerfile の `check-generated` ステージ）。

## 仕様の変更手順

1. [openapi/bff.yaml](openapi/bff.yaml) を直します。`info.version` も上げます。
2. コードを生成し直します。
   - BFF: `bff/` で `./gradlew generate`
   - 画面: `frontend/` で `npm run generate:bff`
   - ホストに JDK や Node.js が無いとき: fullstack-lab の `./scripts/generate.sh`
3. BFF の実装と、画面を直します。
4. 生成したコードも同じコミットに含めて、PR を出します。画面と BFF は、1 つの PR で一緒に変えます。

## API クライアントのバージョン

- BFF は、API、認可 API、認証 API を、それぞれの API クライアントで呼びます。API クライアントは、各リポジトリが仕様から生成して配っている Kotlin のライブラリです。
- BFF は、各リポジトリのソースを参照しません。API クライアントを、バージョンを指定して取得します。
- バージョンは、[bff/gradle.properties](bff/gradle.properties) で指定します。

| 設定 | API クライアント | 提供元 |
|---|---|---|
| `apiClientVersion` | `api-client` | [fullstack-lab-api](https://github.com/ht-0328/fullstack-lab-api) |
| `authzClientVersion` | `authz-client` | [fullstack-lab-authz](https://github.com/ht-0328/fullstack-lab-authz) |
| `authClientVersion` | `auth-client` | [fullstack-lab-auth](https://github.com/ht-0328/fullstack-lab-auth) |

- 提供元の API が変わったら、ここのバージョンを上げて、BFF の実装を合わせます。
- 取得元の Maven リポジトリ（Java と Kotlin のライブラリの置き場）は、次の環境変数で決まります。

| 環境変数 | 説明 | 既定値 |
|---|---|---|
| `MAVEN_REPO_URL` | 取得元の Maven リポジトリの URL | `http://localhost:8081/releases`（fullstack-lab がローカルで起動する Maven リポジトリ Reposilite） |
| `MAVEN_REPO_USER`、`MAVEN_REPO_PASSWORD` | 取得元の資格情報。GitHub Packages のように、取得に認証が要るときに指定する | なし |

## テスト

テストは 3 種類です。どれも Docker の中で動きます。ホストに JDK、Node.js、ブラウザは要りません。

| 種類 | コマンド | 確認内容 |
|---|---|---|
| 画面の型チェック | `docker build --target typecheck -f frontend/Dockerfile .` | 生成した型が仕様と一致すること。画面のコードに型の誤りが無いこと |
| BFF の単体テスト | `docker build --target test --network host -f bff/Dockerfile .` | 生成したコードが仕様と一致すること。BFF の処理（[bff/src/test/](bff/src/test/)） |
| E2E テスト | fullstack-lab で `./scripts/e2e-test.sh` | ブラウザで画面を操作し、ログインからタスクの操作までが動くこと（[e2e/tests/](e2e/tests/)） |

- **型チェックと単体テストの実行場所**: このリポジトリの直下です。Dockerfile が `openapi/bff.yaml` を読むためです。
- **単体テストの前提**: API クライアントを取得できることです。ローカルでは、先に fullstack-lab の `./scripts/publish-clients.sh` を実行します。
- **`--network host` の理由**: ビルドの中から、`localhost:8081` の Reposilite に届くようにするためです。
- **E2E テストのツール**: Playwright（ブラウザを自動で操作するテストツール）です。
- **E2E テストの前提**: fullstack-lab の全体が起動していることです。そのため、fullstack-lab のスクリプトから実行します。
- **E2E テストの一部だけの実行**: `./scripts/e2e-test.sh tests/auth.spec.ts`
- **E2E テストの接続先**: 次の環境変数で決まります。fullstack-lab のスクリプトが設定します。

| 環境変数 | 説明 | 既定値 |
|---|---|---|
| `E2E_BASE_URL` | 一般利用者向けの URL | `http://localhost:8080` |
| `E2E_STAFF_BASE_URL` | 社員向けの URL | `http://admin.localhost:8080` |
| `E2E_USER_PASSWORD` | テストユーザーのパスワード | `password` |

- **CI**: PR と main への push で、型チェックと単体テストを実行します（[.github/workflows/ci.yml](.github/workflows/ci.yml)）。E2E テストは、fullstack-lab の CI が実行します。

## 設計の文書

- 画面ごとの作り、BFF のエンドポイントごとの処理内容、JWT の検証、エラーレスポンス: fullstack-lab の [docs/design/web/](https://github.com/ht-0328/fullstack-lab/blob/main/docs/design/web/README.md)
