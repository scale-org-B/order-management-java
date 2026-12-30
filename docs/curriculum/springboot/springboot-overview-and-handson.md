# Spring Bootの概要と体験ハンズオン

この教材では、用意されている小さな勤怠管理アプリを動かしながら、Spring BootによるWebアプリケーション開発の入口を体験します。

最初にSpring BootとSpring MVCの仕組みを確認し、その後でアプリの起動、画面表示、フォーム送信、コード変更、簡単な機能追加を行います。Spring Bootを初めて学ぶ方向けの教材です。

## この教材のゴール

この教材を終えると、次のことができるようになります。

- Spring、Spring Framework、Spring Boot、Spring MVCの関係を説明できる
- Mavenと`pom.xml`の役割を説明できる
- Spring Bootアプリを起動、確認、停止できる
- `Controller`から`Model`を通じてThymeleafへ値を渡せる
- GETによる画面表示とPOSTによるフォーム送信の違いを説明できる
- ControllerとHTMLを変更し、画面へ反映できる
- 簡単な表示項目を自分で追加できる
- エラーが起きた場所を、ターミナル、ブラウザ、ソースコードから切り分けられる

## 今回体験するアプリ

使用するのは、勤怠情報を表示する研修用アプリです。

- ブラウザでトップ画面を表示する
- 今日の日付と勤怠状況を表示する
- フォームへ名前を入力する
- 送信した名前を使って挨拶を表示する

データベース、ログイン、実際の出勤・退勤処理は扱いません。今回は、Spring Bootがリクエストを受け取り、Javaで処理し、HTMLを返す流れに集中します。

## まず全体像をつかむ

Spring Bootを初めて学ぶと、アノテーションやファイル名が一度にたくさん登場します。最初からすべてを暗記する必要はありません。まずは、次の1本の流れをつかんでください。

```text
ブラウザで操作する
  ↓
Spring Bootアプリがリクエストを受け取る
  ↓
ControllerのJavaメソッドが処理する
  ↓
ThymeleafがJavaの値をHTMLへ埋め込む
  ↓
完成したHTMLがブラウザへ返る
```

今回の体験アプリでは、次の部品がこの流れを担当します。

| 利用者から見える動き | 担当するもの |
| --- | --- |
| `http://localhost:8080/`を開く | 組み込みTomcatと`@GetMapping("/")` |
| 今日の日付や状態を用意する | `HomeController.java` |
| Javaの値を画面へ渡す | `Model` |
| 値を埋め込んだHTMLを作る | Thymeleafと`index.html` |
| 画面の色や配置を整える | `styles.css` |
| 名前を送信する | HTMLの`<form>`と`@PostMapping("/greet")` |

### 店にたとえると

Webアプリの処理を店にたとえると、ブラウザは利用者、Controllerは受付、Modelは受付から画面担当へ渡すメモ、Thymeleafはメモを使って見やすい書類へ整える担当者です。

| Webアプリの部品 | 店にたとえた役割 |
| --- | --- |
| 組み込みTomcat | 利用者からの依頼を受け入れる店の入口 |
| Controller | 依頼内容を確認する受付 |
| Model | 受付から画面担当へ渡すメモ |
| Thymeleaf | メモを使って書類を完成させる担当者 |
| HTMLレスポンス | 利用者へ渡す完成した書類 |

```text
利用者（ブラウザ）
  │「トップ画面を見たい」「この名前で挨拶してほしい」
  ▼
受付（Controller）
  │ 必要な値を用意する
  ▼
書類作成（Thymeleaf）
  │ 値をHTMLへ埋め込む
  ▼
利用者へ画面を返す
```

より大きなアプリでは、受付の後ろに、業務判断を行うServiceやデータを保存するRepository、Databaseが加わります。今回のアプリは、最初の流れを見通しやすくするため、Controllerと画面表示に絞っています。

### 今回扱う範囲と、まだ扱わない範囲

| 分類 | 内容 |
| --- | --- |
| 実際に操作する | Spring Bootの起動、Controller、Model、Thymeleaf、GET、POST、HTML、CSS |
| 概要だけ知る | Service、Repository、Database、DI |
| 今回は扱わない | DB保存、ログイン、権限制御、実際の勤怠処理、Docker |

「扱わない仕組み」まで先に実装する必要はありません。まずは、ブラウザとJavaの処理がつながるところを体験します。

---

## 1. Spring Bootとは

### 1.1 フレームワークとは

フレームワークは、アプリケーション開発で繰り返し必要になる仕組みをまとめた土台です。

Webアプリケーションには、次のような共通処理があります。

- Webサーバーを起動する
- URLに対応するJavaの処理を呼び出す
- 入力値を受け取る
- HTMLを組み立ててブラウザへ返す
- 設定ファイルを読み込む
- エラーを処理する

これらを毎回すべて自作する代わりに、フレームワークが提供する決められた仕組みを利用します。開発者は、アプリ固有の処理へ集中しやすくなります。

### 1.2 SpringとSpring Boot

名前が似ていますが、それぞれの位置づけは次のとおりです。

