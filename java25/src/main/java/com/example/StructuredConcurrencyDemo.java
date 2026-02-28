package com.example;

import java.util.concurrent.StructuredTaskScope;
import java.time.Duration;

/**
 * Structured Concurrency デモ (JEP 505) - Java 25 5th Preview
 *
 * Java 24 からの API 変更点 (Breaking Change):
 *
 *   Java 24 (JEP 499):               Java 25 (JEP 505):
 *   ─────────────────────────────    ─────────────────────────────────────────
 *   new ShutdownOnFailure()      →   StructuredTaskScope.open()
 *                                    StructuredTaskScope.open(Joiner.allSuccessfulOrThrow())
 *
 *   new ShutdownOnSuccess<T>()   →   StructuredTaskScope.open(Joiner.anySuccessfulResultOrThrow())
 *
 *   scope.join().throwIfFailed() →   scope.join() (Joiner に委譲)
 *
 *   scope.result()               →   scope.join() の戻り値
 *
 * 設計思想の変化:
 *   Java 24: コンストラクタでポリシーを指定
 *   Java 25: static factory method + Joiner パターンで柔軟性を向上
 */
public class StructuredConcurrencyDemo {

    public static void run() throws Exception {

        // --- パターン1: デフォルト - 全タスク完了を待つ ---
        System.out.println("  [Java 25 API] open() - 全タスク完了を待つ:");
        try (var scope = StructuredTaskScope.open()) {
            // fork でサブタスクを並行実行 (Java 24 と同じ)
            var userTask   = scope.fork(() -> fetchUser("user-123"));
            var orderTask  = scope.fork(() -> fetchOrders("user-123"));
            var configTask = scope.fork(() -> fetchConfig("app"));

            // ★ Java 24: scope.join().throwIfFailed()
            // ★ Java 25: scope.join() のみ (Joiner が責務を持つ)
            scope.join();

            System.out.println("    ユーザー: " + userTask.get());
            System.out.println("    注文:     " + orderTask.get());
            System.out.println("    設定:     " + configTask.get());
        }

        // --- パターン2: allSuccessfulOrThrow - 全成功 or 例外 ---
        System.out.println("  [Java 25 API] Joiner.allSuccessfulOrThrow() - 全成功必須:");
        try (var scope = StructuredTaskScope.open(
                StructuredTaskScope.Joiner.<String>allSuccessfulOrThrow())) {

            scope.fork(() -> fetchUser("user-456"));
            scope.fork(() -> fetchOrders("user-456"));

            // join() の戻り値は Stream<Subtask<String>>
            var results = scope.join();
            results.map(StructuredTaskScope.Subtask::get)
                   .forEach(r -> System.out.println("    結果: " + r));
        }

        // --- パターン3: anySuccessfulResultOrThrow - 最速結果 (Race) ---
        System.out.println("  [Java 25 API] Joiner.anySuccessfulResultOrThrow() - 最速レスポンス:");
        try (var scope = StructuredTaskScope.open(
                StructuredTaskScope.Joiner.<String>anySuccessfulResultOrThrow())) {

            scope.fork(() -> slowFetch("プライマリDB",  80));
            scope.fork(() -> slowFetch("セカンダリDB",  50));
            scope.fork(() -> slowFetch("キャッシュ",   30));  // これが勝つ

            // ★ Java 24: scope.result() で取得
            // ★ Java 25: scope.join() が直接結果を返す!
            String winner = scope.join();
            System.out.println("    採用結果: " + winner);
        }

        // --- パターン4: タイムアウト設定 (Java 25 での設定方法) ---
        System.out.println("  [Java 25 API] タイムアウト設定 (config パラメータ):");
        try (var scope = StructuredTaskScope.open(
                StructuredTaskScope.Joiner.<String>anySuccessfulResultOrThrow(),
                config -> config.withTimeout(Duration.ofSeconds(5)))) {

            scope.fork(() -> slowFetch("データソース", 100));

            String result = scope.join();
            System.out.println("    結果 (5秒タイムアウト内): " + result);
        }
    }

    // --- ヘルパーメソッド ---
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

    private static String slowFetch(String source, int delayMs) throws InterruptedException {
        Thread.sleep(delayMs);
        return "Data from " + source + " (" + delayMs + "ms)";
    }
}
