package com.example;

import java.util.concurrent.StructuredTaskScope;
import java.time.Duration;

/**
 * Structured Concurrency デモ — Java 25 (JEP 505: 5th Preview)
 *
 * ■ Java 25 の API スタイル (Java 21 からの Breaking Change)
 *   - static factory + Joiner パターン: StructuredTaskScope.open(Joiner...)
 *   - 全成功待ち: scope.join()  だけ (throwIfFailed() 不要 — Joiner に委譲)
 *   - 最速結果取得: String result = scope.join()  ← join() が直接値を返す!
 *   - タイムアウト: config -> config.withTimeout(Duration.ofSeconds(N))
 *
 * ■ Java 21 (JEP 453) との対比 (java21 モジュール参照)
 *   Java 21                                  Java 25
 *   ──────────────────────────────────────   ─────────────────────────────────────────
 *   new ShutdownOnFailure()              →   open(Joiner.allSuccessfulOrThrow())
 *   scope.join().throwIfFailed()         →   scope.join()  ← 1 段階に短縮
 *   new ShutdownOnSuccess<T>()           →   open(Joiner.anySuccessfulResultOrThrow())
 *   scope.result()                       →   T result = scope.join()  ← 型安全に直接取得
 *   scope.join(Instant.now().plusSecs()) →   config -> config.withTimeout(Duration.of...)
 */
public class StructuredConcurrencyDemo {