| 用語 | この教材での捉え方 |
| --- | --- |
| Java | アプリ固有の処理を書くプログラミング言語 |
| Maven | Javaのライブラリ取得、コンパイル、ビルド、起動を助けるツール |
| Spring | Javaアプリケーション開発を支援する技術群の総称 |
| Spring Framework | DIやWeb MVCなど、Springの中心となる仕組み |
| Spring Boot | Springを少ない設定で起動しやすくする仕組み |
| Spring MVC | URL、Controller、画面を結び付けるWeb機能 |

このアプリでは、`spring-boot-starter-web`の標準構成により、Webサーバーとして動作するTomcatがアプリに組み込まれます。別途Tomcatへファイルを配置しなくても、次のコマンドでWebアプリを起動できます。

```bash
mvn spring-boot:run
```

### 1.3 Spring Bootが減らしてくれる作業

Spring Bootには、よく使う構成を自動的に準備する仕組みがあります。

- 依存関係から必要な設定を判断する
- 組み込みTomcatを起動する
- 決められた場所からControllerやHTMLを探す
- `application.yml`から設定を読み込む
- Spring Boot向けの標準的な初期値を用意する

たとえば、HTMLテンプレートを`src/main/resources/templates`へ置くと、Thymeleafのテンプレートとして扱われます。このような「よく使われる配置や書き方を規約として決め、個別設定を減らす」という考え方を、Convention over Configurationと呼びます。

### 1.4 Spring Bootを使わない場合との違い

JavaでWebアプリを動かすには、本来、Webサーバーの準備、必要なライブラリの選択、設定ファイルの作成、各部品の登録などが必要です。

Spring Bootは、それらをすべてなくすわけではありません。よく使われる組み合わせを判断し、標準的な設定を自動で用意することで、開発者が個別に書く設定を減らします。

| Spring Bootが助けること | 開発者が書くこと |
| --- | --- |
| 組み込みTomcatの起動 | アプリ固有のController |
| Spring MVCの基本設定 | URLと処理の対応 |
| 指定された場所から部品を探す | 画面へ渡す値や条件分岐 |
| Starterに応じた自動設定 | HTMLテンプレートや業務処理 |
| 設定ファイルの読み込み | ポート番号など必要な設定値 |

Spring Bootを使っても、JavaやHTTPの知識が不要になるわけではありません。共通的な準備を任せ、作りたい機能に集中しやすくする仕組みだと考えてください。

### 1.5 Javaコードがブラウザから使えるようになるまで

ソースコードのままでは、ブラウザからJavaアプリを利用できません。Mavenでビルドし、Spring Bootを起動することで、Webリクエストを待ち受けるアプリになります。

```mermaid
flowchart LR
    A["Javaソース<br>.java"] --> B["Maven"]
    B -->|"mvn spring-boot:run<br>コンパイル後に起動"| D["Spring Bootを起動"]
    B -->|"mvn package"| J["実行可能JAR<br>.jar"]
    J -->|"java -jar"| D
    D --> E["組み込みTomcat<br>8080番で待ち受け"]
    E --> F["ブラウザから利用"]
```

今回使用する`mvn spring-boot:run`は、必要なコンパイルを行ってから、そのままSpring Bootを起動するコマンドです。

別の起動方法として、`mvn package`で実行可能JARを作り、`java -jar ...`で起動する方法もあります。

```text
開発中にすぐ起動する     mvn spring-boot:run
JARを作ってから起動する  mvn package → java -jar ...
```

このハンズオンでは、操作を単純にするため`mvn spring-boot:run`を使用します。

---

## 2. Spring MVCで画面が表示される仕組み

### 2.1 Webアプリの基本：リクエストとレスポンス

Webアプリは、ブラウザから送られる要求を待っています。この要求をHTTPリクエスト、アプリから返す結果をHTTPレスポンスと呼びます。

この教材で開くURLを分解すると、次の意味になります。

| URLの部分 | 意味 |
| --- | --- |
| `http` | ブラウザとアプリが通信するときの決まり |
| `localhost` | 自分が今操作しているPC |
| `8080` | PC上のどのアプリへ届けるかを区別するポート番号 |
| `/` | Spring Bootアプリ内の処理を選ぶパス |

したがって、`http://localhost:8080/`は「自分のPCで8080番を使って待っているアプリの、`/`という処理へHTTPでアクセスする」という意味です。

```text
ブラウザ
  │ HTTPリクエスト
  │ 例: GET /
  ▼
Spring Bootアプリ
  │ HTTPレスポンス
  │ 例: 200 OK + HTML
  ▼
ブラウザに画面が表示される
```

HTTPリクエストには、主に次の情報があります。

| 情報 | 例 | 意味 |
| --- | --- | --- |
| メソッド | `GET`、`POST` | 取得するのか、値を送るのか |
| パス | `/`、`/greet` | どの処理を利用したいか |
| パラメーター | `name=Shinesoft` | アプリへ渡す値 |

HTTPレスポンスには、結果を表すステータスコードと、HTMLなどの本文があります。

| ステータス | 意味 |
| --- | --- |
| `200 OK` | 処理に成功した |
| `404 Not Found` | 対応するURLやファイルが見つからない |
| `500 Internal Server Error` | アプリの処理中にエラーが起きた |

