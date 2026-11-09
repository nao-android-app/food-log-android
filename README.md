# FoodLog

行ったお店の情報を手軽に記録・検索できるAndroidアプリです。

Jetpack Compose、MVVM、Roomを用いて開発しています。

## スクリーンショット

|                            Home                            |                                 Add                                 |                               Empty                                |
|:----------------------------------------------------------:|:-------------------------------------------------------------------:|:------------------------------------------------------------------:|
| <img src="docs/images/home.png" width="250" alt="ホーム画面" /> | <img src="docs/images/add_food_log.png" width="250" alt="記録追加画面" /> | <img src="docs/images/home_empty.png" width="250" alt="空のホーム画面" /> |

## 主な機能

- お店の登録
- お店の一覧表示
- 店舗名検索
- 店舗カテゴリの設定
- 訪問日の設定
- 評価の設定
- メモの入力

## 技術スタック

| カテゴリ       | 技術                                                                                               |
|------------|--------------------------------------------------------------------------------------------------|
| 言語         | Kotlin                                                                                           |
| UI         | Jetpack Compose、Material3                                                                        |
| アーキテクチャ    | MVVM、Repository                                                                                  |
| 状態管理       | ViewModel、StateFlow、SharedFlow                                                                   |
| 非同期処理      | Kotlin Coroutines、Flow                                                                           |
| Navigation | Navigation Compose                                                                               |
| データベース     | Room、SQLite                                                                                      |
| 依存関係の管理    | ViewModelFactory、Repositoryの差し替え                                                                 |
| テスト        | JUnit、Coroutine Test、Fake Repository、Room In-Memory DB、Compose UI Test、Android Instrumented Test |
| ビルド        | Gradle、AGP、KSP、Version Catalog                                                                   |

## アーキテクチャ

MVVMをベースに、UIとデータアクセスを分離しています。

```mermaid
flowchart TB
    subgraph Presentation["Presentation Layer"]
        UI["Compose UI<br/>Route / Screen"]
        VM["ViewModel<br/>UiState / StateFlow"]

        UI -->|"操作・イベント"| VM
        VM -->|"UiState"| UI
    end

    subgraph Data["Data Layer"]
        Repo["FoodLogRepository<br/>(interface)"]
        Impl["FoodLogRepositoryImpl"]
        DAO["FoodLogDao"]
        DB[("Room Database")]

        Impl -.->|"implements"| Repo
        Impl -->|"問い合わせ・更新"| DAO
        DAO -->|"読み書き"| DB
        DB -->|"Flow"| DAO
        DAO -->|"Entity / Flow"| Impl
    end

    VM -->|"取得・保存を依頼"| Repo
    Repo -->|"処理を委譲"| Impl
    Repo -->|"結果を返す"| VM

    Fake["FakeFoodLogRepository<br/>(test)"]
    Fake -.->|"Repositoryのテスト用実装"| Repo
```

- ViewModelで画面状態を管理し、StateFlowを通じてUIに公開
- RoomからFlowでデータを取得し、変更をUIに反映
- Repositoryを介してデータアクセスを抽象化
- ViewModelのテストではFake Repositoryを使用し、データアクセスを差し替え

## 工夫した点

### UI状態とイベントの分離

画面の状態をUiStateとしてStateFlowで管理し、画面遷移や保存完了などの一度だけ処理したいイベントをSharedFlowで分離しています。

### Fake RepositoryによるViewModelのテスト

ViewModelのテストではFake Repositoryを使用し、データアクセスの実装に依存せず、入力・保存・イベントなどの振る舞いを検証しています。

### 店舗名検索の表記揺れ対応

店舗名の登録時・検索時に文字列を正規化することで、表記揺れを吸収した検索を実現しています。

表示用の店舗名は元の文字列を保持し、検索用の正規化文字列を別途保存しています。

| 登録店舗名       | 検索入力 | 正規化後 | 検索結果 |
|-------------|------|------|------|
| ケーキ屋さん      | けーき  | ケーキ  | ヒット  |
| ケーキ屋さん      | ｹｰｷ  | ケーキ  | ヒット  |
| ケーキ屋さん      | ケｰキ  | ケーキ  | ヒット  |
| Cafe Aozora | ＣＡＦＥ | cafe | ヒット  |
| カフェ青空       | かふぇ  | カフェ  | ヒット  |

以下の表記揺れに対応しています。

- 全角・半角の統一（NFKC正規化）
- 大文字・小文字の統一
- ひらがな・カタカナの統一
- 長音記号などの表記揺れの吸収
- 検索文字列の前後の空白除去

空白のみの検索入力は検索条件なしとして扱い、店舗名が空白のみの場合は登録できないようにしています。

### DB Migration

カテゴリ機能の追加に伴い、DB Migrationを実装しました。

Migrationテストでは、既存データの保持と追加カラムの初期値を検証しています。

## テスト

以下のテストを実装しています。

| テスト対象                 | テスト内容                 |
|-----------------------|-----------------------|
| SearchQueryNormalizer | 検索文字列の正規化             |
| FoodLogMapper         | EntityからUI Modelへの変換  |
| AddFoodLogViewModel   | 入力・保存・イベント・エラー処理      |
| FoodLogDao            | 検索・保存・取得              |
| AppDatabaseMigration  | DB Migrationと既存データの保持 |
| FoodLogSearchBar      | Compose UIの操作         |

### テスト実行方法

```bash
# ローカルユニットテスト
./gradlew testDebugUnitTest

# Android端末・エミュレータで実行するテスト
./gradlew connectedDebugAndroidTest
```

Android Instrumented Testは、接続済みの端末または起動済みエミュレータで実行してください。

## 技術記事

- [ViewModelのテストでMockではなくFake Repositoryを選んだ理由](https://qiita.com/nao-android/items/aa17ccc4bd327d7e9096)
- [Jetpack ComposeでUiStateと一度だけ処理したいイベントをどう分けるか](https://qiita.com/nao-android/items/013f81ea878867b09b70)

## プロジェクト構成

```text
app/
├── src/
│   ├── main/
│   │   ├── java/com/nao/foodlog/
│   │   │   ├── data/
│   │   │   │   ├── local/
│   │   │   │   ├── repository/
│   │   │   │   └── search/
│   │   │   └── ui/
│   │   │       ├── home/
│   │   │       ├── add/
│   │   │       ├── component/
│   │   │       ├── model/
│   │   │       ├── theme/
│   │   │       └── util/
│   │   └── res/
│   ├── test/
│   └── androidTest/
└── docs/
    └── images/
        ├── home.png
        ├── add_food_log.png
        └── home_empty.png
```

## 今後の改善予定

- アクセシビリティの改善
- 訪問記録の編集・削除機能
- 詳細画面の追加
- CI導入

## セットアップ

1. リポジトリをClone

   ```bash
   git clone https://github.com/nao-android-app/food-log-android.git
   ```

2. Android Studioでプロジェクトを開く
3. Gradle Syncを実行
4. エミュレータまたは実機でアプリを起動

## License

[MIT License](LICENSE)
