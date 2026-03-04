package com.example;

/**
 * Scoped Values デモ (JEP 446)
 *
 * Java 21: 1st PREVIEW → --enable-preview 必須
 * Java 25: JEP 506 として FINALIZED → フラグ不要!
 *
 * コードは Java 21/25 で全く同じ。
 * 違いはビルド設定 (java21/build.gradle.kts) の --enable-preview フラグのみ。
 *
 * ThreadLocal との違い:
 *   - ThreadLocal: 可変・どこからでも変更可能・スコープが不明確
 *   - ScopedValue: イミュータブル・スコープが明確・スレッド間共有も安全
 */
public class ScopedValuesDemo {

    // ScopedValue はスレッド間で安全に共有できるイミュータブルな値
    private static final ScopedValue<String> CURRENT_USER = ScopedValue.newInstance();
    private static final ScopedValue<String> REQUEST_ID   = ScopedValue.newInstance();

    public static void run() throws Exception {

        // --- 基本的な使い方: スコープ内で値をバインド ---
        System.out.println("  [基本] スコープ内での値のバインド:");
        ScopedValue
                .where(CURRENT_USER, "Alice")
                .where(REQUEST_ID, "req-001")
                .run(() -> {
                    System.out.println("    ユーザー: " + CURRENT_USER.get());
                    System.out.println("    リクエストID: " + REQUEST_ID.get());
                    processRequest(); // 呼び出し先でも値が見える
                });

        // スコープ外では値にアクセスできない
        System.out.println("  スコープ外 isBound=" + CURRENT_USER.isBound());

        // --- 複数スレッドで同じ Scoped Value を安全に共有 ---
        System.out.println("  [スレッド] 複数スレッドで独立した値:");
        Thread t1 = Thread.ofVirtual().start(() ->
                ScopedValue.where(CURRENT_USER, "Bob").run(
                        () -> System.out.println("    Thread-1 ユーザー: " + CURRENT_USER.get())
                )
        );
        Thread t2 = Thread.ofVirtual().start(() ->
                ScopedValue.where(CURRENT_USER, "Carol").run(
                        () -> System.out.println("    Thread-2 ユーザー: " + CURRENT_USER.get())
                )
        );
        t1.join();
        t2.join();
    }

    private static void processRequest() {
        // 呼び出し元のスコープが見える (ThreadLocal と同様)
        System.out.println("    [processRequest] ユーザー: " + CURRENT_USER.get());

        // ネストされたスコープで一時的に値を上書き
        ScopedValue
                .where(CURRENT_USER, "Alice (elevated)")
                .run(() ->
                        System.out.println("    [ネストスコープ] ユーザー: " + CURRENT_USER.get())
                );

        // ネストスコープを抜けると元の値に戻る
        System.out.println("    [processRequest 戻り] ユーザー: " + CURRENT_USER.get());
    }
}
