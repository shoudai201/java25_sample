# Java 24 vs Java 25 機能比較サンプル

Java 24 と Java 25（LTS）の新機能・改善点をコードで体感するためのサンプルプロジェクトです。
同じ機能を両バージョンで実装し、**Preview → Finalized の変化**や **API の変更**を実際に動かして確認できます。

---

## プロジェクト構成

```
java_sample/
├── java24/          # Java 24 で動くデモ（--enable-preview 必要な機能あり）
└── java25/          # Java 25 で動くデモ（Finalized 機能はフラグ不要）
```

各モジュールに同名のデモクラスが存在し、バージョン間の差分をコードレベルで比較できます。

---

## 前提条件

| ツール | バージョン | 備考 |
|--------|-----------|------|
| Gradle | 8.14 以上 | `gradlew` スクリプト同梱のため個別インストール不要 |
| JDK | 24 / 25 | **インストール不要** — Gradle が自動でダウンロード（[Foojay Toolchain Resolver](https://github.com/gradle/foojay-toolchains)） |

> **JDK の自動ダウンロードについて**
> `settings.gradle.kts` に `foojay-resolver-convention` プラグインを設定済みです。
> 初回実行時に JDK 24・25 が `~/.gradle/jdks/` に自動取得されます。

---

## 実行方法

```bash
# Java 24 デモを実行
./gradlew :java24:run

# Java 25 デモを実行
./gradlew :java25:run

# 両バージョンを続けて実行して比較
./gradlew :java24:run :java25:run
```

---

## Java 25（最新 LTS）でできるようになったこと

Java 25 は 2025年9月リリースの **LTS バージョン**です。
Java 24 で Preview だった機能が多数 Finalized となり、`--enable-preview` フラグなしで使えるようになりました。

### 機能一覧

| # | 機能 | Java 24 | Java 25 | JEP |
|---|------|:-------:|:-------:|:---:|
| ① | [Stream Gatherers](#-stream-gatherers) | ✅ Finalized | 変化なし | 485 |
| ② | [Scoped Values](#-scoped-values) | ⚠️ 4th Preview | ✅ **Finalized** | 506 |
| ③ | [Structured Concurrency](#-structured-concurrency-api変更) | ⚠️ 4th Preview | ⚠️ 5th Preview **API変更** | 505 |
| ④ | [Flexible Constructor Bodies](#-flexible-constructor-bodies) | ⚠️ 3rd Preview | ✅ **Finalized** | 513 |
| ⑤ | [Module Import Declarations](#-module-import-declarations) | ⚠️ 2nd Preview | ✅ **Finalized** | 511 |
| ⑥ | [Virtual Threads (Sync without Pinning)](#-virtual-threads) | ✅ Finalized | 変化なし | 491 |

> ✅ = `--enable-preview` 不要 / ⚠️ = `--enable-preview` 必要

---

## 各機能の解説

### ① Stream Gatherers
**JEP 485 / Java 24 Finalized**

Stream に任意の中間操作を追加できる拡張 API。
`windowFixed`・`windowSliding`・`scan`・`fold` などの組み込み Gatherer を提供。

```java
// 3つずつのグループに分割
List.of(1, 2, 3, 4, 5, 6, 7)
    .stream()
    .gather(Gatherers.windowFixed(3))
    .forEach(System.out::println);
// → [1, 2, 3]
// → [4, 5, 6]
// → [7]

// 累積和（途中経過を全出力）
List.of(1, 2, 3, 4, 5)
    .stream()
    .gather(Gatherers.scan(() -> 0, Integer::sum))
    .forEach(System.out::print); // → 1 3 6 10 15
```

📄 `StreamGatherersDemo.java`（java24 / java25 共通）

---

### ② Scoped Values
**JEP 487（Java 24: 4th Preview） → JEP 506（Java 25: Finalized）**

スレッドローカル変数の安全な代替。スコープを明示的に制限し、イミュータブルな値をスレッド間で安全に共有できます。

| 比較項目 | ThreadLocal | ScopedValue |
|---------|------------|-------------|
| 可変性 | ミュータブル | イミュータブル |
| スコープ | 不明確 | 明示的（where-run） |
| コスト | 相対的に高い | 低い |

```java
private static final ScopedValue<String> CURRENT_USER = ScopedValue.newInstance();

ScopedValue.where(CURRENT_USER, "Alice").run(() -> {
    System.out.println(CURRENT_USER.get()); // → Alice
    // ネストスコープで一時的に上書き可能
    ScopedValue.where(CURRENT_USER, "Admin").run(() ->
        System.out.println(CURRENT_USER.get()) // → Admin
    );
    System.out.println(CURRENT_USER.get()); // → Alice（元に戻る）
});
System.out.println(CURRENT_USER.isBound()); // → false（スコープ外はアクセス不可）
```

> **Java 24 と Java 25 のコードは全く同じ。**
> 違いは `java24/build.gradle.kts` の `--enable-preview` フラグのみ。

📄 `ScopedValuesDemo.java`（java24 / java25 共通）

---

### ③ Structured Concurrency（API変更！）
**JEP 499（Java 24: 4th Preview） → JEP 505（Java 25: 5th Preview）**

関連する並行タスクをひとつのスコープで管理し、ライフサイクルを統一する API。
Java 25 で API が **Breaking Change** を含む大幅刷新。

#### Java 24 API（旧）

```java
// コンストラクタでポリシーを指定
try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
    var user  = scope.fork(() -> fetchUser());
    var order = scope.fork(() -> fetchOrder());
    scope.join().throwIfFailed(); // ← 手動でエラーチェック
    System.out.println(user.get() + order.get());
}

// 最速結果を採用
try (var scope = new StructuredTaskScope.ShutdownOnSuccess<String>()) {
    scope.fork(() -> fetchFromPrimary());
    scope.fork(() -> fetchFromCache());
    scope.join();
    String result = scope.result(); // ← 別メソッドで結果取得
}
```

#### Java 25 API（新）

```java
// static factory method + Joiner パターン
try (var scope = StructuredTaskScope.open(
        StructuredTaskScope.Joiner.<String>allSuccessfulOrThrow())) {
    scope.fork(() -> fetchUser());
    scope.fork(() -> fetchOrder());
    scope.join()                    // ← join() が Stream<Subtask> を返す
         .map(Subtask::get)
         .forEach(System.out::println);
}

// 最速結果を採用
try (var scope = StructuredTaskScope.open(
        StructuredTaskScope.Joiner.<String>anySuccessfulResultOrThrow())) {
    scope.fork(() -> fetchFromPrimary());
    scope.fork(() -> fetchFromCache());
    String result = scope.join();   // ← join() が直接結果を返す
}
```

📄 `StructuredConcurrencyDemo.java`（java24 / java25 で**異なる実装**）← 最も差分が大きい

---

### ④ Flexible Constructor Bodies
**JEP 492（Java 24: 3rd Preview） → JEP 513（Java 25: Finalized）**

コンストラクタ内で `super()` / `this()` の前にコードを書けるようになりました。
引数の検証・変換を呼び出し元に任せずコンストラクタ内で完結できます。

```java
class Circle extends Shape {
    Circle(double radius) {
        // ★ Java 25 Finalized: super() より前にコードを書ける
        double validated = Math.abs(radius); // ← super() の前に検証
        super("circle", validated);          // ← 先頭でなくてもOK
    }
}

// Java 23 以前は以下のような迂回が必要だった
// Circle(double radius) {
//     super("circle", Math.abs(radius)); // 式しか書けない
// }
```

> **Java 24 と Java 25 のコードは全く同じ。フラグの有無のみ異なる。**

📄 `FlexibleConstructorDemo.java`（java24 / java25 共通）

---

### ⑤ Module Import Declarations
**JEP 494（Java 24: 2nd Preview） → JEP 511（Java 25: Finalized）**

`import module <モジュール名>;` 1行でモジュールが公開する全パッケージをインポートできます。
大規模プロジェクトや学習用コードで import 行を大幅に削減できます。

```java
// 従来（java.base の型を使うたびに個別 import が必要）
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.stream.Stream;
import java.util.stream.Collectors;
// ... 数十行続く

// JEP 511（Java 25 Finalized）
import module java.base; // ← これ1行で上記すべてが不要！

public class Example {
    List<String> list = List.of("Java", "25"); // import なしで使える
    Map<String, Integer> map = new HashMap<>();
}
```

📄 `ModuleImportExample.java`（java24 / java25 共通）

---

### ⑥ Virtual Threads
**JEP 491 / Java 24 Finalized — synchronized ブロックでのピン留め解消**

Virtual Thread が `synchronized` ブロック内でキャリアスレッドを占有する「ピン留め」問題が Java 24 で解消されました。

| バージョン | synchronized 内での挙動 |
|-----------|------------------------|
| Java 23 以前 | ピン留め発生 → キャリアスレッドを占有 → スループット低下 |
| Java 24 以降 | ピン留め解消 → `ReentrantLock` と同等の性能 |

```java
// Java 24+: synchronized でもピン留めが起きない
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    for (int i = 0; i < 1000; i++) {
        executor.submit(() -> {
            synchronized (MONITOR) {
                // 以前はここでピン留め発生、Java 24+ は安全
                doWork();
            }
        });
    }
}
```

📄 `VirtualThreadsDemo.java`（java24 / java25 共通）

---

## ビルド設定の比較（重要）

Preview → Finalized の変化は **ビルド設定にも現れます**。

### `java24/build.gradle.kts`
```kotlin
tasks.withType<JavaCompile> {
    options.compilerArgs.addAll(listOf("--enable-preview")) // 多数の機能で必要
    options.release = 24
}
// コンパイル時: 「一部の入力ファイルはJava SE 24のプレビュー機能を使用します」
//              → 複数ファイルに警告が出る
```

### `java25/build.gradle.kts`
```kotlin
tasks.withType<JavaCompile> {
    options.compilerArgs.addAll(listOf("--enable-preview")) // StructuredConcurrency のみ必要
    options.release = 25
}
// コンパイル時: StructuredConcurrencyDemo.java のみ警告が出る
//              → Finalized した機能はフラグがあっても警告なし
```

---

## 技術スタック

| 項目 | 内容 |
|------|------|
| 言語 | Java 24 / Java 25 |
| ビルドツール | Gradle 8.14（Kotlin DSL） |
| JDK 管理 | Gradle Toolchain + Foojay Resolver（自動ダウンロード） |

---

## 参考リンク

- [JDK 25 Release Page](https://openjdk.org/projects/jdk/25/)
- [JDK 24 Release Page](https://openjdk.org/projects/jdk/24/)
- [What's New in Java 25 - Baeldung](https://www.baeldung.com/java-25-features)
- [Gradle Toolchain Documentation](https://docs.gradle.org/current/userguide/toolchains.html)