Spring MVCは、このHTTPリクエストをJavaのメソッドへ結び付け、処理結果をHTTPレスポンスとして返す役割を担います。

### 2.2 MVCとは

MVCは、アプリケーションの役割を分けて考える方法です。

| 役割 | このアプリでの担当 |
| --- | --- |
| Model | Controllerから画面へ渡す値 |
| View | Thymeleafで書かれたHTML |
| Controller | URLに対応する処理と画面の選択 |

今回の主なファイルは次のように対応します。

| ファイル | 役割 |
| --- | --- |
| `HomeController.java` | リクエストを受け取り、画面へ値を渡す |
| `index.html` | 渡された値を埋め込んでHTMLを作る |
| `styles.css` | 画面の見た目を整える |

### 2.3 最初の画面を表示する流れ

ブラウザで`http://localhost:8080/`を開いたとき、次の順番で処理されます。

```text
ブラウザ
  │ GET /
  ▼
Spring Boot（組み込みTomcat）
  │ URLに対応するメソッドを探す
  ▼
HomeController.index()
  │ Modelへ日付や状態を入れる
  │ "index"を返す
  ▼
templates/index.html
  │ ThymeleafがModelの値をHTMLへ埋め込む
  ▼
ブラウザへ完成したHTMLを返す
```

Controllerの次の記述が、GET `/`とJavaのメソッドを結び付けます。

```java
@GetMapping("/")
public String index(Model model) {
    // 画面へ渡す値を用意する
    return "index";
}
```

`return "index"`は、通常の文字列を画面へ直接表示する指定ではありません。`src/main/resources/templates/index.html`を使う、というView名です。

### 2.4 フォームを送信する流れ

名前を入力して「あいさつする」を押すと、ブラウザはPOST `/greet`を送信します。

```text
ブラウザのフォーム
  │ POST /greet
  │ name=入力した名前
  ▼
HomeController.greet()
  │ @RequestParamでnameを受け取る
  │ Modelへ挨拶メッセージを入れる
  ▼
templates/index.html
  │ メッセージをHTMLへ埋め込む
  ▼
ブラウザへ完成したHTMLを返す
```

Controllerでは、次のようにPOSTと入力値を受け取ります。

```java
@PostMapping("/greet")
public String greet(@RequestParam("name") String name, Model model) {
    addAttendanceSummary(model);

    String trimmedName = name.trim();
    model.addAttribute("name", trimmedName);

    if (trimmedName.isEmpty()) {
        model.addAttribute("greetingMessage", "名前を入力してください。");
    } else {
        model.addAttribute(
            "greetingMessage",
            trimmedName + "さん、Spring Bootへようこそ！"
        );
    }

    return "index";
}
```

### 2.5 GETとPOSTの違い

| 観点 | GET | POST |
| --- | --- | --- |
| 主な用途 | 画面やデータを取得する | 入力内容を送って処理する |
| 今回のURL | `/` | `/greet` |
| Controller | `@GetMapping` | `@PostMapping` |
| ブラウザ操作 | ページを開く | フォームを送信する |

今回のPOSTは学習用のため、受け取った名前をデータベースへ保存しません。

### 2.6 Thymeleafは何をしているのか

通常のHTMLに書いた文字は、誰が開いても同じ内容です。一方、日付、利用者名、処理結果などは、リクエストごとに変わります。

Thymeleafは、HTMLを土台として読み込み、Controllerから渡された値を埋め込んで、最終的なHTMLを作ります。

```text
HTMLテンプレート
  日付: ${workDate}
  状態: ${statusLabel}

        ＋ Controllerから渡した値

  workDate   = 2026-07-29
  statusLabel = 未出勤

        ↓ Thymeleafが処理

ブラウザへ返すHTML
  日付: 2026-07-29
  状態: 未出勤
```

ブラウザが受け取るのは、Thymeleafの式を処理した後の通常のHTMLです。ブラウザがJavaコードや`Model`を直接実行しているわけではありません。

### 2.7 アノテーションはSpringへの目印

`@Controller`や`@GetMapping`のように`@`から始まる記述をアノテーションと呼びます。この教材では、「クラスやメソッドの役割をSpringへ伝える目印」と考えてください。

| アノテーション | Springへ伝えること |
| --- | --- |
| `@SpringBootApplication` | このクラスをSpring Bootアプリの起点にする |
| `@Controller` | このクラスが画面用のControllerである |
| `@GetMapping("/")` | GET `/`をこのメソッドで処理する |
| `@PostMapping("/greet")` | POST `/greet`をこのメソッドで処理する |
| `@RequestParam("name")` | リクエストの`name`を引数で受け取る |

Spring Bootは起動時にこれらの目印を探し、必要な部品とURLの対応を準備します。そのため、コードのどこからも`new HomeController()`を実行していなくても、`HomeController`がリクエストを処理できます。

ここから先のDI、Service、Repositoryなどは、より大きなアプリで使う発展的な全体像です。今回のハンズオンを始める時点では、「今後このような部品が加わる」と読み流して構いません。

### 2.8 発展：DIで必要な部品をSpringから受け取る