    public static void run() throws Exception {

        // ━━━ パターン 1: 全タスク並列実行・全成功待ち ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        System.out.println();
        System.out.println("  ┌─ [Java 25] パターン1: 並列実行で全タスク成功を待つ ─────────────");
        System.out.println("  │  API: StructuredTaskScope.open(Joiner.allSuccessfulOrThrow())");
        System.out.println("  │       var results = scope.join()  ← 1 段階 & Stream<Subtask> を返す!");

        long start = System.currentTimeMillis();
        try (var scope = StructuredTaskScope.open(
                StructuredTaskScope.Joiner.<String>allSuccessfulOrThrow())) {

            // 3 タスクを同時にフォーク (仮想スレッドで並列実行)
            scope.fork(() -> fetchUser("user-123"));    // 60 ms
            scope.fork(() -> fetchOrders("user-123"));  // 80 ms
            scope.fork(() -> fetchConfig("app"));       // 40 ms

            // ★ Java 25: join() 1 回だけ — 失敗があれば自動的に例外スロー
            //            戻り値は Stream<Subtask<String>> — 全結果を一括処理できる!
            var results = scope.join();

            long elapsed = System.currentTimeMillis() - start;
            System.out.printf("  │  ⏱ 経過時間: %d ms  (直列なら %d ms → %.0f%% 短縮!)%n",
                    elapsed, 60 + 80 + 40, (1.0 - (double) elapsed / (60 + 80 + 40)) * 100);

            // Stream で全結果を一括処理 (Java 21 では個別に .get() が必要だった)
            results.map(StructuredTaskScope.Subtask::get)
                   .forEach(r -> System.out.println("  │  結果> " + r));
            System.out.println("  └  join() が Stream を返すので全結果をまとめて処理できる!");
        }

        // ━━━ パターン 2: 1 タスク失敗 → 残りを即キャンセル ━━━━━━━━━━━━━━━━━━━━━━
        System.out.println();
        System.out.println("  ┌─ [Java 25] パターン2: 1 タスク失敗 → 残りを即キャンセル ────────");
        System.out.println("  │  API: allSuccessfulOrThrow — Joiner が自動でキャンセル・例外伝播");

        start = System.currentTimeMillis();
        try (var scope = StructuredTaskScope.open(
                StructuredTaskScope.Joiner.<String>allSuccessfulOrThrow())) {

            scope.fork(() -> fetchUser("user-ok"));         // 60 ms で成功
            scope.fork(() -> fetchWithError("order-bad"));  // 20 ms で例外
            scope.fork(() -> fetchConfig("app"));           // キャンセルされる

            try {
                scope.join();  // Joiner が例外をラップして自動スロー
                System.out.println("  │  (成功 — 到達しない)");
            } catch (Exception e) {
                System.out.printf("  │  ✅ 例外を検知し残タスクをキャンセル (%d ms): %s%n",
                        System.currentTimeMillis() - start, e.getMessage());
            }
            System.out.println("  └  Joiner がキャンセル・例外伝播を一元管理");
        }

        // ━━━ パターン 3: 最速タスクを採用 (Race) ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        System.out.println();
        System.out.println("  ┌─ [Java 25] パターン3: 最速タスクの結果を採用 (Race) ────────────");
        System.out.println("  │  API: StructuredTaskScope.open(Joiner.anySuccessfulResultOrThrow())");
        System.out.println("  │       String winner = scope.join()  ← 直接 T を返す! (Java 21 は scope.result())");

        start = System.currentTimeMillis();
        try (var scope = StructuredTaskScope.open(
                StructuredTaskScope.Joiner.<String>anySuccessfulResultOrThrow())) {

            scope.fork(() -> slowFetch("プライマリDB",  80));
            scope.fork(() -> slowFetch("セカンダリDB",  50));
            scope.fork(() -> slowFetch("キャッシュ",    30));  // 最速のため勝つ

            // ★ Java 25: join() が型安全に String を直接返す
            //    Java 21: scope.join() → scope.result() の 2 段階が必要だった
            String winner = scope.join();

            System.out.printf("  │  ⏱ 経過時間: %d ms  (最速タスク 30 ms のみ待機)%n",
                    System.currentTimeMillis() - start);
            System.out.println("  └  採用結果: " + winner);
        }

        // ━━━ パターン 4: タイムアウト付き実行 (config パラメータ) ━━━━━━━━━━━━━━━
        System.out.println();
        System.out.println("  ┌─ [Java 25] パターン4: タイムアウト付き実行 (config 形式) ────────");
        System.out.println("  │  API: config -> config.withTimeout(Duration.ofSeconds(2))");
        System.out.println("  │       Java 21 は scope.join(Instant) に渡す形式だった");

        start = System.currentTimeMillis();
        try (var scope = StructuredTaskScope.open(
                StructuredTaskScope.Joiner.<String>anySuccessfulResultOrThrow(),
                // ★ Java 25: タイムアウトをスコープ生成時に宣言的に設定
                config -> config.withTimeout(Duration.ofSeconds(2)))) {

            scope.fork(() -> slowFetch("データソース", 100));

            String result = scope.join();  // タイムアウト超過なら TimeoutException
            System.out.printf("  │  ⏱ 経過時間: %d ms (2 秒タイムアウト以内)%n",
                    System.currentTimeMillis() - start);
            System.out.println("  └  結果: " + result);
        }

        // ━━━ パターン 5: タスク内でエラーを値として返す (フォールバックパターン) ━━━
        System.out.println();
        System.out.println("  ┌─ [Java 25] パターン5: タスク内フォールバック + open() ─────────────");
        System.out.println("  │  API: StructuredTaskScope.open()  ← 全タスク完了待ち (Joiner省略)");
        System.out.println("  │       エラーをタスク内で catch して代替値を返す実用パターン");

        try (var scope = StructuredTaskScope.open()) {

            var t1 = scope.fork(() -> fetchUser("user-789"));
            // ★ Java 25 実用パターン: タスク内で例外をキャッチし代替値を返す
            //    → open() は例外をそのまま伝播するので、許容可能なエラーはここで処理
            var t2 = scope.fork(() -> {
                try {
                    return fetchWithError("order-ng");
                } catch (Exception e) {
                    return "[フォールバック] " + e.getMessage();  // 代替値として返す
                }
            });
            var t3 = scope.fork(() -> fetchConfig("app"));

            scope.join();  // 全タスク完了待ち。t2 は例外を内部処理済みなので成功扱い

            System.out.println("  │  全タスク完了:");
            System.out.println("  │    " + t1.get());
            System.out.println("  │    " + t2.get());  // フォールバック値が返る
            System.out.println("  │    " + t3.get());
            System.out.println("  └  エラー許容タスクはタスク内 try-catch で代替値を返すのが Java 25 スタイル");
        }

        // ━━━ Java 25 の改善点まとめ ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        System.out.println();
        System.out.println("  ┌─ [Java 25] API 改善まとめ ──────────────────────────────────────");
        System.out.println("  │  1) static factory + Joiner パターン");
        System.out.println("  │     → カスタムポリシーを Joiner<T, R> として自由に実装可能");
        System.out.println("  │  2) join() 1 段階 (throwIfFailed() 不要)");
        System.out.println("  │     → Joiner が責務を持つので呼び出しコードがシンプル");
        System.out.println("  │  3) join() が直接結果を返す (anySuccessfulResultOrThrow の場合は T)");
        System.out.println("  │     → scope.result() が廃止、型安全に値を取得");
        System.out.println("  │  4) config -> config.withTimeout(Duration) で宣言的タイムアウト");
        System.out.println("  │     → スコープ生成時に全設定が一箇所にまとまる");
        System.out.println("  └  5) open() でシンプルな全待ち。エラー許容はタスク内 try-catch で代替値を返す");
    }

    // ─── ヘルパーメソッド ──────────────────────────────────────────────────────

    private static String fetchUser(String id) throws InterruptedException {
        Thread.sleep(60);
        return "User{id=" + id + ", name=Alice}";
    }

    private static String fetchOrders(String userId) throws InterruptedException {
        Thread.sleep(80);
        return "[Order#101, Order#102]";
    }

    private static String fetchConfig(String app) throws InterruptedException {
        Thread.sleep(40);
        return "Config{timeout=30s, retries=3}";
    }

    private static String fetchWithError(String id) throws Exception {
        Thread.sleep(20);
        throw new RuntimeException("DB接続タイムアウト: " + id);
    }

    private static String slowFetch(String source, int delayMs) throws InterruptedException {
        Thread.sleep(delayMs);
        return "Data from " + source + " (" + delayMs + "ms)";
    }
}
