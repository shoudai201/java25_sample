package com.example;

/**
 * Java 25 機能比較デモ - エントリーポイント
 *
 * 実行方法: ./gradlew :java25:run
 */
public class Main {

    public static void main(String[] args) throws Exception {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║         Java 25 Feature Demonstrations               ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.println("Java version: " + System.getProperty("java.version"));
        System.out.println();

        // ① Stream Gatherers - Java 24 で Finalized、Java 25 でも同じ
        System.out.println("━━━ ① Stream Gatherers (JEP 485) ─ Java 24 で FINALIZED (変化なし) ━━━");
        StreamGatherersDemo.run();

        // ② Scoped Values - Java 25 で FINALIZED!
        System.out.println("\n━━━ ② Scoped Values (JEP 506) ─ Java 25 で FINALIZED ✅ ━━━");
        System.out.println("    ✅  Java 25 では --enable-preview フラグ不要!");
        System.out.println("    📝  コードは Java 24 と全く同じ。build.gradle.kts の差分を確認");
        ScopedValuesDemo.run();

        // ③ Structured Concurrency - Java 25: 5th Preview (API が大きく変わった!)
        System.out.println("\n━━━ ③ Structured Concurrency (JEP 505) ─ Java 25: 5th PREVIEW (API変更!) ━━━");
        System.out.println("    🔄  Java 24 API: new StructuredTaskScope.ShutdownOnFailure()");
        System.out.println("    🔄  Java 25 API: StructuredTaskScope.open(Joiner...) に変更!");
        System.out.println("    ⚠️  まだ Preview のため --enable-preview は引き続き必要");
        StructuredConcurrencyDemo.run();

        // ④ Flexible Constructor Bodies - Java 25 で FINALIZED!
        System.out.println("\n━━━ ④ Flexible Constructor Bodies (JEP 513) ─ Java 25 で FINALIZED ✅ ━━━");
        System.out.println("    ✅  Java 25 では --enable-preview フラグ不要!");
        System.out.println("    📝  コードは Java 24 と全く同じ");
        FlexibleConstructorDemo.run();

        // ⑤ Module Import Declarations - Java 25 で FINALIZED!
        System.out.println("\n━━━ ⑤ Module Import Declarations (JEP 511) ─ Java 25 で FINALIZED ✅ ━━━");
        System.out.println("    ✅  Java 25 では --enable-preview フラグ不要!");
        ModuleImportDemo.run();

        // ⑥ Virtual Threads - 変化なし (Java 24 で改善済み)
        System.out.println("\n━━━ ⑥ Virtual Threads ─ Java 24 の改善をそのまま継承 ━━━");
        VirtualThreadsDemo.run();

        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.println("║                  Java 25 Demo 完了                  ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }
}