DIはDependency Injectionの略で、日本語では「依存性の注入」と呼ばれます。名前は難しく見えますが、最初は「クラスが必要とする部品を、Springに用意して渡してもらう仕組み」と考えてください。

たとえば、より大きなアプリではControllerがServiceを必要とします。Controller自身がServiceを作る代わりに、Springが起動時に両方を用意し、組み合わせます。

```mermaid
flowchart LR
    S["Spring"] -->|"作成して渡す"| C["Controller"]
    S -->|"作成して渡す"| V["Service"]
    C -->|"利用する"| V
```

今回の`HomeController`は、まだServiceを使わないため、DIのコードは登場しません。今後クラスが増えたときに「必要な部品をSpringから受け取る」と理解できれば十分です。

### 2.9 発展：より大きなアプリの役割分担

今回の体験アプリはControllerと画面に集中しています。データベースを使う実務的なアプリでは、処理を次のように分けることが一般的です。

| 部品 | 主な役割 | 店にたとえると |
| --- | --- | --- |
| Controller | リクエストを受け、返す画面やデータを決める | 受付 |
| Service | 業務上の判断や処理の順序を担当する | 担当者 |
| Repository | データベースへの保存や検索を担当する | 保管庫の窓口 |
| Database | ユーザーや勤怠データを保存する | 保管庫 |

たとえば実際の出勤処理を作る場合は、おおむね次の順番になります。

```text
ブラウザ
  ↓「出勤する」
Controller
  ↓ リクエストを受け付ける
Service
  ↓「今日はまだ出勤していないか」を判断する
Repository
  ↓ データを保存する
Database
```

Controllerへすべての処理を書くと、機能が増えたときに役割が分かりにくくなります。業務判断をService、データ操作をRepositoryへ分けることで、コードを探しやすく、変更しやすくします。

### 2.10 発展：実際のアプリで追加される仕組み

今回の体験後、アプリの機能が増えると次の仕組みも必要になります。

| 仕組み | 役割 |
| --- | --- |
| Entity | データベースのデータをJavaオブジェクトとして表す |
| JPA | Javaオブジェクトとデータベースの表を対応させる |
| Validation | 未入力や不正な値を確認する |
| Spring Security | ログインとアクセス権限を確認する |
| Profile | 使用する設定のまとまりを実行環境に応じて切り替える |
| 環境変数 | Javaコードの外からポート番号などの設定値を渡す |

これらは今回のアプリには実装しません。「Controllerの後ろに、目的ごとの部品が追加されていく」という全体像だけ覚えておきましょう。

---

## 3. Mavenとプロジェクト構成

### 3.1 Mavenとは

Mavenは、Javaプロジェクトの依存関係管理とビルドを行うツールです。

- 必要なライブラリを取得する
- Javaソースをコンパイルする
- テストを実行する
- 実行可能なJARを作る
- Spring Bootアプリを起動する

プロジェクトで利用するライブラリやビルド方法は、`pom.xml`に記述されています。

### 3.2 Starter

Spring Bootでは、用途ごとに必要なライブラリをまとめたStarterを利用できます。このアプリでは、主に次の2つを使用します。

| 依存関係 | 用途 |
| --- | --- |
| `spring-boot-starter-web` | Spring MVC、組み込みTomcat、Web機能 |
| `spring-boot-starter-thymeleaf` | ThymeleafによるHTML生成 |

Starterを利用すると、関連するライブラリを1つずつ選んで追加する必要がありません。

### 3.3 Mavenでビルドすると何ができるのか

Javaソースの`.java`ファイルは、そのままではJava仮想マシンが実行できません。Java仮想マシン（JVM）は、コンパイル済みのJavaプログラムを動かす仕組みです。Mavenはコンパイルを行い、JVMが実行できる`.class`ファイルへ変換します。

さらに`mvn package`を実行すると、クラス、HTML、CSS、設定ファイルなどをJARへまとめます。Spring Bootの実行可能JARには、依存ライブラリと組み込みWebサーバーも含まれます。

```text
src/main/java       Javaソース
src/main/resources  HTML、CSS、設定
        │
        ▼ Mavenでビルド
target/classes      コンパイル・コピーされた実行用ファイル
target/*.jar        配布・起動できるJAR
```

`target`はMavenが作り直すフォルダです。中のファイルを直接修正しても、次のビルドで上書きされます。必ず`src`配下のファイルを編集します。

### 3.4 使用するフォルダ

教材とアプリの場所は異なります。

| 用途 | リポジトリルートからのパス |
| --- | --- |
| この教材 | `docs/curriculum/springboot/springboot-overview-and-handson.md` |
| 操作するアプリ | `stages/springboot-experience` |

### 3.5 アプリのファイル構成

```text
stages/springboot-experience/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── com/shinesoft/attendance/
        │       ├── AttendanceManagementApplication.java
        │       └── web/
        │           └── HomeController.java
        └── resources/
            ├── application.yml
            ├── static/
            │   └── styles.css
            └── templates/
                └── index.html
```

