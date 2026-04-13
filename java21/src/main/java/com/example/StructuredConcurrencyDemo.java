package com.example;

import java.util.concurrent.StructuredTaskScope;

/**
 * Structured Concurrency デモ — Java 21 (JEP 453: 1st Preview)
 *
 * ■ Java 21 の API スタイル
 *   - コンストラクタでポリシーを選ぶ: new ShutdownOnFailure() / new ShutdownOnSuccess<T>()
 *   - 全成功待ち: scope.join().throwIfFailed()   ← 2ステップ必要
 *   - 最速結果取得: scope.result()               ← join() とは別メソッド
 *   - タイムアウト: scope.join(deadline)          ← Instant を渡す形式
 *
 * ■ Java 25 (JEP 505) での変化 (java25 モジュール参照)
 *   - static factory + Joiner パターンへ刷新
 *   - join() が結果を直接返す / throwIfFailed() 不要
 */
public class StructuredConcurrencyDemo {

    public static void run() throws Exception {

        // ━━━ パターン 1: 全タスク並列実行・全成功待ち ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        System.out.println();
        System.out.println("  ┌─ [Java 21] パターン1: 並列実行で全タスク成功を待つ ─────────────");
        System.out.println("  │  API: new StructuredTaskScope.ShutdownOnFailure()");
        System.out.println("  │       scope.join().throwIfFailed()  ← join と throwIfFailed の 2 段階");

        long start = System.currentTimeMillis();
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {

            // 3 タスクを同時にフォーク (仮想スレッドで並列実行)
            var userTask   = scope.fork(() -> fetchUser("user-123"));    // 60 ms
            var orderTask  = scope.fork(() -> fetchOrders("user-123"));  // 80 ms
            var configTask = scope.fork(() -> fetchConfig("app"));       // 40 ms

            // ★ Java 21: join() で全完了待ち → throwIfFailed() で例外チェック (2 ステップ)
            scope.join()
                 .throwIfFailed();

            long elapsed = System.currentTimeMillis() - start;
            System.out.printf("  │  ⏱ 経過時間: %d ms  (直列なら %d ms → %.0f%% 短縮!)%n",
                    elapsed, 60 + 80 + 40, (1.0 - (double) elapsed / (60 + 80 + 40)) * 100);
            System.out.println("  │  結果> " + userTask.get());
            System.out.println("  │  結果> " + orderTask.get());
            System.out.println("  └  結果> " + configTask.get());
        }

        // ━━━ パターン 2: 1 タスク失敗 → 残りを即キャンセル ━━━━━━━━━━━━━━━━━━━━━━
        System.out.println();
        System.out.println("  ┌─ [Java 21] パターン2: 1 タスク失敗 → 残りを即キャンセル ────────");
        System.out.println("  │  API: ShutdownOnFailure — 失敗を検知したら他スレッドを中断");

        start = System.currentTimeMillis();
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {

            scope.fork(() -> fetchUser("user-ok"));         // 60 ms で成功
            scope.fork(() -> fetchWithError("order-bad"));  // 20 ms で例外
            scope.fork(() -> fetchConfig("app"));           // キャンセルされる

            try {
                scope.join().throwIfFailed();
                System.out.println("  │  (成功 — 到達しない)");
            } catch (Exception e) {
                System.out.printf("  │  ✅ 例外を検知し残タスクをキャンセル (%d ms): %s%n",
                        System.currentTimeMillis() - start, e.getMessage());
            }
            System.out.println("  └  スコープを閉じると全スレッドが安全に停止");
        }

        // ━━━ パターン 3: 最速タスクを採用 (Race) ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        System.out.println();
        System.out.println("  ┌─ [Java 21] パターン3: 最速タスクの結果を採用 (Race) ────────────");
        System.out.println("  │  API: new StructuredTaskScope.ShutdownOnSuccess<String>()");
        System.out.println("  │       scope.result()  ← join() とは別メソッドで結果取得");

        start = System.currentTimeMillis();
        try (var scope = new StructuredTaskScope.ShutdownOnSuccess<String>()) {

            scope.fork(() -> slowFetch("プライマリDB",  80));
            scope.fork(() -> slowFetch("セカンダリDB",  50));
            scope.fork(() -> slowFetch("キャッシュ",    30));  // 最速のため勝つ

            scope.join();  // 最初に成功したタスクが出た時点で戻る

            // ★ Java 21: 結果は scope.result() で別途取得 (join の戻り値ではない)
            String winner = scope.result();
            System.out.printf("  │  ⏱ 経過時間: %d ms  (最速タスク 30 ms のみ待機)%n",
                    System.currentTimeMillis() - start);
            System.out.println("  └  採用結果: " + winner);
        }

        // ━━━ パターン 4: タイムアウト付き実行 ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        System.out.println();
        System.out.println("  ┌─ [Java 21] パターン4: タイムアウト付き実行 ─────────────────────");
        System.out.println("  │  API: scope.joinUntil(Instant.now().plusSeconds(2))  ← 専用メソッド");
        System.out.println("  │       join() とは別に joinUntil(Instant) で期限を指定する形式");

        start = System.currentTimeMillis();
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {

            var task = scope.fork(() -> slowFetch("データソース", 100));

            // ★ Java 21: deadline は joinUntil(Instant) で指定 (join とは別メソッド)
            scope.joinUntil(java.time.Instant.now().plusSeconds(2))
                 .throwIfFailed();

            System.out.printf("  │  ⏱ 経過時間: %d ms (2 秒タイムアウト以内)%n",
                    System.currentTimeMillis() - start);
            System.out.println("  └  結果: " + task.get());
        }

        // ━━━ Java 21 の課題まとめ (出力でおさらい) ━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        System.out.println();
        System.out.println("  ┌─ [Java 21] API 課題まとめ ──────────────────────────────────────");
        System.out.println("  │  1) コンストラクタ選択式: new ShutdownOnFailure() / ShutdownOnSuccess<T>()");
        System.out.println("  │     → 型がポリシーに縛られ、カスタムポリシーが作りにくい");
        System.out.println("  │  2) 2 段階: scope.join().throwIfFailed()");
        System.out.println("  │     → join() の戻り値 (scope 自身) を使って throwIfFailed() を呼ぶ必要");
        System.out.println("  │  3) Race 結果を scope.result() で別途取得");
        System.out.println("  │     → join() が値を返さないため冗長");
        System.out.println("  └  4) タイムアウトを joinUntil(Instant) で指定 → join と別メソッド、設定が散在しやすい");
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
