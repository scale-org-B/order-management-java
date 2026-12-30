# Java ハンズオン（分割版）

関連資料:
- [Java研修 講師事前チェック](./INSTRUCTOR_CHECKLIST.md)

## 実行環境
- この教材のコマンドは Git Bash で実行する前提
- `mkdir -p`、`~/order-management-java/...`、`*.java`などはGit Bashの書き方
- PowerShell や cmd では一部のコマンド表記が異なる
- 前提環境は JDK 17（17.x）
- Java-21 の JUnit 演習のみ Maven が必要

## 標準コースの学習順

Java全般を順番に学ぶ場合は、次の本編をすべて実施します。
1. [Java-01 ハンズオン: Javaをはじめよう](./java-01-intro.md)
2. [Java-02 ハンズオン: プログラムの書き方](./java-02-program-flow.md)
3. [Java-03 ハンズオン: 変数と型](./java-03-variables-and-types.md)
4. [Java-04 ハンズオン: 式と演算子](./java-04-expressions-and-operators.md)
5. [Java-05 ハンズオン: 代表的なクラスライブラリ](./java-05-class-libraries.md)
6. [Java-06 ハンズオン: 条件分岐と繰り返し](./java-06-conditions-and-loops.md)
7. [Java-07 ハンズオン: 配列](./java-07-arrays.md)
8. [Java-08 ハンズオン: メソッド](./java-08-methods.md)
9. [Java-09 ハンズオン: インスタンスとクラス](./java-09-instances-and-classes.md)
10. [Java-10 ハンズオン: 複数クラスを用いた開発](./java-10-multi-class-development.md)
11. [Java-11 ハンズオン: さまざまなクラス機構](./java-11-class-mechanisms.md)
12. [Java-12 ハンズオン: カプセル化](./java-12-encapsulation.md)
13. [Java-13 ハンズオン: 継承](./java-13-inheritance.md)
14. [Java-14 ハンズオン: 高度な継承](./java-14-advanced-inheritance.md)
15. [Java-15 ハンズオン: 多態性](./java-15-polymorphism.md)
16. [Java-16 ハンズオン: Javaを支える標準クラス](./java-16-standard-classes.md)
17. [Java-17 ハンズオン: 例外](./java-17-exceptions.md)
18. [Java-18 ハンズオン: コレクション](./java-18-collections.md)
19. [Java-19 ハンズオン: Stream API](./java-19-stream-api.md)
20. [Java-20 ハンズオン: Oracle Javadocの読み方](./java-20-javadoc-reading.md)

## Spring Boot体験へ進む前の目安

Spring Boot体験を始めるために、Java教材をすべて完了する必要はありません。[Spring Bootの概要と体験ハンズオン](../../springboot/springboot-overview-and-handson.md)では、完成済みの`stages/springboot-experience`を起動し、Controller、Model、Thymeleaf、GET / POSTフォームの流れを確認します。

開始前に、次の内容をおおまかに読めることを目安にします。

- Javaのクラス、メソッド、引数、戻り値
- 変数、`String`、`if` / `else`
- `package`と`import`
- コンパイルエラーと実行時エラーの違い
- JDK 17とMavenを使ったコマンド実行

Spring固有のアノテーション、Spring MVC、Thymeleaf、Mavenプロジェクトの構成は、体験教材内で説明します。データベース、Spring Security、REST APIなどの発展内容は、この体験を始めるための前提には含めません。

Javaの基礎を確認できたら、[Spring Bootの概要と体験ハンズオン](../../springboot/springboot-overview-and-handson.md)へ進みます。

## 補講（不足項目補完 / 任意）
- [Java-06A 補講: switch / do-while / ラベル付き制御](./java-06a-advanced-control-flow.md)
- [Java-07A 補講: 参照型と多次元配列](./java-07a-reference-types-and-multidimensional-arrays.md)
- [Java-11A 補講: コンストラクタ連鎖（this / デフォルトコンストラクタ）](./java-11a-constructor-chaining.md)
- [Java-12A 補講: アクセス修飾子の使い分け](./java-12a-access-modifiers.md)
- [Java-13A 補講: 継承ルールの深掘り（super / 単一継承 / final）](./java-13a-inheritance-rules.md)
- [Java-16A 補講: 正規表現の基礎（メタ文字とエスケープ）](./java-16a-regex-basics.md)

## 読み方のルール
- `次の内容で作成` は、新しいファイルをその内容で作るという意味
- `次の内容に更新` は、前のコード全体を置き換えるという意味
- 各Stepで更新するJavaファイルは、原則として省略せず全コードを掲載する
- 前のStepから追加・変更した主な範囲は、`// ===== Step Xで追加・変更 =====` のコメントで示す
- 複数ファイルを使う章では、そのStepで変更するファイルだけ全コードを掲載し、変更しないファイルは再掲しない
- コンパイルエラーの確認、コマンド実行、Javadoc読解など、コード全体の再掲が学習目的にならないStepは例外とする
- `期待出力例` は、そのStepまたはレベルで画面に表示される出力全体の例
- `確認対象の出力（抜粋）` は、既存出力を省略し、その課題で特に確認する行だけを示す
- `期待結果` は、コンパイル成功、エラー確認、挙動の違いなど、画面出力以外も含む確認結果

### 初学者向けの説明基準

各章は、文章量を一律に増やすのではなく、次の順序で「何を変え、なぜ変えるか」を確認できる構成にします。

1. その章で初めて使う書式を、コードより先に分解して説明する
2. 可能な場合は、学習前の書き方と学習後の書き方を比較する
3. Stepの冒頭で、前のStepから何を追加・変更するかを説明する
4. 完成コード内のコメントで、追加・変更した主な範囲を示す
5. 実行前に注目する値や処理を示し、実行後に結果から分かることを説明する
6. 新しい書式が常に優れているとは限らない場合は、使い分けも説明する

コードを読むときは、次の順番で確認します。

```text
前のStepでできていたこと
  ↓
今回追加・変更する箇所
  ↓
実行すると何が変わるか
  ↓
その書き方を使う理由と使い分け
```

## 解答例
- Java-01〜Java-19 のミニ演習解答は `ミニ演習解答/` 配下に配置
- Java-20AとJava-20Bのミニ演習解答も `ミニ演習解答/` 配下に配置
- Java-20 と Java-21 は本文内に `解答例` セクションを含むため、別ファイルは作成していない
- ミニ演習解答は、各レベルについて「引き継ぐ内容」「変更・追記位置」「確認出力」を明記する
- 1ファイルで完結する演習は、原則として各レベルの解答にそのレベル完了時の全コードを掲載する
- コードが長く変更箇所が少ない場合は、「変更するファイル」「追加・変更位置」「前レベルから残す内容」を明記し、最終レベルの全コードまたは独立して適用できる変更コードを掲載する
- 複数ファイルの演習は、そのレベルで変更するファイルの全コードを優先し、変更しないファイルは再掲しない
- 前のレベルから追加・変更した主な範囲は、コード内のコメントで示す
- 一時的にエラーを確認するレベルは、変更前へ戻す箇所と、次のレベルが開始できる状態を明記する

## 配布前確認

講師は[Java研修 講師事前チェック](./INSTRUCTOR_CHECKLIST.md)に従い、次のコマンドをリポジトリルートで実行します。

```powershell
powershell -ExecutionPolicy Bypass -File scripts/verify-java-handson.ps1
```

## 方針
- `docs/curriculum/java/java.md` と同じ進行スタイル
- 実務で使う内容を優先
- 各章を独立した markdown ファイルで管理