| パス | 役割 |
| --- | --- |
| `pom.xml` | Mavenの依存関係とビルド設定 |
| `AttendanceManagementApplication.java` | アプリの開始地点 |
| `HomeController.java` | GETとPOSTを処理するController |
| `application.yml` | ポート番号などの設定 |
| `templates/index.html` | ThymeleafのHTMLテンプレート |
| `static/styles.css` | ブラウザへそのまま返すCSS |
| `target` | Mavenが作る成果物。手作業では編集しない |

### 3.6 `application.yml`と設定値

アプリには、Javaの処理とは別に変更したい設定があります。

- アプリ名
- Webサーバーのポート番号
- ログの出力量
- Thymeleafの設定

Spring Bootでは、これらを主に`application.yml`へ書きます。

この体験アプリには、次の設定があります。

```yaml
server:
  port: ${SERVER_PORT:8080}
```

`${SERVER_PORT:8080}`は、「環境変数`SERVER_PORT`があればその値を使い、なければ8080を使う」という意味です。

```text
SERVER_PORTなし       → 8080番で起動
SERVER_PORT=8081      → 8081番で起動
```

Javaコードを書き換えずに、実行する環境から設定を変えられる点が重要です。データベースの接続先やパスワードなども、実際のアプリでは設定ファイルや環境変数を利用します。

## 概要の理解度チェック

ハンズオンへ進む前に、資料を見ながら次の問いへ答えてみましょう。

1. Spring Bootは、JavaのWebアプリ開発で何を助ける仕組みですか。
2. ブラウザからGET `/`が送られた後、どの部品を通ってHTMLが返りますか。
3. ControllerとThymeleafは、それぞれ何を担当しますか。
4. `@GetMapping("/")`はSpringへ何を伝えていますか。
5. Mavenと`pom.xml`は何のために使いますか。
6. `src`と`target`のうち、開発者が編集するのはどちらですか。
7. 大きなアプリでServiceとRepositoryを分けるのはなぜですか。

答えに詰まっても問題ありません。上の図や表へ戻り、「ブラウザ → Spring Boot → Controller → Thymeleaf → ブラウザ」の順番を説明できれば、ハンズオンを始められます。

---

## 4. ハンズオンの準備

### 4.1 必要な環境

- JDK 17
- Maven 3.9以上
- Git
- VS Codeなどのテキストエディター
- EdgeまたはChrome
- Mavenが初回にライブラリを取得するためのインターネット接続

Javaについては、クラス、メソッド、引数、戻り値、`String`、`if` / `else`、`package`、`import`をおおまかに読めることを前提とします。不安な場合は、先に[Javaハンズオン](../java/java-handson/README.md)で基礎を確認してください。Spring固有のアノテーションやMavenプロジェクトの構成は、この教材内で説明します。

この教材のコマンド例はGit Bashを基準にしています。PowerShellでも、`cd`、`java`、`mvn`の各コマンドは同様に実行できます。

### 4.2 バージョンを確認する

ターミナルで次を実行します。

```bash
java -version
mvn -version
git --version
```

確認する内容は次のとおりです。

- `java -version`に17が含まれる
- `mvn -version`が成功し、使用中のJavaも17になっている
- `git --version`が成功する

