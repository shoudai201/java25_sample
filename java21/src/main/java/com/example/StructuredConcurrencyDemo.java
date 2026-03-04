package com.example;

import java.util.concurrent.StructuredTaskScope;

/**
 * Structured Concurrency デモ (JEP 453)
 *
 * Java 21: 1st PREVIEW
 * Java 25: 5th PREVIEW (JEP 505) ─ API が大きく変わった!
 *
 * ★ Java 21 と Java 25 で最も大きなコードの違いがある機能 ★
 *
 * Java 21 API (このファイル):
 *   new StructuredTaskScope.ShutdownOnFailure()
 *   new StructuredTaskScope.ShutdownOnSuccess<T>()
 *
 * Java 25 API (java25 モジュール参照):
 *   StructuredTaskScope.open()
 *   StructuredTaskScope.open(Joiner.allSuccessfulOrThrow())
 *   StructuredTaskScope.open(Joiner.anySuccessfulResultOrThrow())
 *
 * 設計思想の変化:
 *   Java 21: コンストラクタでポリシー (ShutdownOn*) を指定
 *   Java 25: static factory method + Joiner パターンで柔軟性を向上
 */
public class StructuredConcurrencyDemo {

    public static void run() throws Exception {

        // --- パターン1: ShutdownOnFailure - いずれか失敗したら全キャンセル ---
        System.out.println("  [Java 21 API] ShutdownOnFailure - 全タスク成功を待つ:");
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            // fork でサブタスクを並行実行
            var userTask   = scope.fork(() -> fetchUser("user-123"));
            var orderTask  = scope.fork(() -> fetchOrders("user-123"));
            var configTask = scope.fork(() -> fetchConfig("app"));

            // 全タスク完了を待つ。失敗があれば例外をスロー
            scope.join().throwIfFailed();

            System.out.println("    ユーザー:  " + userTask.get());
            System.out.println("    注文:      " + orderTask.get());
            System.out.println("    設定:      " + configTask.get());
        }

        // --- パターン2: ShutdownOnSuccess - 最初に成功したらそれを使う (Race) ---
        System.out.println("  [Java 21 API] ShutdownOnSuccess - 最速レスポンスを採用:");
        try (var scope = new StructuredTaskScope.ShutdownOnSuccess<String>()) {
            scope.fork(() -> slowFetch("プライマリDB",  80));
            scope.fork(() -> slowFetch("セカンダリDB",  50));
            scope.fork(() -> slowFetch("キャッシュ",   30));  // これが勝つ

            scope.join();
            System.out.println("    採用結果: " + scope.result());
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