`java`または`mvn`が見つからない場合は、先へ進まず、後半の[トラブルシューティング](#12-トラブルシューティング)を確認してください。

### 4.3 アプリのフォルダへ移動する

リポジトリをホームディレクトリ直下へ配置している場合は、次を実行します。

```bash
cd ~/order-management-java/stages/springboot-experience
```

別の場所へ配置している場合は、自分の環境にある`order-management-java/stages/springboot-experience`へ移動してください。

現在地と主要ファイルを確認します。

Git Bash:

```bash
pwd
ls pom.xml src/main/java src/main/resources
```

PowerShell:

```powershell
Get-Location
Get-ChildItem pom.xml, src/main/java, src/main/resources
```

`pom.xml`が見つからない場合は、実行場所が違います。

---

## 5. 起動前にコードを読む

動かす前に、Spring Bootがどのファイルを使うのか確認します。

### 5.1 起動クラス

`src/main/java/com/shinesoft/attendance/AttendanceManagementApplication.java`を開きます。

```java
@SpringBootApplication
public class AttendanceManagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(AttendanceManagementApplication.class, args);
    }
}
```

確認する点:

- `main`メソッドがJavaアプリの開始地点
- `SpringApplication.run(...)`がSpring Bootを起動する
- `@SpringBootApplication`が自動設定とクラス検索の起点になる

Spring Bootは、起動クラスがある`com.shinesoft.attendance`と、その下のパッケージを検索します。`HomeController`が`com.shinesoft.attendance.web`に置かれているため、自動的に見つけられます。

### 5.2 Controller

`src/main/java/com/shinesoft/attendance/web/HomeController.java`を開きます。

注目する記述:

```java
@Controller
public class HomeController {
```

`@Controller`により、このクラスは画面表示を担当するControllerとしてSpringへ登録されます。

```java
@GetMapping("/")
public String index(Model model) {
```

ブラウザからGET `/`を受信したときに、`index`メソッドが呼ばれます。

```java
model.addAttribute("statusLabel", "未出勤");
```

`Model`へ`statusLabel`という名前で値を入れています。

```java
@PostMapping("/greet")
public String greet(@RequestParam("name") String name, Model model) {
```

POST `/greet`を受信したときに、フォームの`name`を受け取ります。

### 5.3 Thymeleafテンプレート

`src/main/resources/templates/index.html`を開きます。

```html
<span class="status-badge" th:text="${statusLabel}">未出勤</span>
```

`${statusLabel}`は、ControllerがModelへ入れた`statusLabel`と対応します。Thymeleafが処理すると、`th:text`を付けた要素の内容がModelの値に置き換わります。

フォームでは、送信先とHTTPメソッドを次のように指定しています。

```html
<form th:action="@{/greet}" method="post">
  <input name="name" type="text" />
  <button type="submit">あいさつする</button>
</form>
```

対応関係は次のとおりです。

| HTML | Controller |
| --- | --- |
| `th:action="@{/greet}"` | `@PostMapping("/greet")` |
| `method="post"` | `@PostMapping` |
| `name="name"` | `@RequestParam("name") String name` |

### 5.4 設定ファイル

`src/main/resources/application.yml`を開きます。

```yaml
server:
  port: ${SERVER_PORT:8080}
```

環境変数`SERVER_PORT`が設定されていなければ、8080番ポートを使用します。

YAMLは字下げで構造を表します。タブではなく、半角スペースを使用してください。

---

## 6. アプリを起動する

### 6.1 Mavenで確認する

`stages/springboot-experience`で次を実行します。

```bash
mvn test
```

このプロジェクトにはまだ自動テストがありませんが、Mavenが依存関係を解決し、Javaをコンパイルできることを確認できます。

最後に`BUILD SUCCESS`と表示されれば成功です。初回はライブラリをダウンロードするため、時間がかかることがあります。

### 6.2 Spring Bootを起動する

```bash
mvn spring-boot:run
```

ログに次のような内容が表示されれば起動成功です。

```text
Tomcat started on port 8080
Started AttendanceManagementApplication
```

このターミナルはアプリが動いている間、入力待ちには戻りません。エラーではありません。アプリを動かしたまま別のコマンドを試す場合は、もう1つターミナルを開きます。

### 6.3 ブラウザで開く

ブラウザで次を開きます。

```text
http://localhost:8080/
```

確認する内容:

- 「勤怠管理システム（MVP）」と表示される
- 「Spring Bootが画面を表示しました。」と表示される
- 今日の日付が表示される
- 勤怠状態が「未出勤」になっている
- CSSが適用され、カード状の画面になっている

ここまでの処理はGET `/`です。

---

## 7. フォーム送信を体験する

### 7.1 名前を送信する

1. 名前欄へ自分の名前を入力する
2. 「あいさつする」を押す
3. 「○○さん、Spring Bootへようこそ！」と表示されることを確認する

この操作では、ブラウザからPOST `/greet`が送信されています。

### 7.2 空のまま送信する

名前を消し、「あいさつする」を押します。

「名前を入力してください。」と表示されます。Controllerにある次の条件分岐が実行された結果です。

```java
if (trimmedName.isEmpty()) {
    model.addAttribute("greetingMessage", "名前を入力してください。");
} else {
    model.addAttribute("greetingMessage", trimmedName + "さん、Spring Bootへようこそ！");
}
```

### 7.3 入力値が画面へ戻るまでを追う

次の4か所を順に見比べます。

1. HTMLの`name="name"`
2. Controllerの`@RequestParam("name") String name`
3. Controllerの`model.addAttribute("name", trimmedName)`
4. HTMLの`th:value="${name}"`

同じ`name`という名前を使うことで、フォーム、Java、Model、HTMLがつながっています。

---

## 8. コードを変更して反映する

### 8.1 挨拶メッセージを変更する

`HomeController.java`の次の行を探します。

```java
model.addAttribute("greetingMessage", trimmedName + "さん、Spring Bootへようこそ！");
```

例として、次のように変更して保存します。

```java
model.addAttribute("greetingMessage", trimmedName + "さん、ハンズオン成功です！");
```

### 8.2 再起動する

起動中のターミナルで`Ctrl + C`を押し、アプリを停止します。その後、もう一度起動します。

```bash
mvn spring-boot:run
```

ブラウザを再読み込みし、名前を送信します。変更後のメッセージが表示されれば成功です。

Javaコードを変更した場合は、今回の構成ではアプリを再起動します。

### 8.3 HTMLの見出しを変更する

`src/main/resources/templates/index.html`にある次の見出しを、自分の好きな文言へ変更します。

```html
<h2>Spring Bootへようこそ</h2>
```

保存後、起動中のターミナルで`Ctrl + C`を押し、アプリを再起動します。

```bash
mvn spring-boot:run
```

ブラウザを再読み込みし、見出しが変わったことを確認します。`application.yml`ではThymeleafのキャッシュを無効にしていますが、今回のMaven起動では変更したHTMLを実行先へコピーするために再起動が必要です。

---

## 9. ミニ演習：表示項目を自分で追加する

ControllerとThymeleafの対応を確認するため、研修テーマを画面へ追加します。

### 完成条件

- Controllerから`trainingTopic`という名前で値を渡す
- 画面に「今日のテーマ: Spring Boot入門」と表示する
- 初回表示とフォーム送信後の両方で表示される

### ヒント1：値を追加する場所

初回表示とフォーム送信の両方から呼ばれる、次のメソッドを探します。

```java
private void addAttendanceSummary(Model model) {
```

この中で、次の形式を使って値を追加できます。

```java
model.addAttribute("キー", "画面へ渡す値");
```

### ヒント2：HTMLで受け取る方法

`index.html`の表示したい場所へ、次の形式で記述します。

```html
<span th:text="${キー}">代わりに表示する文字</span>
```

### 動作確認

1. JavaファイルとHTMLファイルを保存する
2. アプリを再起動する
3. トップ画面で「今日のテーマ: Spring Boot入門」を確認する
4. 名前を送信する
5. 送信後も研修テーマが表示されることを確認する

<details>
<summary>実装例を確認する</summary>

`HomeController.java`の`addAttendanceSummary`へ追加します。

```java
model.addAttribute("trainingTopic", "Spring Boot入門");
```

`index.html`の任意のパネル内へ追加します。

```html
<p>今日のテーマ: <span th:text="${trainingTopic}">テーマ</span></p>
```

</details>

---

## 10. 発展ミニ演習

余裕があれば、次から1つ選んで実施します。

### A. プレースホルダーを変更する

名前欄の`placeholder`を変更します。

```html
placeholder="例: Shinesoft"
```

これはHTMLだけの変更です。Controllerの変更は必要ありません。

### B. 挨拶の種類を増やす

フォームへ選択欄を追加し、選択した挨拶をControllerで受け取って表示します。

確認するポイント:

- HTMLの`name`と`@RequestParam`の名前
- `<select>`と`<option>`
- Controllerの条件分岐

### C. CSSを変更する

`src/main/resources/static/styles.css`の`--accent`を変更し、ボタンの色が変わることを確認します。

```css
--accent: #0ea5e9;
```

保存後にアプリを再起動し、ブラウザを再読み込みします。

---

## 11. 起動から画面表示までの振り返り

### 11.1 起動時

```text
pom.xml
  └─ 必要なStarterとビルド方法をMavenが確認

AttendanceManagementApplication.main()
  └─ SpringApplication.run(...)
       ├─ Springの仕組みを準備
       ├─ HomeControllerを検出
       └─ 組み込みTomcatを8080番で起動
```

### 11.2 GETによる初回表示

```text
GET /
  └─ HomeController.index()
       ├─ Modelへ値を格納
       └─ return "index"
            └─ templates/index.html
                 └─ 完成したHTMLを返す
```

### 11.3 POSTによるフォーム送信

```text
POST /greet + name
  └─ HomeController.greet()
       ├─ @RequestParamでnameを受け取る
       ├─ 条件分岐でメッセージを作る
       ├─ Modelへ値を格納
       └─ templates/index.htmlを返す
```

### 11.4 `templates`と`static`

| フォルダ | Spring Bootでの扱い |
| --- | --- |
| `templates` | Thymeleafが処理し、Modelの値を埋め込む |
| `static` | CSSや画像などを、そのままブラウザへ返す |

HTMLを`static`へ置くと、今回のようにThymeleafの式を処理する画面としては使えません。役割に合ったフォルダへ配置することが重要です。

---

## 12. トラブルシューティング

### `java: command not found`またはJavaが認識されない

JDK 17がインストールされ、`PATH`が設定されているか確認します。

```bash
java -version
```

VS Codeやターミナルを開いたままJDKを設定した場合は、一度すべて閉じてから開き直します。

### `mvn: command not found`またはMavenが認識されない

Maven 3.9以上をインストールし、`PATH`を設定します。

```bash
mvn -version
```

`mvn -version`に表示されるJavaが17になっていることも確認します。

### `The goal you specified requires a project to execute`

`pom.xml`がない場所でMavenを実行しています。

```bash
cd ~/order-management-java/stages/springboot-experience
```

別の場所へリポジトリを配置している場合は、その場所に合わせてください。

### 8080番ポートが使用中

ログに`Port 8080 was already in use`と表示された場合は、以前起動したアプリが残っていないか確認します。起動中のターミナルで`Ctrl + C`を押して停止します。

停止できないアプリが8080番を使用している場合は、一時的に別のポートで起動できます。

Git Bash:

```bash
SERVER_PORT=8081 mvn spring-boot:run
```

PowerShell:

```powershell
$env:SERVER_PORT = "8081"
mvn spring-boot:run
```

この場合は`http://localhost:8081/`を開きます。

PowerShellでは環境変数が現在のターミナルに残ります。アプリを停止した後、8080番へ戻す場合は次を実行します。

```powershell
Remove-Item Env:SERVER_PORT
```

停止確認や再起動後の確認では、実際に起動したポート番号のURLを使用してください。

### ライブラリをダウンロードできない

`Could not transfer artifact`や接続エラーが表示された場合は、インターネットへ接続できることを確認します。社内ネットワークでプロキシが必要な場合は、組織の手順に従ってMavenのプロキシ設定を行ってください。

### 404 Not Found

URLとControllerのマッピングを確認します。

- 初回画面: GET `/`
- フォーム送信: POST `/greet`

ブラウザのアドレス欄から`/greet`を直接開くとGETになるため、POST専用の`/greet`とは一致しません。トップ画面のフォームから送信してください。

### 500エラーまたはテンプレートが見つからない

次を確認します。

- Controllerが`return "index"`になっている
- ファイル名が`index.html`になっている
- `index.html`が`src/main/resources/templates`にある
- Thymeleafの`${...}`や`th:...`に入力ミスがない

詳しい原因は、アプリを起動したターミナルのエラーログに表示されます。ブラウザの画面だけで判断せず、最初に赤字のエラーと`Caused by`付近を確認します。

### Javaの変更が反映されない

1. ファイルを保存する
2. 起動中のターミナルで`Ctrl + C`を押す
3. `stages/springboot-experience`で再起動する

```bash
mvn spring-boot:run
```

4. ブラウザを再読み込みする

### CSSが反映されない

- `styles.css`が`src/main/resources/static`にあることを確認する
- アプリを停止し、`mvn spring-boot:run`で再起動する
- ブラウザで`Ctrl + F5`を押して再読み込みする
- `index.html`に`th:href="@{/styles.css}"`があることを確認する

---

## 13. アプリを停止する

アプリを起動したターミナルで、`Ctrl + C`を押します。

停止後に`http://localhost:8080/`を再読み込みし、接続できなくなれば停止しています。

`target`フォルダはMavenが作成したビルド結果です。削除しても次回のビルドで再作成されますが、通常は中のファイルを直接編集しません。変更するのは`src`配下のソースファイルです。

---

## 14. 完了チェック

- [ ] Spring BootがSpringを起動しやすくする仕組みだと説明できる
- [ ] Spring MVCのController、Model、Viewの役割を説明できる
- [ ] Mavenと`pom.xml`の役割を説明できる
- [ ] `stages/springboot-experience`で`mvn test`を実行できた
- [ ] `mvn spring-boot:run`でアプリを起動できた
- [ ] GET `/`でトップ画面を表示できた
- [ ] フォームからPOST `/greet`へ名前を送信できた
- [ ] `@RequestParam`とHTMLの`name`の対応を確認できた
- [ ] `Model`のキーとThymeleafの`${...}`の対応を確認できた
- [ ] Controllerのメッセージを変更し、画面へ反映できた
- [ ] HTMLの見出しを変更し、画面へ反映できた
- [ ] ミニ演習で新しい表示項目を追加できた
- [ ] `Ctrl + C`でアプリを停止できた

## 15. 用語まとめ

| 用語 | 意味 |
| --- | --- |
| Spring Framework | DIやSpring MVCなど、Springの中心となる機能を提供する土台 |
| Spring Boot | Springアプリを少ない設定で起動しやすくする仕組み |
| Spring MVC | HTTPリクエスト、Controller、画面を結び付ける仕組み |
| Maven | 依存関係管理とビルドを行うツール |
| JVM | コンパイル済みのJavaプログラムを実行する仕組み |
| 依存関係 | アプリが利用する外部ライブラリ |
| Starter | 用途に必要なライブラリをまとめた依存関係 |
| JAR | Javaのクラス、設定、リソースなどをまとめたファイル |
| HTTP | ブラウザとWebアプリが情報をやり取りするための決まり |
| リクエスト | ブラウザなどからアプリへ送る要求 |
| レスポンス | アプリが要求に対して返す結果 |
| localhost | 自分が操作しているPC自身を表す名前 |
| ポート | 同じPC上で通信先のアプリを区別する番号 |
| Controller | リクエストを受け取り、処理や表示先を決めるクラス |
| Model | Controllerから画面へ値を渡す入れ物 |
| View | ブラウザへ返す画面。この教材ではThymeleafテンプレート |
| Thymeleaf | Javaから渡された値をHTMLへ埋め込むテンプレートエンジン |
| アノテーション（Annotation） | `@Controller`など、クラスやメソッドへ役割を伝える記述 |
| DI | 必要な部品をSpringに用意して渡してもらう仕組み |
| Service | 業務上の判断や処理の順序を担当するクラス |
| Repository | データベースへの保存や検索を担当する窓口 |
| Entity | データベースのデータをJavaオブジェクトとして表すクラス |
| JPA | Javaオブジェクトとデータベースの表を対応させる共通ルール |
| Validation | 未入力や不正な値がないか確認すること |
| Spring Security | ログインやアクセス権限の確認を支援する仕組み |
| Profile | 使用する設定のまとまりを実行環境に応じて切り替える仕組み |
| 環境変数 | Javaコードの外からアプリへ渡す設定値 |
| GET | 主に画面やデータを取得するHTTPメソッド |
| POST | 主に入力内容を送信するHTTPメソッド |
| 組み込みTomcat | Spring Bootアプリ内で起動するWebサーバー |

これでSpring Bootの最初の体験は完了です。重要なのは、すべての記述を暗記することではなく、ブラウザからのリクエストがControllerへ届き、ModelとThymeleafを通って画面になる流れを追えることです。
